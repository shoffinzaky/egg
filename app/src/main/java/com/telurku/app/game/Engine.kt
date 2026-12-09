package com.telurku.app.game

import java.util.Calendar
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class Mood { SENANG, BIASA, SEDIH, SAKIT, TIDUR }

/** All game rules live here: the clock, the stats, and the player's actions. */
object Engine {
    // stage ends, in minutes of age
    const val HATCH_MIN = 1L
    const val BABY_END = 24L * 60
    const val CHILD_END = 72L * 60
    const val TEEN_END = 144L * 60
    const val ADULT_END = 312L * 60          // about 13 days in total

    const val RUNAWAY_AFTER_MIN = 12 * 60     // 12 hours of hunger or happiness at zero
    private const val POOP_EVERY_MIN = 240
    private const val MAX_CATCHUP_MIN = 20L * 24 * 60
    const val FAST_FACTOR = 60
    const val DAILY_GIFT = 20
    const val RETIRE_COINS = 50

    // energy per hour: sleeping (v5: much faster) and resting while the phone is put away
    const val SLEEP_ENERGY = 40.0
    const val SLEEP_ENERGY_BED = 55.0
    const val REST_ENERGY = 6.0
    /** A catch-up longer than this many real minutes means the phone was left alone. */
    const val IDLE_MIN = 10
    const val NAME_MAX = 12

    const val MAX_PLOTS = 8
    const val STALL_SLOTS = 4
    /** Price of each extra garden plot (plots 4..8). */
    val PLOT_PRICES = listOf(0, 0, 0, 40, 70, 110, 160, 220)
    const val MAX_POT = 4
    const val WISH_COINS = 15
    const val MISSION_BONUS = 25

    /** Fridge room per upgrade level, and the price of the next level. */
    val FRIDGE_SIZES = listOf(30, 45, 60, 80, 100)
    val FRIDGE_PRICES = listOf(60, 120, 200, 300)
    const val BIG_FRIDGE_BONUS = 10
    /** A known recipe makes this many portions (v13: one; a harvest gives two). */
    const val PORTIONS = 1
    /** Visits to the same friend's house per day. */
    const val VISITS_PER_DAY = 3
    const val RIDDLE_COINS = 40
    const val CLUE_PRICE = 5

    private val NAMES = listOf(
        "Mochi", "Bakpao", "Cimol", "Klepon", "Onde", "Tahu", "Kerupuk", "Serabi",
        "Cilok", "Dodol", "Lemper", "Getuk", "Kue Lumpur", "Bolu", "Wajik", "Combro",
    )

    fun isNight(hour: Int) = hour >= 22 || hour < 6

    /** Weather changes every 3 hours; the same for a given time on every run. */
    fun weatherAt(time: Long): Weather {
        val block = time / (3L * 60 * 60 * 1000)
        val roll = Random(block * 7919 + 13).nextInt(10)
        // rainy season: rain 4 in 10; dry season: rain 1 in 10
        return if (seasonAt(time) == Season.HUJAN) {
            when (roll) {
                in 0..2 -> Weather.CERAH
                in 3..5 -> Weather.BERAWAN
                else -> Weather.HUJAN
            }
        } else {
            when (roll) {
                in 0..6 -> Weather.CERAH
                in 7..8 -> Weather.BERAWAN
                else -> Weather.HUJAN
            }
        }
    }

    const val SEASON_DAYS = 7

    /** Local day number; weeks counted from it start on Monday (1 Jan 1970 was a Thursday). */
    private fun weekDay(time: Long): Long {
        val offset = java.util.TimeZone.getDefault().getOffset(time)
        return (time + offset) / (24L * 60 * 60 * 1000) + 3
    }

    fun seasonAt(time: Long): Season =
        if ((weekDay(time) / SEASON_DAYS) % 2 == 0L) Season.HUJAN else Season.KEMARAU

    /** Days until the season changes (1 = it changes tomorrow). */
    fun seasonDaysLeft(time: Long): Int = (SEASON_DAYS - (weekDay(time) % SEASON_DAYS)).toInt()

    /** Extra harvest for a crop picked in its own season. */
    fun seasonBonus(c: Crop, time: Long = System.currentTimeMillis()): Int =
        if (c.season != null && c.season == seasonAt(time)) 1 else 0

    /** Today's special event, if any. Holidays win over the weekend. */
    fun eventAt(time: Long): GameEvent? {
        val c = Calendar.getInstance().apply { timeInMillis = time }
        val month = c.get(Calendar.MONTH) + 1
        val day = c.get(Calendar.DAY_OF_MONTH)
        val dow = c.get(Calendar.DAY_OF_WEEK)
        return when {
            month == 1 && day == 1 -> GameEvent.TAHUN_BARU
            month == 8 && day == 17 -> GameEvent.KEMERDEKAAN
            dow == Calendar.SATURDAY || dow == Calendar.SUNDAY -> GameEvent.AKHIR_PEKAN
            month == 12 -> GameEvent.LIBURAN
            else -> null
        }
    }

    fun nowHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    /** A brand new game: one random egg. */
    fun newGame(): Game = Game().also { layEgg(it, bonus = 0) }

    /** Runs the clock from the last save up to [now], one minute at a time. */
    fun advance(g: Game, now: Long = System.currentTimeMillis()) {
        if (g.retired) {
            g.lastUpdate = now
            return
        }
        val elapsed = (now - g.lastUpdate) / 60_000L
        if (elapsed <= 0) { checkTrip(g, now); return }
        // fast mode: 60 game minutes per real minute; the day/night clock stays real
        val factor = if (g.fastMode) FAST_FACTOR else 1
        val wanted = elapsed * factor
        val steps = min(wanted, MAX_CATCHUP_MIN)
        // the phone was put away: the pet rests and gains a little energy instead of losing it
        val resting = elapsed >= IDLE_MIN
        val cal = Calendar.getInstance().apply { timeInMillis = g.lastUpdate }
        for (i in 0 until steps) {
            cal.add(Calendar.SECOND, 60 / factor)
            stepGarden(g, cal.timeInMillis)
            step(g, cal.get(Calendar.HOUR_OF_DAY), cal.timeInMillis, resting)
            if (g.retired) break
        }
        g.lastUpdate = if (wanted > steps || g.retired) now else g.lastUpdate + elapsed * 60_000L
        checkTrip(g, now)
        refreshMissions(g, now)
        refreshRiddle(g, now)
    }

    /** Brings the pet home the moment its trip time is over (not only on whole minutes). */
    fun checkTrip(g: Game, now: Long = System.currentTimeMillis()) {
        if (g.exploring != null && !g.retired && !g.runaway && now >= g.tripEndsAt) finishTrip(g)
    }

    /** Real seconds until the pet is back from its trip. */
    fun tripSecondsLeft(g: Game, now: Long = System.currentTimeMillis()): Long =
        if (g.exploring == null) 0 else ((g.tripEndsAt - now + 999) / 1000).coerceAtLeast(0)

    /** 0..1, how far along the current trip is. */
    fun tripProgress(g: Game, now: Long = System.currentTimeMillis()): Float {
        if (g.exploring == null || g.tripLength <= 0) return 0f
        return (1f - (g.tripEndsAt - now).toFloat() / g.tripLength).coerceIn(0f, 1f)
    }

