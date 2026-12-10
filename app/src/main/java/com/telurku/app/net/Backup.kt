package com.telurku.app.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.telurku.app.game.Game
import com.telurku.app.game.Store
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.security.SecureRandom
import java.util.Calendar

/**
 * v14: cloud backup of the whole save, so the pet survives a new phone.
 * Layout: backups/{key} = { uid, at, save } where key is a secret recovery code made once per save
 * ([Game.backupKey]). Only the uid that wrote a backup may overwrite it; anyone signed in who knows
 * the code may read it (there is no listing of backups). Rules: database.rules.json.
 */
object Backup {
    private const val CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    const val KEY_LEN = 10
    private const val EVERY_MS = 60 * 60 * 1000L
    private const val TIMEOUT_MS = 20_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val random = SecureRandom()

    /** True while an upload is running. */
    var busy by mutableStateOf(false)
        private set

    fun newKey(): String = buildString { repeat(KEY_LEN) { append(CHARS[random.nextInt(CHARS.length)]) } }

    /** Makes the recovery code if the save has none yet. */
    fun ensureKey(g: Game): String {
        if (g.backupKey.isEmpty()) g.backupKey = newKey()
        return g.backupKey
    }

    /** What the player typed, cleaned: capitals, only code letters ("k7qm-2xpa 9r" -> "K7QM2XPA9R"). */
    fun normalize(key: String): String = key.uppercase().filter { it in CHARS }

    /** "K7QM2XPA9R" -> "K7QM-2XPA-9R". */
    fun pretty(key: String): String = key.chunked(4).joinToString("-")

    /** "9 Des 14:20", or "Belum pernah" when never backed up. */
    fun timeText(at: Long): String {
        if (at <= 0L) return "Belum pernah"
        val c = Calendar.getInstance().apply { timeInMillis = at }
        val months = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        val h = c.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
        val m = c.get(Calendar.MINUTE).toString().padStart(2, '0')
        return "${c.get(Calendar.DAY_OF_MONTH)} ${months[c.get(Calendar.MONTH)]} $h:$m"
    }

    private fun uid(): String? = try { FirebaseAuth.getInstance().currentUser?.uid } catch (e: Exception) { null }

    fun isOnline(context: Context): Boolean = try {
        val cm: ConnectivityManager? = context.getSystemService(ConnectivityManager::class.java)
        val caps = if (cm == null) null else cm.getNetworkCapabilities(cm.activeNetwork)
        caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (e: Exception) {
        false
    }

    /**
     * Uploads the save when signed in, online and the last backup is over an hour old.
     * Fire and forget: never throws. On success sets [Game.backupAt] and calls [onDone]
     * (e.g. to save the game). Call from the main thread.
     */
    fun maybeUpload(context: Context, g: Game, onDone: (() -> Unit)? = null) {
        try {
            if (busy) return
            if (System.currentTimeMillis() - g.backupAt <= EVERY_MS) return
            if (!isOnline(context)) return
            val uid = uid() ?: return
            // always: a failed try may have made a new code, which must be saved too
            upload(g, uid) { onDone?.invoke() }
        } catch (e: Exception) {
        }
    }

    /** Uploads now (the "Cadangkan sekarang" button). [done] gets true on success. Never throws. */
    fun uploadNow(context: Context, g: Game, done: (Boolean) -> Unit) {
        try {
            val uid = uid()
            if (busy || uid == null || !isOnline(context)) { done(false); return }
            upload(g, uid, done)
        } catch (e: Exception) {
            done(false)
        }
    }

    private fun upload(g: Game, uid: String, done: (Boolean) -> Unit) {
        val key = ensureKey(g)
        val at = System.currentTimeMillis()
        val save = Store.exportJson(g)   // taken now, on the main thread, before the game changes again
        busy = true
        scope.launch {
            var denied = false
            val ok = try {
                withTimeout(TIMEOUT_MS) {
                    FirebaseDatabase.getInstance().getReference("backups/$key")
                        .setValue(mapOf("uid" to uid, "at" to at, "save" to save))
                        .await()
                }
                true
            } catch (e: Exception) {
                denied = e.message?.contains("denied", ignoreCase = true) == true
                false
            }
            busy = false
            if (ok) {
                if (g.backupKey == key) g.backupAt = at
            } else if (denied && g.backupKey == key) {
                // the code belongs to another sign-in (e.g. the save came over without a restore):
                // make a new code; the next try uploads there
                g.backupKey = newKey()
                g.message = "Kode pulih baru dibuat. Catat lagi di Pengaturan."
            }
            try { done(ok) } catch (e: Exception) { }
        }
    }

    /**
     * Reads backups/{key} once and returns the saved game, or null (wrong code, no internet, not a save).
     * If the backup was made by another sign-in (new phone), the returned game gets an empty
     * [Game.backupKey]: a new code is made at the next backup, since the old one can't be written any more.
     */
    suspend fun restore(key: String): Game? {
        val k = normalize(key)
        if (k.length != KEY_LEN) return null
        return try {
            val auth = FirebaseAuth.getInstance()
            val db = FirebaseDatabase.getInstance()
            withTimeout(TIMEOUT_MS) {
                val me = auth.currentUser?.uid ?: auth.signInAnonymously().await().user?.uid
                db.goOnline()
                val snap = db.getReference("backups/$k").get().await()
                val raw = snap.child("save").value as? String
                if (raw == null || !looksLikeSave(raw)) {
                    null
                } else {
                    Store.importJson(raw)?.also { game ->
                        val owner = snap.child("uid").value as? String
                        game.backupKey = if (owner != null && owner == me) k else ""
                        game.backupAt = 0L
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    /** A valid JSON that is not a save would still load as a fresh game: require save fields. */
    private fun looksLikeSave(raw: String): Boolean = try {
        val o = JSONObject(raw)
        o.has("species") && o.has("version") && o.has("name")
    } catch (e: Exception) {
        false
    }
}
