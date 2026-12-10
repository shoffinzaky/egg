package com.telurku.app.game

import kotlin.random.Random

/** What each kind of pet likes to eat, and the daily food riddle ("Teka-teki Rasa"). */
internal object TasteRules {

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

    // ---------- riddle wish ("Teka-teki Rasa") ----------

    /** All clues of today's riddle, with the answer as the last one. */
    fun riddleClues(g: Game): List<String> {
        val f = g.riddle ?: return emptyList()
        return Facts.clues(f) + "Jawabannya: ${f.label}!"
    }

    /** New day: a new riddle (once Teka-teki Rasa is open); the first clue is free. */
    fun refreshRiddle(g: Game, now: Long) {
        val day = WorldRules.dayKey(now)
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

    /** Shows one more clue for [Engine.CLUE_PRICE] coins. */
    fun buyClue(g: Game): Boolean {
        if (!canBuyClue(g)) return false
        if (g.coins < Engine.CLUE_PRICE) { g.message = "Koinnya kurang. Petunjuk harganya ${Engine.CLUE_PRICE} koin."; return false }
        g.coins -= Engine.CLUE_PRICE
        g.riddleHints++
        return true
    }
}
