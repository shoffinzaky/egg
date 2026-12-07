package com.telurku.app.game

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Saves the game as one small JSON string in SharedPreferences. */
object Store {
    private const val PREFS = "telurku"
    private const val KEY = "game"

    fun load(context: Context): Game {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?: return Engine.newGame()
        return try {
            fromJson(JSONObject(raw))
        } catch (e: Exception) {
            Engine.newGame()
        }
    }

    fun save(context: Context, g: Game) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, toJson(g).toString()).apply()
    }

    private fun toJson(g: Game): JSONObject = JSONObject().apply {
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
        put("totalMeals", g.totalMeals)
        put("totalBaths", g.totalBaths)
        put("gamesPlayed", g.gamesPlayed)
        put("harvests", g.harvests)
        put("trips", g.trips)
        put("bestGuess", g.bestGuess)
        put("loyalRetired", g.loyalRetired)
        put("soundOn", g.soundOn)
        put("musicOn", g.musicOn)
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
                })
            }
        })
    }

    private fun fromJson(o: JSONObject): Game = Game().apply {
        name = o.optString("name", name)
        species = Species.valueOf(o.optString("species", species.name))
        trait = Trait.valueOf(o.optString("trait", trait.name))
        eggRarity = Rarity.valueOf(o.optString("eggRarity", eggRarity.name))
        stage = Stage.valueOf(o.optString("stage", stage.name))
        form = Form.valueOf(o.optString("form", form.name))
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
        o.optJSONArray("owned")?.let { arr ->
            for (i in 0 until arr.length()) {
                Accessory.entries.firstOrNull { it.name == arr.getString(i) }?.let { owned.add(it) }
            }
        }
        equipped = Accessory.entries.firstOrNull { it.name == o.optString("equipped", "") }
        lastGiftDay = o.optInt("lastGiftDay", lastGiftDay)
        fastMode = o.optBoolean("fastMode", fastMode)
        o.optJSONArray("ownedDecor")?.let { arr ->
            for (i in 0 until arr.length()) Decor.entries.firstOrNull { it.name == arr.getString(i) }?.let { ownedDecor.add(it) }
        }
        o.optJSONArray("placedDecor")?.let { arr ->
            for (i in 0 until arr.length()) Decor.entries.firstOrNull { it.name == arr.getString(i) }?.let { placedDecor.add(it) }
        }
        o.optJSONObject("pantry")?.let { obj ->
            for (f in Food.entries) {
                val n = obj.optInt(f.name, 0)
                if (n > 0) pantry[f] = n
            }
        }
        o.optJSONArray("plots")?.let { arr ->
            for (i in 0 until minOf(arr.length(), plots.size)) {
                val p = arr.getJSONObject(i)
                plots[i].crop = Crop.entries.firstOrNull { it.name == p.optString("crop", "") }
                plots[i].grown = p.optDouble("grown", 0.0)
                plots[i].watered = p.optBoolean("watered", false)
            }
        }
        exploring = Place.entries.firstOrNull { it.name == o.optString("exploring", "") }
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
        o.optJSONArray("unlocked")?.let { arr ->
            for (i in 0 until arr.length()) Achievement.entries.firstOrNull { it.name == arr.getString(i) }?.let { unlocked.add(it) }
        }
        totalMeals = o.optInt("totalMeals", 0)
        totalBaths = o.optInt("totalBaths", 0)
        gamesPlayed = o.optInt("gamesPlayed", 0)
        harvests = o.optInt("harvests", 0)
        trips = o.optInt("trips", 0)
        bestGuess = o.optInt("bestGuess", 0)
        loyalRetired = o.optBoolean("loyalRetired", false)
        soundOn = o.optBoolean("soundOn", true)
        musicOn = o.optBoolean("musicOn", true)
        o.optJSONArray("discovered")?.let { arr ->
            for (i in 0 until arr.length()) discovered.add(arr.getString(i))
        }
        o.optJSONArray("memories")?.let { arr ->
            for (i in 0 until arr.length()) {
                val m = arr.getJSONObject(i)
                memories.add(
                    Memory(
                        name = m.getString("name"),
                        species = Species.valueOf(m.getString("species")),
                        form = Form.valueOf(m.getString("form")),
                        trait = Trait.valueOf(m.getString("trait")),
                        days = m.getInt("days"),
                        destination = m.getString("destination"),
                    )
                )
            }
        }
    }
}
