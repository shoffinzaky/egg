package com.telurku.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.telurku.app.game.Theme
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

// Themed bathrooms (bought as decor "Kamar Mandi <Tema>"). Same 64 x 40 layout as the plain bathroom in Bath.kt:
// wall y 0..30, floor y 30..40, mirror x 3..13, towel rack x 52..62, shower over the tub at x 29..36,
// a theme prop in the left corner (x 1..12), tub back rim at y 24. The tub zone (x 14..50, y 24..40) stays calm,
// and the top band (y 0..5) stays fairly plain because a hanging decoration is drawn over it later.

// ---------- small helpers (own names, so they do not clash with ThemeArt.kt) ----------

/** A rectangle in art pixels of size [u]. Solid colours get a hair of overlap so no seams show. */
private fun DrawScope.bbox(u: Float, x: Number, y: Number, w: Number, h: Number, c: Color) {
    val wf = w.toFloat()
    val hf = h.toFloat()
    if (wf <= 0f || hf <= 0f) return
    val pad = if (c.alpha >= 1f) 0.4f else 0f
    drawRect(c, Offset(x.toFloat() * u, y.toFloat() * u), Size(wf * u + pad, hf * u + pad))
}

/** A filled ellipse drawn as rows; rows at or below [yMax] are cut off. */
private fun DrawScope.boval(u: Float, cx: Number, cy: Number, rx: Number, ry: Number, c: Color, yMax: Number = 9999f) {
    val x0 = cx.toFloat()
    val y0 = cy.toFloat()
    val a = rx.toFloat()
    val b = ry.toFloat()
    val cut = yMax.toFloat()
    if (a <= 0f || b <= 0f) return
    val n = round(b * 2f).toInt()
    for (i in 0 until n) {
        val y = y0 - b + i
        if (y >= cut) break
        val dy = (y + 0.5f - y0) / b
        val k = 1f - dy * dy
        if (k <= 0f) continue
        val half = round(a * sqrt(k) * 2f) / 2f
        if (half <= 0f) continue
        val hh = if (cut - y < 1f) cut - y else 1f
        bbox(u, x0 - half, y, half * 2f, hh, c)
    }
}

private fun DrawScope.bdisc(u: Float, cx: Number, cy: Number, r: Number, c: Color, yMax: Number = 9999f) =
    boval(u, cx, cy, r, r, c, yMax)

private fun <T> bpick(c: Boolean, a: T, b: T): T = if (c) a else b
private fun bsin(x: Number): Float = sin(x.toDouble()).toFloat()
private fun bcos(x: Number): Float = cos(x.toDouble()).toFloat()
private fun bfl(x: Number): Float = x.toFloat()
private fun balpha(c: Color, a: Number): Color = c.copy(alpha = a.toFloat().coerceIn(0f, 1f))
private fun bmix(a: Color, b: Color, t: Number): Color = lerp(a, b, t.toFloat().coerceIn(0f, 1f))
/** How many [ms] steps have passed (a slow counter for animation). */
private fun btick(now: Long, ms: Int): Int = ((now / ms) % 1_000_000L).toInt()
/** Where we are inside the current [ms] cycle, 0..1. */
private fun bfrac(now: Long, ms: Int): Float = (now % ms) / ms.toFloat()

// ---------- entry point ----------

/** A themed bathroom background: wall, floor, mirror, towel and a theme prop; same layout as the plain one. */
fun DrawScope.drawThemedBathroom(t: Theme, now: Long, px: Float) {
    val u = px
    when (t) {
        Theme.KLASIK -> bathKlasik(u, now)
        Theme.TROPIS -> bathTropis(u, now)
        Theme.KERAJAAN -> bathKerajaan(u, now)
        Theme.MASA_DEPAN -> bathMasaDepan(u, now)
        Theme.ANGKASA -> bathAngkasa(u, now)
        Theme.NUSANTARA -> bathNusantara(u, now)
        Theme.LAUT -> bathLaut(u, now)
        Theme.PERMEN -> bathPermen(u, now)
    }
    // tub back rim, the same in every theme
    bbox(u, 14, 24, 36, 1.5f, Pal.outline)
}

// ---------- art ----------

/** The shower pipe and head above the tub, in the theme's material. */
private fun DrawScope.bShower(u: Float, pipe: Color, head: Color, hi: Color) {
    bbox(u, 32, 0, 1, 4, pipe)
    bbox(u, 29, 3.5f, 7, 2, Pal.outline)
    bbox(u, 29.5f, 3.8f, 6, 1.2f, head)
    bbox(u, 29.5f, 3.8f, 6, 0.4f, hi)
}

/** The towel rack with a big and a small towel. */
private fun DrawScope.bTowel(u: Float, rack: Color, a: Color, aStripe: Color, b: Color, bStripe: Color) {
    bbox(u, 51.6f, 5.4f, 10.8f, 1.6f, Pal.outline)
    bbox(u, 52, 5.8f, 10, 0.8f, rack)
    // big towel
    bbox(u, 52.6f, 6.6f, 4.8f, 8.8f, Pal.outline)
    bbox(u, 53, 6.6f, 4, 8.4f, a)
    bbox(u, 53, 12, 4, 1, aStripe)
    bbox(u, 53, 13.6f, 4, 0.5f, aStripe)
    bbox(u, 53, 6.6f, 4, 0.6f, balpha(Color.Black, 0.12f))
    // small towel
    bbox(u, 57.6f, 6.6f, 4.2f, 6.8f, Pal.outline)
    bbox(u, 58, 6.6f, 3.4f, 6.4f, b)
    bbox(u, 58, 11, 3.4f, 0.8f, bStripe)
    bbox(u, 58, 6.6f, 3.4f, 0.6f, balpha(Color.Black, 0.12f))
}

/** A little scallop shell lying on the floor. */
private fun DrawScope.bScallop(u: Float, cx: Number, cy: Number, c: Color, dark: Color) {
    val x = bfl(cx)
    val y = bfl(cy)
    boval(u, x, y, 2.5f, 2.3f, Pal.outline, y + 0.4f)
    boval(u, x, y, 2.0f, 1.8f, c, y + 0.2f)
    bbox(u, x - 1.1f, y - 1.4f, 0.4f, 1.6f, dark)
    bbox(u, x - 0.2f, y - 1.8f, 0.4f, 2.0f, dark)
    bbox(u, x + 0.7f, y - 1.4f, 0.4f, 1.6f, dark)
    bbox(u, x - 0.9f, y + 0.2f, 1.8f, 0.9f, Pal.outline)
    bbox(u, x - 0.5f, y + 0.3f, 1.0f, 0.5f, c)
}

/** A monstera leaf: a big round leaf with a midrib and two splits. */
private fun DrawScope.bMonstera(u: Float, cx: Float, cy: Float, r: Float, leaf: Color, leafHi: Color, leafDark: Color) {
    boval(u, cx, cy, r + 0.5f, r * 0.8f + 0.5f, Pal.outline)
    boval(u, cx, cy, r, r * 0.8f, leaf)
    boval(u, cx - r * 0.3f, cy - r * 0.25f, r * 0.45f, r * 0.3f, leafHi)
    bbox(u, cx - 0.2f, cy - r * 0.7f, 0.4f, r * 1.4f, leafDark)
    bbox(u, cx - r, cy - 0.2f, r * 0.55f, 0.4f, leafDark)
    bbox(u, cx + r * 0.45f, cy + 0.6f, r * 0.55f, 0.4f, leafDark)
}

