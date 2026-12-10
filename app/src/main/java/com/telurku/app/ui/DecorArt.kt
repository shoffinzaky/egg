package com.telurku.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.telurku.app.game.Decor
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * v22: nicer art for the basic (non-theme) decorations of the bedroom, kitchen and front yard,
 * and a tidy layout for the bedroom's floor furniture so pieces stand side by side instead of
 * on top of each other. Coordinates are art pixels of size [u] (scene: 64 x 40, floor at 34;
 * kitchen: 64 wide; yard: 128 x 68 half pixels).
 */

// ---------- helpers ----------

private fun DrawScope.r(u: Float, x: Number, y: Number, w: Number, h: Number, c: Color) {
    val wf = w.toFloat()
    val hf = h.toFloat()
    if (wf <= 0f || hf <= 0f) return
    val pad = if (c.alpha >= 1f) 0.4f else 0f
    drawRect(c, Offset(x.toFloat() * u, y.toFloat() * u), Size(wf * u + pad, hf * u + pad))
}

/** A filled ellipse drawn as rows of pixels. */
private fun DrawScope.ov(u: Float, cx: Number, cy: Number, rx: Number, ry: Number, c: Color) {
    val x0 = cx.toFloat()
    val y0 = cy.toFloat()
    val a = rx.toFloat()
    val b = ry.toFloat()
    if (a <= 0f || b <= 0f) return
    val n = round(b * 2f).toInt()
    for (i in 0 until n) {
        val y = y0 - b + i
        val dy = (y + 0.5f - y0) / b
        val k = 1f - dy * dy
        if (k <= 0f) continue
        val half = round(a * sqrt(k) * 2f) / 2f
        if (half > 0f) r(u, x0 - half, y, half * 2f, 1, c)
    }
}

private fun sinf(x: Number): Float = sin(x.toDouble()).toFloat()
private fun cosf(x: Number): Float = cos(x.toDouble()).toFloat()
private fun <T> pick(c: Boolean, a: T, b: T): T = if (c) a else b
private fun wave(now: Long, ms: Int): Int = ((now / ms) % 1_000_000L).toInt()

private val O = Pal.outline
private val WOOD_HI = Color(0xFFD9935A)
private val WOOD = Color(0xFFB0703C)
private val WOOD_DARK = Color(0xFF8B5E3C)
private val WOOD_DEEP = Color(0xFF6B4226)
private val GOLD = Color(0xFFE0B13A)
private val GOLD_HI = Color(0xFFFFD86B)
private val GOLD_DARK = Color(0xFFA87A1E)
private val LEAF = Color(0xFF3E9A52)
private val LEAF_MID = Color(0xFF4FAF60)
private val LEAF_HI = Color(0xFF8EDB8E)
private val SHADOW = Color(0x33000000)

// ---------- bedroom: walls and rugs ----------

/** The plain walls (cream, blue sky, green leaves, starry night) with a skirting board. */
fun DrawScope.drawBasicWall(placed: Set<Decor>, u: Float, now: Long) {
    if (Decor.DINDING_BIRU in placed) {
        r(u, 0, 0, 64, 34, Color(0xFFCDEBFF))
        r(u, 0, 20, 64, 14, Color(0xFFBFE4FF))
        for (i in 0 until 6) {
            val cx = (i * 23 + 4) % 60f
            val cy = 3f + (i * 7) % 18
            r(u, cx, cy, 6, 1.4f, Color(0xFFEAF6FF))
            r(u, cx + 1, cy - 0.9f, 3, 1, Color(0xFFEAF6FF))
            r(u, cx + 0.5f, cy + 1.4f, 5, 0.5f, Color(0xFFDDEFFF))
        }
    } else if (Decor.DINDING_HIJAU in placed) {
        r(u, 0, 0, 64, 34, Color(0xFFD8F5C8))
        for (x in 0 until 64 step 8) {
            r(u, x + 3.6f, 0, 0.5f, 32, Color(0xFFB4E29C))
            for (k in 0 until 6) {
                val ly = 2f + k * 5 + (x % 16) / 4f
                val side = pick(k % 2 == 0, -1.4f, 0.6f)
                r(u, x + 3.6f + side, ly, 1.4f, 0.9f, Color(0xFF9ACF7E))
                r(u, x + 3.6f + side + 0.3f, ly, 0.8f, 0.4f, Color(0xFFC6EDB0))
            }
        }
    } else if (Decor.DINDING_BINTANG in placed) {
        r(u, 0, 0, 64, 34, Color(0xFF3A3170))
        r(u, 0, 22, 64, 12, Color(0xFF433A80))
        // a crescent moon
        ov(u, 31, 6.5f, 3.6f, 3.6f, Color(0xFFFFF3C4))
        ov(u, 32.6f, 5.6f, 3.1f, 3.1f, Color(0xFF3A3170))
        for (i in 0 until 12) {
            val sx = (i * 17 + 3) % 62f
            val sy = 2f + (i * 11) % 26
            val on = (wave(now, 500) + i) % 5 != 0
            if (on) {
                r(u, sx, sy, 0.8f, 0.8f, Color(0xFFFFE27A))
                if (i % 3 == 0) {
                    r(u, sx - 0.8f, sy + 0.2f, 0.6f, 0.4f, Color(0xFFFFF3C4))
                    r(u, sx + 1, sy + 0.2f, 0.6f, 0.4f, Color(0xFFFFF3C4))
                    r(u, sx + 0.2f, sy - 0.8f, 0.4f, 0.6f, Color(0xFFFFF3C4))
                    r(u, sx + 0.2f, sy + 1, 0.4f, 0.6f, Color(0xFFFFF3C4))
                }
            }
        }
    } else {
        r(u, 0, 0, 64, 34, Color(0xFFFFE9C7))
        for (x in 0 until 64 step 6) r(u, x, 0, 2, 34, Color(0xFFFFDDB0))
    }
    // skirting board along the floor
    r(u, 0, 32.4f, 64, 1.6f, O)
    r(u, 0, 32.8f, 64, 1.2f, Color(0xFFF4E3C8))
    r(u, 0, 32.8f, 64, 0.4f, Color(0xFFFFF6E6))
}

