package com.telurku.app.game

/** Buying, wearing and placing accessories, outfits and decorations. */
internal object StyleRules {

    fun buy(g: Game, a: Accessory): Boolean {
        if (a in g.owned) return false
        if (!Meta.themeOpen(g, a.theme)) { g.message = "Tema ${a.theme?.label} terbuka di Level ${a.theme?.level}."; return false }
        if (g.coins < a.price) { g.message = "Koinnya kurang. ${a.label} harganya ${a.price} koin."; return false }
        g.coins -= a.price
        g.owned.add(a)
        if (a.outfit) g.outfit = a else g.equipped = a
        Meta.addXp(g, 2)
        g.message = "${a.label} dibeli dan langsung dipakai!"
        Meta.checkThemeSets(g)
        return true
    }

    fun buyDecor(g: Game, d: Decor): Boolean {
        if (d in g.ownedDecor) return false
        if (!Meta.themeOpen(g, d.theme)) { g.message = "Tema ${d.theme?.label} terbuka di Level ${d.theme?.level}."; return false }
        if (g.coins < d.price) { g.message = "Koinnya kurang. ${d.label} harganya ${d.price} koin."; return false }
        g.coins -= d.price
        g.ownedDecor.add(d)
        place(g, d)
        Meta.addXp(g, 2)
        g.message = "${d.label} dibeli dan langsung dipasang!"
        Meta.checkThemeSets(g)
        return true
    }

    /** Puts a decoration in the room. Walls and rugs replace the one already there. */
    fun place(g: Game, d: Decor) {
        if (d !in g.ownedDecor) return
        if (d.slot.single) g.placedDecor.removeAll { it.slot == d.slot }
        g.placedDecor.add(d)
        DreamRules.decorated(g, d)
        g.message = "${d.label} dipasang."
    }

    fun unplace(g: Game, d: Decor) {
        g.placedDecor.remove(d)
        g.message = "${d.label} dilepas."
    }

    fun wear(g: Game, a: Accessory?) {
        if (a != null && a !in g.owned) return
        if (a?.outfit == true) g.outfit = a else g.equipped = a
        g.message = if (a == null) "Aksesori dilepas." else "${g.name} memakai ${a.label}."
    }

    fun takeOff(g: Game, a: Accessory) {
        if (g.outfit == a) g.outfit = null
        if (g.equipped == a) g.equipped = null
        g.message = "${a.label} dilepas."
    }
}
