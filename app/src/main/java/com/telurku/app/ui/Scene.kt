package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.telurku.app.game.Decor
import com.telurku.app.game.Engine
import com.telurku.app.game.GameEvent
import com.telurku.app.game.Weather
import com.telurku.app.game.Food
import com.telurku.app.game.Game
import com.telurku.app.game.Mood
import com.telurku.app.game.Place
import com.telurku.app.game.Stage
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

const val SCENE_W = 64
const val SCENE_H = 40
private const val FLOOR_Y = 34   // art pixel row where the floor starts

/**
 * The pet's room: wall, window with the real sky, floor, the pet, and its mess.
 * [placed] lets the shop preview decorations; [onPoop] is called when a poop is tapped.
 */
@Composable
fun PetScene(
    g: Game,
    now: Long,
    treat: Food?,
    modifier: Modifier = Modifier,
    placed: Set<Decor> = g.placedDecor,
    onPoop: (() -> Unit)? = null,
) {
    val tap = if (onPoop == null) Modifier else Modifier.pointerInput(onPoop) {
        detectTapGestures { pos ->
            val px = size.width / SCENE_W.toFloat()
            val x = pos.x / px
            val y = pos.y / px
            val hit = (0 until g.poops).any { i ->
                val left = 6 + i * 8f
                x in left - 2f..left + 8f && y >= FLOOR_Y - 4f
            }
            if (hit) onPoop()
        }
    }
    Canvas(modifier.then(tap)) {
        val px = size.width / SCENE_W
        val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)

        if (g.exploring != null && !g.runaway && !g.retired) {
            drawTrip(g, now, px, hour)
            return@Canvas
        }

        drawRoom(placed, px, hour, now)

        when {
            g.runaway -> {
                drawSprite(Sprites.LETTER, Sprites.LETTER_PAL, 28 * px, (FLOOR_Y - 5) * px, px)
                // footprints leading out of the room
                for (i in 0 until 4) {
                    drawSilhouette(Sprites.FOOT, Color(0x553B2A4A), (40 + i * 6) * px, (FLOOR_Y + 1 + (i % 2)) * px, px * 0.8f)
                }
            }
            else -> drawPetInRoom(g, now, px, treat, Decor.KASUR in placed)
        }

        for (i in 0 until g.poops) {
            val x = 6 + i * 8f
            drawSprite(Sprites.POOP, Sprites.POOP_PAL, x * px, (FLOOR_Y + 1) * px, px)
            // little stink lines
            val ph = ((now / 300 + i) % 3).toFloat()
            drawRect(Color(0x668B9A5A), Offset((x + 1 + ph * 0.5f) * px, (FLOOR_Y - 1 - ph) * px), Size(px * 0.5f, px))
        }

        if (g.asleep) {
            drawRect(Color(0x99101030), Offset.Zero, size)
            if (Decor.LAMPU in placed) drawRect(Color(0x22FFE27A), Offset(0f, 2 * px), Size(16 * px, 16 * px))
            val onBed = Decor.KASUR in placed && g.stage != Stage.TELUR && !g.runaway
            val zx = if (onBed) 12f else 36f
            val zy = if (onBed) 20f else 16f
            for (i in 0 until 3) {
                val t = ((now + i * 700) % 2100) / 2100f
                drawZ((zx + i * 0.5f + t * 6) * px, (zy - t * 10) * px, px * (0.6f + t * 0.5f), 1f - t)
            }
        }
    }
}

