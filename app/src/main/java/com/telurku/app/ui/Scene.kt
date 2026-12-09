package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.telurku.app.game.Decor
import com.telurku.app.game.DecorSlot
import com.telurku.app.game.Theme
import com.telurku.app.game.Engine
import com.telurku.app.game.GameEvent
import com.telurku.app.game.Meta
import com.telurku.app.game.Weather
import com.telurku.app.game.Food
import com.telurku.app.game.Game
import com.telurku.app.game.Mood
import com.telurku.app.game.Place
import com.telurku.app.net.Profile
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
    onGift: (() -> Unit)? = null,
    onPet: (() -> Unit)? = null,  // tapping the pet opens its card
    trip: Boolean = false,
    guest: Profile? = null,      // a friend's pet playing in the bedroom
    friend: Profile? = null,     // during a visit: the friend whose house it is
) {
    // The screen redraws every 60 ms with new callbacks. Keying the tap detector on them restarted it
    // each frame and dropped taps, so it is keyed once and always calls the latest callbacks.
    val poopNow by rememberUpdatedState(onPoop)
    val giftNow by rememberUpdatedState(onGift)
    val petNow by rememberUpdatedState(onPet)
    val gameNow by rememberUpdatedState(g)
    val puff = remember { longArrayOf(0L, 0L) }   // time and x of the last cleaned poop, for a little sparkle
    val tap = if (onPoop == null) Modifier else Modifier.pointerInput(Unit) {
        detectTapGestures { pos ->
            val game = gameNow
            val px = size.width / SCENE_W.toFloat()
            val x = pos.x / px
            val y = pos.y / px
            val gift = giftNow
            if (game.giftBox && gift != null && x in 47f..63f && y >= FLOOR_Y - 10f) {
                gift()
                return@detectTapGestures
            }
            val hit = (0 until game.poops).firstOrNull { i ->
                val left = 6 + i * 8f
                x in left - 3f..left + 9f && y >= FLOOR_Y - 7f
            }
            if (hit != null) {
                puff[0] = System.currentTimeMillis()
                puff[1] = (6 + (game.poops - 1) * 8).toLong()
                poopNow?.invoke()
                return@detectTapGestures
            }
            val left = petLeft(game, System.currentTimeMillis())
            if (game.exploring == null && !game.runaway && x in left - 2f..left + 18f && y >= FLOOR_Y - 19f) {
                petNow?.invoke()
            }
        }
    }
    Canvas(modifier.then(tap).clipToBounds()) {
        val px = size.width / SCENE_W
        val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)

        // the trip is shown in the town (Jalan2); the bedroom stays empty meanwhile
        if (trip) {
            if (g.exploring == Place.RUMAH_TEMAN) drawVisit(g, friend, now, px, hour) else drawTrip(g, now, px, hour)
            return@Canvas
        }
        val away = g.exploring != null && !g.runaway && !g.retired

        drawRoom(placed, px, hour, now)
        if (Meta.isBirthday(g) && !g.runaway) drawParty(now, px)
        if (g.giftBox && !g.runaway) drawGiftBox(now, px)

        when {
            g.runaway -> {
                drawSprite(Sprites.LETTER, Sprites.LETTER_PAL, 28 * px, (FLOOR_Y - 5) * px, px)
                // footprints leading out of the room
                for (i in 0 until 4) {
                    drawSilhouette(Sprites.FOOT, Color(0x553B2A4A), (40 + i * 6) * px, (FLOOR_Y + 1 + (i % 2)) * px, px * 0.8f)
                }
            }
            away -> Unit
            else -> drawPetInRoom(g, now, px, treat, Decor.KASUR in placed)
        }
        if (guest != null && !g.runaway) drawGuest(guest, now, px)

        for (i in 0 until g.poops) {
            val x = 6 + i * 8f
            drawSprite(Sprites.POOP, Sprites.POOP_PAL, x * px, (FLOOR_Y + 1) * px, px)
            // little stink lines
            val ph = ((now / 300 + i) % 3).toFloat()
            drawRect(Color(0x668B9A5A), Offset((x + 1 + ph * 0.5f) * px, (FLOOR_Y - 1 - ph) * px), Size(px * 0.5f, px))
        }

        // sparkles where a poop was just swept away
        val since = now - puff[0]
        if (since in 0L until 600L) {
            val t = since / 600f
            for (k in 0 until 6) {
                val a = k * Math.PI / 3
                val r = 1.5f + t * 5f
                drawRect(
                    if (k % 2 == 0) Color.White else Color(0xFFFFF3C4),
                    Offset((puff[1] + 3 + kotlin.math.cos(a).toFloat() * r) * px, (FLOOR_Y + 2 + kotlin.math.sin(a).toFloat() * r * 0.6f - t * 3) * px),
                    Size(px * (1 - t * 0.5f), px * (1 - t * 0.5f)),
                )
            }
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

    drawThemeWall(placed, px, now)
    drawThemeWall2(placed, px, now)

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
    val rug2 = drawThemeRug2(placed, px, now)
    when {
        rug2 -> Unit
        Decor.KARPET_PERSIA in placed -> {
            drawRect(Color(0xFFE0B13A), Offset(17 * px, (FLOOR_Y + 1.5f) * px), Size(30 * px, 4 * px))
            drawRect(Color(0xFF8E2B3A), Offset(18 * px, (FLOOR_Y + 2) * px), Size(28 * px, 3 * px))
            for (k in 0 until 7) drawRect(Color(0xFF2F4A8A), Offset((19.5f + k * 4) * px, (FLOOR_Y + 3) * px), Size(2 * px, px))
            drawRect(Color(0xFFE0B13A), Offset(31 * px, (FLOOR_Y + 2.6f) * px), Size(2 * px, 1.8f * px))
        }
        Decor.TIKAR_PANDAN in placed -> {
            for (i in 0 until 14) for (j in 0 until 3) {
                val c = if ((i + j) % 2 == 0) Color(0xFFD9C27A) else Color(0xFF9DBB6A)
                drawRect(c, Offset((18 + i * 2) * px, (FLOOR_Y + 2 + j) * px), Size(2 * px, px))
            }
        }
        Decor.KARPET_MERAH in placed -> {
            drawRect(Color(0xFFE0B13A), Offset(12 * px, (FLOOR_Y + 1.5f) * px), Size(40 * px, 4 * px))
            drawRect(Color(0xFFC0392B), Offset(12 * px, (FLOOR_Y + 2) * px), Size(40 * px, 3 * px))
            drawRect(Color(0xFFE84A5F), Offset(12 * px, (FLOOR_Y + 2.2f) * px), Size(40 * px, px * 0.6f))
        }
        Decor.LANTAI_HOLO in placed -> {
            for (i in 0 until 14) {
                val ph = ((now / 150 + i) % 6).toInt()
                val c = listOf(Color(0xFF4FE3F0), Color(0xFF7F8CFF), Color(0xFFD27BFF), Color(0xFFFF7BCB), Color(0xFF7BFFC8), Color(0xFF4FE3F0))[ph]
                drawRect(c.copy(alpha = 0.8f), Offset((18 + i * 2) * px, (FLOOR_Y + 2) * px), Size(2 * px, 3 * px))
            }
            drawRect(Color(0x66FFFFFF), Offset(18 * px, (FLOOR_Y + 2) * px), Size(28 * px, px * 0.5f))
        }
        Decor.KARPET_BULAN in placed -> {
            drawRect(Color(0xFFB9B4C6), Offset(18 * px, (FLOOR_Y + 2) * px), Size(28 * px, 3 * px))
            listOf(21f to 0.5f, 29f to 1.5f, 37f to 0.6f, 42f to 1.6f).forEach { (x, y) ->
                drawRect(Color(0xFF8E88A0), Offset(x * px, (FLOOR_Y + 2 + y) * px), Size(2.4f * px, 1.2f * px))
            }
        }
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
    if (Decor.PERISAI in placed) {
        // two crossed swords behind a shield
        for (k in 0 until 9) {
            drawRect(Color(0xFFC9D1DC), Offset((34 + k) * px, (2 + k) * px), Size(px, px))
            drawRect(Color(0xFFC9D1DC), Offset((42 - k) * px, (2 + k) * px), Size(px, px))
        }
        drawRect(Pal.outline, Offset(35 * px, 3.5f * px), Size(7 * px, 7 * px))
        drawRect(Color(0xFF2F4A8A), Offset(35.5f * px, 4 * px), Size(6 * px, 5 * px))
        drawRect(Color(0xFF2F4A8A), Offset(36.5f * px, 9 * px), Size(4 * px, px))
        drawRect(Color(0xFFE0B13A), Offset(38 * px, 4 * px), Size(px, 6 * px))
        drawRect(Color(0xFFE0B13A), Offset(35.5f * px, 6 * px), Size(6 * px, px))
    }
    if (Decor.ROKET_MAINAN in placed) {
        val swing = (sin(now / 900.0) * 0.6).toFloat()
        drawRect(Pal.outline, Offset(15 * px, 0f), Size(px * 0.3f, 2 * px))
        val rx = 13f + swing
        drawRect(Pal.outline, Offset(rx * px, 2 * px), Size(4 * px, 7 * px))
        drawRect(Color.White, Offset((rx + 0.5f) * px, 3 * px), Size(3 * px, 5.5f * px))
        drawRect(Color(0xFFE84A5F), Offset((rx + 0.5f) * px, 2.3f * px), Size(3 * px, 1.2f * px))
        drawRect(Color(0xFF7FC8F8), Offset((rx + 1.3f) * px, 4.5f * px), Size(1.4f * px, 1.4f * px))
        drawRect(Color(0xFFE84A5F), Offset((rx - 0.8f) * px, 7 * px), Size(1.2f * px, 2 * px))
        drawRect(Color(0xFFE84A5F), Offset((rx + 3.6f) * px, 7 * px), Size(1.2f * px, 2 * px))
        val flame = if ((now / 120) % 2 == 0L) 1.5f else 1f
        drawRect(Color(0xFFFFD23F), Offset((rx + 1.3f) * px, 9 * px), Size(1.4f * px, flame * px))
    }
    if (Decor.PAPAN_SELANCAR in placed) {
        val x = 16f
        val top = FLOOR_Y - 17f
        drawRect(Pal.outline, Offset(x * px, top * px), Size(4 * px, 17 * px))
        drawRect(Color(0xFF3FBFB0), Offset((x + 0.5f) * px, (top + 0.5f) * px), Size(3 * px, 16 * px))
        drawRect(Color(0xFFFFD23F), Offset((x + 1.5f) * px, (top + 0.5f) * px), Size(px, 16 * px))
        drawRect(Color(0xFFFF8FA3), Offset((x + 0.5f) * px, (top + 6) * px), Size(3 * px, 1.5f * px))
    }
    if (Decor.GRAMOFON in placed) {
        val x = 44f
        val top = FLOOR_Y - 10f
        drawRect(Color(0xFF8B5E3C), Offset(x * px, (top + 6) * px), Size(7 * px, 4 * px))
        drawRect(Color(0xFF5A3A22), Offset(x * px, (top + 9) * px), Size(7 * px, px))
        drawRect(Color(0xFF2A1E33), Offset((x + 0.5f) * px, (top + 5.4f) * px), Size(6 * px, px * 0.8f))
        drawRect(Color(0xFFE0B13A), Offset((x + 5) * px, (top + 2) * px), Size(px * 0.6f, 4 * px))
        drawRect(Color(0xFFE0B13A), Offset((x + 3) * px, top * px), Size(5 * px, 3 * px))
        drawRect(Color(0xFFFFE27A), Offset((x + 3.5f) * px, (top + 0.5f) * px), Size(4 * px, 2 * px))
        // floating notes
        val t = ((now / 40) % 100) / 100f
        drawRect(Pal.outline, Offset((x + 7 + t * 3) * px, (top - 1 - t * 6) * px), Size(px * 0.8f, px * 0.8f))
        drawRect(Pal.outline, Offset((x + 7.6f + t * 3) * px, (top - 3 - t * 6) * px), Size(px * 0.3f, 2 * px))
    }
    if (Decor.ROBOT_MINI in placed) {
        val rx = 30f + 12f * sin(now / 2600.0).toFloat()
        val y = FLOOR_Y - 5f
        drawRect(Pal.outline, Offset(rx * px, y * px), Size(5 * px, 5 * px))
        drawRect(Color(0xFFC9D1DC), Offset((rx + 0.5f) * px, (y + 0.5f) * px), Size(4 * px, 3.5f * px))
        val blink = (now / 400) % 6 != 0L
        if (blink) {
            drawRect(Color(0xFF4FE3F0), Offset((rx + 1) * px, (y + 1.3f) * px), Size(px, px))
            drawRect(Color(0xFF4FE3F0), Offset((rx + 3) * px, (y + 1.3f) * px), Size(px, px))
        }
        drawRect(Pal.outline, Offset((rx + 2.2f) * px, (y - 1.5f) * px), Size(px * 0.5f, 1.5f * px))
        drawRect(Color(0xFFE84A5F), Offset((rx + 2) * px, (y - 2) * px), Size(px, px))
        drawRect(Pal.outline, Offset((rx + 0.5f) * px, (y + 4.5f) * px), Size(4 * px, px))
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
    drawThemeFurniture2(placed, px, now)

    // a themed room gets its own hanging decoration instead of the event lights and flags
    val roomTheme = themeIn(placed, DecorSlot.DINDING)
    if (roomTheme != null) drawThemeTopper(roomTheme, SCENE_W.toFloat(), px, now)

    // decorations for today's event
    val event = Engine.eventAt(now)
    when (event) {
        GameEvent.KEMERDEKAAN -> if (roomTheme == null) {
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
            if (roomTheme == null) {
                drawRect(Color(0xFF3E9A52), Offset(0f, 1.5f * px), Size(SCENE_W * px, px * 0.4f))
                for (i in 0 until 16) {
                    drawRect(colors[(i + blink) % 4], Offset((i * 4 + 1) * px, 2 * px), Size(px, px))
                }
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

/**
 * The style theme of one part of the house: the theme of the placed wall, bathroom, etc.
 * For many-item slots (kitchen) the theme with the most placed items wins.
 */
internal fun themeIn(placed: Set<Decor>, slot: DecorSlot): Theme? =
    placed.filter { it.slot == slot }.mapNotNull { it.theme }
        .groupingBy { it }.eachCount().maxByOrNull { it.value }?.key

/** Theme wallpapers, painted over the plain wall. */
private fun DrawScope.drawThemeWall(placed: Set<Decor>, px: Float, now: Long) {
    val h = FLOOR_Y.toFloat()
    when {
        Decor.DINDING_KLASIK in placed -> {
            drawRect(Color(0xFF7A2E3A), Offset.Zero, Size(SCENE_W * px, h * px))
            for (y in 0 until 22 step 5) for (x in 0 until SCENE_W step 6) {
                val ox = if ((y / 5) % 2 == 0) 0 else 3
                drawRect(Color(0xFFB0605F), Offset((x + ox + 1) * px, (y + 1) * px), Size(px, 2 * px))
                drawRect(Color(0xFFB0605F), Offset((x + ox) * px, (y + 1.5f) * px), Size(3 * px, px))
            }
            drawRect(Color(0xFF6B4226), Offset(0f, 23 * px), Size(SCENE_W * px, (h - 23) * px))
            drawRect(Color(0xFFE0B13A), Offset(0f, 23 * px), Size(SCENE_W * px, px * 0.6f))
            for (x in 2 until SCENE_W step 10) drawRect(Color(0xFF4E2F1A), Offset(x * px, 25 * px), Size(8 * px, 7 * px))
        }
        Decor.DINDING_BAMBU in placed -> {
            for (x in 0 until SCENE_W step 3) {
                drawRect(if ((x / 3) % 2 == 0) Color(0xFFD9C27A) else Color(0xFFC9AF62), Offset(x * px, 0f), Size(3 * px, h * px))
                drawRect(Color(0xFFA88E46), Offset(x * px, 0f), Size(px * 0.4f, h * px))
                for (y in listOf(5, 14, 24)) drawRect(Color(0xFFA88E46), Offset(x * px, (y + (x % 4)) * px), Size(3 * px, px * 0.6f))
            }
        }
        Decor.DINDING_BATU in placed -> {
            drawRect(Color(0xFF8E8A9A), Offset.Zero, Size(SCENE_W * px, h * px))
            for (row in 0 until 9) {
                val y = row * 4f
                val off = if (row % 2 == 0) 0 else 4
                for (x in -4 until SCENE_W step 8) {
                    val shade = if ((x / 8 + row) % 3 == 0) Color(0xFFA19DAE) else Color(0xFF9692A4)
                    drawRect(shade, Offset((x + off + 0.4f) * px, (y + 0.4f) * px), Size(7.2f * px, 3.2f * px))
                }
            }
        }
        Decor.DINDING_NEON in placed -> {
            drawRect(Color(0xFF181430), Offset.Zero, Size(SCENE_W * px, h * px))
            val glow = 0.45f + 0.25f * sin(now / 500.0).toFloat()
            for (x in 0 until SCENE_W step 8) drawRect(Color(0xFF4FE3F0).copy(alpha = glow * 0.6f), Offset(x * px, 0f), Size(px * 0.4f, h * px))
            for (y in 0 until FLOOR_Y step 8) drawRect(Color(0xFFFF4FD8).copy(alpha = glow * 0.6f), Offset(0f, y * px), Size(SCENE_W * px, px * 0.4f))
            drawRect(Color(0xFFFF4FD8).copy(alpha = glow), Offset(0f, (h - 2) * px), Size(SCENE_W * px, px * 0.6f))
        }
        Decor.DINDING_GALAKSI in placed -> {
            drawRect(Color(0xFF1C1238), Offset.Zero, Size(SCENE_W * px, h * px))
            drawRect(Color(0x553A1E6E), Offset(4 * px, 4 * px), Size(20 * px, 10 * px))
            drawRect(Color(0x556A2E8E), Offset(10 * px, 7 * px), Size(16 * px, 6 * px))
            drawRect(Color(0x442E5A9E), Offset(30 * px, 18 * px), Size(18 * px, 8 * px))
            for (k in 0 until 24) {
                val x = (k * 37 % SCENE_W).toFloat()
                val y = (k * 23 % FLOOR_Y).toFloat()
                val on = ((now / 350 + k) % 5).toInt() != 0
                if (on) drawRect(if (k % 4 == 0) Pal.yellow else Color.White, Offset(x * px, y * px), Size(px * 0.6f, px * 0.6f))
            }
            // a ringed planet
            drawRect(Color(0xFFF7A34B), Offset(24 * px, 3 * px), Size(5 * px, 4 * px))
            drawRect(Color(0xFFFFD27A), Offset(22 * px, 4.6f * px), Size(9 * px, px * 0.7f))
        }
    }
}

/** Balloons, a banner and a cake for the one-week birthday. */
private fun DrawScope.drawParty(now: Long, px: Float) {
    val colors = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF7FC8F8), Color(0xFF6BCB77))
    listOf(3f, 9f, 55f, 60f).forEachIndexed { k, x ->
        val bob = (sin(now / 600.0 + k) * 0.8).toFloat()
        drawRect(Pal.outline, Offset((x + 1) * px, (8 + bob) * px), Size(px * 0.3f, 7 * px))
        drawRect(colors[k], Offset(x * px, (4 + bob) * px), Size(2.6f * px, 3.4f * px))
        drawRect(Color(0x88FFFFFF), Offset((x + 0.4f) * px, (4.4f + bob) * px), Size(px * 0.6f, px))
    }
    for (k in 0 until 12) {
        drawRect(colors[k % 4], Offset((14 + k * 3) * px, (1 + (k % 2) * 0.5f) * px), Size(2 * px, 1.5f * px))
    }
    // cake on the floor
    val cx = 40f
    drawRect(Pal.outline, Offset(cx * px, (FLOOR_Y - 3) * px), Size(7 * px, 4 * px))
    drawRect(Color(0xFFFFB6C9), Offset((cx + 0.5f) * px, (FLOOR_Y - 2.5f) * px), Size(6 * px, 3 * px))
    drawRect(Color.White, Offset((cx + 0.5f) * px, (FLOOR_Y - 2.5f) * px), Size(6 * px, px * 0.7f))
    drawRect(Color(0xFF7FC8F8), Offset((cx + 3) * px, (FLOOR_Y - 5) * px), Size(px * 0.7f, 2.5f * px))
    if ((now / 150) % 2 == 0L) drawRect(Color(0xFFFFD23F), Offset((cx + 3) * px, (FLOOR_Y - 6) * px), Size(px * 0.7f, px))
}

/** A wrapped box by the door; tap it to open. */
private fun DrawScope.drawGiftBox(now: Long, px: Float) {
    val hop = if ((now / 1500) % 3 == 0L) (kotlin.math.abs(sin(now / 90.0)) * 1.2).toFloat() else 0f
    val x = 52f
    val y = FLOOR_Y - 1f - hop
    drawRect(Pal.outline, Offset(x * px, y * px), Size(7 * px, 6 * px))
    drawRect(Color(0xFF9B7BFF), Offset((x + 0.5f) * px, (y + 0.5f) * px), Size(6 * px, 5 * px))
    drawRect(Color(0xFFFFD23F), Offset((x + 3) * px, (y + 0.5f) * px), Size(px, 5 * px))
    drawRect(Color(0xFFFFD23F), Offset((x + 0.5f) * px, (y + 2) * px), Size(6 * px, px))
    drawRect(Color(0xFFFFD23F), Offset((x + 1.5f) * px, (y - 1) * px), Size(1.5f * px, 1.2f * px))
    drawRect(Color(0xFFFFD23F), Offset((x + 4) * px, (y - 1) * px), Size(1.5f * px, 1.2f * px))
    if ((now / 300) % 4 == 0L) drawRect(Color.White, Offset((x + 6) * px, (y - 2) * px), Size(px * 0.7f, px * 0.7f))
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

/** Where the pet stands right now (left edge, in scene pixels), for tapping it. */
private fun petLeft(g: Game, now: Long): Float {
    if (g.stage == Stage.TELUR) return 24f
    if (g.asleep && Decor.KASUR in g.placedDecor) return 0f
    val mood = Engine.mood(g)
    val walking = !g.asleep && mood != Mood.SAKIT && !g.retired
    val speed = if (mood == Mood.SEDIH) 5200.0 else 3000.0
    val t = now / speed
    return if (walking) (24 + 13 * sin(t) + 2 * sin(t * 2.7)).toFloat() else 24f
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

/** A friend's pet hopping happily on the right side of the bedroom. */
private fun DrawScope.drawGuest(p: Profile, now: Long, px: Float) {
    val x = 42f + 3f * sin(now / 1400.0).toFloat()
    val hop = if ((now / 400) % 4 == 0L) 1.5f else 0f
    val top = FLOOR_Y - 16 + 1 - hop
    drawRect(Color(0x33000000), Offset((x + 3) * px, (FLOOR_Y + 0.4f) * px), Size(10 * px, px))
    drawProfilePet(p, x * px, top * px, px)
    if ((now / 1500) % 3 == 0L) drawHeart((x + 6) * px, (top - 5) * px, px * 0.6f)
}

/** Visiting a friend: their room, my pet and theirs passing a ball back and forth. */
private fun DrawScope.drawVisit(g: Game, friend: Profile?, now: Long, px: Float, hour: Int) {
    drawRoom(FRIEND_ROOM, px, hour, now)
    val t = (now % 1600) / 1600f
    val toRight = (now / 1600) % 2 == 0L
    val leftX = 8f
    val rightX = 40f
    val bump = { from: Boolean -> if ((from && t < 0.15f) || (!from && t > 0.85f)) 1.5f else 0f }
    val myTop = FLOOR_Y - 16 + 1 - bump(toRight)
    drawRect(Color(0x33000000), Offset((leftX + 3) * px, (FLOOR_Y + 0.4f) * px), Size(10 * px, px))
    drawPet(g, leftX * px, myTop * px, px, eyesClosed = false)
    if (friend != null) {
        val top = FLOOR_Y - 16 + 1 - bump(!toRight)
        drawRect(Color(0x33000000), Offset((rightX + 3) * px, (FLOOR_Y + 0.4f) * px), Size(10 * px, px))
        drawProfilePet(friend, rightX * px, top * px, px)
    }
    // the ball flies in an arc between them
    val k = if (toRight) t else 1f - t
    val bx = 22f + k * 16f
    val by = FLOOR_Y - 6f - 10f * sin(k * Math.PI).toFloat()
    drawRect(Pal.outline, Offset((bx - 0.5f) * px, (by - 0.5f) * px), Size(4 * px, 4 * px))
    drawRect(Color(0xFFE84A5F), Offset(bx * px, by * px), Size(3 * px, 3 * px))
    drawRect(Color.White, Offset((bx + 1) * px, by * px), Size(px, 3 * px))
    if ((now / 2000) % 2 == 0L) drawHeart(30 * px, 6 * px, px * 0.7f)
}

private val FRIEND_ROOM = setOf(
    Decor.DINDING_HIJAU, Decor.KARPET_PELANGI, Decor.RAK_BUKU, Decor.TANAMAN, Decor.LAMPU, Decor.LUKISAN,
)

/**
 * The pet out on a trip: the place itself, the pet walking across it as the trip goes on,
 * a countdown and a progress bar.
 */
private fun DrawScope.drawTrip(g: Game, now: Long, px: Float, hour: Int) {
    val place = g.exploring ?: return
    val night = Engine.isNight(hour)
    val weather = Engine.weatherAt(now)
    val groundY = 33f
    // the scenery uses half-size pixels, so it has twice the detail of the pet
    val s = px / 2f
    val w = SCENE_W * 2
    val h = SCENE_H * 2
    val gy = (groundY * 2).toInt()
    fun r(x: Number, y: Number, rw: Number, rh: Number, c: Color) =
        drawRect(c, Offset(x.toFloat() * s, y.toFloat() * s), Size(rw.toFloat() * s + 0.4f, rh.toFloat() * s + 0.4f))
    fun disc(cx: Float, cy: Float, rad: Int, c: Color) {
        for (dy in -rad..rad) {
            val half = kotlin.math.sqrt((rad * rad - dy * dy).toFloat())
            r(cx - half, cy + dy, half * 2, 1, c)
        }
    }

    // sky: a smooth gradient in bands
    val skyTop = when {
        night -> Color(0xFF0F1838)
        weather == Weather.HUJAN -> Color(0xFF6F7C93)
        hour in 17..18 -> Color(0xFF6A5ACD)
        else -> Color(0xFF3F8FE0)
    }
    val skyLow = when {
        night -> Color(0xFF2E3D78)
        weather == Weather.HUJAN -> Color(0xFFB4BFCF)
        hour in 17..18 -> Color(0xFFFFB07A)
        else -> Color(0xFFCDEBFF)
    }
    val bands = 14
    for (i in 0 until bands) {
        r(0, gy * i / bands.toFloat(), w, gy / bands.toFloat() + 1, androidx.compose.ui.graphics.lerp(skyTop, skyLow, i / (bands - 1f)))
    }
    if (night) {
        for (i in 0 until 16) {
            val sx = (i * 41 + 7) % w
            val sy = (i * 17 + 3) % 40
            if (((now / 350 + i) % 6).toInt() != 0) r(sx, sy, 1, 1, Color.White)
        }
        disc(108f, 10f, 5, Color(0xFFFFF3C4))
        disc(110f, 9f, 4, skyTop)
    } else if (weather != Weather.HUJAN) {
        disc(106f, 12f, 9, Color(0x33FFE27A))
        disc(106f, 12f, 6, Color(0xFFFFE27A))
        disc(105f, 11f, 3, Color(0xFFFFF3B0))
    }
    // drifting clouds
    val cloud = when {
        night -> Color(0xFF3B4670)
        weather == Weather.HUJAN -> Color(0xFF9AA5B8)
        else -> Color.White
    }
    val cloudShade = if (night) Color(0xFF2E3860) else Color(0xFFDCEBFA)
    val drift = (now / 120) % (w + 40)
    for (i in 0 until 3) {
        val cx = ((drift + i * 53) % (w + 40)) - 30f
        val cy = 6f + i * 8
        r(cx + 8, cy - 3, 8, 3, cloud)
        r(cx + 4, cy, 16, 3, cloud)
        r(cx, cy + 3, 24, 3, cloud)
        r(cx + 1, cy + 6, 22, 1, cloudShade)
    }

    when (place) {
        Place.GUNUNG -> {
            // mountain ranges: each column is shaded by which side of the peak it is on
            fun ridge(peaks: List<Pair<Int, Int>>, slope: Float, base: Int, lit: Color, shade: Color, snow: Color, snowShade: Color, snowDepth: Int) {
                for (c in 0 until w) {
                    var best = 0f
                    var peakX = 0
                    var peakH = 0
                    for ((x0, h0) in peaks) {
                        val hh = h0 - kotlin.math.abs(c - x0) * slope
                        if (hh > best) { best = hh; peakX = x0; peakH = h0 }
                    }
                    if (best <= 0f) continue
                    val top = base - best
                    val leftSide = c <= peakX
                    r(c, top, 1, best + (gy - base) + 1, if (leftSide) lit else shade)
                    val cap = snowDepth - (peakH - best) * 0.7f + ((c * 7) % 3) - 1
                    if (cap > 0f) {
                        r(c, top, 1, cap, if (leftSide) snow else snowShade)
                    } else if (leftSide && (c * 13 + peakX) % 9 == 0) {
                        r(c, top + 2, 1, kotlin.math.min(7f, best - 2f), shade)
                    }
                }
            }
            val snow = if (night) Color(0xFFB8C4E6) else Color.White
            val snowShade = if (night) Color(0xFF8C9CC8) else Color(0xFFCFE0F7)
            // far range: pale and hazy
            ridge(
                listOf(8 to 30, 44 to 38, 80 to 33, 116 to 40), 0.9f, gy - 8,
                if (night) Color(0xFF34477E) else Color(0xFFA9C6EC),
                if (night) Color(0xFF2C3D70) else Color(0xFF94B6E2),
                if (night) Color(0xFF8C9CC8) else Color(0xFFEEF5FF), snowShade, 7,
            )
            r(0, gy - 18, w, 7, Color.White.copy(alpha = if (night) 0.08f else 0.35f))
            // near range: deep blue with big snow caps
            ridge(
                listOf(28 to 46, 92 to 54), 1.15f, gy - 4,
                if (night) Color(0xFF2B3D70) else Color(0xFF5B8ED6),
                if (night) Color(0xFF1F2E58) else Color(0xFF3F6FB5),
                snow, snowShade, 14,
            )
            r(0, gy - 8, w, 4, Color.White.copy(alpha = if (night) 0.06f else 0.3f))
            // a flag waving on the tallest peak
            val wave = ((now / 200) % 2).toInt()
            r(92, gy - 4 - 54 - 7, 1, 8, Pal.outline)
            r(93, gy - 4 - 54 - 7 + wave, 5, 3, Color(0xFFE84A5F))
            // pines
            val pine = if (night) Color(0xFF173A4A) else Color(0xFF2F6B7A)
            val pineDark = if (night) Color(0xFF102C38) else Color(0xFF22506A)
            for ((tx, th) in listOf(5 to 20, 14 to 14, 104 to 17, 114 to 24, 124 to 15)) {
                r(tx, gy - 4, 2, 5, Color(0xFF5A3E2B))
                for (k in 0 until th) {
                    val half = 0.5f + (k % 5) * 0.8f + k * 0.18f
                    val y = gy - 4 - th + k
                    r(tx + 1 - half, y, half, 1, pine)
                    r(tx + 1, y, half, 1, pineDark)
                    if (k % 5 == 1) r(tx + 1 - half, y, kotlin.math.max(1f, half * 0.6f), 1, snow)
                }
            }
            // snowy ground
            r(0, gy, w, h - gy, if (night) Color(0xFF6D7BA8) else Color(0xFFDDE9F8))
            r(0, gy, w, 1, if (night) Color(0xFF8E9BC4) else Color.White)
            for ((x, y, len) in listOf(Triple(8, 72, 14), Triple(46, 76, 22), Triple(92, 71, 16), Triple(70, 74, 9))) {
                r(x, y, len, 1, snowShade)
            }
            for ((x, y) in listOf(18 to 70, 60 to 73, 106 to 75)) {
                r(x, y, 6, 3, Color(0xFF4A5878))
                r(x + 1, y, 4, 1, Color(0xFF7A88A8))
                r(x, y - 1, 6, 1, snow)
            }
            // light snowfall
            if (weather != Weather.HUJAN) {
                val fall = now / 60
                for (i in 0 until 14) {
                    val fx = ((i * 37 + fall / 3 + (i % 3) * kotlin.math.sin((fall + i * 9) / 20.0) * 2).toFloat()) % w
                    val fy = ((i * 23 + fall) % gy).toFloat()
                    r(fx, fy, 1, 1, Color.White.copy(alpha = 0.85f))
                }
            }
        }
        Place.PANTAI -> {
            val seaTop = 42
            val sea1 = if (night) Color(0xFF1C3D6E) else Color(0xFF2B7FC8)
            val sea2 = if (night) Color(0xFF24508A) else Color(0xFF3B9EDB)
            val sea3 = if (night) Color(0xFF2F6AA0) else Color(0xFF5DC3EA)
            r(0, seaTop, w, 6, sea1)
            r(0, seaTop + 6, w, 6, sea2)
            r(0, seaTop + 12, w, 8, sea3)
            // a far island
            r(16, seaTop - 3, 16, 3, if (night) Color(0xFF1F4A44) else Color(0xFF3E8A6B))
            r(21, seaTop - 5, 7, 2, if (night) Color(0xFF1F4A44) else Color(0xFF3E8A6B))
            // sun glitter on the water
            for (i in 0 until 7) {
                val gx = 96 + ((i * 5 + now / 300) % 18)
                val gyy = seaTop + 2 + i * 2
                if (((now / 200 + i) % 3).toInt() != 0) r(gx, gyy, 2 + i % 2, 1, Color.White.copy(alpha = 0.7f))
            }
            // rolling foam lines
            val wave = (now / 160) % 12
            for (x in 0 until w step 12) {
                r((x + wave) % w, seaTop + 5, 5, 1, Color(0xFFCFF2FF).copy(alpha = 0.8f))
                r((x + 6 - wave + w) % w, seaTop + 11, 4, 1, Color(0xFFCFF2FF).copy(alpha = 0.7f))
                r((x + 3 + wave) % w, seaTop + 16, 3, 1, Color(0xFFE6FAFF).copy(alpha = 0.7f))
            }
            // sand, wet edge and a wash of foam sliding in and out
            val sand = if (night) Color(0xFFB8A77A) else Color(0xFFFFE6A6)
            val wash = 1.5f + 1.5f * kotlin.math.sin(now / 700.0).toFloat()
            r(0, 62, w, h - 62, sand)
            r(0, 62, w, 1 + wash, if (night) Color(0xFF9C8C64) else Color(0xFFE8C987))
            r(0, 61 + wash, w, 1, Color(0xFFF4FCFF))
            for (i in 0 until 30) {
                r((i * 37) % w, 66 + (i * 13) % (h - 67), 1, 1, if (night) Color(0xFF9C8C64) else Color(0xFFE0C077))
            }
            // a palm tree with a curved trunk
            val trunk = Color(0xFF8B5E3C)
            for (k in 0 until 20) {
                val y = 72f - k * 2
                val x = 8f + (k * k) / 60f
                r(x, y, 3, 2.2f, trunk)
                r(x, y, 3, 0.5f, Color(0xFF6B4226))
            }
            val leaf = if (night) Color(0xFF2B6B3E) else Color(0xFF3E9A52)
            val leafLight = if (night) Color(0xFF3E8A52) else Color(0xFF6BCB77)
            val sway = (kotlin.math.sin(now / 600.0) * 1.2).toFloat()
            for (dir in listOf(-1, 1)) {
                for (j in 0 until 13) r(15 + dir * j, 30 + (j * j) / 14f + sway * j / 12f, 2, 1.5f, leaf)
                for (j in 0 until 9) r(15 + dir * j, 27 + (j * j) / 26f + sway * j / 12f, 2, 1.2f, leafLight)
            }
            r(13, 31, 2, 2, Color(0xFF6B4226))
            r(16, 32, 2, 2, Color(0xFF6B4226))
            // shells and a starfish
            r(40, 72, 3, 2, Color(0xFFFF8FA3))
            r(41, 71, 1, 1, Color(0xFFFFC2CF))
            r(88, 74, 5, 1, Color(0xFFF7A34B))
            r(90, 72, 1, 5, Color(0xFFF7A34B))
            r(110, 70, 2, 2, Color(0xFFFFF6D6))
        }
        Place.RUMAH_TEMAN -> Unit   // drawn by drawVisit
        Place.HUTAN -> {
            // far hills, then a row of dark tree tops
            val hill = if (night) Color(0xFF24503A) else Color(0xFF8CCB96)
            for (c in 0 until w) {
                val hh = 12 + 4 * kotlin.math.sin(c / 9.0) + 3 * kotlin.math.sin(c / 4.3)
                r(c, 50 - hh, 1, hh + 10, hill)
            }
            val back = if (night) Color(0xFF1A3D2A) else Color(0xFF4F9E5A)
            for (i in 0 until 12) disc(i * 11f + (i * 7) % 5, 46f + (i * 3) % 4, 7, back)
            r(0, 46, w, 14, back)
            // light rays through the trees
            if (!night && weather != Weather.HUJAN) {
                for (i in 0 until 3) r(30 + i * 30, 0, 5, 58, Color.White.copy(alpha = 0.10f))
            }
            // grass
            val grass = if (night) Color(0xFF3E7A4A) else Color(0xFF6BCB77)
            val grassDark = if (night) Color(0xFF2E5E38) else Color(0xFF4FAE5C)
            r(0, 58, w, h - 58, grass)
            r(0, 58, w, 1, if (night) Color(0xFF5A9A66) else Color(0xFF9BE3A0))
            for (x in 0 until w step 3) r(x, 56 + (x * 7) % 3, 1, 2, grassDark)
            for (i in 0 until 20) r((i * 29) % w, 62 + (i * 11) % (h - 63), 2, 1, grassDark)
            // big trees on both sides
            val leafDark = if (night) Color(0xFF173A26) else Color(0xFF2F7D3F)
            val leaf = if (night) Color(0xFF24533A) else Color(0xFF3E9A52)
            val leafLight = if (night) Color(0xFF2F6A48) else Color(0xFF6BCB77)
            for ((tx, th) in listOf(6 to 40, 116 to 44, 62 to 30)) {
                val topY = 58f - th
                r(tx - 2, topY + 10, 5, th - 10, Color(0xFF8B5E3C))
                r(tx + 2, topY + 10, 1, th - 10, Color(0xFF6B4226))
                disc(tx.toFloat(), topY + 6, 10, leafDark)
                disc(tx - 3f, topY + 3, 7, leaf)
                disc(tx - 5f, topY + 1, 3, leafLight)
            }
            // flowers and a mushroom
            listOf(20 to 68, 46 to 74, 84 to 66, 100 to 72).forEachIndexed { i, (x, y) ->
                r(x, y + 1, 1, 3, grassDark)
                r(x - 1, y, 3, 1, if (i % 2 == 0) Color(0xFFFF8FA3) else Color(0xFFB79CFF))
                r(x, y - 1, 1, 3, if (i % 2 == 0) Color(0xFFFF8FA3) else Color(0xFFB79CFF))
                r(x, y, 1, 1, Color(0xFFFFD23F))
            }
            r(74, 74, 2, 3, Color(0xFFF5E6D3))
            r(72, 72, 6, 2, Color(0xFFE84A5F))
            r(73, 72, 1, 1, Color.White)
            // a butterfly fluttering
            val bx = 60 + 20 * kotlin.math.sin(now / 900.0)
            val by = 28 + 6 * kotlin.math.sin(now / 300.0)
            val wing = if ((now / 150) % 2 == 0L) 3f else 1.5f
            r(bx - wing, by, wing, 2, Color(0xFFFFD23F))
            r(bx + 1, by, wing, 2, Color(0xFFFFD23F))
            r(bx, by, 1, 2, Pal.outline)
        }
    }

    if (weather == Weather.HUJAN) {
        val fall = ((now / 90) % 16).toInt()
        for (i in 0 until 30) {
            val rx = (i * 13 + fall) % w
            val ry = (i * 9 + fall * 3) % gy
            r(rx, ry, 0.6f, 3, Color(0xFFCFE8FF))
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

    // progress bar along the bottom (the countdown itself is in the header)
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
