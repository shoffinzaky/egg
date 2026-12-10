package com.telurku.app.game

/** The kitchen pot: cooking recipes, free mixing, cancelling and taking the food out. */
internal object CookRules {

    fun hasIngredients(g: Game, needs: Map<Food, Int>): Boolean = needs.all { (f, n) -> (g.pantry[f] ?: 0) >= n }

    fun canCook(g: Game, r: Recipe): Boolean =
        r in g.recipes && hasIngredients(g, r.needs) && g.cookFood == null && g.exploring == null

    /** Nobody cooks while the pet is out (on a trip or at a friend's house). Sets the message. */
    fun cookAway(g: Game): Boolean {
        if (g.exploring == null) return false
        g.message = "${g.name} sedang pergi. Masak nanti, ya."
        return true
    }

    /** Real cooking time: more ingredients, longer. */
    fun cookMillis(g: Game, ingredients: Int): Long {
        val sec = when {
            ingredients <= 1 -> 60
            ingredients == 2 -> 90
            ingredients == 3 -> 120
            else -> 180
        }
        return sec * 1000L / WorldRules.speed(g)
    }

    fun cooking(g: Game): Boolean = g.cookFood != null

    fun cookReady(g: Game, now: Long): Boolean = g.cookFood != null && now >= g.cookEndsAt

    fun cookSecondsLeft(g: Game, now: Long): Long =
        if (g.cookFood == null) 0 else ((g.cookEndsAt - now + 999) / 1000).coerceAtLeast(0)

    fun cookProgress(g: Game, now: Long): Float {
        if (g.cookFood == null || g.cookLength <= 0) return 0f
        return (1f - (g.cookEndsAt - now).toFloat() / g.cookLength).coerceIn(0f, 1f)
    }

    private fun putInPot(g: Game, counts: Map<Food, Int>, r: Recipe?, mixed: Boolean) {
        for ((f, n) in counts) PantryRules.take(g, f, n)
        g.cookUsed.clear()
        g.cookUsed.putAll(counts)
        g.cookRecipe = r
        g.cookFood = r?.dish ?: Food.GOSONG
        g.cookCount = if (r != null) Engine.PORTIONS else 1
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
        g.message = "${r.dish.label} dimasak. Tunggu ${WorldRules.clock(g.cookLength / 1000)}."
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
        g.message = "Diracik... tunggu ${WorldRules.clock(g.cookLength / 1000)}."
        return true
    }

    /** Stops the cooking before it is done: the ingredients go back into the fridge. */
    fun cancelCook(g: Game, now: Long): Boolean {
        if (g.cookFood == null || now >= g.cookEndsAt) return false
        // saves from before v10 did not keep the pot; a recipe still says what went in
        val back = g.cookUsed.ifEmpty { g.cookRecipe?.needs ?: emptyMap() }
        for ((f, n) in back) PantryRules.give(g, f, n)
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

    /** Takes the finished food out of the pot into the fridge. */
    fun collectCook(g: Game, now: Long): Engine.CookResult? {
        val f = g.cookFood ?: return null
        if (now < g.cookEndsAt) return null
        val n = g.cookCount.coerceAtLeast(1)
        if (PantryRules.fridgeSpace(g) < n) { g.message = "Kulkas penuh. Buang atau jual dulu."; return null }
        val r = g.cookRecipe
        PantryRules.give(g, f, n)
        clearPot(g)
        g.cooks++
        if (r != null && f.dish) g.cookedDishes.add(f)
        if (r != null && r.needs.keys.any { it.kind == FoodKind.PREP || it == Food.NASI }) g.twoStepCooks++
        val isNew = r != null && g.recipes.add(r)
        Meta.addXp(g, if (isNew) 15 else 4)
        DreamRules.note(
            g, when {
                r == null -> "Masakan kita gosong. Hihi."
                isNew -> "Kamu menemukan resep ${f.label}!"
                else -> "Kamu masak ${f.label}."
            }
        )
        g.message = when {
            r == null -> "Ups, gosong. Coba campuran lain!"
            isNew -> "Resep baru: ${f.label}!"
            else -> "${f.label} masuk kulkas."
        }
        return Engine.CookResult(f, n, isNew, r?.secret == true)
    }
}
