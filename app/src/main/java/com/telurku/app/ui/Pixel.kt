package com.telurku.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.telurku.app.game.Accessory
import com.telurku.app.game.Food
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
        Species.KELINCI -> mapOf(
            'b' to Color(0xFFF4EDF7), 'd' to Color(0xFFC9BBD6), 'l' to Color(0xFFFFD6E0),
            'a' to Color(0xFFFFFFFF), 'p' to Color(0xFFFF8FA3),
        )
        Species.PINGUIN -> mapOf(
            'b' to Color(0xFF4A5D9E), 'd' to Color(0xFF34437A), 'l' to Color(0xFFFFFFFF),
            'a' to Color(0xFFFFA640), 'p' to Color(0xFFFF8FA3),
        )
        Species.NAGA_EMAS -> mapOf(
            'b' to Color(0xFFFFC93C), 'd' to Color(0xFFD99A1E), 'l' to Color(0xFFFFF3C4),
            'a' to Color(0xFFFF6B6B), 'p' to Color(0xFFFF8FA3),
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
        Rarity.SUPER -> mapOf('y' to Color(0xFFFFF6FB), 'd' to Color(0xFFE5D4F5))
    }

    private val base = mapOf('o' to outline, 'e' to eye, 'w' to white, 'c' to crown)
}