/** The plain rugs: an oval rug with fringes (pink by default, blue, or rainbow). */
fun DrawScope.drawBasicRug(placed: Set<Decor>, u: Float) {
    val rainbow = Decor.KARPET_PELANGI in placed
    val blue = Decor.KARPET_BIRU in placed
    val main = pick(blue, Color(0xFF7FC8F8), Color(0xFFFF8FA3))
    val edge = pick(blue, Color(0xFF4F9BD9), Color(0xFFE8758F))
    val light = pick(blue, Color(0xFFCDEBFF), Color(0xFFFFD1DC))
    // fringes
    for (k in 0 until 4) {
        r(u, 16.2f, 35.9f + k * 0.8f, 1.2f, 0.4f, Color(0xFFFFF6E0))
        r(u, 46.6f, 35.9f + k * 0.8f, 1.2f, 0.4f, Color(0xFFFFF6E0))
    }
    r(u, 18.5f, 35, 27, 4.6f, O)
    r(u, 17.2f, 35.6f, 29.6f, 3.4f, O)
    if (rainbow) {
        val bands = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFF7FC8F8))
        for (k in 0 until 4) {
            val inset = pick(k == 0 || k == 3, 1.3f, 0f)
            r(u, 17.6f + inset, 35.4f + k * 0.95f, 28.8f - inset * 2, 0.95f, bands[k])
        }
        r(u, 19.5f, 35.6f, 25, 0.3f, Color(0x66FFFFFF))
    } else {
        r(u, 18.9f, 35.4f, 26.2f, 3.8f, edge)
        r(u, 17.6f, 36, 28.8f, 2.6f, edge)
        r(u, 19.6f, 35.9f, 24.8f, 2.8f, main)
        r(u, 18.6f, 36.4f, 26.8f, 1.8f, main)
        // a simple pattern: dots and a diamond in the middle
        for (k in 0 until 5) r(u, 21.5f + k * 5, 37, 0.8f, 0.6f, light)
        r(u, 31.3f, 36.2f, 1.4f, 2.2f, light)
        r(u, 30.6f, 36.9f, 2.8f, 0.8f, light)
    }
}

// ---------- bedroom: furniture ----------

/**
 * Pieces standing against the back wall and their natural left and right edges. They are moved
 * sideways (see [floorLayout]) so the ones placed together stand side by side. The bed stays put:
 * the sleeping pet is drawn on it.
 */
private val FLOOR_SPOTS: List<Triple<Decor, Float, Float>> = listOf(
    Triple(Decor.KASUR, 0.5f, 16.8f),
    Triple(Decor.PAPAN_SELANCAR, 16f, 20f),
    Triple(Decor.TERUMBU, 19f, 28f),
    Triple(Decor.RAK_BUKU, 23.6f, 35.4f),
    Triple(Decor.AKUARIUM, 35.5f, 46.5f),
    Triple(Decor.GRAMOFON, 44f, 51f),
    Triple(Decor.LOLIPOP, 49.5f, 61f),
    Triple(Decor.TANAMAN, 55f, 63.6f),
)

/** The floor pieces in the order they are drawn (left to right). */
val FLOOR_PIECES: List<Decor> = FLOOR_SPOTS.map { it.first }

/**
 * How far each placed floor piece moves sideways so pieces don't overlap: each keeps its own spot
 * when it can, slides right past its left neighbour, and back left from the right wall. With too
 * many pieces for the room they share the space evenly (a little overlap each).
 */
