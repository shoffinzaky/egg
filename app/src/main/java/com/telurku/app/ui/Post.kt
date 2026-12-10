package com.telurku.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.telurku.app.game.Engine
import com.telurku.app.game.Food
import com.telurku.app.game.Decor
import com.telurku.app.game.Game
import com.telurku.app.game.Meta
import com.telurku.app.game.Season
import com.telurku.app.game.Stage
import com.telurku.app.net.Friend
import com.telurku.app.net.Letter
import com.telurku.app.net.Social
import com.telurku.app.net.SocialStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ---------- stamps and postmarks ----------

/** A postage stamp: its picture, price, and how long the letter travels (minutes). */
internal data class StampKind(
    val key: String,
    val label: String,
    val price: Int,
    val minMinutes: Int,
    val maxMinutes: Int,
    val note: String,
    val bg: Color,
    val art: List<String>,
)

internal val STAMP_KINDS = listOf(
    StampKind(
        "TELUR", "Telur", 5, 240, 480, "4-8 jam", Color(0xFFB5DEFF),
        listOf(
            "...kk...",
            "..kwwk..",
            ".kwwywk.",
            ".kwwwwk.",
            ".kywwwk.",
            ".kwwwyk.",
            "nnkkkknn",
            ".nnnnnn.",
        ),
    ),
    StampKind(
        "BUNGA", "Bunga", 5, 240, 480, "4-8 jam", Color(0xFFFFF0B3),
        listOf(
            ".pp.pp..",
            "pppppp..",
            ".ppypp..",
            "pppppp..",
            ".pp.pp..",
            "...g..g.",
            "...g.gg.",
            "...gg...",
        ),
    ),
    StampKind(
        "GUNUNG", "Gunung", 10, 120, 240, "2-4 jam", Color(0xFFCDEBFF),
        listOf(
            "yy......",
            "yy..w...",
            "...wuw..",
            "..uuuuu.",
            ".uuuuuuu",
            "uuuuuuuu",
            "gggggggg",
            "gggggggg",
        ),
    ),
    StampKind(
        "KILAT", "Kilat", 20, 60, 60, "1 jam", Color(0xFFFFC98A),
        listOf(
            "...ww...",
            "..wwkw..",
            "..wwwwo.",
            "wwwwww..",
            ".wwwwwww",
            "..wwww..",
            "...r.r..",
            "........",
        ),
    ),
)

internal fun stampOf(key: String) = STAMP_KINDS.firstOrNull { it.key == key } ?: STAMP_KINDS[0]

internal val PAPER = Color(0xFFFFFBEF)
internal val PAPER_LINE = Color(0xFFCFE0F2)
private val INK_RED = Color(0xFFC0392B)
private val SOFT = Color(0xFF7A6A8A)

/** A stamp [w] wide (and 1.2 w tall) with a perforated edge, its picture and its price. */
internal fun DrawScope.drawStamp(kind: StampKind, left: Float, top: Float, w: Float) {
    val h = w * 1.2f
    val d = w / 12f
    drawRect(Pal.outline, Offset(left, top), Size(w, h))
    drawRect(PAPER, Offset(left + d * 0.5f, top + d * 0.5f), Size(w - d, h - d))
    var x = left + d
    while (x < left + w - d) {
        drawRect(Pal.outline, Offset(x, top + d * 0.5f), Size(d * 0.5f, d * 0.5f))
        drawRect(Pal.outline, Offset(x, top + h - d), Size(d * 0.5f, d * 0.5f))
        x += d
    }
    var y = top + d
    while (y < top + h - d) {
        drawRect(Pal.outline, Offset(left + d * 0.5f, y), Size(d * 0.5f, d * 0.5f))
        drawRect(Pal.outline, Offset(left + w - d, y), Size(d * 0.5f, d * 0.5f))
        y += d
    }
    val ix = left + d * 1.6f
    val iy = top + d * 1.6f
    val iw = w - d * 3.2f
    val ih = h - d * 3.2f - d * 2.4f
    drawRect(kind.bg, Offset(ix, iy), Size(iw, ih))
    val rows = kind.art
    val cols = rows.maxOf { it.length }
    val cell = minOf(iw / (cols + 1), ih / (rows.size + 1))
    val ax = ix + (iw - cols * cell) / 2
    val ay = iy + (ih - rows.size * cell) / 2
    rows.forEachIndexed { ry, row ->
        row.forEachIndexed { rx, ch ->
            val c = STICKER_PAL[ch] ?: return@forEachIndexed
            drawRect(c, Offset(ax + rx * cell, ay + ry * cell), Size(cell + 0.5f, cell + 0.5f))
        }
    }
    val tc = d * 0.28f
    drawPixelText("${kind.price}", ix, iy + ih + d * 0.35f, tc, Pal.outline)
}

/** A round post office cancel mark with wavy lines, like a real stamped letter. */
internal fun DrawScope.drawPostmark(cx: Float, cy: Float, r: Float, color: Color, text: String) {
    drawCircle(color, r, Offset(cx, cy), style = Stroke(r * 0.12f))
    drawCircle(color, r * 0.74f, Offset(cx, cy), style = Stroke(r * 0.06f))
    val cell = r * 0.1f
    drawPixelText("POS", cx - PixelFont.lineWidth(3, cell) / 2, cy - cell * 8f, cell, color)
    drawPixelText(text, cx - PixelFont.lineWidth(text.length, cell) / 2, cy - cell * 3f, cell, color)
    drawPixelText("EGG", cx - PixelFont.lineWidth(3, cell) / 2, cy + cell * 2.5f, cell, color)
    for (k in 0 until 3) {
        val base = cy - r * 0.45f + k * r * 0.45f
        var x = cx - r * 2.7f
        while (x < cx - r * 1.05f) {
            val dy = sin(x / (r * 0.22f)) * r * 0.1f
            drawRect(color, Offset(x, base + dy), Size(r * 0.11f, r * 0.09f))
            x += r * 0.09f
        }
    }
}

private fun dayText(time: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = time }
    return "${c.get(Calendar.DAY_OF_MONTH)}.${c.get(Calendar.MONTH) + 1}"
}

// ---------- envelope pieces ----------

private val ENV_BACK = Color(0xFFE8D2A8)
private val ENV_FRONT = Color(0xFFFFF1D6)
private val ENV_FLAP = Color(0xFFFFE7BC)

private fun DrawScope.envelopeBack(l: Float, t: Float, w: Float, h: Float) {
    val o = w * 0.02f
    drawRect(Pal.outline, Offset(l, t), Size(w, h))
    drawRect(ENV_BACK, Offset(l + o, t + o), Size(w - 2 * o, h - 2 * o))
}

private fun DrawScope.envelopeFront(l: Float, t: Float, w: Float, h: Float) {
    val o = w * 0.02f
    val p = Path().apply {
        moveTo(l, t + h * 0.28f)
        lineTo(l + w / 2, t + h * 0.62f)
        lineTo(l + w, t + h * 0.28f)
        lineTo(l + w, t + h)
        lineTo(l, t + h)
        close()
    }
    drawPath(p, ENV_FRONT)
    drawPath(p, Pal.outline, style = Stroke(o))
}

