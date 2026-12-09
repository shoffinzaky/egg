package com.telurku.app.game

import java.util.Calendar
import kotlin.random.Random

/**
 * Kuis Rasa: three quick questions about dishes the player has cooked (where it comes from, what
 * goes in it). All correct pays once per day.
 */
object FoodQuiz {
    const val SIZE = 3
    const val COINS = 15
    const val XP = 10

    /** One multiple-choice question; [answer] is the index of the right option. */
    class Question(val text: String, val options: List<String>, val answer: Int, val dish: Food)

    /** Cooked dishes that have a region, so a question can be made about them. */
    fun dishes(g: Game): List<Food> = Food.entries.filter { it.dish && it in g.cookedDishes && Facts.region(it) != null }

    fun canPlay(g: Game): Boolean = dishes(g).size >= SIZE

    fun today(now: Long = System.currentTimeMillis()): Int {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)
    }

    fun rewardedToday(g: Game, now: Long = System.currentTimeMillis()): Boolean = g.foodQuizDay == today(now)

    /** A fresh round of [SIZE] questions, each about a different cooked dish. Empty if not enough dishes. */
    fun make(g: Game, rnd: Random = Random.Default): List<Question> {
        val pool = dishes(g)
        if (pool.size < SIZE) return emptyList()
        return pool.shuffled(rnd).take(SIZE).mapIndexed { k, f ->
            // mix the two kinds; the first one is random so rounds feel different
            val ask = if ((k + rnd.nextInt(2)) % 2 == 0) regionQuestion(f, rnd) else null
            ask ?: ingredientQuestion(f, rnd) ?: regionQuestion(f, rnd)!!
        }
    }

    private fun regionQuestion(f: Food, rnd: Random): Question? {
        val r = Facts.region(f) ?: return null
        // wrong options come from other areas only, so none of them is also a little bit right
        val others = Region.entries.filter { it.area != r.area }.shuffled(rnd).take(2).map { it.label }
        return build("${f.label} asalnya dari mana?", r.label, others, f, rnd)
    }

    private fun ingredientQuestion(f: Food, rnd: Random): Question? {
        val recipe = Recipe.entries.firstOrNull { it.dish == f } ?: return null
        val needs = recipe.needs.keys
        // what is inside the cooked bases counts too (bumbu halus has cabai), so it is never a wrong option
        val inside = needs + needs.flatMap { b -> Recipe.entries.filter { it.dish == b }.flatMap { it.needs.keys } }
        val right = needs.toList().shuffled(rnd).first()
        // wrong options come from the other side (sweet vs savoury), so they are never secretly used in the real dish
        val sweet = f.snack || Food.GULA in needs || Food.COKELAT in needs
        val wrong = (if (sweet) SAVOURY else SWEET)
            .filter { it !in inside }
            .shuffled(rnd)
            .take(2)
            .map { it.label }
        if (wrong.size < 2) return null
        return build("Bahan apa yang ada di ${f.label}?", right.label, wrong, f, rnd)
    }

    private val SWEET = listOf(Food.STROBERI, Food.COKELAT, Food.PISANG)
    private val SAVOURY = listOf(
        Food.DAGING, Food.AYAM, Food.IKAN, Food.UDANG, Food.CABAI,
        Food.KANGKUNG, Food.BAYAM, Food.TERONG, Food.KECAP, Food.BAWANG_PUTIH,
    )

    private fun build(text: String, right: String, wrong: List<String>, f: Food, rnd: Random): Question {
        val options = (wrong + right).shuffled(rnd)
        return Question(text, options, options.indexOf(right), f)
    }

    /**
     * Ends a round with [correct] right answers. All right and not yet paid today: coins and XP.
     * Returns the coins given (0 when nothing was paid).
     */
    fun finish(g: Game, correct: Int, now: Long = System.currentTimeMillis()): Int {
        if (correct < SIZE || rewardedToday(g, now)) return 0
        g.foodQuizDay = today(now)
        g.foodQuizzes++
        g.coins += COINS
        Meta.addXp(g, XP)
        g.message = "Kuis Rasa benar semua! +$COINS koin"
        return COINS
    }
}
