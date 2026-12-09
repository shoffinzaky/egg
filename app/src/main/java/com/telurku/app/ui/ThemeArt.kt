package com.telurku.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.telurku.app.game.Accessory
import com.telurku.app.game.Decor
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

// Art for the v13 themes (Nusantara, Bawah Laut, Negeri Permen) and the themed house fronts.
// Bedroom: 64 x 40 art pixels, floor from row 34. Kitchen: 64 x 34. Front yard: half-size pixels (128 x 68).

// ---------- small helpers ----------

/** A rectangle in art pixels of size [u]. Solid colours get a hair of overlap so no seams show. */
private fun DrawScope.box(u: Float, x: Number, y: Number, w: Number, h: Number, c: Color) {
    val wf = w.toFloat()
    val hf = h.toFloat()
    if (wf <= 0f || hf <= 0f) return
    val pad = if (c.alpha >= 1f) 0.4f else 0f
    drawRect(c, Offset(x.toFloat() * u, y.toFloat() * u), Size(wf * u + pad, hf * u + pad))
}

/** A filled ellipse drawn as rows; rows at or below [yMax] are cut off. */
private fun DrawScope.oval(u: Float, cx: Number, cy: Number, rx: Number, ry: Number, c: Color, yMax: Number = 9999f) {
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
        box(u, x0 - half, y, half * 2f, hh, c)
    }
}

private fun DrawScope.disc(u: Float, cx: Number, cy: Number, r: Number, c: Color, yMax: Number = 9999f) =
    oval(u, cx, cy, r, r, c, yMax)

private fun <T> pick(c: Boolean, a: T, b: T): T = if (c) a else b
private fun sinf(x: Number): Float = sin(x.toDouble()).toFloat()
private fun cosf(x: Number): Float = cos(x.toDouble()).toFloat()
private fun sqrtf(x: Number): Float = sqrt(x.toDouble()).toFloat()
private fun atan2f(y: Number, x: Number): Float = atan2(y.toDouble(), x.toDouble()).toFloat()
private fun fl(x: Number): Float = x.toFloat()
private fun ifloor(x: Number): Int = floor(x.toDouble()).toInt()
private fun minf(a: Number, b: Number): Float = kotlin.math.min(a.toFloat(), b.toFloat())
private fun maxf(a: Number, b: Number): Float = kotlin.math.max(a.toFloat(), b.toFloat())
private fun alpha(c: Color, a: Number): Color = c.copy(alpha = a.toFloat().coerceIn(0f, 1f))
private fun mix(a: Color, b: Color, t: Number): Color = lerp(a, b, t.toFloat().coerceIn(0f, 1f))
/** How many [ms] steps have passed (a slow counter for animation). */
private fun tick(now: Long, ms: Int): Int = ((now / ms) % 1_000_000L).toInt()
/** Where we are inside the current [ms] cycle, 0..1. */
private fun frac(now: Long, ms: Int): Float = (now % ms) / ms.toFloat()

// ---------- bedroom ----------

/** Bedroom walls of the v13 themes (DINDING_BATIK, DINDING_LAUT, DINDING_PERMEN), painted over the plain wall like drawThemeWall. */
fun DrawScope.drawThemeWall2(placed: Set<Decor>, px: Float, now: Long) {
    val u = px
    val h = 34f
    if (Decor.DINDING_BATIK in placed) {
        val cream = Color(0xFFF2E2C0)
        val soga = Color(0xFF9A5A30)
        val sogaDark = Color(0xFF5A3620)
        val indigo = Color(0xFF34406A)
        val gold = Color(0xFFD9A55B)
        box(u, 0, 0, 64, h, cream)
        // kawung: fat diagonal ovals; their tips meet in four-petal flowers around indigo dots
        val tile = listOf(
            ".b......",
            "bbbd....",
            ".bbbbd..",
            ".bbcbbd.",
            ".dbbcbb.",
            "..dbbbb.",
            "....dbbb",
            "......b.",
        )
        for (ty in 0 until 3) {
            for (tx in 0 until 8) {
                val flip = (tx + ty) % 2 == 1
                for (j in 0 until 8) {
                    for (i in 0 until 8) {
                        val ch = pick(flip, tile[j][7 - i], tile[j][i])
                        val x = tx * 8 + i
                        val y = ty * 8 + j
                        if (ch == 'b') box(u, x, y, 1, 1, soga)
                        if (ch == 'd') box(u, x, y, 1, 1, sogaDark)
                        if (ch == 'c') box(u, x, y, 1, 1, gold)
                    }
                }
                box(u, tx * 8 - 0.5f, ty * 8 - 0.5f, 1, 1, indigo)
            }
        }
        // parang band along the bottom
        box(u, 0, 24, 64, h - 24, sogaDark)
        for (y in 25 until 34) {
            for (x in 0 until 64) {
                val m = (x + y) % 7
                if (m == 0 || m == 1) box(u, x, y, 1, 1, soga)
                if (m == 2) box(u, x, y, 1, 1, gold)
                if (m == 5 && y % 2 == 0) box(u, x, y, 1, 1, cream)
            }
        }
        box(u, 0, 24, 64, 0.8f, gold)
        box(u, 0, 24.8f, 64, 0.4f, sogaDark)
    }
    if (Decor.DINDING_LAUT in placed) {
        val top = Color(0xFF3FA9E0)
        val deep = Color(0xFF16457F)
        for (i in 0 until 9) box(u, 0, i * 3.8f, 64, 3.8f, mix(top, deep, i / 8f))
        // light rays from the surface, gently shimmering
        for (k in 0 until 3) {
            val x0 = 6f + k * 21
            val a = 0.07f + 0.04f * sinf(now / 900.0 + k * 2)
            for (row in 0 until 28) box(u, x0 + row * 0.35f, row, 3f + row * 0.12f, 1, alpha(Color.White, a * (1f - row / 30f)))
        }
        // a far fish drifting past
        val fx = fl(tick(now, 110) % 84) - 10f
        val fish = Color(0xFF1E5A96)
        box(u, fx, 19, 3, 1.4f, fish)
        box(u, fx + 0.5f, 18.6f, 2, 0.4f, fish)
        box(u, fx - 1.2f, 18.8f, 1.2f, 1.8f, fish)
        // seaweed swaying at the sides
        val weed = Color(0xFF2E9A6A)
        val weedHi = Color(0xFF5CC48A)
        for (j in 0 until 4) {
            val sx = pick(j < 2, 2f + j * 3, 57f + j * 2)
            for (seg in 0 until 9) {
                val off = sinf(now / 700.0 + seg * 0.6 + j) * seg * 0.14f
                box(u, sx + off, 33 - seg, 1, 1, pick(seg % 3 == 0, weedHi, weed))
            }
        }
        // bubbles rising
        for (k in 0 until 9) {
            val bx = fl((k * 23 + 5) % 64) + sinf(now / 400.0 + k) * 0.8f
            val by = 34f - (tick(now, 70) + k * 17) % 38
            val s = pick(k % 3 == 0, 1.5f, 1f)
            box(u, bx, by, s, s, alpha(Color.White, 0.45f))
            box(u, bx, by, s * 0.5f, s * 0.5f, alpha(Color.White, 0.8f))
        }
    }
    if (Decor.DINDING_PERMEN in placed) {
        val base = Color(0xFFFFF0F5)
        val pink = Color(0xFFFFC4DA)
        val mint = Color(0xFFC8F2E0)
        box(u, 0, 0, 64, h, base)
        for (x in 0 until 64 step 8) {
            box(u, x, 0, 3, h, pink)
            box(u, x + 4.5f, 0, 2, h, mint)
        }
        // sprinkles
        val spr = listOf(Color(0xFFFF6B8A), Color(0xFFFFD23F), Color(0xFF7FC8F8), Color(0xFF9B7BFF))
        for (k in 0 until 26) {
            val sx = (k * 29 + 3) % 64
            val sy = 6 + (k * 13) % 20
            box(u, sx, sy, pick(k % 2 == 0, 1.2f, 0.6f), pick(k % 2 == 0, 0.6f, 1.2f), spr[k % 4])
        }
        // wafer band at the bottom
        val wafer = Color(0xFFE8B070)
        val waferDark = Color(0xFFC98E50)
        box(u, 0, 27, 64, 7, wafer)
        box(u, 0, 27, 64, 0.8f, Color(0xFFFFF6E0))
        for (x in 0 until 64 step 3) box(u, x, 27.8f, 0.4f, 6.2f, waferDark)
        box(u, 0, 30.6f, 64, 0.4f, waferDark)
        // pink frosting dripping from the top
        val frost = Color(0xFFFF8FB8)
        box(u, 0, 0, 64, 2, frost)
        for (x in 0 until 64 step 4) {
            box(u, x + 0.5f, 2, 3, 1, frost)
            box(u, x + 1, 3, 2, pick(x % 8 == 0, 2f, 1f), frost)
        }
        box(u, 0, 0.5f, 64, 0.5f, alpha(Color.White, 0.5f))
    }
}

