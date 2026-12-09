package com.telurku.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.telurku.app.game.Theme
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// Hanging top decorations for themed rooms (bedroom, kitchen, bathroom), drawn in place of
// the holiday string lights. Art units: 1 unit = px pixels, origin top-left. Everything stays
// in the top band (most of it in y 0..3.5, small dangling bits down to about y 5.5).

/** A hanging decoration along the top edge of a themed room, in place of the holiday string lights. */
fun DrawScope.drawThemeTopper(t: Theme, widthUnits: Float, px: Float, now: Long) {
    when (t) {
        Theme.KLASIK -> topKlasik(widthUnits, px, now)
        Theme.TROPIS -> topTropis(widthUnits, px, now)
        Theme.KERAJAAN -> topKerajaan(widthUnits, px, now)
        Theme.MASA_DEPAN -> topMasaDepan(widthUnits, px, now)
        Theme.ANGKASA -> topAngkasa(widthUnits, px, now)
        Theme.NUSANTARA -> topNusantara(widthUnits, px, now)
        Theme.LAUT -> topLaut(widthUnits, px, now)
        Theme.PERMEN -> topPermen(widthUnits, px, now)
    }
}

// ---------- small helpers (own names, so nothing clashes with ThemeArt.kt) ----------

private fun tsin(x: Double): Float = sin(x).toFloat()
private fun talpha(c: Color, a: Float): Color = c.copy(alpha = a.coerceIn(0f, 1f))
private fun tmix(a: Color, b: Color, t: Float): Color = lerp(a, b, t.coerceIn(0f, 1f))

/** A rectangle in art units of size [u]. Solid colours get a hair of overlap so no seams show. */
private fun DrawScope.tbox(u: Float, x: Number, y: Number, w: Number, h: Number, c: Color) {
    val wf = w.toFloat()
    val hf = h.toFloat()
    if (wf <= 0f || hf <= 0f) return
    val pad = if (c.alpha >= 1f) 0.4f else 0f
    drawRect(c, Offset(x.toFloat() * u, y.toFloat() * u), Size(wf * u + pad, hf * u + pad))
}

/** A filled ellipse drawn as half-unit rows. */
private fun DrawScope.toval(u: Float, cx: Float, cy: Float, rx: Float, ry: Float, c: Color) {
    if (rx <= 0f || ry <= 0f) return
    val n = (ry * 4f).roundToInt()
    for (i in 0 until n) {
        val y = cy - ry + i * 0.5f
        val dy = (y + 0.25f - cy) / ry
        val k = 1f - dy * dy
        if (k <= 0f) continue
        val half = (rx * sqrt(k) * 2f).roundToInt() / 2f
        if (half <= 0f) continue
        tbox(u, cx - half, y, half * 2f, 0.5f, c)
    }
}

private fun DrawScope.tdisc(u: Float, cx: Float, cy: Float, r: Float, c: Color) = toval(u, cx, cy, r, r, c)

/** A downward triangle (a pennant): full width [w] at [top], the point at top + [h]. */
private fun DrawScope.tdrop(u: Float, cx: Float, top: Float, w: Float, h: Float, c: Color) {
    val n = (h * 2f).roundToInt()
    if (n <= 0) return
    for (i in 0 until n) {
        val t = (i + 0.5f) / n
        val half = (w / 2f * (1f - t) * 4f).roundToInt() / 4f
        if (half <= 0f) continue
        tbox(u, cx - half, top + i * 0.5f, half * 2f, 0.5f, c)
    }
}

/** Height of a rope hung between [x0] and [x1] at [y0], sagging [sag] in the middle. */
private fun tsag(x: Float, x0: Float, x1: Float, y0: Float, sag: Float): Float =
    y0 + sag * sin(PI * ((x - x0) / (x1 - x0))).toFloat()

private fun DrawScope.trope(u: Float, x0: Float, x1: Float, y0: Float, sag: Float, th: Float, c: Color) {
    var x = x0
    while (x < x1) {
        tbox(u, x, tsag(x + 0.25f, x0, x1, y0, sag), 0.5f, th, c)
        x += 0.5f
    }
}

/** A thread of width [w] from (x0, y0) down to (x1, y1). */
private fun DrawScope.tthread(u: Float, x0: Float, y0: Float, x1: Float, y1: Float, w: Float, c: Color) {
    val n = maxOf(1, ((y1 - y0) * 2f).roundToInt())
    for (i in 0 until n) {
        val t = i / n.toFloat()
        tbox(u, x0 + (x1 - x0) * t - w / 2f, y0 + (y1 - y0) * t, w, 0.55f, c)
    }
}

