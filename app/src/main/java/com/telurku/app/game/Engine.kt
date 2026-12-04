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

    private val NAMES = listOf(
        "Mochi", "Bakpao", "Cimol", "Klepon", "Onde", "Tahu", "Kerupuk", "Serabi",
        "Cilok", "Dodol", "Lemper", "Getuk", "Kue Lumpur", "Bolu", "Wajik", "Combro",
    )

    fun isNight(hour: Int) = hour >= 22 || hour < 6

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
        if (elapsed <= 0) return
        // fast mode: 60 game minutes per real minute; the day/night clock stays real
        val factor = if (g.fastMode) FAST_FACTOR else 1
        val wanted = elapsed * factor
        val steps = min(wanted, MAX_CATCHUP_MIN)
        val cal = Calendar.getInstance().apply { timeInMillis = g.lastUpdate }
        for (i in 0 until steps) {
            cal.add(Calendar.SECOND, 60 / factor)
            step(g, cal.get(Calendar.HOUR_OF_DAY))
            if (g.retired) break
        }
        g.lastUpdate = if (wanted > steps || g.retired) now else g.lastUpdate + elapsed * 60_000L
    }

    private fun step(g: Game, hour: Int) {
        if (g.runaway) return
        g.ageMinutes++

        if (g.stage == Stage.TELUR) {
            if (g.ageMinutes >= HATCH_MIN) hatch(g)
            return
        }

        val night = isNight(hour)
        val r = 1.0 / 60.0
        if (g.asleep) {
            g.energy += 15 * r
            if (!night && g.energy >= 100) {
                g.asleep = false
                g.message = "${g.name} bangun. Selamat pagi!"
            }
        } else {
            val t = g.trait
            g.hunger -= 7 * t.hungerRate * r
            g.happy -= 5 * t.happyRate * r * (if (g.sick) 2 else 1)
            g.energy -= 4 * t.energyRate * r * (if (night) 2 else 1)
            g.clean -= (3 * t.cleanRate + 4 * g.poops) * r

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
                g.message = "${g.name} sakit! Beri obat."
            }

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
    }

    private fun grow(g: Game) {
        when (g.stage) {
            Stage.TELUR -> hatch(g)
            Stage.BAYI -> {
                g.stage = Stage.ANAK
                g.message = "${g.name} tumbuh jadi anak-anak!"
            }
            Stage.ANAK -> {
                g.stage = Stage.REMAJA
                g.message = "${g.name} sekarang remaja!"
            }
            Stage.REMAJA -> {
                g.stage = Stage.DEWASA
                g.form = decideForm(g)
                g.discovered.add("${g.species.name}:${g.form.name}")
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
        g.retired = true
        g.asleep = false
        val days = (g.ageMinutes / (24 * 60)).toInt()
        g.memories.add(0, Memory(g.name, g.species, g.form, g.trait, days, g.trait.destination))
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
        val wLangka = 5 + bonus * 4
        val wJarang = 25 + bonus * 8
        val wBiasa = max(30, 100 - wLangka - wJarang)
        val roll = Random.nextInt(wBiasa + wJarang + wLangka)
        val rarity = when {
            roll < wLangka -> Rarity.LANGKA
            roll < wLangka + wJarang -> Rarity.JARANG
            else -> Rarity.BIASA
        }
        g.species = Species.entries.filter { it.rarity == rarity }.random()
        // the pattern on the shell is a hint that is right most of the time
        g.eggRarity = if (Random.nextInt(100) < 80) rarity else Rarity.entries.random()
        g.trait = Trait.entries.random()
        g.name = NAMES.random()
        g.stage = Stage.TELUR
        g.form = Form.BIASA
        g.ageMinutes = 0
        g.hunger = 80.0; g.happy = 80.0; g.energy = 100.0; g.clean = 100.0; g.health = 100.0
        g.poops = 0; g.poopTimer = 0
        g.sick = false; g.asleep = false
        g.careMistakes = 0; g.meals = 0; g.snacks = 0; g.runawayCount = 0; g.neglectMinutes = 0
        g.runaway = false; g.retired = false
        g.lastUpdate = System.currentTimeMillis()
        g.message = when (g.eggRarity) {
            Rarity.LANGKA -> "Telur berkilau terdampar di pantai! Sepertinya langka..."
            Rarity.JARANG -> "Telur bertotol terdampar di pantai. Isinya apa, ya?"
            Rarity.BIASA -> "Sebuah telur terdampar di pantai. Tunggu sebentar..."
        }
    }

    // ---------- player actions: each returns false when the action is refused ----------

    private fun busy(g: Game): Boolean = g.stage == Stage.TELUR || g.runaway || g.retired

    fun feed(g: Game, food: Food): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        val full = if (food.snack) 98 else 95
        if (g.hunger >= full) { g.message = "${g.name} sudah kenyang!"; return false }
        if (g.coins < food.price) { g.message = "Koinnya kurang. ${food.label} harganya ${food.price} koin."; return false }
        g.coins -= food.price
        g.hunger += food.hunger
        g.happy += food.happy + if (g.trait == Trait.RAKUS) 6 else 0
        g.health += food.health
        if (food.snack) g.snacks++ else g.meals++
        clamp(g)
        g.message = when (food) {
            Food.NASI -> "Nyam nyam! ${g.name} makan nasi."
            Food.BUAH -> "Segar! ${g.name} makan buah."
            Food.IKAN -> "Ikan bakar! ${g.name} kenyang sekali."
            Food.KUE -> "Kue! ${g.name} senang sekali."
            Food.ES_KRIM -> "Es krim! ${g.name} kegirangan."
        }
        return true
    }

    /** Gives the daily coin gift once per calendar day. Returns true when given. */
    fun claimDailyGift(g: Game, now: Long = System.currentTimeMillis()): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val day = c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)
        if (day == g.lastGiftDay) return false
        g.lastGiftDay = day
        g.coins += DAILY_GIFT
        g.message = "Hadiah harian: $DAILY_GIFT koin! Sampai jumpa besok."
        return true
    }

    fun buy(g: Game, a: Accessory): Boolean {
        if (a in g.owned) return false
        if (g.coins < a.price) { g.message = "Koinnya kurang. ${a.label} harganya ${a.price} koin."; return false }
        g.coins -= a.price
        g.owned.add(a)
        g.equipped = a
        g.message = "${a.label} dibeli dan langsung dipakai!"
        return true
    }

    fun wear(g: Game, a: Accessory?) {
        if (a != null && a !in g.owned) return
        g.equipped = a
        g.message = if (a == null) "Aksesori dilepas." else "${g.name} memakai ${a.label}."
    }

    fun bathe(g: Game): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        g.poops = 0
        g.clean = 100.0
        g.happy -= if (g.trait == Trait.JOROK) 8 else 3
        clamp(g)
        g.message = "Byur! ${g.name} sudah bersih dan wangi."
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
        g.message = "Obatnya pahit, tapi ${g.name} sudah sembuh!"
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
        clamp(g)
    }

    fun finishCatch(g: Game, caught: Int) {
        afterGame(g, caught * 3.0, caught)
        if (caught > g.bestCatch) g.bestCatch = caught
        g.message = (if (caught >= 10) "Hebat! ${g.name} menangkap $caught buah!" else "${g.name} menangkap $caught buah.") +
            " +$caught koin"
    }

    fun finishGuess(g: Game, correct: Int, rounds: Int) {
        val coins = correct * 3
        afterGame(g, correct * 6.0, coins)
        g.message = "Tebak Arah: benar $correct dari $rounds. +$coins koin"
    }

    fun finishJump(g: Game, jumped: Int) {
        afterGame(g, jumped * 2.5, jumped)
        if (jumped > g.bestJump) g.bestJump = jumped
        g.message = "${g.name} melompati $jumped batu! +$jumped koin"
    }

    fun mood(g: Game): Mood = when {
        g.asleep -> Mood.TIDUR
        g.sick -> Mood.SAKIT
        g.hunger < 25 || g.happy < 25 || g.poops >= 3 -> Mood.SEDIH
        g.happy >= 70 && g.hunger >= 50 -> Mood.SENANG
        else -> Mood.BIASA
    }
}
