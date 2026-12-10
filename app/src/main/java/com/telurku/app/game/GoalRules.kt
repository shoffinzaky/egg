package com.telurku.app.game

import java.util.Calendar
import kotlin.random.Random

/** Rewards for coming back and doing things: the daily gift, achievements and daily missions. */
internal object GoalRules {

    /** Gives the daily coin gift once per calendar day. Returns true when given. */
    fun claimDailyGift(g: Game, now: Long): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val day = c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)
        if (day == g.lastGiftDay) return false
        val y = Calendar.getInstance().apply { timeInMillis = now; add(Calendar.DAY_OF_MONTH, -1) }
        val yesterday = y.get(Calendar.YEAR) * 10000 + (y.get(Calendar.MONTH) + 1) * 100 + y.get(Calendar.DAY_OF_MONTH)
        val streakText = Meta.applyStreak(g, day, yesterday)
        g.lastGiftDay = day
        val event = WorldRules.eventAt(now)
        val amount = when (event) {
            GameEvent.TAHUN_BARU, GameEvent.KEMERDEKAAN -> 100
            GameEvent.AKHIR_PEKAN -> Engine.DAILY_GIFT * 2
            GameEvent.LIBURAN -> Engine.DAILY_GIFT + 10
            null -> Engine.DAILY_GIFT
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

    // ---------- achievements ----------

    /** Unlocks every achievement whose goal is met, pays its reward, and returns the new ones. */
    fun checkAchievements(g: Game): List<Achievement> {
        val news = mutableListOf<Achievement>()
        for (a in Achievement.entries) {
            if (a in g.unlocked) continue
            if (reached(g, a)) {
                g.unlocked.add(a)
                news.add(a)
            }
        }
        if (news.isNotEmpty()) {
            g.message = if (news.size == 1) "Prestasi baru: ${news[0].label}!" else "${news.size} prestasi baru!"
        }
        return news
    }

    /** Is the goal of [a] met? (A new achievement needs one line here.) */
    private fun reached(g: Game, a: Achievement): Boolean = when (a) {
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
        Achievement.KEBUN_PENUH -> g.plotsOwned >= Engine.MAX_PLOTS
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
    fun refreshMissions(g: Game, now: Long) {
        val day = WorldRules.dayKey(now)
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
        g.coins += Engine.MISSION_BONUS
        g.message = "Semua misi hari ini selesai! Bonus +${Engine.MISSION_BONUS} koin"
        return true
    }

    /** Things waiting for the player: claimable missions. */
    fun missionsWaiting(g: Game): Int =
        (0 until g.missions.size).count { missionReady(g, it) } +
            (if (!g.missionBonus && g.missions.size == 3 && g.missionClaimed.all { it }) 1 else 0)
}
