package com.telurku.app.game

enum class Mood { SENANG, BIASA, SEDIH, SAKIT, TIDUR }

/**
 * The front door to all game rules. Screens only ever call `Engine.something(...)`.
 *
 * This file holds two things:
 *  1. Every game number (times, prices, rewards) in one place, so balancing never means
 *     hunting through the code.
 *  2. A short table of contents: each action points to the file where its rule lives.
 *
 * Where each rule lives (all in this folder):
 *  - WorldRules   day/night, weather, seasons, holidays, day numbers, "mm:ss" clock
 *  - LifeRules    minute-by-minute clock, stats, wishes, growing up, runaway, retire, eggs
 *  - CareRules    feed, bathe, sweep, sleep, medicine, rename
 *  - PlayRules    mini-game rewards
 *  - StyleRules   accessories, outfits, decorations
 *  - PantryRules  fridge
 *  - CookRules    the cooking pot
 *  - MarketRules  supermarket and stall
 *  - GardenRules  crops and plots
 *  - TripRules    trips and friend visits
 *  - GoalRules    daily gift, achievements, daily missions
 *  - TasteRules   pet tastes, Teka-teki Rasa
 *  - Meta         levels, XP, feature locks, themes, merchant, gifts, album
 *
 * Adding a rule: put it in the matching file, then add a one-line door here.
 */
object Engine {

    // ================= game numbers =================

    // stage ends, in minutes of age
    const val HATCH_MIN = 1L
    const val BABY_END = 24L * 60
    const val CHILD_END = 72L * 60
    const val TEEN_END = 144L * 60
    const val ADULT_END = 312L * 60          // about 13 days in total

    const val RUNAWAY_AFTER_MIN = 12 * 60     // 12 hours of hunger or happiness at zero
    internal const val POOP_EVERY_MIN = 240
    internal const val MAX_CATCHUP_MIN = 20L * 24 * 60
    const val FAST_FACTOR = 60
    const val DAILY_GIFT = 20
    const val RETIRE_COINS = 50

    // energy per hour: sleeping (v5: much faster) and resting while the phone is put away
    const val SLEEP_ENERGY = 40.0
    const val SLEEP_ENERGY_BED = 55.0
    const val REST_ENERGY = 6.0
    /** A catch-up longer than this many real minutes means the phone was left alone. */
    const val IDLE_MIN = 10
    const val NAME_MAX = 12

    const val MAX_PLOTS = 8
    const val STALL_SLOTS = 4
    /** Price of each extra garden plot (plots 4..8). */
    val PLOT_PRICES = listOf(0, 0, 0, 40, 70, 110, 160, 220)
    const val MAX_POT = 4
    const val WISH_COINS = 15
    const val MISSION_BONUS = 25

    /** Fridge room per upgrade level, and the price of the next level. */
    val FRIDGE_SIZES = listOf(30, 45, 60, 80, 100)
    val FRIDGE_PRICES = listOf(60, 120, 200, 300)
    const val BIG_FRIDGE_BONUS = 10
    /** A known recipe makes this many portions (v13: one; a harvest gives two). */
    const val PORTIONS = 1
    /** Visits to the same friend's house per day. */
    const val VISITS_PER_DAY = 3
    const val RIDDLE_COINS = 40
    const val CLUE_PRICE = 5

    const val SEASON_DAYS = 7

    /** What came out of the pot. [isNew]: a recipe found for the first time. */
    data class CookResult(val food: Food, val count: Int, val isNew: Boolean, val secret: Boolean)

    // ================= world (WorldRules) =================

    fun isNight(hour: Int) = WorldRules.isNight(hour)
    fun nowHour(): Int = WorldRules.nowHour()
    fun weatherAt(time: Long): Weather = WorldRules.weatherAt(time)
    fun seasonAt(time: Long): Season = WorldRules.seasonAt(time)
    fun seasonDaysLeft(time: Long): Int = WorldRules.seasonDaysLeft(time)
    fun seasonBonus(c: Crop, time: Long = System.currentTimeMillis()): Int = WorldRules.seasonBonus(c, time)
    fun eventAt(time: Long): GameEvent? = WorldRules.eventAt(time)
    fun clock(seconds: Long): String = WorldRules.clock(seconds)

    // ================= the pet's life (LifeRules) =================

    fun newGame(): Game = LifeRules.newGame()
    fun advance(g: Game, now: Long = System.currentTimeMillis()) = LifeRules.advance(g, now)
    fun decideForm(g: Game): Form = LifeRules.decideForm(g)
    fun runawayLetter(g: Game): String = LifeRules.runawayLetter(g)
    fun bringBack(g: Game) = LifeRules.bringBack(g)
    fun nextEgg(g: Game) = LifeRules.nextEgg(g)
    fun mood(g: Game): Mood = LifeRules.mood(g)

    // ================= care (CareRules); each action returns false when refused =================