fun floorLayout(placed: Set<Decor>): Map<Decor, Float> {
    val items = FLOOR_SPOTS.filter { it.first in placed }
    if (items.isEmpty()) return emptyMap()
    val gap = 0.6f
    val right = 64f
    val n = items.size
    val left = FloatArray(n) { items[it].second }
    val w = FloatArray(n) { items[it].third - items[it].second }
    val fixed = items[0].first == Decor.KASUR
    for (i in 1 until n) left[i] = maxOf(left[i], left[i - 1] + w[i - 1] + gap)
    for (i in n - 1 downTo (if (fixed) 1 else 0)) {
        val limit = if (i == n - 1) right else left[i + 1] - gap
        left[i] = minOf(left[i], limit - w[i])
    }
    val first = if (fixed) 1 else 0
    val start = if (fixed) items[0].third + gap else 0f
    if (n > first && left[first] < start) {
        // too crowded: spread the movable pieces evenly between the bed (or the left wall) and the right wall
        val total = (first until n).sumOf { w[it].toDouble() }.toFloat()
        val count = n - first
        val over = if (count > 1) (total - (right - start)) / (count - 1) else 0f
        var x = start
        for (i in first until n) {
            left[i] = x
            x += w[i] - over
        }
    }
    return items.indices.associate { items[it].first to left[it] - items[it].second }
}

/** A bed with a wooden headboard, pillow and a folded blanket. */
fun DrawScope.drawBed(u: Float) {
    // headboard with a little finial
    r(u, 1.3f, 21, 2.4f, 1.2f, O)
    r(u, 1.8f, 21.3f, 1.4f, 0.8f, WOOD_HI)
    r(u, 0.5f, 22, 4, 13, O)
    r(u, 1, 22.5f, 3, 11.5f, WOOD)
    r(u, 1, 22.5f, 3, 0.8f, WOOD_HI)
    r(u, 2.2f, 24.2f, 0.6f, 6.5f, WOOD_DARK)
    // footboard
    r(u, 14.8f, 26.6f, 2, 8.4f, O)
    r(u, 15.2f, 27, 1.2f, 7.4f, WOOD)
    r(u, 15.2f, 27, 1.2f, 0.6f, WOOD_HI)
    // frame and legs
    r(u, 4, 30.4f, 11.5f, 3.2f, O)
    r(u, 4.4f, 30.8f, 10.8f, 2.4f, WOOD)
    r(u, 4.4f, 30.8f, 10.8f, 0.6f, WOOD_HI)
    r(u, 4.4f, 32.4f, 10.8f, 0.6f, WOOD_DARK)
    r(u, 4.6f, 33.4f, 1, 1.6f, O)
    // mattress
    r(u, 4, 28.4f, 11, 2.4f, O)
    r(u, 4.4f, 28.8f, 10.6f, 1.8f, Color(0xFFF4F1F8))
    r(u, 4.4f, 30.1f, 10.6f, 0.5f, Color(0xFFDDD6E8))
    // pillow
    r(u, 4.3f, 26.6f, 4.2f, 2.6f, O)
    r(u, 4.7f, 27, 3.4f, 1.8f, Color.White)
    r(u, 4.7f, 28.3f, 3.4f, 0.5f, Color(0xFFDDD6E8))
    // folded blanket with little hearts
    r(u, 8.6f, 28, 6.6f, 2.8f, O)
    r(u, 9, 28.4f, 6, 2, Color(0xFF9B7BFF))
    r(u, 9, 28.4f, 6, 0.6f, Color(0xFFB9A4FF))
    r(u, 9, 30, 6, 0.4f, Color(0xFF7A5BD9))
    r(u, 10.4f, 29.2f, 0.8f, 0.6f, Color(0xFFFFB6C9))
    r(u, 13, 29.2f, 0.8f, 0.6f, Color(0xFFFFB6C9))
}

/** A pink wall lamp above the bed; it glows at night. */
fun DrawScope.drawWallLamp(u: Float, night: Boolean) {
    if (night) {
        ov(u, 8.5f, 10, 7, 6, Color(0x22FFE27A))
        ov(u, 8.5f, 10, 4.5f, 4, Color(0x22FFE27A))
    }
    // wall plate and arm
    r(u, 7.4f, 11.6f, 2.2f, 2.8f, O)
    r(u, 7.8f, 12, 1.4f, 2, GOLD)
    r(u, 8.1f, 9.6f, 0.8f, 2.2f, O)
    // shade (wider at the bottom)
    r(u, 6.4f, 4.6f, 4.2f, 1, O)
    r(u, 5.8f, 5.4f, 5.4f, 4, O)
    r(u, 6.8f, 5, 3.4f, 0.8f, Color(0xFFFFC2D1))
    r(u, 6.2f, 5.8f, 4.6f, 3.2f, Color(0xFFFF9EB5))
    r(u, 6.2f, 5.8f, 4.6f, 0.6f, Color(0xFFFFC2D1))
    r(u, 7.4f, 5.8f, 0.6f, 3.2f, Color(0xFFFFB3C6))
    r(u, 9.2f, 5.8f, 0.6f, 3.2f, Color(0xFFFFB3C6))
    r(u, 6.2f, 8.4f, 4.6f, 0.6f, Color(0xFFE8758F))
    // bulb
    r(u, 7.6f, 9.2f, 1.8f, 1, pick(night, Color(0xFFFFF3C4), Color(0xFFFFE27A)))
}