/** v13 rugs (KARPET_SONGKET, KARPET_PASIR, KARPET_COKELAT). Returns true when one was drawn (then the default rug is skipped). */
fun DrawScope.drawThemeRug2(placed: Set<Decor>, px: Float, now: Long): Boolean {
    val u = px
    if (Decor.KARPET_SONGKET in placed) {
        val red = Color(0xFF7A1E2A)
        val gold = Color(0xFFE0B13A)
        val shine = Color(0xFFFFF0B0)
        // gold fringe threads at both ends
        for (j in 0 until 4) {
            box(u, 16.4f, 35.8f + j, 1.2f, 0.4f, gold)
            box(u, 46.4f, 35.8f + j, 1.2f, 0.4f, gold)
        }
        box(u, 17.5f, 35.5f, 29, 4, gold)
        box(u, 18, 36, 28, 3, red)
        box(u, 18, 36.5f, 28, 0.3f, gold)
        box(u, 18, 38.2f, 28, 0.3f, gold)
        // a row of gold diamonds woven in
        for (k in 0 until 7) {
            val cx = 19.5f + k * 4
            box(u, cx + 0.6f, 36.9f, 0.8f, 1.2f, gold)
            box(u, cx, 37.2f, 2, 0.6f, gold)
        }
        // a glint travelling along the gold thread
        val sx = 18f + tick(now, 80) % 50
        if (sx < 45.5f) box(u, sx, 36.4f, 1, 0.5f, shine)
        return true
    }
    if (Decor.KARPET_PASIR in placed) {
        val sand = Color(0xFFF2D9A0)
        val sandDark = Color(0xFFD9B97A)
        box(u, 18, 35.6f, 28, 3.8f, sand)
        box(u, 17, 36.2f, 30, 2.6f, sand)
        box(u, 18, 39f, 28, 0.4f, sandDark)
        for (k in 0 until 14) box(u, 18.5f + (k * 7) % 27, 36.2f + (k % 3) * 1.1f, 0.5f, 0.5f, sandDark)
        // a pink scallop shell
        val pink = Color(0xFFFF9FB2)
        val pinkDark = Color(0xFFE07A90)
        box(u, 21.5f, 37, 3, 1.4f, pink)
        box(u, 22, 36.5f, 2, 0.6f, pink)
        box(u, 22.6f, 36.8f, 0.3f, 1.6f, pinkDark)
        box(u, 23.4f, 36.8f, 0.3f, 1.6f, pinkDark)
        box(u, 22.5f, 38.4f, 1, 0.5f, pinkDark)
        // an orange starfish
        val star = Color(0xFFF7A34B)
        box(u, 31.5f, 37.2f, 3.4f, 0.8f, star)
        box(u, 32.8f, 36.3f, 0.8f, 2.7f, star)
        box(u, 32.6f, 37.3f, 0.5f, 0.5f, Color(0xFFFFD27A))
        // a little spiral shell
        box(u, 40, 36.8f, 2.4f, 1.6f, Color(0xFFFFF6E6))
        box(u, 42.2f, 37.4f, 0.9f, 0.8f, Color(0xFFE8C9A0))
        box(u, 40.6f, 37.3f, 0.8f, 0.5f, Color(0xFFD9A57A))
        // a wet wave line that comes and goes
        val wash = frac(now, 3000)
        if (wash < 0.5f) box(u, 18, 35.6f, 28, 0.4f, alpha(Color.White, 0.6f - wash))
        return true
    }
    if (Decor.KARPET_COKELAT in placed) {
        val dark = Color(0xFF4A2A1A)
        val choc = Color(0xFF7B4A2E)
        val hi = Color(0xFF9C6440)
        val floor = Color(0xFFC98B5B)
        box(u, 17.5f, 35.5f, 29, 4, dark)
        for (i in 0 until 7) {
            for (j in 0 until 2) {
                val x = 18f + i * 4
                val y = 36f + j * 1.5f
                box(u, x + 0.3f, y + 0.15f, 3.4f, 1.2f, choc)
                box(u, x + 0.3f, y + 0.15f, 3.4f, 0.4f, hi)
            }
        }
        // a bite out of one corner
        box(u, 17.5f, 35.5f, 1.4f, 1.4f, floor)
        box(u, 18.9f, 35.5f, 0.7f, 0.7f, floor)
        box(u, 17.5f, 36.9f, 0.7f, 0.6f, floor)
        // red wrapper with a strip of silver foil at the other end
        box(u, 39.4f, 35.2f, 0.9f, 4.6f, Color(0xFFDDE3EA))
        box(u, 40.3f, 35.2f, 6.7f, 4.6f, Color(0xFFE84A5F))
        box(u, 40.3f, 35.2f, 6.7f, 0.5f, Color(0xFFFF7B8A))
        box(u, 41.8f, 36.6f, 3.8f, 1.6f, Color(0xFFFFF6E0))
        box(u, 43.2f, 37, 1, 0.8f, Color(0xFFE84A5F))
        return true
    }
    return false
}

/** v13 bedroom furniture (GAMELAN, TERUMBU, LOLIPOP), animated a little where fun (bubbles, shimmer, note). */
fun DrawScope.drawThemeFurniture2(placed: Set<Decor>, px: Float, now: Long) {
    val u = px
    if (Decor.LOLIPOP in placed) {
        // giant rainbow lollipop standing under the window, its swirl turning slowly
        val cx = 55.5f
        val cy = 22.5f
        box(u, 53, 32.4f, 5, 1.6f, Pal.outline)
        box(u, 53.4f, 32.8f, 4.2f, 1.2f, Color(0xFFFF8FB8))
        box(u, 54.9f, 27, 1.2f, 5.6f, Pal.outline)
        box(u, 55.2f, 27, 0.6f, 5.6f, Color.White)
        val bands = listOf(
            Color(0xFFE84A5F), Color(0xFFF7A34B), Color(0xFFFFD23F),
            Color(0xFF6BCB77), Color(0xFF7FC8F8), Color(0xFF9B7BFF),
        )
        val spin = frac(now, 5000) * 6f
        for (j in 0 until 11) {
            for (i in 0 until 11) {
                val dx = i - 5
                val dy = j - 5
                val d = sqrtf(dx * dx + dy * dy)
                if (d <= 4.4f) {
                    val ang = atan2f(dy, dx)
                    val idx = ifloor(d + ang / 6.2832f + 60f - spin) % 6
                    box(u, cx - 5.5f + i, cy - 5.5f + j, 1, 1, bands[idx])
                } else if (d <= 5.4f) {
                    box(u, cx - 5.5f + i, cy - 5.5f + j, 1, 1, Pal.outline)
                }
            }
        }
        box(u, 52, 20, 1, 2, alpha(Color.White, 0.75f))
        box(u, 53, 19, 1, 1, alpha(Color.White, 0.75f))
        // a ribbon bow on the stick
        box(u, 53.4f, 28, 1.8f, 1.4f, Color(0xFFFF8FB8))
        box(u, 55.8f, 28, 1.8f, 1.4f, Color(0xFFFF8FB8))
        box(u, 55, 28.2f, 1, 1, Color(0xFFE84A7F))
    }
    if (Decor.TERUMBU in placed) {
        // coral reef between the surfboard spot and the shelf, with two tiny fish
        val pink = Color(0xFFFF7B9C)
        val pinkHi = Color(0xFFFFB0C4)
        val orange = Color(0xFFF7A34B)
        val orangeHi = Color(0xFFFFD27A)
        val purple = Color(0xFF9B7BFF)
        // fan coral at the back
        oval(u, 24.6f, 27.6f, 2.8f, 2.6f, Pal.outline)
        oval(u, 24.6f, 27.6f, 2.2f, 2f, purple)
        box(u, 23.6f, 26.6f, 0.5f, 0.5f, Color(0xFFC9B6FF))
        box(u, 25.2f, 27.4f, 0.5f, 0.5f, Color(0xFFC9B6FF))
        box(u, 24.2f, 28.4f, 0.5f, 0.5f, Color(0xFFC9B6FF))
        box(u, 24.3f, 29.4f, 0.6f, 3, Pal.outline)
        // branching pink coral
        box(u, 20.6f, 26.4f, 1.8f, 6, Pal.outline)
        box(u, 21, 26.8f, 1, 5.6f, pink)
        box(u, 19.6f, 25.4f, 1.6f, 3.4f, Pal.outline)
        box(u, 20, 25.8f, 0.8f, 2.6f, pink)
        box(u, 19.8f, 28.2f, 1.6f, 1.2f, Pal.outline)
        box(u, 20.4f, 28.6f, 0.8f, 0.6f, pink)
        box(u, 22, 24.4f, 1.6f, 3.6f, Pal.outline)
        box(u, 22.4f, 24.8f, 0.8f, 2.8f, pink)
        box(u, 21.4f, 27.4f, 1.6f, 1.2f, Pal.outline)
        box(u, 21.8f, 27.8f, 0.8f, 0.6f, pink)
        box(u, 20, 25.8f, 0.8f, 0.5f, pinkHi)
        box(u, 22.4f, 24.8f, 0.8f, 0.5f, pinkHi)
        // orange tube coral
        box(u, 24.6f, 29, 1.8f, 3.6f, Pal.outline)
        box(u, 25, 29.4f, 1, 3.2f, orange)
        box(u, 25, 29.4f, 1, 0.5f, orangeHi)
        box(u, 25.8f, 30.2f, 1.6f, 2.6f, Pal.outline)
        box(u, 26.2f, 30.6f, 0.8f, 2.2f, orange)
        box(u, 26.2f, 30.6f, 0.8f, 0.5f, orangeHi)
        // rock
        box(u, 19.6f, 31.8f, 7.8f, 2.4f, Pal.outline)
        box(u, 20, 32.2f, 7, 1.8f, Color(0xFF9A8FA8))
        box(u, 20, 32.2f, 7, 0.5f, Color(0xFFB9B1C6))
        box(u, 21.4f, 33, 1, 0.5f, Color(0xFF7D728C))
        // two little fish swimming back and forth
        for (k in 0 until 2) {
            val ph = now / 1300.0 + k * 2.6
            val fx = 23.2f + sinf(ph) * 4.6f
            val fy = 24.8f + k * 3.2f + sinf(now / 450.0 + k) * 0.5f
            val right = cosf(ph) > 0f
            val body = pick(k == 0, Color(0xFFF7A34B), Color(0xFF4F8CF0))
            box(u, fx, fy, 1.8f, 1.1f, body)
            box(u, pick(right, fx - 0.7f, fx + 1.8f), fy + 0.1f, 0.7f, 0.9f, body)
            box(u, pick(right, fx + 1.2f, fx + 0.2f), fy + 0.2f, 0.4f, 0.4f, Pal.outline)
            if (k == 0) box(u, fx + 0.7f, fy, 0.35f, 1.1f, Color.White)
        }
        // bubbles from the coral
        for (k in 0 until 3) {
            val rise = frac(now + k * 600, 1800)
            box(u, 21.6f + k * 1.8f + sinf(now / 300.0 + k) * 0.3f, 25f - rise * 9f, 0.6f, 0.6f, alpha(Color.White, 0.85f * (1f - rise)))
        }
    }
    if (Decor.GAMELAN in placed) {
        // a little bonang: bronze pots on a red and gold frame, front-left on the floor
        val red = Color(0xFFB0302A)
        val redHi = Color(0xFFD9483E)
        val gold = Color(0xFFE0B13A)
        val bronze = Color(0xFFC9963A)
        val bronzeHi = Color(0xFFF2CB6A)
        val bronzeDark = Color(0xFF8E6420)
        val beat = tick(now, 650) % 5
        val f = frac(now, 650)
        // legs
        box(u, 1.6f, 38, 1, 2, Pal.outline)
        box(u, 11.4f, 38, 1, 2, Pal.outline)
        // frame
        box(u, 0.6f, 35.6f, 12.8f, 2.8f, Pal.outline)
        box(u, 1, 36, 12, 2, red)
        box(u, 1, 36, 12, 0.5f, redHi)
        box(u, 1, 37.2f, 12, 0.4f, gold)
        // carved end posts with gold tops
        for (side in 0 until 2) {
            val ex = pick(side == 0, 0f, 12.4f)
            box(u, ex, 33.6f, 1.6f, 3, Pal.outline)
            box(u, ex + 0.4f, 34, 0.8f, 2.4f, red)
            box(u, ex - 0.2f, 33, 2, 1, gold)
        }
        // four pots; one rings at a time (the fifth beat is a rest)
        for (k in 0 until 4) {
            val x = 2f + k * 2.6f
            val ring = beat == k && f < 0.3f
            val shake = pick(ring, sinf(now / 25.0) * 0.15f, 0f)
            box(u, x - 0.2f + shake, 34.4f, 2.6f, 1.8f, Pal.outline)
            box(u, x + 0.2f + shake, 34.8f, 1.8f, 1.2f, pick(ring, bronzeHi, bronze))
            box(u, x + 0.2f + shake, 35.6f, 1.8f, 0.4f, bronzeDark)
            box(u, x + 0.5f + shake, 33.6f, 1.2f, 1, Pal.outline)
            box(u, x + 0.7f + shake, 33.8f, 0.8f, 0.6f, bronzeHi)
            if (ring) {
                box(u, x - 1, 34, 0.5f, 0.4f, gold)
                box(u, x + 2.9f, 34, 0.5f, 0.4f, gold)
            }
        }
        // a note floats up from the pot that just rang
        if (beat < 4) {
            val nx = 2.8f + beat * 2.6f + f * 2
            val ny = 31.5f - f * 6
            for (layer in 0 until 2) {
                val c = pick(layer == 0, alpha(Pal.outline, 1f - f), alpha(Color(0xFFFFD23F), 1f - f))
                val o = pick(layer == 0, 0.3f, 0f)
                box(u, nx + o, ny + o, 0.9f, 0.8f, c)
                box(u, nx + 0.6f + o, ny - 2 + o, 0.3f, 2, c)
                box(u, nx + 0.6f + o, ny - 2 + o, 0.9f, 0.4f, c)
            }
        }
    }
}