object Sprites {
    fun forPet(species: Species, stage: Stage, form: Form): List<String> {
        val suffix = when (stage) {
            Stage.TELUR -> return SpriteData.EGG
            Stage.BAYI -> "BAYI"
            Stage.ANAK -> "ANAK"
            Stage.REMAJA -> "REMAJA"
            Stage.DEWASA -> if (form == Form.GEMBUL) "GEMBUL" else "DEWASA"
        }
        return SpriteData.ALL["${species.art}_$suffix"] ?: SpriteData.EGG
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

    val FISH = listOf(
        ".oooo..o",
        "obbbbooo",
        "obebbbbo",
        "obbbbooo",
        ".oooo..o",
    )
    val FISH_PAL = mapOf('o' to Pal.outline, 'b' to Color(0xFFF7A34B), 'e' to Pal.eye)

    val ICE = listOf(
        ".pp.",
        "pppp",
        "wwww",
        "oyyo",
        ".oo.",
        ".oo.",
    )
    val ICE_PAL = mapOf('p' to Color(0xFFFFB6C9), 'w' to Color.White, 'y' to Color(0xFFE0B13A), 'o' to Pal.outline)

    val FRUIT_PAL = mapOf('r' to Color(0xFFE84A5F), 'g' to Color(0xFF3E9A52), 'w' to Color.White)

    fun food(f: Food): Pair<List<String>, Map<Char, Color>> = when (f) {
        Food.NASI -> RICE to RICE_PAL
        Food.KUE -> CAKE to CAKE_PAL
        Food.BUAH -> FRUIT to FRUIT_PAL
        Food.IKAN -> FISH to FISH_PAL
        Food.ES_KRIM -> ICE to ICE_PAL
        Food.WORTEL -> CropArt.WORTEL to CropArt.PAL
        Food.JAGUNG -> CropArt.JAGUNG to CropArt.PAL
        Food.STROBERI -> CropArt.STROBERI to CropArt.PAL
        Food.SUP_WORTEL -> Dish.SOUP to Dish.PAL
        Food.JAGUNG_BAKAR -> Dish.CORN to Dish.PAL
        Food.PERKEDEL -> Dish.PATTY to Dish.PAL
        Food.PUDING -> Dish.PUDDING to Dish.PAL
        Food.SALAD -> Dish.SALAD to Dish.PAL
        Food.NASI_GORENG -> Dish.FRIED_RICE to Dish.PAL
        Food.TOMAT -> CropArt.TOMAT to CropArt.PAL
        Food.KENTANG -> CropArt.KENTANG_ITEM to CropArt.PAL
        Food.TELUR -> Dish.EGG to Dish.PAL
        Food.SUSU -> Dish.MILK to Dish.PAL
        Food.TEPUNG -> Dish.FLOUR to Dish.PAL
        Food.GULA -> Dish.SUGAR to Dish.PAL
        Food.KEJU -> Dish.CHEESE to Dish.PAL
        Food.BAWANG -> Dish.ONION to Dish.PAL
        Food.COKELAT -> Dish.CHOCO to Dish.PAL
        Food.MIE -> Dish.NOODLE_PACK to Dish.PAL
        Food.TELUR_DADAR -> Dish.OMELET to Dish.PAL
        Food.KUE_COKELAT -> Dish.CHOCO_CAKE to Dish.PAL
        Food.PANCAKE -> Dish.PANCAKE to Dish.PAL
        Food.MIE_GORENG -> Dish.NOODLES to Dish.PAL
        Food.SUP_TOMAT -> Dish.TOMATO_SOUP to Dish.PAL
        Food.KENTANG_KEJU -> Dish.CHEESE_POTATO to Dish.PAL
        Food.PIZZA -> Dish.PIZZA to Dish.PAL
        Food.SUSU_COKELAT -> Dish.CHOCO_MILK to Dish.PAL
        Food.JUS_STROBERI -> Dish.JUICE to Dish.PAL
        Food.BUBUR_JAGUNG -> Dish.PORRIDGE to Dish.PAL
        Food.GOSONG -> Dish.BURNT to Dish.PAL
        Food.BAYAM -> CropArt.BAYAM to CropArt.PAL
        Food.CABAI -> CropArt.CABAI to CropArt.PAL
        Food.TERONG -> CropArt.TERONG to CropArt.PAL
        Food.TIMUN -> CropArt.TIMUN to CropArt.PAL
        Food.KUBIS -> CropArt.KUBIS to CropArt.PAL
        Food.BUNCIS -> CropArt.BUNCIS to CropArt.PAL
        Food.LABU -> CropArt.LABU to CropArt.PAL
        Food.AYAM -> Dish.CHICKEN to Dish.PAL
        Food.UDANG -> Dish.SHRIMP to Dish.PAL
        Food.PISANG -> Dish.BANANA to Dish.PAL
        Food.CHIKURO -> Dish.CHIKURO to Dish.PAL
        Food.ES_PISANG_IJO -> Dish.PISANG_IJO to Dish.PAL
        Food.DIMSUM -> Dish.DIMSUM to Dish.PAL
        Food.MARTABAK -> Dish.MARTABAK to Dish.PAL
        Food.TAKOYAKI -> Dish.TAKOYAKI to Dish.PAL
        Food.MOCHI -> Dish.MOCHI to Dish.PAL
        Food.KOLAK_LABU -> Dish.KOLAK to Dish.PAL
        Food.GADO_GADO -> Dish.GADO to Dish.PAL
        Food.SAYUR_BAYAM -> Dish.SPINACH to Dish.PAL
        Food.TERONG_BALADO -> Dish.BALADO to Dish.PAL
        Food.CAPCAY -> Dish.CAPCAY to Dish.PAL
        Food.ACAR_TIMUN -> Dish.PICKLE to Dish.PAL
        // v13 foods: the detailed picture shrunk to the small size
        else -> (FoodArtB.art(f)?.let { half(it) to FoodArtB.PAL }
            ?: FoodArt.art(f)?.let { half(it) to FoodArt.PAL }
            ?: FoodArtC.art(f)?.let { half(it) to FoodArtC.PAL }
            ?: (Dish.SOUP to Dish.PAL))
    }

    /** The detailed 12x12 picture (icons, the finished-dish animation); falls back to the small one. */
    fun hi(f: Food): Pair<List<String>, Map<Char, Color>> =
        FoodArt.art(f)?.let { it to FoodArt.PAL }
            ?: FoodArtB.art(f)?.let { it to FoodArtB.PAL }
            ?: FoodArtC.art(f)?.let { it to FoodArtC.PAL }
            ?: food(f)

    /** Halves a picture: one pixel per 2x2 block (the first filled one). */
    fun half(rows: List<String>): List<String> {
        val w = rows.maxOf { it.length }
        return (rows.indices step 2).map { y ->
            (0 until w step 2).map { x ->
                listOf(x to y, x + 1 to y, x to y + 1, x + 1 to y + 1)
                    .map { (cx, cy) -> rows.getOrNull(cy)?.getOrNull(cx) ?: '.' }
                    .firstOrNull { it != '.' } ?: '.'
            }.joinToString("")
        }
    }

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
                val leftColor = if (x > 0) pal[row[x - 1]] else null
                color = if (isTop) (leftColor ?: body) else pal['o'] ?: color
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
    drawPetOf(g.species, g.stage, g.form, g.eggRarity, left, top, px, eyesClosed, flip, g.equipped, g.outfit)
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
    accessory: Accessory? = null,
    outfit: Accessory? = null,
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
            Rarity.SUPER -> {
                val bands = listOf(Color(0xFFE84A5F), Color(0xFFF7A34B), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFF7FC8F8), Color(0xFF9B7BFF))
                bands.forEachIndexed { i, c ->
                    drawRect(c, Offset(left + 4 * px, top + (5 + i) * px), Size(8 * px, px))
                }
            }
            Rarity.BIASA -> Unit
        }
        return
    }
    val rows = Sprites.forPet(species, stage, form)
    drawSprite(rows, Pal.species(species), left, top, px, eyesClosed, flip)
    val hatOn = accessory?.hat == true
    if (stage == Stage.DEWASA && form == Form.BINTANG && !hatOn) {
        drawSprite(SpriteData.CROWN, mapOf('c' to Pal.crown), left, top - px, px)
    }
    if (outfit != null) drawOutfit(rows, outfit, left, top, px, flip)
    if (accessory != null) drawAccessory(rows, accessory, left, top, px)
}

