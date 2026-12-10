package com.telurku.app.game

/** The garden: crops growing each minute, planting, watering, harvesting and new plots. */
internal object GardenRules {

    /** One game minute of growth; rain counts as watering. */
    fun step(g: Game, time: Long) {
        val rain = WorldRules.weatherAt(time) == Weather.HUJAN
        for (p in g.plots) {
            if (p.crop == null || p.ready) continue
            p.grown += if (p.watered || rain) 1.5 else 1.0
        }
    }

    fun plant(g: Game, index: Int, crop: Crop): Boolean {
        val p = g.plots.getOrNull(index) ?: return false
        if (p.crop != null) return false
        if (g.coins < crop.seedPrice) { g.message = "Koinnya kurang. Benih ${crop.label} harganya ${crop.seedPrice} koin."; return false }
        if (index >= g.plotsOwned) return false
        if (Meta.level(g) < crop.level) { g.message = "Benih ${crop.label} terbuka di Level ${crop.level}."; return false }
        val season = crop.season
        if (season != null && season != WorldRules.seasonAt(System.currentTimeMillis())) {
            g.message = "${crop.label} hanya bisa ditanam di ${season.label}."
            return false
        }
        g.coins -= crop.seedPrice
        g.planted++
        Meta.addXp(g, 1)
        p.crop = crop
        p.grown = 0.0
        p.watered = false
        g.message = "Benih ${crop.label} ditanam. Jangan lupa disiram!"
        return true
    }

    fun water(g: Game, index: Int): Boolean {
        val p = g.plots.getOrNull(index) ?: return false
        if (p.crop == null || p.ready || p.watered) return false
        p.watered = true
        g.message = "Byur! ${p.crop?.label} disiram dan tumbuh lebih cepat."
        return true
    }

    fun harvest(g: Game, index: Int): Boolean {
        val p = g.plots.getOrNull(index) ?: return false
        val crop = p.crop ?: return false
        if (!p.ready) return false
        val bonus = WorldRules.seasonBonus(crop, System.currentTimeMillis())
        val n = crop.harvest + bonus
        if (PantryRules.fridgeSpace(g) < n) { g.message = "Kulkas penuh. Buang atau jual dulu."; return false }
        g.pantry[crop.food] = (g.pantry[crop.food] ?: 0) + n
        g.harvests++
        if (bonus > 0) g.seasonHarvests++
        DreamRules.note(g, "Kita panen ${crop.label}!")
        Meta.addXp(g, 3)
        p.crop = null
        p.grown = 0.0
        p.watered = false
        g.message = "Panen $n ${crop.label}!" + if (bonus > 0) " (+1 musim)" else " Masuk kulkas."
        return true
    }

    fun minutesLeft(p: Plot): Int {
        val c = p.crop ?: return 0
        val speed = if (p.watered) 1.5 else 1.0
        return ((c.growMinutes - p.grown) / speed).toInt().coerceAtLeast(0)
    }

    /** Real seconds until the plot is ready (for the countdown). */
    fun plotSecondsLeft(g: Game, p: Plot, now: Long): Long {
        val c = p.crop ?: return 0
        if (p.ready) return 0
        val rain = WorldRules.weatherAt(now) == Weather.HUJAN
        val speed = if (p.watered || rain) 1.5 else 1.0
        val factor = WorldRules.speed(g)
        val gameMin = (c.growMinutes - p.grown) / speed
        val sinceUpdate = (now - g.lastUpdate) / 1000.0
        return (gameMin * 60.0 / factor - sinceUpdate).toLong().coerceAtLeast(0)
    }

    fun buyPlot(g: Game): Boolean {
        if (g.plotsOwned >= Engine.MAX_PLOTS) return false
        if (g.plotsOwned >= Meta.maxPlots(g)) { g.message = "Petak berikutnya terbuka di Level ${g.plotsOwned - 2}."; return false }
        val price = Engine.PLOT_PRICES[g.plotsOwned]
        if (g.coins < price) { g.message = "Koinnya kurang. Petak baru harganya $price koin."; return false }
        g.coins -= price
        g.plotsOwned++
        g.message = "Petak kebun ke-${g.plotsOwned} dibuka!"
        return true
    }
}