    fun feed(g: Game, food: Food): Boolean = CareRules.feed(g, food)
    fun bathe(g: Game): Boolean = CareRules.bathe(g)
    fun canBathe(g: Game): Boolean = CareRules.canBathe(g)
    fun cleanPoop(g: Game): Boolean = CareRules.cleanPoop(g)
    fun toggleSleep(g: Game): Boolean = CareRules.toggleSleep(g)
    fun medicine(g: Game): Boolean = CareRules.medicine(g)
    fun rename(g: Game, newName: String): Boolean = CareRules.rename(g, newName)

    // ================= mini-games (PlayRules) =================

    fun canPlay(g: Game): Boolean = PlayRules.canPlay(g)
    fun finishCatch(g: Game, caught: Int) = PlayRules.finishCatch(g, caught)
    fun finishGuess(g: Game, correct: Int, rounds: Int) = PlayRules.finishGuess(g, correct, rounds)
    fun finishJump(g: Game, jumped: Int) = PlayRules.finishJump(g, jumped)
    fun finishBlocks(g: Game, lines: Int) = PlayRules.finishBlocks(g, lines)
    fun finishCards(g: Game, pairs: Int, moves: Int, allFound: Boolean) = PlayRules.finishCards(g, pairs, moves, allFound)
    fun finishCrab(g: Game, hits: Int) = PlayRules.finishCrab(g, hits)
    fun finishFish(g: Game, fish: Int, rare: Int) = PlayRules.finishFish(g, fish, rare)
    fun finishRush(g: Game, served: Int, tips: Int) = PlayRules.finishRush(g, served, tips)

    // ================= accessories and decorations (StyleRules) =================

    fun buy(g: Game, a: Accessory): Boolean = StyleRules.buy(g, a)
    fun buyDecor(g: Game, d: Decor): Boolean = StyleRules.buyDecor(g, d)
    fun place(g: Game, d: Decor) = StyleRules.place(g, d)
    fun unplace(g: Game, d: Decor) = StyleRules.unplace(g, d)
    fun wear(g: Game, a: Accessory?) = StyleRules.wear(g, a)
    fun takeOff(g: Game, a: Accessory) = StyleRules.takeOff(g, a)

    // ================= fridge (PantryRules) =================

    fun stock(g: Game, food: Food): Int = PantryRules.stock(g, food)
    fun give(g: Game, f: Food, n: Int) = PantryRules.give(g, f, n)
    fun fridgeCap(g: Game): Int = PantryRules.fridgeCap(g)
    fun fridgeUsed(g: Game): Int = PantryRules.fridgeUsed(g)
    fun fridgeSpace(g: Game): Int = PantryRules.fridgeSpace(g)
    fun fridgeUpgradePrice(g: Game): Int = PantryRules.fridgeUpgradePrice(g)
    fun upgradeFridge(g: Game): Boolean = PantryRules.upgradeFridge(g)
    fun discard(g: Game, f: Food): Boolean = PantryRules.discard(g, f)

    // ================= cooking (CookRules) =================

    fun hasIngredients(g: Game, needs: Map<Food, Int>): Boolean = CookRules.hasIngredients(g, needs)
    fun canCook(g: Game, r: Recipe): Boolean = CookRules.canCook(g, r)
    fun cookAway(g: Game): Boolean = CookRules.cookAway(g)
    fun cookMillis(g: Game, ingredients: Int): Long = CookRules.cookMillis(g, ingredients)
    fun cooking(g: Game): Boolean = CookRules.cooking(g)
    fun cookReady(g: Game, now: Long = System.currentTimeMillis()): Boolean = CookRules.cookReady(g, now)
    fun cookSecondsLeft(g: Game, now: Long = System.currentTimeMillis()): Long = CookRules.cookSecondsLeft(g, now)
    fun cookProgress(g: Game, now: Long = System.currentTimeMillis()): Float = CookRules.cookProgress(g, now)
    fun cook(g: Game, r: Recipe): Boolean = CookRules.cook(g, r)
    fun match(pot: List<Food>): Recipe? = CookRules.match(pot)
    fun experiment(g: Game, pot: List<Food>): Boolean = CookRules.experiment(g, pot)
    fun cancelCook(g: Game, now: Long = System.currentTimeMillis()): Boolean = CookRules.cancelCook(g, now)
    fun collectCook(g: Game, now: Long = System.currentTimeMillis()): CookResult? = CookRules.collectCook(g, now)

    // ================= supermarket and stall (MarketRules) =================

