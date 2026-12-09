package com.telurku.app.game

import java.util.Calendar
import kotlin.math.min
import kotlin.random.Random

/** A thing the travelling merchant sells: an accessory or a decoration, at a discount. */
data class Offer(val acc: Accessory?, val decor: Decor?) {
    val label: String get() = acc?.label ?: decor?.label ?: "?"
    val basePrice: Int get() = acc?.price ?: decor?.price ?: 0
    val price: Int get() = (basePrice * 3) / 4
    val theme: Theme? get() = acc?.theme ?: decor?.theme
}

/**
 * Long-term goals that keep the player coming back: player level and unlocks, theme sets,
 * the daily streak, surprise boxes and letters, the travelling merchant, birthday and photo album.
 */
object Meta {
    const val MAX_LEVEL = 20
    const val THEME_BONUS = 100
    const val BIRTHDAY_MIN = 7L * 24 * 60
    const val FISH_LEVEL = 2
    const val RUSH_LEVEL = 3
    const val CARDS_LEVEL = 2
    const val BLOCKS_LEVEL = 3
    const val CRAB_LEVEL = 4
    private const val MERCHANT_HOURS = 3

    // ---------- level ----------

    /** Total XP needed to reach [level]: 0, 50, 150, 300, 500, 750 ... */
    fun xpFor(level: Int): Int = 25 * level * (level - 1)

    fun levelOf(xp: Int): Int {
        var l = 1
        while (l < MAX_LEVEL && xp >= xpFor(l + 1)) l++
        return l
    }

    fun level(g: Game): Int = levelOf(g.xp)

    /** 0..1 progress towards the next level. */
    fun progress(g: Game): Float {
        val l = level(g)
        if (l >= MAX_LEVEL) return 1f
        val a = xpFor(l)
        val b = xpFor(l + 1)
        return (g.xp - a).toFloat() / (b - a)
    }

    fun xpToNext(g: Game): Int = (xpFor(level(g) + 1) - g.xp).coerceAtLeast(0)

    fun levelReward(level: Int) = 20 + level * 10

    fun addXp(g: Game, n: Int) {
        if (n <= 0) return
        g.xp += n
        val lv = levelOf(g.xp)
        while (g.levelPaid < lv) {
            g.levelPaid++
            g.coins += levelReward(g.levelPaid)
            g.lastLevelUp = g.levelPaid
        }
    }

    // ---------- features opened by level ----------

    fun open(g: Game, f: Feature): Boolean = level(g) >= f.level

    /** Toast text for a locked feature. */
    fun lockedText(f: Feature): String = "${f.label} terbuka di Level ${f.level}."

    /** Mini-games that open later: name to level. */
    val gameLevels: List<Pair<String, Int>> = listOf(
        "Kartu Kembar" to CARDS_LEVEL, "Mancing" to FISH_LEVEL,
        "Susun Balok" to BLOCKS_LEVEL, "Masak Kilat" to RUSH_LEVEL, "Ketuk Kepiting" to CRAB_LEVEL,
    )

    /** The next big thing to open (feature, game or theme) and its level; null when all is open. */
    fun nextUnlock(g: Game): Pair<String, Int>? {
        val lv = level(g)
        val all = Feature.entries.map { it.label to it.level } + gameLevels +
            Theme.entries.map { "Tema ${it.label}" to it.level }
        return all.filter { it.second > lv }.minByOrNull { it.second }
    }

    /** Features (with a one-line how-to) that open at exactly [level]. */
    fun featuresAt(level: Int): List<Feature> = Feature.entries.filter { it.level == level }

    /** Short list of what opens at [level]. */
    fun unlocksAt(level: Int): List<String> {
        val out = mutableListOf<String>()
        gameLevels.filter { it.second == level && it.first != "Mancing" && it.first != "Masak Kilat" }
            .forEach { out.add("Game ${it.first}") }
        Crop.entries.filter { it.level == level }.forEach { out.add("Benih ${it.label}") }
        Food.entries.filter { it.kind == FoodKind.GROCERY && it.level == level }.forEach { out.add(it.label) }
        Theme.entries.filter { it.level == level }.forEach { out.add("Tema ${it.label}") }
        if (level == FISH_LEVEL) out.add("Game Mancing")
        if (level == RUSH_LEVEL) out.add("Game Masak Kilat")
        if (3 + level <= Engine.MAX_PLOTS && level > 1) out.add("Petak kebun ke-${3 + level}")
        return out
    }