/** The flap: [k] = 1 closed (pointing down), -1 open (pointing up). */
private fun DrawScope.envelopeFlap(l: Float, t: Float, w: Float, h: Float, k: Float) {
    val o = w * 0.02f
    val p = Path().apply {
        moveTo(l, t)
        lineTo(l + w, t)
        lineTo(l + w / 2, t + h * 0.6f * k)
        close()
    }
    drawPath(p, if (k > 0) ENV_FLAP else ENV_BACK)
    drawPath(p, Pal.outline, style = Stroke(o))
}

/** A lined sheet with a few scribbles, used in the animations. */
private fun DrawScope.miniPaper(l: Float, t: Float, w: Float, h: Float) {
    val o = w * 0.025f
    drawRect(Pal.outline, Offset(l, t), Size(w, h))
    drawRect(PAPER, Offset(l + o, t + o), Size(w - 2 * o, h - 2 * o))
    var y = t + h * 0.14f
    var i = 0
    while (y < t + h - o * 3) {
        drawRect(PAPER_LINE, Offset(l + o * 2, y), Size(w - o * 4, o * 0.7f))
        val len = (0.35f + ((i * 37) % 50) / 100f) * (w - o * 8)
        drawRect(Color(0xFF9A8AAA), Offset(l + o * 4, y - o * 1.6f), Size(len, o * 0.9f))
        y += h * 0.12f
        i++
    }
}

/** A small closed envelope for lists: stamp in the corner, heart seal when it has arrived. */
private fun DrawScope.drawEnvelopeIcon(stamp: String, arrived: Boolean) {
    val w = size.width
    val h = size.height
    val o = w * 0.05f
    drawRect(Pal.outline, Offset.Zero, size)
    drawRect(ENV_FRONT, Offset(o, o), Size(w - 2 * o, h - 2 * o))
    val p = Path().apply {
        moveTo(o, o)
        lineTo(w / 2, h * 0.58f)
        lineTo(w - o, o)
    }
    drawPath(p, Pal.outline, style = Stroke(o * 0.8f))
    drawStamp(stampOf(stamp), w * 0.7f, h * 0.1f, w * 0.22f)
    if (arrived) {
        val hp = w * 0.045f
        drawHeart(w / 2 - 2.5f * hp, h * 0.5f, hp)
    }
}

// ---------- the front yard with the mailbox ----------

/** The first page of Halaman: the front of the house and a mailbox that wiggles when a letter is in. */
@Composable
fun FrontYard(g: Game, now: Long, onMailbox: () -> Unit) {
    val arrived = Social.inbox.count { it.arrived(now) }
    val coming = Social.inbox.count { !it.arrived(now) }
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(
            Modifier.clipToBounds()
                .fillMaxWidth()
                .aspectRatio(64f / 34f)
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val px = size.width / 64f
                        if (pos.x / px >= 42f) { Sound.play(Sfx.TAP); onMailbox() }
                    }
                }
        ) {
            drawFrontYard(g, now, size.width / 64f, arrived > 0)
        }
    }
    Spacer(Modifier.height(6.dp))
    PixelText(
        when {
            arrived > 0 -> "Ada $arrived surat baru di kotak surat!"
            coming > 0 -> "$coming surat sedang dalam perjalanan."
            else -> "Kotak surat kosong."
        },
        size = 13, color = if (arrived > 0) Pal.yellow else Pal.grey,
    )
    Spacer(Modifier.height(6.dp))
    PixelButton("Kotak Surat", Pal.orange, Modifier.fillMaxWidth(), badge = arrived > 0) {
        Sound.play(Sfx.TAP); onMailbox()
    }
}