/** A beach painting in a gold frame, hung on a string. */
fun DrawScope.drawPainting(u: Float, now: Long) {
    r(u, 25.6f, 1.2f, 0.8f, 0.8f, O)
    for (k in 0 until 4) {
        r(u, 24.8f - k * 1.2f, 2f + k * 0.5f, 1.3f, 0.4f, O)
        r(u, 26f + k * 1.2f, 2f + k * 0.5f, 1.3f, 0.4f, O)
    }
    r(u, 20, 3.8f, 12, 10.4f, O)
    r(u, 20.4f, 4.2f, 11.2f, 9.6f, GOLD)
    r(u, 20.4f, 4.2f, 11.2f, 0.6f, GOLD_HI)
    r(u, 20.4f, 4.2f, 0.6f, 9.6f, GOLD_HI)
    r(u, 20.4f, 13.2f, 11.2f, 0.6f, GOLD_DARK)
    r(u, 31, 4.2f, 0.6f, 9.6f, GOLD_DARK)
    r(u, 21.6f, 5.4f, 8.8f, 7.2f, O)
    // the picture: sky, sun, sea, sand and a palm tree
    r(u, 22, 5.8f, 8, 3.4f, Color(0xFF8FD3FF))
    r(u, 22, 5.8f, 8, 1, Color(0xFFB5E3FF))
    r(u, 27.4f, 6.6f, 1.6f, 1.6f, Color(0xFFFFE27A))
    r(u, 22.6f, 7, 2.4f, 0.6f, Color.White)
    r(u, 22, 9.2f, 8, 1.6f, Color(0xFF3FA7D6))
    r(u, 22, 10.8f, 8, 1.4f, Color(0xFFFFE9A8))
    r(u, 23.7f, 8.2f, 0.6f, 3, WOOD_DARK)
    r(u, 22.4f, 7.8f, 3.2f, 0.7f, LEAF)
    r(u, 23.1f, 7.3f, 1.8f, 0.6f, Color(0xFF6BCB77))
    val wv = wave(now, 400) % 3
    r(u, 25.2f + wv, 9.6f, 1.4f, 0.4f, Color.White)
}

/** A bookshelf with three shelves of books, a trophy and a little cactus on top. */
fun DrawScope.drawBookshelf(u: Float) {
    // cactus pot and trophy on top
    r(u, 25.2f, 15.6f, 1.6f, 1.6f, O)
    r(u, 25.5f, 15.9f, 1, 1.3f, LEAF_MID)
    r(u, 24.9f, 17, 2.2f, 1.8f, O)
    r(u, 25.2f, 17.3f, 1.6f, 1.3f, Color(0xFFD9782E))
    r(u, 31.2f, 15.6f, 2.2f, 1.6f, GOLD_DARK)
    r(u, 31.4f, 15.6f, 1.8f, 1.2f, Color(0xFFFFD23F))
    r(u, 31.9f, 17.1f, 0.8f, 0.8f, GOLD_DARK)
    r(u, 31.4f, 17.8f, 1.8f, 0.8f, GOLD)
    // body
    r(u, 23.6f, 18.6f, 11.8f, 1.4f, O)
    r(u, 24, 18.9f, 11, 0.7f, WOOD_HI)
    r(u, 24, 19.8f, 11, 14.2f, O)
    r(u, 24.5f, 20.2f, 10, 13.8f, WOOD_DARK)
    r(u, 25.3f, 20.6f, 8.4f, 12.6f, WOOD_DEEP)
    r(u, 24.5f, 20.2f, 0.6f, 13.8f, WOOD)
    val books = listOf(
        Color(0xFFE84A5F), Color(0xFF7FC8F8), Color(0xFFFFD23F),
        Color(0xFF6BCB77), Color(0xFF9B7BFF), Color(0xFFF7A34B),
    )
    for (s in 0 until 3) {
        val sy = 20.6f + s * 4.2f
        r(u, 25.3f, sy + 3.5f, 8.4f, 0.7f, WOOD)
        val count = pick(s == 1, 4, 5)
        for (b in 0 until count) {
            val h = 2.3f + ((b * 7 + s * 3) % 4) * 0.3f
            val bx = 25.6f + b * 1.55f
            r(u, bx, sy + 3.5f - h, 1.25f, h, books[(b + s * 2) % 6])
            r(u, bx, sy + 3.5f - h + 0.5f, 1.25f, 0.3f, Color(0x66FFFFFF))
        }
        if (s == 1) {
            // a book lying flat and a tiny globe
            r(u, 31.9f, sy + 2.7f, 1.7f, 0.8f, Color(0xFFE84A5F))
            r(u, 32.2f, sy + 1.2f, 1.2f, 1.4f, Color(0xFF4F9BD9))
            r(u, 32.4f, sy + 1.5f, 0.6f, 0.6f, Color(0xFF6BCB77))
        }
    }
}

