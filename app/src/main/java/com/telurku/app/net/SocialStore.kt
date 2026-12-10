package com.telurku.app.net

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

/** A letter kept on this phone: one I opened, or one I sent. */
data class Letter(
    val id: String,
    val other: String,        // the friend's name
    val otherCode: String,
    val text: String,
    val sticker: String,
    val gift: String,
    val sentAt: Long,
    val arriveAt: Long,
    val stamp: String = "",
)

/**
 * The friend side of the save, kept apart from the game save ("telurku_social"):
 * my code, opened and sent letters, closeness with each friend, letters sent today.
 */
object SocialStore {
    private const val PREFS = "telurku_social"
    const val DAILY_LETTERS = 3
    const val KEEP = 100

    var code = ""
    val received = mutableStateListOf<Letter>()
    val sent = mutableStateListOf<Letter>()
    val bond = mutableMapOf<String, Int>()      // friend code -> closeness points
    var sentDay = 0
    var sentToday = 0
    private var loaded = false

    fun load(ctx: Context) {
        if (loaded) return
        loaded = true
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("data", null) ?: return
        try {
            val o = JSONObject(raw)
            code = o.optString("code", "")
            sentDay = o.optInt("sentDay", 0)
            sentToday = o.optInt("sentToday", 0)
            readLetters(o.optJSONArray("received"), received)
            readLetters(o.optJSONArray("sent"), sent)
            o.optJSONObject("bond")?.let { b -> b.keys().forEach { k -> bond[k] = b.optInt(k, 0) } }
        } catch (e: Exception) {
            // unreadable: keep the text aside before the next save writes over it (as the game save does)
            val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (prefs.getString("data_broken", null) == null) prefs.edit().putString("data_broken", raw).apply()
        }
    }

    fun save(ctx: Context) {
        val o = JSONObject()
        o.put("code", code)
        o.put("sentDay", sentDay)
        o.put("sentToday", sentToday)
        o.put("received", writeLetters(received))
        o.put("sent", writeLetters(sent))
        o.put("bond", JSONObject().apply { bond.forEach { (k, v) -> put(k, v) } })
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("data", o.toString()).apply()
    }

    private fun readLetters(a: JSONArray?, into: MutableList<Letter>) {
        a ?: return
        for (i in 0 until a.length()) {
            val l = a.optJSONObject(i) ?: continue
            into.add(
                Letter(
                    l.optString("id"), l.optString("other"), l.optString("otherCode"), l.optString("text"),
                    l.optString("sticker"), l.optString("gift"), l.optLong("sentAt"), l.optLong("arriveAt"),
                    l.optString("stamp"),
                )
            )
        }
    }

    private fun writeLetters(list: List<Letter>) = JSONArray().apply {
        for (l in list) {
            put(
                JSONObject()
                    .put("id", l.id).put("other", l.other).put("otherCode", l.otherCode).put("text", l.text)
                    .put("sticker", l.sticker).put("gift", l.gift).put("sentAt", l.sentAt).put("arriveAt", l.arriveAt)
                    .put("stamp", l.stamp)
            )
        }
    }

    private fun today(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR)
    }

    fun lettersLeftToday(): Int = if (sentDay != today()) DAILY_LETTERS else (DAILY_LETTERS - sentToday).coerceAtLeast(0)

    fun countSent() {
        val t = today()
        if (sentDay != t) { sentDay = t; sentToday = 0 }
        sentToday++
    }

    fun addBond(friendCode: String, n: Int) {
        if (friendCode.isEmpty()) return
        bond[friendCode] = (bond[friendCode] ?: 0) + n
    }

    // closeness points: a letter 2, a visit (either way) 3
    const val BOND_LETTER = 2
    const val BOND_VISIT = 3
    private val HEART_AT = listOf(3, 8, 15, 25, 40)
    val TITLES = listOf("Kenalan", "Teman", "Teman Baik", "Akrab", "Sahabat", "Sahabat Sejati")

    /** 0..5 hearts. */
    fun hearts(friendCode: String): Int {
        val p = bond[friendCode] ?: 0
        return HEART_AT.count { p >= it }
    }

    fun title(friendCode: String): String = TITLES[hearts(friendCode)]

    /** Points still needed for the next heart, 0 at five hearts. */
    fun toNextHeart(friendCode: String): Int {
        val p = bond[friendCode] ?: 0
        return HEART_AT.firstOrNull { it > p }?.let { it - p } ?: 0
    }

    fun bestHearts(): Int = bond.keys.maxOfOrNull { hearts(it) } ?: 0

    fun keep(list: MutableList<Letter>, l: Letter) {
        list.add(0, l)
        while (list.size > KEEP) list.removeAt(list.size - 1)
    }
}