/** Clothes: the body below the face is recoloured with the outfit's pattern. */
fun DrawScope.drawOutfit(rows: List<String>, a: Accessory, left: Float, top: Float, px: Float, flip: Boolean = false) {
    val eyeRow = rows.indexOfFirst { 'e' in it }.coerceAtLeast(0)
    val last = rows.indexOfLast { r -> r.any { it != '.' } }
    val start = eyeRow + 4
    val w = rows.maxOf { it.length }
    for (y in start until last) {
        val row = rows[y]
        for (x in row.indices) {
            val c = row[x]
            if (c == '.' || c == 'o' || c == 'e') continue
            val color = outfitColor(a, x, y - start) ?: continue
            val dx = if (flip) w - 1 - x else x
            drawRect(color, Offset(left + dx * px, top + y * px), Size(px + 0.5f, px + 0.5f))
        }
    }
}

private fun outfitColor(a: Accessory, x: Int, ry: Int): Color? {
    val mid = x == 7 || x == 8
    return when (a) {
        Accessory.JAS_KLASIK -> when {
            mid -> if (ry % 2 == 1) Color(0xFFFFD23F) else Color(0xFFFFF6E0)
            x == 6 || x == 9 -> Color(0xFF4E2F1A)
            else -> Color(0xFF7A4E2D)
        }
        Accessory.BAJU_PANTAI -> when {
            (x * 7 + ry * 3) % 5 == 0 -> Color(0xFFFF8FA3)
            (x + ry * 2) % 7 == 0 -> Color(0xFFFFF6E0)
            else -> Color(0xFF3FBFB0)
        }
        Accessory.ZIRAH -> when {
            mid -> Color(0xFFE84A5F)
            ry % 2 == 1 -> Color(0xFF8E98A8)
            else -> Color(0xFFC9D1DC)
        }
        Accessory.BAJU_ROBOT -> when {
            mid && ry == 1 -> Color(0xFF4FE3F0)
            ry % 3 == 2 -> Color(0xFF9AA6B8)
            else -> Color(0xFFE8EEF5)
        }
        Accessory.BAJU_ASTRONOT -> when {
            ry == 1 && x == 7 -> Color(0xFFE84A5F)
            ry == 1 && x in 6..9 -> Color(0xFF7FC8F8)
            ry % 3 == 0 && !mid -> Color(0xFFD6DAE0)
            else -> Color(0xFFF7F7F7)
        }
        else -> ThemeArt.outfitColor(a, x, ry)
    }
}