    fun maxPlots(g: Game): Int = min(Engine.MAX_PLOTS, 3 + level(g))

    // ---------- themes ----------

    fun accessories(t: Theme) = Accessory.entries.filter { it.theme == t }
    fun decors(t: Theme) = Decor.entries.filter { it.theme == t }
    fun themeSize(t: Theme) = accessories(t).size + decors(t).size
    fun themeOwned(g: Game, t: Theme) = accessories(t).count { it in g.owned } + decors(t).count { it in g.ownedDecor }
    fun themeOpen(g: Game, t: Theme?) = t == null || level(g) >= t.level

    /** Pays the bonus for every theme that just became complete. */
    fun checkThemeSets(g: Game) {
        for (t in Theme.entries) {
            if (t in g.themeSets) continue
            if (themeOwned(g, t) == themeSize(t)) {
                g.themeSets.add(t)
                g.coins += THEME_BONUS
                g.message = "Tema ${t.label} lengkap! +$THEME_BONUS koin, musik baru."
            }
        }
    }

    // ---------- daily streak ----------

    fun streakReward(day: Int): Int = listOf(10, 15, 20, 25, 30, 40, 60)[(day - 1).mod(7)]

    /** Called by the daily gift. Returns the coins given and adds a rare item on every 7th day. */
    fun applyStreak(g: Game, today: Int, yesterday: Int): String {
        g.streak = if (g.lastGiftDay == yesterday) g.streak + 1 else 1
        val coins = streakReward(g.streak)
        g.coins += coins
        var extra = ""
        if (g.streak % 7 == 0) {
            val o = randomThemeItem(g, Random(today.toLong()))
            if (o != null) {
                give(g, o)
                extra = " + hadiah langka: ${o.label}!"
            } else {
                g.coins += 50
                extra = " + 50 koin bonus!"
            }
        }
        return "Hari ke-${g.streak} berturut-turut: +$coins koin$extra"
    }

    private fun randomThemeItem(g: Game, rnd: Random): Offer? {
        val all = Accessory.entries.filter { it.theme != null && it !in g.owned }.map { Offer(it, null) } +
            Decor.entries.filter { it.theme != null && it !in g.ownedDecor }.map { Offer(null, it) }
        return if (all.isEmpty()) null else all[rnd.nextInt(all.size)]
    }

    private fun give(g: Game, o: Offer) {
        o.acc?.let { g.owned.add(it) }
        o.decor?.let { g.ownedDecor.add(it) }
        checkThemeSets(g)
    }

    // ---------- travelling merchant ----------