// ---------- kitchen ----------

/** v13 kitchen decor (KENDI, JENDELA_KAPAL, TOPLES_PERMEN), kitchen coordinates. */
fun DrawScope.drawThemeKitchen2(placed: Set<Decor>, px: Float, now: Long) {
    val u = px
    if (Decor.JENDELA_KAPAL in placed) {
        // a brass porthole looking out under the sea
        val cx = 39.5f
        val cy = 6.5f
        val brass = Color(0xFFC9963A)
        val brassHi = Color(0xFFF2CB6A)
        val brassDark = Color(0xFF8E6420)
        disc(u, cx, cy, 4.6f, Pal.outline)
        disc(u, cx, cy, 4f, brassDark)
        disc(u, cx - 0.3f, cy - 0.3f, 3.6f, brass)
        box(u, cx - 2.6f, cy - 3.4f, 2, 0.6f, brassHi)
        disc(u, cx, cy, 2.9f, Pal.outline)
        disc(u, cx, cy, 2.4f, Color(0xFF1F6FB0))
        disc(u, cx, cy, 2.4f, Color(0xFF3FA9E0), cy - 0.6f)
        // a fish swimming past and a bubble
        val fx = cx - 4f + frac(now, 5000) * 8f
        if (fx > cx - 2.4f && fx < cx + 1f) {
            box(u, fx, cy + 0.2f, 1.4f, 0.8f, Color(0xFFF7A34B))
            box(u, fx - 0.5f, cy + 0.3f, 0.5f, 0.6f, Color(0xFFF7A34B))
        }
        val rise = frac(now, 1600)
        box(u, cx + 1, cy + 1.5f - rise * 3f, 0.5f, 0.5f, alpha(Color.White, 0.9f - rise * 0.6f))
        box(u, cx - 1.4f, cy - 1.6f, 0.5f, 1.2f, alpha(Color.White, 0.6f))
        // bolts around the rim
        for (k in 0 until 8) {
            val a = k * 0.7854f
            box(u, cx + cosf(a) * 3.5f - 0.3f, cy + sinf(a) * 3.5f - 0.3f, 0.6f, 0.6f, brassDark)
        }
    }
    if (Decor.KENDI in placed) {
        // a clay water jug on the right end of the counter
        val clay = Color(0xFFC8693A)
        val clayHi = Color(0xFFE8955E)
        val clayDark = Color(0xFF9A4A26)
        val cx = 42.3f
        box(u, 39.2f, 15.5f, 1, 0.9f, Pal.outline)
        box(u, 39.5f, 16, 1.6f, 1.1f, Pal.outline)
        box(u, 39.9f, 16.3f, 1, 0.6f, clay)
        box(u, cx - 0.9f, 14.2f, 1.8f, 2.2f, Pal.outline)
        box(u, cx - 0.5f, 14.5f, 1, 2, clay)
        box(u, cx - 1.2f, 13.7f, 2.4f, 0.8f, Pal.outline)
        disc(u, cx, 17.9f, 2.3f, Pal.outline)
        disc(u, cx, 17.9f, 1.8f, clay)
        box(u, cx - 1.5f, 19.2f, 3, 0.5f, clayDark)
        box(u, cx - 1.5f, 17.4f, 3, 0.4f, Color(0xFFF2E2C0))
        box(u, cx - 1.2f, 16.6f, 0.6f, 0.7f, clayHi)
        // a cool drop running down
        val t = frac(now, 2400)
        if (t < 0.6f) box(u, cx + 1.1f, 16.8f + t * 4f, 0.4f, 0.6f, alpha(Color(0xFFBFE6FF), 0.9f))
    }
    if (Decor.TOPLES_PERMEN in placed) {
        // a candy jar on top of the fridge
        val jb = pick(Decor.KULKAS in placed, 6f, 9f)
        box(u, 2, jb - 4.4f, 5, 4.4f, Pal.outline)
        box(u, 2.4f, jb - 4, 4.2f, 3.8f, Color(0xFFE6F6FF))
        val candy = listOf(
            Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77),
            Color(0xFF7FC8F8), Color(0xFF9B7BFF), Color(0xFFFF8FB8),
        )
        val cxs = listOf(2.6f, 3.9f, 5.2f, 3.2f, 4.5f, 3.9f)
        val cys = listOf(1.4f, 1.3f, 1.4f, 2.5f, 2.6f, 3.6f)
        for (k in 0 until 6) {
            box(u, cxs[k], jb - cys[k], 1.1f, 1.1f, candy[k])
            box(u, cxs[k] + 0.2f, jb - cys[k] + 0.2f, 0.35f, 0.35f, alpha(Color.White, 0.8f))
        }
        box(u, 2.5f, jb - 3.8f, 0.4f, 2.6f, alpha(Color.White, 0.7f))
        box(u, 1.7f, jb - 5.4f, 5.6f, 1.3f, Pal.outline)
        box(u, 2.1f, jb - 5.1f, 4.8f, 0.7f, Color(0xFFFF8FB8))
        box(u, 3.9f, jb - 6.2f, 1.2f, 1, Pal.outline)
        box(u, 4.1f, jb - 6, 0.8f, 0.6f, Color(0xFFE84A5F))
        if (tick(now, 350) % 6 == 0) box(u, 6.2f, jb - 3.2f, 0.6f, 0.6f, Color.White)
    }
}