internal fun DrawScope.drawFrontYard(g: Game, now: Long, px: Float, hasMail: Boolean, placed: Set<Decor> = g.placedDecor) {
    val s = px / 2f
    fun r(x: Number, y: Number, w: Number, h: Number, c: Color) =
        drawRect(c, Offset(x.toFloat() * s, y.toFloat() * s), Size(w.toFloat() * s + 0.4f, h.toFloat() * s + 0.4f))
    val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
    val night = Engine.isNight(hour)

    // sky
    val top = if (night) Color(0xFF0F1838) else Color(0xFF4A9BE8)
    val low = if (night) Color(0xFF2E3D78) else Color(0xFFCDEBFF)
    for (i in 0 until 10) r(0, i * 5, 128, 5.5f, androidx.compose.ui.graphics.lerp(top, low, i / 9f))
    if (night) {
        for (i in 0 until 14) if (((now / 400 + i) % 5).toInt() != 0) r((i * 37 + 5) % 128, (i * 7 + 2) % 26, 1, 1, Color.White)
        r(108, 6, 6, 6, Color(0xFFFFF3B0))
        r(110, 6, 4, 4, top)
    } else {
        r(108, 5, 8, 8, Color(0xFFFFE27A))
        r(109, 6, 6, 6, Color(0xFFFFF3B0))
        val drift = (now / 150) % 160
        for (i in 0 until 2) {
            val cx = ((drift + i * 80) % 160) - 30f
            val cy = 4f + i * 7
            r(cx + 4, cy, 10, 2, Color.White)
            r(cx, cy + 2, 18, 3, Color.White)
            r(cx + 1, cy + 5, 16, 1, Color(0xFFDCEBFA))
        }
    }

    // lawn
    val dry = Engine.seasonAt(now) == Season.KEMARAU
    r(0, 46, 128, 22, if (dry) Color(0xFFC4C27A) else Color(0xFF7CC67F))
    r(0, 46, 128, 1, if (dry) Color(0xFFDAD69A) else Color(0xFFA6DFA2))
    for (x in 0 until 128 step 9) r(x + (x % 4), 60 + (x % 5), 1, 2, if (dry) Color(0xFFA8A060) else Color(0xFF5FAF63))

    // house: a themed one if placed, else the cosy default
    if (!drawThemedHouse(placed, px, now, night)) {
        // house
        r(14, 22, 54, 26, Pal.outline)
        r(15, 23, 52, 25, Color(0xFFFFE9C7))
        for (y in 26 until 48 step 4) r(15, y, 52, 0.6f, Color(0xFFF3D7AE))
        // roof (stepped)
        for (k in 0 until 8) {
            val w = 62 - k * 7
            r(41 - w / 2f, 21 - k * 2, w, 2.2f, if (k % 2 == 0) Color(0xFFE84A5F) else Color(0xFFD13E52))
        }
        r(10, 21, 62, 1, Pal.outline)
        r(52, 6, 6, 10, Pal.outline)
        r(53, 7, 4, 9, Color(0xFFB0603C))
        // door with a heart window and knob
        r(35, 31, 12, 17, Pal.outline)
        r(36, 32, 10, 16, Color(0xFF8B5E3C))
        r(37, 33, 8, 1, Color(0xFFA9774E))
        r(44, 40, 1, 1, Color(0xFFFFD23F))
        drawHeart(38.5f * s, 35f * s, s)
        // windows (lit at night) with curtains
        for (wx in listOf(19, 52)) {
            r(wx, 28, 11, 9, Pal.outline)
            r(wx + 1, 29, 9, 7, if (night) Color(0xFFFFE27A) else Color(0xFF9ED3F7))
            r(wx + 1, 29, 2, 7, Color(0xFFFF8FA3))
            r(wx + 8, 29, 2, 7, Color(0xFFFF8FA3))
            r(wx + 5, 29, 1, 7, Pal.outline)
            r(wx - 1, 37, 13, 1.5f, Color(0xFF8B5E3C))
            // flower box
            for (f in 0 until 4) r(wx + 1 + f * 2.6f, 35.5f, 1.4f, 1.4f, if (f % 2 == 0) Color(0xFFE84A5F) else Color(0xFFFFD23F))
        }
    }
    // bushes
    for (bx in listOf(10, 62)) {
        r(bx, 42, 10, 6, Color(0xFF3E9A52))
        r(bx + 1, 41, 8, 2, Color(0xFF5FB46D))
        r(bx + 3, 43, 1, 1, Color(0xFFFF8FA3))
        r(bx + 7, 44, 1, 1, Color(0xFFFFD23F))
    }
    // path of stones
    for (k in 0 until 5) {
        val w = 10 + k * 2
        r(41 - w / 2f, 49 + k * 4, w, 2.5f, Color(0xFFD9CFC0))
        r(41 - w / 2f, 51 + k * 4, w, 0.6f, Color(0xFFB9AE9E))
    }
    // fence
    for (x in 0 until 128 step 5) {
        if (x in 30..50) continue
        r(x, 52, 3, 9, Pal.outline)
        r(x + 0.5f, 52.5f, 2, 8, Color.White)
    }
    r(0, 55, 30, 1.2f, Color(0xFFE4DCEB))
    r(52, 55, 76, 1.2f, Color(0xFFE4DCEB))

    drawYardDecor(placed, now, night)

    // the pet, outside when at home and awake
    if (g.exploring == null && !g.asleep) {
        val pp = s * 1.15f
        val bob = if ((now / 500) % 2 == 0L) 0f else 0.5f
        drawPet(g, 70 * s, 50 * s - 16 * pp - bob * s, pp, eyesClosed = (now / 2600) % 9 == 0L)
    }

    // mailbox on a post: wiggles with the flag up while a letter waits
    val t = now % 1800
    val wig = if (hasMail && t < 700) (sin(t / 45.0) * 1.3).toFloat() else 0f
    r(101, 40, 3, 21, Color(0xFF6B4A2E))
    r(101, 40, 1, 21, Color(0xFF8B5E3C))
    val mx = 90 + wig
    r(mx + 2, 27, 20, 2, Pal.outline)
    r(mx, 29, 24, 13, Pal.outline)
    r(mx + 3, 28, 18, 1, Color(0xFFE84A5F))
    r(mx + 1, 30, 22, 11, Color(0xFFE84A5F))
    r(mx + 1, 30, 22, 2, Color(0xFFFF7B8A))
    r(mx + 1, 39, 22, 2, Color(0xFFC23A4E))
    r(mx + 1, 30, 1.5f, 11, Color(0xFFC23A4E))
    if (hasMail) {
        // a letter peeking out
        r(mx - 3, 33, 6, 5, Pal.outline)
        r(mx - 2.5f, 33.5f, 5, 4, PAPER)
        r(mx - 2, 34, 1, 1, Color(0xFFE84A5F))
        // flag up
        r(mx + 24, 22, 1.5f, 12, Pal.outline)
        r(mx + 25.5f, 22, 6, 4, Color(0xFFFFD23F))
        // bubble
        val b = if ((now / 300) % 2 == 0L) 0f else 1f
        r(95, 12 + b, 10, 10, Pal.outline)
        r(96, 13 + b, 8, 8, Color.White)
        r(99, 22 + b, 2, 2, Pal.outline)
        drawPixelText("!", 98.4f * s, 14.3f * s + b * s, s * 0.85f, Color(0xFFE84A5F))
    } else {
        r(mx + 24, 33, 6, 1.5f, Pal.outline)
        r(mx + 29, 31.5f, 4, 3, Color(0xFFFFD23F))
    }
}