private fun DrawScope.bathKlasik(u: Float, now: Long) {
    val paper = Color(0xFFE6ECD4)
    val damask = Color(0xFFCCD9B2)
    val damaskDark = Color(0xFFB2C495)
    val wood = Color(0xFF7A4A2E)
    val woodHi = Color(0xFFA0683E)
    val panel = Color(0xFFF7F1E3)
    val panelShade = Color(0xFFDDD3BD)
    val gold = Color(0xFFD9A84A)
    val goldHi = Color(0xFFF6D77A)
    val goldDark = Color(0xFF9A6E24)
    // damask wallpaper, plain along the top
    bbox(u, 0, 0, 64, 18, paper)
    bbox(u, 0, 5, 64, 0.5f, damask)
    for (row in 0 until 2) {
        for (k in 0 until 9) {
            val mx = k * 8 + bpick(row == 0, 2, 6)
            val my = 9 + row * 5
            bbox(u, mx - 0.5f, my - 2.5f, 1, 1, damask)
            bbox(u, mx - 1.5f, my - 1.5f, 3, 1, damask)
            bbox(u, mx - 2.5f, my - 0.5f, 5, 1, damask)
            bbox(u, mx - 1.5f, my + 0.5f, 3, 1, damask)
            bbox(u, mx - 0.5f, my + 1.5f, 1, 1, damask)
            bbox(u, mx - 0.5f, my - 0.5f, 1, 1, damaskDark)
        }
    }
    // chair rail and white wainscoting
    bbox(u, 0, 17.4f, 64, 1.2f, wood)
    bbox(u, 0, 17.4f, 64, 0.4f, woodHi)
    bbox(u, 0, 18.6f, 64, 10.4f, panel)
    for (k in 0 until 8) {
        val x = k * 8 + 1
        bbox(u, x, 20, 6, 7.4f, panelShade)
        bbox(u, x + 0.5f, 20.5f, 5, 6.4f, panel)
    }
    bbox(u, 0, 28.6f, 64, 1.4f, wood)
    bbox(u, 0, 28.6f, 64, 0.4f, woodHi)
    // black and white checker floor
    val cream = Color(0xFFF4EFE4)
    val ink = Color(0xFF4A4252)
    for (row in 0 until 3) {
        for (k in 0 until 16) {
            bbox(u, k * 4, 30 + row * 4, 4, 4, bpick((k + row) % 2 == 0, cream, ink))
        }
    }
    bbox(u, 0, 30, 64, 0.5f, balpha(Color.Black, 0.18f))
    // oval gold mirror
    boval(u, 8, 9.6f, 5.4f, 6.4f, Pal.outline)
    boval(u, 8, 9.6f, 4.8f, 5.8f, goldDark)
    boval(u, 7.8f, 9.4f, 4.6f, 5.6f, gold)
    bbox(u, 4.2f, 6.4f, 0.6f, 2.4f, goldHi)
    boval(u, 8, 9.6f, 3.6f, 4.6f, Pal.outline)
    boval(u, 8, 9.6f, 3.1f, 4.1f, Color(0xFFDDEFF2))
    bbox(u, 6, 7, 0.8f, 3, Color.White)
    bbox(u, 7.2f, 6.4f, 0.6f, 1.2f, Color.White)
    bbox(u, 7.2f, 2.6f, 1.6f, 1.2f, Pal.outline)
    bbox(u, 7.5f, 2.9f, 1, 0.8f, goldHi)
    bShower(u, gold, gold, goldHi)
    bTowel(u, gold, Color(0xFFF4EAD2), Color(0xFFD9B26A), Color(0xFFD98A94), Color(0xFFF0B8BE))
    // a fern on a little wooden stand
    val sway = bsin(now / 900.0) * 0.4f
    bbox(u, 2, 23.6f, 8, 1.2f, Pal.outline)
    bbox(u, 2.3f, 23.8f, 7.4f, 0.6f, woodHi)
    bbox(u, 2.6f, 24.8f, 1, 6.8f, wood)
    bbox(u, 8.4f, 24.8f, 1, 6.8f, wood)
    bbox(u, 2.6f, 28, 6.8f, 0.6f, wood)
    bbox(u, 3.4f, 20.2f, 5.2f, 3.6f, Pal.outline)
    bbox(u, 3.8f, 20.6f, 4.4f, 3, Color(0xFFF4F4FA))
    bbox(u, 3.8f, 21.6f, 4.4f, 0.6f, Color(0xFF4A6AC0))
    bbox(u, 5.2f, 22.6f, 1.6f, 0.6f, Color(0xFF4A6AC0))
    val leaf = Color(0xFF3E9A52)
    val leafHi = Color(0xFF6BCB77)
    val dxs = listOf(-0.95f, -0.5f, 0f, 0.5f, 0.95f)
    val dys = listOf(0.55f, 1.0f, 1.25f, 1.0f, 0.55f)
    for (f in 0 until 5) {
        for (s in 0 until 8) {
            val fx = 6 + dxs[f] * s + sway * s * 0.15f
            val fy = 20.2f - dys[f] * s + 0.12f * s * s
            bbox(u, fx - 0.7f, fy, 1.4f, 0.8f, bpick(s % 2 == 0, leaf, leafHi))
        }
    }
}