// ---------- front yard: themed houses ----------

/**
 * The themed house on the front yard when a RUMAH_* decor is in [placed]; returns false (and draws nothing)
 * when none is placed, so the caller draws the plain house. [px] is the same value drawFrontYard gets
 * (size.width / 64); the house uses the yard's half-size pixels (128 x 68), door centred at x 41, ground at y 48.
 */
fun DrawScope.drawThemedHouse(placed: Set<Decor>, px: Float, now: Long, night: Boolean): Boolean {
    val u = px / 2f
    if (Decor.RUMAH_KLASIK in placed) {
        houseKlasik(u, now, night)
        return true
    }
    if (Decor.RUMAH_TROPIS in placed) {
        houseTropis(u, now, night)
        return true
    }
    if (Decor.RUMAH_KASTIL in placed) {
        houseKastil(u, now, night)
        return true
    }
    if (Decor.RUMAH_ROBOT in placed) {
        houseRobot(u, now, night)
        return true
    }
    if (Decor.RUMAH_ROKET in placed) {
        houseRoket(u, now, night)
        return true
    }
    if (Decor.RUMAH_JOGLO in placed) {
        houseJoglo(u, now, night)
        return true
    }
    if (Decor.RUMAH_KERANG in placed) {
        houseKerang(u, now, night)
        return true
    }
    if (Decor.RUMAH_PERMEN in placed) {
        housePermen(u, now, night)
        return true
    }
    return false
}

/** A window with an outline and a cross; warm and glowing at night. */
private fun DrawScope.houseWindow(u: Float, x: Number, y: Number, w: Number, h: Number, night: Boolean, glass: Color, frame: Color) {
    val wx = fl(x)
    val wy = fl(y)
    val ww = fl(w)
    val wh = fl(h)
    if (night) box(u, wx - 2, wy - 2, ww + 4, wh + 4, alpha(Color(0xFFFFE27A), 0.2f))
    box(u, wx, wy, ww, wh, Pal.outline)
    box(u, wx + 1, wy + 1, ww - 2, wh - 2, pick(night, Color(0xFFFFE27A), glass))
    if (!night) box(u, wx + 1.6f, wy + 1.6f, 1, wh - 4, alpha(Color.White, 0.6f))
    box(u, wx + ww / 2 - 0.5f, wy + 1, 1, wh - 2, frame)
    box(u, wx + 1, wy + wh / 2 - 0.5f, ww - 2, 1, frame)
}

/** A round porthole window. */
private fun DrawScope.porthole(u: Float, cx: Number, cy: Number, r: Number, night: Boolean, glass: Color, rim: Color) {
    val x = fl(cx)
    val y = fl(cy)
    val rr = fl(r)
    if (night) disc(u, x, y, rr + 2, alpha(Color(0xFFFFE27A), 0.2f))
    disc(u, x, y, rr + 0.5f, Pal.outline)
    disc(u, x, y, rr, rim)
    disc(u, x, y, rr - 1, Pal.outline)
    disc(u, x, y, rr - 1.5f, pick(night, Color(0xFFFFE27A), glass))
    if (!night) box(u, x - rr * 0.5f, y - rr * 0.5f, 1, 1.5f, alpha(Color.White, 0.7f))
}

/** Old cottage: plaster and timber walls, red tile roof, chimney with smoke. */
private fun DrawScope.houseKlasik(u: Float, now: Long, night: Boolean) {
    val wall = Color(0xFFF4E8D8)
    val beam = Color(0xFF6B4226)
    val tile = Color(0xFFC8462E)
    val tileDark = Color(0xFF9A3220)
    val tileHi = Color(0xFFE0674A)
    val stone = Color(0xFFB9B1A6)
    val stoneDark = Color(0xFF8E8678)
    // chimney behind the roof, with smoke
    box(u, 53, 9, 7, 12, Pal.outline)
    box(u, 54, 10, 5, 11, Color(0xFFA0503A))
    for (j in 0 until 3) box(u, 54, 12 + j * 3, 5, 0.6f, Color(0xFF7A3A28))
    box(u, 52, 8, 9, 2.4f, Pal.outline)
    box(u, 52.5f, 8.4f, 8, 1.4f, stone)
    for (k in 0 until 3) {
        val t = frac(now + k * 1000, 3000)
        val sx = 56f + t * 5 + sinf(now / 500.0 + k) * 0.8f
        val s = 2f + t * 2
        box(u, sx - s / 2, 7f - t * 8, s, s * 0.8f, alpha(Color(0xFFEDEDF2), 0.85f - t * 0.75f))
    }
    // walls
    box(u, 15, 26, 52, 22, Pal.outline)
    box(u, 16, 27, 50, 21, wall)
    for (bx in listOf(16, 33, 48, 64)) box(u, bx, 27, 2, 17, beam)
    box(u, 16, 27, 50, 1.4f, beam)
    // stone footing
    box(u, 16, 44, 50, 4, stone)
    for (i in 0 until 10) box(u, 16.5f + i * 5 + (i % 2) * 2, 45 + (i % 2), 3.4f, 1.6f, stoneDark)
    box(u, 16, 44, 50, 0.6f, stoneDark)
    // ivy on the left corner
    val ivy = Color(0xFF3E9A52)
    for (k in 0 until 7) box(u, 16.4f + (k % 3) * 0.8f, 43f - k * 1.8f, 1.6f, 1.2f, pick(k % 2 == 0, ivy, Color(0xFF6BCB77)))
    // windows with green shutters and flower boxes
    for (wx in listOf(20, 51)) {
        houseWindow(u, wx, 31, 11, 8, night, Color(0xFF9ED3F7), Pal.outline)
        box(u, wx - 2.4f, 31, 2.4f, 8, Pal.outline)
        box(u, wx - 2, 31.4f, 1.6f, 7.2f, Color(0xFF3E8A5B))
        box(u, wx + 11, 31, 2.4f, 8, Pal.outline)
        box(u, wx + 11.4f, 31.4f, 1.6f, 7.2f, Color(0xFF3E8A5B))
        box(u, wx - 1, 39, 13, 1.6f, beam)
        for (f in 0 until 4) box(u, wx + 1 + f * 2.6f, 38, 1.4f, 1.2f, pick(f % 2 == 0, Color(0xFFE84A5F), Color(0xFFFFD23F)))
    }
    // arched wooden door
    box(u, 35, 32, 12, 16, Pal.outline)
    box(u, 36, 31, 10, 1, Pal.outline)
    box(u, 37.5f, 30.2f, 7, 1, Pal.outline)
    box(u, 36, 32.4f, 10, 15.6f, Color(0xFF7A4A2A))
    box(u, 37.5f, 31.2f, 7, 1.4f, Color(0xFF7A4A2A))
    for (lx in listOf(38.4f, 41f, 43.6f)) box(u, lx, 31.6f, 0.6f, 16.4f, Color(0xFF5A3620))
    box(u, 38.6f, 34, 4.8f, 2.4f, Pal.outline)
    box(u, 39, 34.4f, 4, 1.6f, pick(night, Color(0xFFFFE27A), Color(0xFF9ED3F7)))
    box(u, 44, 40, 1.2f, 1.2f, Color(0xFFFFD23F))
    box(u, 33, 47, 16, 1.4f, stone)
    // red tile roof
    for (k in 0 until 21) {
        val y = 27f - k
        val half = 33f - k * 1.58f
        box(u, 41 - half - 1, y - 1, half * 2 + 2, 2, Pal.outline)
    }
    for (k in 0 until 20) {
        val y = 27f - k
        val half = 32f - k * 1.58f
        box(u, 41 - half, y, half * 2, 1, pick(k % 3 == 0, tileDark, pick(k % 3 == 2, tileHi, tile)))
        if (k % 3 == 1) {
            val off = pick(k % 6 < 3, 0f, 2f)
            for (sx in 0 until 64 step 4) {
                val mx = 9f + sx + off
                if (mx > 41 - half + 0.5f && mx < 41 + half - 1f) box(u, mx, y - 1, 0.6f, 2, tileDark)
            }
        }
    }
    box(u, 7, 27.6f, 68, 1.4f, Pal.outline)
}