/** Yard decorations bought at the supermarket, drawn with the same half-size pixels as the yard. */
private fun DrawScope.drawYardDecor(placed: Set<Decor>, now: Long, night: Boolean) {
    val s = size.width / 128f
    fun r(x: Number, y: Number, w: Number, h: Number, c: Color) =
        drawRect(c, Offset(x.toFloat() * s, y.toFloat() * s), Size(w.toFloat() * s + 0.4f, h.toFloat() * s + 0.4f))
    if (Decor.RUMAH_BURUNG in placed) {
        r(6, 32, 1.5f, 15, Color(0xFF6B4A2E))
        r(2, 24, 10, 9, Pal.outline)
        r(3, 25, 8, 7, Color(0xFFFFD27A))
        for (k in 0 until 4) r(1 + k, 23 - k, 12 - k * 2, 1, Color(0xFFE84A5F))
        r(5.5f, 27, 3, 3, Pal.outline)
        // a little bird hops on the roof now and then
        val hop = if ((now / 400) % 5 == 0L) 1f else 0f
        r(8, 17 - hop, 3, 2, Color(0xFF7FC8F8))
        r(10.5f, 17.5f - hop, 1, 0.8f, Color(0xFFF7A34B))
        r(9.5f, 17.2f - hop, 0.5f, 0.5f, Pal.outline)
    }
    if (Decor.LAMPU_TAMAN in placed) {
        for (lx in listOf(26f, 54f)) {
            if (night) r(lx - 3, 38, 7, 7, Color(0x44FFE27A))
            r(lx, 43, 1.2f, 13, Pal.outline)
            r(lx - 1.5f, 40, 4.2f, 4, Pal.outline)
            r(lx - 1, 40.5f, 3.2f, 3, if (night) Color(0xFFFFE27A) else Color(0xFFFFF6E0))
            r(lx - 2, 39.4f, 5.2f, 1, Pal.outline)
        }
    }
    if (Decor.BANGKU_TAMAN in placed) {
        r(4, 61, 20, 1.6f, Color(0xFF8B5E3C))
        r(4, 58, 20, 1.4f, Color(0xFFB0703C))
        r(4, 59.6f, 20, 0.6f, Pal.outline)
        r(5, 62.6f, 1.4f, 4, Pal.outline)
        r(21.6f, 62.6f, 1.4f, 4, Pal.outline)
    }
    if (Decor.KOLAM_IKAN in placed) {
        r(57, 61, 24, 6.5f, Color(0xFF9A8FA8))
        r(58, 62, 22, 4.5f, Color(0xFF4A9BE8))
        r(59, 62.4f, 8, 0.8f, Color(0xFF9FD8FF))
        val fx = 60 + ((now / 120) % 16).toFloat()
        r(fx, 64, 2.5f, 1.2f, Color(0xFFF7A34B))
        r(fx - 0.8f, 64.2f, 0.8f, 0.8f, Color(0xFFF7A34B))
        r(76 - ((now / 170) % 14).toFloat(), 63, 2, 1, Color.White)
    }
    if (Decor.AIR_MANCUR in placed) {
        r(84, 63, 16, 4, Pal.outline)
        r(85, 63.6f, 14, 2.8f, Color(0xFFDDE3EE))
        r(86, 63.8f, 12, 1, Color(0xFF7FC8F8))
        r(91, 57, 2, 6, Color(0xFFC9D2DF))
        r(89, 57, 6, 1, Color(0xFFC9D2DF))
        for (k in 0 until 6) {
            val ph = ((now / 80 + k * 3) % 12) / 12f
            val dir = if (k % 2 == 0) -1 else 1
            r(92 + dir * ph * 6, 55 - 6 * ph + 9 * ph * ph, 0.8f, 0.8f, Color(0xFF9FD8FF))
        }
    }
    if (Decor.BUNGA_MATAHARI in placed) {
        for (k in 0 until 3) {
            val bx = 110 + k * 6f
            val sway = (sin(now / 700.0 + k) * 0.6).toFloat()
            val top = 50f + (k % 2) * 3
            r(bx + 1, top + 3, 1, 68 - top - 3, Color(0xFF3E9A52))
            r(bx + 2, top + 8, 2, 1, Color(0xFF5FB46D))
            r(bx - 1 + sway, top - 1, 5, 5, Color(0xFFFFD23F))
            r(bx + 0.5f + sway, top + 0.5f, 2, 2, Color(0xFF8B5E3C))
        }
    }
    if (Decor.KINCIR in placed) {
        val cx = 121f
        val cy = 38f
        r(cx - 0.4f, cy, 1, 16, Color(0xFFE4DCEB))
        val step = ((now / 110) % 4).toInt()
        val blades = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF7FC8F8), Color(0xFF6BCB77))
        for (b in 0 until 4) {
            val k = (b + step) % 4
            val (dx, dy) = listOf(0 to -1, 1 to 0, 0 to 1, -1 to 0)[k]
            r(cx - 1 + dx * 2, cy - 1 + dy * 2, 2, 2, blades[b])
        }
        r(cx - 0.5f, cy - 0.5f, 1, 1, Pal.outline)
    }
}

// ---------- the mailbox screen ----------