private fun DrawScope.tstring(u: Float, x0: Float, y0: Float, x1: Float, y1: Float, c: Color) =
    tthread(u, x0, y0, x1, y1, 0.3f, c)

/** A tiny pixel map: every non-dot char is one cell of size [cell]; an outline pass goes first. */
private fun DrawScope.tmap(u: Float, x: Float, y: Float, cell: Float, rows: List<String>, pal: Map<Char, Color>) {
    for (j in rows.indices) for (i in rows[j].indices) {
        if (rows[j][i] != '.') {
            tbox(u, x + i * cell - 0.3f, y + j * cell - 0.3f, cell + 0.6f, cell + 0.6f, Pal.outline)
        }
    }
    for (j in rows.indices) for (i in rows[j].indices) {
        val c = pal[rows[j][i]] ?: continue
        tbox(u, x + i * cell, y + j * cell, cell, cell, c)
    }
}

/** A crescent: a disc of radius [r] with a bite of radius [ir] taken out [dx] to the right. */
private fun DrawScope.tmoon(u: Float, cx: Float, cy: Float, r: Float, ir: Float, dx: Float, c: Color) {
    val n = (r * 4f).roundToInt()
    for (i in 0 until n) {
        val y = cy - r + i * 0.5f
        val dy = y + 0.25f - cy
        val k = r * r - dy * dy
        if (k <= 0f) continue
        val a = (sqrt(k) * 2f).roundToInt() / 2f
        var right = cx + a
        val k2 = ir * ir - dy * dy
        if (k2 > 0f) right = minOf(right, cx + dx - (sqrt(k2) * 2f).roundToInt() / 2f)
        tbox(u, cx - a, y, right - (cx - a), 0.5f, c)
    }
}

/** A plump four-point star with an outline. */
private fun DrawScope.tstar(u: Float, cx: Float, cy: Float, c: Color, hi: Color) {
    val o = Pal.outline
    tbox(u, cx - 0.5f, cy - 1.6f, 1f, 3.2f, o)
    tbox(u, cx - 1.6f, cy - 0.5f, 3.2f, 1f, o)
    tbox(u, cx - 1f, cy - 1f, 2f, 2f, o)
    tbox(u, cx - 0.25f, cy - 1.2f, 0.5f, 2.4f, c)
    tbox(u, cx - 1.2f, cy - 0.25f, 2.4f, 0.5f, c)
    tbox(u, cx - 0.6f, cy - 0.6f, 1.2f, 1.2f, c)
    tbox(u, cx - 0.6f, cy - 0.6f, 0.5f, 0.5f, hi)
}

// ---------- pixel maps ----------

private val TOP_BOW = listOf(
    "bb.....bb",
    "bhbb.bbhb",
    "bhbbkbbhb",
    "bbbb.bbbb",
    "bb.....bb",
)

private val TOP_CROWN = listOf(
    "y..y..y",
    "yy.y.yy",
    "yyyyyyy",
    "yrybyry",
    "ddddddd",
)

private val TOP_UMBUL = listOf(
    "ggggggg",
    "cssdcss",
    "ssdcssd",
    "sdcssdc",
    "dcssdcs",
    "cssdcss",
    "ssdcssd",
    "sdc.sdc",
    "dc...cs",
    "c.....s",
)

private val TOP_JANUR_KNOT = listOf(
    ".jkj.",
    "jkjkj",
    "kjkjk",
    ".kjk.",
)

private val TOP_STARFISH = listOf(
    "....o....",
    "...ooo...",
    "ooooooooo",
    ".oodoodo.",
    "..ooooo..",
    "..oo.oo..",
    ".oo...oo.",
)

private val TOP_SHELL = listOf(
    "..pdpdp..",
    ".pdpdpdp.",
    "pdpdpdpdp",
    "pdpdpdpdp",
    ".pdpdpdp.",
    "...ppp...",
    "..ppppp..",
)

private val TOP_PEBBLE = listOf(
    ".ww.",
    "wwhw",
    "whww",
    ".ww.",
)

private val TOP_SPARK = listOf(
    ".w.",
    "www",
    ".w.",
)

// ---------- KLASIK: cream lace valance on a brass rod, burgundy bows ----------

