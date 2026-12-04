package com.telurku.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.telurku.app.game.Form
import com.telurku.app.game.Game
import com.telurku.app.game.Rarity
import com.telurku.app.game.Species
import com.telurku.app.game.SpriteData
import com.telurku.app.game.Stage

object Pal {
    val outline = Color(0xFF3B2A4A)
    val eye = Color(0xFF2A1E33)
    val white = Color(0xFFFFFFFF)
    val crown = Color(0xFFFFD23F)
    val tear = Color(0xFF7FC8F8)

    // app chrome
    val bg = Color(0xFF2B2140)
    val panel = Color(0xFFFFF6E0)
    val ink = Color(0xFF3B2A4A)
    val mint = Color(0xFF7FD4C1)
    val pink = Color(0xFFFF8FA3)
    val yellow = Color(0xFFFFD23F)
    val blue = Color(0xFF7FC8F8)
    val orange = Color(0xFFF7A34B)
    val green = Color(0xFF6BCB77)
    val purple = Color(0xFF9B7BFF)
    val grey = Color(0xFFB9B1C6)

    fun species(s: Species): Map<Char, Color> = base + when (s) {
        Species.KUCING -> mapOf(
            'b' to Color(0xFFF7A34B), 'd' to Color(0xFFD9782E), 'l' to Color(0xFFFFE2B8),
            'a' to Color(0xFFFFFFFF), 'p' to Color(0xFFFF8FA3),
        )
        Species.RUBAH -> mapOf(
            'b' to Color(0xFFF26B3A), 'd' to Color(0xFFC24A22), 'l' to Color(0xFFFFF4E6),
            'a' to Color(0xFFFFFFFF), 'p' to Color(0xFFFFB3A1),
        )
        Species.NAGA -> mapOf(
            'b' to Color(0xFF6BCB77), 'd' to Color(0xFF3E9A52), 'l' to Color(0xFFF9E07F),
            'a' to Color(0xFF9B7BFF), 'p' to Color(0xFFFF8FA3),
        )
    }

    fun egg(r: Rarity): Map<Char, Color> = base + when (r) {
        Rarity.BIASA -> mapOf('y' to Color(0xFFFFF3C4), 'd' to Color(0xFFE8D39A))
        Rarity.JARANG -> mapOf('y' to Color(0xFFDDF3FF), 'd' to Color(0xFFA9D4EE))
        Rarity.LANGKA -> mapOf('y' to Color(0xFFFFE27A), 'd' to Color(0xFFE0B13A))
    }

    private val base = mapOf('o' to outline, 'e' to eye, 'w' to white, 'c' to crown)
}

object Sprites {
    fun forPet(species: Species, stage: Stage, form: Form): List<String> = when (species) {
        Species.KUCING -> when (stage) {
            Stage.TELUR -> SpriteData.EGG
            Stage.BAYI -> SpriteData.KUCING_BAYI
            Stage.ANAK -> SpriteData.KUCING_ANAK
            Stage.REMAJA -> SpriteData.KUCING_REMAJA
            Stage.DEWASA -> if (form == Form.GEMBUL) SpriteData.KUCING_GEMBUL else SpriteData.KUCING_DEWASA
        }
        Species.RUBAH -> when (stage) {
            Stage.TELUR -> SpriteData.EGG
            Stage.BAYI -> SpriteData.RUBAH_BAYI
            Stage.ANAK -> SpriteData.RUBAH_ANAK
            Stage.REMAJA -> SpriteData.RUBAH_REMAJA
            Stage.DEWASA -> if (form == Form.GEMBUL) SpriteData.RUBAH_GEMBUL else SpriteData.RUBAH_DEWASA
        }
        Species.NAGA -> when (stage) {
            Stage.TELUR -> SpriteData.EGG
            Stage.BAYI -> SpriteData.NAGA_BAYI
            Stage.ANAK -> SpriteData.NAGA_ANAK
            Stage.REMAJA -> SpriteData.NAGA_REMAJA
            Stage.DEWASA -> if (form == Form.GEMBUL) SpriteData.NAGA_GEMBUL else SpriteData.NAGA_DEWASA
        }
    }

    // Small props, drawn with their own colours.
    val POOP = listOf(
        "..o...",
        ".obo..",
        "obbbo.",
        "obbbbo",
        ".oooo.",
    )
    val POOP_PAL = mapOf('o' to Color(0xFF4A3426), 'b' to Color(0xFF8B5E3C))

    val RICE = listOf(
        ".wwww.",
        "wwwwww",
        "obbbbo",
        ".obbo.",
    )
    val RICE_PAL = mapOf('w' to Color.White, 'o' to Pal.outline, 'b' to Color(0xFF7FC8F8))