/** Beach hut on stilts with a palm-leaf thatch roof and a ladder. */
private fun DrawScope.houseTropis(u: Float, now: Long, night: Boolean) {
    val bamboo = Color(0xFFD9C27A)
    val bamboo2 = Color(0xFFC9AF62)
    val bambooDark = Color(0xFFA88E46)
    val wood = Color(0xFF8B5E3C)
    val straw = Color(0xFFD9B45A)
    val strawDark = Color(0xFFAE8838)
    val strawHi = Color(0xFFF0D58A)
    // stilts and braces
    for (sx in listOf(19, 30, 51, 62)) {
        box(u, sx, 36, 2.4f, 12, Pal.outline)
        box(u, sx + 0.5f, 36, 1.4f, 12, bambooDark)
    }
    box(u, 19, 41.5f, 46, 1, bambooDark)
    // deck
    box(u, 13, 34.5f, 56, 2.6f, Pal.outline)
    box(u, 13.5f, 35, 55, 1.6f, wood)
    // bamboo walls
    box(u, 17, 20, 48, 15, Pal.outline)
    for (x in 18 until 64 step 2) {
        box(u, x, 21, 2, 14, pick(x % 4 == 2, bamboo, bamboo2))
        box(u, x, 21, 0.4f, 14, bambooDark)
        box(u, x, 25f + (x % 3) * 2, 2, 0.5f, bambooDark)
    }
    // windows
    for (wx in listOf(21, 51)) houseWindow(u, wx, 25.5f, 10, 7, night, Color(0xFF5A3E2B), bambooDark)
    // doorway with a bead curtain
    box(u, 35, 24, 12, 11, Pal.outline)
    box(u, 36, 25, 10, 10, pick(night, Color(0xFFFFD27A), Color(0xFF4A3020)))
    val beads = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF3FBFB0), Color(0xFFFF8FA3))
    val sway = sinf(now / 800.0) * 0.4f
    for (j in 0 until 5) {
        for (i in 0 until 4) box(u, 36.8f + j * 2 + sway * i * 0.5f, 25.6f + i * 2.3f, 0.9f, 0.9f, beads[(i + j) % 4])
    }
    // ladder down to the sand
    box(u, 36.6f, 37, 1, 11, Pal.outline)
    box(u, 44.4f, 37, 1, 11, Pal.outline)
    for (i in 0 until 4) box(u, 37.6f, 38.6f + i * 2.6f, 6.8f, 0.9f, wood)
    // thatched roof: layered palm leaves
    for (k in 0 until 19) {
        val y = 22f - k
        val half = 34f - k * 1.75f
        box(u, 41 - half - 1, y - 1, half * 2 + 2, 2, Pal.outline)
    }
    for (k in 0 until 18) {
        val y = 22f - k
        val half = 33f - k * 1.75f
        box(u, 41 - half, y, half * 2, 1, pick(k % 5 == 0, strawDark, straw))
        for (sx in 0 until 68 step 3) {
            val mx = 8f + sx + (k % 2) * 1.5f
            if ((sx + k) % 4 == 0 && mx > 41 - half + 1 && mx < 41 + half - 1) box(u, mx, y, 0.6f, 1, strawHi)
        }
    }
    // ragged leaf fringe along the eave
    for (x in 7 until 75 step 2) box(u, x, 22.5f, 1.4f, 1f + (x % 3) * 0.6f, pick(x % 4 == 1, strawDark, straw))
    // a surfboard leaning on the left side
    oval(u, 13, 37, 3, 9.6f, Pal.outline)
    oval(u, 13, 37, 2.2f, 8.8f, Color(0xFF3FBFB0))
    box(u, 12.5f, 28.6f, 1, 17, Color(0xFFFFD23F))
    box(u, 10.8f, 33, 4.4f, 1.4f, Color(0xFFFF8FA3))
    // a little leaf crest on top
    box(u, 39, 2.6f, 4, 1.6f, Color(0xFF3E9A52))
    box(u, 37.4f, 2, 2, 1, Color(0xFF6BCB77))
    box(u, 42.6f, 2, 2, 1, Color(0xFF6BCB77))
}

/** Mini castle: a stone keep with battlements, two towers with cone roofs and waving flags. */
private fun DrawScope.houseKastil(u: Float, now: Long, night: Boolean) {
    val stone = Color(0xFFA8A4B4)
    val stoneDark = Color(0xFF8E8A9A)
    val stoneHi = Color(0xFFC4C0CE)
    val roof = Color(0xFF4A5D9E)
    val roofHi = Color(0xFF6A7FC8)
    val red = Color(0xFFC0392B)
    val gold = Color(0xFFE0B13A)
    // keep
    box(u, 23, 20, 36, 28, Pal.outline)
    box(u, 24, 21, 34, 27, stone)
    for (row in 0 until 7) {
        val off = pick(row % 2 == 0, 0f, 3f)
        for (bx in 0 until 6) box(u, 24.5f + bx * 6 + off, 22.5f + row * 3.6f, 4.6f, 0.6f, stoneDark)
    }
    // battlements
    for (i in 0 until 6) {
        val bx = 23f + i * 6.4f
        box(u, bx, 16.4f, 4.2f, 4.6f, Pal.outline)
        box(u, bx + 0.6f, 17, 3, 4, stoneHi)
    }
    box(u, 24, 20.6f, 34, 1, stoneHi)
    // banners
    for (bx in listOf(27, 51)) {
        box(u, bx - 0.4f, 23, 4.8f, 8.6f, Pal.outline)
        box(u, bx, 23.4f, 4, 7.6f, red)
        box(u, bx + 1, 31, 2, 1.2f, red)
        box(u, bx, 23.4f, 4, 0.6f, gold)
        box(u, bx + 1.5f, 25.6f, 1, 2.4f, gold)
        box(u, bx + 0.8f, 26.4f, 2.4f, 0.8f, gold)
    }
    // gate with a portcullis
    box(u, 34, 31, 14, 17, Pal.outline)
    box(u, 35.5f, 29.4f, 11, 1.8f, Pal.outline)
    box(u, 37.5f, 28.4f, 7, 1.2f, Pal.outline)
    box(u, 35, 32, 12, 16, Color(0xFF7A4A2A))
    box(u, 36.5f, 30.6f, 9, 1.6f, Color(0xFF7A4A2A))
    box(u, 38.5f, 29.6f, 5, 1.2f, Color(0xFF7A4A2A))
    for (gx in 0 until 4) box(u, 36.6f + gx * 2.8f, 29.8f, 0.6f, 10, Pal.outline)
    for (gy in 0 until 3) box(u, 35, 32.5f + gy * 3, 12, 0.6f, Pal.outline)
    box(u, 35, 47, 12, 1, stoneDark)
    // two towers
    for (tx in listOf(10, 58)) {
        box(u, tx, 14, 14, 34, Pal.outline)
        box(u, tx + 1, 15, 12, 33, stone)
        box(u, tx + 1, 15, 1.2f, 33, stoneHi)
        for (row in 0 until 9) {
            val off = pick(row % 2 == 0, 0f, 2.5f)
            for (bx in 0 until 2) box(u, tx + 1.5f + bx * 5 + off, 17f + row * 3.6f, 3.6f, 0.6f, stoneDark)
        }
        // arched windows
        for (wy in listOf(19, 31)) {
            box(u, tx + 4.5f, wy, 5, 6, Pal.outline)
            box(u, tx + 5.5f, wy - 0.8f, 3, 1, Pal.outline)
            box(u, tx + 5.5f, wy + 0.6f, 3, 5, pick(night, Color(0xFFFFE27A), Color(0xFF3B3550)))
            if (night) box(u, tx + 3, wy - 1.5f, 8, 9, alpha(Color(0xFFFFE27A), 0.2f))
        }
        // cone roof
        val cx = tx + 7f
        for (k in 0 until 11) box(u, cx - 9.5f + k * 0.85f, 14f - k, 19 - k * 1.7f, 2, Pal.outline)
        for (k in 0 until 10) {
            val half = 8.5f - k * 0.85f
            box(u, cx - half, 14f - k, half * 2, 1, pick(k % 3 == 1, roofHi, roof))
        }
        // flag
        box(u, cx - 0.4f, 0, 0.8f, 5, Pal.outline)
        val w1 = tick(now + tx * 37, 260) % 2
        box(u, cx + 0.4f, 0.4f, 2.4f, 2, red)
        box(u, cx + 2.8f, 0.4f + w1 * 0.6f, 2.2f, 2, red)
        box(u, cx + 0.4f, 0.4f, 2.4f, 0.5f, Color(0xFFE84A5F))
    }
}