private fun DrawScope.topKlasik(w: Float, u: Float, now: Long) {
    val o = Pal.outline
    val lace = Color(0xFFF8EED6)
    val laceDark = Color(0xFFDCCBA6)
    val bow = Color(0xFF8E2236)
    val bowHi = Color(0xFFC4485E)
    val rod = Color(0xFF6B4226)
    val brass = Color(0xFFE0B13A)
    val n = (w / 4f).toInt()
    // scallops: outline first, then the lace
    for (i in 0 until n) toval(u, i * 4 + 2f, 2f, 2.4f, 1.8f, o)
    tbox(u, 0, 0, w, 2.4f, o)
    for (i in 0 until n) toval(u, i * 4 + 2f, 2f, 2f, 1.4f, lace)
    tbox(u, 0, 0, w, 2f, lace)
    tbox(u, 0, 1.2f, w, 0.25f, laceDark)
    // little lace holes
    for (i in 0 until n) {
        val cx = i * 4 + 2f
        tbox(u, cx - 0.25f, 2.4f, 0.5f, 0.5f, laceDark)
        tbox(u, cx - 1.25f, 2f, 0.5f, 0.4f, laceDark)
        tbox(u, cx + 0.75f, 2f, 0.5f, 0.4f, laceDark)
        tbox(u, cx + 1.75f, 1.6f, 0.5f, 0.4f, laceDark)
    }
    // the rod
    tbox(u, 0, 0, w, 0.8f, rod)
    tbox(u, 0, 0.15f, w, 0.25f, brass)
    // bows with slowly swaying ribbon tails
    val pal = mapOf('b' to bow, 'h' to bowHi, 'k' to bowHi)
    for (k in 0 until (w / 16f).toInt()) {
        val bx = k * 16 + 8f
        val sw = tsin(now / 1400.0 + k) * 0.3f
        tthread(u, bx - 0.6f, 2.2f, bx - 1.2f + sw, 4.4f, 0.9f, o)
        tthread(u, bx + 0.6f, 2.2f, bx + 1.2f + sw, 4.6f, 0.9f, o)
        tthread(u, bx - 0.6f, 2.2f, bx - 1.2f + sw, 4.2f, 0.45f, bow)
        tthread(u, bx + 0.6f, 2.2f, bx + 1.2f + sw, 4.4f, 0.45f, bow)
        tmap(u, bx - 2.25f, 0.3f, 0.5f, TOP_BOW, pal)
    }
}

// ---------- TROPIS: a rope with palm fronds, monstera leaves and hibiscus ----------

private fun DrawScope.topTropis(w: Float, u: Float, now: Long) {
    val o = Pal.outline
    val rope = Color(0xFF8B5E3C)
    val ropeHi = Color(0xFFC49A6C)
    val leaf = Color(0xFF2E9A4A)
    val leafHi = Color(0xFF6BCB77)
    val leafDark = Color(0xFF1E6B34)
    val hib = Color(0xFFE8434F)
    val hibHi = Color(0xFFFF8A8A)
    val yel = Color(0xFFFFD23F)
    val seg = 16f
    val segs = (w / seg).toInt()
    for (k in 0 until segs) {
        val x0 = k * seg
        trope(u, x0, x0 + seg, 0.6f, 1.2f, 0.8f, o)
        trope(u, x0, x0 + seg, 0.75f, 1.2f, 0.5f, rope)
        var j = 0f
        while (j < seg) {
            val xx = x0 + j + 0.5f
            tbox(u, xx, tsag(xx + 0.25f, x0, x0 + seg, 0.75f, 1.2f), 0.5f, 0.25f, ropeHi)
            j += 2f
        }
    }
    val lens = intArrayOf(1, 2, 3, 3, 3, 2, 2, 1)
    for (i in 0 until (w / 4f).toInt()) {
        val hx = i * 4 + 2f
        val x0 = (i / 4) * seg
        val ry = tsag(hx, x0, x0 + seg, 0.75f, 1.2f) + 0.4f
        val sw = tsin(now / 1500.0 + i * 0.9) * 0.35f
        val kind = i % 4
        if (kind == 0 || kind == 2) {
            // palm frond: a curving midrib with leaflets slanting down
            val dirx = if (kind == 0) 1 else -1
            for (p in 0..1) {
                for (s in 0 until 8) {
                    val tt = s / 7f
                    val y = ry + s * 0.5f
                    val x = hx + sw * tt + dirx * tt * tt * 0.8f
                    for (j in 1..lens[s]) {
                        for (side in -1..1 step 2) {
                            val lx = x + side * j * 0.5f - 0.25f
                            val ly = y + j * 0.3f
                            if (p == 0) tbox(u, lx - 0.25f, ly - 0.25f, 1f, 0.95f, o)
                            else tbox(u, lx, ly, 0.5f, 0.45f, if (side == dirx) leafHi else leaf)
                        }
                    }
                    if (p == 0) tbox(u, x - 0.4f, y - 0.2f, 0.8f, 0.95f, o)
                    else tbox(u, x - 0.15f, y, 0.3f, 0.55f, leafDark)
                }
            }
        } else if (kind == 1) {
            // monstera leaf with its typical slits
            val cx = hx + sw
            val cy = ry + 2f
            tbox(u, hx - 0.15f, ry, 0.3f, 0.8f, leafDark)
            toval(u, cx, cy, 2.2f, 1.8f, o)
            toval(u, cx, cy, 1.8f, 1.4f, leaf)
            tbox(u, cx - 1.2f, cy - 1f, 1f, 0.5f, leafHi)
            tbox(u, cx - 0.15f, cy - 1.4f, 0.3f, 2.6f, leafDark)
            tbox(u, cx + 0.9f, cy - 0.5f, 0.9f, 0.25f, o)
            tbox(u, cx + 0.7f, cy + 0.4f, 1.1f, 0.25f, o)
        } else {
            // hibiscus
            val cx = hx + sw * 0.6f
            val cy = ry + 1.3f
            tdisc(u, cx, cy, 1.7f, o)
            tdisc(u, cx - 0.7f, cy - 0.5f, 0.75f, hib)
            tdisc(u, cx + 0.7f, cy - 0.5f, 0.75f, hib)
            tdisc(u, cx - 0.5f, cy + 0.6f, 0.75f, hib)
            tdisc(u, cx + 0.5f, cy + 0.6f, 0.75f, hib)
            tbox(u, cx - 1f, cy - 0.9f, 0.5f, 0.4f, hibHi)
            tbox(u, cx - 0.35f, cy - 0.35f, 0.7f, 0.7f, yel)
            tbox(u, cx + 0.2f, cy + 0.2f, 0.5f, 1.2f, yel)
        }
    }
    // pegs
    for (k in 0..segs) {
        val x0 = k * seg
        tbox(u, x0 - 0.6f, 0, 1.2f, 1.6f, o)
        tbox(u, x0 - 0.3f, 0.3f, 0.6f, 1f, ropeHi)
    }
}

