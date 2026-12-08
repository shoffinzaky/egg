package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.telurku.app.game.Food
import kotlin.math.cos
import kotlin.math.sin

private const val SHOW_LEN = 2600L

/**
 * A secret recipe is shown off like a photo shoot: a covered plate drops in under a spotlight,
 * the lid lifts, the camera flashes ("CEKREK!"), and the dish ends up in a polaroid with its name.
 */
@Composable
fun FoodShowcase(food: Food, isNew: Boolean, count: Int, onDone: () -> Unit) {
    var t by remember { mutableLongStateOf(0L) }
    var closed by remember { mutableStateOf(false) }
    val done by rememberUpdatedState(onDone)
    fun close() {
        if (!closed && t > 900) { closed = true; done() }
    }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        var step = 0
        while (!closed) {
            t = withFrameMillis { it } - start
            if (step == 0 && t > 150) { Sound.play(Sfx.TAP); step = 1 }
            if (step == 1 && t > 1150) { Sound.play(Sfx.JUMP); step = 2 }
            if (step == 2 && t > 1550) { Sound.play(Sfx.HATCH); step = 3 }
            if (step == 3 && t > 1950) { Sound.play(Sfx.COIN); step = 4 }
            if (step == 4 && t > 2400) { Sound.play(Sfx.ACHIEVE); step = 5 }
        }
    }
    Dialog(onDismissRequest = { close() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xEE15101F))
                .pointerInput(Unit) { detectTapGestures { close() } }
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            PixelText(if (isNew) "RESEP RAHASIA BARU!" else "RESEP RAHASIA", size = 20, color = Pal.yellow, center = true)
            Spacer(Modifier.height(8.dp))
            Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(1f)) {
                drawShowcase(t, food, isNew)
            }
            Spacer(Modifier.height(8.dp))
            if (t > SHOW_LEN - 300) {
                PixelText("${food.label} x$count masuk kulkas", size = 16, color = Color.White, center = true)
                Spacer(Modifier.height(4.dp))
                PixelText("Ketuk untuk lanjut", size = 12, color = Pal.grey, center = true)
            }
        }
    }
}

