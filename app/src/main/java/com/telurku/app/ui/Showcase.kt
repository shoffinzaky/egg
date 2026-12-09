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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.telurku.app.game.Facts
import com.telurku.app.game.Food
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import kotlin.math.cos
import kotlin.math.sin

private const val SHOW_LEN = 2600L

/**
 * A secret recipe is shown off like a food photo taken from above: the plate slides onto a gingham
 * table, the camera finds focus, flashes ("CEKREK!"), and the shot comes out as a polaroid with its name.
 */
@Composable
fun FoodShowcase(food: Food, isNew: Boolean, count: Int, onDone: () -> Unit) {
    var t by remember { mutableLongStateOf(0L) }
    var closed by remember { mutableStateOf(false) }
    var fact by remember { mutableStateOf(false) }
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
                PixelText("${food.label} masuk kulkas", size = 14, color = Color.White, center = true)
                Spacer(Modifier.height(8.dp))
                // tap for a fun fact about the dish (tapping elsewhere closes)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .pixelPanel()
                        .clickable { Sound.play(Sfx.TAP); fact = !fact }
                        .padding(8.dp)
                ) {
                    if (fact) PixelText(Facts.of(food), size = 13, color = Pal.ink)
                    else PixelText("Fakta unik? Ketuk di sini", size = 13, color = Pal.ink, center = true, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(6.dp))
                PixelText("Ketuk luar untuk lanjut", size = 11, color = Pal.grey, center = true)
            }
        }
    }
}

private fun DrawScope.drawShowcase(t: Long, food: Food, isNew: Boolean) {
    val u = size.width / 100f
    fun p(from: Long, to: Long) = ((t - from) / (to - from).toFloat()).coerceIn(0f, 1f)
    fun ease(x: Float) = 1f - (1f - x) * (1f - x)
    val cx = 50 * u

    if (t < 2100) {
        // the camera looks straight down at the table: the plate slides in, then the lens finds focus
        val slide = ease(p(400, 1000))
        val focus = ease(p(1100, 1500))
        val pop = if (t >= 1500) 1f + 0.15f * sin(p(1500, 1800) * Math.PI).toFloat() else 1f
        drawFlatLay(u, food, -45 * u + slide * 95 * u, (1f - focus) * 2.4f * u, pop, t, sparkle = t >= 1500)
        val fade = 1f - ease(p(0, 400))
        if (fade > 0f) drawRect(Color(0xFF15101F).copy(alpha = fade))
        if (t > 250) drawViewfinder(u, t, focus)
    } else {
        // the photo comes out: a polaroid of the same flat lay
        drawRect(Color(0xFF2B2140))
        for (k in 0 until 10) drawRect(Color(0xFF332852), Offset(k * 10 * u, 0f), Size(5 * u, size.height))
        val k = p(2100, 2400)
        rotate((t / 25f) % 360f, Offset(cx, 50 * u)) {
            for (i in 0 until 8) {
                rotate(i * 45f, Offset(cx, 50 * u)) {
                    drawRect(Pal.yellow.copy(alpha = 0.22f * k), Offset(cx - 2 * u, 50 * u - 48 * u), Size(4 * u, 48 * u))
                }
            }
        }
        val frame = ease(p(2100, 2500))
        val w = 62 * u * (0.7f + 0.3f * frame)
        val h = 74 * u * (0.7f + 0.3f * frame)
        val l = cx - w / 2
        val top = 50 * u - h / 2
        rotate(-4f * frame, Offset(cx, 50 * u)) {
            drawRect(Color(0x55000000), Offset(l + 1.5f * u, top + 1.5f * u), Size(w, h))
            drawRect(Color(0xFFFFFDF5), Offset(l, top), Size(w, h))
            val iw = w - 6 * u
            val ih = h * 0.74f
            clipRect(l + 3 * u, top + 3 * u, l + 3 * u + iw, top + 3 * u + ih) {
                translate(l + 3 * u, top + 3 * u + (ih - iw) / 2) {
                    scale(iw / size.width, iw / size.width, Offset.Zero) {
                        drawFlatLay(u, food, 50 * u, 0f, 1f, t, sparkle = false)
                    }
                }
            }
            // tape on top
            drawRect(Color(0x99FFB6C9), Offset(cx - 8 * u, top - 2 * u), Size(16 * u, 4 * u))
            if (frame >= 1f) {
                // small letters; long names go on two lines instead of being cut off
                val name = food.label.uppercase()
                var cell = 0.6f * u
                var lines = PixelFont.wrap(name, PixelFont.charsFit(iw, cell))
                if (lines.size > 2) {
                    cell = 0.45f * u
                    lines = PixelFont.wrap(name, PixelFont.charsFit(iw, cell)).take(2)
                }
                val blockH = PixelFont.height(lines.size, cell)
                var y = top + 3 * u + ih + (h - 3 * u - ih - blockH) / 2
                for (line in lines) {
                    val tw = PixelFont.lineWidth(line.length, cell)
                    drawPixelText(line, cx - tw / 2, y, cell, Pal.ink)
                    y += blockH / lines.size + cell
                }
            }
        }
    }

    // the shutter: a white flash and "CEKREK!"
    if (t in 1900L..2600L) {
        val f = 1f - p(1900, 2300)
        drawRect(Color.White.copy(alpha = f * 0.95f))
        if (t < 2400) {
            val c = 1.3f * u
            val text = "CEKREK!"
            drawPixelText(text, cx - PixelFont.lineWidth(text.length, c) / 2, 8 * u, c, Pal.ink, Pal.yellow)
        }
    }

    // "BARU!" sticker on a first find
    if (isNew && t > 2500) {
        val c = 0.9f * u
        val text = "BARU!"
        val tw = PixelFont.lineWidth(text.length, c)
        rotate(10f, Offset(80 * u, 12 * u)) {
            drawRect(Pal.outline, Offset(80 * u - tw / 2 - 2.5f * u, 8 * u), Size(tw + 5 * u, 9 * u))
            drawRect(Color(0xFFE84A5F), Offset(80 * u - tw / 2 - 1.5f * u, 9 * u), Size(tw + 3 * u, 7 * u))
            drawPixelText(text, 80 * u - tw / 2, 10 * u, c, Color.White)
        }
    }
}