private fun DrawScope.bathTropis(u: Float, now: Long) {
    val cane = Color(0xFFDDB872)
    val caneHi = Color(0xFFEED08E)
    val caneDark = Color(0xFFB48A46)
    val node = Color(0xFF94703A)
    // bamboo slats, no nodes in the top band
    bbox(u, 0, 0, 64, 30, cane)
    for (k in 0 until 22) {
        val x = k * 3
        bbox(u, x, 0, 0.5f, 30, caneDark)
        bbox(u, x + 0.9f, 0, 0.6f, 30, caneHi)
        val ny = 7 + (k * 5) % 9
        bbox(u, x + 0.5f, ny, 2.5f, 0.6f, node)
        bbox(u, x + 0.5f, ny + 0.6f, 2.5f, 0.3f, caneHi)
        bbox(u, x + 0.5f, ny + 11, 2.5f, 0.6f, node)
        bbox(u, x + 0.5f, ny + 11.6f, 2.5f, 0.3f, caneHi)
    }
    bbox(u, 0, 4.6f, 64, 0.8f, caneDark)
    // rattan binding and skirting
    bbox(u, 0, 17.6f, 64, 1.6f, node)
    for (x in 0 until 64 step 2) {
        bbox(u, x, 17.9f, 1, 1, caneDark)
    }
    bbox(u, 0, 28.6f, 64, 1.4f, node)
    // pebble floor
    bbox(u, 0, 30, 64, 10, Color(0xFFB4A890))
    val pebbles = listOf(Color(0xFFDCD2BE), Color(0xFF9C9280), Color(0xFFEAE2D2), Color(0xFFA9B2A6))
    for (k in 0 until 44) {
        val x = (k * 37 + 3) % 66 - 1
        val y = 31 + (k * 7) % 9
        boval(u, x, y, 1.1f + (k % 3) * 0.3f, 0.75f, pebbles[k % 4])
    }
    bbox(u, 0, 30, 64, 0.5f, balpha(Color.Black, 0.15f))
    // driftwood mirror with a little starfish
    val drift = Color(0xFFB9AA92)
    val driftDark = Color(0xFF8C7C66)
    boval(u, 8, 9.6f, 5.6f, 6.4f, Pal.outline)
    boval(u, 8, 9.6f, 5.0f, 5.8f, drift)
    bbox(u, 3.4f, 8, 1.2f, 0.4f, driftDark)
    bbox(u, 11.2f, 11, 1.4f, 0.4f, driftDark)
    bbox(u, 6, 4.2f, 2, 0.4f, driftDark)
    bbox(u, 8.6f, 14.8f, 2, 0.4f, driftDark)
    boval(u, 8, 9.6f, 3.6f, 4.4f, Pal.outline)
    boval(u, 8, 9.6f, 3.1f, 3.9f, Color(0xFFDDF4EE))
    bbox(u, 6, 7, 0.8f, 3, Color.White)
    bbox(u, 7.2f, 6.6f, 0.6f, 1.2f, Color.White)
    bbox(u, 11.1f, 12.4f, 1, 2.8f, Color(0xFFF7A34B))
    bbox(u, 10.2f, 13.3f, 2.8f, 1, Color(0xFFF7A34B))
    bbox(u, 11.4f, 13.6f, 0.4f, 0.4f, Color(0xFFFFD23F))
    bShower(u, node, caneDark, caneHi)
    bTowel(u, caneDark, Color(0xFF3FC1C9), Color.White, Color(0xFFFF6F91), Color(0xFFFFD23F))
    // monstera in a woven basket
    val sway = bsin(now / 1000.0) * 0.4f
    val leaf = Color(0xFF3FA05A)
    val leafHi = Color(0xFF6BCB77)
    val leafDark = Color(0xFF24703C)
    val tipsX = listOf(3.2f + sway, 8.6f + sway * 0.6f, 5.6f + sway * 0.8f)
    val tipsY = listOf(19.6f, 18.0f, 22.4f)
    for (l in 0 until 3) {
        for (s in 0 until 8) {
            val t = s / 7f
            bbox(u, 6 + (tipsX[l] - 6) * t - 0.3f, 25.4f + (tipsY[l] - 25.4f) * t, 0.6f, 1, leafDark)
        }
    }
    bMonstera(u, tipsX[0], tipsY[0], 2.6f, leaf, leafHi, leafDark)
    bMonstera(u, tipsX[1], tipsY[1], 2.6f, leaf, leafHi, leafDark)
    bMonstera(u, tipsX[2], tipsY[2], 2.3f, leaf, leafHi, leafDark)
    bbox(u, 2.2f, 25, 7.6f, 6.6f, Pal.outline)
    bbox(u, 2.6f, 25.4f, 6.8f, 5.8f, Color(0xFFC89A58))
    for (y in 0 until 3) {
        for (x in 0 until 4) {
            bbox(u, 2.6f + x * 1.8f + (y % 2) * 0.9f, 26.2f + y * 1.7f, 0.9f, 0.9f, Color(0xFFA07838))
        }
    }
    bbox(u, 2.2f, 25, 7.6f, 0.8f, node)
    // a shell on the floor
    bScallop(u, 56.5f, 37, Color(0xFFFFB6C9), Color(0xFFE58AA0))
}

private fun DrawScope.bathKerajaan(u: Float, now: Long) {
    val mortar = Color(0xFF6E6A80)
    val stone = Color(0xFFA19DB0)
    val stoneHi = Color(0xFFB8B4C6)
    val stoneDark = Color(0xFF8A8698)
    val red = Color(0xFFB8283A)
    val redDark = Color(0xFF861A2A)
    val gold = Color(0xFFE8B84A)
    val goldHi = Color(0xFFFFE08A)
    val goldDark = Color(0xFFA87A24)
    // stone blocks under a plain stone lintel
    bbox(u, 0, 0, 64, 30, mortar)
    bbox(u, 0, 0, 64, 4.4f, stoneDark)
    bbox(u, 0, 3.8f, 64, 0.6f, balpha(Color.Black, 0.12f))
    for (row in 0 until 6) {
        val y = 5 + row * 4
        val off = bpick(row % 2 == 0, 0, 5)
        for (k in 0 until 7) {
            val x = k * 10 + off - 5
            val c = bpick((k * 3 + row) % 4 == 0, stoneHi, bpick((k + row * 2) % 5 == 0, stoneDark, stone))
            bbox(u, x + 0.4f, y + 0.4f, 9.2f, 3.2f, c)
            bbox(u, x + 0.4f, y + 0.4f, 9.2f, 0.4f, balpha(Color.White, 0.18f))
            bbox(u, x + 0.4f, y + 3.2f, 9.2f, 0.4f, balpha(Color.Black, 0.12f))
        }
    }
    bbox(u, 0, 29, 64, 1, Color(0xFF5A566A))
    // marble floor
    val vein = Color(0xFFD2CCDC)
    bbox(u, 0, 30, 64, 10, Color(0xFFEDEAF2))
    for (row in 0 until 2) {
        for (k in 0 until 9) {
            val x = k * 8 + bpick(row == 0, 0, -4)
            val y = 30 + row * 5
            bbox(u, x, y, 8, 0.3f, Color(0xFFC6BFD2))
            bbox(u, x, y, 0.3f, 5, Color(0xFFC6BFD2))
            bbox(u, x + 1.5f, y + 1.5f, 1.4f, 0.3f, vein)
            bbox(u, x + 2.8f, y + 1.8f, 1.6f, 0.3f, vein)
            bbox(u, x + 4.3f, y + 2.3f, 1.2f, 0.3f, vein)
        }
    }
    bbox(u, 0, 30, 64, 0.5f, balpha(Color.Black, 0.15f))
    // a red banner with a crown, swaying a little
    bbox(u, 42.4f, 5.4f, 8.4f, 1, Pal.outline)
    bbox(u, 42.6f, 5.6f, 8, 0.6f, gold)
    val wave = bsin(now / 1400.0) * 0.035f
    for (r in 0 until 14) {
        val y = 6.4f + r
        val x0 = 43.2f + wave * r
        if (r < 12) {
            bbox(u, x0, y, 6.4f, 1, Pal.outline)
            bbox(u, x0 + 0.5f, y, 5.4f, 1, red)
            bbox(u, x0 + 0.5f, y, 0.5f, 1, redDark)
            bbox(u, x0 + 1.2f, y, 0.4f, 1, gold)
            bbox(u, x0 + 4.8f, y, 0.4f, 1, gold)
        } else {
            val w = 3.2f - (r - 12) * 1.4f
            bbox(u, x0, y, w, 1, Pal.outline)
            bbox(u, x0 + 0.5f, y, w - 1, 1, red)
            bbox(u, x0 + 6.4f - w, y, w, 1, Pal.outline)
            bbox(u, x0 + 6.9f - w, y, w - 1, 1, red)
        }
    }
    val ex = 46.4f + wave * 6
    bbox(u, ex - 1.6f, 11.4f, 3.2f, 1.2f, gold)
    bbox(u, ex - 1.6f, 10, 0.8f, 1.4f, gold)
    bbox(u, ex - 0.4f, 9.4f, 0.8f, 2, gold)
    bbox(u, ex + 0.8f, 10, 0.8f, 1.4f, gold)
    bbox(u, ex - 1.6f, 11.4f, 3.2f, 0.3f, goldHi)
    bbox(u, ex - 0.3f, 11.7f, 0.6f, 0.6f, Color(0xFF4A6AC0))
    bbox(u, ex - 1.8f, 13.6f, 3.6f, 0.4f, goldDark)
    // ornate gold mirror with a crest
    bbox(u, 2.8f, 3.6f, 10.4f, 12.4f, Pal.outline)
    bbox(u, 3.3f, 4.1f, 9.4f, 11.4f, gold)
    bbox(u, 3.3f, 14.6f, 9.4f, 0.9f, goldDark)
    bbox(u, 11.8f, 4.1f, 0.9f, 11.4f, goldDark)
    bbox(u, 3.3f, 4.1f, 9.4f, 0.5f, goldHi)
    bbox(u, 4.6f, 5.4f, 6.8f, 8.8f, Pal.outline)
    bbox(u, 5, 5.8f, 6, 8, Color(0xFFDDE9F2))
    bbox(u, 6, 6.8f, 0.8f, 3, Color.White)
    bbox(u, 7.2f, 6.8f, 0.6f, 1.4f, Color.White)
    for (k in 0 until 4) {
        val cx = bpick(k % 2 == 0, 3.6f, 11.6f)
        val cy = bpick(k < 2, 4.4f, 14.4f)
        bbox(u, cx, cy, 0.8f, 0.8f, goldHi)
    }
    bbox(u, 6, 2.2f, 4, 1.6f, Pal.outline)
    bbox(u, 6.4f, 2.6f, 3.2f, 1.2f, gold)
    bbox(u, 7.4f, 1.4f, 1.2f, 1, Pal.outline)
    bbox(u, 7.6f, 1.6f, 0.8f, 0.8f, gold)
    bbox(u, 7.6f, 2.8f, 0.8f, 0.8f, red)
    bShower(u, gold, gold, goldHi)
    bTowel(u, gold, Color(0xFF6A3A9A), gold, red, gold)
    // a candelabra standing in the corner
    bbox(u, 2.8f, 30.4f, 6.4f, 1.4f, Pal.outline)
    bbox(u, 3.2f, 30.6f, 5.6f, 0.7f, goldDark)
    bbox(u, 4.4f, 29, 3.2f, 1.6f, Pal.outline)
    bbox(u, 4.8f, 29.3f, 2.4f, 1, gold)
    bbox(u, 5.4f, 22.1f, 1.2f, 7.1f, Pal.outline)
    bbox(u, 5.7f, 22.3f, 0.6f, 6.9f, gold)
    bbox(u, 5, 25.4f, 2, 1, Pal.outline)
    bbox(u, 5.3f, 25.6f, 1.4f, 0.6f, goldHi)
    bbox(u, 2.2f, 21.7f, 7.6f, 1.2f, Pal.outline)
    bbox(u, 2.5f, 21.9f, 7, 0.6f, gold)
    for (k in 0 until 3) {
        val cx = 2.8f + k * 3.2f
        val top = bpick(k == 1, 17.6f, 18.6f)
        bbox(u, cx - 0.9f, 20.9f, 1.8f, 1, Pal.outline)
        bbox(u, cx - 0.6f, 21.1f, 1.2f, 0.6f, gold)
        bbox(u, cx - 0.7f, top - 0.2f, 1.4f, 21.1f - top, Pal.outline)
        bbox(u, cx - 0.4f, top, 0.8f, 20.9f - top, Color(0xFFF6EED8))
        val flame = 1.3f + bsin(now / 260.0 + k * 2) * 0.25f
        bdisc(u, cx, top - 0.8f, 1.6f, balpha(Color(0xFFFFD23F), 0.14f))
        bbox(u, cx - 0.4f, top - flame, 0.8f, flame, Color(0xFFF7A34B))
        bbox(u, cx - 0.2f, top - flame + 0.4f, 0.4f, flame - 0.5f, Color(0xFFFFE89A))
    }
}