/** Mailbox: letters that came (and are on their way), and the history of opened and sent letters. */
@Composable
fun MailboxScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var opening by remember { mutableStateOf<Letter?>(null) }
    var reading by remember { mutableStateOf<Letter?>(null) }
    var readingSent by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        Social.start(ctx, g)
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }
    fun back() {
        val op = opening
        when {
            op != null -> { reading = op; readingSent = false; opening = null }
            reading != null -> reading = null
            else -> onBack()
        }
    }
    BackHandler { back() }
    Column(Modifier.fillMaxSize()) {
        val rdNow = reading
        if (opening == null && rdNow != null) {
            // reading: the letter sits in the middle of the screen
            Box(Modifier.weight(1f).fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                Column(Modifier.widthIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    LetterView(g, rdNow, readingSent)
                }
            }
            BackBar { back() }
            return@Column
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            val op = opening
            val rd = reading
            when {
                op != null -> OpeningLetter(op) {
                    reading = op
                    readingSent = false
                    opening = null
                }
                rd != null -> LetterView(g, rd, readingSent)
                else -> {
                    PixelText("KOTAK SURAT", size = 22, color = Pal.yellow)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val arrived = Social.inbox.count { it.arrived(now) }
                        PixelButton("Masuk", if (tab == 0) Pal.yellow else Pal.grey, Modifier.weight(1f), badge = arrived > 0 && tab != 0) { tab = 0 }
                        PixelButton("Riwayat", if (tab == 1) Pal.yellow else Pal.grey, Modifier.weight(1f)) { tab = 1 }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (tab == 0) {
                        if (Social.status != Social.Status.ONLINE) {
                            PixelText("Menyambung ke internet...", size = 12, color = Pal.grey)
                        }
                        val incoming = Social.inbox.toList()
                        if (incoming.isEmpty()) PixelText("Belum ada surat baru.", size = 13, color = Pal.grey)
                        for (m in incoming) {
                            val here = m.arrived(now)
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                    .pixelPanel(if (here) Color(0xFFFFF0B3) else Pal.panel).padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Canvas(Modifier.width(52.dp).height(36.dp)) { drawEnvelopeIcon(m.stamp, here) }
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    PixelText("Dari ${m.fromName.ifEmpty { "teman" }}", size = 15)
                                    PixelText(
                                        if (here) "Sudah sampai!" else "Tiba ${Engine.clock((m.arriveAt - now) / 1000)}",
                                        size = 11, color = SOFT,
                                    )
                                }
                                if (here) PixelButton("Buka", Pal.yellow) {
                                    val l = openMail(g, m)
                                    SocialStore.save(ctx)
                                    onChange()
                                    opening = l
                                }
                            }
                        }
                    } else {
                        val all = SocialStore.received.map { it to false } + SocialStore.sent.map { it to true }
                        if (all.isEmpty()) PixelText("Belum ada surat.", size = 13, color = Pal.grey)
                        for ((l, sent) in all.sortedByDescending { it.first.sentAt }) {
                            val travelling = sent && l.arriveAt > now
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Canvas(Modifier.width(44.dp).height(30.dp)) { drawEnvelopeIcon(l.stamp, false) }
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    PixelText(if (sent) "Untuk ${l.other}" else "Dari ${l.other}", size = 14)
                                    PixelText(
                                        if (travelling) "Dalam perjalanan · ${Engine.clock((l.arriveAt - now) / 1000)}"
                                        else SimpleDateFormat("d MMM, HH:mm", Locale("id")).format(Date(l.sentAt)),
                                        size = 11, color = SOFT,
                                    )
                                }
                                PixelButton("Baca", Pal.mint) {
                                    Sound.play(Sfx.TAP)
                                    reading = l
                                    readingSent = sent
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        BackBar { back() }
    }
}

/** The envelope shakes, the seal pops, the flap opens, the letter slides out (and gifts spill). */
@Composable
private fun OpeningLetter(l: Letter, onDone: () -> Unit) {
    var t by remember { mutableLongStateOf(0L) }
    var done by remember { mutableStateOf(false) }
    fun finish() {
        if (!done) { done = true; onDone() }
    }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        var step = 0
        while (t < 2700) {
            t = withFrameMillis { it } - start
            if (step == 0 && t > 700) { Sound.play(Sfx.TAP); step = 1 }
            if (step == 1 && t > 1900) { Sound.play(if (l.gift.isNotEmpty()) Sfx.COIN else Sfx.ACHIEVE); step = 2 }
        }
        finish()
    }
    PixelText("Dari ${l.other}", size = 18, color = Pal.yellow)
    Spacer(Modifier.height(6.dp))
    Canvas(
        Modifier.clipToBounds()
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(Unit) { detectTapGestures { finish() } }
    ) {
        drawOpening(t, l)
    }
}

private fun DrawScope.drawOpening(t: Long, l: Letter) {
    val u = size.width / 100f
    drawRect(Color(0xFF2B2240))
    for (i in 0 until 10) {
        val on = ((t / 200 + i) % 4).toInt() != 0
        if (on) drawRect(Color(0x55FFFFFF), Offset(((i * 31) % 97) * u, ((i * 17) % 40) * u), Size(u, u))
    }
    val el = 15 * u
    val ew = 70 * u
    val eh = 46 * u
    val et = 48 * u
    val shake = if (t < 700) (sin(t / 35.0) * 4.0 * (1 - t / 700.0)).toFloat() else 0f
    val flapK = when {
        t < 700 -> 1f
        t < 1100 -> 1f - 2f * (t - 700) / 400f
        else -> -1f
    }
    val x = ((t - 1100) / 800f).coerceIn(0f, 1f)
    val rise = 1 - (1 - x) * (1 - x)
    val paperTop = et + eh * 0.15f - rise * 46 * u
    rotate(shake, Offset(50 * u, et + eh / 2)) {
        envelopeBack(el, et, ew, eh)
        if (flapK < 0) envelopeFlap(el, et, ew, eh, flapK)
        clipRect(0f, 0f, size.width, et + eh) {
            miniPaper(el + ew * 0.1f, paperTop, ew * 0.8f, eh * 1.05f)
        }
        envelopeFront(el, et, ew, eh)
        if (flapK >= 0) envelopeFlap(el, et, ew, eh, flapK)
        drawStamp(stampOf(l.stamp), el + ew - 18 * u, et + eh - 22 * u, 13 * u)
        drawPostmark(el + ew - 22 * u, et + eh - 13 * u, 6 * u, INK_RED.copy(alpha = 0.75f), dayText(l.sentAt))
        // the heart seal: sits on the flap, then pops off
        if (t < 1100) {
            val pop = ((t - 700) / 400f).coerceIn(0f, 1f)
            val hp = 2f * u * (1 + pop)
            drawHeart(50 * u - 2.5f * hp, et + eh * 0.6f - 3 * u - pop * 30 * u - 2.5f * hp, hp)
        }
    }
    // gifts or sparkles spill out
    if (t > 1900) {
        val q = ((t - 1900) / 700f).coerceIn(0f, 1f)
        val coin = l.gift.isNotEmpty()
        for (i in 0 until 7) {
            val a = Math.PI * (0.15 + 0.7 * i / 6.0)
            val cx = 50 * u + (cos(a) * q * 40 * u).toFloat()
            val cy = et - (sin(a) * q * 34 * u).toFloat() + q * q * 20 * u
            if (coin) {
                drawCircle(Pal.outline, 2.6f * u, Offset(cx, cy))
                drawCircle(Color(0xFFFFD23F), 1.9f * u, Offset(cx, cy))
                drawRect(Color(0xFFFFF3B0), Offset(cx - 0.8f * u, cy - 1.2f * u), Size(0.8f * u, 0.8f * u))
            } else {
                drawRect(Color(0xFFFFE27A), Offset(cx - 1.5f * u, cy - 0.4f * u), Size(3 * u, 0.8f * u))
                drawRect(Color(0xFFFFE27A), Offset(cx - 0.4f * u, cy - 1.5f * u), Size(0.8f * u, 3 * u))
            }
        }
    }
}

/** Ruled lines under text with a line height of [lineSp]. */
internal fun Modifier.ruled(lineSp: Int = 23): Modifier = this.drawBehind {
    val lh = lineSp.sp.toPx()
    var y = lh - 3.dp.toPx()
    while (y < size.height) {
        drawRect(PAPER_LINE, Offset(0f, y), Size(size.width, 1.5f.dp.toPx()))
        y += lh
    }
}

/** A sheet of letter paper: shadow, red margin line and a fold in the middle. */
@Composable
private fun PaperSheet(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Box(Modifier.matchParentSize().padding(start = 6.dp, top = 6.dp).background(Color(0x66000000)))
        Column(
            Modifier
                .padding(end = 6.dp, bottom = 6.dp)
                .fillMaxWidth()
                .border(3.dp, Pal.outline)
                .background(PAPER)
                .drawBehind {
                    val m = 20.dp.toPx()
                    drawRect(Color(0xFFF2A7A7), Offset(m, 0f), Size(1.5f.dp.toPx(), size.height))
                    val mid = size.height / 2
                    drawRect(Color(0x14000000), Offset(0f, mid), Size(size.width, 2.dp.toPx()))
                    drawRect(Color(0x66FFFFFF), Offset(0f, mid + 2.dp.toPx()), Size(size.width, 1.dp.toPx()))
                }
                .padding(start = 28.dp, end = 12.dp, top = 10.dp, bottom = 12.dp)
        ) {
            content()
        }
    }
}

/** Reading a letter: like a real one, with the stamp, postmark, sticker and a signature. */
@Composable
private fun LetterView(g: Game, l: Letter, sent: Boolean) {
    val to = if (sent) l.other else g.name
    val from = if (sent) g.name else l.other
    val date = SimpleDateFormat("d MMMM yyyy", Locale("id")).format(Date(l.sentAt))
    val kind = stampOf(l.stamp)
    val friendPet = if (sent) null else Social.friends.firstOrNull { it.profile?.code == l.otherCode }?.profile
    PaperSheet {
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                PixelText(date, size = 11, color = SOFT)
                Spacer(Modifier.height(10.dp))
                PixelText("Untuk $to,", size = 16)
            }
            Canvas(Modifier.width(72.dp).height(58.dp)) {
                val w = 38.dp.toPx()
                drawStamp(kind, size.width - w, 0f, w)
                drawPostmark(size.width - w - 4.dp.toPx(), 34.dp.toPx(), 14.dp.toPx(), INK_RED.copy(alpha = 0.7f), dayText(l.sentAt))
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().heightIn(min = 115.dp).ruled()) {
            if (l.text.isNotEmpty()) PixelText(l.text, size = 15)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            if (l.sticker.isNotEmpty()) {
                Canvas(Modifier.size(70.dp)) { rotate(-8f) { drawSticker(l.sticker) } }
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                PixelText("Salam sayang,", size = 12, color = SOFT)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelText(from, size = 16)
                    Canvas(Modifier.padding(start = 4.dp).size(34.dp)) {
                        val px = size.width / 17f
                        if (sent) drawPet(g, 0f, 0f, px, eyesClosed = false)
                        else if (friendPet != null) drawProfilePet(friendPet, 0f, 0f, px)
                    }
                }
            }
        }
        giftLabel(l.gift)?.let {
            Spacer(Modifier.height(6.dp))
            PixelText("Hadiah: $it", size = 13, color = Color(0xFF3E9A52))
        }
    }
}