/** Places an accessory using landmarks found in the sprite (top of head, eyes). */
fun DrawScope.drawAccessory(rows: List<String>, a: Accessory, left: Float, top: Float, px: Float) {
    val headTop = rows.indexOfFirst { r -> (6..9).any { it < r.length && r[it] != '.' } }.coerceAtLeast(0)
    val eyeRow = rows.indexOfFirst { 'e' in it }.coerceAtLeast(0)
    val eyeCols = rows.getOrNull(eyeRow)?.indices?.filter { rows[eyeRow][it] == 'e' } ?: emptyList()
    fun putAt(art: List<String>, pal: Map<Char, Color>, x: Float, y: Int) =
        drawSprite(art, pal, left + x * px, top + y * px, px)
    fun put(art: List<String>, pal: Map<Char, Color>, x: Int, y: Int) = putAt(art, pal, x.toFloat(), y)
    val neck = eyeRow + 4

    when (a) {
        Accessory.TOPI_PESTA -> put(Acc.PARTY, Acc.PARTY_PAL, 4, headTop - Acc.PARTY.size + 1)
        Accessory.TOPI_PENYIHIR -> put(Acc.WIZARD, Acc.WIZARD_PAL, 4, headTop - Acc.WIZARD.size + 1)
        Accessory.MAHKOTA_BUNGA -> put(Acc.FLOWERS, Acc.FLOWERS_PAL, 4, headTop - 1)
        Accessory.PITA -> put(Acc.BOW, Acc.BOW_PAL, 10, headTop - 1)
        Accessory.BUNGA -> put(Acc.EAR_FLOWER, Acc.EAR_FLOWER_PAL, 2, headTop)
        Accessory.BARET -> put(Acc.BERET, Acc.BERET_PAL, 4, headTop - Acc.BERET.size + 1)
        Accessory.TOPI_SANTA -> put(Acc.SANTA, Acc.SANTA_PAL, 4, headTop - Acc.SANTA.size + 1)
        Accessory.TOPI_KOBOI -> put(Acc.COWBOY, Acc.COWBOY_PAL, 3, headTop - Acc.COWBOY.size + 1)
        Accessory.MAHKOTA_EMAS -> put(Acc.GOLD_CROWN, Acc.GOLD_CROWN_PAL, 4, headTop - Acc.GOLD_CROWN.size + 1)
        Accessory.HEADPHONE -> put(Acc.HEADPHONE, Acc.HEADPHONE_PAL, 2, headTop - 1)
        Accessory.TOPI_BOWLER -> put(Acc.BOWLER, Acc.BOWLER_PAL, 4, headTop - Acc.BOWLER.size + 1)
        Accessory.TOPI_JERAMI -> put(Acc.STRAW, Acc.STRAW_PAL, 3, headTop - Acc.STRAW.size + 1)
        Accessory.HELM_KSATRIA -> put(Acc.KNIGHT, Acc.KNIGHT_PAL, 4, headTop - Acc.KNIGHT.size + 2)
        Accessory.HELM_ASTRONOT -> {
            // a glass bubble around the whole head
            val y0 = headTop - 2
            val y1 = eyeRow + 4
            val rowsIn = (y0..y1)
            val x0 = 1f
            val x1 = 15f
            drawRect(Color(0x33BFE6FF), Offset(left + x0 * px, top + y0 * px), Size((x1 - x0) * px, rowsIn.count() * px))
            drawRect(Color(0xFFDDE3EA), Offset(left + x0 * px, top + (y0 - 0.6f) * px), Size((x1 - x0) * px, px * 0.6f))
            drawRect(Color(0xFFDDE3EA), Offset(left + (x0 - 0.6f) * px, top + y0 * px), Size(px * 0.6f, rowsIn.count() * px))
            drawRect(Color(0xFFDDE3EA), Offset(left + x1 * px, top + y0 * px), Size(px * 0.6f, rowsIn.count() * px))
            drawRect(Color(0xFF9AA6B8), Offset(left + x0 * px, top + (y1 + 1) * px), Size((x1 - x0) * px, px))
            drawRect(Color(0xCCFFFFFF), Offset(left + (x0 + 1) * px, top + y0 * px), Size(px, 2 * px))
            drawRect(Color(0xFFE84A5F), Offset(left + 7.5f * px, top + (y0 - 2) * px), Size(px, 1.5f * px))
        }
        Accessory.VISOR -> {
            if (eyeCols.size >= 2) {
                val l = eyeCols.first() - 2
                val r = eyeCols.last() + 2
                drawRect(Color(0xFF2A1E33), Offset(left + l * px, top + (eyeRow - 1) * px), Size((r - l + 1) * px, 4 * px))
                drawRect(Color(0xFF4FE3F0), Offset(left + (l + 0.5f) * px, top + (eyeRow - 0.4f) * px), Size((r - l) * px, 2.6f * px))
                drawRect(Color(0xCCFFFFFF), Offset(left + (l + 1) * px, top + (eyeRow - 0.2f) * px), Size(2 * px, px * 0.6f))
            }
        }
        Accessory.JAS_KLASIK, Accessory.BAJU_PANTAI, Accessory.ZIRAH,
        Accessory.BAJU_ROBOT, Accessory.BAJU_ASTRONOT,
        Accessory.BAJU_BATIK, Accessory.BAJU_SELAM, Accessory.BAJU_PERMEN -> Unit
        Accessory.BLANGKON, Accessory.TOPI_PELAUT, Accessory.TOPI_CUPCAKE ->
            ThemeArt.hat(a)?.let { (art, pal) -> put(art, pal, 4, headTop - art.size + 1) }
        Accessory.DASI_KUPU -> putAt(Acc.BOW, Acc.TIE_PAL, 5.5f, neck)
        Accessory.LONCENG -> {
            val row = rows.getOrNull(neck) ?: return
            val first = row.indexOfFirst { it != '.' }
            val last = row.indexOfLast { it != '.' && it != 'a' }
            if (first < 0 || last <= first) return
            drawRect(Color(0xFFE84A5F), Offset(left + (first + 1) * px, top + neck * px), Size((last - first - 1) * px, px))
            putAt(Acc.BELL, Acc.BELL_PAL, (first + last) / 2f - 1f, neck)
        }
        Accessory.KACAMATA, Accessory.KACAMATA_HITAM -> {
            if (eyeCols.size >= 2) {
                val dark = a == Accessory.KACAMATA_HITAM
                val frame = Color(0xFF2A1E33)
                val lens = if (dark) Color(0xFF1A1428) else Color(0x667FC8F8)
                val l = eyeCols.first(); val r = eyeCols.last()
                for (cx in listOf(l, r)) {
                    drawRect(lens, Offset(left + (cx - 1) * px, top + eyeRow * px), Size(3 * px, 2 * px))
                    drawRect(frame, Offset(left + (cx - 1) * px, top + (eyeRow - 1) * px), Size(3 * px, px))
                    drawRect(frame, Offset(left + (cx - 1) * px, top + (eyeRow + 2) * px), Size(3 * px, px * 0.6f))
                    drawRect(frame, Offset(left + (cx - 2) * px, top + eyeRow * px), Size(px, 2 * px))
                    drawRect(frame, Offset(left + (cx + 2) * px, top + eyeRow * px), Size(px, 2 * px))
                }
                drawRect(frame, Offset(left + (l + 2) * px, top + eyeRow * px), Size((r - l - 3) * px, px * 0.6f))
                if (dark) {
                    for (cx in listOf(l, r)) drawRect(Color.White, Offset(left + (cx - 1) * px, top + eyeRow * px), Size(px * 0.7f, px * 0.7f))
                }
            }
        }
        Accessory.SYAL -> {
            val y = eyeRow + 4
            val row = rows.getOrNull(y) ?: return
            val first = row.indexOfFirst { it != '.' }
            val last = row.indexOfLast { it != '.' && it != 'a' }
            if (first < 0 || last <= first) return
            val red = Color(0xFFE84A5F)
            val stripe = Color(0xFFFFF6E0)
            for (x in first + 1 until last) {
                drawRect(if (x % 3 == 0) stripe else red, Offset(left + x * px, top + y * px), Size(px + 0.5f, 2 * px))
            }
            drawRect(red, Offset(left + (first + 2) * px, top + (y + 2) * px), Size(2 * px, 2 * px))
        }
    }
}