    val CAKE = listOf(
        "..r...",
        ".pppp.",
        "oyyyyo",
        "oyyyyo",
        ".oooo.",
    )
    val CAKE_PAL = mapOf('r' to Color(0xFFE84A5F), 'p' to Color(0xFFFFB6C9), 'y' to Color(0xFFFFE2B8), 'o' to Pal.outline)

    val LETTER = listOf(
        "oooooooo",
        "owwwwwwo",
        "oowwwwoo",
        "owowwowo",
        "owwoowwo",
        "oooooooo",
    )
    val LETTER_PAL = mapOf('o' to Pal.outline, 'w' to Color(0xFFFFF6E0))

    val FOOT = listOf(
        "o.o.o",
        ".....",
        ".ooo.",
        "ooooo",
        ".ooo.",
    )

    val FRUIT = listOf(
        "..g..",
        ".rrr.",
        "rrwrr",
        "rrrrr",
        ".rrr.",
    )

    val BAG = listOf(
        "..oooo..",
        "..o..o..",
        "oooooooo",
        "obbbbbbo",
        "obyyyybo",
        "obbbbbbo",
        "oooooooo",
    )
    val BAG_PAL = mapOf('o' to Pal.outline, 'b' to Color(0xFFB0703C), 'y' to Pal.yellow)
}

/** Draws a character-grid sprite. [px] is the size of one art pixel on screen. */
fun DrawScope.drawSprite(
    rows: List<String>,
    pal: Map<Char, Color>,
    left: Float,
    top: Float,
    px: Float,
    eyesClosed: Boolean = false,
    flip: Boolean = false,
) {
    val w = rows.maxOf { it.length }
    val body = pal['b'] ?: pal['y'] ?: Color.Transparent
    for (y in rows.indices) {
        val row = rows[y]
        for (x in row.indices) {
            val c = row[x]
            if (c == '.' || c == ' ') continue
            var color = pal[c] ?: continue
            if (c == 'e' && eyesClosed) {
                val isTop = y + 1 < rows.size && x < rows[y + 1].length && rows[y + 1][x] == 'e'
                color = if (isTop) body else pal['o'] ?: color
            }
            val dx = if (flip) w - 1 - x else x
            drawRect(color, Offset(left + dx * px, top + y * px), Size(px + 0.5f, px + 0.5f))
        }
    }
}

/** Same as [drawSprite] but every non-empty pixel gets one colour (silhouettes, footprints). */
fun DrawScope.drawSilhouette(rows: List<String>, color: Color, left: Float, top: Float, px: Float) {
    for (y in rows.indices) for (x in rows[y].indices) {
        if (rows[y][x] == '.') continue
        drawRect(color, Offset(left + x * px, top + y * px), Size(px + 0.5f, px + 0.5f))
    }
}

/** Draws the current pet (or egg) with the right colours, eyes and crown. */
fun DrawScope.drawPet(
    g: Game,
    left: Float,
    top: Float,
    px: Float,
    eyesClosed: Boolean,
    flip: Boolean = false,
) {
    drawPetOf(g.species, g.stage, g.form, g.eggRarity, left, top, px, eyesClosed, flip)
}

fun DrawScope.drawPetOf(
    species: Species,
    stage: Stage,
    form: Form,
    eggRarity: Rarity,
    left: Float,
    top: Float,
    px: Float,
    eyesClosed: Boolean = false,
    flip: Boolean = false,
) {
    if (stage == Stage.TELUR) {
        drawSprite(SpriteData.EGG, Pal.egg(eggRarity), left, top, px)
        when (eggRarity) {
            Rarity.JARANG -> listOf(5 to 7, 9 to 6, 7 to 10, 11 to 9, 4 to 11).forEach { (x, y) ->
                drawRect(Pal.blue, Offset(left + x * px, top + y * px), Size(px * 2, px * 2))
            }
            Rarity.LANGKA -> listOf(6 to 8, 10 to 7, 8 to 11).forEach { (x, y) ->
                drawRect(Pal.white, Offset(left + x * px, top + y * px), Size(px, px))
                drawRect(Pal.white, Offset(left + (x - 1) * px, top + y * px), Size(px * 3, px * 0.5f))
            }
            Rarity.BIASA -> Unit
        }
        return
    }
    val rows = Sprites.forPet(species, stage, form)
    drawSprite(rows, Pal.species(species), left, top, px, eyesClosed, flip)
    if (stage == Stage.DEWASA && form == Form.BINTANG) {
        drawSprite(SpriteData.CROWN, mapOf('c' to Pal.crown), left, top - px, px)
    }
}
