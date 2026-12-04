package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import com.telurku.app.game.Stage
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

const val SCENE_W = 64
const val SCENE_H = 40
private const val FLOOR_Y = 34   // art pixel row where the floor starts

/** The pet's room: wall, window with the real sky, floor, the pet, and its mess. */
@Composable
fun PetScene(g: Game, now: Long, treat: Food?, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val px = size.width / SCENE_W
        val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)

        drawRoom(g, px, hour, now)

        when {
            g.runaway -> {
                drawSprite(Sprites.LETTER, Sprites.LETTER_PAL, 28 * px, (FLOOR_Y - 5) * px, px)
                // footprints leading out of the room
                for (i in 0 until 4) {
                    drawSilhouette(Sprites.FOOT, Color(0x553B2A4A), (40 + i * 6) * px, (FLOOR_Y + 1 + (i % 2)) * px, px * 0.8f)
                }
            }
            g.exploring != null -> {
                // a little sign: "gone out"
                val sx = 26f
                val sy = (FLOOR_Y - 10).toFloat()
                drawRect(Color(0xFF8B5E3C), Offset((sx + 5) * px, (sy + 4) * px), Size(2 * px, 7 * px))
                drawRect(Pal.outline, Offset((sx - 1) * px, (sy - 1) * px), Size(14 * px, 7 * px))
                drawRect(Color(0xFFFFE2B8), Offset(sx * px, sy * px), Size(12 * px, 5 * px))
                drawRect(Pal.outline, Offset((sx + 2) * px, (sy + 2) * px), Size(8 * px, px))
                for (i in 0 until 3) {
                    drawSilhouette(Sprites.FOOT, Color(0x553B2A4A), (42 + i * 6) * px, (FLOOR_Y + 1 + (i % 2)) * px, px * 0.8f)
                }
            }
            else -> drawPetInRoom(g, now, px, treat)
        }

        for (i in 0 until g.poops) {
            drawSprite(Sprites.POOP, Sprites.POOP_PAL, (6 + i * 8f) * px, (FLOOR_Y + 1) * px, px)
        }

        if (g.asleep) {
            drawRect(Color(0x99101030), Offset.Zero, size)
            val zPhase = ((now / 600) % 3).toInt()
            for (i in 0..zPhase) {
                drawZ((40 + i * 4f) * px, (14 - i * 4f) * px, px)
            }
        }
    }
}

private fun DrawScope.drawRoom(g: Game, px: Float, hour: Int, now: Long) {
    val placed = g.placedDecor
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

private fun DrawScope.drawPetInRoom(g: Game, now: Long, px: Float, treat: Food?) {
    val mood = Engine.mood(g)
    val sprite = 16
    val top0 = (FLOOR_Y - sprite + 1).toFloat()

    if (g.stage == Stage.TELUR) {
        // wobble now and then
        val wobble = if ((now / 250) % 8 < 2) ((now / 125) % 2).toInt() * 2 - 1 else 0
        drawPet(g, (24 + wobble) * px, top0 * px, px, eyesClosed = false)
        return
    }

    val sleeping = g.asleep
    val walking = !sleeping && mood != Mood.SAKIT && treat == null && !g.retired
    val speed = if (mood == Mood.SEDIH) 5200.0 else 3000.0
    val t = now / speed
    val x = if (walking) (24 + 14 * sin(t)).roundToInt() else 24
    val flip = walking && cos(t) < 0
    val bob = if (!sleeping && (now / 400) % 2 == 0L) 1 else 0
    val hop = if (mood == Mood.SENANG && walking && (now / 200) % 10 < 2) 2 else 0
    val blink = (now % 3600) < 160
    val top = top0 + bob - hop

    // shadow
    drawRect(Color(0x33000000), Offset((x + 3) * px, (FLOOR_Y + 0.4f) * px), Size(10 * px, px))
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
    if (mood == Mood.SENANG && !walking && treat != null) {
        drawHeart((x + 6) * px, (top - 5) * px, px)
    }
}

fun DrawScope.drawHeart(left: Float, top: Float, px: Float) {
    val h = listOf(".o.o.", "ooooo", "ooooo", ".ooo.", "..o..")
    drawSilhouette(h, Pal.pink, left, top, px)
}

private fun DrawScope.drawZ(left: Float, top: Float, px: Float) {
    val z = listOf("ooo", "..o", ".o.", "o..", "ooo")
    drawSilhouette(z, Color.White, left, top, px)
}