// ---------- KERAJAAN: a gold rope with red and blue pennants, crowns at the pegs ----------

/** Rope height for swags hung from pegs at 8, 24, 40, 56 ... */
private fun ksag(x: Float): Float {
    val x0 = floor((x + 8f) / 16f) * 16f - 8f
    return tsag(x, x0, x0 + 16f, 0.6f, 1f)
}

private fun DrawScope.topKerajaan(w: Float, u: Float, now: Long) {
    val o = Pal.outline
    val gold = Color(0xFFE0B13A)
    val goldHi = Color(0xFFFFF0B0)
    val goldDark = Color(0xFFA87A1E)
    val red = Color(0xFFC8343C)
    val redHi = Color(0xFFE86068)
    val blue = Color(0xFF2E4A9E)
    val blueHi = Color(0xFF5A78C8)
    // pennants (the rope is drawn over their tops)
    for (j in 0..(w / 4f).toInt()) {
        val cxi = j * 4
        if (cxi % 16 == 8) continue
        val cx = cxi.toFloat()
        val flut = tsin(now / 1300.0 + j * 1.1) * 0.25f
        val top = ksag(cx) + 0.2f
        val isRed = j % 2 == 0
        tdrop(u, cx + flut * 0.3f, top - 0.3f, 3.8f, 4.3f, o)
        tdrop(u, cx + flut * 0.3f, top, 3f, 3.6f, if (isRed) red else blue)
        tbox(u, cx - 1.5f, top, 3f, 0.6f, gold)
        tbox(u, cx - 1f + flut * 0.2f, top + 0.6f, 0.5f, 1.3f, if (isRed) redHi else blueHi)
        tbox(u, cx - 0.25f + flut * 0.3f, top + 1.6f, 0.5f, 0.5f, gold)
    }
    // twisted gold rope
    var x = 0f
    while (x < w) {
        tbox(u, x, ksag(x + 0.25f) - 0.15f, 0.5f, 0.8f, o)
        x += 0.5f
    }
    x = 0f
    while (x < w) {
        val y = ksag(x + 0.25f)
        tbox(u, x, y, 0.5f, 0.5f, gold)
        if ((x * 2f).toInt() % 3 == 0) tbox(u, x, y + 0.25f, 0.5f, 0.25f, goldDark)
        x += 0.5f
    }
    // crowns with a tassel, one of them glinting now and then
    val pal = mapOf('y' to gold, 'r' to red, 'b' to blue, 'd' to goldDark)
    val glint = ((now / 2200) % 6).toInt()
    for (k in 0 until (w / 16f).toInt()) {
        val cx = k * 16 + 8f
        val sw = tsin(now / 1600.0 + k) * 0.2f
        tthread(u, cx, 3f, cx + sw, 4.6f, 1f, o)
        tthread(u, cx, 3f, cx + sw, 4.3f, 0.5f, red)
        tbox(u, cx - 0.4f, 3f, 0.8f, 0.4f, gold)
        tmap(u, cx - 1.75f, 0.2f, 0.5f, TOP_CROWN, pal)
        if (glint == k) {
            tbox(u, cx - 1.75f, 0.2f, 0.5f, 0.5f, goldHi)
            tbox(u, cx - 1.25f, 1.2f, 0.5f, 0.5f, goldHi)
        }
    }
}