/** An aquarium on a little cabinet: plants, a tiny castle, two fish and bubbles. */
fun DrawScope.drawAquarium(u: Float, now: Long) {
    // cabinet
    r(u, 36, 28.6f, 10, 5.6f, O)
    r(u, 36.4f, 29, 9.2f, 5, WOOD)
    r(u, 36.4f, 29, 9.2f, 0.6f, WOOD_HI)
    r(u, 40.75f, 29.8f, 0.5f, 4, WOOD_DARK)
    r(u, 39.6f, 31.2f, 0.6f, 0.6f, Color(0xFFFFD23F))
    r(u, 41.8f, 31.2f, 0.6f, 0.6f, Color(0xFFFFD23F))
    // tank
    r(u, 35.5f, 20.4f, 11, 8.6f, O)
    r(u, 36, 21.4f, 10, 6.8f, Color(0xFF7FC8F8))
    r(u, 36, 25.4f, 10, 1.8f, Color(0xFF64B6EE))
    r(u, 36, 21.4f, 10, 0.5f, Color(0xFFCDEBFF))
    r(u, 36, 27.2f, 10, 1, Color(0xFFFFE9A8))
    r(u, 35.5f, 20.4f, 11, 1, Color(0xFF6B5F80))
    // plants swaying
    val sw = sinf(now / 500.0) * 0.3f
    r(u, 37 + sw, 24, 0.7f, 3.2f, LEAF)
    r(u, 37.8f - sw, 25, 0.6f, 2.2f, Color(0xFF6BCB77))
    r(u, 44.6f + sw, 24.4f, 0.6f, 2.8f, LEAF)
    // castle
    r(u, 41.4f, 25.4f, 2.2f, 1.8f, Color(0xFFB9B1C6))
    r(u, 41.4f, 24.8f, 0.6f, 0.6f, Color(0xFFB9B1C6))
    r(u, 43, 24.8f, 0.6f, 0.6f, Color(0xFFB9B1C6))
    r(u, 42.2f, 26.2f, 0.6f, 1, Color(0xFF4A4160))
    // fish
    val fc = listOf(Color(0xFFF7A34B), Color(0xFFE84A5F))
    for (k in 0 until 2) {
        val ph = now / (900.0 + k * 300) + k * 2
        val fx = 37.2f + (sinf(ph) + 1) * 3.3f
        val fy = 22.6f + k * 1.8f
        val right = cosf(ph) > 0f
        r(u, fx, fy, 1.5f, 1, fc[k])
        r(u, pick(right, fx - 0.6f, fx + 1.5f), fy + 0.2f, 0.6f, 0.6f, fc[k])
        r(u, pick(right, fx + 1, fx + 0.2f), fy + 0.2f, 0.3f, 0.3f, O)
    }
    val b1 = wave(now, 120) % 5
    val b2 = wave(now, 170) % 4
    r(u, 44, 26 - b1, 0.5f, 0.5f, Color(0xCCFFFFFF))
    r(u, 44.7f, 25 - b2, 0.4f, 0.4f, Color(0xCCFFFFFF))
    // glass shine
    r(u, 36.4f, 22, 0.4f, 2.4f, Color(0x88FFFFFF))
}

/** A big leafy plant in a terracotta pot. */
fun DrawScope.drawBigPlant(u: Float, now: Long) {
    val s = sinf(now / 900.0) * 0.3f
    // stems
    r(u, 59.1f, 20, 0.6f, 7.6f, LEAF)
    r(u, 57.6f + s, 23, 0.5f, 4.4f, LEAF)
    r(u, 60.8f - s, 22.5f, 0.5f, 5, LEAF)
    // leaves (outlined blobs, lighter on top)
    leaf(u, 55.2f + s, 24.6f, 3.4f, 2, LEAF_MID)
    leaf(u, 60.6f - s, 24, 3.2f, 2, LEAF)
    leaf(u, 55.8f + s, 20.8f, 4, 2.4f, LEAF)
    leaf(u, 60, 19.4f, 3.6f, 2.4f, LEAF_MID)
    leaf(u, 57.9f, 17.4f, 3, 2.6f, LEAF_MID)
    // pot with a rim
    r(u, 56, 28.2f, 7, 5.8f, O)
    r(u, 56.4f, 28.6f, 6.2f, 5.4f, Color(0xFFD9782E))
    r(u, 61.2f, 28.6f, 1.4f, 5.4f, Color(0xFFB85F22))
    r(u, 56.4f, 30.6f, 6.2f, 0.5f, Color(0xFFF09A55))
    r(u, 55.4f, 27.2f, 8.2f, 1.8f, O)
    r(u, 55.8f, 27.6f, 7.4f, 1, Color(0xFFF09A55))
}

private fun DrawScope.leaf(u: Float, x: Number, y: Number, w: Number, h: Number, c: Color) {
    val xf = x.toFloat()
    val yf = y.toFloat()
    val wf = w.toFloat()
    val hf = h.toFloat()
    r(u, xf - 0.4f, yf + 0.2f, wf + 0.8f, hf - 0.4f, O)
    r(u, xf + 0.2f, yf - 0.4f, wf - 0.4f, hf + 0.8f, O)
    r(u, xf, yf + 0.2f, wf, hf - 0.4f, c)
    r(u, xf + 0.4f, yf, wf - 0.8f, hf, c)
    r(u, xf + 0.5f, yf + 0.3f, wf - 1.2f, 0.5f, LEAF_HI)
    r(u, xf + wf / 2 - 0.2f, yf + 0.8f, 0.4f, hf - 1.2f, Color(0x33000000))
}

