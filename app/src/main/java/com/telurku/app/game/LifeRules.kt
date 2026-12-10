package com.telurku.app.game

import java.util.Calendar
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * The pet's life: the minute-by-minute clock, its stats going down, wishes, growing up,
 * running away, retiring, and laying the next egg.
 */
internal object LifeRules {

    private val NAMES = listOf(
        "Mochi", "Bakpao", "Cimol", "Klepon", "Onde", "Tahu", "Kerupuk", "Serabi",
        "Cilok", "Dodol", "Lemper", "Getuk", "Kue Lumpur", "Bolu", "Wajik", "Combro",
    )

    /** A brand new game: one random egg. */
    fun newGame(): Game = Game().also { layEgg(it, bonus = 0) }

    /** Runs the clock from the last save up to [now], one minute at a time. */
    fun advance(g: Game, now: Long) {
        if (g.retired) {
            g.lastUpdate = now
            return
        }
        val elapsed = (now - g.lastUpdate) / 60_000L
        if (elapsed <= 0) { TripRules.checkTrip(g, now); return }
        // fast mode: 60 game minutes per real minute; the day/night clock stays real
        val factor = WorldRules.speed(g)
        val wanted = elapsed * factor
        val steps = min(wanted, Engine.MAX_CATCHUP_MIN)
        // the phone was put away: the pet rests and gains a little energy instead of losing it
        val resting = elapsed >= Engine.IDLE_MIN
        val cal = Calendar.getInstance().apply { timeInMillis = g.lastUpdate }
        for (i in 0 until steps) {
            cal.add(Calendar.SECOND, 60 / factor)
            GardenRules.step(g, cal.timeInMillis)
            step(g, cal.get(Calendar.HOUR_OF_DAY), cal.timeInMillis, resting)
            if (g.retired) break
        }
        g.lastUpdate = if (wanted > steps || g.retired) now else g.lastUpdate + elapsed * 60_000L
        TripRules.checkTrip(g, now)
        GoalRules.refreshMissions(g, now)
        TasteRules.refreshRiddle(g, now)
        DreamRules.ensure(g)
    }

