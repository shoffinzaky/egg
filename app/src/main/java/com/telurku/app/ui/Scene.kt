package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.telurku.app.game.Engine
import com.telurku.app.game.Game
import com.telurku.app.game.Mood
import com.telurku.app.game.Stage
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Food shown next to the pet for a moment after feeding. */
enum class Treat { NASI, KUE }

const val SCENE_W = 64
const val SCENE_H = 40
private const val FLOOR_Y = 34   // art pixel row where the floor starts

/** The pet's room: wall, window with the real sky, floor, the pet, and its mess. */
@Composable
fun PetScene(g: Game, now: Long, treat: Treat?, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val px = size.width / SCENE_W
        val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)

        drawRoom(px, hour)

        when {
            g.runaway -> {
                drawSprite(Sprites.LETTER, Sprites.LETTER_PAL, 28 * px, (FLOOR_Y - 5) * px, px)
                // footprints leading out of the room
                for (i in 0 until 4) {
                    drawSilhouette(Sprites.FOOT, Color(0x553B2A4A), (40 + i * 6) * px, (FLOOR_Y + 1 + (i % 2)) * px, px * 0.8f)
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

private fun DrawScope.drawRoom(px: Float, hour: Int) {
    val wall = Color(0xFFFFE9C7)
    val wallStripe = Color(0xFFFFDDB0)
    val floor = Color(0xFFC98B5B)
    val floorDark = Color(0xFFA86F45)

    drawRect(wall, Offset.Zero, Size(SCENE_W * px, FLOOR_Y * px))
    for (x in 0 until SCENE_W step 6) {
        drawRect(wallStripe, Offset(x * px, 0f), Size(2 * px, FLOOR_Y * px))
    }
    drawRect(floor, Offset(0f, FLOOR_Y * px), Size(SCENE_W * px, (SCENE_H - FLOOR_Y) * px))
    for (x in 0 until SCENE_W step 8) {
        drawRect(floorDark, Offset(x * px, FLOOR_Y * px), Size(px, (SCENE_H - FLOOR_Y) * px))
    }
    drawRect(Pal.outline, Offset(0f, FLOOR_Y * px), Size(SCENE_W * px, px * 0.6f))

    // window with the real sky
    val wx = 44f; val wy = 4f; val ww = 16f; val wh = 12f
    val sky = when {
        Engine.isNight(hour) -> Color(0xFF1E2A5A)
        hour in 17..18 -> Color(0xFFFF9E6B)
        hour in 6..7 -> Color(0xFFFFC6A8)
        else -> Color(0xFF8FD3FF)
    }
    drawRect(Pal.outline, Offset((wx - 1) * px, (wy - 1) * px), Size((ww + 2) * px, (wh + 2) * px))
    drawRect(sky, Offset(wx * px, wy * px), Size(ww * px, wh * px))
    if (Engine.isNight(hour)) {
        drawRect(Color(0xFFFFF3C4), Offset((wx + 10) * px, (wy + 2) * px), Size(3 * px, 3 * px))
        listOf(2 to 3, 6 to 8, 13 to 9, 4 to 6).forEach { (x, y) ->
            drawRect(Color.White, Offset((wx + x) * px, (wy + y) * px), Size(px * 0.7f, px * 0.7f))
        }
    } else {
        drawRect(Color(0xFFFFE27A), Offset((wx + 2) * px, (wy + 2) * px), Size(3 * px, 3 * px))
        drawRect(Color.White, Offset((wx + 7) * px, (wy + 7) * px), Size(6 * px, 2 * px))
        drawRect(Color.White, Offset((wx + 8) * px, (wy + 6) * px), Size(3 * px, px))
    }
    drawRect(Pal.outline, Offset((wx + ww / 2 - 0.5f) * px, wy * px), Size(px, wh * px))
    drawRect(Pal.outline, Offset(wx * px, (wy + wh / 2 - 0.5f) * px), Size(ww * px, px))

    // little rug
    drawRect(Color(0xFFFF8FA3), Offset(18 * px, (FLOOR_Y + 2) * px), Size(28 * px, 3 * px))
    drawRect(Color(0xFFFFB6C9), Offset(20 * px, (FLOOR_Y + 3) * px), Size(24 * px, px))
}

private fun DrawScope.drawPetInRoom(g: Game, now: Long, px: Float, treat: Treat?) {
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
    when (treat) {
        Treat.NASI -> drawSprite(Sprites.RICE, Sprites.RICE_PAL, (x + 15) * px, (FLOOR_Y - 4) * px, px)
        Treat.KUE -> drawSprite(Sprites.CAKE, Sprites.CAKE_PAL, (x + 15) * px, (FLOOR_Y - 5) * px, px)
        null -> Unit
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