/** House of the future: a glass dome on a white base, pulsing neon trim and a blinking antenna. */
private fun DrawScope.houseRobot(u: Float, now: Long, night: Boolean) {
    val white = Color(0xFFE8EEF5)
    val metal = Color(0xFFC9D1DC)
    val metalDark = Color(0xFF9AA6B8)
    val cyan = Color(0xFF4FE3F0)
    val pink = Color(0xFFFF4FD8)
    val glow = 0.6f + 0.4f * sinf(now / 450.0)
    val cx = 41f
    val base = 40f
    val r = 25f
    // antenna
    box(u, cx - 0.5f, 7, 1, 8, Pal.outline)
    val blink = tick(now, 500) % 3 == 0
    box(u, cx - 1.2f, 5.6f, 2.4f, 2.2f, Pal.outline)
    box(u, cx - 0.8f, 6, 1.6f, 1.4f, pick(blink, Color(0xFFFF6B6B), Color(0xFF8E2B3A)))
    // dome outline, then what is inside, then the glass
    for (i in 0 until 26) {
        val y = base - 1 - i
        val dy = i + 0.5f
        val half = sqrtf(maxf(0f, (r + 1) * (r + 1) - dy * dy))
        box(u, cx - half, y, half * 2, 1, Pal.outline)
    }
    for (i in 0 until 25) {
        val y = base - 1 - i
        val dy = i + 0.5f
        val half = sqrtf(maxf(0f, r * r - dy * dy))
        box(u, cx - half, y, half * 2, 1, pick(night, Color(0xFF3A3560), Color(0xFFB8E4F5)))
    }
    // inside: purple floor, a plant, a sofa, a little robot and a round lamp
    box(u, 17, 37, 48, 3, Color(0xFFB9A4FF))
    box(u, 20, 34, 4, 3.4f, Color(0xFF7D6E91))
    oval(u, 22, 31, 3, 3.4f, Color(0xFF3E9A52))
    oval(u, 21.4f, 30.4f, 1.8f, 2, Color(0xFF6BCB77))
    box(u, 26, 33, 8, 4.4f, Color(0xFFFF4FD8))
    box(u, 26, 31.4f, 8, 2, Color(0xFFFF8FD8))
    box(u, 48.4f, 33.4f, 4.2f, 3.8f, Color(0xFFE8EEF5))
    box(u, 49.2f, 34.4f, 0.9f, 0.9f, cyan)
    box(u, 51, 34.4f, 0.9f, 0.9f, cyan)
    box(u, 50.2f, 32, 0.6f, 1.4f, metalDark)
    disc(u, 57, 28, 2.4f, pick(night, Color(0xFFFFE27A), Color(0xFFFFF3C4)))
    box(u, 56.6f, 30, 0.8f, 7, metalDark)
    if (night) disc(u, cx, base - 6, 17, alpha(Color(0xFFFFE27A), 0.25f), base)
    // glass tint, ribs and shine
    for (i in 0 until 25) {
        val y = base - 1 - i
        val dy = i + 0.5f
        val half = sqrtf(maxf(0f, r * r - dy * dy))
        box(u, cx - half, y, half * 2, 1, alpha(Color(0xFF9FE8FF), 0.35f))
        for (m in 0 until 3) {
            val mx = cx + (m - 1) * half * 0.55f
            box(u, mx - 0.3f, y, 0.6f, 1, alpha(Color.White, 0.35f))
        }
        box(u, cx - half, y, 0.9f, 1, alpha(pink, glow))
        box(u, cx + half - 0.9f, y, 0.9f, 1, alpha(pink, glow))
        if (i >= 8 && i <= 20) box(u, cx - half + 2.4f, y, 1.2f, 1, alpha(Color.White, 0.6f))
    }
    for (ry in listOf(23, 31)) {
        val dy = base - ry - 0.5f
        val half = sqrtf(maxf(0f, r * r - dy * dy))
        box(u, cx - half, ry, half * 2, 0.6f, alpha(Color.White, 0.4f))
    }
    // base ring
    box(u, 12, 39.5f, 58, 8.5f, Pal.outline)
    box(u, 13, 40.5f, 56, 7.5f, white)
    box(u, 13, 45.5f, 56, 2.5f, metal)
    box(u, 13, 41.2f, 56, 0.8f, alpha(cyan, glow))
    // light strips
    for (lx in listOf(17, 51)) {
        box(u, lx, 43, 14, 2.2f, Pal.outline)
        box(u, lx + 0.5f, 43.4f, 13, 1.4f, pick(night, Color(0xFFFFE27A), Color(0xFF7FC8F8)))
    }
    // sliding door with a neon frame
    box(u, 34.5f, 30.5f, 13, 17.5f, alpha(cyan, glow * 0.5f))
    box(u, 35, 31, 12, 17, Pal.outline)
    box(u, 36, 32, 4.8f, 16, metal)
    box(u, 41.2f, 32, 4.8f, 16, metalDark)
    box(u, 36, 32, 10, 0.6f, alpha(cyan, glow))
    box(u, 40.6f, 38, 0.8f, 2.4f, alpha(cyan, glow))
    box(u, 33, 47, 16, 1.2f, alpha(cyan, 0.4f + glow * 0.4f))
}

/** Rocket house: tall white rocket with a red nose and fins, round windows and a door at the bottom. */
private fun DrawScope.houseRoket(u: Float, now: Long, night: Boolean) {
    val white = Color(0xFFF4F4F8)
    val shade = Color(0xFFC9CED8)
    val red = Color(0xFFE84A5F)
    val redDark = Color(0xFFB8364A)
    val metal = Color(0xFF9AA6B8)
    val brass = Color(0xFFC9963A)
    // fins
    for (side in 0 until 2) {
        for (j in 0 until 16) {
            val w = 1f + j * 0.62f
            val y = 31f + j
            val x = pick(side == 0, 29f - w, 53f)
            box(u, x - 1, y, w + 2, 1, Pal.outline)
        }
        for (j in 0 until 15) {
            val w = 1f + j * 0.62f
            val y = 31.5f + j
            val x = pick(side == 0, 29f - w, 53f)
            box(u, x, y, w, 1, pick(j % 5 == 4, redDark, red))
        }
    }
    // body
    box(u, 28, 13, 26, 33, Pal.outline)
    box(u, 29, 14, 24, 32, white)
    box(u, 47, 14, 6, 32, shade)
    box(u, 30.5f, 14, 1.2f, 32, Color.White)
    box(u, 29, 24, 24, 1.6f, red)
    box(u, 29, 43, 24, 1.6f, red)
    for (k in 0 until 7) box(u, 30.4f + k * 3.4f, 26.2f, 0.6f, 0.6f, metal)
    // nose cone
    for (k in 0 until 12) {
        val half = 13.5f * (1f - 0.5f * (k / 12.5f) - 0.5f * (k / 12.5f) * (k / 12.5f)) + 0.5f
        box(u, 41 - half, 13f - k - 1, half * 2, 2, Pal.outline)
    }
    for (k in 0 until 11) {
        val half = 12f * (1f - 0.5f * (k / 12f) - 0.5f * (k / 12f) * (k / 12f))
        box(u, 41 - half, 13f - k, half * 2, 1, red)
        box(u, 41 + half * 0.45f, 13f - k, half * 0.55f, 1, redDark)
    }
    val blink = tick(now, 600) % 2 == 0
    box(u, 40.2f, 0.4f, 1.6f, 1.4f, pick(blink, Color(0xFFFFD23F), Color(0xFFB8963A)))
    // round windows
    porthole(u, 41, 19.2f, 4, night, Color(0xFF7FC8F8), brass)
    porthole(u, 32.6f, 33, 2.6f, night, Color(0xFF7FC8F8), brass)
    porthole(u, 49.4f, 33, 2.6f, night, Color(0xFF7FC8F8), brass)
    // door with a round top and metal steps
    box(u, 35.5f, 30, 11, 15, Pal.outline)
    box(u, 37, 29, 8, 1.2f, Pal.outline)
    box(u, 36.5f, 30.8f, 9, 14.2f, metal)
    box(u, 38, 29.8f, 6, 1.4f, metal)
    box(u, 41, 30.8f, 0.6f, 14, Color(0xFF7D8798))
    box(u, 39.6f, 37, 0.8f, 2, Pal.outline)
    box(u, 42.2f, 37, 0.8f, 2, Pal.outline)
    box(u, 35, 45, 12, 1.4f, Pal.outline)
    box(u, 34, 46.4f, 14, 1.6f, metal)
    // little puffs from the engines now and then
    val t = frac(now, 2600)
    if (t < 0.5f) {
        for (side in 0 until 2) {
            val ex = pick(side == 0, 30f, 50f)
            box(u, ex - t * 6 * (1 - side * 2), 46.4f - t * 2, 2 + t * 4, 1.6f + t * 2, alpha(Color.White, 0.7f - t))
        }
    }
}