/** Accessory pixel art (8 px wide hats, small bow). */
object Acc {
    val PARTY = listOf(
        "...yy...",
        "...pp...",
        "..pyyp..",
        "..yppy..",
        ".pyyyyp.",
        "oooooooo",
    )
    val PARTY_PAL = mapOf('y' to Color(0xFFFFD23F), 'p' to Color(0xFFFF8FA3), 'o' to Pal.outline)

    val WIZARD = listOf(
        ".....oo.",
        "....obo.",
        "...obbo.",
        "...obyo.",
        "..obbbbo",
        "..obybbo",
        ".obbbbbo",
        "oooooooo",
    )
    val WIZARD_PAL = mapOf('b' to Color(0xFF6A4FC9), 'y' to Color(0xFFFFD23F), 'o' to Pal.outline)

    val FLOWERS = listOf(
        "p..y..p.",
        "gggggggg",
    )
    val FLOWERS_PAL = mapOf('p' to Color(0xFFFF8FA3), 'y' to Color(0xFFFFD23F), 'g' to Color(0xFF6BCB77))

    val BOW = listOf(
        "pp.pp",
        "ppopp",
        "pp.pp",
    )
    val BOW_PAL = mapOf('p' to Color(0xFFE84A5F), 'o' to Pal.outline)
    val TIE_PAL = mapOf('p' to Color(0xFF4A5D9E), 'o' to Pal.outline)