private fun DrawScope.drawShowcase(t: Long, food: Food, isNew: Boolean) {
    val u = size.width / 100f
    fun p(from: Long, to: Long) = ((t - from) / (to - from).toFloat()).coerceIn(0f, 1f)
    fun ease(x: Float) = 1f - (1f - x) * (1f - x)

    // stage: dark curtain stripes and a spotlight that opens up
    drawRect(Color(0xFF2B2140))
    for (k in 0 until 10) drawRect(Color(0xFF332852), Offset(k * 10 * u, 0f), Size(5 * u, size.height))
    val light = ease(p(0, 500))
    drawRect(Color(0x33FFF3C4).copy(alpha = 0.2f * light), Offset(30 * u, 0f), Size(40 * u, 90 * u))
    drawRect(Color(0x33FFF3C4).copy(alpha = 0.25f * light), Offset(36 * u, 0f), Size(28 * u, 90 * u))
    // table
    drawRect(Pal.outline, Offset(10 * u, 78 * u), Size(80 * u, 4 * u))
    drawRect(Color(0xFFE84A5F), Offset(11 * u, 78.6f * u), Size(78 * u, 2.6f * u))
    for (k in 0 until 8) drawRect(Color.White, Offset((12 + k * 10) * u, 78.6f * u), Size(4 * u, 2.6f * u))

    val revealed = t >= 1500
    val cx = 50 * u

    // rays behind the food once it is revealed
    if (revealed) {
        val k = p(1500, 1900)
        rotate((t / 25f) % 360f, Offset(cx, 52 * u)) {
            for (i in 0 until 8) {
                rotate(i * 45f, Offset(cx, 52 * u)) {
                    drawRect(Pal.yellow.copy(alpha = 0.25f * k), Offset(cx - 2 * u, 52 * u - 40 * u), Size(4 * u, 40 * u))
                }
            }
        }
    }

    // polaroid frame grows around the dish after the flash
    val frame = ease(p(2100, 2500))
    if (frame > 0f) {
        val w = 56 * u * (0.6f + 0.4f * frame)
        val h = 66 * u * (0.6f + 0.4f * frame)
        val l = cx - w / 2
        val top = 50 * u - h / 2 - 2 * u
        rotate(-4f * frame, Offset(cx, 50 * u)) {
            drawRect(Color(0x55000000), Offset(l + 1.5f * u, top + 1.5f * u), Size(w, h))
            drawRect(Color(0xFFFFFDF5), Offset(l, top), Size(w, h))
            drawRect(Color(0xFFFFE9A8), Offset(l + 3 * u, top + 3 * u), Size(w - 6 * u, h * 0.72f))
            // tape on top
            drawRect(Color(0x99FFB6C9), Offset(cx - 7 * u, top - 2 * u), Size(14 * u, 4 * u))
            if (frame >= 1f) {
                val cell = 0.7f * u
                val name = food.label.uppercase()
                val chars = PixelFont.charsFit(w - 6 * u, cell)
                val line = if (name.length > chars) name.take(chars) else name
                val tw = PixelFont.lineWidth(line.length, cell)
                drawPixelText(line, cx - tw / 2, top + h * 0.72f + 6 * u, cell, Pal.ink)
            }
        }
    }

    // plate
    val drop = ease(p(500, 1100))
    val plateY = -30 * u + drop * (72 * u)
    drawRect(Pal.outline, Offset(cx - 22 * u, plateY), Size(44 * u, 4 * u))
    drawRect(Color.White, Offset(cx - 21 * u, plateY + 0.6f * u), Size(42 * u, 2.4f * u))
    drawRect(Color(0xFFDDE3EE), Offset(cx - 21 * u, plateY + 2.2f * u), Size(42 * u, 0.8f * u))

    // the dish on the plate, bobbing once revealed
    val (art, pal) = Sprites.food(food)
    val aw = art.maxOf { it.length }
    val cell = 4.2f * u
    val bob = if (revealed) (sin(t / 260.0) * 1.2).toFloat() * u else 0f
    val pop = if (revealed) 1f + 0.15f * sin(p(1500, 1800) * Math.PI).toFloat() else 1f
    val fc = cell * pop
    if (drop >= 1f) drawSprite(art, pal, cx - aw * fc / 2, plateY - art.size * fc - 0.5f * u + bob, fc)

    // silver cloche: drops with the plate, shakes, then lifts away
    if (t < 1900) {
        val lift = ease(p(1500, 1900))
        val shake = if (t in 1100L..1500L) (sin(t / 30.0) * 1.2).toFloat() * u else 0f
        val cy = plateY - lift * 60 * u
        val cl = cx - 18 * u + shake + lift * 20 * u
        for (row in 0 until 14) {
            val half = 18 * u * kotlin.math.sqrt(1f - ((13 - row) / 14f) * ((13 - row) / 14f))
            drawRect(Pal.outline, Offset(cl + 18 * u - half - 0.6f * u, cy - (14 - row) * 1.4f * u), Size(2 * half + 1.2f * u, 1.5f * u))
            drawRect(
                if (row < 5) Color(0xFFEFF3F8) else Color(0xFFC9D2DF),
                Offset(cl + 18 * u - half, cy - (14 - row) * 1.4f * u + 0.2f * u), Size(2 * half, 1.2f * u),
            )
        }
        drawRect(Color.White, Offset(cl + 8 * u, cy - 16 * u), Size(3 * u, 6 * u))
        drawRect(Pal.outline, Offset(cl + 16 * u, cy - 23 * u), Size(4 * u, 3 * u))
        if (t in 1100L..1500L) {
            val c = 0.9f * u
            drawPixelText("?", cl + 36 * u, cy - 26 * u, c, Pal.yellow, Pal.outline)
        }
    }

    // sparkles around the revealed dish
    if (revealed) {
        for (i in 0 until 10) {
            val a = i * Math.PI / 5 + t / 700.0
            val r = (22 + 4 * sin(t / 200.0 + i)).toFloat() * u
            val on = ((t / 120 + i) % 4) < 3
            if (on) {
                val sx = cx + cos(a).toFloat() * r
                val sy = 50 * u + sin(a).toFloat() * r * 0.8f
                drawRect(if (i % 2 == 0) Pal.yellow else Color.White, Offset(sx - 0.8f * u, sy), Size(1.6f * u, 1.6f * u))
                drawRect(Color.White.copy(alpha = 0.6f), Offset(sx - 2 * u, sy + 0.4f * u), Size(4 * u, 0.8f * u))
            }
        }
    }

    // the camera flash and its "CEKREK!"
    if (t in 1900L..2600L) {
        val f = 1f - p(1900, 2300)
        drawRect(Color.White.copy(alpha = f * 0.95f))
        if (t < 2400) {
            val c = 1.3f * u
            val text = "CEKREK!"
            drawPixelText(text, cx - PixelFont.lineWidth(text.length, c) / 2, 8 * u, c, Pal.ink, Pal.yellow)
        }
    }
    // a little camera in the corner
    if (t >= 1700) {
        val bx = 76 * u; val by = 84 * u
        drawRect(Pal.outline, Offset(bx, by), Size(18 * u, 12 * u))
        drawRect(Color(0xFF5A6A8A), Offset(bx + u, by + u), Size(16 * u, 10 * u))
        drawRect(Pal.outline, Offset(bx + 6 * u, by + 3 * u), Size(6 * u, 6 * u))
        drawRect(Color(0xFF7FC8F8), Offset(bx + 7 * u, by + 4 * u), Size(4 * u, 4 * u))
        drawRect(Pal.outline, Offset(bx + 2 * u, by - 2 * u), Size(5 * u, 2 * u))
        if (t in 1900L..2100L) drawRect(Pal.yellow, Offset(bx + 13 * u, by - 3 * u), Size(4 * u, 3 * u))
    }

    // "BARU!" sticker on a first find
    if (isNew && t > 2500) {
        val c = 0.9f * u
        val text = "BARU!"
        val tw = PixelFont.lineWidth(text.length, c)
        rotate(10f, Offset(78 * u, 18 * u)) {
            drawRect(Pal.outline, Offset(78 * u - tw / 2 - 2.5f * u, 14 * u), Size(tw + 5 * u, 9 * u))
            drawRect(Color(0xFFE84A5F), Offset(78 * u - tw / 2 - 1.5f * u, 15 * u), Size(tw + 3 * u, 7 * u))
            drawPixelText(text, 78 * u - tw / 2, 16 * u, c, Color.White)
        }
    }
}
