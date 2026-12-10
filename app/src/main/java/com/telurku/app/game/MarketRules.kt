package com.telurku.app.game

import kotlin.random.Random

/** Buying at the supermarket (daily stock) and selling on the stall in town. */
internal object MarketRules {

    /** How many of [f] the supermarket still has today. */
    fun stockLeft(g: Game, f: Food, now: Long): Int {
        val bought = if (g.superDay == WorldRules.dayKey(now)) g.superBought[f] ?: 0 else 0
        return (f.stock - bought).coerceAtLeast(0)
    }

    fun buyGrocery(g: Game, f: Food, n: Int, now: Long): Boolean {
        val cost = f.price * n
        if (n <= 0 || f.price <= 0) return false
        if (Meta.level(g) < f.level) { g.message = "${f.label} terbuka di Level ${f.level}."; return false }
        if (n > stockLeft(g, f, now)) { g.message = "Stok ${f.label} habis. Datang besok."; return false }
        if (n > PantryRules.fridgeSpace(g)) { g.message = "Kulkas penuh. Sisa tempat ${PantryRules.fridgeSpace(g)}."; return false }
        if (g.coins < cost) { g.message = "Koin kurang. $n ${f.label} = $cost koin."; return false }
        val day = WorldRules.dayKey(now)
        if (g.superDay != day) {
            g.superDay = day
            g.superBought.clear()
        }
        g.superBought[f] = (g.superBought[f] ?: 0) + n
        g.coins -= cost
        PantryRules.give(g, f, n)
        g.groceries += n
        Meta.addXp(g, 1)
        g.message = "Beli $n ${f.label}. Masuk kulkas."
        return true
    }

    /** Coins a buyer pays for [n] of [f] at the given price. */
    fun stallPrice(f: Food, n: Int, level: PriceLevel): Int =
        kotlin.math.ceil(f.sell * n * level.mult).toInt().coerceAtLeast(1)

    /** Puts goods on a stall shelf; a buyer comes after a while (longer when pricier). */
    fun listItem(g: Game, slot: Int, f: Food, n: Int, level: PriceLevel, now: Long): Boolean {
        val s = g.stall.getOrNull(slot) ?: return false
        if (s.food != null || f.sell <= 0 || n <= 0 || (g.pantry[f] ?: 0) < n) return false
        PantryRules.take(g, f, n)
        val wait = (level.minutes * 60_000L * Random.nextDouble(0.7, 1.3)).toLong() / WorldRules.speed(g)
        s.food = f
        s.count = n
        s.coins = stallPrice(f, n, level)
        s.listedAt = now
        s.sellAt = now + wait
        g.message = "$n ${f.label} dipajang seharga ${s.coins} koin. Tunggu pembeli datang!"
        return true
    }

    /** Collects the coins of a sold shelf, or takes unsold goods back. */
    fun collectStall(g: Game, slot: Int, now: Long): Boolean {
        val s = g.stall.getOrNull(slot) ?: return false
        val f = s.food ?: return false
        if (s.sold(now)) {
            g.coins += s.coins
            g.sold += s.count
            g.stallSales++
            Meta.addXp(g, 4)
            g.message = "Laku! ${s.count} ${f.label} terjual. +${s.coins} koin"
        } else {
            PantryRules.give(g, f, s.count)
            g.message = "${f.label} diambil kembali ke dapur."
        }
        s.food = null
        s.count = 0
        s.coins = 0
        return true
    }
}