// ---------- MASA_DEPAN: a steel rail, a slowly pulsing neon tube, hanging sensor pods ----------

private fun DrawScope.topMasaDepan(w: Float, u: Float, now: Long) {
    val o = Pal.outline
    val steel = Color(0xFF5A6478)
    val steelHi = Color(0xFFB8C2D6)
    val steelDark = Color(0xFF3A4152)
    val cyan = Color(0xFF4FE3F0)
    val mag = Color(0xFFFF4FD8)
    val pulse = 0.5f + 0.5f * tsin(now / 1100.0)
    // the tube colour drifts slowly from cyan to magenta along its length
    fun neon(x: Float): Color = tmix(cyan, mag, 0.5f + 0.5f * tsin(x * 0.12 + now / 2400.0))
    val wi = w.toInt()
    // rail
    tbox(u, 0, 0, w, 1.5f, o)
    tbox(u, 0, 0, w, 1.1f, steel)
    tbox(u, 0, 0.2f, w, 0.25f, steelHi)
    for (x in 0 until wi step 8) {
        tbox(u, x + 3.75f, 0.55f, 0.5f, 0.35f, steelDark)
        tbox(u, x + 1.6f, 1.4f, 0.8f, 0.6f, steelDark)
    }
    // soft glow, then the tube
    for (x in 0 until wi) {
        val c = neon(x + 0.5f)
        tbox(u, x, 1.55f, 1f, 0.3f, talpha(c, 0.15f + 0.2f * pulse))
        tbox(u, x, 2.75f, 1f, 0.45f, talpha(c, 0.12f + 0.2f * pulse))
    }
    tbox(u, 0, 1.85f, w, 0.9f, o)
    for (x in 0 until wi) tbox(u, x, 2f, 1f, 0.6f, neon(x + 0.5f))
    tbox(u, 0, 2.1f, w, 0.2f, talpha(Color.White, 0.3f + 0.4f * pulse))
    // sensor pods whose lights breathe one after another
    for (i in 0 until (w / 8f).toInt()) {
        val cx = i * 8 + 6f
        val c = neon(cx)
        val b = 0.5f + 0.5f * tsin(now / 1400.0 - i * 0.8)
        tbox(u, cx - 0.2f, 2.75f, 0.4f, 0.7f, steelDark)
        tbox(u, cx - 1.2f, 3.3f, 2.4f, 1.5f, o)
        tbox(u, cx - 0.8f, 4.7f, 1.6f, 0.5f, o)
        tbox(u, cx - 0.9f, 3.6f, 1.8f, 0.9f, steel)
        tbox(u, cx - 0.9f, 3.6f, 1.8f, 0.25f, steelHi)
        tbox(u, cx - 0.5f, 4.5f, 1f, 0.5f, tmix(steelDark, c, b))
        tbox(u, cx - 0.7f, 5.2f, 1.4f, 0.35f, talpha(c, 0.35f * b))
    }
}

// ---------- ANGKASA: a silver line with dangling stars, planets and a crescent moon ----------