private fun DrawScope.drawRoom(placed: Set<Decor>, px: Float, hour: Int, now: Long) {
    val night = Engine.isNight(hour)

    // wall
    val (wall, wallStripe) = when {
        Decor.DINDING_BIRU in placed -> Color(0xFFCDEBFF) to Color(0xFFB5DEFF)
        Decor.DINDING_HIJAU in placed -> Color(0xFFD8F5C8) to Color(0xFFC2EBAE)
        Decor.DINDING_BINTANG in placed -> Color(0xFF3A3170) to Color(0xFF433A80)
        else -> Color(0xFFFFE9C7) to Color(0xFFFFDDB0)
    }
    drawRect(wall, Offset.Zero, Size(SCENE_W * px, FLOOR_Y * px))
    for (x in 0 until SCENE_W step 6) {
        drawRect(wallStripe, Offset(x * px, 0f), Size(2 * px, FLOOR_Y * px))
    }
    if (Decor.DINDING_BINTANG in placed) {
        listOf(3 to 5, 12 to 12, 21 to 3, 30 to 9, 37 to 20, 8 to 24, 26 to 27, 17 to 18).forEach { (x, y) ->
            val twinkle = ((now / 500 + x) % 4).toInt() != 0
            if (twinkle) drawRect(Pal.yellow, Offset(x * px, y * px), Size(px, px))
        }
    }

    // floor
    val floor = Color(0xFFC98B5B)
    val floorDark = Color(0xFFA86F45)
    drawRect(floor, Offset(0f, FLOOR_Y * px), Size(SCENE_W * px, (SCENE_H - FLOOR_Y) * px))
    for (x in 0 until SCENE_W step 8) {
        drawRect(floorDark, Offset(x * px, FLOOR_Y * px), Size(px, (SCENE_H - FLOOR_Y) * px))
    }
    drawRect(Pal.outline, Offset(0f, FLOOR_Y * px), Size(SCENE_W * px, px * 0.6f))

    // window with the real sky and the current weather
    val weather = Engine.weatherAt(now)
    val wx = 44f; val wy = 4f; val ww = 16f; val wh = 12f
    val sky = when {
        night -> if (weather == Weather.CERAH) Color(0xFF1E2A5A) else Color(0xFF262A40)
        weather == Weather.HUJAN -> Color(0xFF8E9BB0)
        hour in 17..18 -> Color(0xFFFF9E6B)
        hour in 6..7 -> Color(0xFFFFC6A8)
        weather == Weather.BERAWAN -> Color(0xFFB4D8EE)
        else -> Color(0xFF8FD3FF)
    }
    drawRect(Pal.outline, Offset((wx - 1) * px, (wy - 1) * px), Size((ww + 2) * px, (wh + 2) * px))
    drawRect(sky, Offset(wx * px, wy * px), Size(ww * px, wh * px))
    when {
        night && weather == Weather.CERAH -> {
            drawRect(Color(0xFFFFF3C4), Offset((wx + 10) * px, (wy + 2) * px), Size(3 * px, 3 * px))
            listOf(2 to 3, 6 to 8, 13 to 9, 4 to 6).forEach { (x, y) ->
                drawRect(Color.White, Offset((wx + x) * px, (wy + y) * px), Size(px * 0.7f, px * 0.7f))
            }
        }
        weather == Weather.CERAH -> {
            drawRect(Color(0xFFFFE27A), Offset((wx + 2) * px, (wy + 2) * px), Size(3 * px, 3 * px))
            drawRect(Color.White, Offset((wx + 7) * px, (wy + 7) * px), Size(6 * px, 2 * px))
            drawRect(Color.White, Offset((wx + 8) * px, (wy + 6) * px), Size(3 * px, px))
        }
        else -> {
            val cloud = if (night) Color(0xFF4A4F66) else Color(0xFFE4E8EE)
            val drift = ((now / 700) % 4).toInt()
            drawRect(cloud, Offset((wx + 1 + drift) * px, (wy + 2) * px), Size(7 * px, 2 * px))
            drawRect(cloud, Offset((wx + 2 + drift) * px, (wy + 1) * px), Size(4 * px, px))
            drawRect(cloud, Offset((wx + 9 - drift / 2) * px, (wy + 4) * px), Size(6 * px, 2 * px))
        }
    }
    if (weather == Weather.HUJAN) {
        val fall = ((now / 120) % 4).toInt()
        for (i in 0 until 7) {
            val rx = wx + 1 + (i * 5) % 15
            val ry = wy + 5 + ((i * 3 + fall) % 6)
            drawRect(Color(0xFFCFE8FF), Offset(rx * px, ry * px), Size(px * 0.5f, px * 1.5f))
        }
    }
    drawRect(Pal.outline, Offset((wx + ww / 2 - 0.5f) * px, wy * px), Size(px, wh * px))
    drawRect(Pal.outline, Offset(wx * px, (wy + wh / 2 - 0.5f) * px), Size(ww * px, px))

    // rug
    when {
        Decor.KARPET_PELANGI in placed -> {
            val bands = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFF7FC8F8))
            for (i in 0 until 7) {
                drawRect(bands[i % 4], Offset((18 + i * 4) * px, (FLOOR_Y + 2) * px), Size(4 * px, 3 * px))
            }
        }
        Decor.KARPET_BIRU in placed -> {
            drawRect(Color(0xFF7FC8F8), Offset(18 * px, (FLOOR_Y + 2) * px), Size(28 * px, 3 * px))
            drawRect(Color(0xFFB5DEFF), Offset(20 * px, (FLOOR_Y + 3) * px), Size(24 * px, px))
        }
        else -> {
            drawRect(Color(0xFFFF8FA3), Offset(18 * px, (FLOOR_Y + 2) * px), Size(28 * px, 3 * px))
            drawRect(Color(0xFFFFB6C9), Offset(20 * px, (FLOOR_Y + 3) * px), Size(24 * px, px))
        }
    }

    // furniture
    if (Decor.LUKISAN in placed) {
        drawRect(Color(0xFF8B5E3C), Offset(20 * px, 5 * px), Size(12 * px, 9 * px))
        drawRect(Color(0xFF8FD3FF), Offset(21 * px, 6 * px), Size(10 * px, 4 * px))
        drawRect(Color(0xFF3FA7D6), Offset(21 * px, 10 * px), Size(10 * px, 1.5f * px))
        drawRect(Color(0xFFFFE9A8), Offset(21 * px, 11.5f * px), Size(10 * px, 1.5f * px))
        drawRect(Color(0xFFFFE27A), Offset(28 * px, 6.8f * px), Size(1.6f * px, 1.6f * px))
        val wave = ((now / 400) % 3).toFloat()
        drawRect(Color.White, Offset((22 + wave * 2) * px, 10 * px), Size(1.5f * px, px * 0.5f))
    }
    if (Decor.RAK_BUKU in placed) {
        val x = 26f
        val top = FLOOR_Y - 13f
        drawRect(Pal.outline, Offset(x * px, top * px), Size(9 * px, 13 * px))
        drawRect(Color(0xFFB0703C), Offset((x + 0.5f) * px, (top + 0.5f) * px), Size(8 * px, 12.5f * px))
        val books = listOf(Color(0xFFE84A5F), Color(0xFF7FC8F8), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFF9B7BFF))
        for (shelf in 0 until 3) {
            val sy = top + 1 + shelf * 4
            drawRect(Color(0xFF8B5E3C), Offset((x + 0.5f) * px, (sy + 3) * px), Size(8 * px, px * 0.6f))
            for (b in 0 until 4) {
                val h = 2.4f + ((b + shelf) % 2) * 0.5f
                drawRect(books[(b + shelf * 2) % books.size], Offset((x + 1 + b * 1.8f) * px, (sy + 3 - h) * px), Size(1.4f * px, h * px))
            }
        }
    }
    if (Decor.AKUARIUM in placed) {
        val x = 35f
        val top = FLOOR_Y - 10f
        drawRect(Color(0xFF8B5E3C), Offset((x + 1) * px, (top + 6) * px), Size(8 * px, 4 * px))
        drawRect(Pal.outline, Offset(x * px, top * px), Size(10 * px, 6.5f * px))
        drawRect(Color(0xFF7FC8F8), Offset((x + 0.5f) * px, (top + 0.8f) * px), Size(9 * px, 5.2f * px))
        drawRect(Color(0xFFFFE9A8), Offset((x + 0.5f) * px, (top + 5) * px), Size(9 * px, px))
        drawRect(Color(0xFF3E9A52), Offset((x + 1.5f) * px, (top + 2.5f + (sin(now / 500.0) * 0.3).toFloat()) * px), Size(px * 0.6f, 2.5f * px))
        for (k in 0 until 2) {
            val ph = now / (900.0 + k * 300) + k * 2
            val fx = x + 1.5f + ((sin(ph) + 1) * 3.2).toFloat()
            val fy = top + 2 + k * 1.5f
            val c = if (k == 0) Color(0xFFF7A34B) else Color(0xFFE84A5F)
            drawRect(c, Offset(fx * px, fy * px), Size(1.4f * px, px))
            drawRect(c, Offset((if (cos(ph) > 0) fx - 0.6f else fx + 1.4f) * px, (fy + 0.2f) * px), Size(px * 0.6f, px * 0.6f))
        }
        val bub = ((now / 120) % 5).toFloat()
        drawRect(Color(0xCCFFFFFF), Offset((x + 7.5f) * px, (top + 4.5f - bub) * px), Size(px * 0.5f, px * 0.5f))
    }
    if (Decor.KASUR in placed) {
        drawSprite(Furniture.BED, Furniture.BED_PAL, 1 * px, (FLOOR_Y - 5) * px, px)
    }
    if (Decor.TANAMAN in placed) {
        drawSprite(Furniture.PLANT, Furniture.PLANT_PAL, 57 * px, (FLOOR_Y - 8) * px, px)
    }
    if (Decor.BOLA in placed) {
        drawSprite(Furniture.BALL, Furniture.BALL_PAL, 49 * px, (FLOOR_Y + 1) * px, px)
    }
    if (Decor.LAMPU in placed) {
        if (night) {
            drawRect(Color(0x33FFE27A), Offset(0f, 2 * px), Size(16 * px, 16 * px))
        }
        drawSprite(Furniture.LAMP, Furniture.LAMP_PAL, 5 * px, 6 * px, px)
    }

    // decorations for today's event
    val event = Engine.eventAt(now)
    when (event) {
        GameEvent.KEMERDEKAAN -> {
            drawRect(Pal.outline, Offset(0f, 1 * px), Size(SCENE_W * px, px * 0.4f))
            for (i in 0 until 16) {
                val c = if (i % 2 == 0) Color(0xFFE84A5F) else Color.White
                drawRect(c, Offset((i * 4 + 1) * px, 1.4f * px), Size(3 * px, px))
                drawRect(c, Offset((i * 4 + 2) * px, 2.4f * px), Size(px, px))
            }
        }
        GameEvent.LIBURAN, GameEvent.TAHUN_BARU -> {
            val colors = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFF7FC8F8))
            val blink = ((now / 600) % 2).toInt()
            drawRect(Color(0xFF3E9A52), Offset(0f, 1.5f * px), Size(SCENE_W * px, px * 0.4f))
            for (i in 0 until 16) {
                drawRect(colors[(i + blink) % 4], Offset((i * 4 + 1) * px, 2 * px), Size(px, px))
            }
            if (event == GameEvent.TAHUN_BARU) {
                for (i in 0 until 10) {
                    val cx = (i * 13 + (now / 300) % 5) % SCENE_W
                    val cy = (i * 7 + now / 200) % FLOOR_Y
                    drawRect(colors[i % 4], Offset(cx * px, cy * px), Size(px * 0.7f, px * 0.7f))
                }
            }
        }
        else -> Unit
    }
}