    fun stockLeft(g: Game, f: Food, now: Long = System.currentTimeMillis()): Int = MarketRules.stockLeft(g, f, now)
    fun buyGrocery(g: Game, f: Food, n: Int, now: Long = System.currentTimeMillis()): Boolean = MarketRules.buyGrocery(g, f, n, now)
    fun stallPrice(f: Food, n: Int, level: PriceLevel): Int = MarketRules.stallPrice(f, n, level)
    fun listItem(g: Game, slot: Int, f: Food, n: Int, level: PriceLevel, now: Long = System.currentTimeMillis()): Boolean =
        MarketRules.listItem(g, slot, f, n, level, now)
    fun collectStall(g: Game, slot: Int, now: Long = System.currentTimeMillis()): Boolean = MarketRules.collectStall(g, slot, now)

    // ================= garden (GardenRules) =================

    fun plant(g: Game, index: Int, crop: Crop): Boolean = GardenRules.plant(g, index, crop)
    fun water(g: Game, index: Int): Boolean = GardenRules.water(g, index)
    fun harvest(g: Game, index: Int): Boolean = GardenRules.harvest(g, index)
    fun minutesLeft(p: Plot): Int = GardenRules.minutesLeft(p)
    fun plotSecondsLeft(g: Game, p: Plot, now: Long = System.currentTimeMillis()): Long = GardenRules.plotSecondsLeft(g, p, now)
    fun buyPlot(g: Game): Boolean = GardenRules.buyPlot(g)

    // ================= trips and friend visits (TripRules) =================

    fun checkTrip(g: Game, now: Long = System.currentTimeMillis()) = TripRules.checkTrip(g, now)
    fun tripSecondsLeft(g: Game, now: Long = System.currentTimeMillis()): Long = TripRules.tripSecondsLeft(g, now)
    fun tripProgress(g: Game, now: Long = System.currentTimeMillis()): Float = TripRules.tripProgress(g, now)
    fun placeText(g: Game): String = TripRules.placeText(g)
    fun awayText(g: Game): String = TripRules.awayText(g)
    fun tripLengthOf(g: Game, place: Place): Long = TripRules.tripLengthOf(g, place)
    fun hosting(g: Game, now: Long = System.currentTimeMillis()): Boolean = TripRules.hosting(g, now)
    fun startTrip(g: Game, place: Place): Boolean = TripRules.startTrip(g, place)
    fun visitsLeft(g: Game, code: String, now: Long = System.currentTimeMillis()): Int = TripRules.visitsLeft(g, code, now)
    fun canVisit(g: Game, code: String, name: String): Boolean = TripRules.canVisit(g, code, name)
    fun startVisit(g: Game, code: String, name: String, hearts: Int = 0): Boolean =
        TripRules.startVisit(g, code, name, hearts)
    fun undoVisit(g: Game) = TripRules.undoVisit(g)
    fun welcomeGuest(g: Game, id: String, name: String, until: Long = 0): Boolean =
        TripRules.welcomeGuest(g, id, name, until)

    // ================= daily gift, achievements, missions (GoalRules) =================

    fun claimDailyGift(g: Game, now: Long = System.currentTimeMillis()): Boolean = GoalRules.claimDailyGift(g, now)
    fun checkAchievements(g: Game): List<Achievement> = GoalRules.checkAchievements(g)
    fun claimable(g: Game): Int = GoalRules.claimable(g)
    fun claimAchievement(g: Game, a: Achievement): Boolean = GoalRules.claimAchievement(g, a)
    fun counter(g: Game, m: Mission): Int = GoalRules.counter(g, m)
    fun refreshMissions(g: Game, now: Long = System.currentTimeMillis()) = GoalRules.refreshMissions(g, now)
    fun missionProgress(g: Game, i: Int): Int = GoalRules.missionProgress(g, i)
    fun missionReady(g: Game, i: Int): Boolean = GoalRules.missionReady(g, i)
    fun claimMission(g: Game, i: Int): Boolean = GoalRules.claimMission(g, i)
    fun claimMissionBonus(g: Game): Boolean = GoalRules.claimMissionBonus(g)
    fun missionsWaiting(g: Game): Int = GoalRules.missionsWaiting(g)

    // ================= the pet's dream and diary (DreamRules) =================

    fun dreamProgress(g: Game): Int = DreamRules.progress(g)
    /** True the moment the dream comes true; call after every change. */
    fun checkDream(g: Game): Boolean = DreamRules.check(g)
    fun diaryPages(g: Game): List<String> = DreamRules.pages(g)

    // ================= tastes and Teka-teki Rasa (TasteRules) =================

    fun madeOf(f: Food): Set<Food> = TasteRules.madeOf(f)
    fun taste(g: Game, f: Food): Int = TasteRules.taste(g, f)
    fun tasteHint(s: Species): String = TasteRules.tasteHint(s)
    fun riddleClues(g: Game): List<String> = TasteRules.riddleClues(g)
    fun refreshRiddle(g: Game, now: Long = System.currentTimeMillis()) = TasteRules.refreshRiddle(g, now)
    fun canBuyClue(g: Game): Boolean = TasteRules.canBuyClue(g)
    fun buyClue(g: Game): Boolean = TasteRules.buyClue(g)
}
