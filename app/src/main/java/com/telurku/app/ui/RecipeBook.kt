package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Facts
import com.telurku.app.game.Food
import com.telurku.app.game.FoodQuiz
import com.telurku.app.game.Game
import com.telurku.app.game.Region
import kotlin.math.sin

/** True when today's Kuis Rasa reward can still be won (for a badge on the Menu tab). */
fun foodQuizWaiting(g: Game): Boolean = FoodQuiz.canPlay(g) && !FoodQuiz.rewardedToday(g)

/**
 * The kitchen's book: the recipe list ([menu]), the dish encyclopedia, the Peta Nusantara and the
 * Kuis Rasa, switched with four buttons at the top.
 */
@Composable
fun RecipeBook(g: Game, now: Long, onChange: () -> Unit, menu: @Composable () -> Unit) {
    var part by remember { mutableIntStateOf(0) }
    val quizBadge = foodQuizWaiting(g)
    listOf("Resep", "Ensiklopedi", "Peta", "Kuis").chunked(2).forEachIndexed { r, labels ->
        if (r > 0) Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            labels.forEachIndexed { c, label ->
                val i = r * 2 + c
                PixelButton(
                    label, if (part == i) Pal.yellow else Pal.mint, Modifier.weight(1f),
                    textSize = 12, padH = 2.dp, badge = i == 3 && quizBadge,
                ) {
                    Sound.play(Sfx.TAP)
                    part = i
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    when (part) {
        0 -> menu()
        1 -> Encyclopedia(g)
        2 -> NusantaraMap(g, now)
        else -> FoodQuizView(g, onChange)
    }
}

// ---------- Ensiklopedi ----------

@Composable
private fun Encyclopedia(g: Game) {
    val all = Food.entries.filter { it.dish }
    val got = all.filter { it in g.cookedDishes }
    val rest = all.filter { it !in g.cookedDishes }
    PixelText("Ensiklopedi ${got.size}/${all.size}", size = 15, color = Pal.yellow)
    ProgressBar(got.size / all.size.toFloat(), Pal.yellow)
    Spacer(Modifier.height(6.dp))
    if (got.isEmpty()) PixelText("Masak sesuatu dulu!", size = 13, color = Color.White)
    for (f in got) DishCard(f)
    if (rest.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        PixelText("Belum dimasak", size = 14, color = Pal.grey)
        Spacer(Modifier.height(4.dp))
        for (rowItems in rest.chunked(4)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (f in rowItems) {
                    Column(
                        Modifier.weight(1f).pixelPanel(Color(0xFFCFC6DA)).padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        DishShadow(f, 28.dp)
                        PixelText("???", size = 11, color = Color(0xFF5A4A6A), center = true)
                    }
                }
                repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun DishCard(f: Food) {
    val region = Facts.region(f)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel(Color(0xFFFFF0B3)).padding(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        FoodIcon(f, 36.dp, Modifier.padding(end = 6.dp))
        Column(Modifier.weight(1f)) {
            PixelText(f.label, size = 15)
            val from = when {
                region != null -> "Asal: ${region.label}"
                Facts.widespread(f) -> "Ada di banyak daerah"
                else -> null
            }
            if (from != null) PixelText(from, size = 11, color = Color(0xFFB0703C))
            PixelText(Facts.of(f), size = 12, color = Color(0xFF5A4A6A))
        }
    }
}

/** A dish not cooked yet: its shape in one flat colour. */
@Composable
private fun DishShadow(f: Food, size: Dp) {
    Canvas(Modifier.size(size).clipToBounds()) {
        val (art, _) = Sprites.hi(f)
        val w = art.maxOf { it.length }
        val n = maxOf(8, w, art.size).toFloat()
        val px = this.size.width / n
        drawSilhouette(art, Color(0xFF7A6A8A), (n - w) / 2f * px, (n - art.size) / 2f * px, px)
    }
}

// ---------- Peta Nusantara ----------

@Composable
private fun NusantaraMap(g: Game, now: Long) {
    var sel by remember { mutableStateOf<Region?>(null) }
    val home = Region.entries.filter { !it.foreign }
    val lit = home.filter { r -> Facts.dishes(r).any { it in g.cookedDishes } }.toSet()
    PixelText("Peta Nusantara", size = 15, color = Pal.yellow)
    PixelText("Ketuk titik di peta.", size = 11, color = Pal.grey)
    Spacer(Modifier.height(4.dp))
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .aspectRatio(NusaMap.W / NusaMap.H)
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val u = size.width / NusaMap.W
                        val x = pos.x / u
                        val y = pos.y / u
                        val near = Region.entries.filter { !it.foreign }
                            .minByOrNull { (it.x - x) * (it.x - x) + (it.y - y) * (it.y - y) }
                        sel = near?.takeIf { (it.x - x) * (it.x - x) + (it.y - y) * (it.y - y) < 6f }
                        Sound.play(Sfx.TAP)
                    }
                }
        ) {
            drawNusaMap(size.width / NusaMap.W, now, lit, sel)
        }
    }
    Spacer(Modifier.height(6.dp))
    PixelText("Daerah menyala ${lit.size}/${home.size}", size = 14, color = Pal.mint)
    ProgressBar(lit.size / home.size.toFloat(), Pal.yellow)
    Spacer(Modifier.height(6.dp))
    for (r in home) RegionRow(g, r, r in lit, r == sel) { sel = if (sel == r) null else r }

    val wide = Food.entries.filter { Facts.widespread(it) }
    Spacer(Modifier.height(8.dp))
    PixelText("Ada di banyak daerah", size = 14, color = Pal.yellow)
    Box(Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp)) {
        PixelText(dishNames(g, wide), size = 12, color = Color(0xFF5A4A6A))
    }

    Spacer(Modifier.height(8.dp))
    PixelText("Dari luar negeri", size = 14, color = Pal.yellow)
    for (r in Region.entries.filter { it.foreign }) {
        RegionRow(g, r, Facts.dishes(r).any { it in g.cookedDishes }, false, null)
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun RegionRow(g: Game, r: Region, on: Boolean, picked: Boolean, onTap: (() -> Unit)?) {
    val list = Facts.dishes(r)
    val done = list.count { it in g.cookedDishes }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .pixelPanel(if (picked) Color(0xFFFFF0B3) else Pal.panel)
            .clickable(enabled = onTap != null) { onTap?.invoke() }
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.padding(end = 8.dp).size(14.dp)) {
            drawRect(Pal.outline, Offset.Zero, size)
            val o = size.width * 0.2f
            drawRect(if (on) Pal.yellow else Color(0xFF8A7F99), Offset(o, o), Size(size.width - 2 * o, size.height - 2 * o))
        }
        Column(Modifier.weight(1f)) {
            PixelText("${r.label}  $done/${list.size}", size = 13)
            PixelText(dishNames(g, list), size = 11, color = Color(0xFF7A6A8A))
        }
    }
}

/** "Rendang, ???": cooked dishes by name, the rest hidden. */
private fun dishNames(g: Game, list: List<Food>): String =
    list.joinToString(", ") { if (it in g.cookedDishes) it.label else "???" }

/** A simple pixel map of Indonesia, built once from rectangles. */
private object NusaMap {
    const val W = 62f
    const val H = 24f
    const val SUB = 2
    private const val GW = 124
    private const val GH = 48

    /** Land in map units: x, y, w, h (west Sumatra is left, Papua right). */
    private val LAND: List<FloatArray> = listOf(
        // Sumatra
        floatArrayOf(1f, 1f, 3f, 2f), floatArrayOf(2f, 3f, 4f, 2f), floatArrayOf(4f, 5f, 4f, 2f),
        floatArrayOf(5f, 7f, 5f, 2f), floatArrayOf(7f, 9f, 5f, 2f), floatArrayOf(9f, 11f, 5f, 2f),
        floatArrayOf(11f, 13f, 4f, 2f), floatArrayOf(13f, 15f, 2.5f, 1.5f),
        // Bangka, Belitung
        floatArrayOf(15f, 10.5f, 2.5f, 1f), floatArrayOf(18f, 11.5f, 1.5f, 1f),
        // Jawa, Madura
        floatArrayOf(14f, 16.5f, 5f, 1.8f), floatArrayOf(19f, 17f, 4f, 1.8f), floatArrayOf(23f, 17.4f, 3.5f, 1.8f),
        floatArrayOf(23.8f, 16.4f, 2.2f, 0.8f),
        // Bali and Nusa Tenggara
        floatArrayOf(26.8f, 18.8f, 1.2f, 1f), floatArrayOf(28.4f, 19f, 1f, 1f), floatArrayOf(29.8f, 19f, 3f, 1f),
        floatArrayOf(33.5f, 19.8f, 4.5f, 1f), floatArrayOf(31.5f, 21.2f, 2f, 1f), floatArrayOf(37.5f, 21f, 4.5f, 1.2f),
        // Kalimantan
        floatArrayOf(27f, 0.5f, 3f, 2f), floatArrayOf(24f, 2.5f, 7f, 2f), floatArrayOf(21f, 4.5f, 10f, 2f),
        floatArrayOf(19f, 6.5f, 12f, 2f), floatArrayOf(19.5f, 8.5f, 11f, 2f), floatArrayOf(20.5f, 10.5f, 9f, 2f),
        floatArrayOf(22.5f, 12.5f, 5f, 1.2f),
        // Sulawesi
        floatArrayOf(33f, 6f, 7f, 1.2f), floatArrayOf(33f, 7f, 2f, 5f), floatArrayOf(35f, 9.2f, 3f, 1.1f),
        floatArrayOf(32.5f, 11.5f, 1.8f, 4.5f), floatArrayOf(35.2f, 11.8f, 1.5f, 3.2f),
        // Maluku
        floatArrayOf(43f, 5.5f, 1.5f, 3f), floatArrayOf(41.5f, 12f, 1.5f, 1f), floatArrayOf(44f, 12f, 3.5f, 1f),
        // Papua
        floatArrayOf(47.5f, 9f, 4.5f, 2f), floatArrayOf(51f, 10.5f, 9.5f, 2.5f), floatArrayOf(52f, 13f, 8.5f, 3f),
        floatArrayOf(54f, 16f, 6.5f, 2.5f), floatArrayOf(56.5f, 18.5f, 4f, 1.5f),
    )

    /** Rows of same-coloured cells: x, y, length (cells), kind (1 land, 2 land edge, 3 shallow sea). */
    val runs: List<IntArray> by lazy {
        val land = Array(GH) { BooleanArray(GW) }
        for (cy in 0 until GH) for (cx in 0 until GW) {
            val ux = (cx + 0.5f) / SUB
            val uy = (cy + 0.5f) / SUB
            land[cy][cx] = LAND.any { r -> ux >= r[0] && ux < r[0] + r[2] && uy >= r[1] && uy < r[1] + r[3] }
        }
        fun isLand(x: Int, y: Int): Boolean = x in 0 until GW && y in 0 until GH && land[y][x]
        fun kind(x: Int, y: Int): Int = when {
            isLand(x, y) -> if (isLand(x, y + 1)) 1 else 2
            isLand(x - 1, y) || isLand(x + 1, y) || isLand(x, y - 1) || isLand(x, y + 1) -> 3
            else -> 0
        }
        val out = ArrayList<IntArray>()
        for (cy in 0 until GH) {
            var cx = 0
            while (cx < GW) {
                val k = kind(cx, cy)
                if (k == 0) {
                    cx++
                    continue
                }
                var end = cx + 1
                while (end < GW && kind(end, cy) == k) end++
                out.add(intArrayOf(cx, cy, end - cx, k))
                cx = end
            }
        }
        out
    }

    /** A few fixed wave marks in the sea (map units). */
    val WAVES: List<Pair<Float, Float>> = listOf(
        3f to 14f, 8f to 19f, 4f to 22f, 40f to 3f, 50f to 4f, 56f to 7f, 46f to 20f, 30f to 15.5f, 12f to 4f,
    )
}

private fun DrawScope.drawNusaMap(px: Float, now: Long, lit: Set<Region>, sel: Region?) {
    val cell = px / NusaMap.SUB
    drawRect(Color(0xFF2F6DB5), Offset.Zero, size)
    NusaMap.WAVES.forEachIndexed { k, (wx, wy) ->
        val shift = ((now / 700 + k) % 2).toFloat() * cell
        drawRect(Color(0x66FFFFFF), Offset(wx * px + shift, wy * px), Size(cell * 3, cell))
    }
    for (r in NusaMap.runs) {
        val c = when (r[3]) {
            1 -> Color(0xFF6BCB77)
            2 -> Color(0xFF3E9A52)
            else -> Color(0xFF5B9BD9)
        }
        drawRect(c, Offset(r[0] * cell, r[1] * cell), Size(r[2] * cell + 0.5f, cell + 0.5f))
    }
    // a dot per region; lit ones glow and blink gently
    Region.entries.filter { !it.foreign }.forEachIndexed { k, r ->
        val cx = r.x * px
        val cy = r.y * px
        val s = px * 1.3f
        val o = cell * 0.7f
        val on = r in lit
        if (on) {
            val a = 0.5f + 0.5f * sin(now / 350.0 + k).toFloat()
            drawRect(Pal.yellow.copy(alpha = 0.15f + 0.3f * a), Offset(cx - s, cy - s), Size(s * 2, s * 2))
        }
        drawRect(if (r == sel) Color.White else Pal.outline, Offset(cx - s / 2 - o, cy - s / 2 - o), Size(s + 2 * o, s + 2 * o))
        drawRect(if (on) Pal.yellow else Color(0xFF8A7F99), Offset(cx - s / 2, cy - s / 2), Size(s, s))
        if (on) drawRect(Color.White, Offset(cx - s / 2, cy - s / 2), Size(s / 3, s / 3))
    }
    // name of the picked region in the empty sea, bottom left
    if (sel != null) {
        val t = px * 0.3f
        val tw = PixelFont.lineWidth(sel.label.length, t)
        val left = 1f * px
        val top = (NusaMap.H - 3.4f) * px
        drawRect(Pal.outline, Offset(left - t * 2, top - t * 2), Size(tw + t * 4, t * 12))
        drawRect(Pal.panel, Offset(left - t, top - t), Size(tw + t * 2, t * 10))
        drawPixelText(sel.label, left, top, t, Pal.ink)
    }
}

// ---------- Kuis Rasa ----------

@Composable
private fun FoodQuizView(g: Game, onChange: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    var paid by remember { mutableIntStateOf(-1) }        // -1 = round still going
    val qs = remember(round) { if (round == 0) emptyList<FoodQuiz.Question>() else FoodQuiz.make(g) }
    val paidToday = FoodQuiz.rewardedToday(g)

    fun start() {
        idx = 0
        score = 0
        picked = -1
        paid = -1
        round++
    }

    PixelText("Kuis Rasa", size = 15, color = Pal.yellow)
    Spacer(Modifier.height(4.dp))
    when {
        qs.isEmpty() && !FoodQuiz.canPlay(g) -> {
            PixelText("Masak lebih banyak dulu.", size = 14, color = Color.White)
            PixelText("Masakan daerah: ${FoodQuiz.dishes(g).size}/${FoodQuiz.SIZE}", size = 12, color = Pal.grey)
        }
        qs.isEmpty() -> {
            Column(Modifier.fillMaxWidth().pixelPanel().padding(8.dp)) {
                PixelText("${FoodQuiz.SIZE} soal tentang masakanmu.", size = 14)
                PixelText(
                    if (paidToday) "Hadiah hari ini sudah diambil." else "Benar semua: +${FoodQuiz.COINS} koin",
                    size = 12, color = if (paidToday) Color(0xFF7A6A8A) else Color(0xFF3E9A52),
                )
            }
            Spacer(Modifier.height(6.dp))
            PixelButton("Mulai", Pal.orange, Modifier.fillMaxWidth()) { start() }
        }
        paid >= 0 -> {
            Column(Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFF0B3)).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                PixelText("Benar $score/${qs.size}", size = 18, center = true)
                PixelText(
                    when {
                        paid > 0 -> "+$paid koin, +${FoodQuiz.XP} XP"
                        score == qs.size -> "Hebat! Hadiah sudah diambil hari ini."
                        else -> "Coba lagi!"
                    },
                    size = 13, color = Color(0xFF3E9A52), center = true,
                )
            }
            Spacer(Modifier.height(6.dp))
            PixelButton("Main lagi", Pal.orange, Modifier.fillMaxWidth()) { start() }
        }
        else -> {
            val q = qs[idx.coerceIn(0, qs.size - 1)]
            Row(
                Modifier.fillMaxWidth().pixelPanel().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FoodIcon(q.dish, 36.dp, Modifier.padding(end = 8.dp))
                Column(Modifier.weight(1f)) {
                    PixelText("Soal ${idx + 1}/${qs.size}", size = 11, color = Color(0xFF7A6A8A))
                    PixelText(q.text, size = 14)
                }
            }
            Spacer(Modifier.height(6.dp))
            q.options.forEachIndexed { i, opt ->
                val color = when {
                    picked < 0 -> Pal.mint
                    i == q.answer -> Pal.green
                    i == picked -> Pal.pink
                    else -> Pal.grey
                }
                PixelButton(opt, color, Modifier.fillMaxWidth().padding(vertical = 2.dp), textSize = 13) {
                    if (picked < 0) {
                        picked = i
                        if (i == q.answer) {
                            score++
                            Sound.play(Sfx.CATCH)
                        } else Sound.play(Sfx.WRONG)
                    }
                }
            }
            if (picked >= 0) {
                Spacer(Modifier.height(6.dp))
                Column(Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFF0B3)).padding(8.dp)) {
                    PixelText(
                        if (picked == q.answer) "Benar!" else "Jawabannya: ${q.options[q.answer]}",
                        size = 14, color = if (picked == q.answer) Color(0xFF3E9A52) else Color(0xFFC0392B),
                    )
                    PixelText(Facts.of(q.dish), size = 12, color = Color(0xFF5A4A6A))
                }
                Spacer(Modifier.height(6.dp))
                val last = idx >= qs.size - 1
                PixelButton(if (last) "Lihat hasil" else "Lanjut", Pal.yellow, Modifier.fillMaxWidth()) {
                    if (!last) {
                        idx++
                        picked = -1
                    } else {
                        val got = FoodQuiz.finish(g, score)
                        paid = got
                        Sound.play(if (got > 0) Sfx.ACHIEVE else Sfx.TAP)
                        onChange()
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}