/** Furniture pixel art. */
private object Furniture {
    val BED = listOf(
        "oooo..........",
        "owwooooooooooo",
        "owwbbbbbbbbbbo",
        "oddddddddddddo",
        "oooooooooooooo",
        "o............o",
    )
    val BED_PAL = mapOf('o' to Pal.outline, 'w' to Color.White, 'b' to Color(0xFFFFB6C9), 'd' to Color(0xFFB0703C))

    val PLANT = listOf(
        ".g..g.",
        "ggg.gg",
        ".gggg.",
        "..gg..",
        "oooooo",
        "obbbbo",
        "obbbbo",
        ".obbo.",
        ".oooo.",
    )
    val PLANT_PAL = mapOf('g' to Color(0xFF6BCB77), 'o' to Pal.outline, 'b' to Color(0xFFD9782E))

    val BALL = listOf(
        ".ooo.",
        "orwro",
        "owrwo",
        "orwro",
        ".ooo.",
    )
    val BALL_PAL = mapOf('o' to Pal.outline, 'r' to Color(0xFFE84A5F), 'w' to Color.White)

    val LAMP = listOf(
        "..o..",
        "..o..",
        ".ooo.",
        "oyyyo",
        "oyyyo",
        ".ooo.",
    )
    val LAMP_PAL = mapOf('o' to Pal.outline, 'y' to Color(0xFFFFE27A))
}