/** A red and white ball on the rug, with a star and a shadow. */
fun DrawScope.drawBall(u: Float) {
    r(u, 49.8f, 38.8f, 4.8f, 0.8f, SHADOW)
    ov(u, 52.2f, 36.8f, 2.8f, 2.8f, O)
    ov(u, 52.2f, 36.8f, 2.3f, 2.3f, Color(0xFFC23A4E))
    ov(u, 51.9f, 36.5f, 1.9f, 1.9f, Color(0xFFE84A5F))
    r(u, 51.9f, 34.6f, 0.7f, 4.4f, Color(0xFFFFF6E0))
    r(u, 50.8f, 35.4f, 0.8f, 0.8f, Color.White)
}

// ---------- kitchen ----------

/** Red gingham curtains on a rod, tied back at the sides of the window. */
fun DrawScope.drawKitchenCurtains(u: Float, wx: Float, wy: Float, ww: Float, now: Long) {
    val sway = sinf(now / 900.0) * 0.3f
    for (side in 0 until 2) {
        val cx = pick(side == 0, wx - 2.2f, wx + ww - 2)
        for (row in 0 until 12) {
            // wide at the top, gathered at the tie, then flaring out
            val wide = pick(row < 6, 4.2f, pick(row < 8, 2.6f, 3.4f))
            val inward = pick(side == 0, 0f, 4.2f - wide)
            val off = pick(row > 7, sway * (row - 7) / 4f, 0f)
            for (col in 0 until 5) {
                val x = cx + inward + col * (wide / 5f) + off
                val c = pick((row + col) % 2 == 0, Color(0xFFE84A5F), Color.White)
                r(u, x, wy - 1 + row, wide / 5f + 0.1f, 1, c)
            }
        }
        r(u, cx + pick(side == 0, 0f, 1.6f), wy + 5.6f, 2.6f, 0.8f, GOLD)
    }
    // valance on top
    for (k in 0 until 6) {
        val vx = wx - 1 + k * (ww + 2) / 6f
        r(u, vx, wy - 1, (ww + 2) / 6f + 0.1f, 1.6f, pick(k % 2 == 0, Color(0xFFE84A5F), Color.White))
    }
    r(u, wx - 3.4f, wy - 2, ww + 6.8f, 1, O)
    r(u, wx - 3.4f, wy - 1.8f, ww + 6.8f, 0.5f, WOOD)
    r(u, wx - 4, wy - 2.3f, 1.4f, 1.6f, GOLD)
    r(u, wx + ww + 2.6f, wy - 2.3f, 1.4f, 1.6f, GOLD)
}

/** A pot of basil on the window sill. */
fun DrawScope.drawBasil(u: Float, bx: Float, by: Float, now: Long) {
    val s = sinf(now / 700.0) * 0.3f
    r(u, bx + 1.8f, by - 3.4f, 0.4f, 2.4f, LEAF)
    leaf(u, bx + 0.2f + s, by - 3, 1.8f, 1.4f, LEAF_MID)
    leaf(u, bx + 2.2f - s, by - 3.4f, 1.8f, 1.4f, LEAF)
    leaf(u, bx + 1.2f, by - 4.6f, 1.6f, 1.4f, LEAF_MID)
    r(u, bx, by - 1, 4, 2.6f, O)
    r(u, bx + 0.4f, by - 0.6f, 3.2f, 1.9f, Color(0xFFD9782E))
    r(u, bx + 0.4f, by - 0.6f, 3.2f, 0.5f, Color(0xFFF09A55))
}

/** A wooden spice shelf with jars of different sizes. */
fun DrawScope.drawSpiceRack(u: Float) {
    r(u, 11.6f, 9.6f, 14, 1.3f, O)
    r(u, 12, 9.9f, 13.2f, 0.7f, WOOD)
    r(u, 13, 10.9f, 0.8f, 1.6f, WOOD_DARK)
    r(u, 23.4f, 10.9f, 0.8f, 1.6f, WOOD_DARK)
    val jars = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFFF7A34B), Color(0xFF9B6B4A))
    for (k in 0 until 5) {
        val x = 12.6f + k * 2.55f
        val h = pick(k % 2 == 0, 3.4f, 2.6f)
        val top = 9.6f - h
        r(u, x, top, 2.2f, h, O)
        r(u, x + 0.35f, top + 0.9f, 1.5f, h - 1.2f, jars[k])
        r(u, x + 0.35f, top + 0.9f, 0.4f, h - 1.2f, Color(0x66FFFFFF))
        r(u, x - 0.1f, top - 0.4f, 2.4f, 1, pick(k % 2 == 0, WOOD, Color(0xFFE84A5F)))
        r(u, x + 0.5f, top + 1.6f, 1.2f, 0.7f, Color(0xFFFFF6E0))
    }
}

