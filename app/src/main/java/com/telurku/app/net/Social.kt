package com.telurku.app.net

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.telurku.app.game.Game
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlin.random.Random

/** What a friend shows of themselves: their current pet. */
data class Profile(
    val code: String,
    val name: String,
    val species: String,
    val stage: String,
    val form: String,
    val rarity: String,
    val hat: String,
    val outfit: String,
    val gen: Int,
    /** v13: their pet is out until then (trip or visit): nobody can come over. */
    val awayUntil: Long = 0,
    /** v13: a friend's pet is playing at their house until then: one guest at a time. */
    val hostUntil: Long = 0,
)

data class Friend(val uid: String, val profile: Profile?)

/** A friend's pet playing in my bedroom until [until]. */
data class Guest(val id: String, val profile: Profile, val until: Long)

data class FriendRequest(val uid: String, val code: String, val name: String)

/** A letter on its way to me (or arrived, not opened yet). It can be opened at [arriveAt]. */
data class Mail(
    val id: String,
    val from: String,
    val fromCode: String,
    val fromName: String,
    val text: String,
    val sticker: String,
    val gift: String,
    val sentAt: Long,
    val delay: Int,
    val stamp: String = "",
) {
    val arriveAt: Long get() = sentAt + delay * 60_000L
    fun arrived(now: Long) = now >= arriveAt
}

/**
 * Friends and letters over the free Firebase plan.
 * Everyone signs in anonymously and claims a short code (EGG-XXXXXX). Database layout:
 *  codes/{code} = uid
 *  users/{uid}/profile, requests/{fromUid}, outgoing/{toUid}, friends/{uid}, blocked/{uid}
 *  mail/{toUid}/{id}  (deleted by the receiver once opened; kept locally in [SocialStore])
 * Rules: database.rules.json (pasted in the Firebase console).
 */
object Social {
    enum class Status { OFF, CONNECTING, ONLINE, ERROR }

    var status by mutableStateOf(Status.OFF)
        private set
    var myCode by mutableStateOf("")
        private set
    var uid: String? = null
        private set
    val friends = mutableStateListOf<Friend>()
    val requests = mutableStateListOf<FriendRequest>()
    val inbox = mutableStateListOf<Mail>()
    val guests = mutableStateListOf<Guest>()
    private val blocked = mutableSetOf<String>()
    private var myName = ""

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val listeners = mutableListOf<Pair<DatabaseReference, ValueEventListener>>()

    private const val CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    const val TEXT_MAX = 300

    private fun ref(path: String) = FirebaseDatabase.getInstance().getReference(path)

    /** Signs in, makes sure we have a code, publishes the pet and starts listening. Safe to call often. */
    fun start(ctx: Context, g: Game) {
        SocialStore.load(ctx)
        myName = g.name
        if (status == Status.ONLINE) { publishProfile(g); return }
        if (status == Status.CONNECTING) return
        status = Status.CONNECTING
        if (myCode.isEmpty()) myCode = SocialStore.code
        scope.launch {
            try {
                withTimeout(20_000) {
                    val auth = FirebaseAuth.getInstance()
                    val user = auth.currentUser ?: auth.signInAnonymously().await().user
                        ?: throw IllegalStateException("no user")
                    uid = user.uid
                    myCode = ensureCode(user.uid)
                    SocialStore.code = myCode
                    SocialStore.save(ctx)
                }
                publishProfile(g)
                listen()
                status = Status.ONLINE
            } catch (e: Exception) {
                status = Status.ERROR
            }
        }
    }

    /** Lets the app drop its connection while in the background (the free plan allows 100 at once). */
    fun pause() {
        if (status == Status.ONLINE) FirebaseDatabase.getInstance().goOffline()
    }

    fun resume() {
        if (status == Status.ONLINE) FirebaseDatabase.getInstance().goOnline()
    }

