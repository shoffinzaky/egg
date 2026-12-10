package com.telurku.app.game

/** Mini-games: when the pet may play, and the reward at the end of each game. */
internal object PlayRules {

    fun canPlay(g: Game): Boolean {
        if (CareRules.busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        if (g.energy < 15) { g.message = "${g.name} capek. Tidurkan dulu, ya."; return false }
        return true
    }

    /** What every game costs and gives, before the game's own record and message. */
    private fun afterGame(g: Game, happy: Double, coins: Int) {
        g.happy += happy
        g.energy -= 12
        g.hunger -= 5
        g.coins += coins
        g.gamesPlayed++
        Meta.addXp(g, 4)
        CareRules.clamp(g)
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
        if (fish > 0) PantryRules.give(g, Food.IKAN, minOf(3, (fish + 2) / 3))
        g.message = "Mancing: $fish ikan" + (if (rare > 0) ", $rare ikan langka" else "") + ". +$coins koin" +
            if (fish > 0) ", ikan masuk dapur." else "."
    }

    fun finishRush(g: Game, served: Int, tips: Int) {
        val coins = served * 3 + tips
        afterGame(g, served * 3.0, coins)
        if (served > g.bestRush) g.bestRush = served
        g.message = "Masak Kilat: $served pelanggan puas. +$coins koin"
    }
}