/** A round wall clock face; the hands are drawn by the kitchen with the real time. */
fun DrawScope.drawClockFace(u: Float, cx: Float, cy: Float) {
    ov(u, cx, cy, 3.2f, 3.2f, O)
    ov(u, cx, cy, 2.7f, 2.7f, Color(0xFF7FD4C1))
    ov(u, cx, cy, 2.1f, 2.1f, Color.White)
    r(u, cx - 0.2f, cy - 1.9f, 0.4f, 0.5f, O)
    r(u, cx - 0.2f, cy + 1.4f, 0.4f, 0.5f, O)
    r(u, cx - 1.9f, cy - 0.2f, 0.5f, 0.4f, O)
    r(u, cx + 1.4f, cy - 0.2f, 0.5f, 0.4f, O)
}

/** A green dome lamp hanging over the stove; it glows in the evening. */
fun DrawScope.drawPendantLamp(u: Float, swing: Float, lit: Boolean) {
    r(u, 31 + swing * 0.3f, 0, 0.4f, 2.6f, O)
    if (lit) {
        ov(u, 31.2f + swing, 8.5f, 6.5f, 5, Color(0x26FFE27A))
        ov(u, 31.2f + swing, 7.5f, 4, 3, Color(0x22FFE27A))
    }
    r(u, 30.4f + swing, 2.2f, 1.6f, 0.8f, O)
    ov(u, 31.2f + swing, 5, 3.4f, 2.2f, O)
    r(u, 27.8f + swing, 5, 6.8f, 0.9f, O)
    ov(u, 31.2f + swing, 5, 2.8f, 1.7f, Color(0xFF6BCB77))
    r(u, 28.4f + swing, 4.4f, 5.6f, 0.8f, Color(0xFF6BCB77))
    r(u, 29.6f + swing, 3.8f, 1.6f, 0.6f, Color(0xFFA6E3AE))
    r(u, 30.2f + swing, 5.8f, 2, 0.8f, pick(lit, Color(0xFFFFF3C4), Color(0xFFFFE27A)))
}

// ---------- front yard (half pixels: 128 x 68) ----------