    /** "12:05" or "1:02:05". */
    fun clock(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds / 60) % 60
        val sec = seconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
    }

    private fun stepGarden(g: Game, time: Long) {
        val rain = weatherAt(time) == Weather.HUJAN
        for (p in g.plots) {
            if (p.crop == null || p.ready) continue
            p.grown += if (p.watered || rain) 1.5 else 1.0
        }
    }

    private fun step(g: Game, hour: Int, time: Long, resting: Boolean) {
        if (g.runaway) return
        g.ageMinutes++

        // on a trip: only gets a little hungry, no mess, no neglect
        if (g.exploring != null) {
            g.hunger = (g.hunger - 3.5 / 60.0).coerceIn(0.0, 100.0)
            if (time >= g.tripEndsAt) finishTrip(g)
            if (g.ageMinutes >= g.stageEndsAtMinutes) grow(g)
            return
        }

        if (g.stage == Stage.TELUR) {
            if (g.ageMinutes >= HATCH_MIN) hatch(g)
            return
        }

        val night = isNight(hour)
        val r = 1.0 / 60.0
        if (g.asleep) {
            g.energy += (if (Decor.KASUR in g.placedDecor) SLEEP_ENERGY_BED else SLEEP_ENERGY) * r
            if (!night && g.energy >= 100) {
                g.asleep = false
                g.message = "${g.name} bangun. Selamat pagi!"
            }
        } else {
            val t = g.trait
            val weatherMood = when (weatherAt(time)) {
                Weather.HUJAN -> if (t == Trait.CERIA) 1.0 else 1.25
                Weather.CERAH -> 0.9
                Weather.BERAWAN -> 1.0
            }
            val toy = (if (Decor.BOLA in g.placedDecor) 0.85 else 1.0) * (if (Decor.AKUARIUM in g.placedDecor) 0.9 else 1.0)
            val plant = if (Decor.TANAMAN in g.placedDecor) 0.8 else 1.0
            g.hunger -= 7 * t.hungerRate * r
            g.happy -= 5 * t.happyRate * r * (if (g.sick) 2 else 1) * weatherMood * toy
            if (resting) g.energy += REST_ENERGY * r
            else g.energy -= 4 * t.energyRate * r * (if (night) 2 else 1)
            g.clean -= (3 * t.cleanRate * plant + 4 * g.poops) * r

            g.poopTimer++
            if (g.poopTimer >= POOP_EVERY_MIN) {
                g.poopTimer = 0
                if (g.poops < 5) {
                    g.poops++
                    g.message = "${g.name} pup. Ayo dibersihkan!"
                }
            }

            val bad = g.hunger <= 0 || g.clean <= 15 || g.poops >= 3 || g.energy <= 0
            if (bad) g.health -= 5 * r else if (!g.sick) g.health += 2 * r
            if (g.sick) g.health -= 3 * r
            if (g.energy <= 0) g.happy -= 3 * r

            if (!g.sick && g.health < 40) {
                g.sick = true
                g.careMistakes++
                g.message = "${g.name} sakit! Beri obat di Mandi."
            }

            stepWish(g)
            Meta.stepGift(g)
            Meta.stepBirthday(g)

            if (g.hunger <= 0 || g.happy <= 0) {
                g.neglectMinutes++
                if (g.neglectMinutes == 1) g.careMistakes++
            } else {
                g.neglectMinutes = 0
            }
        }
        clamp(g)

        if (!g.asleep && g.energy <= 0) {
            g.asleep = true
            g.careMistakes++
            g.message = "${g.name} ketiduran karena kecapekan."
        }

        if (g.neglectMinutes >= RUNAWAY_AFTER_MIN || g.health <= 0) {
            runAway(g)
            return
        }

        if (g.ageMinutes >= g.stageEndsAtMinutes) grow(g)
    }

    /** Now and then the pet wishes for a food; fulfilling it gives coins and joy. */
    private fun stepWish(g: Game) {
        if (g.wish != null) {
            g.wishLeft--
            if (g.wishLeft <= 0) {
                g.wish = null
                g.wishCooldown = 120
            }
            return
        }
        g.wishCooldown--
        if (g.wishCooldown > 0 || g.stage == Stage.TELUR) return
        val known = g.recipes.map { it.dish }
        val pool = listOf(Food.BUAH, Food.IKAN, Food.KUE, Food.ES_KRIM, Food.WORTEL, Food.STROBERI, Food.TOMAT) + known + known
        g.wish = pool.random()
        g.wishLeft = 6 * 60
        g.message = "${g.name} kepingin ${g.wish?.label}! Lihat gelembung di atas kepalanya."
    }

    private fun clamp(g: Game) {
        g.hunger = g.hunger.coerceIn(0.0, 100.0)
        g.happy = g.happy.coerceIn(0.0, 100.0)
        g.energy = g.energy.coerceIn(0.0, 100.0)
        g.clean = g.clean.coerceIn(0.0, 100.0)
        g.health = g.health.coerceIn(0.0, 100.0)
    }

    private fun hatch(g: Game) {
        g.stage = Stage.BAYI
        g.hunger = 70.0; g.happy = 80.0; g.energy = 90.0; g.clean = 100.0; g.health = 100.0
        g.message = "Telurnya menetas! Ternyata seekor ${g.species.label}: ${g.name}!"
        g.discovered.add(g.species.name)
        Meta.snap(g, "Menetas!")
    }

    private fun grow(g: Game) {
        when (g.stage) {
            Stage.TELUR -> hatch(g)
            Stage.BAYI -> {
                g.stage = Stage.ANAK
                g.message = "${g.name} tumbuh jadi anak-anak!"
                Meta.snap(g, "Jadi anak-anak")
            }
            Stage.ANAK -> {
                g.stage = Stage.REMAJA
                g.message = "${g.name} sekarang remaja!"
                Meta.snap(g, "Jadi remaja")
            }
            Stage.REMAJA -> {
                g.stage = Stage.DEWASA
                g.form = decideForm(g)
                g.discovered.add("${g.species.name}:${g.form.name}")
                Meta.snap(g, "Dewasa: ${g.form.label}")
                g.message = when (g.form) {
                    Form.BINTANG -> "Luar biasa! ${g.name} dewasa jadi ${g.species.label} Bintang!"
                    Form.GEMBUL -> "${g.name} dewasa jadi ${g.species.label} Gembul. Kebanyakan kue, nih!"
                    Form.BIASA -> "${g.name} sudah dewasa!"
                }
            }
            Stage.DEWASA -> retire(g)
        }
    }

    fun decideForm(g: Game): Form {
        val score = g.careMistakes + g.runawayCount * 3
        return when {
            g.snacks >= 8 && g.snacks > g.meals * 0.6 -> Form.GEMBUL
            score <= 3 -> Form.BINTANG
            else -> Form.BIASA
        }
    }

    private fun runAway(g: Game) {
        g.runaway = true
        g.asleep = false
        g.neglectMinutes = 0
        g.message = runawayLetter(g)
    }

    fun runawayLetter(g: Game): String = when (g.trait) {
        Trait.RAKUS -> "\"Aku cari makan sendiri aja!\" - ${g.name}"
        Trait.PEMALAS -> "\"Aku mau cari tempat tidur yang lebih empuk...\" - ${g.name}"
        Trait.CERIA -> "\"Aku main di luar dulu ya, kamu sibuk terus...\" - ${g.name}"
        Trait.MANJA -> "\"Kamu lupa sama aku ya? Aku pergi dulu!\" - ${g.name}"
        Trait.JOROK -> "\"Aku main lumpur di rawa dulu ya!\" - ${g.name}"
    }

    private fun retire(g: Game) {
        if (g.exploring != null) finishTrip(g)
        if (g.runawayCount == 0) g.loyalRetired = true
        g.retired = true
        g.asleep = false
        val days = (g.ageMinutes / (24 * 60)).toInt()
        g.memories.add(0, Memory(g.name, g.species, g.form, g.trait, days, g.trait.destination))
        Meta.snap(g, "Berangkat bertualang")
        g.coins += RETIRE_COINS
        g.message = "${g.name} sudah besar dan berangkat bertualang ke ${g.trait.destination}! " +
            "Dia meninggalkan hadiah $RETIRE_COINS koin."
    }

    fun bringBack(g: Game) {
        g.runaway = false
        g.runawayCount++
        g.careMistakes += 2
        g.hunger = max(g.hunger, 50.0)
        g.happy = max(g.happy, 50.0)
        g.health = max(g.health, 60.0)
        g.sick = false
        g.neglectMinutes = 0
        g.lastUpdate = System.currentTimeMillis()
        g.message = "Ketemu! ${g.name} mau pulang lagi. Rawat baik-baik, ya."
    }

    /** Lays the next egg. A pet raised well gives a better chance of a rare egg. */
    fun nextEgg(g: Game) {
        val bonus = when {
            g.stage != Stage.DEWASA -> 0
            g.form == Form.BINTANG -> 2
            g.form == Form.BIASA -> 1
            else -> 0
        } - g.runawayCount
        g.generation++
        layEgg(g, max(0, bonus))
    }

    private fun layEgg(g: Game, bonus: Int) {
        val wSuper = 1 + bonus
        val wLangka = 5 + bonus * 4
        val wJarang = 25 + bonus * 8
        val wBiasa = max(30, 100 - wLangka - wJarang)
        val roll = Random.nextInt(wBiasa + wJarang + wLangka + wSuper)
        val rarity = when {
            roll < wSuper -> Rarity.SUPER
            roll < wSuper + wLangka -> Rarity.LANGKA
            roll < wSuper + wLangka + wJarang -> Rarity.JARANG
            else -> Rarity.BIASA
        }
        g.species = Species.entries.filter { it.rarity == rarity }.random()
        // the pattern on the shell is a hint that is right most of the time
        g.eggRarity = if (rarity == Rarity.SUPER || Random.nextInt(100) < 80) rarity
            else Rarity.entries.filter { it != Rarity.SUPER }.random()
        g.trait = Trait.entries.random()
        g.name = NAMES.random()
        g.stage = Stage.TELUR
        g.form = Form.BIASA
        g.ageMinutes = 0
        g.hunger = 80.0; g.happy = 80.0; g.energy = 100.0; g.clean = 100.0; g.health = 100.0
        g.poops = 0; g.poopTimer = 0
        g.sick = false; g.asleep = false
        g.careMistakes = 0; g.meals = 0; g.snacks = 0; g.runawayCount = 0; g.neglectMinutes = 0
        g.birthdayDone = false
        g.runaway = false; g.retired = false
        g.lastUpdate = System.currentTimeMillis()
        g.message = when (g.eggRarity) {
            Rarity.SUPER -> "Telur pelangi?! Belum pernah ada yang seperti ini..."
            Rarity.LANGKA -> "Telur berkilau terdampar di pantai! Sepertinya langka..."
            Rarity.JARANG -> "Telur bertotol terdampar di pantai. Isinya apa, ya?"
            Rarity.BIASA -> "Sebuah telur terdampar di pantai. Tunggu sebentar..."
        }
    }

    // ---------- player actions: each returns false when the action is refused ----------

    private fun busy(g: Game): Boolean {
        if (g.exploring != null) {
            g.message = "${g.name} sedang ${awayText(g)}."
            return true
        }
        return g.stage == Stage.TELUR || g.runaway || g.retired
    }

    /** How many of [food] the pet can get now: pantry stock, or "buy at feeding" for FEED food. */
    fun stock(g: Game, food: Food): Int = g.pantry[food] ?: 0

    fun feed(g: Game, food: Food): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        if (!food.edible) { g.message = "${food.label} harus dimasak dulu di dapur."; return false }
        val full = if (food.snack) 98 else 95
        if (g.hunger >= full) { g.message = "${g.name} sudah kenyang!"; return false }
        if (stock(g, food) > 0) {
            take(g, food, 1)
        } else if (food.buyable) {
            if (g.coins < food.price) { g.message = "Koinnya kurang. ${food.label} harganya ${food.price} koin."; return false }
            g.coins -= food.price
        } else {
            g.message = "Stok ${food.label} habis."
            return false
        }
        g.totalMeals++
        // food you cooked yourself is worth more than bought food
        Meta.addXp(g, if (food.dish) 5 else 2)
        g.hunger += food.hunger
        g.happy += food.happy + (if (g.trait == Trait.RAKUS) 6 else 0) + (if (food.dish) 5 else 0)
        g.health += food.health
        if (food.snack) g.snacks++ else g.meals++
        val liked = taste(g, food)
        if (liked != 0) g.tasteKnown.add(food)
        g.happy += if (liked > 0) 10 else if (liked < 0) -5 else 0
        g.message = when (food) {
            Food.NASI -> "Nyam nyam! ${g.name} makan nasi."
            Food.BUAH -> "Segar! ${g.name} makan buah."
            Food.IKAN -> "Ikan bakar! ${g.name} kenyang sekali."
            Food.KUE -> "Kue! ${g.name} senang sekali."
            Food.ES_KRIM -> "Es krim! ${g.name} kegirangan."
            Food.GOSONG -> "Hmm... gosong. ${g.name} memaksakan diri makan."
            else -> if (food.dish) "${food.label} buatanmu! ${g.name} makan dengan lahap." else "${g.name} makan ${food.label}."
        }
        if (liked > 0) g.message = "${food.label} favorit ${g.name}! Senang sekali."
        if (liked < 0) g.message = "${g.name} kurang suka ${food.label}..."
        if (g.riddle == food && !g.riddleDone) {
            g.riddleDone = true
            g.riddlesSolved++
            g.coins += RIDDLE_COINS
            g.happy += 20
            Meta.addXp(g, 15)
            g.message = "Tebakanmu benar: ${food.label}! +$RIDDLE_COINS koin"
        }
        if (g.wish == food) {
            g.wish = null
            g.wishCooldown = 150
            g.wishesDone++
            g.coins += WISH_COINS
            g.happy += 15
            g.message = "Hore, ${food.label}! Keinginan ${g.name} terpenuhi. +$WISH_COINS koin"
        }
        clamp(g)
        return true
    }

    /** Gives the daily coin gift once per calendar day. Returns true when given. */
    fun claimDailyGift(g: Game, now: Long = System.currentTimeMillis()): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val day = c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)
        if (day == g.lastGiftDay) return false
        val y = Calendar.getInstance().apply { timeInMillis = now; add(Calendar.DAY_OF_MONTH, -1) }
        val yesterday = y.get(Calendar.YEAR) * 10000 + (y.get(Calendar.MONTH) + 1) * 100 + y.get(Calendar.DAY_OF_MONTH)
        val streakText = Meta.applyStreak(g, day, yesterday)
        g.lastGiftDay = day
        val event = eventAt(now)
        val amount = when (event) {
            GameEvent.TAHUN_BARU, GameEvent.KEMERDEKAAN -> 100
            GameEvent.AKHIR_PEKAN -> DAILY_GIFT * 2
            GameEvent.LIBURAN -> DAILY_GIFT + 10
            null -> DAILY_GIFT
        }
        g.coins += amount
        g.message = when (event) {
            GameEvent.TAHUN_BARU -> "Selamat Tahun Baru! Hadiah spesial $amount koin!"
            GameEvent.KEMERDEKAAN -> "Merdeka! Hadiah Hari Kemerdekaan $amount koin!"
            GameEvent.AKHIR_PEKAN -> "Akhir pekan! Hadiah harian dobel: $amount koin."
            GameEvent.LIBURAN -> "Bulan liburan! Hadiah harian $amount koin."
            null -> "Hadiah harian: $amount koin!"
        } + " " + streakText
        return true
    }

    fun buy(g: Game, a: Accessory): Boolean {
        if (a in g.owned) return false
        if (!Meta.themeOpen(g, a.theme)) { g.message = "Tema ${a.theme?.label} terbuka di Level ${a.theme?.level}."; return false }
        if (g.coins < a.price) { g.message = "Koinnya kurang. ${a.label} harganya ${a.price} koin."; return false }
        g.coins -= a.price
        g.owned.add(a)
        if (a.outfit) g.outfit = a else g.equipped = a
        Meta.addXp(g, 2)
        g.message = "${a.label} dibeli dan langsung dipakai!"
        Meta.checkThemeSets(g)
        return true
    }

    fun buyDecor(g: Game, d: Decor): Boolean {
        if (d in g.ownedDecor) return false
        if (!Meta.themeOpen(g, d.theme)) { g.message = "Tema ${d.theme?.label} terbuka di Level ${d.theme?.level}."; return false }
        if (g.coins < d.price) { g.message = "Koinnya kurang. ${d.label} harganya ${d.price} koin."; return false }
        g.coins -= d.price
        g.ownedDecor.add(d)
        place(g, d)
        Meta.addXp(g, 2)
        g.message = "${d.label} dibeli dan langsung dipasang!"
        Meta.checkThemeSets(g)
        return true
    }

    /** Puts a decoration in the room. Walls and rugs replace the one already there. */
    fun place(g: Game, d: Decor) {
        if (d !in g.ownedDecor) return
        if (d.slot == DecorSlot.DINDING || d.slot == DecorSlot.KARPET || d.slot == DecorSlot.RUMAH) g.placedDecor.removeAll { it.slot == d.slot }
        g.placedDecor.add(d)
        g.message = "${d.label} dipasang."
    }

    fun unplace(g: Game, d: Decor) {
        g.placedDecor.remove(d)
        g.message = "${d.label} dilepas."
    }

    fun wear(g: Game, a: Accessory?) {
        if (a != null && a !in g.owned) return
        if (a?.outfit == true) g.outfit = a else g.equipped = a
        g.message = if (a == null) "Aksesori dilepas." else "${g.name} memakai ${a.label}."
    }

    fun takeOff(g: Game, a: Accessory) {
        if (g.outfit == a) g.outfit = null
        if (g.equipped == a) g.equipped = null
        g.message = "${a.label} dilepas."
    }

    fun bathe(g: Game): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        g.clean = 100.0
        g.totalBaths++
        Meta.addXp(g, 3)
        g.happy += if (g.trait == Trait.JOROK) -3 else 6
        clamp(g)
        g.message = "${g.name} sudah bersih, kering, dan wangi!"
        return true
    }

    /** Can the bath start now? Sets a message when not. */
    fun canBathe(g: Game): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        if (g.clean >= 90) { g.message = "${g.name} masih bersih, belum perlu mandi."; return false }
        return true
    }

    /** Sweeps one poop off the bedroom floor. */
    fun cleanPoop(g: Game): Boolean {
        if (g.poops <= 0) return false
        g.poops--
        Meta.addXp(g, 1)
        g.clean += 8
        clamp(g)
        g.message = if (g.poops == 0) "Lantai kamar bersih lagi!" else "Satu dibersihkan. Masih ada ${g.poops}."
        return true
    }

    fun toggleSleep(g: Game): Boolean {
        if (busy(g)) return false
        g.asleep = !g.asleep
        g.message = if (g.asleep) "Lampu dimatikan. Selamat tidur, ${g.name}." else "Lampu dinyalakan. ${g.name} bangun."
        return true
    }

    fun medicine(g: Game): Boolean {
        if (busy(g)) return false
        if (!g.sick) { g.message = "${g.name} sehat, tidak perlu obat."; return false }
        g.sick = false
        g.health = max(g.health, 60.0)
        g.happy -= 10
        clamp(g)
        g.message = "Obatnya pahit, tapi ${g.name} sudah sembuh! Jaga makan dan kebersihannya, ya."
        return true
    }

    fun canPlay(g: Game): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        if (g.energy < 15) { g.message = "${g.name} capek. Tidurkan dulu, ya."; return false }
        return true
    }

    private fun afterGame(g: Game, happy: Double, coins: Int) {
        g.happy += happy
        g.energy -= 12
        g.hunger -= 5
        g.coins += coins
        g.gamesPlayed++
        Meta.addXp(g, 4)
        clamp(g)
    }

    fun finishCatch(g: Game, caught: Int) {
        afterGame(g, caught * 3.0, caught)
        if (caught > g.bestCatch) g.bestCatch = caught
        g.message = (if (caught >= 10) "Hebat! ${g.name} menangkap $caught buah!" else "${g.name} menangkap $caught buah.") +
            " +$caught koin"
    }

    fun finishGuess(g: Game, correct: Int, rounds: Int) {
        if (correct > g.bestGuess) g.bestGuess = correct
        val coins = correct * 3
        afterGame(g, correct * 6.0, coins)
        g.message = "Tebak Arah: benar $correct dari $rounds. +$coins koin"
    }

    fun finishJump(g: Game, jumped: Int) {
        afterGame(g, jumped * 2.5, jumped)
        if (jumped > g.bestJump) g.bestJump = jumped
        g.message = "${g.name} melompati $jumped batu! +$jumped koin"
    }

    fun finishBlocks(g: Game, lines: Int) {
        val coins = lines * 2
        afterGame(g, 5.0 + lines * 3.0, coins)
        if (lines > g.bestLines) g.bestLines = lines
        g.message = "Susun Balok: $lines baris dihapus. +$coins koin"
    }

    fun finishCards(g: Game, pairs: Int, moves: Int, allFound: Boolean) {
        val coins = if (allFound) (24 - moves).coerceIn(6, 16) else pairs
        afterGame(g, pairs * 3.0, coins)
        if (allFound && (g.bestCardMoves == 0 || moves < g.bestCardMoves)) g.bestCardMoves = moves
        g.message = if (allFound) "Semua kartu kembar ketemu dalam $moves langkah! +$coins koin"
        else "Kartu Kembar: $pairs pasang ketemu. +$coins koin"
    }

    fun finishCrab(g: Game, hits: Int) {
        val coins = (hits + 1) / 2
        afterGame(g, hits * 1.5, coins)
        if (hits > g.bestCrab) g.bestCrab = hits
        g.message = "${g.name} mengusir $hits kepiting! +$coins koin"
    }

    fun finishFish(g: Game, fish: Int, rare: Int) {
        val coins = fish + rare * 4
        afterGame(g, fish * 2.0 + rare * 4, coins)
        if (fish > g.bestFish) g.bestFish = fish
        if (fish > 0) give(g, Food.IKAN, minOf(3, (fish + 2) / 3))
        g.message = "Mancing: $fish ikan" + (if (rare > 0) ", $rare ikan langka" else "") + ". +$coins koin" +
            if (fish > 0) ", ikan masuk dapur." else "."
    }

    fun finishRush(g: Game, served: Int, tips: Int) {
        val coins = served * 3 + tips
        afterGame(g, served * 3.0, coins)
        if (served > g.bestRush) g.bestRush = served
        g.message = "Masak Kilat: $served pelanggan puas. +$coins koin"
    }

    // ---------- name, cooking, selling ----------

    fun rename(g: Game, newName: String): Boolean {
        val n = newName.trim().split(' ').filter { it.isNotEmpty() }.joinToString(" ")
        if (n.isEmpty()) { g.message = "Namanya tidak boleh kosong."; return false }
        if (n.length > NAME_MAX) { g.message = "Nama maksimal $NAME_MAX huruf."; return false }
        val old = g.name
        g.name = n
        g.message = if (old == n) "Namanya tetap $n." else "Mulai sekarang $old dipanggil $n!"
        return true
    }

    fun hasIngredients(g: Game, needs: Map<Food, Int>): Boolean = needs.all { (f, n) -> (g.pantry[f] ?: 0) >= n }

    fun canCook(g: Game, r: Recipe): Boolean = r in g.recipes && hasIngredients(g, r.needs) && g.cookFood == null && g.exploring == null

    /** Nobody cooks while the pet is out (on a trip or at a friend's house). Sets the message. */
    fun cookAway(g: Game): Boolean {
        if (g.exploring == null) return false
        g.message = "${g.name} sedang pergi. Masak nanti, ya."
        return true
    }

    // ---------- fridge ----------

    fun fridgeCap(g: Game): Int =
        FRIDGE_SIZES[g.fridgeLevel.coerceIn(0, FRIDGE_SIZES.size - 1)] + if (Decor.KULKAS in g.placedDecor) BIG_FRIDGE_BONUS else 0

    fun fridgeUsed(g: Game): Int = g.pantry.values.sum()

    fun fridgeSpace(g: Game): Int = (fridgeCap(g) - fridgeUsed(g)).coerceAtLeast(0)

    /** Price of the next fridge upgrade, or 0 when it is the biggest. */
    fun fridgeUpgradePrice(g: Game): Int = FRIDGE_PRICES.getOrElse(g.fridgeLevel) { 0 }

    fun upgradeFridge(g: Game): Boolean {
        val price = fridgeUpgradePrice(g)
        if (price <= 0) return false
        if (g.coins < price) { g.message = "Koin kurang. Perlu $price koin."; return false }
        g.coins -= price
        g.fridgeLevel++
        Meta.addXp(g, 3)
        g.message = "Kulkas lebih besar! Muat ${fridgeCap(g)}."
        return true
    }

    /** Throws one of [f] away to make room. */
    fun discard(g: Game, f: Food): Boolean {
        if ((g.pantry[f] ?: 0) <= 0) return false
        take(g, f, 1)
        g.message = "1 ${f.label} dibuang."
        return true
    }

    // ---------- cooking (takes 1-3 real minutes) ----------

    /** Real cooking time: more ingredients, longer. */
    fun cookMillis(g: Game, ingredients: Int): Long {
        val sec = when {
            ingredients <= 1 -> 60
            ingredients == 2 -> 90
            ingredients == 3 -> 120
            else -> 180
        }
        val factor = if (g.fastMode) FAST_FACTOR else 1
        return sec * 1000L / factor
    }

    fun cooking(g: Game): Boolean = g.cookFood != null

    fun cookReady(g: Game, now: Long = System.currentTimeMillis()): Boolean = g.cookFood != null && now >= g.cookEndsAt

    fun cookSecondsLeft(g: Game, now: Long = System.currentTimeMillis()): Long =
        if (g.cookFood == null) 0 else ((g.cookEndsAt - now + 999) / 1000).coerceAtLeast(0)

    fun cookProgress(g: Game, now: Long = System.currentTimeMillis()): Float {
        if (g.cookFood == null || g.cookLength <= 0) return 0f
        return (1f - (g.cookEndsAt - now).toFloat() / g.cookLength).coerceIn(0f, 1f)
    }

    private fun putInPot(g: Game, counts: Map<Food, Int>, r: Recipe?, mixed: Boolean) {
        for ((f, n) in counts) take(g, f, n)
        g.cookUsed.clear()
        g.cookUsed.putAll(counts)
        g.cookRecipe = r
        g.cookFood = r?.dish ?: Food.GOSONG
        g.cookCount = if (r != null) PORTIONS else 1
        g.cookMixed = mixed
        g.cookLength = cookMillis(g, counts.values.sum())
        g.cookEndsAt = System.currentTimeMillis() + g.cookLength
    }

    /** Starts cooking a recipe from the menu book. */
    fun cook(g: Game, r: Recipe): Boolean {
        if (cookAway(g)) return false
        if (g.cookFood != null) { g.message = "Panci masih dipakai."; return false }
        if (r !in g.recipes) { g.message = "Resep ${r.dish.label} belum ditemukan."; return false }
        if (!hasIngredients(g, r.needs)) {
            g.message = "Bahan ${r.dish.label} kurang."
            return false
        }
        putInPot(g, r.needs, r, false)
        g.message = "${r.dish.label} dimasak. Tunggu ${clock(g.cookLength / 1000)}."
        return true
    }

    /** The result of putting [pot] ingredients together: the recipe that matches exactly, if any. */
    fun match(pot: List<Food>): Recipe? {
        val counts = pot.groupingBy { it }.eachCount()
        return Recipe.entries.firstOrNull { it.needs == counts }
    }

    /** Puts a free mix in the pot. What comes out is a surprise (burnt when nothing matches). */
    fun experiment(g: Game, pot: List<Food>): Boolean {
        if (pot.isEmpty()) return false
        if (cookAway(g)) return false
        if (g.cookFood != null) { g.message = "Panci masih dipakai."; return false }
        val counts = pot.groupingBy { it }.eachCount()
        if (!hasIngredients(g, counts)) { g.message = "Bahannya kurang."; return false }
        putInPot(g, counts, match(pot), true)
        g.message = "Diracik... tunggu ${clock(g.cookLength / 1000)}."
        return true
    }

    /** Stops the cooking before it is done: the ingredients go back into the fridge. */
    fun cancelCook(g: Game, now: Long = System.currentTimeMillis()): Boolean {
        if (g.cookFood == null || now >= g.cookEndsAt) return false
        // saves from before v10 did not keep the pot; a recipe still says what went in
        val back = g.cookUsed.ifEmpty { g.cookRecipe?.needs ?: emptyMap() }
        for ((f, n) in back) give(g, f, n)
        clearPot(g)
        g.message = if (back.isEmpty()) "Masak dibatalkan." else "Masak dibatalkan. Bahan kembali ke kulkas."
        return true
    }

    private fun clearPot(g: Game) {
        g.cookFood = null
        g.cookRecipe = null
        g.cookCount = 0
        g.cookMixed = false
        g.cookEndsAt = 0
        g.cookLength = 0
        g.cookUsed.clear()
    }

    /** What came out of the pot. [isNew]: a recipe found for the first time. */
    data class CookResult(val food: Food, val count: Int, val isNew: Boolean, val secret: Boolean)

    /** Takes the finished food out of the pot into the fridge. */
    fun collectCook(g: Game, now: Long = System.currentTimeMillis()): CookResult? {
        val f = g.cookFood ?: return null
        if (now < g.cookEndsAt) return null
        val n = g.cookCount.coerceAtLeast(1)
        if (fridgeSpace(g) < n) { g.message = "Kulkas penuh. Buang atau jual dulu."; return null }
        val r = g.cookRecipe
        give(g, f, n)
        clearPot(g)
        g.cooks++
        if (r != null && f.dish) g.cookedDishes.add(f)
        if (r != null && r.needs.keys.any { it.kind == FoodKind.PREP || it == Food.NASI }) g.twoStepCooks++
        val isNew = r != null && g.recipes.add(r)
        Meta.addXp(g, if (isNew) 15 else 4)
        g.message = when {
            r == null -> "Ups, gosong. Coba campuran lain!"
            isNew -> "Resep baru: ${f.label}!"
            else -> "${f.label} masuk kulkas."
        }
        return CookResult(f, n, isNew, r?.secret == true)
    }

    // ---------- supermarket ----------

    private fun superKey(now: Long): Int = dayKey(now)

    /** How many of [f] the supermarket still has today. */
    fun stockLeft(g: Game, f: Food, now: Long = System.currentTimeMillis()): Int {
        val bought = if (g.superDay == superKey(now)) g.superBought[f] ?: 0 else 0
        return (f.stock - bought).coerceAtLeast(0)
    }

    fun buyGrocery(g: Game, f: Food, n: Int, now: Long = System.currentTimeMillis()): Boolean {
        val cost = f.price * n
        if (n <= 0 || f.price <= 0) return false
        if (Meta.level(g) < f.level) { g.message = "${f.label} terbuka di Level ${f.level}."; return false }
        if (n > stockLeft(g, f, now)) { g.message = "Stok ${f.label} habis. Datang besok."; return false }
        if (n > fridgeSpace(g)) { g.message = "Kulkas penuh. Sisa tempat ${fridgeSpace(g)}."; return false }
        if (g.coins < cost) { g.message = "Koin kurang. $n ${f.label} = $cost koin."; return false }
        val day = superKey(now)
        if (g.superDay != day) {
            g.superDay = day
            g.superBought.clear()
        }
        g.superBought[f] = (g.superBought[f] ?: 0) + n
        g.coins -= cost
        give(g, f, n)
        g.groceries += n
        Meta.addXp(g, 1)
        g.message = "Beli $n ${f.label}. Masuk kulkas."
        return true
    }

    /** Coins a buyer pays for [n] of [f] at the given price. */
    fun stallPrice(f: Food, n: Int, level: PriceLevel): Int = kotlin.math.ceil(f.sell * n * level.mult).toInt().coerceAtLeast(1)

    /** Puts goods on a stall shelf; a buyer comes after a while (longer when pricier). */
    fun listItem(g: Game, slot: Int, f: Food, n: Int, level: PriceLevel, now: Long = System.currentTimeMillis()): Boolean {
        val s = g.stall.getOrNull(slot) ?: return false
        if (s.food != null || f.sell <= 0 || n <= 0 || (g.pantry[f] ?: 0) < n) return false
        take(g, f, n)
        val factor = if (g.fastMode) FAST_FACTOR else 1
        val wait = (level.minutes * 60_000L * Random.nextDouble(0.7, 1.3)).toLong() / factor
        s.food = f
        s.count = n
        s.coins = stallPrice(f, n, level)
        s.listedAt = now
        s.sellAt = now + wait
        g.message = "$n ${f.label} dipajang seharga ${s.coins} koin. Tunggu pembeli datang!"
        return true
    }

    /** Collects the coins of a sold shelf, or takes unsold goods back. */
    fun collectStall(g: Game, slot: Int, now: Long = System.currentTimeMillis()): Boolean {
        val s = g.stall.getOrNull(slot) ?: return false
        val f = s.food ?: return false
        if (s.sold(now)) {
            g.coins += s.coins
            g.sold += s.count
            g.stallSales++
            Meta.addXp(g, 4)
            g.message = "Laku! ${s.count} ${f.label} terjual. +${s.coins} koin"
        } else {
            give(g, f, s.count)
            g.message = "${f.label} diambil kembali ke dapur."
        }
        s.food = null
        s.count = 0
        s.coins = 0
        return true
    }

    fun give(g: Game, f: Food, n: Int) {
        g.pantry[f] = (g.pantry[f] ?: 0) + n
    }

    private fun take(g: Game, f: Food, n: Int) {
        val left = (g.pantry[f] ?: 0) - n
        if (left <= 0) g.pantry.remove(f) else g.pantry[f] = left
    }

    // ---------- garden ----------

    fun plant(g: Game, index: Int, crop: Crop): Boolean {
        val p = g.plots.getOrNull(index) ?: return false
        if (p.crop != null) return false
        if (g.coins < crop.seedPrice) { g.message = "Koinnya kurang. Benih ${crop.label} harganya ${crop.seedPrice} koin."; return false }
        if (index >= g.plotsOwned) return false
        if (Meta.level(g) < crop.level) { g.message = "Benih ${crop.label} terbuka di Level ${crop.level}."; return false }
        val season = crop.season
        if (season != null && season != seasonAt(System.currentTimeMillis())) {
            g.message = "${crop.label} hanya bisa ditanam di ${season.label}."
            return false
        }
        g.coins -= crop.seedPrice
        g.planted++
        Meta.addXp(g, 1)
        p.crop = crop
        p.grown = 0.0
        p.watered = false
        g.message = "Benih ${crop.label} ditanam. Jangan lupa disiram!"
        return true
    }

    fun water(g: Game, index: Int): Boolean {
        val p = g.plots.getOrNull(index) ?: return false
        if (p.crop == null || p.ready || p.watered) return false
        p.watered = true
        g.message = "Byur! ${p.crop?.label} disiram dan tumbuh lebih cepat."
        return true
    }

    fun harvest(g: Game, index: Int): Boolean {
        val p = g.plots.getOrNull(index) ?: return false
        val crop = p.crop ?: return false
        if (!p.ready) return false
        val bonus = seasonBonus(crop)
        val n = crop.harvest + bonus
        if (fridgeSpace(g) < n) { g.message = "Kulkas penuh. Buang atau jual dulu."; return false }
        g.pantry[crop.food] = (g.pantry[crop.food] ?: 0) + n
        g.harvests++
        if (bonus > 0) g.seasonHarvests++
        Meta.addXp(g, 3)
        p.crop = null
        p.grown = 0.0
        p.watered = false
        g.message = "Panen $n ${crop.label}!" + if (bonus > 0) " (+1 musim)" else " Masuk kulkas."
        return true
    }

    fun minutesLeft(p: Plot): Int {
        val c = p.crop ?: return 0
        val speed = if (p.watered) 1.5 else 1.0
        return ((c.growMinutes - p.grown) / speed).toInt().coerceAtLeast(0)
    }

    /** Real seconds until the plot is ready (for the countdown). */
    fun plotSecondsLeft(g: Game, p: Plot, now: Long = System.currentTimeMillis()): Long {
        val c = p.crop ?: return 0
        if (p.ready) return 0
        val rain = weatherAt(now) == Weather.HUJAN
        val speed = if (p.watered || rain) 1.5 else 1.0
        val factor = if (g.fastMode) FAST_FACTOR else 1
        val gameMin = (c.growMinutes - p.grown) / speed
        val sinceUpdate = (now - g.lastUpdate) / 1000.0
        return (gameMin * 60.0 / factor - sinceUpdate).toLong().coerceAtLeast(0)
    }

    fun buyPlot(g: Game): Boolean {
        if (g.plotsOwned >= MAX_PLOTS) return false
        if (g.plotsOwned >= Meta.maxPlots(g)) { g.message = "Petak berikutnya terbuka di Level ${g.plotsOwned - 2}."; return false }
        val price = PLOT_PRICES[g.plotsOwned]
        if (g.coins < price) { g.message = "Koinnya kurang. Petak baru harganya $price koin."; return false }
        g.coins -= price
        g.plotsOwned++
        g.message = "Petak kebun ke-${g.plotsOwned} dibuka!"
        return true
    }

    // ---------- trips ----------

    /** Where the pet is while away, for short lines: "di Pantai" style text without the "di". */
    fun placeText(g: Game): String =
        if (g.exploring == Place.RUMAH_TEMAN) "rumah ${g.visitName}" else g.exploring?.label ?: ""

    /** "jalan-jalan ke Pantai" or "main di rumah Kiko". */
    fun awayText(g: Game): String =
        if (g.exploring == Place.RUMAH_TEMAN) "main di rumah ${g.visitName}" else "jalan-jalan ke ${g.exploring?.label}"

    fun tripLengthOf(g: Game, place: Place): Long = place.minutes * 60_000L / (if (g.fastMode) FAST_FACTOR else 1)

    /** Checks that the pet can leave now; sets the message when not. */
    /** True while a friend's pet is playing here. */
    fun hosting(g: Game, now: Long = System.currentTimeMillis()): Boolean = now < g.hostUntil

    private fun canLeave(g: Game, place: Place): Boolean {
        if (busy(g)) return false
        if (hosting(g)) { g.message = "Ada tamu. Tunggu tamu pulang dulu."; return false }
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        if (g.sick) { g.message = "${g.name} sedang sakit. Sembuhkan dulu, ya."; return false }
        if (g.energy < place.energy + 5) { g.message = "${g.name} terlalu capek untuk pergi."; return false }
        if (g.hunger < 30) { g.message = "${g.name} lapar. Beri makan dulu sebelum pergi."; return false }
        return true
    }

    private fun depart(g: Game, place: Place) {
        g.energy -= place.energy
        g.exploring = place
        g.tripLength = tripLengthOf(g, place)
        g.tripEndsAt = System.currentTimeMillis() + g.tripLength
        g.exploreLeft = 0
    }

    fun startTrip(g: Game, place: Place): Boolean {
        if (place == Place.RUMAH_TEMAN) return false
        if (!canLeave(g, place)) return false
        depart(g, place)
        g.message = "${g.name} berangkat ke ${place.label}! Dadah!"
        return true
    }

    private fun localDay(now: Long): Long =
        (now + java.util.TimeZone.getDefault().getOffset(now)) / (24L * 60 * 60 * 1000)

    /** Visits left today at this friend's house (a few a day per friend). */
    fun visitsLeft(g: Game, code: String, now: Long = System.currentTimeMillis()): Int =
        if (g.visitDay != localDay(now)) VISITS_PER_DAY else (VISITS_PER_DAY - (g.visitCount[code] ?: 0)).coerceAtLeast(0)

    /** Checks before visiting a friend (call it before sending the visit to the server). */
    fun canVisit(g: Game, code: String, name: String): Boolean {
        if (!canLeave(g, Place.RUMAH_TEMAN)) return false
        if (visitsLeft(g, code) <= 0) { g.message = "Sudah $VISITS_PER_DAY kali ke rumah $name. Besok lagi, ya."; return false }
        return true
    }

    /** The pet goes to play at a friend's house for an hour. [hearts]: closeness, gives a bigger present. */
    fun startVisit(g: Game, code: String, name: String, hearts: Int = 0): Boolean {
        if (!canVisit(g, code, name)) return false
        val today = localDay(System.currentTimeMillis())
        if (g.visitDay != today) { g.visitDay = today; g.visitedToday.clear(); g.visitCount.clear() }
        g.visitedToday.add(code)
        g.visitCount[code] = (g.visitCount[code] ?: 0) + 1
        g.visitHearts = hearts
        g.visitCode = code
        g.visitName = name
        depart(g, Place.RUMAH_TEMAN)
        g.message = "${g.name} berangkat main ke rumah $name! Dadah!"
        return true
    }

    /** A friend's pet came to play here: a happy bonus and a photo, once per visit. */
    fun welcomeGuest(g: Game, id: String, name: String, until: Long = 0): Boolean {
        if (until > g.hostUntil) g.hostUntil = until
        if (!g.guestsSeen.add(id)) return false
        while (g.guestsSeen.size > 40) g.guestsSeen.remove(g.guestsSeen.first())
        g.happy = (g.happy + 10).coerceAtMost(100.0)
        Meta.addXp(g, 3)
        Meta.snap(g, "$name main ke rumah")
        g.message = "Pet $name mampir ke rumahmu!"
        return true
    }

    private fun finishTrip(g: Game) {
        val place = g.exploring ?: return
        g.exploring = null
        g.exploreLeft = 0
        g.tripEndsAt = 0
        g.tripLength = 0
        g.trips++
        Meta.addXp(g, 6)
        g.happy = (g.happy + 10).coerceAtMost(100.0)
        val found = mutableListOf<String>()
        fun bring(f: Food, n: Int) {
            give(g, f, n)
            found.add("$n ${f.label}")
        }
        val coins = when (place) {
            Place.PANTAI -> Random.nextInt(5, 16)
            Place.HUTAN -> Random.nextInt(8, 21)
            Place.GUNUNG -> Random.nextInt(20, 41)
            Place.RUMAH_TEMAN -> Random.nextInt(5, 16) + g.visitHearts * 2
        }
        g.coins += coins
        found.add(0, "$coins koin")
        when (place) {
            Place.PANTAI -> {
                if (Random.nextBoolean()) bring(Food.STROBERI, 1)
                if (Random.nextInt(100) < 40) bring(Food.TOMAT, 1)
            }
            Place.HUTAN -> {
                bring(Food.WORTEL, Random.nextInt(1, 3))
                if (Random.nextInt(100) < 40) bring(Food.KENTANG, 1)
                if (Random.nextInt(100) < 40) bring(Food.STROBERI, 1)
            }
            Place.RUMAH_TEMAN -> {
                // oleh-oleh from the friend, a photo of the day and an extra happy boost
                val treats = listOf(Food.KUE, Food.ES_KRIM, Food.COKELAT, Food.PUDING, Food.KUE_COKELAT, Food.KLEPON, Food.SERABI)
                bring(treats.random(), 1)
                if (g.visitHearts >= 4) bring(treats.random(), 1)
                g.happy = (g.happy + 10).coerceAtMost(100.0)
                g.visits++
                Meta.snap(g, "Main di rumah ${g.visitName}")
            }
            Place.GUNUNG -> {
                bring(Food.JAGUNG, 2)
                if (Random.nextInt(100) < 15) {
                    val acc = Accessory.entries.filter { it !in g.owned }
                    val dec = Decor.entries.filter { it !in g.ownedDecor }
                    if (acc.isNotEmpty() && (dec.isEmpty() || Random.nextBoolean())) {
                        val a = acc.random()
                        g.owned.add(a)
                        found.add("harta langka: ${a.label}!")
                    } else if (dec.isNotEmpty()) {
                        val d = dec.random()
                        g.ownedDecor.add(d)
                        found.add("harta langka: ${d.label}!")
                    }
                }
            }
        }
        if (place == Place.RUMAH_TEMAN) {
            g.message = "${g.name} pulang dari rumah ${g.visitName} membawa ${found.joinToString(", ")}. Ada foto baru di Album!"
            return
        }
        g.message = "${g.name} pulang dari ${place.label} membawa ${found.joinToString(", ")}."
    }

    // ---------- achievements ----------

    /** Unlocks every achievement whose goal is met, pays its reward, and returns the new ones. */
    fun checkAchievements(g: Game): List<Achievement> {
        val news = mutableListOf<Achievement>()
        for (a in Achievement.entries) {
            if (a in g.unlocked) continue
            val done = when (a) {
                Achievement.MENETAS -> g.generation > 1 || g.stage != Stage.TELUR
                Achievement.RAJIN_MAKAN -> g.totalMeals >= 50
                Achievement.BERSIH -> g.totalBaths >= 20
                Achievement.JAGO_MAIN -> g.gamesPlayed >= 30
                Achievement.TANGKAP_20 -> g.bestCatch >= 20
                Achievement.LOMPAT_15 -> g.bestJump >= 15
                Achievement.TEBAK_SEMPURNA -> g.bestGuess >= 5
                Achievement.BINTANG -> g.discovered.any { it.endsWith(":BINTANG") }
                Achievement.TANPA_KABUR -> g.loyalRetired
                Achievement.TIGA_GENERASI -> g.generation >= 3
                Achievement.PETANI -> g.harvests >= 10
                Achievement.PENJELAJAH -> g.trips >= 10
                Achievement.KAYA -> g.coins >= 500
                Achievement.FASHIONISTA -> g.owned.size == Accessory.entries.size
                Achievement.KAMAR_IMPIAN -> g.ownedDecor.size == Decor.entries.size
                Achievement.KOLEKTOR -> Species.entries.all { it.name in g.discovered }
                Achievement.NAGA_EMAS -> Species.NAGA_EMAS.name in g.discovered
                Achievement.KOKI -> g.cooks >= 10
                Achievement.PEDAGANG -> g.sold >= 20
                Achievement.SUSUN_10 -> g.bestLines >= 10
                Achievement.KARTU -> g.bestCardMoves in 1..12
                Achievement.KEPITING_25 -> g.bestCrab >= 25
                Achievement.RESEP_5 -> g.recipes.size >= 5
                Achievement.RESEP_10 -> g.recipes.size >= 10
                Achievement.RESEP_SEMUA -> g.recipes.size == Recipe.entries.size
                Achievement.PASAR_10 -> g.stallSales >= 10
                Achievement.KEBUN_PENUH -> g.plotsOwned >= MAX_PLOTS
                Achievement.MISI_10 -> g.missionsDone >= 10
                Achievement.BELANJA_20 -> g.groceries >= 20
                Achievement.KEINGINAN_5 -> g.wishesDone >= 5
                Achievement.LEVEL_5 -> Meta.level(g) >= 5
                Achievement.TEMA_LENGKAP -> g.themeSets.isNotEmpty()
                Achievement.BERUNTUN_7 -> g.streak >= 7
                Achievement.NELAYAN -> g.bestFish >= 10
                Achievement.KOKI_KILAT -> g.bestRush >= 8
                Achievement.BACA_1 -> g.booksRead.size >= 1
                Achievement.BACA_5 -> g.booksRead.size >= 5
                Achievement.BACA_10 -> g.booksRead.size >= 10
                Achievement.BACA_SEMUA -> g.booksRead.size == Book.entries.size
                Achievement.KUIS_SEMPURNA -> g.quizPerfect.isNotEmpty()
                Achievement.KUIS_10 -> g.quizPerfect.size >= 10
                Achievement.AKHIR_SEMUA -> Book.entries.any { BookPaths.allEndingsFound(g, it) }
                Achievement.PANEN_MUSIM -> g.seasonHarvests >= 10
                Achievement.GAYA_KLASIK -> Theme.KLASIK in g.themeSets
                Achievement.GAYA_TROPIS -> Theme.TROPIS in g.themeSets
                Achievement.GAYA_KERAJAAN -> Theme.KERAJAAN in g.themeSets
                Achievement.GAYA_MASA_DEPAN -> Theme.MASA_DEPAN in g.themeSets
                Achievement.GAYA_ANGKASA -> Theme.ANGKASA in g.themeSets
                Achievement.GAYA_NUSANTARA -> Theme.NUSANTARA in g.themeSets
                Achievement.GAYA_LAUT -> Theme.LAUT in g.themeSets
                Achievement.GAYA_PERMEN -> Theme.PERMEN in g.themeSets
                Achievement.MASAK_DUA -> g.twoStepCooks >= 1
                Achievement.KULINER_NUSANTARA -> g.recipes.count { it.secret } >= 10
                Achievement.SAHABAT -> g.bestHearts >= 5
            }
            if (done) {
                g.unlocked.add(a)
                news.add(a)
            }
        }
        if (news.isNotEmpty()) {
            g.message = if (news.size == 1) "Prestasi baru: ${news[0].label}!" else "${news.size} prestasi baru!"
        }
        return news
    }

    fun claimable(g: Game): Int = g.unlocked.count { it !in g.claimed }

    fun claimAchievement(g: Game, a: Achievement): Boolean {
        if (a !in g.unlocked || a in g.claimed) return false
        g.claimed.add(a)
        g.coins += a.reward
        Meta.addXp(g, 10)
        g.message = "Hadiah ${a.label}: +${a.reward} koin!"
        return true
    }

    // ---------- daily missions ----------

    private fun dayKey(now: Long): Int {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)
    }

    fun counter(g: Game, m: Mission): Int = when (m) {
        Mission.MAKAN -> g.totalMeals
        Mission.MAIN -> g.gamesPlayed
        Mission.MANDI -> g.totalBaths
        Mission.PANEN -> g.harvests
        Mission.MASAK -> g.cooks
        Mission.JUAL -> g.stallSales
        Mission.BELANJA -> g.groceries
        Mission.JALAN -> g.trips
        Mission.TANAM -> g.planted
    }

    /** New day: three new missions, counted from now. */
    fun refreshMissions(g: Game, now: Long = System.currentTimeMillis()) {
        val day = dayKey(now)
        if (g.missionDay == day && g.missions.size == 3) return
        g.missionDay = day
        g.missions.clear()
        g.missions.addAll(Mission.entries.shuffled(Random(day.toLong())).take(3))
        for (i in 0 until 3) {
            g.missionBase[i] = counter(g, g.missions[i])
            g.missionClaimed[i] = false
        }
        g.missionBonus = false
    }

    fun missionProgress(g: Game, i: Int): Int {
        val m = g.missions.getOrNull(i) ?: return 0
        return (counter(g, m) - g.missionBase[i]).coerceIn(0, m.goal)
    }

    fun missionReady(g: Game, i: Int): Boolean {
        val m = g.missions.getOrNull(i) ?: return false
        return !g.missionClaimed[i] && missionProgress(g, i) >= m.goal
    }

    fun claimMission(g: Game, i: Int): Boolean {
        if (!missionReady(g, i)) return false
        val m = g.missions[i]
        g.missionClaimed[i] = true
        g.missionsDone++
        Meta.addXp(g, 8)
        g.coins += m.reward
        g.message = "Misi selesai: ${m.desc}. +${m.reward} koin"
        return true
    }

    fun claimMissionBonus(g: Game): Boolean {
        if (g.missionBonus || g.missions.size < 3 || !g.missionClaimed.all { it }) return false
        g.missionBonus = true
        g.coins += MISSION_BONUS
        g.message = "Semua misi hari ini selesai! Bonus +$MISSION_BONUS koin"
        return true
    }

    /** Things waiting for the player: claimable missions. */
    fun missionsWaiting(g: Game): Int =
        (0 until g.missions.size).count { missionReady(g, it) } +
            (if (!g.missionBonus && g.missions.size == 3 && g.missionClaimed.all { it }) 1 else 0)

    // ---------- v14: pet tastes ----------

    /** Everything a food is made of: itself, its recipe, and the recipes of cooked bases in it. */
    fun madeOf(f: Food): Set<Food> {
        val out = mutableSetOf(f)
        val r = Recipe.entries.firstOrNull { it.dish == f } ?: return out
        for (x in r.needs.keys) {
            out.add(x)
            Recipe.entries.firstOrNull { it.dish == x && x != f }?.let { out.addAll(it.needs.keys) }
        }
        return out
    }

    private val COLD = setOf(Food.ES_KRIM, Food.ES_PISANG_IJO, Food.ES_CENDOL)

    /** Foods each kind of pet loves and dislikes (by what the food is made of). */
    private fun likes(s: Species): Set<Food> = when (s) {
        Species.KUCING -> setOf(Food.IKAN, Food.UDANG, Food.SUSU)
        Species.KELINCI -> setOf(Food.WORTEL, Food.BAYAM, Food.KUBIS, Food.SELADA, Food.KANGKUNG)
        Species.RUBAH -> setOf(Food.AYAM, Food.DAGING, Food.TELUR)
        Species.PINGUIN -> setOf(Food.IKAN, Food.UDANG) + COLD
        Species.NAGA, Species.NAGA_EMAS -> setOf(Food.CABAI, Food.DAGING, Food.JAHE)
    }

    private fun dislikes(s: Species): Set<Food> = when (s) {
        Species.KUCING -> setOf(Food.CABAI)
        Species.KELINCI -> setOf(Food.DAGING, Food.AYAM, Food.IKAN)
        Species.RUBAH -> setOf(Food.KUBIS, Food.TERONG)
        Species.PINGUIN -> setOf(Food.CABAI, Food.JAHE)
        Species.NAGA, Species.NAGA_EMAS -> COLD
    }

    /** 1 = loves it, -1 = does not like it, 0 = fine. Sweet tooth for cheerful and spoilt pets. */
    fun taste(g: Game, f: Food): Int {
        if (f == Food.GOSONG) return 0
        val parts = madeOf(f)
        if (parts.any { it in dislikes(g.species) } || f in dislikes(g.species)) return -1
        if (parts.any { it in likes(g.species) }) return 1
        val sweet = parts.any { it == Food.GULA || it == Food.COKELAT }
        if (sweet && (g.trait == Trait.CERIA || g.trait == Trait.MANJA)) return 1
        return 0
    }

    /** A hint the player always sees on the pet card. */
    fun tasteHint(s: Species): String = when (s) {
        Species.KUCING -> "Kucing suka ikan dan susu, tidak suka pedas."
        Species.KELINCI -> "Kelinci suka sayur, tidak suka daging."
        Species.RUBAH -> "Rubah suka ayam, daging, dan telur."
        Species.PINGUIN -> "Pinguin suka ikan dan yang dingin, tidak suka pedas."
        Species.NAGA, Species.NAGA_EMAS -> "Naga suka pedas dan daging, tidak suka es."
    }

    // ---------- v14: riddle wish ("Teka-teki Rasa") ----------

    /** All clues of today's riddle, with the answer as the last one. */
    fun riddleClues(g: Game): List<String> {
        val f = g.riddle ?: return emptyList()
        return Facts.clues(f) + "Jawabannya: ${f.label}!"
    }

    /** New day: a new riddle (once Teka-teki Rasa is open); the first clue is free. */
    fun refreshRiddle(g: Game, now: Long = System.currentTimeMillis()) {
        val day = dayKey(now)
        if (g.riddleDay == day) return
        g.riddleDay = day
        g.riddleDone = false
        g.riddleHints = 1
        g.riddle = null
        if (!Meta.open(g, Feature.TEKA_TEKI) || g.stage == Stage.TELUR) return
        val pool = Recipe.entries.map { it.dish }.filter { Facts.clues(it).isNotEmpty() }
        if (pool.isEmpty()) return
        // dishes not cooked yet come first: a good reason to discover them
        val fresh = pool.filter { it !in g.cookedDishes }
        g.riddle = (if (fresh.isNotEmpty() && Random(day.toLong()).nextInt(3) > 0) fresh else pool).random(Random(day.toLong() * 7))
    }

    fun canBuyClue(g: Game): Boolean = g.riddle != null && !g.riddleDone && g.riddleHints < riddleClues(g).size

    /** Shows one more clue for [CLUE_PRICE] coins. */
    fun buyClue(g: Game): Boolean {
        if (!canBuyClue(g)) return false
        if (g.coins < CLUE_PRICE) { g.message = "Koinnya kurang. Petunjuk harganya $CLUE_PRICE koin."; return false }
        g.coins -= CLUE_PRICE
        g.riddleHints++
        return true
    }

    fun mood(g: Game): Mood = when {
        g.asleep -> Mood.TIDUR
        g.sick -> Mood.SAKIT
        g.hunger < 25 || g.happy < 25 || g.poops >= 3 -> Mood.SEDIH
        g.happy >= 70 && g.hunger >= 50 -> Mood.SENANG
        else -> Mood.BIASA
    }
}