// ---------- the post office in town ----------

/** Kantor Pos tab in Kota: write letters, see the stamps and letters on their way. */
@Composable
fun PostOfficePanel(g: Game, now: Long, onWrite: () -> Unit) {
    val travelling = SocialStore.sent.filter { it.arriveAt > now }
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 30f)) {
            drawPostOffice(g, now, size.width / 64f, travelling.isNotEmpty())
        }
    }
    Spacer(Modifier.height(6.dp))
    val left = SocialStore.lettersLeftToday()
    val hasFriends = Social.friends.isNotEmpty()
    PixelButton("Tulis Surat", Pal.orange, Modifier.fillMaxWidth(), enabled = hasFriends && left > 0) {
        Sound.play(Sfx.TAP); onWrite()
    }
    Spacer(Modifier.height(4.dp))
    PixelText(
        when {
            !hasFriends -> "Belum ada teman. Tambah lewat menu Teman."
            left == 0 -> "Jatah surat hari ini habis."
            else -> "Sisa surat hari ini: $left"
        },
        size = 12, color = Pal.grey,
    )
    Spacer(Modifier.height(8.dp))
    PixelText("Perangko", size = 16, color = Pal.yellow)
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (k in STAMP_KINDS) {
            Column(Modifier.weight(1f).pixelPanel().padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.fillMaxWidth().aspectRatio(1f / 1.2f)) { drawStamp(k, 0f, 0f, size.width) }
                PixelText(k.label, size = 12)
                PixelText(k.note, size = 10, color = SOFT)
            }
        }
    }
    if (travelling.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        PixelText("Dalam perjalanan", size = 16, color = Pal.yellow)
        for (l in travelling) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.width(44.dp).height(30.dp)) { drawEnvelopeIcon(l.stamp, false) }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    PixelText("Untuk ${l.other}", size = 14)
                    PixelText("Tiba ${Engine.clock((l.arriveAt - now) / 1000)}", size = 11, color = SOFT)
                }
            }
        }
    }
}

private fun DrawScope.drawPostOffice(g: Game, now: Long, px: Float, flying: Boolean) {
    drawTownBack(now, px, 22f)
    val s = px / 2f
    fun r(x: Number, y: Number, w: Number, h: Number, c: Color) =
        drawRect(c, Offset(x.toFloat() * s, y.toFloat() * s), Size(w.toFloat() * s + 0.4f, h.toFloat() * s + 0.4f))
    // sidewalk
    r(0, 44, 128, 16, Color(0xFFD9C3A0))
    r(0, 44, 128, 1, Color(0xFFE4DFEB))
    for (x in 0 until 128 step 12) r(x + 3, 52, 6, 0.8f, Color(0xFFC4AC86))

    // building
    r(30, 10, 68, 35, Pal.outline)
    r(31, 15, 66, 29, Color(0xFFFFE9C7))
    for (y in 18 until 44 step 4) r(31, y, 66, 0.6f, Color(0xFFF3D7AE))
    r(28, 9, 72, 6, Pal.outline)
    r(29, 10, 70, 4, Color(0xFFF7A34B))
    r(29, 10, 70, 1, Color(0xFFFFC98A))
    // sign
    r(40, 16, 48, 8, Pal.outline)
    r(41, 17, 46, 6, Color.White)
    val cell = s * 0.55f
    drawPixelText("KANTOR POS", 64 * s - PixelFont.lineWidth(10, cell) / 2, 17.9f * s, cell, Color(0xFFE84A5F))
    // door
    r(35, 28, 11, 17, Pal.outline)
    r(36, 29, 9, 16, Color(0xFF8B5E3C))
    r(37, 30, 7, 6, Color(0xFF9ED3F7))
    r(43, 37, 1, 1, Color(0xFFFFD23F))
    // counter window with the clerk
    r(52, 27, 24, 14, Pal.outline)
    r(53, 28, 22, 12, Color(0xFFBFE3FA))
    val nod = if ((now / 900) % 2 == 0L) 0f else 0.5f
    r(61, 31 + nod, 6, 6, Pal.outline)
    r(62, 32 + nod, 4, 4, Color(0xFFFFD7B5))
    r(61, 30 + nod, 6, 2, Color(0xFF3A6FB0))
    r(60, 31.5f + nod, 8, 1, Color(0xFF2A4F80))
    r(63, 34 + nod, 0.8f, 0.8f, Pal.outline)
    r(64.6f, 34 + nod, 0.8f, 0.8f, Pal.outline)
    r(59, 37, 10, 3, Color(0xFF3A6FB0))
    r(51, 40, 26, 2, Color(0xFF8B5E3C))
    // side window
    r(82, 28, 11, 9, Pal.outline)
    r(83, 29, 9, 7, Color(0xFF9ED3F7))
    r(87, 29, 1, 7, Pal.outline)

    // the orange post box
    r(104, 26, 14, 2, Pal.outline)
    r(103, 28, 16, 16, Pal.outline)
    r(105, 27, 12, 1, Color(0xFFF7A34B))
    r(104, 29, 14, 14, Color(0xFFF7A34B))
    r(104, 29, 14, 2, Color(0xFFFFC98A))
    r(106, 32, 10, 1.4f, Pal.outline)
    val pc = s * 0.4f
    drawPixelText("POS", 111 * s - PixelFont.lineWidth(3, pc) / 2, 35 * s, pc, Color.White)
    r(105, 44, 2, 2, Pal.outline)
    r(115, 44, 2, 2, Pal.outline)

    // the pet, come to send letters
    if (g.exploring == null) {
        val pp = s * 1.1f
        drawPet(g, 10 * s, 45 * s - 16 * pp, pp, eyesClosed = (now / 2600) % 9 == 0L)
    }

    // a pigeon carrying letters on their way
    if (flying) {
        val tt = (now % 7000) / 7000f
        val x = -10 + tt * 150
        val y = 6 + 3 * sin(now / 300.0).toFloat()
        val flap = ((now / 160) % 2).toInt()
        r(x, y, 6, 3, Color(0xFFDDE3EE))
        r(x + 5, y - 1, 2, 2, Color(0xFFDDE3EE))
        r(x + 6.5f, y - 0.5f, 1, 0.6f, Color(0xFFF7A34B))
        r(x + 1, y - 2 + flap * 3, 3, 2, Color(0xFFB8C2D6))
        r(x - 1, y + 3, 3, 2, Pal.outline)
        r(x - 0.5f, y + 3.4f, 2, 1.2f, PAPER)
    }
}

// ---------- writing and sending a letter ----------

private enum class WStep { PICK, PAPER, STAMP, SENDING }