private fun DrawScope.bathMasaDepan(u: Float, now: Long) {
    val white = Color(0xFFEEF2F8)
    val shade = Color(0xFFD6DCE8)
    val neon = Color(0xFF3FE0F0)
    val glow = 0.55f + 0.25f * bsin(now / 1100.0)
    // white panels with cyan neon seams
    bbox(u, 0, 0, 64, 30, white)
    bbox(u, 0, 0, 64, 4.4f, Color(0xFFE2E7F0))
    for (k in 0 until 4) {
        val x = k * 16
        bbox(u, x + 0.8f, 6, 14.4f, 0.4f, Color.White)
        bbox(u, x + 0.8f, 16.4f, 14.4f, 0.4f, shade)
        bbox(u, x + 0.8f, 18.6f, 14.4f, 0.4f, Color.White)
        bbox(u, x + 0.8f, 27.6f, 14.4f, 0.4f, shade)
    }
    bbox(u, 0, 4.4f, 64, 1.2f, balpha(neon, glow * 0.25f))
    bbox(u, 0, 4.8f, 64, 0.4f, balpha(neon, glow))
    bbox(u, 0, 17.0f, 64, 1.4f, balpha(neon, glow * 0.25f))
    bbox(u, 0, 17.5f, 64, 0.4f, balpha(neon, glow))
    for (k in 0 until 2) {
        val x = 16 + k * 32
        bbox(u, x - 0.7f, 5.6f, 1.4f, 23, balpha(neon, glow * 0.25f))
        bbox(u, x - 0.2f, 5.6f, 0.4f, 23, balpha(neon, glow))
    }
    bbox(u, 0, 28.4f, 64, 1.6f, Color(0xFF3A4058))
    bbox(u, 0, 28.9f, 64, 0.4f, balpha(neon, glow))
    // glossy dark floor with light strips
    bbox(u, 0, 30, 64, 10, Color(0xFF262A3A))
    for (k in 0 until 8) {
        bbox(u, k * 8, 30, 0.3f, 10, Color(0xFF343A50))
    }
    bbox(u, 0, 34.8f, 64, 0.3f, Color(0xFF343A50))
    for (k in 0 until 2) {
        val y = 32.6f + k * 4.6f
        bbox(u, 0, y, 64, 0.4f, balpha(neon, 0.35f + glow * 0.3f))
        val dot = (bfrac(now, 7000) + k * 0.5f) % 1f * 72 - 4
        bbox(u, dot, y - 0.2f, 3, 0.8f, balpha(Color.White, 0.7f))
    }
    for (k in 0 until 4) {
        bbox(u, 3 + k * 17, 31, 0.6f, 8, balpha(Color.White, 0.06f))
    }
    // hologram mirror with a slow scanline
    bbox(u, 2.8f, 3.6f, 10.4f, 12.4f, Pal.outline)
    bbox(u, 3.3f, 4.1f, 9.4f, 11.4f, Color(0xFF4A5270))
    bbox(u, 3.3f, 4.1f, 9.4f, 0.5f, Color(0xFF6A7494))
    bbox(u, 4.3f, 5.1f, 7.4f, 9.4f, Color(0xFF1C3448))
    for (k in 0 until 5) {
        bbox(u, 4.3f, 5.6f + k * 2, 7.4f, 0.3f, balpha(neon, 0.15f))
    }
    val hc = balpha(neon, 0.45f + 0.25f * bsin(now / 700.0))
    bbox(u, 5.8f, 8, 1.8f, 1, hc)
    bbox(u, 8.4f, 8, 1.8f, 1, hc)
    bbox(u, 5.8f, 9, 4.4f, 1, hc)
    bbox(u, 6.6f, 10, 2.8f, 1, hc)
    bbox(u, 7.4f, 11, 1.2f, 0.8f, hc)
    val scan = 5.1f + bfrac(now, 3200) * 8.9f
    bbox(u, 4.3f, scan - 1, 7.4f, 1, balpha(neon, 0.12f))
    bbox(u, 4.3f, scan, 7.4f, 0.5f, balpha(neon, 0.55f))
    bbox(u, 4.3f, 5.1f, 1.4f, 0.3f, neon)
    bbox(u, 4.3f, 5.1f, 0.3f, 1.4f, neon)
    bbox(u, 10.3f, 14.2f, 1.4f, 0.3f, neon)
    bbox(u, 11.4f, 13.1f, 0.3f, 1.4f, neon)
    bShower(u, Color(0xFFB8C2D4), Color(0xFF8E98AC), neon)
    bTowel(u, Color(0xFFB8C2D4), Color(0xFFF4F8FF), neon, Color(0xFFE05AC8), Color(0xFFFF9FE6))
    // a little cleaning robot
    val bob = bsin(now / 650.0) * 0.25f
    val rx = 6.5f
    val ry = 27.6f + bob
    val body = Color(0xFFF4F8FF)
    boval(u, rx, 31.4f, 4, 0.6f, balpha(Color.Black, 0.25f))
    bbox(u, rx - 3.6f, ry + 1.6f, 7.2f, 1.6f, Pal.outline)
    for (k in 0 until 4) {
        val bx = rx - 3.2f + ((k + btick(now, 220)) % 4) * 1.7f
        bbox(u, bx, ry + 2.1f, 0.8f, 0.7f, Color(0xFF6A7494))
    }
    boval(u, rx, ry - 2, 2.8f, 2.2f, Pal.outline, ry - 1)
    boval(u, rx, ry - 2, 2.3f, 1.7f, body, ry - 1)
    boval(u, rx, ry, 4.4f, 2.6f, Pal.outline)
    boval(u, rx, ry, 3.9f, 2.1f, body)
    bbox(u, rx - 3.9f, ry + 0.6f, 7.8f, 0.8f, Color(0xFFC8D0E0))
    bbox(u, rx - 3.4f, ry - 0.4f, 6.8f, 0.4f, balpha(neon, glow))
    bbox(u, rx - 2, ry - 3.6f, 4, 1.1f, Color(0xFF1C3448))
    val look = bsin(now / 1500.0) * 0.8f
    if (btick(now, 160) % 25 != 0) {
        bbox(u, rx - 0.5f + look, ry - 3.4f, 1, 0.7f, neon)
    }
    bbox(u, rx - 0.2f, ry - 5.8f, 0.4f, 1.8f, Pal.outline)
    bbox(u, rx - 0.5f, ry - 6.6f, 1, 1, bpick(btick(now, 700) % 2 == 0, Color(0xFFFF6B8A), Color(0xFFFFB0C0)))
}