    private suspend fun ensureCode(uid: String): String {
        val local = SocialStore.code
        if (local.isNotEmpty()) {
            val owner = ref("codes/$local").get().await().value as? String
            if (owner == uid) return local
        }
        val existing = ref("users/$uid/profile/code").get().await().value as? String
        if (!existing.isNullOrEmpty()) return existing
        repeat(10) {
            val code = "EGG-" + (1..6).map { CODE_CHARS[Random.nextInt(CODE_CHARS.length)] }.joinToString("")
            val ok = try {
                ref("codes/$code").setValue(uid).await()
                true
            } catch (e: CancellationException) {
                throw e   // a timeout around the sign-in must stop the loop, not try more codes
            } catch (e: Exception) {
                false   // taken: the rules refuse to overwrite an existing code
            }
            if (ok) return code
        }
        throw IllegalStateException("no free code")
    }

    fun publishProfile(g: Game) {
        val u = uid ?: return
        if (myCode.isEmpty()) return
        myName = g.name
        ref("users/$u/profile").setValue(
            mapOf(
                "code" to myCode,
                "name" to g.name.take(24),
                "species" to g.species.name,
                "stage" to g.stage.name,
                "form" to g.form.name,
                "rarity" to g.eggRarity.name,
                "hat" to (g.equipped?.name ?: ""),
                "outfit" to (g.outfit?.name ?: ""),
                "gen" to g.generation,
                "awayUntil" to (if (g.exploring != null) g.tripEndsAt else 0L),
                "hostUntil" to g.hostUntil,
                "updated" to ServerValue.TIMESTAMP,
            )
        )
    }

    private fun listen() {
        val u = uid ?: return
        listeners.forEach { (r, l) -> r.removeEventListener(l) }
        listeners.clear()
        watch(ref("users/$u/requests")) { snap ->
            requests.clear()
            for (c in snap.children) {
                val id = c.key ?: continue
                requests.add(FriendRequest(id, str(c, "code"), str(c, "name")))
            }
        }
        watch(ref("users/$u/blocked")) { snap ->
            blocked.clear()
            snap.children.mapNotNullTo(blocked) { it.key }
        }
        watch(ref("users/$u/friends")) { snap ->
            val ids = snap.children.mapNotNull { it.key }
            // a request that became a friendship is no longer needed (it would let them re-add themselves later)
            for (id in ids) ref("users/$u/outgoing/$id").removeValue()
            friends.removeAll { it.uid !in ids }
            for (id in ids) if (friends.none { it.uid == id }) friends.add(Friend(id, null))
            refreshProfiles()
        }
        watch(ref("mail/$u")) { snap ->
            inbox.clear()
            guests.clear()
            for (c in snap.children) {
                val id = c.key ?: continue
                if (c.hasChild("visit")) {
                    // a friend's pet came to play (sent as mail so the server rules stay the same)
                    val v = c.child("visit")
                    val sentAt = (c.child("sentAt").value as? Long) ?: System.currentTimeMillis()
                    val until = sentAt + ((v.child("length").value as? Long) ?: 0L)
                    if (until < System.currentTimeMillis()) { c.ref.removeValue(); continue }
                    guests.add(
                        Guest(
                            id,
                            Profile(
                                str(c, "fromCode"), str(v, "name"), str(v, "species"), str(v, "stage"), str(v, "form"),
                                str(v, "rarity"), str(v, "hat"), str(v, "outfit"), 1,
                            ),
                            until,
                        )
                    )
                    continue
                }
                if (SocialStore.received.any { it.id == id }) {
                    // already opened here (the delete did not reach the server yet)
                    c.ref.removeValue()
                    continue
                }
                inbox.add(
                    Mail(
                        id, str(c, "from"), str(c, "fromCode"), str(c, "fromName"), str(c, "text"),
                        str(c, "sticker"), str(c, "gift"),
                        (c.child("sentAt").value as? Long) ?: 0L,
                        ((c.child("delay").value as? Long) ?: 0L).toInt(),
                        str(c, "stamp"),
                    )
                )
            }
            inbox.sortBy { it.arriveAt }
            // one guest at a time: only the first one to arrive plays here
            if (guests.size > 1) {
                val first = guests.minByOrNull { it.until }!!
                guests.retainAll { it.id == first.id }
            }
        }
    }

