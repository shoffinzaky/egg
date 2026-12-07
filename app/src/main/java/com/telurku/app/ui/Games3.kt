package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Food
import com.telurku.app.game.Game
import kotlinx.coroutines.delay
import kotlin.random.Random

// ======================= Susun Balok =======================

private const val COLS = 10
private const val ROWS = 18
private const val CELL = 4          // art pixels per block
private const val BW = 64           // art width of the whole board area
private const val BH = ROWS * CELL + 4

/** The seven block shapes, as cells in a 4x4 box. */
private val SHAPES = listOf(
    listOf(0 to 1, 1 to 1, 2 to 1, 3 to 1),   // long
    listOf(0 to 0, 1 to 0, 0 to 1, 1 to 1),   // square
    listOf(1 to 0, 0 to 1, 1 to 1, 2 to 1),   // T
    listOf(1 to 0, 2 to 0, 0 to 1, 1 to 1),   // S
    listOf(0 to 0, 1 to 0, 1 to 1, 2 to 1),   // Z
    listOf(0 to 0, 0 to 1, 1 to 1, 2 to 1),   // J
    listOf(2 to 0, 0 to 1, 1 to 1, 2 to 1),   // L
)
private val BLOCK_COLORS = listOf(
    Color(0xFF7FC8F8), Color(0xFFFFD23F), Color(0xFF9B7BFF), Color(0xFF6BCB77),
    Color(0xFFE84A5F), Color(0xFF4A5D9E), Color(0xFFF7A34B),
)

private class Piece(val kind: Int, var cells: List<Pair<Int, Int>>, var x: Int, var y: Int)

private fun rotated(cells: List<Pair<Int, Int>>): List<Pair<Int, Int>> {
    val r = cells.map { (x, y) -> -y to x }
    val minX = r.minOf { it.first }
    val minY = r.minOf { it.second }
    return r.map { (x, y) -> x - minX to y - minY }
}

private fun DrawScope.drawBlock(col: Float, row: Float, color: Color, px: Float, ox: Float, oy: Float) {
    val l = ox + col * CELL * px
    val t = oy + row * CELL * px
    drawRect(Pal.outline, Offset(l, t), Size(CELL * px, CELL * px))
    drawRect(color, Offset(l + px * 0.5f, t + px * 0.5f), Size((CELL - 1) * px, (CELL - 1) * px))
    drawRect(Color(0x66FFFFFF), Offset(l + px * 0.5f, t + px * 0.5f), Size((CELL - 1) * px, px * 0.7f))
}