/** A filled pixel circle: rows of [ps] high, so the edge looks stepped like pixel art. */
private fun DrawScope.disc(cx: Float, cy: Float, r: Float, color: Color, ps: Float) {
    val n = (r / ps).toInt()
    for (k in -n until n) {
        val y = (k + 0.5f) * ps
        val half = kotlin.math.round(kotlin.math.sqrt((r * r - y * y).coerceAtLeast(0f)) / ps) * ps
        if (half > 0f) drawRect(color, Offset(cx - half, cy + k * ps), Size(2 * half, ps + 0.5f))
    }
}

/**
 * The table seen from above in a 100 x 100 [u] box: gingham cloth, a napkin with a fork, a spoon,
 * and the plate with the dish at height [plateY]. [blur] > 0 draws the dish out of focus.
 */
private fun DrawScope.drawFlatLay(u: Float, food: Food, plateY: Float, blur: Float, pop: Float, t: Long, sparkle: Boolean) {
    val sq = 10 * u
    for (i in 0 until 10) for (j in 0 until 10) {
        val c = when {
            i % 2 == 0 && j % 2 == 0 -> Color(0xFFE36E7C)
            i % 2 == 0 || j % 2 == 0 -> Color(0xFFF4B3BA)
            else -> Color(0xFFFFF4EC)
        }
        drawRect(c, Offset(i * sq, j * sq), Size(sq + 0.5f, sq + 0.5f))
    }
    val cx = 50 * u
    val cy = plateY
    val ps = 1.5f * u
    val silver = Color(0xFFC9D2DF)
    val shine = Color(0xFFEFF3F8)

    // napkin under the fork
    drawRect(Color(0x33000000), Offset(cx - 45 * u, cy - 17 * u), Size(15 * u, 36 * u))
    drawRect(Pal.outline, Offset(cx - 46 * u, cy - 18 * u), Size(14 * u, 36 * u))
    drawRect(Color(0xFFBFE3F5), Offset(cx - 45 * u, cy - 17 * u), Size(12 * u, 34 * u))
    drawRect(Color(0xFF8FC9E6), Offset(cx - 45 * u, cy + 11 * u), Size(12 * u, 1.5f * u))
    drawRect(Color(0xFF8FC9E6), Offset(cx - 45 * u, cy + 14 * u), Size(12 * u, 1.5f * u))
    // fork
    drawRect(Pal.outline, Offset(cx - 40.6f * u, cy - 6 * u), Size(3.2f * u, 22 * u))
    drawRect(silver, Offset(cx - 40 * u, cy - 5.4f * u), Size(2 * u, 20.8f * u))
    drawRect(Pal.outline, Offset(cx - 43 * u, cy - 9 * u), Size(8 * u, 4 * u))
    drawRect(silver, Offset(cx - 42.4f * u, cy - 8.4f * u), Size(6.8f * u, 2.8f * u))
    for (k in 0 until 3) {
        drawRect(Pal.outline, Offset(cx - 43 * u + k * 3 * u, cy - 16 * u), Size(2 * u, 8 * u))
        drawRect(shine, Offset(cx - 42.5f * u + k * 3 * u, cy - 15.5f * u), Size(1 * u, 7 * u))
    }
    // spoon
    drawRect(Pal.outline, Offset(cx + 35.4f * u, cy - 8 * u), Size(3.2f * u, 24 * u))
    drawRect(silver, Offset(cx + 36 * u, cy - 7.4f * u), Size(2 * u, 22.8f * u))
    disc(cx + 37 * u, cy - 12 * u, 5.4f * u, Pal.outline, 1 * u)
    disc(cx + 37 * u, cy - 12 * u, 4.4f * u, silver, 1 * u)
    drawRect(shine, Offset(cx + 35 * u, cy - 15 * u), Size(1.5f * u, 3 * u))

    // the plate: shadow, rim, well
    disc(cx + 2 * u, cy + 2.5f * u, 28 * u, Color(0x33000000), ps)
    disc(cx, cy, 28 * u, Pal.outline, ps)
    disc(cx, cy, 26.6f * u, Color.White, ps)
    disc(cx, cy, 20.5f * u, Color(0xFFDDE3EE), ps)
    disc(cx, cy, 19 * u, Color(0xFFF8FAFD), ps)
    drawRect(Color.White, Offset(cx - 16 * u, cy - 22 * u), Size(6 * u, 1.5f * u))

    // the dish in the middle; blurred until the camera has focused
    val (art, pal) = Sprites.hi(food)
    val aw = art.maxOf { it.length }
    val cell = 27f * u * pop / maxOf(aw, art.size)   // finer pixels: the dish fills the plate well
    val left = cx - aw * cell / 2
    val topY = cy - art.size * cell / 2
    if (blur > 0.1f * u) {
        val ghost = pal.mapValues { it.value.copy(alpha = 0.35f) }
        for ((dx, dy) in listOf(blur to 0f, -blur to 0f, 0f to blur, 0f to -blur)) drawSprite(art, ghost, left + dx, topY + dy, cell)
        drawSprite(art, pal.mapValues { it.value.copy(alpha = 0.55f) }, left, topY, cell)
    } else {
        drawSprite(art, pal, left, topY, cell)
    }

    if (sparkle) {
        for (i in 0 until 10) {
            val a = i * Math.PI / 5 + t / 700.0
            val r = (31 + 3 * sin(t / 200.0 + i)).toFloat() * u
            if (((t / 120 + i) % 4) < 3) {
                val sx = cx + cos(a).toFloat() * r
                val sy = cy + sin(a).toFloat() * r
                drawRect(if (i % 2 == 0) Pal.yellow else Color.White, Offset(sx - 0.8f * u, sy - 0.8f * u), Size(1.6f * u, 1.6f * u))
                drawRect(Color.White.copy(alpha = 0.7f), Offset(sx - 2 * u, sy - 0.4f * u), Size(4 * u, 0.8f * u))
                drawRect(Color.White.copy(alpha = 0.7f), Offset(sx - 0.4f * u, sy - 2 * u), Size(0.8f * u, 4 * u))
            }
        }
    }
}