private fun DrawScope.bathAngkasa(u: Float, now: Long) {
    val top = Color(0xFF221840)
    val bottom = Color(0xFF3E2A6A)
    // deep purple space with twinkling stars (none in the top band)
    for (i in 0 until 10) {
        bbox(u, 0, i * 2.2f, 64, 2.2f, bmix(top, bottom, i / 9f))
    }
    for (k in 0 until 22) {
        val sx = bfl((k * 29 + 7) % 64)
        val sy = 6 + bfl((k * 11) % 15)
        val tw = 0.45f + 0.45f * bsin(now / 800.0 + k * 1.7)
        bbox(u, sx, sy, 0.6f, 0.6f, balpha(Color.White, tw))
        if (k % 5 == 0) {
            bbox(u, sx - 0.6f, sy + 0.2f, 1.8f, 0.2f, balpha(Color.White, tw * 0.6f))
            bbox(u, sx + 0.2f, sy - 0.6f, 0.2f, 1.8f, balpha(Color.White, tw * 0.6f))
        }
    }
    // riveted metal band with a soft glowing stripe
    val metal = Color(0xFF5A5A7E)
    val metalHi = Color(0xFF74749A)
    val metalDark = Color(0xFF44446A)
    bbox(u, 0, 21.6f, 64, 8.4f, metal)
    bbox(u, 0, 21.6f, 64, 0.5f, metalHi)
    for (k in 0 until 8) {
        val x = k * 8
        bbox(u, x, 22.1f, 0.3f, 7.9f, metalDark)
        bbox(u, x + 1, 23, 0.6f, 0.6f, metalHi)
        bbox(u, x + 6.4f, 23, 0.6f, 0.6f, metalHi)
        bbox(u, x + 1, 27.6f, 0.6f, 0.6f, metalHi)
        bbox(u, x + 6.4f, 27.6f, 0.6f, 0.6f, metalHi)
    }
    bbox(u, 0, 25.2f, 64, 0.6f, balpha(Color(0xFFFFB84A), 0.5f + 0.2f * bsin(now / 1200.0)))
    bbox(u, 0, 29.2f, 64, 0.8f, metalDark)
    // metal floor plates
    bbox(u, 0, 30, 64, 10, Color(0xFF6C7090))
    for (k in 0 until 4) {
        bbox(u, k * 16, 30, 0.4f, 10, Color(0xFF51547A))
    }
    bbox(u, 0, 35, 64, 0.4f, Color(0xFF51547A))
    for (r in 0 until 3) {
        for (k in 0 until 16) {
            bbox(u, k * 4 + (r % 2) * 2 + 0.6f, 31.6f + r * 2.8f, 1.2f, 0.4f, Color(0xFF8A8EAC))
        }
    }
    bbox(u, 0, 30, 64, 0.5f, balpha(Color.Black, 0.2f))
    // a porthole showing a ringed planet
    val cx = 46f
    val cy = 11.5f
    bdisc(u, cx, cy, 5, Pal.outline)
    bdisc(u, cx, cy, 4.4f, Color(0xFF8A90A8))
    bdisc(u, cx - 0.3f, cy - 0.3f, 4, Color(0xFFB8BED0))
    bdisc(u, cx, cy, 3.3f, Pal.outline)
    bdisc(u, cx, cy, 2.8f, Color(0xFF0E0A24))
    val plx = cx - 0.4f
    val ply = cy + 0.3f
    boval(u, plx, ply, 2.5f, 0.5f, Color(0xFFF6D7A0))
    bdisc(u, plx, ply, 1.5f, Color(0xFFF28C4A))
    bbox(u, plx - 1.4f, ply - 0.2f, 2.8f, 0.5f, Color(0xFFC8643A))
    bbox(u, plx - 0.9f, ply - 1.2f, 0.6f, 0.5f, Color(0xFFFFC08A))
    bbox(u, plx - 2.5f, ply + 0.2f, 5, 0.4f, Color(0xFFF6D7A0))
    bbox(u, cx + 1.2f, cy - 1.8f, 0.4f, 0.4f, balpha(Color.White, 0.5f + 0.5f * bsin(now / 600.0)))
    for (k in 0 until 8) {
        val a = k * 0.7854f
        bbox(u, cx + bcos(a) * 3.9f - 0.3f, cy + bsin(a) * 3.9f - 0.3f, 0.6f, 0.6f, Color(0xFF6C7090))
    }
    // round space mirror
    bdisc(u, 8, 9.6f, 5.6f, Pal.outline)
    bdisc(u, 8, 9.6f, 5.0f, Color(0xFF8A90A8))
    bdisc(u, 7.8f, 9.4f, 4.7f, Color(0xFFB8BED0))
    for (k in 0 until 6) {
        val a = k * 1.0472f
        bbox(u, 8 + bcos(a) * 4.3f - 0.3f, 9.6f + bsin(a) * 4.3f - 0.3f, 0.6f, 0.6f, Color(0xFF6C7090))
    }
    bdisc(u, 8, 9.6f, 3.6f, Pal.outline)
    bdisc(u, 8, 9.6f, 3.1f, Color(0xFFD4E6FF))
    bbox(u, 6, 7.4f, 0.8f, 2.6f, Color.White)
    bbox(u, 7.2f, 7, 0.6f, 1.2f, Color.White)
    bShower(u, Color(0xFFB8BED0), Color(0xFF8A90A8), Color(0xFFDCE0EC))
    bTowel(u, Color(0xFFB8BED0), Color(0xFFF28C4A), Color.White, Color(0xFF4AC0C0), Color.White)
    // a toy rocket on its launch pad
    val red = Color(0xFFE84A5F)
    bbox(u, 2.4f, 30.4f, 7.2f, 1.4f, Pal.outline)
    bbox(u, 2.8f, 30.6f, 6.4f, 0.7f, Color(0xFF8A90A8))
    bbox(u, 8.2f, 30.7f, 0.5f, 0.5f, bpick(btick(now, 500) % 2 == 0, Color(0xFF6BCB77), Color(0xFF2E6A3A)))
    bbox(u, 2.6f, 26, 1.8f, 4.4f, Pal.outline)
    bbox(u, 3, 26.6f, 1.2f, 3.4f, red)
    bbox(u, 7.6f, 26, 1.8f, 4.4f, Pal.outline)
    bbox(u, 7.8f, 26.6f, 1.2f, 3.4f, red)
    val ws = listOf(0.8f, 1.8f, 2.6f, 3.2f)
    for (r in 0 until 4) {
        bbox(u, 6 - ws[r] / 2 - 0.4f, 16.2f + r, ws[r] + 0.8f, 1.4f, Pal.outline)
    }
    bbox(u, 4, 20, 4, 10.4f, Pal.outline)
    bbox(u, 4.4f, 20.4f, 3.2f, 9.6f, Color(0xFFF4F4FA))
    bbox(u, 6.6f, 20.4f, 1, 9.6f, Color(0xFFC8CCDC))
    for (r in 0 until 4) {
        bbox(u, 6 - ws[r] / 2, 16.6f + r, ws[r], 1, red)
    }
    bdisc(u, 6, 23.2f, 1.3f, Pal.outline)
    bdisc(u, 6, 23.2f, 0.9f, Color(0xFF7FC8F8))
    bbox(u, 5.4f, 22.6f, 0.4f, 0.4f, Color.White)
    bbox(u, 4.4f, 27, 3.2f, 0.8f, red)
}