/** Mini-game: falling blocks. Fill a whole row to clear it. Ends when the blocks reach the top. */
@Composable
fun BlocksGame(g: Game, onDone: (Int) -> Unit) {
    val board = remember { Array(ROWS) { IntArray(COLS) } }
    var piece by remember { mutableStateOf<Piece?>(null) }
    var nextKind by remember { mutableIntStateOf(Random.nextInt(SHAPES.size)) }
    var lines by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }
    var frame by remember { mutableLongStateOf(0L) }
    var flash by remember { mutableFloatStateOf(0f) }

    fun fits(cells: List<Pair<Int, Int>>, x: Int, y: Int): Boolean = cells.all { (cx, cy) ->
        val bx = x + cx
        val by = y + cy
        bx in 0 until COLS && by < ROWS && (by < 0 || board[by][bx] == 0)
    }

    fun spawn() {
        val k = nextKind
        nextKind = Random.nextInt(SHAPES.size)
        val p = Piece(k, SHAPES[k], 3, 0)
        if (!fits(p.cells, p.x, p.y)) {
            over = true
            Sound.play(Sfx.WRONG)
        } else {
            piece = p
        }
    }

    fun lock() {
        val p = piece ?: return
        for ((cx, cy) in p.cells) {
            val by = p.y + cy
            if (by < 0) { over = true; Sound.play(Sfx.WRONG); return }
            board[by][p.x + cx] = p.kind + 1
        }
        var cleared = 0
        var row = ROWS - 1
        while (row >= 0) {
            if (board[row].all { it != 0 }) {
                for (r in row downTo 1) board[r] = board[r - 1].copyOf()
                board[0] = IntArray(COLS)
                cleared++
            } else {
                row--
            }
        }
        if (cleared > 0) {
            lines += cleared
            flash = 0.25f
            Sound.play(if (cleared >= 2) Sfx.ACHIEVE else Sfx.COIN)
        } else {
            Sound.play(Sfx.TAP)
        }
        piece = null
        spawn()
    }

    fun move(dx: Int) {
        val p = piece ?: return
        if (over) return
        if (fits(p.cells, p.x + dx, p.y)) { p.x += dx; frame++ }
    }

    fun rotate() {
        val p = piece ?: return
        if (over || p.kind == 1) return
        val r = rotated(p.cells)
        for (kick in listOf(0, -1, 1, -2, 2)) {
            if (fits(r, p.x + kick, p.y)) {
                p.cells = r
                p.x += kick
                frame++
                return
            }
        }
    }

    fun down(): Boolean {
        val p = piece ?: return false
        return if (fits(p.cells, p.x, p.y + 1)) { p.y++; true } else { lock(); false }
    }

    fun drop() {
        if (over) return
        while (down()) Unit
        frame++
    }

    LaunchedEffect(Unit) {
        spawn()
        var last = withFrameMillis { it }
        var acc = 0f
        while (!over) {
            val nowMs = withFrameMillis { it }
            val dt = ((nowMs - last) / 1000f).coerceAtMost(0.1f)
            last = nowMs
            flash = (flash - dt).coerceAtLeast(0f)
            acc += dt
            val interval = (0.7f - lines * 0.03f).coerceAtLeast(0.12f)
            if (acc >= interval) {
                acc = 0f
                down()
            }
            frame = nowMs
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Susun Balok", size = 20, color = Pal.yellow)
            PixelText("Baris: $lines", size = 16, color = Color.White)
        }
        PixelText("Rekor: ${g.bestLines} baris", size = 14, color = Pal.mint)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(BW / BH.toFloat())
                .pixelBorder()
        ) {
            Canvas(Modifier.clipToBounds().fillMaxSize()) {
                @Suppress("UNUSED_VARIABLE") val f = frame
                val px = size.width / BW
                val ox = 2 * px
                val oy = 2 * px
                drawRect(Color(0xFF1A1428), Offset.Zero, size)
                drawRect(Color(0xFF241C38), Offset(ox, oy), Size(COLS * CELL * px, ROWS * CELL * px))
                for (c in 1 until COLS) {
                    drawRect(Color(0xFF2C2344), Offset(ox + c * CELL * px, oy), Size(px * 0.3f, ROWS * CELL * px))
                }
                for (r in 0 until ROWS) for (c in 0 until COLS) {
                    val v = board[r][c]
                    if (v != 0) drawBlock(c.toFloat(), r.toFloat(), BLOCK_COLORS[v - 1], px, ox, oy)
                }
                piece?.let { p ->
                    // ghost: where the piece would land
                    var gy = p.y
                    while (fits(p.cells, p.x, gy + 1)) gy++
                    for ((cx, cy) in p.cells) {
                        if (gy + cy >= 0) drawRect(
                            Color(0x33FFFFFF),
                            Offset(ox + (p.x + cx) * CELL * px, oy + (gy + cy) * CELL * px),
                            Size(CELL * px, CELL * px),
                        )
                    }
                    for ((cx, cy) in p.cells) {
                        if (p.y + cy >= 0) drawBlock((p.x + cx).toFloat(), (p.y + cy).toFloat(), BLOCK_COLORS[p.kind], px, ox, oy)
                    }
                }
                if (flash > 0f) drawRect(Color(0x55FFFFFF), Offset(ox, oy), Size(COLS * CELL * px, ROWS * CELL * px))

                // side panel: next piece and the pet cheering
                val sx = ox + COLS * CELL * px + 3 * px
                drawPixelText("NANTI", sx, 3 * px, px * 0.6f, Pal.grey)
                for ((cx, cy) in SHAPES[nextKind]) {
                    drawBlock(cx.toFloat(), cy.toFloat(), BLOCK_COLORS[nextKind], px * 0.8f, sx, 12 * px)
                }
                val hop = if (flash > 0f) 3 else 0
                drawPet(g, sx, (BH - 22 - hop) * px, px, eyesClosed = over)
            }
            if (over) {
                Column(
                    Modifier.align(Alignment.Center).pixelPanel().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelText("Penuh!", size = 20, color = Pal.ink)
                    PixelText("$lines baris dihapus", size = 15, color = Pal.ink)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Selesai", Pal.mint) { onDone(lines) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (!over) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PixelButton("<", Pal.blue, Modifier.weight(1f)) { move(-1) }
                PixelButton("Putar", Pal.yellow, Modifier.weight(1.4f)) { rotate() }
                PixelButton(">", Pal.blue, Modifier.weight(1f)) { move(1) }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PixelButton("Jatuhkan", Pal.orange, Modifier.weight(1f)) { drop() }
                PixelButton("Berhenti", Pal.pink, Modifier.weight(1f)) { onDone(lines) }
            }
        }
    }
}

