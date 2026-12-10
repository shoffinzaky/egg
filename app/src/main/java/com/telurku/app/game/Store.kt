package com.telurku.app.game

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Saves the game as one small JSON string in SharedPreferences.
 *
 * Update safety: the prefs file and key never change (installing a new APK over the old one
 * keeps them). Every field is read with a default, an unknown enum name is skipped instead of
 * failing, and the last save that loaded fine is kept as a backup. If a save cannot be read at
 * all it is parked under "game_broken" and never overwritten.
 */
object Store {
    private const val PREFS = "telurku"        // do not rename: this is where old saves live
    private const val KEY = "game"
    private const val KEY_BACKUP = "game_backup"
    private const val KEY_BROKEN = "game_broken"

    fun load(context: Context): Game {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY, null)
        if (raw != null) {
            parse(raw)?.let { g ->
                prefs.edit().putString(KEY_BACKUP, raw).apply()
                return g
            }
            if (prefs.getString(KEY_BROKEN, null) == null) prefs.edit().putString(KEY_BROKEN, raw).apply()
        }
        // main save missing or unreadable: try the backup before starting over
        prefs.getString(KEY_BACKUP, null)?.let { b -> parse(b)?.let { return it } }
        return Engine.newGame()
    }

    private fun parse(raw: String): Game? = try {
        fromJson(JSONObject(raw))
    } catch (e: Exception) {
        null
    }

    fun save(context: Context, g: Game) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, toJson(g).toString()).apply()
    }

    private inline fun <reified T : Enum<T>> enumOf(name: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default

    private inline fun <reified T : Enum<T>> enumOrNull(name: String?): T? =
        enumValues<T>().firstOrNull { it.name == name }

    private inline fun <reified T : Enum<T>> readSet(o: JSONObject, key: String, into: MutableSet<T>) {
        val arr = o.optJSONArray(key) ?: return
        for (i in 0 until arr.length()) enumOrNull<T>(arr.optString(i))?.let { into.add(it) }
    }

    /** The whole save as text (cloud backup). */
    fun exportJson(g: Game): String = toJson(g).toString()

    /** A save read back from [exportJson]; null when it is not a valid save. */
    fun importJson(raw: String): Game? = parse(raw)

    private fun toJson(g: Game): JSONObject = JSONObject().apply {
        put("version", 12)
        put("name", g.name)
        put("species", g.species.name)
        put("trait", g.trait.name)
        put("eggRarity", g.eggRarity.name)
        put("stage", g.stage.name)
        put("form", g.form.name)
        put("ageMinutes", g.ageMinutes)
        put("hunger", g.hunger)
        put("happy", g.happy)
        put("energy", g.energy)
        put("clean", g.clean)
        put("health", g.health)
        put("poops", g.poops)
        put("poopTimer", g.poopTimer)
        put("sick", g.sick)
        put("asleep", g.asleep)
        put("careMistakes", g.careMistakes)
        put("meals", g.meals)
        put("snacks", g.snacks)
        put("runawayCount", g.runawayCount)
        put("neglectMinutes", g.neglectMinutes)
        put("runaway", g.runaway)
        put("retired", g.retired)
        put("lastUpdate", g.lastUpdate)
        put("message", g.message)
        put("generation", g.generation)
        put("bestCatch", g.bestCatch)
        put("bestJump", g.bestJump)
        put("coins", g.coins)
        put("owned", JSONArray(g.owned.map { it.name }))
        put("equipped", g.equipped?.name ?: "")
        put("lastGiftDay", g.lastGiftDay)
        put("fastMode", g.fastMode)
        put("ownedDecor", JSONArray(g.ownedDecor.map { it.name }))
        put("placedDecor", JSONArray(g.placedDecor.map { it.name }))
        put("pantry", JSONObject().apply { g.pantry.forEach { (f, n) -> put(f.name, n) } })
        put("plots", JSONArray().apply {
            g.plots.forEach { p ->
                put(JSONObject().apply {
                    put("crop", p.crop?.name ?: "")
                    put("grown", p.grown)
                    put("watered", p.watered)
                })
            }
        })
        put("plotsOwned", g.plotsOwned)
        put("exploring", g.exploring?.name ?: "")
        put("exploreLeft", g.exploreLeft)
        put("tripEndsAt", g.tripEndsAt)
        put("tripLength", g.tripLength)
        put("cooks", g.cooks)
        put("sold", g.sold)
        put("bestLines", g.bestLines)
        put("bestCardMoves", g.bestCardMoves)
        put("bestCrab", g.bestCrab)
        put("unlocked", JSONArray(g.unlocked.map { it.name }))
        put("claimed", JSONArray(g.claimed.map { it.name }))
        put("totalMeals", g.totalMeals)
        put("totalBaths", g.totalBaths)
        put("gamesPlayed", g.gamesPlayed)
        put("harvests", g.harvests)
        put("trips", g.trips)
        put("bestGuess", g.bestGuess)
        put("loyalRetired", g.loyalRetired)
        put("soundOn", g.soundOn)
        put("musicOn", g.musicOn)
        put("stall", JSONArray().apply {
            g.stall.forEach { s ->
                put(JSONObject().apply {
                    put("food", s.food?.name ?: "")
                    put("count", s.count)
                    put("coins", s.coins)
                    put("sellAt", s.sellAt)
                    put("listedAt", s.listedAt)
                })
            }
        })
        put("recipes", JSONArray(g.recipes.map { it.name }))
        put("stallSales", g.stallSales)
        put("groceries", g.groceries)
        put("planted", g.planted)
        put("missionDay", g.missionDay)
        put("missions", JSONArray(g.missions.map { it.name }))
        put("missionBase", JSONArray(g.missionBase.toList()))
        put("missionClaimed", JSONArray(g.missionClaimed.toList()))
        put("missionBonus", g.missionBonus)
        put("missionsDone", g.missionsDone)
        put("wish", g.wish?.name ?: "")
        put("wishLeft", g.wishLeft)
        put("wishCooldown", g.wishCooldown)
        put("wishesDone", g.wishesDone)
        put("xp", g.xp)
        put("levelPaid", g.levelPaid)
        put("outfit", g.outfit?.name ?: "")
        put("streak", g.streak)
        put("themeSets", JSONArray(g.themeSets.map { it.name }))
        put("giftBox", g.giftBox)
        put("giftTimer", g.giftTimer)
        put("birthdayDone", g.birthdayDone)
        put("bestFish", g.bestFish)
        put("bestRush", g.bestRush)
        put("merchantDay", g.merchantDay)
        put("merchantSold", JSONArray(g.merchantSold.toList()))
        put("fridgeLevel", g.fridgeLevel)
        put("cookFood", g.cookFood?.name ?: "")
        put("cookCount", g.cookCount)
        put("cookRecipe", g.cookRecipe?.name ?: "")
        put("cookMixed", g.cookMixed)
        put("cookEndsAt", g.cookEndsAt)
        put("cookLength", g.cookLength)
        put("cookUsed", JSONObject().apply { g.cookUsed.forEach { (f, n) -> put(f.name, n) } })
        put("superDay", g.superDay)
        put("superBought", JSONObject().apply { g.superBought.forEach { (f, n) -> put(f.name, n) } })
        put("booksOwned", JSONArray(g.booksOwned.map { it.name }))
        put("booksRead", JSONArray(g.booksRead.map { it.name }))
        put("quizPerfect", JSONArray(g.quizPerfect.map { it.name }))
        put("bookmarks", JSONObject().apply { g.bookmarks.forEach { (b, p) -> put(b.name, p) } })
        put("readTimes", g.readTimes)
        put("rereadDay", g.rereadDay)
        put("rereadToday", JSONArray(g.rereadToday.map { it.name }))
        put("endings", JSONArray(g.endings.toList()))
        put("seasonHarvests", g.seasonHarvests)
        put("visitName", g.visitName)
        put("visitCode", g.visitCode)
        put("visitDay", g.visitDay)
        put("visitedToday", JSONArray(g.visitedToday.toList()))
        put("visits", g.visits)
        put("hostUntil", g.hostUntil)
        put("visitCount", JSONObject().apply { g.visitCount.forEach { (c, n) -> put(c, n) } })
        put("music", g.music)
        put("visitHearts", g.visitHearts)
        put("twoStepCooks", g.twoStepCooks)
        put("bestHearts", g.bestHearts)
        put("riddle", g.riddle?.name ?: "")
        put("riddleDay", g.riddleDay)
        put("riddleHints", g.riddleHints)
        put("riddleDone", g.riddleDone)
        put("riddlesSolved", g.riddlesSolved)
        put("tasteKnown", JSONArray(g.tasteKnown.map { it.name }))
        put("cookedDishes", JSONArray(g.cookedDishes.map { it.name }))
        put("foodQuizDay", g.foodQuizDay)
        put("foodQuizzes", g.foodQuizzes)
        put("seenNews", g.seenNews)
        put("tutorialDone", g.tutorialDone)
        put("dream", g.dream?.name ?: "")
        put("dreamBase", g.dreamBase)
        put("dreamDone", g.dreamDone)
        put("petDishes", JSONArray(g.petDishes.map { it.name }))
        put("petPlaces", JSONArray(g.petPlaces.map { it.name }))
        put("petTastes", JSONArray(g.petTastes.map { it.name }))
        put("petDecor", JSONArray(g.petDecor.map { it.name }))
        put("diaryDay", g.diaryDay)
        put("diaryToday", JSONArray(g.diaryToday))
        put("diaryFact", g.diaryFact)
        put("diary", JSONArray(g.diary))
        put("notifyOff", JSONArray(g.notifyOff.map { it.name }))
        put("backupKey", g.backupKey)
        put("backupAt", g.backupAt)
        put("guestsSeen", JSONArray(g.guestsSeen.toList().takeLast(40)))
        put("album", JSONArray().apply {
            g.album.forEach { ph ->
                put(JSONObject().apply {
                    put("title", ph.title)
                    put("species", ph.species.name)
                    put("stage", ph.stage.name)
                    put("form", ph.form.name)
                    put("day", ph.day)
                    put("time", ph.time)
                })
            }
        })
        put("discovered", JSONArray(g.discovered.toList()))
        put("memories", JSONArray().apply {
            g.memories.forEach { m ->
                put(JSONObject().apply {
                    put("name", m.name)
                    put("species", m.species.name)
                    put("form", m.form.name)
                    put("trait", m.trait.name)
                    put("days", m.days)
                    put("destination", m.destination)
                    put("dream", m.dream?.name ?: "")
                    put("dreamDone", m.dreamDone)
                })
            }
        })
    }

    private fun fromJson(o: JSONObject): Game = Game().apply {
        name = o.optString("name", name)
        species = enumOf(o.optString("species"), species)
        trait = enumOf(o.optString("trait"), trait)
        eggRarity = enumOf(o.optString("eggRarity"), eggRarity)
        stage = enumOf(o.optString("stage"), stage)
        form = enumOf(o.optString("form"), form)
        ageMinutes = o.optLong("ageMinutes", ageMinutes)
        hunger = o.optDouble("hunger", hunger)
        happy = o.optDouble("happy", happy)
        energy = o.optDouble("energy", energy)
        clean = o.optDouble("clean", clean)
        health = o.optDouble("health", health)
        poops = o.optInt("poops", poops)
        poopTimer = o.optInt("poopTimer", poopTimer)
        sick = o.optBoolean("sick", sick)
        asleep = o.optBoolean("asleep", asleep)
        careMistakes = o.optInt("careMistakes", careMistakes)
        meals = o.optInt("meals", meals)
        snacks = o.optInt("snacks", snacks)
        runawayCount = o.optInt("runawayCount", runawayCount)
        neglectMinutes = o.optInt("neglectMinutes", neglectMinutes)
        runaway = o.optBoolean("runaway", runaway)
        retired = o.optBoolean("retired", retired)
        lastUpdate = o.optLong("lastUpdate", lastUpdate)
        message = o.optString("message", message)
        generation = o.optInt("generation", generation)
        bestCatch = o.optInt("bestCatch", bestCatch)
        bestJump = o.optInt("bestJump", bestJump)
        coins = o.optInt("coins", coins)
        readSet(o, "owned", owned)
        equipped = enumOrNull<Accessory>(o.optString("equipped", ""))
        lastGiftDay = o.optInt("lastGiftDay", lastGiftDay)
        fastMode = o.optBoolean("fastMode", fastMode)
        readSet(o, "ownedDecor", ownedDecor)
        readSet(o, "placedDecor", placedDecor)
        o.optJSONObject("pantry")?.let { obj ->
            for (f in Food.entries) {
                val n = obj.optInt(f.name, 0)
                if (n > 0) pantry[f] = n
            }
        }
        o.optJSONArray("plots")?.let { arr ->
            for (i in 0 until minOf(arr.length(), plots.size)) {
                val p = arr.optJSONObject(i) ?: continue
                plots[i].crop = enumOrNull<Crop>(p.optString("crop", ""))
                plots[i].grown = p.optDouble("grown", 0.0)
                plots[i].watered = p.optBoolean("watered", false)
            }
        }
        plotsOwned = o.optInt("plotsOwned", 3).coerceIn(3, plots.size)
        exploring = enumOrNull<Place>(o.optString("exploring", ""))
        exploreLeft = o.optInt("exploreLeft", 0)
        tripEndsAt = o.optLong("tripEndsAt", 0L)
        tripLength = o.optLong("tripLength", 0L)
        exploring?.let { place ->
            // saves from before v5 counted the trip in game minutes
            if (tripEndsAt == 0L) tripEndsAt = lastUpdate + exploreLeft * 60_000L
            if (tripLength <= 0L) tripLength = place.minutes * 60_000L
        }
        cooks = o.optInt("cooks", 0)
        sold = o.optInt("sold", 0)
        bestLines = o.optInt("bestLines", 0)
        bestCardMoves = o.optInt("bestCardMoves", 0)
        bestCrab = o.optInt("bestCrab", 0)
        readSet(o, "unlocked", unlocked)
        if (o.has("claimed")) readSet(o, "claimed", claimed)
        else claimed.addAll(unlocked)          // before v6 the reward was paid on unlock
        totalMeals = o.optInt("totalMeals", 0)
        totalBaths = o.optInt("totalBaths", 0)
        gamesPlayed = o.optInt("gamesPlayed", 0)
        harvests = o.optInt("harvests", 0)
        trips = o.optInt("trips", 0)
        bestGuess = o.optInt("bestGuess", 0)
        loyalRetired = o.optBoolean("loyalRetired", false)
        soundOn = o.optBoolean("soundOn", true)
        musicOn = o.optBoolean("musicOn", true)
        o.optJSONArray("stall")?.let { arr ->
            for (i in 0 until minOf(arr.length(), stall.size)) {
                val s = arr.optJSONObject(i) ?: continue
                stall[i].food = enumOrNull<Food>(s.optString("food", ""))
                stall[i].count = s.optInt("count", 0)
                stall[i].coins = s.optInt("coins", 0)
                stall[i].sellAt = s.optLong("sellAt", 0L)
                stall[i].listedAt = s.optLong("listedAt", 0L)
            }
        }
        readSet(o, "recipes", recipes)
        stallSales = o.optInt("stallSales", 0)
        groceries = o.optInt("groceries", 0)
        planted = o.optInt("planted", 0)
        missionDay = o.optInt("missionDay", -1)
        o.optJSONArray("missions")?.let { arr ->
            for (i in 0 until arr.length()) enumOrNull<Mission>(arr.optString(i))?.let { missions.add(it) }
        }
        if (missions.size != 3) { missions.clear(); missionDay = -1 }
        o.optJSONArray("missionBase")?.let { arr ->
            for (i in 0 until minOf(arr.length(), 3)) missionBase[i] = arr.optInt(i, 0)
        }
        o.optJSONArray("missionClaimed")?.let { arr ->
            for (i in 0 until minOf(arr.length(), 3)) missionClaimed[i] = arr.optBoolean(i, false)
        }
        missionBonus = o.optBoolean("missionBonus", false)
        missionsDone = o.optInt("missionsDone", 0)
        wish = enumOrNull<Food>(o.optString("wish", ""))
        wishLeft = o.optInt("wishLeft", 0)
        wishCooldown = o.optInt("wishCooldown", 90)
        wishesDone = o.optInt("wishesDone", 0)
        if (o.has("xp")) {
            xp = o.optInt("xp", 0)
            levelPaid = o.optInt("levelPaid", 1)
        } else {
            // saves from before v7: give XP for what was already done, without paying old level rewards
            xp = totalMeals * 2 + totalBaths * 3 + gamesPlayed * 4 + harvests * 3 + cooks * 4 +
                stallSales * 4 + trips * 6 + missionsDone * 8 + claimed.size * 10 + (generation - 1) * 40
            levelPaid = Meta.levelOf(xp)
        }
        outfit = enumOrNull<Accessory>(o.optString("outfit", ""))
        streak = o.optInt("streak", 0)
        readSet(o, "themeSets", themeSets)
        giftBox = o.optBoolean("giftBox", false)
        giftTimer = o.optInt("giftTimer", 240)
        birthdayDone = o.optBoolean("birthdayDone", ageMinutes >= Meta.BIRTHDAY_MIN)
        bestFish = o.optInt("bestFish", 0)
        bestRush = o.optInt("bestRush", 0)
        merchantDay = o.optInt("merchantDay", 0)
        o.optJSONArray("merchantSold")?.let { arr -> for (i in 0 until arr.length()) merchantSold.add(arr.optString(i)) }
        fridgeLevel = o.optInt("fridgeLevel", 0).coerceIn(0, Engine.FRIDGE_SIZES.size - 1)
        cookFood = enumOrNull<Food>(o.optString("cookFood", ""))
        cookCount = o.optInt("cookCount", 0)
        cookRecipe = enumOrNull<Recipe>(o.optString("cookRecipe", ""))
        cookMixed = o.optBoolean("cookMixed", false)
        cookEndsAt = o.optLong("cookEndsAt", 0L)
        cookLength = o.optLong("cookLength", 0L)
        o.optJSONObject("cookUsed")?.let { obj ->
            for (f in Food.entries) {
                val n = obj.optInt(f.name, 0)
                if (n > 0) cookUsed[f] = n
            }
        }
        superDay = o.optInt("superDay", 0)
        o.optJSONObject("superBought")?.let { obj ->
            for (f in Food.entries) {
                val n = obj.optInt(f.name, 0)
                if (n > 0) superBought[f] = n
            }
        }
        readSet(o, "booksOwned", booksOwned)
        readSet(o, "booksRead", booksRead)
        readSet(o, "quizPerfect", quizPerfect)
        o.optJSONObject("bookmarks")?.let { obj ->
            for (b in Book.entries) {
                val p = obj.optInt(b.name, 0)
                if (p > 0) bookmarks[b] = p
            }
        }
        readTimes = o.optInt("readTimes", booksRead.size)
        rereadDay = o.optInt("rereadDay", 0)
        readSet(o, "rereadToday", rereadToday)
        o.optJSONArray("endings")?.let { arr -> for (i in 0 until arr.length()) endings.add(arr.optString(i)) }
        seasonHarvests = o.optInt("seasonHarvests", 0)
        visitName = o.optString("visitName", "")
        visitCode = o.optString("visitCode", "")
        visitDay = o.optLong("visitDay", 0L)
        o.optJSONArray("visitedToday")?.let { arr -> for (i in 0 until arr.length()) visitedToday.add(arr.optString(i)) }
        visits = o.optInt("visits", 0)
        hostUntil = o.optLong("hostUntil", 0L)
        val vc = o.optJSONObject("visitCount")
        if (vc != null) vc.keys().forEach { c -> visitCount[c] = vc.optInt(c, 0) }
        else visitedToday.forEach { c -> visitCount[c] = 1 }
        music = o.optString("music", "")
        visitHearts = o.optInt("visitHearts", 0)
        twoStepCooks = o.optInt("twoStepCooks", 0)
        bestHearts = o.optInt("bestHearts", 0)
        riddle = enumOrNull<Food>(o.optString("riddle"))
        riddleDay = o.optInt("riddleDay", 0)
        riddleHints = o.optInt("riddleHints", 0)
        riddleDone = o.optBoolean("riddleDone", false)
        riddlesSolved = o.optInt("riddlesSolved", 0)
        readSet(o, "tasteKnown", tasteKnown)
        if (o.has("cookedDishes")) readSet(o, "cookedDishes", cookedDishes)
        else recipes.filter { !it.starter }.forEach { cookedDishes.add(it.dish) }   // older saves: found recipes were cooked
        foodQuizDay = o.optInt("foodQuizDay", 0)
        foodQuizzes = o.optInt("foodQuizzes", 0)
        seenNews = o.optString("seenNews", "")
        tutorialDone = o.optBoolean("tutorialDone", true)   // players from before the guide already know the game
        // v21: older saves have no dream; the living pet gets one counted from now (DreamRules.ensure)
        dream = enumOrNull<Dream>(o.optString("dream"))
        dreamBase = o.optInt("dreamBase", 0)
        dreamDone = o.optBoolean("dreamDone", false)
        readSet(o, "petDishes", petDishes)
        readSet(o, "petPlaces", petPlaces)
        readSet(o, "petTastes", petTastes)
        readSet(o, "petDecor", petDecor)
        diaryDay = o.optInt("diaryDay", 0)
        o.optJSONArray("diaryToday")?.let { arr -> for (i in 0 until arr.length()) diaryToday.add(arr.optString(i)) }
        diaryFact = o.optString("diaryFact", "")
        o.optJSONArray("diary")?.let { arr -> for (i in 0 until arr.length()) diary.add(arr.optString(i)) }
        readSet(o, "notifyOff", notifyOff)
        backupKey = o.optString("backupKey", "")
        backupAt = o.optLong("backupAt", 0L)
        fastMode = false                     // v14: test mode was removed from Settings
        o.optJSONArray("guestsSeen")?.let { arr -> for (i in 0 until arr.length()) guestsSeen.add(arr.optString(i)) }
        o.optJSONArray("album")?.let { arr ->
            for (i in 0 until arr.length()) {
                val ph = arr.optJSONObject(i) ?: continue
                album.add(
                    Photo(
                        title = ph.optString("title", ""),
                        species = enumOf(ph.optString("species"), Species.KUCING),
                        stage = enumOf(ph.optString("stage"), Stage.BAYI),
                        form = enumOf(ph.optString("form"), Form.BIASA),
                        day = ph.optInt("day", 1),
                        time = ph.optLong("time", 0L),
                    )
                )
            }
        }
        o.optJSONArray("discovered")?.let { arr ->
            for (i in 0 until arr.length()) discovered.add(arr.optString(i))
        }
        o.optJSONArray("memories")?.let { arr ->
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i) ?: continue
                memories.add(
                    Memory(
                        name = m.optString("name", "?"),
                        species = enumOf(m.optString("species"), Species.KUCING),
                        form = enumOf(m.optString("form"), Form.BIASA),
                        trait = enumOf(m.optString("trait"), Trait.CERIA),
                        days = m.optInt("days", 0),
                        destination = m.optString("destination", ""),
                        dream = enumOrNull<Dream>(m.optString("dream")),
                        dreamDone = m.optBoolean("dreamDone", false),
                    )
                )
            }
        }
    }
}