private fun DrawScope.topAngkasa(w: Float, u: Float, now: Long) {
    val o = Pal.outline
    val line = Color(0xFFC9C2D3)
    val yel = Color(0xFFFFD23F)
    val yelHi = Color(0xFFFFF3C4)
    val orange = Color(0xFFF7A34B)
    val orangeHi = Color(0xFFFFE2B8)
    val ring = Color(0xFFFFD27A)
    val small = listOf(Color(0xFF4FB3B0), Color(0xFFFF8FA3), Color(0xFF9B7BFF))
    val lens = floatArrayOf(1.6f, 2.4f, 1.2f, 2f)
    val spark = mapOf('w' to yelHi)
    val segs = (w / 16f).toInt()
    for (k in 0 until segs) trope(u, k * 16f, k * 16f + 16f, 0.5f, 0.8f, 0.4f, line)
    for (k in 0..segs) {
        tbox(u, k * 16 - 0.5f, 0.2f, 1f, 0.9f, o)
        tbox(u, k * 16 - 0.25f, 0.4f, 0.5f, 0.5f, line)
    }
    for (i in 0 until (w / 4f).toInt()) {
        val hx = i * 4 + 2f
        val x0 = (i / 4) * 16f
        val ry = tsag(hx, x0, x0 + 16f, 0.5f, 0.8f) + 0.3f
        val sw = tsin(now / 1700.0 + i * 1.3) * 0.45f
        val ox = hx + sw
        val oy = ry + lens[i % 4]
        tstring(u, hx, ry, ox, oy, line)
        when (i % 5) {
            0 -> {
                // star, with a soft glint every few seconds
                val glint = (now / 2400 + i) % 6 == 0L
                tstar(u, ox, oy + 1.2f, yel, if (glint) Color.White else yelHi)
            }
            1 -> {
                // ringed planet
                tdisc(u, ox, oy + 1.3f, 1.5f, o)
                tbox(u, ox - 2.4f, oy + 1f, 4.8f, 1f, o)
                tdisc(u, ox, oy + 1.3f, 1.1f, orange)
                tbox(u, ox - 0.7f, oy + 0.6f, 0.6f, 0.5f, orangeHi)
                tbox(u, ox - 2.1f, oy + 1.25f, 4.2f, 0.5f, ring)
            }
            2 -> {
                // crescent moon, outlined by drawing it shifted four ways first
                val cy = oy + 1.6f
                tmoon(u, ox - 0.4f, cy, 1.6f, 1.6f, 1.3f, o)
                tmoon(u, ox + 0.4f, cy, 1.6f, 1.6f, 1.3f, o)
                tmoon(u, ox, cy - 0.4f, 1.6f, 1.6f, 1.3f, o)
                tmoon(u, ox, cy + 0.4f, 1.6f, 1.6f, 1.3f, o)
                tmoon(u, ox, cy, 1.6f, 1.6f, 1.3f, yel)
                tbox(u, ox - 1.1f, cy - 0.5f, 0.4f, 0.9f, yelHi)
            }
            3 -> {
                // small planet
                tdisc(u, ox, oy + 1f, 1.2f, o)
                tdisc(u, ox, oy + 1f, 0.8f, small[i % 3])
                tbox(u, ox - 0.5f, oy + 0.5f, 0.4f, 0.4f, Color.White)
            }
            else -> tmap(u, ox - 0.75f, oy + 0.1f, 0.5f, TOP_SPARK, spark)
        }
    }
}

// ---------- NUSANTARA: a bamboo pole with batik umbul-umbul and janur tassels ----------

private fun DrawScope.topNusantara(w: Float, u: Float, now: Long) {
    val o = Pal.outline
    val bam = Color(0xFFD9B86A)
    val bamHi = Color(0xFFF2DA94)
    val bamDark = Color(0xFF9A7A3A)
    val soga = Color(0xFF9A5A30)
    val sogaDark = Color(0xFF5A3620)
    val cream = Color(0xFFF2E2C0)
    val gold = Color(0xFFD9A55B)
    val janur = Color(0xFFE8D45A)
    val janurDark = Color(0xFF9A8A2A)
    val janurHi = Color(0xFFFFF0A0)
    val flagPal = mapOf('g' to gold, 's' to soga, 'd' to sogaDark, 'c' to cream)
    val knotPal = mapOf('j' to janur, 'k' to janurDark)
    val lens = floatArrayOf(2.2f, 2.9f, 2f)
    for (i in 0 until (w / 4f).toInt()) {
        val cx = i * 4 + 2f
        if (i % 2 == 0) {
            // batik flag (parang stripes) with a swallowtail
            tmap(u, cx - 1.4f, 1f, 0.4f, TOP_UMBUL, flagPal)
        } else {
            // janur: three young-coconut-leaf strips swaying under a woven knot
            val sw = tsin(now / 1500.0 + i * 0.8) * 0.3f
            for (p in 0..1) {
                for (s in 0 until 3) {
                    val sx = cx - 0.8f + s * 0.8f
                    val ln = lens[s]
                    val end = sx + sw * (1f + s * 0.3f) + (s - 1) * 0.5f
                    if (p == 0) {
                        tthread(u, sx, 2.2f, end, 2.2f + ln, 0.8f, janurDark)
                        tbox(u, end - 0.1f + (s - 1) * 0.3f, 2.2f + ln - 0.5f, 0.7f, 0.7f, janurDark)
                    } else {
                        tthread(u, sx, 2.2f, end, 2.2f + ln, 0.4f, janur)
                        tbox(u, end + 0.05f + (s - 1) * 0.3f, 2.2f + ln - 0.35f, 0.4f, 0.4f, janurHi)
                    }
                }
            }
            tmap(u, cx - 1f, 1f, 0.4f, TOP_JANUR_KNOT, knotPal)
        }
    }
    // bamboo pole with its nodes
    tbox(u, 0, 0, w, 1.4f, o)
    tbox(u, 0, 0.15f, w, 1f, bam)
    tbox(u, 0, 0.3f, w, 0.25f, bamHi)
    for (x in 0 until w.toInt() step 7) {
        tbox(u, x + 3f, 0.15f, 0.4f, 1f, bamDark)
        tbox(u, x + 3.4f, 0.15f, 0.2f, 1f, bamHi)
    }
}