private fun DrawScope.bathNusantara(u: Float, now: Long) {
    val cream = Color(0xFFF2E2C0)
    val soga = Color(0xFFDDB585)
    val sogaDark = Color(0xFF9A6A40)
    val indigo = Color(0xFF34406A)
    val gold = Color(0xFFD9A55B)
    val teak = Color(0xFF6A3E22)
    val teakHi = Color(0xFF8E5A32)
    val teakDark = Color(0xFF4A2A14)
    // batik kawung wall with a thin border under the plain top band
    bbox(u, 0, 0, 64, 22, cream)
    bbox(u, 0, 4.6f, 64, 0.8f, sogaDark)
    for (x in 0 until 64 step 4) {
        bbox(u, x + 1.6f, 4.8f, 0.6f, 0.4f, gold)
    }
    for (j in 0 until 3) {
        for (i in 0 until 12) {
            val gx = i * 6 + (j % 2) * 3
            val gy = 9 + j * 5
            boval(u, gx - 1.6f, gy, 1.3f, 0.9f, soga)
            boval(u, gx + 1.6f, gy, 1.3f, 0.9f, soga)
            boval(u, gx, gy - 1.6f, 0.9f, 1.3f, soga)
            boval(u, gx, gy + 1.6f, 0.9f, 1.3f, soga)
            bbox(u, gx - 1.9f, gy - 0.2f, 0.5f, 0.4f, sogaDark)
            bbox(u, gx + 1.4f, gy - 0.2f, 0.5f, 0.4f, sogaDark)
            bbox(u, gx - 0.2f, gy - 1.9f, 0.4f, 0.5f, sogaDark)
            bbox(u, gx - 0.2f, gy + 1.4f, 0.4f, 0.5f, sogaDark)
            bbox(u, gx - 0.3f, gy - 0.3f, 0.6f, 0.6f, indigo)
        }
    }
    // carved teak panelling
    bbox(u, 0, 22, 64, 8, teak)
    bbox(u, 0, 22, 64, 0.8f, teakHi)
    bbox(u, 0, 22.8f, 64, 0.4f, teakDark)
    for (k in 0 until 8) {
        val x = k * 8
        bbox(u, x + 1, 24, 6, 4.2f, teakDark)
        bbox(u, x + 1.4f, 24.4f, 5.2f, 3.4f, teak)
        bbox(u, x + 3.6f, 25.4f, 0.8f, 1.4f, gold)
        bbox(u, x + 3.1f, 25.9f, 1.8f, 0.4f, gold)
    }
    bbox(u, 0, 29, 64, 1, teakDark)
    // terracotta floor
    bbox(u, 0, 30, 64, 10, Color(0xFF9A4A2A))
    for (row in 0 until 2) {
        for (k in 0 until 12) {
            val x = k * 6 + bpick(row == 0, 0f, -3f)
            val y = 30 + row * 5
            bbox(u, x + 0.3f, y + 0.3f, 5.4f, 4.4f, bpick((k + row) % 3 == 0, Color(0xFFD07448), Color(0xFFC0623A)))
            bbox(u, x + 0.3f, y + 0.3f, 5.4f, 0.4f, Color(0xFFDC8A60))
        }
    }
    bbox(u, 0, 30, 64, 0.5f, balpha(Color.Black, 0.15f))
    // carved Jepara wood mirror
    bbox(u, 2.8f, 4.6f, 10.4f, 11.4f, Pal.outline)
    bbox(u, 3.3f, 5.1f, 9.4f, 10.4f, teak)
    boval(u, 8, 5, 3.8f, 2.4f, Pal.outline, 5.2f)
    boval(u, 8, 5, 3.3f, 1.9f, teak, 5.4f)
    bbox(u, 7.4f, 3.4f, 1.2f, 1.2f, gold)
    bbox(u, 5.4f, 4.2f, 1, 0.5f, teakHi)
    bbox(u, 9.6f, 4.2f, 1, 0.5f, teakHi)
    for (k in 0 until 4) {
        bbox(u, 3.6f, 6 + k * 2.4f, 0.6f, 1.2f, teakHi)
        bbox(u, 11.8f, 6 + k * 2.4f, 0.6f, 1.2f, teakHi)
    }
    bbox(u, 3.3f, 14.6f, 9.4f, 0.9f, teakDark)
    bbox(u, 6.4f, 14.8f, 3.2f, 0.5f, gold)
    bbox(u, 4.6f, 6.2f, 6.8f, 8.2f, Pal.outline)
    bbox(u, 5, 6.6f, 6, 7.4f, Color(0xFFE2EEEA))
    bbox(u, 6, 7.6f, 0.8f, 3, Color.White)
    bbox(u, 7.2f, 7.6f, 0.6f, 1.4f, Color.White)
    bShower(u, Color(0xFFB87040), Color(0xFFC8844A), Color(0xFFE8A86A))
    // towels: a parang batik one and an indigo one
    bTowel(u, teakHi, cream, sogaDark, indigo, cream)
    for (j in 0 until 8) {
        for (i in 0 until 4) {
            if ((i + j) % 3 == 0) {
                bbox(u, 53 + i, 6.8f + j, 1, 1, soga)
            }
        }
    }
    for (j in 0 until 3) {
        bbox(u, 58.6f + (j % 2) * 1.4f, 7.6f + j * 1.1f, 0.6f, 0.6f, cream)
    }
    // gentong (a clay water jar) with a gayung (coconut-shell dipper)
    val clay = Color(0xFFB8643A)
    val clayHi = Color(0xFFD8875A)
    val clayDark = Color(0xFF8A4424)
    boval(u, 6.4f, 27.2f, 5.2f, 4.6f, Pal.outline)
    boval(u, 6.4f, 27.2f, 4.6f, 4.0f, clayDark)
    boval(u, 6.0f, 26.8f, 4.0f, 3.5f, clay)
    boval(u, 4.4f, 25.8f, 0.8f, 1.4f, clayHi)
    bbox(u, 2.6f, 25.2f, 7.6f, 0.5f, clayDark)
    for (k in 0 until 5) {
        bbox(u, 3.0f + k * 1.5f, 25.9f, 0.8f, 0.4f, clayHi)
    }
    bbox(u, 2.8f, 21.4f, 7.2f, 1.8f, Pal.outline)
    bbox(u, 3.2f, 21.8f, 6.4f, 1, clayHi)
    bbox(u, 4.0f, 21.8f, 4.8f, 0.5f, Color(0xFF2E5A8A))
    bbox(u, 4.0f + bfrac(now, 3000) * 4, 21.8f, 0.8f, 0.4f, balpha(Color.White, 0.6f))
    for (s in 0 until 6) {
        bbox(u, 7.8f + s * 0.6f, 20.2f - s * 0.9f, 1.0f, 1.2f, Pal.outline)
    }
    for (s in 0 until 6) {
        bbox(u, 8.0f + s * 0.6f, 20.4f - s * 0.9f, 0.6f, 0.8f, Color(0xFFC89A58))
    }
    bbox(u, 4.6f, 20.4f, 3.8f, 1.4f, Pal.outline)
    bbox(u, 5.0f, 20.6f, 3.0f, 0.8f, Color(0xFF6A4026))
    bbox(u, 5.0f, 20.6f, 3.0f, 0.3f, Color(0xFF9A6A44))
}