    /** One game minute of the pet's life. */
    private fun step(g: Game, hour: Int, time: Long, resting: Boolean) {
        if (g.runaway) return
        g.ageMinutes++
        if (g.stage != Stage.TELUR) DreamRules.stepDay(g)

        // on a trip: only gets a little hungry, no mess, no neglect
        if (g.exploring != null) {
            g.hunger = (g.hunger - 3.5 / 60.0).coerceIn(0.0, 100.0)
            if (time >= g.tripEndsAt) TripRules.finishTrip(g)
            if (g.ageMinutes >= g.stageEndsAtMinutes) grow(g)
            return
        }

        if (g.stage == Stage.TELUR) {
            if (g.ageMinutes >= Engine.HATCH_MIN) hatch(g)
            return
        }

        val night = WorldRules.isNight(hour)
        val r = 1.0 / 60.0
        if (g.asleep) {
            g.energy += (if (Decor.KASUR in g.placedDecor) Engine.SLEEP_ENERGY_BED else Engine.SLEEP_ENERGY) * r
            if (!night && g.energy >= 100) {
                g.asleep = false
                g.message = "${g.name} bangun. Selamat pagi!"
            }
        } else {
            val t = g.trait
            val weatherMood = when (WorldRules.weatherAt(time)) {
                Weather.HUJAN -> if (t == Trait.CERIA) 1.0 else 1.25
                Weather.CERAH -> 0.9
                Weather.BERAWAN -> 1.0
            }
            val toy = (if (Decor.BOLA in g.placedDecor) 0.85 else 1.0) * (if (Decor.AKUARIUM in g.placedDecor) 0.9 else 1.0)
            val plant = if (Decor.TANAMAN in g.placedDecor) 0.8 else 1.0
            g.hunger -= 7 * t.hungerRate * r
            g.happy -= 5 * t.happyRate * r * (if (g.sick) 2 else 1) * weatherMood * toy
            if (resting) g.energy += Engine.REST_ENERGY * r
            else g.energy -= 4 * t.energyRate * r * (if (night) 2 else 1)
            g.clean -= (3 * t.cleanRate * plant + 4 * g.poops) * r

            g.poopTimer++
            if (g.poopTimer >= Engine.POOP_EVERY_MIN) {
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
        CareRules.clamp(g)

        if (!g.asleep && g.energy <= 0) {
            g.asleep = true
            g.careMistakes++
            g.message = "${g.name} ketiduran karena kecapekan."
        }

        if (g.neglectMinutes >= Engine.RUNAWAY_AFTER_MIN || g.health <= 0) {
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

    private fun hatch(g: Game) {
        g.stage = Stage.BAYI
        g.hunger = 70.0; g.happy = 80.0; g.energy = 90.0; g.clean = 100.0; g.health = 100.0
        g.discovered.add(g.species.name)
        Meta.snap(g, "Menetas!")
        DreamRules.begin(g)
        g.diaryDay = DreamRules.day(g)
        DreamRules.note(g, "Aku baru menetas! Dunia luas sekali.")
        g.message = "Telurnya menetas! Ternyata seekor ${g.species.label}: ${g.name}! " +
            "Mimpinya: ${g.dream?.label}."
    }

    private fun grow(g: Game) {
        when (g.stage) {
            Stage.TELUR -> hatch(g)
            Stage.BAYI -> {
                g.stage = Stage.ANAK
                DreamRules.note(g, "Aku sudah besar sedikit!")
                g.message = "${g.name} tumbuh jadi anak-anak!"
                Meta.snap(g, "Jadi anak-anak")
            }
            Stage.ANAK -> {
                g.stage = Stage.REMAJA
                DreamRules.note(g, "Aku sekarang remaja!")
                g.message = "${g.name} sekarang remaja!"
                Meta.snap(g, "Jadi remaja")
            }
            Stage.REMAJA -> {
                g.stage = Stage.DEWASA
                DreamRules.note(g, "Aku sudah dewasa!")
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
        if (g.exploring != null) TripRules.finishTrip(g)
        if (g.runawayCount == 0) g.loyalRetired = true
        g.retired = true
        g.asleep = false
        val days = (g.ageMinutes / (24 * 60)).toInt()
        g.memories.add(0, Memory(g.name, g.species, g.form, g.trait, days, g.trait.destination, g.dream, g.dreamDone))
        Meta.snap(g, "Berangkat bertualang")
        g.coins += Engine.RETIRE_COINS
        g.message = "${g.name} sudah besar dan berangkat bertualang ke ${g.trait.destination}! " +
            "Dia meninggalkan hadiah ${Engine.RETIRE_COINS} koin." +
            (if (g.dreamDone) " Mimpinya terwujud. \"${g.dream?.thanks}\"" else "")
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
        } - g.runawayCount + (if (g.dreamDone) 1 else 0)   // v21: a dream come true helps the next egg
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
        DreamRules.reset(g)
        g.runaway = false; g.retired = false
        g.lastUpdate = System.currentTimeMillis()
        g.message = when (g.eggRarity) {
            Rarity.SUPER -> "Telur pelangi?! Belum pernah ada yang seperti ini..."
            Rarity.LANGKA -> "Telur berkilau terdampar di pantai! Sepertinya langka..."
            Rarity.JARANG -> "Telur bertotol terdampar di pantai. Isinya apa, ya?"
            Rarity.BIASA -> "Sebuah telur terdampar di pantai. Tunggu sebentar..."
        }
    }

    fun mood(g: Game): Mood = when {
        g.asleep -> Mood.TIDUR
        g.sick -> Mood.SAKIT
        g.hunger < 25 || g.happy < 25 || g.poops >= 3 -> Mood.SEDIH
        g.happy >= 70 && g.hunger >= 50 -> Mood.SENANG
        else -> Mood.BIASA
    }
}