// ---------- LAUT: a fishing net with starfish and shells caught in it, slow bubbles ----------

private fun DrawScope.topLaut(w: Float, u: Float, now: Long) {
    val o = Pal.outline
    val rope = Color(0xFFC9A46A)
    val ropeDark = Color(0xFF8B6A3C)
    val net = Color(0xFFB89A6A)
    val starPal = mapOf('o' to Color(0xFFF7A34B), 'd' to Color(0xFFC86A2A))
    val shellPal = mapOf('p' to Color(0xFFFFB6C9), 'd' to Color(0xFFE07A9A))
    val pebbles = listOf(
        mapOf('w' to Color(0xFFFFF0E0), 'h' to Color.White),
        mapOf('w' to Color(0xFF7FC8F8), 'h' to Color.White),
    )
    val seg = 16f
    val segs = (w / seg).toInt()
    // the net: a diamond mesh in each swag, with a heavier bottom cord
    for (k in 0 until segs) {
        val x0 = k * seg
        var x = 0f
        while (x < seg) {
            val xx = x0 + x
            val bot = tsag(xx + 0.25f, x0, x0 + seg, 1f, 3f)
            var y = 1f
            while (y < bot) {
                val m = ((xx + y) * 2f).roundToInt() % 6
                val n = ((xx - y) * 2f + 600f).roundToInt() % 6
                if (m == 0 || n == 0) tbox(u, xx + 0.1f, y + 0.1f, 0.35f, 0.35f, net)
                y += 0.5f
            }
            tbox(u, xx, bot - 0.1f, 0.5f, 0.5f, ropeDark)
            x += 0.5f
        }
    }
    // top rope and pegs
    tbox(u, 0, 0, w, 1.2f, o)
    tbox(u, 0, 0.2f, w, 0.7f, rope)
    for (x in 0 until w.toInt() step 2) tbox(u, x + 0.5f, 0.2f, 0.5f, 0.35f, ropeDark)
    for (k in 0..segs) {
        tbox(u, k * seg - 0.7f, 0, 1.4f, 1.8f, o)
        tbox(u, k * seg - 0.4f, 0.3f, 0.8f, 1.2f, ropeDark)
    }
    // the catch
    for (k in 0 until segs) {
        val x0 = k * seg
        val sx = x0 + 5f + (k % 2) * 6
        val sy = tsag(sx, x0, x0 + seg, 1f, 3f) - 0.6f
        if (k % 2 == 0) tmap(u, sx - 2f, sy - 2.2f, 0.45f, TOP_STARFISH, starPal)
        else tmap(u, sx - 1.8f, sy - 1.8f, 0.4f, TOP_SHELL, shellPal)
        val tx = x0 + seg - 4f - (k % 2) * 6
        val ty = tsag(tx, x0, x0 + seg, 1f, 3f) - 0.4f
        tmap(u, tx - 0.8f, ty - 0.8f, 0.4f, TOP_PEBBLE, pebbles[k % 2])
    }
    // a few bubbles slowly rising out of the net and fading
    for (b in 0 until 6) {
        val period = 3600 + b * 500
        val t = ((now + b * 1300) % period) / period.toFloat()
        val bx = b * 11 + 4f + tsin(now / 600.0 + b) * 0.4f
        if (bx > w - 1f) continue
        val by = 5f - t * 5f
        val s = if (b % 2 == 0) 1f else 0.7f
        val a = 0.75f * (1f - t) + 0.1f
        tbox(u, bx, by, s, s, talpha(Color.White, a * 0.35f))
        tbox(u, bx, by, s, 0.2f, talpha(Color.White, a))
        tbox(u, bx, by, 0.2f, s, talpha(Color.White, a))
    }
}