/** Yard decorations bought at the supermarket. */
fun DrawScope.drawYardDecorArt(placed: Set<Decor>, u: Float, now: Long, night: Boolean) {
    if (Decor.RUMAH_BURUNG in placed) {
        r(u, 5.8f, 31, 2, 17, O)
        r(u, 6.2f, 31, 1.2f, 17, WOOD_DARK)
        r(u, 2, 24, 11, 9, O)
        r(u, 3, 25, 9, 7, Color(0xFFFFD27A))
        r(u, 3, 25, 9, 1, Color(0xFFFFE6A8))
        r(u, 3, 31, 9, 1, Color(0xFFE0B13A))
        for (k in 0 until 5) {
            r(u, 0.5f + k, 23.6f - k * 1.4f, 14 - k * 2, 1.6f, O)
            r(u, 1 + k, 23.8f - k * 1.4f, 13 - k * 2, 1, pick(k % 2 == 0, Color(0xFFE84A5F), Color(0xFFD13E52)))
        }
        ov(u, 7.5f, 28, 1.8f, 1.8f, O)
        ov(u, 7.5f, 28, 1.2f, 1.2f, Color(0xFF5A3A22))
        r(u, 7, 30.4f, 1, 1.6f, O)
        // a little bird hops on the roof now and then
        val hop = pick(wave(now, 400) % 5 == 0, 1f, 0f)
        r(u, 8.6f, 16.6f - hop, 3.4f, 2.4f, O)
        r(u, 9, 17 - hop, 2.6f, 1.6f, Color(0xFF7FC8F8))
        r(u, 9, 17.8f - hop, 1.6f, 0.8f, Color(0xFFCDEBFF))
        r(u, 11.8f, 17.4f - hop, 1, 0.7f, Color(0xFFF7A34B))
        r(u, 10.8f, 17.2f - hop, 0.5f, 0.5f, O)
    }
    if (Decor.LAMPU_TAMAN in placed) {
        for (lx in listOf(26f, 54f)) {
            if (night) {
                ov(u, lx + 0.6f, 41.5f, 6, 5, Color(0x33FFE27A))
                ov(u, lx + 0.6f, 41.5f, 3.6f, 3, Color(0x33FFE27A))
            }
            r(u, lx - 0.2f, 44, 1.6f, 12, O)
            r(u, lx + 0.1f, 44, 0.6f, 12, Color(0xFF5A5470))
            r(u, lx - 1.2f, 55, 3.6f, 1.2f, O)
            r(u, lx - 1.8f, 39.4f, 4.8f, 5, O)
            r(u, lx - 1.2f, 40, 3.6f, 3.8f, pick(night, Color(0xFFFFE27A), Color(0xFFFFF6E0)))
            r(u, lx + 0.4f, 40, 0.4f, 3.8f, O)
            r(u, lx - 2.4f, 38.4f, 6, 1.2f, O)
            r(u, lx - 0.4f, 37.4f, 2, 1.2f, O)
        }
    }
    if (Decor.BANGKU_TAMAN in placed) {
        // backrest slats, seat and iron legs
        r(u, 3.6f, 56.6f, 21, 4.4f, O)
        r(u, 4, 57, 20.2f, 1.4f, WOOD)
        r(u, 4, 59, 20.2f, 1.4f, WOOD)
        r(u, 4, 57, 20.2f, 0.4f, WOOD_HI)
        r(u, 3, 61, 22.2f, 2, O)
        r(u, 3.4f, 61.4f, 21.4f, 1.2f, WOOD_HI)
        r(u, 4.6f, 63, 1.4f, 4, O)
        r(u, 22.2f, 63, 1.4f, 4, O)
        r(u, 4.6f, 65.6f, 19, 0.6f, O)
    }
    if (Decor.KOLAM_IKAN in placed) {
        ov(u, 69, 64.4f, 12.6f, 3.6f, Color(0xFF9A8FA8))
        ov(u, 69, 64, 12.6f, 3.2f, Color(0xFFC9C2D3))
        ov(u, 69, 64.4f, 11, 2.6f, Color(0xFF4A9BE8))
        r(u, 60, 63, 7, 0.6f, Color(0xFF9FD8FF))
        // lily pad with a flower
        ov(u, 75, 64, 2, 1, Color(0xFF6BCB77))
        r(u, 75, 63.2f, 0.8f, 0.8f, Color(0xFFFF8FB8))
        val fx = 60 + wave(now, 120) % 14
        r(u, fx, 64.6f, 2.5f, 1.2f, Color(0xFFF7A34B))
        r(u, fx - 0.8f, 64.8f, 0.8f, 0.8f, Color(0xFFF7A34B))
        r(u, fx + 0.6f, 64.6f, 0.6f, 0.4f, Color.White)
    }
    if (Decor.AIR_MANCUR in placed) {
        ov(u, 92, 65, 8.4f, 2.6f, O)
        ov(u, 92, 64.6f, 7.8f, 2.2f, Color(0xFFDDE3EE))
        ov(u, 92, 64.6f, 6.4f, 1.4f, Color(0xFF7FC8F8))
        r(u, 91, 57, 2, 7, O)
        r(u, 91.4f, 57, 1.2f, 7, Color(0xFFDDE3EE))
        ov(u, 92, 57, 3.4f, 1.2f, O)
        ov(u, 92, 56.8f, 2.8f, 0.8f, Color(0xFF9FD8FF))
        for (k in 0 until 6) {
            val ph = ((now / 80 + k * 3) % 12) / 12f
            val dir = pick(k % 2 == 0, -1f, 1f)
            r(u, 92 + dir * ph * 6, 55 - 6 * ph + 9 * ph * ph, 0.8f, 0.8f, Color(0xFF9FD8FF))
        }
    }
    if (Decor.BUNGA_MATAHARI in placed) {
        for (k in 0 until 3) {
            val bx = 110 + k * 6f
            val sway = sinf(now / 700.0 + k) * 0.6f
            val top = 50f + (k % 2) * 3
            r(u, bx + 1, top + 3, 1, 68 - top - 3, LEAF)
            r(u, bx + 2, top + 8, 2.4f, 1, LEAF_MID)
            r(u, bx + 2.4f, top + 7.4f, 1.4f, 0.6f, LEAF_MID)
            r(u, bx - 1.4f, top + 11, 2.4f, 1, LEAF)
            r(u, bx - 1, top + 10.4f, 1.4f, 0.6f, LEAF)
            ov(u, bx + 1.5f + sway, top + 1, 3.2f, 3.2f, O)
            ov(u, bx + 1.5f + sway, top + 1, 2.7f, 2.7f, Color(0xFFFFD23F))
            r(u, bx - 0.6f + sway, top - 0.6f, 4.2f, 0.6f, Color(0xFFFFE680))
            ov(u, bx + 1.5f + sway, top + 1, 1.3f, 1.3f, WOOD_DARK)
            r(u, bx + 1 + sway, top + 0.5f, 0.5f, 0.5f, WOOD_HI)
        }
    }
    if (Decor.KINCIR in placed) {
        val cx = 121f
        val cy = 38f
        r(u, cx - 0.6f, cy, 1.4f, 16, O)
        r(u, cx - 0.3f, cy, 0.6f, 16, Color(0xFFE4DCEB))
        val step = wave(now, 110) % 4
        val blades = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF7FC8F8), Color(0xFF6BCB77))
        for (b in 0 until 4) {
            val k = (b + step) % 4
            val dx = listOf(0, 1, 0, -1)[k]
            val dy = listOf(-1, 0, 1, 0)[k]
            r(u, cx - 1.4f + dx * 2.4f, cy - 1.4f + dy * 2.4f, 2.8f, 2.8f, O)
            r(u, cx - 1 + dx * 2.4f, cy - 1 + dy * 2.4f, 2, 2, blades[b])
        }
        r(u, cx - 0.7f, cy - 0.7f, 1.4f, 1.4f, O)
        r(u, cx - 0.3f, cy - 0.3f, 0.6f, 0.6f, Color(0xFFFFD23F))
    }
}