/** Javanese joglo: tall tiered roof, carved wooden wall, pillars and a stone base. */
private fun DrawScope.houseJoglo(u: Float, now: Long, night: Boolean) {
    val woodDark = Color(0xFF5A3620)
    val wood = Color(0xFF7A4A2A)
    val woodLight = Color(0xFFB07A48)
    val gold = Color(0xFFE0B13A)
    val tile = Color(0xFF9A3B26)
    val tileDark = Color(0xFF6E2818)
    val tileHi = Color(0xFFBE5536)
    val stone = Color(0xFFD9CFC0)
    val stoneDark = Color(0xFFB9AE9E)
    // stone base and steps
    box(u, 9, 44.5f, 64, 3.5f, Pal.outline)
    box(u, 9.5f, 45, 63, 3, stone)
    box(u, 9.5f, 47, 63, 1, stoneDark)
    box(u, 33, 46.6f, 16, 1.4f, stoneDark)
    // carved wooden wall (gebyok)
    box(u, 17, 27, 48, 18, Pal.outline)
    box(u, 18, 28, 46, 17, woodLight)
    for (i in 0 until 11) {
        for (j in 0 until 3) {
            val cx = 19.5f + i * 4.2f
            val cy = 29.5f + j * 5
            box(u, cx, cy + 0.5f, 2, 1, wood)
            box(u, cx + 0.5f, cy, 1, 2, wood)
        }
    }
    // lattice windows
    for (wx in listOf(20, 53)) {
        houseWindow(u, wx, 31, 9, 8, night, Color(0xFF5A3E2B), woodDark)
        box(u, wx + 2.6f, 32, 0.5f, 6, woodDark)
        box(u, wx + 5.9f, 32, 0.5f, 6, woodDark)
        box(u, wx + 1, 33.4f, 7, 0.5f, woodDark)
        box(u, wx + 1, 36.4f, 7, 0.5f, woodDark)
    }
    // double door with gold carvings
    box(u, 34, 29.4f, 14, 1.6f, gold)
    box(u, 35, 31, 12, 14, Pal.outline)
    box(u, 36, 32, 4.7f, 13, woodDark)
    box(u, 41.3f, 32, 4.7f, 13, woodDark)
    for (dx in listOf(37.6f, 42.9f)) {
        box(u, dx, 35, 1.6f, 1.6f, gold)
        box(u, dx + 0.5f, 34.3f, 0.6f, 3, gold)
        box(u, dx - 0.7f, 35.5f, 3, 0.6f, gold)
        box(u, dx - 0.3f, 40, 2.2f, 2.4f, wood)
    }
    if (night) box(u, 36, 32, 10, 13, alpha(Color(0xFFFFE27A), 0.25f))
    // wooden pillars with gold capitals
    for (px0 in listOf(14f, 31.5f, 48.5f, 66f)) {
        box(u, px0, 28, 2.6f, 17, Pal.outline)
        box(u, px0 + 0.4f, 28, 1.8f, 17, wood)
        box(u, px0 + 0.4f, 28, 0.6f, 17, woodLight)
        box(u, px0 - 0.8f, 28, 4.2f, 1.4f, gold)
        box(u, px0 - 0.6f, 43.4f, 3.8f, 1.4f, stoneDark)
    }
    // hanging lanterns
    for (lx in listOf(17.4f, 62.6f)) {
        box(u, lx + 0.8f, 27.6f, 0.4f, 1.6f, Pal.outline)
        box(u, lx, 29, 2, 2.6f, Pal.outline)
        box(u, lx + 0.4f, 29.4f, 1.2f, 1.8f, pick(night, Color(0xFFFFE27A), Color(0xFFE84A5F)))
        if (night) box(u, lx - 2, 27.5f, 6, 6, alpha(Color(0xFFFFE27A), 0.25f))
    }
    // tiered roof: wide shallow skirt, steeper middle, tall top
    for (k in 0 until 7) {
        val l = 5f + k * 1.4f
        box(u, l - 1, 27f - k - 1, 82 - l * 2 + 2, 2, Pal.outline)
    }
    for (k in 0 until 6) {
        val l = 5f + k * 1.4f
        box(u, l, 27f - k, 82 - l * 2, 1, pick(k % 2 == 0, tile, tileHi))
    }
    box(u, 4, 27.4f, 74, 1.2f, woodDark)
    for (k in 0 until 9) {
        val l = 16.5f + k * 1.05f
        box(u, l - 1, 21f - k - 1, 82 - l * 2 + 2, 2, Pal.outline)
    }
    for (k in 0 until 8) {
        val l = 16.5f + k * 1.05f
        box(u, l, 21f - k, 82 - l * 2, 1, pick(k % 2 == 0, tile, tileHi))
    }
    box(u, 15.5f, 21.2f, 51, 0.9f, woodDark)
    for (k in 0 until 12) {
        val l = 26f + k * 0.62f
        box(u, l - 1, 13f - k - 1, 82 - l * 2 + 2, 2, Pal.outline)
    }
    for (k in 0 until 11) {
        val l = 26f + k * 0.62f
        box(u, l, 13f - k, 82 - l * 2, 1, pick(k % 2 == 0, tile, tileHi))
    }
    box(u, 25, 13.2f, 32, 0.9f, woodDark)
    // tile seams on the roofs
    for (sx in 0 until 17) {
        val x = 9f + sx * 4
        box(u, x, 22.5f, 0.5f, 4.4f, tileDark)
        if (x > 21 && x < 61) box(u, x + 2, 14.5f, 0.5f, 6.4f, tileDark)
        if (x > 30 && x < 52) box(u, x, 4, 0.5f, 8.8f, tileDark)
    }
    // ridge with gold ornaments
    box(u, 31.5f, 1.4f, 19, 1.8f, tileDark)
    box(u, 30.6f, 0, 1.8f, 3, gold)
    box(u, 49.6f, 0, 1.8f, 3, gold)
    box(u, 40.2f, 0, 1.6f, 1.6f, gold)
}

/** Seashell house: a big conch with a spiral top, porthole windows, kelp and rising bubbles. */
private fun DrawScope.houseKerang(u: Float, now: Long, night: Boolean) {
    val shell = Color(0xFFFFE2CF)
    val shade = Color(0xFFF2B49A)
    val band = Color(0xFFFF9FB2)
    val lip = Color(0xFFFF7B9C)
    val brass = Color(0xFFC9963A)
    // kelp swaying at both sides
    val kelp = Color(0xFF2E9A6A)
    for (j in 0 until 2) {
        val kx = pick(j == 0, 15f, 66f)
        for (seg in 0 until 16) {
            val off = sinf(now / 650.0 + seg * 0.5 + j * 2) * seg * 0.12f
            box(u, kx + off, 46f - seg, 1.4f, 1, pick(seg % 4 == 0, Color(0xFF5CC48A), kelp))
        }
    }
    // spiral top, from the tip down, each whorl over the one above it
    val wx = listOf(45.2f, 45f, 44.5f, 44f, 43f)
    val wy = listOf(6.8f, 8.8f, 12f, 16f, 21f)
    val wrx = listOf(1.6f, 3.6f, 6.6f, 10f, 14f)
    val wry = listOf(1.3f, 2f, 3f, 4f, 5f)
    for (k in 0 until 5) {
        oval(u, wx[k], wy[k], wrx[k] + 1, wry[k] + 1, Pal.outline)
        oval(u, wx[k], wy[k], wrx[k], wry[k], shade)
        oval(u, wx[k] - 0.4f, wy[k] - 0.6f, wrx[k] - 0.6f, wry[k] - 0.6f, shell)
        if (k >= 2) {
            for (d in 0 until 3) box(u, wx[k] - wrx[k] * 0.5f + d * wrx[k] * 0.5f, wy[k] - 0.4f, 1, 1, band)
        }
    }
    // the body
    oval(u, 41, 36, 24, 15, Pal.outline, 48)
    oval(u, 41, 36, 23, 14, shade, 48)
    oval(u, 40, 35, 21.5f, 12.6f, shell, 48)
    // curved pink bands
    for (b in 0 until 3) {
        for (x in 19 until 63) {
            val dx = (x - 41) / 22f
            val yy = 26f + b * 6.4f + dx * dx * 3f
            val ex = (x + 0.5f - 41) / 22.5f
            val ey = (yy + 0.5f - 36) / 13.5f
            if (ex * ex + ey * ey < 0.9f && yy < 46f) box(u, x, yy, 1, 1.4f, band)
        }
    }
    // little spikes on the shoulder
    for (k in 0 until 5) box(u, 27f + k * 7, 21.4f + (k % 2) * 0.6f, 1.6f, 1.6f, Pal.outline)
    // porthole windows
    porthole(u, 26.5f, 34, 3.6f, night, Color(0xFF3FA9E0), brass)
    porthole(u, 55.5f, 34, 3.6f, night, Color(0xFF3FA9E0), brass)
    // pearly door opening
    box(u, 34.5f, 33, 13, 15, Pal.outline)
    box(u, 36, 31.6f, 10, 1.6f, Pal.outline)
    box(u, 35.5f, 33.6f, 11, 14.4f, lip)
    box(u, 37, 32.4f, 8, 1.4f, lip)
    box(u, 37, 34.6f, 8, 13.4f, Color(0xFF3FA7B0))
    box(u, 38, 33.6f, 6, 1.2f, Color(0xFF3FA7B0))
    box(u, 37, 34.6f, 1, 13.4f, Color(0xFF5CC4CC))
    box(u, 39.6f, 36.2f, 2.8f, 2.8f, Pal.outline)
    box(u, 40.2f, 36.8f, 1.6f, 1.6f, pick(night, Color(0xFFFFE27A), Color(0xFF9FD8FF)))
    box(u, 43, 41, 1.1f, 1.1f, Color(0xFFFFD23F))
    // a starfish on top of the door
    val star = Color(0xFFF7A34B)
    box(u, 39.4f, 30.6f, 3.2f, 1, star)
    box(u, 40.5f, 29.4f, 1, 3.2f, star)
    // bubbles drifting up past the house
    for (k in 0 until 6) {
        val t = frac(now + k * 700, 4200)
        val bx = pick(k % 2 == 0, 12f, 69f) + (k % 3) * 2 + sinf(now / 500.0 + k) * 1.2f
        val by = 44f - t * 44f
        val s = pick(k % 3 == 0, 2f, 1.4f)
        box(u, bx, by, s, s, alpha(Color.White, 0.7f * (1 - t)))
        box(u, bx + s * 0.5f, by + s * 0.5f, s * 0.5f, s * 0.5f, alpha(Color(0xFF9FD8FF), 0.6f * (1 - t)))
    }
    val t2 = frac(now, 1800)
    box(u, 45.6f + sinf(now / 300.0) * 0.6f, 5f - t2 * 5f, 1, 1, alpha(Color.White, 0.8f * (1 - t2)))
}