// ---------- PERMEN: a striped ribbon garland with wrapped candies, lollipops and gumdrops ----------

private fun DrawScope.topPermen(w: Float, u: Float, now: Long) {
    val o = Pal.outline
    val mint = Color(0xFF8FE3C4)
    val white = Color.White
    val candy = listOf(Color(0xFFFF8FB8), Color(0xFFFFD23F), Color(0xFF7FC8F8), Color(0xFFB79CFF), Color(0xFF8FE3C4))
    val seg = 16f
    val segs = (w / seg).toInt()
    for (k in 0 until segs) {
        val x0 = k * seg
        trope(u, x0, x0 + seg, 0.5f, 1.4f, 0.9f, o)
        var x = 0f
        while (x < seg) {
            val xx = x0 + x
            val c = if ((x * 2f).toInt() % 3 != 2) mint else white
            tbox(u, xx, tsag(xx + 0.25f, x0, x0 + seg, 0.65f, 1.4f), 0.5f, 0.6f, c)
            x += 0.5f
        }
    }
    val count = (w / 4f).toInt()
    val glintI = if (count > 0) ((now / 1800) % count).toInt() else -1
    for (i in 0 until count) {
        val cx = i * 4 + 2f
        val x0 = (i / 4) * seg
        val ry = tsag(cx, x0, x0 + seg, 0.65f, 1.4f) + 0.5f
        val sw = tsin(now / 1600.0 + i) * 0.25f
        val c = candy[i % candy.size]
        when (i % 3) {
            0 -> {
                // wrapped candy hanging sideways
                val ox = cx + sw
                val oy = ry + 1.6f
                tstring(u, cx, ry, ox, oy - 0.8f, o)
                tbox(u, ox - 2.4f, oy - 0.8f, 1.2f, 1.6f, o)
                tbox(u, ox + 1.2f, oy - 0.8f, 1.2f, 1.6f, o)
                toval(u, ox, oy, 1.6f, 1.2f, o)
                tbox(u, ox - 2.1f, oy - 0.5f, 0.8f, 1f, c)
                tbox(u, ox + 1.3f, oy - 0.5f, 0.8f, 1f, c)
                toval(u, ox, oy, 1.2f, 0.8f, c)
                tbox(u, ox - 0.6f, oy - 0.6f, 0.3f, 1.2f, white)
                tbox(u, ox + 0.3f, oy - 0.6f, 0.3f, 1.2f, white)
            }
            1 -> {
                // lollipop hanging upside down on its stick
                val ox = cx + sw
                tbox(u, cx - 0.2f, ry, 0.4f, 1.4f, white)
                tbox(u, cx - 0.2f, ry, 0.4f, 1.4f, talpha(o, 0.25f))
                tdisc(u, ox, ry + 2.6f, 1.6f, o)
                tdisc(u, ox, ry + 2.6f, 1.2f, c)
                tbox(u, ox - 0.7f, ry + 2.1f, 1f, 0.35f, white)
                tbox(u, ox + 0.1f, ry + 2.3f, 0.35f, 0.8f, white)
                tbox(u, ox - 0.6f, ry + 2.9f, 0.9f, 0.35f, white)
                tbox(u, ox - 0.7f, ry + 2.4f, 0.35f, 0.6f, white)
            }
            else -> {
                // sugared gumdrop
                val ox = cx + sw * 0.6f
                val oy = ry + 0.6f
                tstring(u, cx, ry - 0.2f, ox, oy, o)
                tbox(u, ox - 1.3f, oy, 2.6f, 2f, o)
                tbox(u, ox - 0.9f, oy - 0.4f, 1.8f, 0.5f, o)
                tbox(u, ox - 0.9f, oy + 0.3f, 1.8f, 1.4f, c)
                tbox(u, ox - 0.5f, oy, 1f, 0.4f, c)
                tbox(u, ox - 0.5f, oy + 0.6f, 0.3f, 0.3f, white)
                tbox(u, ox + 0.3f, oy + 1.1f, 0.3f, 0.3f, white)
            }
        }
        if (glintI == i) tbox(u, cx + sw - 0.3f, ry + 1.6f, 0.6f, 0.6f, talpha(white, 0.9f))
    }
}