    private fun dayKey(c: Calendar) = c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)

    /** The hour (0..23) the merchant arrives today. */
    private fun arrivalHour(day: Int) = Random(day * 31L + 7).nextInt(9, 19)

    fun merchantHere(now: Long = System.currentTimeMillis()): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val h = arrivalHour(dayKey(c))
        return c.get(Calendar.HOUR_OF_DAY) in h until h + MERCHANT_HOURS
    }

    /** Real seconds until the merchant leaves (when here) or arrives (today / tomorrow). */
    fun merchantSeconds(now: Long = System.currentTimeMillis()): Long {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val h = arrivalHour(dayKey(c))
        val target = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val hour = c.get(Calendar.HOUR_OF_DAY)
        when {
            hour < h -> target.set(Calendar.HOUR_OF_DAY, h)
            hour < h + MERCHANT_HOURS -> target.set(Calendar.HOUR_OF_DAY, h + MERCHANT_HOURS)
            else -> {
                target.add(Calendar.DAY_OF_MONTH, 1)
                target.set(Calendar.HOUR_OF_DAY, arrivalHour(dayKey(target)))
            }
        }
        return ((target.timeInMillis - now) / 1000).coerceAtLeast(0)
    }

    private fun today(now: Long) = dayKey(Calendar.getInstance().apply { timeInMillis = now })
    private fun offerKey(o: Offer) = o.acc?.let { "A:${it.name}" } ?: "D:${o.decor?.name}"
    private fun owns(g: Game, o: Offer) = (o.acc != null && o.acc in g.owned) || (o.decor != null && o.decor in g.ownedDecor)

    /** True when [o] was bought from the merchant today (it stays on the cart as "sold"). */
    fun soldToday(g: Game, o: Offer, now: Long = System.currentTimeMillis()) =
        g.merchantDay == today(now) && offerKey(o) in g.merchantSold

    /** Today's three offers: theme items the player does not own yet (even locked ones), plus those bought today. */
    /** Today's theme items in the Supermarket: [clothes] true for accessories, false for decor. */
    fun offers(g: Game, clothes: Boolean, now: Long = System.currentTimeMillis()): List<Offer> {
        val rnd = Random(today(now).toLong() * 13 + if (clothes) 1 else 2)
        val all = if (clothes) Accessory.entries.filter { it.theme != null }.map { Offer(it, null) }
        else Decor.entries.filter { it.theme != null }.map { Offer(null, it) }
        return all.shuffled(rnd).filter { o -> !owns(g, o) || soldToday(g, o, now) }.take(3)
    }

    fun buyOffer(g: Game, o: Offer): Boolean {
        if (owns(g, o)) return false
        if (!themeOpen(g, o.theme)) { g.message = "${o.label} terbuka di Level ${o.theme?.level}."; return false }
        if (g.coins < o.price) { g.message = "Koinnya kurang. ${o.label} harganya ${o.price} koin."; return false }
        g.coins -= o.price
        val day = today(System.currentTimeMillis())
        if (g.merchantDay != day) {
            g.merchantDay = day
            g.merchantSold.clear()
        }
        g.merchantSold.add(offerKey(o))
        give(g, o)
        o.decor?.let { Engine.place(g, it) }
        addXp(g, 3)
        g.message = "${o.label} dibeli di Supermarket!"
        return true
    }

    // ---------- surprise box and letters ----------

    /** One game minute while awake: now and then a box appears at the door. */
    fun stepGift(g: Game) {
        if (g.giftBox) return
        g.giftTimer--
        if (g.giftTimer <= 0) {
            g.giftBox = true
            g.giftTimer = Random.nextInt(300, 600)
        }
    }

    /** Opens the box: coins, ingredients, or a letter (with a gift) from a pet that went adventuring. */
    fun openGift(g: Game): String {
        if (!g.giftBox) return ""
        g.giftBox = false
        addXp(g, 2)
        val memory = g.memories.randomOrNull()
        val roll = Random.nextInt(100)
        val text = when {
            memory != null && roll < 35 -> {
                val c = Random.nextInt(20, 41)
                g.coins += c
                "Surat dari ${memory.name} di ${memory.destination}: \"Aku baik-baik saja! Ini oleh-oleh.\" +$c koin"
            }
            roll < 60 -> {
                val c = Random.nextInt(10, 31)
                g.coins += c
                "Kotak kejutan berisi $c koin!"
            }
            roll < 90 -> {
                val pool = Food.entries.filter { (it.kind == FoodKind.GROCERY || it.kind == FoodKind.CROP) && it.level <= level(g) }
                val f = pool.random()
                Engine.give(g, f, 2)
                "Kotak kejutan berisi 2 ${f.label}!"
            }
            else -> {
                val o = randomThemeItem(g, Random)
                if (o != null) {
                    give(g, o)
                    "Wah, kotak langka! Isinya ${o.label}!"
                } else {
                    g.coins += 40
                    "Kotak kejutan berisi 40 koin!"
                }
            }
        }
        g.message = text
        return text
    }

    // ---------- birthday and album ----------

    fun snap(g: Game, title: String) {
        g.album.add(0, Photo(title, g.species, g.stage, g.form, (g.ageMinutes / (24 * 60)).toInt() + 1, System.currentTimeMillis()))
        while (g.album.size > 60) g.album.removeAt(g.album.size - 1)
    }

    /** Called every game minute while awake. */
    fun stepBirthday(g: Game) {
        if (g.birthdayDone || g.ageMinutes < BIRTHDAY_MIN) return
        g.birthdayDone = true
        g.coins += 50
        g.happy = (g.happy + 20).coerceAtMost(100.0)
        snap(g, "Ulang tahun ke-1 minggu")
        g.message = "Selamat ulang tahun, ${g.name}! Sudah seminggu bersamamu. +50 koin"
    }

    fun isBirthday(g: Game) = g.birthdayDone && g.ageMinutes in BIRTHDAY_MIN until BIRTHDAY_MIN + 24 * 60
}