/** At the post office: pick a friend, write on letter paper, pick a stamp, then watch it get posted. */
@Composable
fun WriteLetterScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(WStep.PICK) }
    var to by remember { mutableStateOf<Friend?>(null) }
    var text by remember { mutableStateOf("") }
    var sticker by remember { mutableStateOf("") }
    var gift by remember { mutableStateOf("") }
    var stamp by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        Social.start(ctx, g)
        Social.refreshProfiles()
    }
    fun back() {
        when (step) {
            WStep.PICK -> onBack()
            WStep.PAPER -> step = WStep.PICK
            WStep.STAMP -> step = WStep.PAPER
            WStep.SENDING -> Unit
        }
    }
    BackHandler { back() }
    val name = to?.profile?.name?.ifEmpty { null } ?: "teman"

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            when (step) {
                WStep.PICK -> {
                    PixelText("KANTOR POS", size = 22, color = Pal.yellow)
                    PixelText("Kirim surat untuk siapa?", size = 14, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    if (Social.friends.isEmpty()) PixelText("Belum ada teman.", size = 13, color = Pal.grey)
                    for (f in Social.friends.toList()) {
                        val p = f.profile
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(50.dp).pixelBorder()) {
                                Canvas(Modifier.clipToBounds().fillMaxSize().background(Color(0xFFCDEBFF))) {
                                    if (p != null) drawProfilePet(p, size.width * 0.1f, size.width * 0.1f, size.width / 20f)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                PixelText(p?.name?.ifEmpty { "?" } ?: "Memuat...", size = 15)
                                if (p != null) PixelText(petLine(p), size = 11, color = SOFT)
                            }
                            PixelButton("Pilih", Pal.yellow, enabled = p != null) {
                                Sound.play(Sfx.TAP)
                                to = f
                                step = WStep.PAPER
                            }
                        }
                    }
                }

                WStep.PAPER -> {
                    PixelText("TULIS SURAT", size = 22, color = Pal.yellow)
                    Spacer(Modifier.height(6.dp))
                    PaperSheet {
                        PixelText("Untuk $name,", size = 16)
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.fillMaxWidth().heightIn(min = 140.dp).ruled()) {
                            BasicTextField(
                                value = text,
                                onValueChange = { text = it.take(Social.TEXT_MAX) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp, lineHeight = 23.sp, color = Pal.ink,
                                ),
                                decorationBox = { field ->
                                    Box {
                                        if (text.isEmpty()) PixelText("Tulis di sini...", size = 15, color = Color(0xFFA99FB6))
                                        field()
                                    }
                                },
                            )
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                            if (sticker.isNotEmpty()) {
                                Canvas(Modifier.size(60.dp)) { rotate(-8f) { drawSticker(sticker) } }
                            }
                            Spacer(Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                PixelText("${text.length}/${Social.TEXT_MAX}", size = 10, color = Color(0xFFA99FB6))
                                PixelText("Salam sayang,", size = 12, color = SOFT)
                                PixelText(g.name, size = 16)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PixelText("Tempel stiker", size = 16, color = Pal.yellow)
                    for (row in STICKERS.chunked(4)) {
                        Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for ((key, _) in row) {
                                val on = sticker == key
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .border(3.dp, if (on) Pal.yellow else Pal.outline)
                                        .background(if (on) Color(0xFFFFF0B3) else Pal.panel)
                                        .clickable { Sound.play(Sfx.TAP); sticker = if (on) "" else key }
                                ) {
                                    Canvas(Modifier.clipToBounds().fillMaxSize()) { drawSticker(key) }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PixelButton(
                        "Lanjut", Pal.orange, Modifier.fillMaxWidth(),
                        enabled = text.isNotBlank() || sticker.isNotEmpty(),
                    ) { Sound.play(Sfx.TAP); step = WStep.STAMP }
                }

                WStep.STAMP -> {
                    PixelText("PILIH PERANGKO", size = 22, color = Pal.yellow)
                    Spacer(Modifier.height(6.dp))
                    for (row in STAMP_KINDS.withIndex().chunked(2)) {
                        Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for ((i, k) in row) {
                                val on = stamp == i
                                Row(
                                    Modifier
                                        .weight(1f)
                                        .border(3.dp, if (on) Pal.yellow else Pal.outline)
                                        .background(if (on) Color(0xFFFFF0B3) else Pal.panel)
                                        .clickable { Sound.play(Sfx.TAP); stamp = i }
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Canvas(Modifier.width(44.dp).height(53.dp)) { drawStamp(k, 0f, 0f, size.width) }
                                    Spacer(Modifier.width(6.dp))
                                    Column {
                                        PixelText(k.label, size = 14)
                                        PixelText("${k.price} koin", size = 12, color = Color(0xFFB07A1A))
                                        PixelText("tiba ${k.note}", size = 10, color = SOFT)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PixelText("Hadiah (boleh kosong)", size = 16, color = Pal.yellow)
                    val foods = g.pantry.filter { it.value > 0 }.keys.toList().take(6)
                    val giftOptions = listOf("" to "Tanpa", "COIN:10" to "10 koin", "COIN:25" to "25 koin") +
                        foods.map { "FOOD:${it.name}:1" to "1 ${it.label}" }
                    for (row in giftOptions.chunked(3)) {
                        Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for ((key, label) in row) {
                                PixelButton(label, if (gift == key) Pal.yellow else Pal.grey, Modifier.weight(1f), textSize = 12) { gift = key }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val kind = STAMP_KINDS[stamp]
                    val giftCoins = if (gift.startsWith("COIN:")) gift.removePrefix("COIN:").toIntOrNull() ?: 0 else 0
                    val cost = kind.price + giftCoins
                    val left = SocialStore.lettersLeftToday()
                    PixelText("Total $cost koin", size = 14, color = Color.White)
                    if (info.isNotEmpty()) PixelText(info, size = 13, color = Pal.pink)
                    Spacer(Modifier.height(6.dp))
                    PixelButton(
                        if (busy) "Mengirim..." else "Kirim",
                        Pal.orange, Modifier.fillMaxWidth(),
                        enabled = !busy && left > 0 && g.coins >= cost && Social.status == Social.Status.ONLINE,
                    ) {
                        val f = to ?: return@PixelButton
                        busy = true
                        info = ""
                        // NonCancellable: leaving this screen mid-send must not skip paying for a letter that goes out
                        scope.launch {
                            withContext(NonCancellable) {
                                val delayMin = if (kind.maxMinutes > kind.minMinutes) Random.nextInt(kind.minMinutes, kind.maxMinutes + 1) else kind.minMinutes
                                val result = Social.sendLetter(f.uid, text.trim(), sticker, gift, delayMin, kind.key)
                                busy = false
                                if (result == Social.Sent.FAILED) {
                                    info = "Gagal mengirim. Cek internet lalu coba lagi."
                                    return@withContext
                                }
                                // OK, or LATER: it waits on the phone and goes out once the internet is back
                                g.coins -= cost
                                if (gift.startsWith("FOOD:")) {
                                    Food.entries.firstOrNull { it.name == gift.split(":")[1] }?.let { food ->
                                        val n = (g.pantry[food] ?: 0) - 1
                                        if (n <= 0) g.pantry.remove(food) else g.pantry[food] = n
                                    }
                                }
                                val sentAt = System.currentTimeMillis()
                                val code = f.profile?.code ?: ""
                                SocialStore.keep(
                                    SocialStore.sent,
                                    Letter("", name, code, text.trim(), sticker, gift, sentAt, sentAt + delayMin * 60_000L, kind.key),
                                )
                                SocialStore.countSent()
                                SocialStore.addBond(code, SocialStore.BOND_LETTER)
                                SocialStore.save(ctx)
                                Meta.addXp(g, 3)
                                g.message = if (result == Social.Sent.OK) "Surat untuk $name dikirim! Tiba ${kind.note} lagi."
                                    else "Internet lambat. Surat untuk $name terkirim begitu tersambung."
                                onChange()
                                step = WStep.SENDING
                            }
                        }
                    }
                }

                WStep.SENDING -> SendingLetter(STAMP_KINDS[stamp], name) { onBack() }
            }
            Spacer(Modifier.height(16.dp))
        }
        if (step != WStep.SENDING) BackBar { back() }
    }
}

/** The letter is folded into the envelope, the flap closes, the stamp goes on, "tok!", and off it flies. */
@Composable
private fun SendingLetter(kind: StampKind, name: String, onDone: () -> Unit) {
    var t by remember { mutableLongStateOf(0L) }
    var done by remember { mutableStateOf(false) }
    fun finish() {
        if (!done) { done = true; onDone() }
    }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        var step = 0
        while (t < 3100) {
            t = withFrameMillis { it } - start
            if (step == 0 && t > 1500) { Sound.play(Sfx.TAP); step = 1 }
            if (step == 1 && t > 1950) { Sound.play(Sfx.BUY); step = 2 }
            if (step == 2 && t > 2350) { Sound.play(Sfx.TRIP); step = 3 }
        }
        finish()
    }
    PixelText("Untuk $name", size = 18, color = Pal.yellow)
    Spacer(Modifier.height(6.dp))
    Canvas(
        Modifier.clipToBounds()
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(Unit) { detectTapGestures { finish() } }
    ) {
        drawSending(t, kind)
    }
    Spacer(Modifier.height(6.dp))
    if (t > 2350) PixelText("Surat dikirim!", size = 16, color = Pal.mint)
}

private fun DrawScope.drawSending(t: Long, kind: StampKind) {
    val u = size.width / 100f
    drawRect(Color(0xFF2B2240))
    val el = 15 * u
    val ew = 70 * u
    val eh = 46 * u
    val et = 50 * u
    fun p(from: Long, to: Long) = ((t - from) / (to - from).toFloat()).coerceIn(0f, 1f)

    // fly away at the end: the envelope shrinks towards the top right
    val fly = p(2350, 3100)
    val dx = fly * 70 * u
    val dy = -fly * 60 * u
    val sc = 1f - fly * 0.7f
    translate(dx, dy) {
        scale(sc, Offset(50 * u, et + eh / 2)) {
            val flapK = if (t < 1200) -1f else -1f + 2f * p(1200, 1500)
            envelopeBack(el, et, ew, eh)
            if (flapK < 0) envelopeFlap(el, et, ew, eh, flapK)
            // the letter: folds (gets shorter), then slides into the envelope
            if (t < 1250) {
                val fold = p(0, 700)
                val ph = (60 - fold * 38) * u
                val slide = p(700, 1200)
                val top = 4 * u + slide * (et + eh * 0.2f - 4 * u)
                clipRect(0f, 0f, size.width, et + eh) {
                    miniPaper(el + ew * 0.1f, top, ew * 0.8f, ph)
                    if (fold > 0f) drawRect(Color(0x22000000), Offset(el + ew * 0.1f, top + ph / 2), Size(ew * 0.8f, 0.8f * u))
                }
            }
            envelopeFront(el, et, ew, eh)
            if (flapK >= 0) envelopeFlap(el, et, ew, eh, flapK)
            if (t >= 1500) {
                val hp = 2f * u
                drawHeart(50 * u - 2.5f * hp, et + eh * 0.6f - 3 * u - 2.5f * hp, hp)
            }
            // the stamp drops on
            if (t >= 1500) {
                val drop = p(1500, 1750)
                val w = 13 * u * (1.8f - 0.8f * drop)
                val cx = el + ew - 11.5f * u
                val cy = et + eh - 14 * u
                drawStamp(kind, cx - w / 2, cy - w * 0.6f, w)
            }
            // the postmark appears when the rubber stamp hits
            if (t >= 1950) {
                drawPostmark(el + ew - 22 * u, et + eh - 13 * u, 6 * u, INK_RED.copy(alpha = 0.8f), dayText(System.currentTimeMillis()))
            }
        }
    }
    // the rubber stamp: comes down, "tok!", goes up
    if (t in 1750L..2350L) {
        val down = if (t < 1950) p(1750, 1950) else 1f - p(1950, 2350)
        val cx = el + ew - 22 * u
        val bottom = et + eh - 13 * u - 4 * u + (1 - down) * -30 * u
        drawRect(Pal.outline, Offset(cx - 7 * u, bottom - 4 * u), Size(14 * u, 4 * u))
        drawRect(INK_RED, Offset(cx - 6 * u, bottom - 1.5f * u), Size(12 * u, 1.5f * u))
        drawRect(Pal.outline, Offset(cx - 3 * u, bottom - 14 * u), Size(6 * u, 10 * u))
        drawRect(Color(0xFF8B5E3C), Offset(cx - 2 * u, bottom - 13 * u), Size(4 * u, 9 * u))
        drawCircle(Pal.outline, 4.5f * u, Offset(cx, bottom - 17 * u))
        drawCircle(Color(0xFFB0603C), 3.5f * u, Offset(cx, bottom - 17 * u))
        if (t in 1950L..2300L) {
            val c = 1.2f * u
            drawPixelText("TOK!", cx - 30 * u, bottom - 22 * u, c, Color.White, Pal.outline)
        }
    }
    // a pigeon picks it up
    if (fly > 0f) {
        val bx = 50 * u + dx - 6 * u
        val by = et + dy - 10 * u * sc
        val flap = ((t / 120) % 2).toInt()
        val b = 2f * u
        drawRect(Color(0xFFDDE3EE), Offset(bx, by), Size(6 * b, 3 * b))
        drawRect(Color(0xFFDDE3EE), Offset(bx + 5 * b, by - b), Size(2 * b, 2 * b))
        drawRect(Color(0xFFF7A34B), Offset(bx + 6.5f * b, by - 0.5f * b), Size(b, 0.6f * b))
        drawRect(Color(0xFFB8C2D6), Offset(bx + b, by + (-2 + flap * 3) * b), Size(3 * b, 2 * b))
    }
}