private fun DrawScope.drawPetInRoom(g: Game, now: Long, px: Float, treat: Food?, bed: Boolean) {
    val mood = Engine.mood(g)
    val sprite = 16
    val top0 = (FLOOR_Y - sprite + 1).toFloat()

    if (g.stage == Stage.TELUR) {
        // wobble now and then
        val wobble = if ((now / 250) % 8 < 2) (sin(now / 55.0) * 0.9).toFloat() else 0f
        drawPet(g, (24 + wobble) * px, top0 * px, px, eyesClosed = false)
        return
    }

    val sleeping = g.asleep
    if (sleeping && bed) {
        // tucked into the bed, breathing slowly under the blanket
        val breathe = (sin(now / 900.0) * 0.4).toFloat()
        drawPet(g, 0f, (FLOOR_Y - 18 + breathe) * px, px, eyesClosed = true)
        drawRect(Pal.outline, Offset(1 * px, (FLOOR_Y - 5.5f + breathe * 0.5f) * px), Size(14 * px, 3.5f * px))
        drawRect(Color(0xFF9B7BFF), Offset(1.5f * px, (FLOOR_Y - 5f + breathe * 0.5f) * px), Size(13 * px, 2.5f * px))
        drawRect(Color(0xFFB9A4FF), Offset(1.5f * px, (FLOOR_Y - 5f + breathe * 0.5f) * px), Size(13 * px, px * 0.6f))
        return
    }
    val walking = !sleeping && mood != Mood.SAKIT && treat == null && !g.retired
    val speed = if (mood == Mood.SEDIH) 5200.0 else 3000.0
    val t = now / speed
    // a slow wander with a gentle ease, not jumping pixel by pixel
    val x = if (walking) (24 + 13 * sin(t) + 2 * sin(t * 2.7)).toFloat() else 24f
    val flip = walking && cos(t) < 0
    val bob = if (sleeping) (sin(now / 900.0) * 0.4).toFloat() else (kotlin.math.abs(sin(now / 260.0)) * 0.8).toFloat()
    val hop = if (mood == Mood.SENANG && walking) (kotlin.math.max(0.0, sin(now / 330.0) - 0.6) * 5).toFloat() else 0f
    val blink = (now % 3600) < 160
    val top = top0 - bob - hop

    // shadow, smaller while in the air
    val sw = 10f - hop
    drawRect(Color(0x33000000), Offset((x + 8 - sw / 2) * px, (FLOOR_Y + 0.4f) * px), Size(sw * px, px))
    drawPet(g, x * px, top * px, px, eyesClosed = sleeping || blink, flip = flip)

    if (mood == Mood.SEDIH && !sleeping) {
        drawRect(Pal.tear, Offset((x + 12) * px, (top + 9) * px), Size(px, px * 2))
    }
    if (mood == Mood.SAKIT) {
        drawRect(Color(0xFF8E44AD), Offset((x + 14) * px, (top - 1) * px), Size(3 * px, 3 * px))
        drawRect(Color(0xFFC39BD3), Offset((x + 15) * px, (top) * px), Size(px, px))
    }
    if (g.retired) {
        drawSprite(Sprites.BAG, Sprites.BAG_PAL, (x + 15) * px, (FLOOR_Y - 7) * px, px)
    }
    if (treat != null) {
        val (art, pal) = Sprites.food(treat)
        drawSprite(art, pal, (x + 15) * px, (FLOOR_Y - art.size + 1) * px, px)
    }
    if (treat != null) {
        // hearts float up while eating
        for (k in 0 until 2) {
            val ph = ((now / 12 + k * 50) % 100) / 100f
            drawHeart((x + 4 + k * 5 + sin(now / 200.0 + k).toFloat()) * px, (top - 2 - ph * 8) * px, px * 0.7f)
        }
    }
    val wish = g.wish
    if (wish != null && !sleeping && treat == null && !g.retired && mood != Mood.SAKIT) {
        drawWish(wish, (x + 13).coerceAtMost(53f) * px, (top - 9) * px, px, now)
    }
}

