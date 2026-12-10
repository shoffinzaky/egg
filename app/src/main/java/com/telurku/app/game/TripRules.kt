package com.telurku.app.game

import kotlin.random.Random

/** Going out: trips to the beach, forest and mountain, and visits to a friend's house. */
internal object TripRules {

    /** Brings the pet home the moment its trip time is over (not only on whole minutes). */
    fun checkTrip(g: Game, now: Long) {
        if (g.exploring != null && !g.retired && !g.runaway && now >= g.tripEndsAt) finishTrip(g)
    }

    /** Real seconds until the pet is back from its trip. */
    fun tripSecondsLeft(g: Game, now: Long): Long =
        if (g.exploring == null) 0 else ((g.tripEndsAt - now + 999) / 1000).coerceAtLeast(0)

    /** 0..1, how far along the current trip is. */
    fun tripProgress(g: Game, now: Long): Float {
        if (g.exploring == null || g.tripLength <= 0) return 0f
        return (1f - (g.tripEndsAt - now).toFloat() / g.tripLength).coerceIn(0f, 1f)
    }

    /** Where the pet is while away, for short lines: "di Pantai" style text without the "di". */
    fun placeText(g: Game): String =
        if (g.exploring == Place.RUMAH_TEMAN) "rumah ${g.visitName}" else g.exploring?.label ?: ""

    /** "jalan-jalan ke Pantai" or "main di rumah Kiko". */
    fun awayText(g: Game): String =
        if (g.exploring == Place.RUMAH_TEMAN) "main di rumah ${g.visitName}" else "jalan-jalan ke ${g.exploring?.label}"

    fun tripLengthOf(g: Game, place: Place): Long = place.minutes * 60_000L / WorldRules.speed(g)

    /** True while a friend's pet is playing here. */
    fun hosting(g: Game, now: Long): Boolean = now < g.hostUntil

    /** Checks that the pet can leave now; sets the message when not. */
    private fun canLeave(g: Game, place: Place): Boolean {
        if (CareRules.busy(g)) return false
        if (hosting(g, System.currentTimeMillis())) { g.message = "Ada tamu. Tunggu tamu pulang dulu."; return false }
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

    /** Visits left today at this friend's house (a few a day per friend). */
    fun visitsLeft(g: Game, code: String, now: Long): Int =
        if (g.visitDay != WorldRules.localDay(now)) Engine.VISITS_PER_DAY
        else (Engine.VISITS_PER_DAY - (g.visitCount[code] ?: 0)).coerceAtLeast(0)

    /** Checks before visiting a friend (call it before sending the visit to the server). */
    fun canVisit(g: Game, code: String, name: String): Boolean {
        if (!canLeave(g, Place.RUMAH_TEMAN)) return false
        if (visitsLeft(g, code, System.currentTimeMillis()) <= 0) {
            g.message = "Sudah ${Engine.VISITS_PER_DAY} kali ke rumah $name. Besok lagi, ya."
            return false
        }
        return true
    }

    /** The pet goes to play at a friend's house for an hour. [hearts]: closeness, gives a bigger present. */
    fun startVisit(g: Game, code: String, name: String, hearts: Int): Boolean {
        if (!canVisit(g, code, name)) return false
        val today = WorldRules.localDay(System.currentTimeMillis())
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

    /**
     * The visit could not reach the friend: the pet stays home as if it never left
     * (energy back, today's count back). Only right after [startVisit].
     */
    fun undoVisit(g: Game) {
        if (g.exploring != Place.RUMAH_TEMAN) return
        g.energy = (g.energy + Place.RUMAH_TEMAN.energy).coerceAtMost(100.0)
        g.exploring = null
        g.tripEndsAt = 0
        g.tripLength = 0
        g.exploreLeft = 0
        val code = g.visitCode
        val n = (g.visitCount[code] ?: 0) - 1
        if (n <= 0) { g.visitCount.remove(code); g.visitedToday.remove(code) } else g.visitCount[code] = n
    }

    /** A friend's pet came to play here: a happy bonus and a photo, once per visit. */
    fun welcomeGuest(g: Game, id: String, name: String, until: Long): Boolean {
        if (until > g.hostUntil) g.hostUntil = until
        if (!g.guestsSeen.add(id)) return false
        while (g.guestsSeen.size > 40) g.guestsSeen.remove(g.guestsSeen.first())
        g.happy = (g.happy + 10).coerceAtMost(100.0)
        Meta.addXp(g, 3)
        Meta.snap(g, "$name main ke rumah")
        DreamRules.note(g, "$name main ke rumahku!")
        g.message = "Pet $name mampir ke rumahmu!"
        return true
    }

    /** The pet is home: coins and things it found, by place. */
    fun finishTrip(g: Game) {
        val place = g.exploring ?: return
        g.exploring = null
        g.exploreLeft = 0
        g.tripEndsAt = 0
        g.tripLength = 0
        g.trips++
        DreamRules.went(g, place)
        DreamRules.note(
            g, if (place == Place.RUMAH_TEMAN) "Aku main ke rumah ${g.visitName}!" else "Aku jalan-jalan ke ${place.label}!"
        )
        Meta.addXp(g, 6)
        g.happy = (g.happy + 10).coerceAtMost(100.0)
        val found = mutableListOf<String>()
        fun bring(f: Food, n: Int) {
            PantryRules.give(g, f, n)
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
}