/** What the camera screen shows: corner brackets that close in, a focus box and a blinking label. */
private fun DrawScope.drawViewfinder(u: Float, t: Long, focus: Float) {
    val w = size.width
    val h = size.height
    val ins = 4 * u + 5 * u * focus
    val len = 10 * u
    val th = 1.3f * u
    fun bar(x: Float, y: Float, bw: Float, bh: Float, c: Color) {
        drawRect(Color(0x88000000), Offset(x + 0.5f * u, y + 0.5f * u), Size(bw, bh))
        drawRect(c, Offset(x, y), Size(bw, bh))
    }
    for ((x, y) in listOf(ins to ins, w - ins to ins, ins to h - ins, w - ins to h - ins)) {
        val sx = if (x < w / 2) 0f else -len
        val sy = if (y < h / 2) 0f else -len
        val ex = if (x < w / 2) 0f else -th
        val ey = if (y < h / 2) 0f else -th
        bar(x + sx, y + ey, len, th, Color.White)
        bar(x + ex, y + sy, th, len, Color.White)
    }
    // focus box in the centre: white while searching, green once sharp
    val sharp = focus >= 1f
    val fc = if (sharp) Color(0xFF6BCB77) else Color.White
    val b = (if (sharp) 20f else 26f - 6f * focus) * u
    val cx = w / 2
    val cy = h / 2
    val s = 4 * u
    for ((x, y) in listOf(cx - b to cy - b, cx + b to cy - b, cx - b to cy + b, cx + b to cy + b)) {
        val dx = if (x < cx) 0f else -s
        val dy = if (y < cy) 0f else -s
        bar(x + dx, y + (if (y < cy) 0f else -0.9f * u), s, 0.9f * u, fc)
        bar(x + (if (x < cx) 0f else -0.9f * u), y + dy, 0.9f * u, s, fc)
    }
    // label and record dot
    val cell = 0.8f * u
    val lx = ins + 2 * u
    val ly = ins + 3 * u
    if (!sharp) {
        if ((t / 250) % 2 == 0L) {
            drawRect(Color(0xFFE84A5F), Offset(lx, ly + 1.5f * u), Size(3 * u, 3 * u))
            drawPixelText("FOKUS...", lx + 5 * u, ly, cell, Color.White, Color(0x88000000))
        }
    } else {
        drawPixelText("SIAP!", lx, ly, cell, Color(0xFF6BCB77), Color(0x88000000))
    }
}