// ======================= Kartu Kembar =======================

private val CARD_FOODS = listOf(
    Food.NASI, Food.BUAH, Food.IKAN, Food.KUE, Food.ES_KRIM, Food.WORTEL, Food.JAGUNG, Food.STROBERI,
)
private const val CW = 64
private const val CARD = 13
private const val GAP = 2

/** Mini-game: flip two cards at a time and find all 8 matching pairs. No timer. */
@Composable
fun CardsGame(g: Game, onDone: (pairs: Int, moves: Int, allFound: Boolean) -> Unit) {
    val deck = remember { (CARD_FOODS + CARD_FOODS).shuffled() }
    val up = remember { BooleanArray(16) }
    val matched = remember { BooleanArray(16) }
    var first by remember { mutableIntStateOf(-1) }
    var second by remember { mutableIntStateOf(-1) }
    var moves by remember { mutableIntStateOf(0) }
    var pairs by remember { mutableIntStateOf(0) }
    var redraw by remember { mutableIntStateOf(0) }
    val done = pairs == 8

    LaunchedEffect(second) {
        if (second >= 0) {
            delay(800)
            up[first] = false
            up[second] = false
            first = -1
            second = -1
            redraw++
        }
    }

    fun tap(i: Int) {
        if (i !in 0 until 16 || up[i] || matched[i] || second >= 0 || done) return
        up[i] = true
        Sound.play(Sfx.TAP)
        if (first < 0) {
            first = i
        } else {
            moves++
            if (deck[first] == deck[i]) {
                matched[first] = true
                matched[i] = true
                pairs++
                first = -1
                Sound.play(if (pairs == 8) Sfx.ACHIEVE else Sfx.COIN)
            } else {
                second = i
            }
        }
        redraw++
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Kartu Kembar", size = 20, color = Pal.yellow)
            PixelText("Langkah: $moves", size = 15, color = Color.White)
        }
        PixelText(
            "Pasangan: $pairs/8" + if (g.bestCardMoves > 0) "   Rekor: ${g.bestCardMoves} langkah" else "",
            size = 14, color = Pal.mint,
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .pixelBorder()
        ) {
            Canvas(
                Modifier.clipToBounds()
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val px = size.width / CW.toFloat()
                            val ax = pos.x / px - 3
                            val ay = pos.y / px - 3
                            val col = (ax / (CARD + GAP)).toInt()
                            val row = (ay / (CARD + GAP)).toInt()
                            val inX = ax >= 0 && ax % (CARD + GAP) < CARD
                            val inY = ay >= 0 && ay % (CARD + GAP) < CARD
                            if (inX && inY && col in 0..3 && row in 0..3) tap(row * 4 + col)
                        }
                    }
            ) {
                @Suppress("UNUSED_VARIABLE") val r = redraw
                val px = size.width / CW
                drawRect(Color(0xFF3A3170), Offset.Zero, size)
                for (i in 0 until 16) {
                    val l = (3 + (i % 4) * (CARD + GAP)) * px
                    val t = (3 + (i / 4) * (CARD + GAP)) * px
                    drawRect(Pal.outline, Offset(l, t), Size(CARD * px, CARD * px))
                    if (up[i] || matched[i]) {
                        drawRect(if (matched[i]) Color(0xFFFFF0B3) else Pal.panel, Offset(l + px, t + px), Size((CARD - 2) * px, (CARD - 2) * px))
                        val (art, pal) = Sprites.food(deck[i])
                        val w = art.maxOf { it.length }
                        drawSprite(art, pal, l + ((CARD - w) / 2f) * px, t + ((CARD - art.size) / 2f) * px, px)
                    } else {
                        drawRect(Pal.purple, Offset(l + px, t + px), Size((CARD - 2) * px, (CARD - 2) * px))
                        drawRect(Color(0xFFB9A3FF), Offset(l + px, t + px), Size((CARD - 2) * px, px))
                        drawSilhouette(listOf("ooo", "..o", ".oo", "...", ".o."), Color(0xFFE5DBFF), l + 5 * px, t + 4 * px, px)
                    }
                }
            }
            if (done) {
                Column(
                    Modifier.align(Alignment.Center).pixelPanel().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelText("Semua ketemu!", size = 20, color = Pal.ink)
                    PixelText("$moves langkah", size = 15, color = Pal.ink)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Selesai", Pal.mint) { onDone(pairs, moves, true) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (!done) {
            PixelText("Ketuk dua kartu. Kalau gambarnya sama, kartunya tetap terbuka.", size = 13, color = Pal.grey)
            Spacer(Modifier.height(8.dp))
            PixelButton("Berhenti", Pal.pink) { onDone(pairs, moves, false) }
        }
    }
}