    private fun watch(r: DatabaseReference, onData: (DataSnapshot) -> Unit) {
        val l = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) = onData(snapshot)
            // the server refused to keep sending updates: show it instead of looking online
            override fun onCancelled(error: DatabaseError) { status = Status.ERROR }
        }
        r.addValueEventListener(l)
        listeners.add(r to l)
    }

    private fun str(s: DataSnapshot, key: String) = s.child(key).value?.toString() ?: ""

    private fun profileOf(p: DataSnapshot) = Profile(
        str(p, "code"), str(p, "name"), str(p, "species"), str(p, "stage"), str(p, "form"),
        str(p, "rarity"), str(p, "hat"), str(p, "outfit"),
        ((p.child("gen").value as? Long) ?: 1L).toInt(),
        (p.child("awayUntil").value as? Long) ?: 0L,
        (p.child("hostUntil").value as? Long) ?: 0L,
    )

    /** Reloads every friend's pet card. */
    fun refreshProfiles() {
        for (f in friends.toList()) {
            scope.launch {
                try {
                    val profile = profileOf(ref("users/${f.uid}/profile").get().await())
                    val i = friends.indexOfFirst { it.uid == f.uid }
                    if (i >= 0) friends[i] = Friend(f.uid, profile)
                } catch (e: Exception) {
                }
            }
        }
    }

    /**
     * Asks the server whether [friend] can have a visitor now. Returns null when yes,
     * otherwise a short reason for the player.
     */
    suspend fun visitBlocked(friend: String): String? {
        return try {
            val p = withTimeout(10_000) { profileOf(ref("users/$friend/profile").get().await()) }
            val i = friends.indexOfFirst { it.uid == friend }
            if (i >= 0) friends[i] = Friend(friend, p)
            val now = System.currentTimeMillis()
            when {
                p.awayUntil > now -> "Pet ${p.name} sedang pergi. Coba nanti."
                p.hostUntil > now -> "Di rumah ${p.name} sedang ada tamu."
                else -> null
            }
        } catch (e: Exception) {
            "Gagal. Cek internet lalu coba lagi."
        }
    }

    fun normalize(raw: String): String {
        val clean = raw.uppercase().filter { it.isLetterOrDigit() }.removePrefix("EGG")
        return "EGG-$clean"
    }

    /** Adds a friend by code. Returns a short message for the player. */
    suspend fun addFriend(raw: String): String {
        val u = uid ?: return "Belum tersambung ke internet."
        val code = normalize(raw)
        if (code.length != 10) return "Kodenya kurang tepat. Contoh: EGG-7K3P9Q"
        if (code == myCode) return "Itu kode kamu sendiri."
        return try {
            val other = ref("codes/$code").get().await().value as? String ?: return "Kode $code tidak ditemukan."
            when {
                friends.any { it.uid == other } -> "Kalian sudah berteman."
                requests.any { it.uid == other } -> { accept(other); "Sekarang kalian berteman!" }
                else -> {
                    ref("users/$u/outgoing/$other").setValue(true).await()
                    ref("users/$other/requests/$u").setValue(
                        mapOf("code" to myCode, "name" to myName.take(24), "at" to ServerValue.TIMESTAMP)
                    ).await()
                    "Permintaan terkirim. Tunggu temanmu menerima."
                }
            }
        } catch (e: Exception) {
            "Gagal. Cek internet lalu coba lagi."
        }
    }

    suspend fun accept(other: String): Boolean {
        val u = uid ?: return false
        return try {
            ref("users/$u/friends/$other").setValue(true).await()
            ref("users/$other/friends/$u").setValue(true).await()
            ref("users/$u/requests/$other").removeValue().await()
            ref("users/$u/outgoing/$other").removeValue()   // both had asked: my request is done too
            true
        } catch (e: Exception) {
            false
        }
    }

    fun decline(other: String) {
        val u = uid ?: return
        ref("users/$u/requests/$other").removeValue()
    }

    /** Removes a friend on both sides; with [block] they can no longer ask again or send letters. */
    fun removeFriend(other: String, block: Boolean) {
        val u = uid ?: return
        if (block) ref("users/$u/blocked/$other").setValue(true)
        ref("users/$u/friends/$other").removeValue()
        ref("users/$other/friends/$u").removeValue()
        ref("users/$u/requests/$other").removeValue()
        // the old friend request was what let them write into my friend list: remove it too
        ref("users/$u/outgoing/$other").removeValue()
        friends.removeAll { it.uid == other }
    }

    /** How a letter or visit send ended. */
    enum class Sent {
        /** The server has it. */
        OK,
        /** The server said no (or there was no sign-in): nothing was sent. */
        FAILED,
        /** No answer in time: it waits on the phone and goes out once the internet is back. */
        LATER,
    }

    /** Waits for the server to take [write]; see [Sent]. Never swallows the caller being cancelled. */
    private suspend fun send(write: suspend () -> Unit): Sent = try {
        withTimeout(SEND_TIMEOUT_MS) { write() }
        Sent.OK
    } catch (e: TimeoutCancellationException) {
        Sent.LATER
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Sent.FAILED
    }

    private const val SEND_TIMEOUT_MS = 15_000L

    /** Sends a letter; it can be opened after [delayMinutes]. [gift]: "", "COIN:25" or "FOOD:STROBERI:1". */
    suspend fun sendLetter(to: String, text: String, sticker: String, gift: String, delayMinutes: Int, stamp: String): Sent {
        val u = uid ?: return Sent.FAILED
        if (to in blocked) return Sent.FAILED
        return send {
            ref("mail/$to").push().setValue(
                mapOf(
                    "from" to u,
                    "fromCode" to myCode,
                    "fromName" to myName.take(24),
                    "text" to text.take(TEXT_MAX),
                    "sticker" to sticker,
                    "gift" to gift,
                    "delay" to delayMinutes,
                    "stamp" to stamp,
                    "sentAt" to ServerValue.TIMESTAMP,
                )
            ).await()
        }
    }

    /** My pet goes to play at [to]'s house for [lengthMs]: it shows up in their bedroom meanwhile. */
    suspend fun sendVisit(to: String, g: Game, lengthMs: Long): Sent {
        val u = uid ?: return Sent.FAILED
        if (to in blocked) return Sent.FAILED
        return send {
                ref("mail/$to").push().setValue(
                    mapOf(
                        "from" to u,
                        "fromCode" to myCode,
                        "fromName" to g.name.take(24),
                        "text" to "",
                        "sticker" to "",
                        "gift" to "",
                        "delay" to 0,
                        "stamp" to "",
                        "sentAt" to ServerValue.TIMESTAMP,
                        "visit" to mapOf(
                            "name" to g.name.take(24),
                            "species" to g.species.name,
                            "stage" to g.stage.name,
                            "form" to g.form.name,
                            "rarity" to g.eggRarity.name,
                            "hat" to (g.equipped?.name ?: ""),
                            "outfit" to (g.outfit?.name ?: ""),
                            "length" to lengthMs,
                        ),
                    )
                ).await()
        }
    }

    /** A guest visit is over: clear it from the server. */
    fun endVisit(id: String) {
        val u = uid ?: return
        ref("mail/$u/$id").removeValue()
        guests.removeAll { it.id == id }
    }

    /** The letter was opened and kept locally: remove it from the server. */
    fun removeMail(id: String) {
        val u = uid ?: return
        ref("mail/$u/$id").removeValue()
        inbox.removeAll { it.id == id }
    }

    fun nameOf(uid: String): String =
        friends.firstOrNull { it.uid == uid }?.profile?.name?.takeIf { it.isNotEmpty() } ?: "Teman"
}