/**
 * The pet out on a trip: the place itself, the pet walking across it as the trip goes on,
 * a countdown and a progress bar.
 */
private fun DrawScope.drawTrip(g: Game, now: Long, px: Float, hour: Int) {
    val place = g.exploring ?: return
    val night = Engine.isNight(hour)
    val weather = Engine.weatherAt(now)
    val groundY = 33f

    // sky
    val sky = when {
        night -> Color(0xFF1E2A5A)
        weather == Weather.HUJAN -> Color(0xFF8E9BB0)
        hour in 17..18 -> Color(0xFFFF9E6B)
        else -> Color(0xFF8FD3FF)
    }
    drawRect(sky, Offset.Zero, Size(SCENE_W * px, groundY * px))
    // lighter band near the horizon
    drawRect(Color.White.copy(alpha = 0.18f), Offset(0f, (groundY - 8) * px), Size(SCENE_W * px, 8 * px))
    if (night) {
        listOf(4 to 3, 13 to 7, 22 to 2, 35 to 6, 47 to 3, 58 to 8).forEach { (x, y) ->
            if (((now / 400 + x) % 5).toInt() != 0) drawRect(Color.White, Offset(x * px, y * px), Size(px * 0.7f, px * 0.7f))
        }
        drawRect(Color(0xFFFFF3C4), Offset(52 * px, 3 * px), Size(4 * px, 4 * px))
    } else if (weather != Weather.HUJAN) {
        drawRect(Color(0xFFFFE27A), Offset(52 * px, 3 * px), Size(5 * px, 5 * px))
        drawRect(Color(0x55FFE27A), Offset(51 * px, 2 * px), Size(7 * px, 7 * px))
    }
    // drifting clouds
    val drift = (now / 180) % (SCENE_W + 20)
    val cloud = if (night) Color(0xFF4A4F66) else Color.White
    for (i in 0 until 2) {
        val cx = ((drift + i * 37) % (SCENE_W + 20)) - 14f
        val cy = 5f + i * 5
        drawRect(cloud, Offset(cx * px, cy * px), Size(10 * px, 2 * px))
        drawRect(cloud, Offset((cx + 2) * px, (cy - 1) * px), Size(5 * px, px))
    }

    when (place) {
        Place.PANTAI -> {
            // sea with moving waves, then sand
            drawRect(Color(0xFF3FA7D6), Offset(0f, 22 * px), Size(SCENE_W * px, 7 * px))
            val wave = ((now / 250) % 6).toInt()
            for (x in 0 until SCENE_W step 6) {
                drawRect(Color(0xFFCFF2FF), Offset(((x + wave) % SCENE_W) * px, 23 * px), Size(3 * px, px * 0.7f))
                drawRect(Color(0xFF7FD4F5), Offset(((x + 3 - wave + SCENE_W) % SCENE_W) * px, 26 * px), Size(2 * px, px * 0.7f))
            }
            drawRect(Color(0xFFFFE9A8), Offset(0f, 29 * px), Size(SCENE_W * px, (SCENE_H - 29) * px))
            drawRect(Color(0xFFFFF6D6), Offset(0f, 29 * px), Size(SCENE_W * px, px))
            // palm tree
            drawRect(Color(0xFF8B5E3C), Offset(5 * px, 14 * px), Size(2 * px, 16 * px))
            drawRect(Color(0xFF3E9A52), Offset(1 * px, 12 * px), Size(10 * px, 2 * px))
            drawRect(Color(0xFF6BCB77), Offset(0f, 14 * px), Size(3 * px, 2 * px))
            drawRect(Color(0xFF6BCB77), Offset(9 * px, 14 * px), Size(3 * px, 2 * px))
            // shells and a starfish
            drawRect(Color(0xFFFF8FA3), Offset(20 * px, 36 * px), Size(2 * px, px))
            drawRect(Color(0xFFF7A34B), Offset(44 * px, 37 * px), Size(3 * px, px))
            drawRect(Color(0xFFF7A34B), Offset(45 * px, 36 * px), Size(px, 3 * px))
        }
        Place.HUTAN -> {
            drawRect(Color(0xFF4F9E5A), Offset(0f, 20 * px), Size(SCENE_W * px, 10 * px))
            drawRect(Color(0xFF6BCB77), Offset(0f, 29 * px), Size(SCENE_W * px, (SCENE_H - 29) * px))
            drawRect(Color(0xFF8BDB8F), Offset(0f, 29 * px), Size(SCENE_W * px, px))
            // trees
            for ((tx, h) in listOf(3 to 14, 16 to 18, 37 to 15, 54 to 19)) {
                val top = 29f - h
                drawRect(Color(0xFF8B5E3C), Offset((tx + 3) * px, (top + 7) * px), Size(2 * px, (h - 7) * px))
                drawRect(Pal.outline, Offset((tx - 1) * px, (top - 1) * px), Size(10 * px, 9 * px))
                drawRect(Color(0xFF2F7D3F), Offset(tx * px, top * px), Size(8 * px, 7 * px))
                drawRect(Color(0xFF3E9A52), Offset((tx + 1) * px, top * px), Size(5 * px, 3 * px))
            }
            // flowers
            listOf(9 to 35, 27 to 37, 47 to 34, 60 to 36).forEach { (x, y) ->
                drawRect(Color(0xFFFF8FA3), Offset(x * px, y * px), Size(px, px))
                drawRect(Color(0xFFFFD23F), Offset((x + 1) * px, (y + 1) * px), Size(px * 0.6f, px * 0.6f))
            }
            // a butterfly fluttering
            val bx = 30 + 10 * kotlin.math.sin(now / 900.0)
            val by = 14 + 3 * kotlin.math.sin(now / 300.0)
            val wing = if ((now / 150) % 2 == 0L) 2f else 1f
            drawRect(Color(0xFFFFD23F), Offset((bx - wing).toFloat() * px, by.toFloat() * px), Size(wing * px, px))
            drawRect(Color(0xFFFFD23F), Offset((bx + 1).toFloat() * px, by.toFloat() * px), Size(wing * px, px))
        }
        Place.GUNUNG -> {
            // two mountains with snow caps
            for ((mx, mh) in listOf(18 to 20, 46 to 24)) {
                for (row in 0 until mh) {
                    val half = row * 0.9f + 1
                    val y = 30f - mh + row
                    drawRect(Color(0xFF7D6E91), Offset((mx - half) * px, y * px), Size(half * 2 * px, px + 0.5f))
                    drawRect(Color(0xFF6A5C7E), Offset(mx * px, y * px), Size(half * px, px + 0.5f))
                    if (row < mh / 4) drawRect(Color.White, Offset((mx - half) * px, y * px), Size(half * 2 * px, px + 0.5f))
                }
            }
            drawRect(Color(0xFFA9A0B6), Offset(0f, 29 * px), Size(SCENE_W * px, (SCENE_H - 29) * px))
            drawRect(Color(0xFFC9C2D3), Offset(0f, 29 * px), Size(SCENE_W * px, px))
            listOf(8 to 35, 30 to 37, 52 to 34).forEach { (x, y) ->
                drawRect(Pal.outline, Offset(x * px, y * px), Size(4 * px, 2 * px))
                drawRect(Color(0xFF9A8FA8), Offset((x + 1) * px, y * px), Size(2 * px, px))
            }
            // a flag at the top of the tall mountain
            drawRect(Pal.outline, Offset(46 * px, 3 * px), Size(px * 0.6f, 4 * px))
            drawRect(Color(0xFFE84A5F), Offset(46.6f * px, 3 * px), Size(3 * px, 2 * px))
        }
    }

    if (weather == Weather.HUJAN) {
        val fall = ((now / 90) % 8).toInt()
        for (i in 0 until 18) {
            val rx = (i * 7 + fall) % SCENE_W
            val ry = (i * 5 + fall * 3) % 30
            drawRect(Color(0xFFCFE8FF), Offset(rx * px, ry * px), Size(px * 0.5f, px * 1.5f))
        }
    }

    // the pet walks from left to right as the trip goes on
    val progress = Engine.tripProgress(g, now)
    val x = 2f + progress * 44f
    val step = ((now / 180) % 2).toInt()
    val top = groundY - 16 + 1 - step
    drawRect(Color(0x33000000), Offset((x + 3) * px, (groundY + 0.4f) * px), Size(10 * px, px))
    drawPet(g, x * px, top * px, px, eyesClosed = false)
    // little dust puffs behind the feet
    val puff = ((now / 120) % 4).toInt()
    drawRect(Color(0x99FFFFFF), Offset((x - 1 - puff) * px, (groundY - 1) * px), Size(2 * px, px))
    drawRect(Color(0x66FFFFFF), Offset((x - 4 - puff) * px, (groundY - 2) * px), Size(px, px))

    // countdown banner
    val left = Engine.tripSecondsLeft(g, now)
    val text = "${place.label} - pulang ${Engine.clock(left)}"
    val cell = (px * 0.4f).roundToInt().coerceAtLeast(1).toFloat()
    val w = PixelFont.lineWidth(text.length, cell)
    val bx = (size.width - w) / 2f
    drawRect(Pal.outline, Offset(bx - 3 * cell, cell), Size(w + 6 * cell, 12 * cell))
    drawRect(Pal.panel, Offset(bx - 2 * cell, 2 * cell), Size(w + 4 * cell, 10 * cell))
    drawPixelText(text, bx, 3 * cell, cell, Pal.ink)

    // progress bar along the bottom
    val barY = (SCENE_H - 2.5f) * px
    drawRect(Pal.outline, Offset(2 * px, barY), Size((SCENE_W - 4) * px, 2 * px))
    drawRect(Pal.yellow, Offset(2.3f * px, barY + 0.3f * px), Size((SCENE_W - 4.6f) * progress * px, 1.4f * px))
}

fun DrawScope.drawHeart(left: Float, top: Float, px: Float) {
    val h = listOf(".o.o.", "ooooo", "ooooo", ".ooo.", "..o..")
    drawSilhouette(h, Pal.pink, left, top, px)
}

private fun DrawScope.drawZ(left: Float, top: Float, px: Float, alpha: Float = 1f) {
    val z = listOf("ooo", "..o", ".o.", "o..", "ooo")
    drawSilhouette(z, Color.White.copy(alpha = alpha.coerceIn(0f, 1f)), left, top, px)
}