// ======================= Ketuk Kepiting =======================

private const val KW = 64
private const val KH = 52
private const val CRAB_LIVES = 3

private val CRAB = listOf(
    "r.r..r.r",
    ".r....r.",
    ".rrrrrr.",
    "rrerrerr",
    ".rrrrrr.",
    "r.r..r.r",
)
private val CRAB_PAL = mapOf('r' to Color(0xFFE84A5F), 'e' to Color(0xFF2A1E33))
private val JELLY = listOf(
    "..pppp..",
    ".pppppp.",
    "pwppwppp",
    "pppppppp",
    "p.p..p.p",
    ".p..p.p.",
)
private val JELLY_PAL = mapOf('p' to Color(0xFFC39BD3), 'w' to Color.White)

/** kind 0 crab, 1 jellyfish. [age] counts seconds since it popped up. */
private class Mole(val hole: Int, val kind: Int, val stay: Float, var age: Float = 0f, var hit: Boolean = false)

private fun holeX(i: Int) = 6f + (i % 3) * 20f
private fun holeY(i: Int) = 16f + (i / 3) * 13f

/**
 * Mini-game: crabs pop out of the sand. Tap them before they hide again.
 * A crab that gets away or a tapped jellyfish costs one of three lives. No timer.
 */
@Composable
fun CrabGame(g: Game, onDone: (Int) -> Unit) {
    val moles = remember { ArrayList<Mole>() }
    var hits by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(CRAB_LIVES) }
    var hurt by remember { mutableFloatStateOf(0f) }
    var frame by remember { mutableLongStateOf(0L) }
    var over by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var last = withFrameMillis { it }
        var spawn = 0.8f
        var elapsed = 0f
        while (lives > 0) {
            val nowMs = withFrameMillis { it }
            val dt = ((nowMs - last) / 1000f).coerceAtMost(0.1f)
            last = nowMs
            elapsed += dt
            hurt = (hurt - dt).coerceAtLeast(0f)
            spawn -= dt
            val maxUp = if (elapsed > 25) 3 else 2
            if (spawn <= 0f && moles.count { !it.hit } < maxUp) {
                val free = (0 until 9).filter { h -> moles.none { it.hole == h } }
                if (free.isNotEmpty()) {
                    val kind = if (Random.nextInt(100) < 18) 1 else 0
                    val stay = (1.4f - elapsed * 0.012f).coerceAtLeast(0.6f)
                    moles.add(Mole(free.random(), kind, stay))
                }
                spawn = (0.9f - elapsed * 0.01f).coerceAtLeast(0.35f)
            }
            val iter = moles.iterator()
            while (iter.hasNext()) {
                val m = iter.next()
                m.age += dt
                if (m.hit && m.age > 0.25f) {
                    iter.remove()
                } else if (!m.hit && m.age > m.stay) {
                    if (m.kind == 0) {
                        lives--
                        hurt = 0.35f
                        Sound.play(Sfx.WRONG)
                    }
                    iter.remove()
                }
            }
            frame = nowMs
        }
        over = true
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Ketuk Kepiting", size = 20, color = Pal.yellow)
            PixelText("Nyawa $lives", size = 16, color = Color.White)
        }
        PixelText("Kepiting: $hits   Rekor: ${g.bestCrab}", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(KW / KH.toFloat())
                .pixelBorder()
        ) {
            Canvas(
                Modifier.clipToBounds()
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            if (lives <= 0) return@detectTapGestures
                            val px = size.width / KW.toFloat()
                            val ax = pos.x / px
                            val ay = pos.y / px
                            val m = moles.firstOrNull { m ->
                                !m.hit && ax in (holeX(m.hole) - 2)..(holeX(m.hole) + 14) &&
                                    ay in (holeY(m.hole) - 9)..(holeY(m.hole) + 4)
                            } ?: return@detectTapGestures
                            m.hit = true
                            m.age = 0f
                            if (m.kind == 0) {
                                hits++
                                Sound.play(Sfx.CATCH)
                            } else {
                                lives--
                                hurt = 0.35f
                                Sound.play(Sfx.WRONG)
                            }
                        }
                    }
            ) {
                @Suppress("UNUSED_VARIABLE") val f = frame
                val px = size.width / KW
                drawRect(Color(0xFF8FD3FF), Offset.Zero, Size(size.width, 9 * px))
                drawRect(Color(0xFF3FA7D6), Offset(0f, 9 * px), Size(size.width, 3 * px))
                drawRect(Color(0xFFFFE9A8), Offset(0f, 12 * px), Size(size.width, (KH - 12) * px))
                for (i in 0 until 9) {
                    val hx = holeX(i)
                    val hy = holeY(i)
                    drawRect(Color(0xFFC9A86A), Offset((hx - 1) * px, (hy - 1) * px), Size(14 * px, 4 * px))
                    drawRect(Color(0xFF6B4A2E), Offset(hx * px, hy * px), Size(12 * px, 2 * px))
                }
                for (m in moles) {
                    val hx = holeX(m.hole)
                    val hy = holeY(m.hole)
                    val rise = when {
                        m.hit -> 1f - m.age / 0.25f
                        m.age < 0.12f -> m.age / 0.12f
                        m.age > m.stay - 0.12f -> (m.stay - m.age) / 0.12f
                        else -> 1f
                    }.coerceIn(0f, 1f)
                    val art = if (m.kind == 0) CRAB else JELLY
                    val pal = if (m.kind == 0) CRAB_PAL else JELLY_PAL
                    val top = hy + 1 - art.size * rise
                    drawSprite(art, pal, (hx + 2) * px, top * px, px)
                    // sand in front of the hole hides the part still underground
                    drawRect(Color(0xFFFFE9A8), Offset((hx - 1) * px, (hy + 2) * px), Size(14 * px, 5.5f * px))
                    if (m.hit && m.kind == 0) drawSilhouette(listOf("o.o", ".o.", "o.o"), Color.White, (hx + 4.5f) * px, (hy - 9) * px, px)
                }
                drawLives(lives, CRAB_LIVES, px)
                if (hurt > 0f) drawRect(Color(0x55E84A5F), Offset.Zero, size)
            }
            if (over) {
                Column(
                    Modifier.align(Alignment.Center).pixelPanel().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelText("Nyawa habis!", size = 20, color = Pal.ink)
                    PixelText("$hits kepiting diusir", size = 15, color = Pal.ink)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Selesai", Pal.mint) { onDone(hits) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (!over) {
            PixelText("Ketuk kepiting sebelum sembunyi. Jangan ketuk ubur-ubur!", size = 13, color = Pal.grey)
            Spacer(Modifier.height(8.dp))
            PixelButton("Berhenti", Pal.pink) { onDone(hits) }
        }
    }
}