    val EAR_FLOWER = listOf(
        ".p.",
        "pyp",
        ".p.",
    )
    val EAR_FLOWER_PAL = mapOf('p' to Color(0xFFFF8FA3), 'y' to Color(0xFFFFD23F))

    val BERET = listOf(
        "......o.",
        "..ooooo.",
        ".orrrrro",
        "orrrrrro",
        "oooooooo",
    )
    val BERET_PAL = mapOf('r' to Color(0xFFC0392B), 'o' to Pal.outline)

    val SANTA = listOf(
        "......ww",
        ".....oww",
        "....orro",
        "...orrro",
        "..orrrro",
        "wwwwwwww",
        "wwwwwwww",
    )
    val SANTA_PAL = mapOf('r' to Color(0xFFE84A5F), 'w' to Color.White, 'o' to Pal.outline)

    val COWBOY = listOf(
        "...oooo...",
        "..obbbbo..",
        "..obbbbo..",
        "..oyyyyo..",
        "oobbbbbboo",
        "obbbbbbbbo",
        ".oooooooo.",
    )
    val COWBOY_PAL = mapOf('b' to Color(0xFFB0703C), 'y' to Color(0xFFFFD23F), 'o' to Pal.outline)

    val GOLD_CROWN = listOf(
        "y..yy..y",
        "yy.yy.yy",
        "yyyyyyyy",
        "ybyryyby",
        "dddddddd",
    )
    val GOLD_CROWN_PAL = mapOf(
        'y' to Color(0xFFFFD23F), 'd' to Color(0xFFE0B13A),
        'b' to Color(0xFF7FC8F8), 'r' to Color(0xFFE84A5F),
    )

    val HEADPHONE = listOf(
        "...oooooo...",
        "..o......o..",
        ".o........o.",
        "oo........oo",
        "pp........pp",
        "pp........pp",
        "oo........oo",
    )
    val HEADPHONE_PAL = mapOf('p' to Color(0xFF9B7BFF), 'o' to Pal.outline)

    val BELL = listOf(
        ".y.",
        "yyy",
        "yoy",
    )
    val BELL_PAL = mapOf('y' to Color(0xFFFFD23F), 'o' to Pal.outline)

