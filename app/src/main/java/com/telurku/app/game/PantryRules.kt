package com.telurku.app.game

/** The fridge: what is in it, how much room is left, upgrades and throwing food away. */
internal object PantryRules {

    /** How many of [food] are in the fridge. */
    fun stock(g: Game, food: Food): Int = g.pantry[food] ?: 0

    fun give(g: Game, f: Food, n: Int) {
        g.pantry[f] = (g.pantry[f] ?: 0) + n
    }

    fun take(g: Game, f: Food, n: Int) {
        val left = (g.pantry[f] ?: 0) - n
        if (left <= 0) g.pantry.remove(f) else g.pantry[f] = left
    }

    fun fridgeCap(g: Game): Int =
        Engine.FRIDGE_SIZES[g.fridgeLevel.coerceIn(0, Engine.FRIDGE_SIZES.size - 1)] +
            if (Decor.KULKAS in g.placedDecor) Engine.BIG_FRIDGE_BONUS else 0

    fun fridgeUsed(g: Game): Int = g.pantry.values.sum()

    fun fridgeSpace(g: Game): Int = (fridgeCap(g) - fridgeUsed(g)).coerceAtLeast(0)

    /** Price of the next fridge upgrade, or 0 when it is the biggest. */
    fun fridgeUpgradePrice(g: Game): Int = Engine.FRIDGE_PRICES.getOrElse(g.fridgeLevel) { 0 }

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
}