private fun DrawScope.bathLaut(u: Float, now: Long) {
    val aqua = Color(0xFF86D8E2)
    val aquaHi = Color(0xFF9EE4EC)
    val aquaLo = Color(0xFF76CCD8)
    val grout = Color(0xFF5EB8C8)
    val deep = Color(0xFF2E7FB8)
    val foam = Color(0xFFE6F8FF)
    // aqua tiles under a plain top band with a wavy edge
    bbox(u, 0, 0, 64, 30, grout)
    bbox(u, 0, 0, 64, 5, Color(0xFF66C2D2))
    for (k in 0 until 16) {
        bbox(u, k * 4 + 0.5f, 4.4f, 3, 0.6f, foam)
    }
    for (row in 0 until 5) {
        val y = bpick(row < 4, 5.4f + row * 4, 24.6f)
        for (k in 0 until 16) {
            val c = bpick((k + row) % 2 == 0, aqua, bpick(k % 3 == 0, aquaHi, aquaLo))
            bbox(u, k * 4 + 0.3f, y + 0.3f, 3.4f, bpick(row < 4, 3.4f, 3.6f), c)
        }
    }
    // mosaic wave band
    bbox(u, 0, 21.4f, 64, 3.2f, deep)
    for (k in 0 until 11) {
        val x = k * 6
        bbox(u, x, 21.8f, 2.5f, 0.9f, foam)
        bbox(u, x + 2.1f, 22.7f, 1.4f, 0.9f, foam)
        bbox(u, x + 3.1f, 23.6f, 2.5f, 0.6f, Color(0xFF5EB8E8))
    }
    bbox(u, 0, 28.6f, 64, 1.4f, deep)
    // mosaic fish
    val fish = listOf(
        "..ooo...",
        ".ooooo.o",
        "oeoooooo",
        ".ooooo.o",
        "..ooo...",
    )
    for (j in 0 until 5) {
        for (i in 0 until 8) {
            val a = fish[j][i]
            val b = fish[j][7 - i]
            if (a == 'o') bbox(u, 40.05f + i, 7.55f + j, 0.9f, 0.9f, Color(0xFFF7A34B))
            if (a == 'e') bbox(u, 40.05f + i, 7.55f + j, 0.9f, 0.9f, Pal.outline)
            if (b == 'o') bbox(u, 53.05f + i, 16.55f + j, 0.9f, 0.9f, Color(0xFFFFD23F))
            if (b == 'e') bbox(u, 53.05f + i, 16.55f + j, 0.9f, 0.9f, Pal.outline)
        }
    }
    // slow bubbles drifting up
    for (k in 0 until 6) {
        val t = (btick(now, 140) + k * 37) % 120
        val by = 28 - t * 0.2f
        val bx = bfl((k * 19 + 11) % 60) + 2 + bsin(now / 900.0 + k) * 0.8f
        if (by > 5.6f) {
            bbox(u, bx, by, 1.2f, 1.2f, balpha(Color.White, 0.35f))
            bbox(u, bx + 0.2f, by + 0.2f, 0.4f, 0.4f, balpha(Color.White, 0.8f))
        }
    }
    // sandy floor with shells
    bbox(u, 0, 30, 64, 10, Color(0xFFEDD9A8))
    bbox(u, 0, 30, 64, 0.6f, Color(0xFFD4BC88))
    for (k in 0 until 40) {
        bbox(u, (k * 23 + 5) % 64, 31 + (k * 7) % 9, 0.5f, 0.5f, bpick(k % 2 == 0, Color(0xFFD4BC88), Color(0xFFF8EACC)))
    }
    bScallop(u, 56, 37.4f, Color(0xFFFFB6C9), Color(0xFFE58AA0))
    bbox(u, 60, 33.4f, 2.2f, 1.6f, Pal.outline)
    bbox(u, 60.3f, 33.7f, 1.6f, 1, Color(0xFFF8EACC))
    bbox(u, 61.4f, 33.0f, 0.8f, 0.8f, Pal.outline)
    // brass porthole mirror
    bdisc(u, 8, 9.6f, 5.6f, Pal.outline)
    bdisc(u, 8, 9.6f, 5.0f, Color(0xFF8E6420))
    bdisc(u, 7.7f, 9.3f, 4.6f, Color(0xFFC9963A))
    bbox(u, 5, 5.2f, 2.4f, 0.6f, Color(0xFFF2CB6A))
    for (k in 0 until 8) {
        val a = k * 0.7854f
        bbox(u, 8 + bcos(a) * 4.2f - 0.3f, 9.6f + bsin(a) * 4.2f - 0.3f, 0.6f, 0.6f, Color(0xFF8E6420))
    }
    bdisc(u, 8, 9.6f, 3.4f, Pal.outline)
    bdisc(u, 8, 9.6f, 2.9f, Color(0xFFD8F4F8))
    bbox(u, 6.4f, 7.6f, 0.8f, 2.2f, Color.White)
    bbox(u, 7.6f, 7.2f, 0.6f, 1, Color.White)
    bShower(u, Color(0xFFC9963A), Color(0xFFC9963A), Color(0xFFF2CB6A))
    bTowel(u, Color(0xFFC9963A), Color(0xFFF4F8FF), Color(0xFF2E4A8A), Color(0xFFFF7F6A), Color.White)
    // coral on a rock
    val sway = bsin(now / 1100.0) * 0.3f
    val coral = Color(0xFFFF6F7F)
    val coralHi = Color(0xFFFF9FA8)
    val fan = Color(0xFFF7A34B)
    val fanDark = Color(0xFFD9782E)
    boval(u, 8.6f + sway, 23, 3, 3.4f, Pal.outline)
    boval(u, 8.6f + sway, 23, 2.5f, 2.9f, fan)
    for (k in 0 until 3) {
        bbox(u, 7.3f + k * 1.2f + sway, 21, 0.3f, 4, fanDark)
    }
    bbox(u, 7.3f + sway, 22.6f, 2.6f, 0.3f, fanDark)
    bbox(u, 8.4f, 26, 0.5f, 4, fanDark)
    val cxs = listOf(3.6f, 1.8f, 1.8f, 5.6f, 4.4f, 2.6f)
    val cys = listOf(21f, 23f, 26f, 19.5f, 24f, 18.8f)
    val cws = listOf(1.2f, 1f, 2.4f, 1f, 2.2f, 1f)
    val chs = listOf(9f, 4f, 1f, 5f, 1f, 2.6f)
    for (k in 0 until 6) {
        val sx = sway * (30 - cys[k]) / 10
        bbox(u, cxs[k] + sx - 0.4f, cys[k] - 0.4f, cws[k] + 0.8f, chs[k] + 0.8f, Pal.outline)
    }
    for (k in 0 until 6) {
        val sx = sway * (30 - cys[k]) / 10
        bbox(u, cxs[k] + sx, cys[k], cws[k], chs[k], coral)
        bbox(u, cxs[k] + sx, cys[k], 0.4f, chs[k], coralHi)
    }
    boval(u, 6.4f, 31, 5.4f, 1.8f, Pal.outline)
    boval(u, 6.4f, 31.2f, 4.8f, 1.4f, Color(0xFF7A8AA0))
    bbox(u, 3.4f, 30, 2, 0.4f, Color(0xFF9AAAC0))
    bbox(u, 9.2f, 29.2f, 1, 2.4f, fan)
    bbox(u, 8.4f, 30, 2.6f, 0.8f, fan)
}