    val BOWLER = listOf(
        "..oooo..",
        ".obbbbo.",
        ".obwbbo.",
        ".orrrro.",
        "oooooooo",
    )
    val BOWLER_PAL = mapOf('b' to Color(0xFF3A2E2A), 'w' to Color(0xFF6A5C58), 'r' to Color(0xFFC0392B), 'o' to Pal.outline)

    val STRAW = listOf(
        "...oooo...",
        "..oyyyyo..",
        "..orrrro..",
        "oyyyyyyyyo",
        ".oooooooo.",
    )
    val STRAW_PAL = mapOf('y' to Color(0xFFF2D27A), 'r' to Color(0xFFE84A5F), 'o' to Pal.outline)

    val KNIGHT = listOf(
        "....rr..",
        "...rr...",
        ".oooooo.",
        "osssswso",
        "osssssso",
        "okkkkkko",
        "oooooooo",
    )
    val KNIGHT_PAL = mapOf('s' to Color(0xFFC9D1DC), 'w' to Color.White, 'k' to Color(0xFF8E98A8), 'r' to Color(0xFFE84A5F), 'o' to Pal.outline)
}

/** Cooked dishes (v5). */
object Dish {
    val SOUP = listOf(
        ".s..s.",
        "..s...",
        "okkkko",
        "owwwwo",
        ".owwo.",
    )
    val CORN = listOf(
        "..oo..",
        ".oyyo.",
        ".oydo.",
        ".oyyo.",
        ".odyo.",
        "..oo..",
        "..bb..",
    )
    val PATTY = listOf(
        "..bb...",
        ".bddb..",
        "obbbbbo",
        "owwwwwo",
        ".ooooo.",
    )
    val PUDDING = listOf(
        "..r...",
        ".pppp.",
        "pppppp",
        "pqqqqp",
        "wwwwww",
    )
    val SALAD = listOf(
        ".grk..",
        "ggrkgg",
        "owwwwo",
        ".owwo.",
    )
    val FRIED_RICE = listOf(
        "..wy...",
        ".kkkkk.",
        "kkgkrkk",
        "owwwwwo",
        ".ooooo.",
    )
    val EGG = listOf(
        ".oo.",
        "owwo",
        "owwo",
        "owwo",
        ".oo.",
    )
    val MILK = listOf(
        ".oo.",
        "onno",
        "owwo",
        "owno",
        "owwo",
        "oooo",
    )
    val FLOUR = listOf(
        ".o.o.",
        "owwwo",
        "owtwo",
        "owwwo",
        "ooooo",
    )
    val SUGAR = listOf(
        "ww.ww",
        "ww.ww",
        ".....",
        "..ww.",
        "..ww.",
    )
    val CHEESE = listOf(
        "....y",
        "..yyy",
        "yyyty",
        "ytyyy",
        "yyyyy",
    )
    val ONION = listOf(
        "..g..",
        ".vvv.",
        "vvwvv",
        "vvvvv",
        ".vvv.",
    )
    val CHOCO = listOf(
        "cccc",
        "cdcd",
        "cccc",
        "cdcd",
        "cccc",
    )
    val NOODLE_PACK = listOf(
        "oooooo",
        "oyyyyo",
        "oywyyo",
        "oyyyyo",
        "oooooo",
    )
    val OMELET = listOf(
        ".yyyy.",
        "yykyyy",
        "owwwwo",
        ".oooo.",
    )
    val CHOCO_CAKE = listOf(
        "..r...",
        ".cccc.",
        "cccccc",
        "cdcdcd",
        "cccccc",
    )
    val PANCAKE = listOf(
        ".rr...",
        "kkkkk.",
        "ttttt.",
        "kkkkk.",
        "owwwwo",
    )
    val NOODLES = listOf(
        ".y.y..",
        "yykyyy",
        "ykyyky",
        "owwwwo",
        ".oooo.",
    )
    val TOMATO_SOUP = listOf(
        ".s..s.",
        "..s...",
        "orrrro",
        "owwwwo",
        ".owwo.",
    )
    val CHEESE_POTATO = listOf(
        "..yy..",
        ".tytt.",
        "tttytt",
        "owwwwo",
        ".oooo.",
    )
    val PIZZA = listOf(
        ".yyyy.",
        "yryyry",
        "yygyyy",
        "yryyry",
        ".yyyy.",
    )
    val CHOCO_MILK = listOf(
        "o..o",
        "owwo",
        "occo",
        "occo",
        ".oo.",
    )
    val JUICE = listOf(
        "..g.",
        "o.go",
        "oqqo",
        "orro",
        "orro",
        ".oo.",
    )
    val PORRIDGE = listOf(
        ".s..s.",
        "..s...",
        "oyyyyo",
        "owwwwo",
        ".owwo.",
    )
    val CHICKEN = listOf(
        "..tt..",
        ".tbbt.",
        ".tbbt.",
        "..tb..",
        "...ow.",
        "....ww",
    )
    val SHRIMP = listOf(
        ".kkkk.",
        "kwkkkk",
        "....kk",
        "...kk.",
        "..kk..",
        "kk....",
    )
    val BANANA = listOf(
        "....yd",
        "...yy.",
        "..yyy.",
        ".yyy..",
        "yyy...",
        "od....",
    )
    val CHIKURO = listOf(
        ".oo..oo.",
        "oktookto",
        "otkootko",
        ".oo..oo.",
        "owwwwwwo",
        ".oooooo.",
    )
    val PISANG_IJO = listOf(
        "..gg..",
        ".gyyg.",
        ".gggg.",
        "qqwwqq",
        "owwqwo",
        ".oooo.",
    )
    val DIMSUM = listOf(
        "..s..s..",
        ".ww..ww.",
        "wwkwwwkw",
        "bbbbbbbb",
        "bdbdbdbd",
        ".bbbbbb.",
    )
    val MARTABAK = listOf(
        "tttttt",
        "tcycyt",
        "tttttt",
        "tcycyt",
        "tttttt",
        "owwwwo",
    )
    val TAKOYAKI = listOf(
        ".g..g..",
        ".dd.dd.",
        "dtdddtd",
        "dddqddd",
        "owwwwwo",
        ".ooooo.",
    )
    val MOCHI = listOf(
        "..rg..",
        ".wrrw.",
        "wwwwww",
        "wwwwww",
        ".wwww.",
        "owwwwo",
    )
    val KOLAK = listOf(
        ".s..s.",
        "..s...",
        "okdykd",
        "owwwwo",
        ".owwo.",
    )
    val GADO = listOf(
        ".gwg...",
        "gtgwgkg",
        "ddddtdd",
        "owwwwwo",
        ".ooooo.",
    )
    val SPINACH = listOf(
        ".s..s.",
        "..s...",
        "oggygo",
        "owwwwo",
        ".owwo.",
    )
    val BALADO = listOf(
        ".mmr..",
        ".mmrm.",
        "mrmmrm",
        "owwwwo",
        ".oooo.",
    )
    val CAPCAY = listOf(
        ".gkg..",
        "gwkgtg",
        "owwwwo",
        ".oooo.",
    )
    val PICKLE = listOf(
        ".oooo.",
        "ogkgko",
        "okgkgo",
        "ogkgko",
        ".oooo.",
    )
    val BURNT = listOf(
        ".s.s..",
        "..s...",
        ".xxxx.",
        "xxxxxx",
        "owwwwo",
        ".oooo.",
    )
    val PAL = mapOf(
        'o' to Pal.outline, 'w' to Color.White, 's' to Color(0xCCFFFFFF),
        'k' to Color(0xFFF7A34B), 'y' to Color(0xFFFFD23F), 'd' to Color(0xFF8B5E3C),
        'b' to Color(0xFFB0703C), 'r' to Color(0xFFE84A5F), 'p' to Color(0xFFFFB6C9),
        'q' to Color(0xFFFF8FA3), 'g' to Color(0xFF6BCB77), 'n' to Color(0xFF7FC8F8),
        't' to Color(0xFFE6B870), 'v' to Color(0xFFD9A8D9), 'c' to Color(0xFF6B3E26),
        'x' to Color(0xFF2A1E33), 'm' to Color(0xFF7A3E9A),
    )
}