/** Gingerbread house: biscuit roof with icing, gumdrops, candy canes and a chocolate bar door. */
private fun DrawScope.housePermen(u: Float, now: Long, night: Boolean) {
    val ginger = Color(0xFFC27A3E)
    val gingerDark = Color(0xFF9A5A2A)
    val icing = Color(0xFFFFF8FB)
    val pink = Color(0xFFFF8FB8)
    val mint = Color(0xFF8FE3C8)
    val choco = Color(0xFF5A3020)
    val chocoHi = Color(0xFF7B4A2E)
    val biscuit = Color(0xFFF0C987)
    val biscuitDark = Color(0xFFC99A50)
    val drops = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFF7FC8F8), Color(0xFF9B7BFF))
    // striped candy chimney
    box(u, 53, 9, 6.4f, 12, Pal.outline)
    for (j in 0 until 11) box(u, 54, 10f + j, 4.4f, 1, pick(j % 2 == 0, Color(0xFFE84A5F), icing))
    box(u, 52.4f, 8.2f, 7.6f, 1.6f, icing)
    // walls
    box(u, 15, 26, 52, 22, Pal.outline)
    box(u, 16, 27, 50, 21, ginger)
    box(u, 16, 46, 50, 2, gingerDark)
    // icing zigzag and gumdrops along the bottom
    for (x in 16 until 66 step 2) box(u, x, pick(x % 4 == 0, 42.6f, 43.4f), 2, 0.8f, icing)
    for (i in 0 until 8) {
        val gx = 17.4f + i * 6.4f
        if (gx < 33f || gx > 47f) {
            box(u, gx, 45, 2.4f, 1.6f, drops[i % 5])
            box(u, gx + 0.4f, 44.4f, 1.6f, 0.8f, drops[i % 5])
            box(u, gx + 0.5f, 44.6f, 0.5f, 0.5f, alpha(Color.White, 0.8f))
        }
    }
    // icing-framed windows
    for (wx in listOf(19, 52)) {
        box(u, wx - 1, 29, 13, 11, icing)
        houseWindow(u, wx, 30, 11, 9, night, Color(0xFFFFC4DA), icing)
        box(u, wx - 1, 40, 13, 1, pink)
    }
    // candy canes beside the door
    for (side in 0 until 2) {
        val cx = pick(side == 0, 31.6f, 48.4f)
        val hookX = pick(side == 0, cx - 2.4f, cx + 1.4f)
        box(u, cx - 0.4f, 35.6f, 2.2f, 12.4f, Pal.outline)
        for (j in 0 until 12) box(u, cx, 36f + j, 1.4f, 1, pick(j % 3 == 0, Color(0xFFE84A5F), icing))
        box(u, minf(cx, hookX) - 0.4f, 33.6f, 4.2f, 2.4f, Pal.outline)
        box(u, minf(cx, hookX), 34, 3.4f, 1.4f, icing)
        box(u, minf(cx, hookX) + 1.2f, 34, 1, 1.4f, Color(0xFFE84A5F))
        box(u, hookX - 0.4f, 35.4f, 2, 1.8f, Pal.outline)
        box(u, hookX, 35.4f, 1.2f, 1.2f, Color(0xFFE84A5F))
    }
    // chocolate bar door
    box(u, 35, 32, 12, 16, Pal.outline)
    box(u, 36, 33, 10, 15, choco)
    for (i in 0 until 2) {
        for (j in 0 until 4) {
            box(u, 36.6f + i * 4.8f, 33.6f + j * 3.5f, 4, 2.8f, chocoHi)
            box(u, 36.6f + i * 4.8f, 33.6f + j * 3.5f, 4, 0.6f, Color(0xFF9C6440))
        }
    }
    box(u, 34.4f, 31.2f, 13.2f, 1.6f, icing)
    for (x in 35 until 47 step 2) box(u, x + 0.4f, 32.6f, 1, pick(x % 4 == 1, 1.4f, 0.8f), icing)
    box(u, 43.6f, 40.4f, 1.2f, 1.2f, pink)
    // biscuit roof
    for (k in 0 until 21) {
        val y = 27f - k
        val half = 33f - k * 1.58f
        box(u, 41 - half - 1, y - 1, half * 2 + 2, 2, Pal.outline)
    }
    for (k in 0 until 20) {
        val y = 27f - k
        val half = 32f - k * 1.58f
        box(u, 41 - half, y, half * 2, 1, biscuit)
        if (k % 4 == 2) {
            for (sx in 0 until 64 step 4) {
                val mx = 10f + sx + pick(k % 8 == 2, 0f, 2f)
                if (mx > 41 - half + 2 && mx < 41 + half - 3) box(u, mx, y, 0.8f, 0.8f, biscuitDark)
            }
        }
        // thick icing on both edges, with a gumdrop every few rows
        box(u, 41 - half - 0.4f, y, 2.2f, 1, icing)
        box(u, 41 + half - 1.8f, y, 2.2f, 1, icing)
        if (k % 4 == 1 && k < 18) {
            box(u, 41 - half + 1.2f, y - 0.2f, 1.4f, 1.4f, drops[k % 5])
            box(u, 41 + half - 2.6f, y - 0.2f, 1.4f, 1.4f, drops[(k + 2) % 5])
        }
    }
    // icing drips along the eave
    box(u, 8, 27, 66, 1.6f, icing)
    for (x in 9 until 73 step 3) {
        box(u, x, 28.6f, 1.4f, pick(x % 2 == 0, 1.8f, 1f), icing)
    }
    // peppermint round window in the gable
    disc(u, 41, 18, 3.6f, Pal.outline)
    disc(u, 41, 18, 3f, icing)
    val spin = frac(now, 6000) * 6.2832f
    for (k in 0 until 4) {
        val a = spin + k * 1.5708f
        box(u, 41 + cosf(a) * 1.5f - 0.7f, 18 + sinf(a) * 1.5f - 0.7f, 1.4f, 1.4f, Color(0xFFE84A5F))
    }
    box(u, 40.5f, 17.5f, 1, 1, pick(night, Color(0xFFFFE27A), mint))
    // a gumdrop on the very top
    box(u, 39.6f, 6, 2.8f, 2, drops[0])
    box(u, 40.2f, 5.2f, 1.6f, 1, drops[0])
    box(u, 40.4f, 5.6f, 0.5f, 0.5f, alpha(Color.White, 0.8f))
}

// ---------- accessories ----------

object ThemeArt {
    private val BLANGKON = listOf(
        "..oooo..",
        ".obcbbo.",
        "obbdbcbo",
        "obcbdbbo",
        "okkkkkko",
        "oooooooo",
    )
    private val BLANGKON_PAL = mapOf(
        'b' to Color(0xFF8B4F2A), 'c' to Color(0xFFF2E2C0), 'd' to Color(0xFF4E2F1A),
        'k' to Color(0xFF5A3620), 'o' to Pal.outline,
    )

    private val SAILOR = listOf(
        "..oooo..",
        ".owwwwo.",
        ".owwwso.",
        "onnynnno",
        "owwwwwwo",
        "oooooooo",
    )
    private val SAILOR_PAL = mapOf(
        'w' to Color.White, 's' to Color(0xFFD6DDE8), 'n' to Color(0xFF2F4A8A),
        'y' to Color(0xFFFFD23F), 'o' to Pal.outline,
    )

    private val CUPCAKE = listOf(
        "...rr...",
        "..oppo..",
        ".opwppo.",
        "opypqpwo",
        "oppppppo",
        "omimimio",
        "oooooooo",
    )
    private val CUPCAKE_PAL = mapOf(
        'r' to Color(0xFFE84A5F), 'p' to Color(0xFFFFB6CF), 'w' to Color.White,
        'y' to Color(0xFFFFD23F), 'q' to Color(0xFF7FC8F8),
        'm' to Color(0xFF7FD4C1), 'i' to Color(0xFFF4FFFB), 'o' to Pal.outline,
    )

    /** 8-px-wide hat sprites for BLANGKON, TOPI_PELAUT, TOPI_CUPCAKE (placed like Acc.PARTY); null for others. */
    fun hat(a: Accessory): Pair<List<String>, Map<Char, Color>>? = when (a) {
        Accessory.BLANGKON -> BLANGKON to BLANGKON_PAL
        Accessory.TOPI_PELAUT -> SAILOR to SAILOR_PAL
        Accessory.TOPI_CUPCAKE -> CUPCAKE to CUPCAKE_PAL
        else -> null
    }

    /** Body colours for BAJU_BATIK, BAJU_SELAM, BAJU_PERMEN, same meaning as outfitColor in Pixel.kt; null for others. */
    fun outfitColor(a: Accessory, x: Int, ry: Int): Color? = when (a) {
        Accessory.BAJU_BATIK -> when {
            x == 8 -> Color(0xFF4E2F1A)
            (x + ry) % 4 == 0 -> Color(0xFFD9A55B)
            (x + 16 - ry) % 4 == 2 && ry % 2 == 0 -> Color(0xFFF2E2C0)
            else -> Color(0xFF8B4F2A)
        }
        Accessory.BAJU_SELAM -> when {
            ry == 0 -> Color(0xFF4FE3F0)
            x == 7 -> Color(0xFFB9C3D0)
            x == 4 || x == 11 -> Color(0xFFFFD23F)
            else -> Color(0xFF2B3A5C)
        }
        Accessory.BAJU_PERMEN -> when ((x + ry) % 4) {
            0, 1 -> Color(0xFFFF7BA8)
            2 -> Color.White
            else -> Color(0xFF8FE3C8)
        }
        else -> null
    }
}