private fun DrawScope.bathPermen(u: Float, now: Long) {
    val cream = Color(0xFFFFF4F0)
    val pink = Color(0xFFFFC4DA)
    val mint = Color(0xFFC8F2E0)
    val frost = Color(0xFFFF8FB8)
    // diagonal candy stripes below a plain cream top band
    bbox(u, 0, 0, 64, 30, cream)
    for (y in 6 until 23) {
        for (k in 0 until 10) {
            val x = k * 8 - (y % 8)
            bbox(u, x, y, 3, 1, pink)
            bbox(u, x + 4.5f, y, 1.5f, 1, mint)
        }
    }
    bbox(u, 0, 5, 64, 1, frost)
    for (x in 0 until 64 step 5) {
        bbox(u, x + 1, 6, 2, 1, frost)
        bbox(u, x + 1.5f, 7, 1, bpick(x % 10 == 0, 1f, 0.5f), frost)
    }
    bbox(u, 0, 5.2f, 64, 0.3f, balpha(Color.White, 0.5f))
    // wafer wainscoting
    val wafer = Color(0xFFE8B070)
    val waferDark = Color(0xFFC98E50)
    bbox(u, 0, 22.6f, 64, 6.4f, wafer)
    bbox(u, 0, 22.6f, 64, 0.8f, Color(0xFFFFF6E0))
    for (x in 0 until 64 step 3) {
        bbox(u, x, 23.4f, 0.4f, 5.6f, waferDark)
    }
    bbox(u, 0, 26, 64, 0.4f, waferDark)
    bbox(u, 0, 29, 64, 1, frost)
    // chocolate tile floor
    bbox(u, 0, 30, 64, 10, Color(0xFF5A3420))
    for (row in 0 until 2) {
        for (k in 0 until 8) {
            val x = k * 8
            val y = 30 + row * 5
            bbox(u, x + 0.4f, y + 0.4f, 7.2f, 4.2f, Color(0xFF7A4A2E))
            bbox(u, x + 0.4f, y + 0.4f, 7.2f, 0.6f, Color(0xFF9A6440))
            bbox(u, x + 0.4f, y + 0.4f, 0.6f, 4.2f, Color(0xFF9A6440))
            bbox(u, x + 1.6f, y + 1.6f, 4.8f, 1.8f, Color(0xFF6E4228))
        }
    }
    // lollipop mirror with a slowly turning swirl
    val lx = 8f
    val ly = 8.8f
    bbox(u, lx - 0.9f, 13, 1.8f, 7.6f, Pal.outline)
    bbox(u, lx - 0.5f, 13, 1, 7.2f, Color.White)
    bdisc(u, lx, ly, 5.6f, Pal.outline)
    bdisc(u, lx, ly, 5.0f, frost)
    val spin = now / 2500.0
    for (k in 0 until 10) {
        val a = k * 0.6283f + spin
        bbox(u, lx + bcos(a) * 4.1f - 0.6f, ly + bsin(a) * 4.1f - 0.6f, 1.2f, 1.2f, Color.White)
        val a2 = a + 0.31f
        bbox(u, lx + bcos(a2) * 4.3f - 0.4f, ly + bsin(a2) * 4.3f - 0.4f, 0.8f, 0.8f, Color(0xFFFFD23F))
    }
    bdisc(u, lx, ly, 3.4f, Pal.outline)
    bdisc(u, lx, ly, 2.9f, Color(0xFFEFF8FF))
    bbox(u, lx - 1.8f, ly - 1.6f, 0.8f, 2, Color.White)
    bbox(u, lx - 0.6f, ly - 2, 0.6f, 1, Color.White)
    bbox(u, lx - 2.4f, 15, 4.8f, 1.8f, Pal.outline)
    bbox(u, lx - 2, 15.3f, 1.6f, 1.2f, Color(0xFF9B7BFF))
    bbox(u, lx + 0.4f, 15.3f, 1.6f, 1.2f, Color(0xFF9B7BFF))
    bbox(u, lx - 0.5f, 15.3f, 1, 1.2f, Color(0xFFC8B4FF))
    bShower(u, frost, Color(0xFFFFC4DA), Color.White)
    // candy-cane rack with sweet towels
    bTowel(u, Color.White, Color(0xFF8EE0C0), frost, Color(0xFFFFE070), Color.White)
    for (x in 0 until 5) {
        bbox(u, 52.4f + x * 2, 5.8f, 0.8f, 0.8f, Color(0xFFE84A5F))
    }
    // a big candy jar on the floor
    val jx = 2f
    val jb = 31.6f
    val candy = listOf(
        Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77),
        Color(0xFF7FC8F8), Color(0xFF9B7BFF), Color(0xFFFF8FB8),
    )
    bbox(u, jx, jb - 8, 8.4f, 8, Pal.outline)
    bbox(u, jx + 0.5f, jb - 7.5f, 7.4f, 7, Color(0xFFE6F6FF))
    for (j in 0 until 3) {
        for (i in 0 until 3) {
            val cx = jx + 1.3f + i * 2.2f + (j % 2) * 0.6f
            val cy = jb - 2.4f - j * 2.0f
            bdisc(u, cx + 0.9f, cy + 0.9f, 1, candy[(i + j * 2) % 6])
            bbox(u, cx + 0.5f, cy + 0.4f, 0.4f, 0.4f, balpha(Color.White, 0.8f))
        }
    }
    bbox(u, jx + 0.8f, jb - 7, 0.5f, 5, balpha(Color.White, 0.7f))
    bbox(u, jx - 0.4f, jb - 9.6f, 9.2f, 1.8f, Pal.outline)
    bbox(u, jx, jb - 9.3f, 8.4f, 1.1f, frost)
    bbox(u, jx + 3.4f, jb - 10.8f, 1.6f, 1.4f, Pal.outline)
    bbox(u, jx + 3.7f, jb - 10.5f, 1, 0.8f, Color(0xFFE84A5F))
    if (btick(now, 400) % 5 == 0) {
        bbox(u, jx + 6.6f, jb - 6.4f, 0.6f, 1.8f, Color.White)
        bbox(u, jx + 6.0f, jb - 5.8f, 1.8f, 0.6f, Color.White)
    }
}
