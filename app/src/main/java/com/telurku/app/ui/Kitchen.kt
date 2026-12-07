package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Decor
import com.telurku.app.game.Engine
import com.telurku.app.game.Food
import com.telurku.app.game.FoodKind
import com.telurku.app.game.Game
import com.telurku.app.game.Recipe
import com.telurku.app.game.Stage
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

private const val COOK_MS = 1_800L
const val KIT_W = 64f
const val KIT_H = 34f

val KITCHEN_INFO = listOf(
    "Masak: pilih resep yang sudah ditemukan.",
    "Racik: campur 1-4 bahan. Pas = resep baru!",
    "Salah campur = gosong, tetap bisa dimakan.",
    "Bahan: dari Kebun dan Supermarket.",
    "Masakan bisa disuapkan atau dijual.",
)

/** A food's pixel art centred in a square. */
@Composable
fun FoodIcon(f: Food, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val (art, pal) = Sprites.food(f)
        val w = art.maxOf { it.length }
        val n = maxOf(8, w, art.size).toFloat()
        val px = this.size.width / n
        drawSprite(art, pal, (n - w) / 2f * px, (n - art.size) / 2f * px, px)
    }
}

/** The kitchen room: a scene with the stove, and tabs to cook, experiment, and read the menu book. */
@Composable
fun KitchenPanel(g: Game, now: Long, onChange: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val pot = remember { mutableStateListOf<Food>() }
    var cookStart by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<Food?>(null) }
    var resultNew by remember { mutableStateOf(false) }
    val cooking = now - cookStart in 0L until COOK_MS

    fun startCooking(dish: Food, isNew: Boolean) {
        result = dish
        resultNew = isNew
        cookStart = System.currentTimeMillis()
        Sound.play(Sfx.PLANT)
    }

    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(KIT_W / KIT_H)) {
            val px = size.width / KIT_W
            drawKitchen(g.placedDecor, now, px)
            val t = if (cooking) (now - cookStart) / COOK_MS.toFloat() else -1f
            drawStovePot(now, px, if (tab == 1 && !cooking) pot else emptyList(), t)
            if (!cooking && result != null && now - cookStart < 6_000) drawDishPop(result!!, resultNew, now - cookStart - COOK_MS, px)
            drawKitchenPet(g, now, px, cooking)
        }
    }
    Spacer(Modifier.height(4.dp))
    Box(Modifier.fillMaxWidth().pixelPanel().padding(6.dp)) {
        PixelText(
            when {
                cooking -> "Sedang dimasak... aduk, aduk!"
                result != null && resultNew && now - cookStart < 6_000 -> "RESEP BARU: ${result!!.label}! Sudah dicatat di Buku Menu."
                else -> g.message
            },
            size = 13,
        )
    }
    Spacer(Modifier.height(6.dp))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        val tabs = listOf("Masak", "Racik", "Buku Menu")
        tabs.forEachIndexed { i, label ->
            PixelButton(label, if (tab == i) Pal.yellow else Pal.grey, Modifier.weight(if (i == 2) 1.4f else 1f)) {
                Sound.play(Sfx.TAP)
                tab = i
            }
        }
        InfoButton("Cara memasak", KITCHEN_INFO)
    }
    Spacer(Modifier.height(6.dp))

    when (tab) {
        0 -> CookTab(g, cooking, onChange) { r ->
            Engine.advance(g)
            if (Engine.cook(g, r)) startCooking(r.dish, false) else Sound.play(Sfx.WRONG)
            onChange()
        }
        1 -> MixTab(g, pot, cooking) {
            Engine.advance(g)
            val res = Engine.experiment(g, pot.toList())
            if (res != null) {
                pot.clear()
                startCooking(res.first, res.second)
            } else Sound.play(Sfx.WRONG)
            onChange()
        }
        else -> MenuBook(g)
    }
}

@Composable
private fun CookTab(g: Game, cooking: Boolean, onChange: () -> Unit, onCook: (Recipe) -> Unit) {
    PixelText("Isi dapur", size = 15, color = Pal.yellow)
    val stock = Food.entries.filter { (g.pantry[it] ?: 0) > 0 }
    PixelText(
        if (stock.isEmpty()) "Kosong. Panen di Kebun atau belanja di Kota > Supermarket."
        else stock.joinToString(", ") { "${it.label} ${g.pantry[it]}" },
        size = 12, color = Color.White,
    )
    Spacer(Modifier.height(8.dp))
    val known = Recipe.entries.filter { it in g.recipes }
    for (r in known) {
        val d = r.dish
        val ok = Engine.canCook(g, r)
        val have = g.pantry[d] ?: 0
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .pixelPanel(if (ok) Pal.panel else Color(0xFFE4DCEB))
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FoodIcon(d, 30.dp, Modifier.padding(end = 6.dp))
            Column(Modifier.weight(1f)) {
                PixelText(d.label, size = 15)
                PixelText(
                    "Bahan: " + r.needs.entries.joinToString(", ") { (f, n) -> "$n ${f.label} (${g.pantry[f] ?: 0})" },
                    size = 11, color = Color(0xFF7A6A8A),
                )
                PixelText(
                    "Kenyang +${d.hunger}  Senang +${d.happy}" + if (d.health > 0) "  Sehat +${d.health}" else "",
                    size = 11, color = Color(0xFF3E9A52),
                )
                if (have > 0) PixelText("Stok: $have", size = 11, color = Color(0xFF7A6A8A))
            }
            Column(horizontalAlignment = Alignment.End) {
                PixelButton("Masak", Pal.orange, enabled = ok && !cooking) { onCook(r) }
                if (have > 0) {
                    Spacer(Modifier.height(4.dp))
                    PixelButton("Suapi", Pal.mint, enabled = !cooking) {
                        Engine.advance(g)
                        Sound.play(if (Engine.feed(g, d)) Sfx.EAT else Sfx.WRONG)
                        onChange()
                    }
                }
            }
        }
    }
    val failed = g.pantry[Food.GOSONG] ?: 0
    if (failed > 0) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel(Color(0xFFE4DCEB)).padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FoodIcon(Food.GOSONG, 30.dp, Modifier.padding(end = 6.dp))
            PixelText("Masakan Gosong x$failed", size = 14, modifier = Modifier.weight(1f))
            PixelButton("Suapi", Pal.grey) {
                Engine.advance(g)
                Sound.play(if (Engine.feed(g, Food.GOSONG)) Sfx.EAT else Sfx.WRONG)
                onChange()
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    PixelText(
        "Resep lain masih rahasia. Coba campur bahan di tab Racik!",
        size = 12, color = Pal.grey,
    )
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun MixTab(g: Game, pot: MutableList<Food>, cooking: Boolean, onCook: () -> Unit) {
    PixelText("Panci (${pot.size}/${Engine.MAX_POT})", size = 15, color = Pal.yellow)
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (k in 0 until Engine.MAX_POT) {
            val f = pot.getOrNull(k)
            Box(
                Modifier
                    .weight(1f)
                    .pixelPanel(if (f == null) Color(0xFFE4DCEB) else Pal.panel)
                    .clickable(enabled = f != null && !cooking) {
                        Sound.play(Sfx.TAP)
                        pot.removeAt(k)
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (f != null) FoodIcon(f, 30.dp) else PixelText("+", size = 18, color = Color(0xFFA99FB6))
            }
        }
    }
    PixelText("Ketuk bahan di panci untuk mengeluarkannya.", size = 11, color = Pal.grey)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PixelButton("Masak!", Pal.orange, Modifier.weight(1f), enabled = pot.isNotEmpty() && !cooking) { onCook() }
        PixelButton("Kosongkan", Pal.grey, Modifier.weight(1f), enabled = pot.isNotEmpty() && !cooking) {
            Sound.play(Sfx.TAP)
            pot.clear()
        }
    }
    Spacer(Modifier.height(10.dp))
    PixelText("Bahan di dapur", size = 15, color = Pal.yellow)
    Spacer(Modifier.height(4.dp))
    val items = Food.entries.filter { it.ingredient && (g.pantry[it] ?: 0) > 0 }
    if (items.isEmpty()) {
        PixelText("Belum ada bahan. Panen di Kebun atau belanja di Supermarket (menu Kota).", size = 13, color = Color.White)
    }
    for (rowItems in items.chunked(4)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (f in rowItems) {
                val left = (g.pantry[f] ?: 0) - pot.count { it == f }
                val can = left > 0 && pot.size < Engine.MAX_POT && !cooking
                Column(
                    Modifier
                        .weight(1f)
                        .pixelPanel(if (can) Pal.panel else Color(0xFFE4DCEB))
                        .clickable(enabled = can) {
                            Sound.play(Sfx.TAP)
                            pot.add(f)
                        }
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FoodIcon(f, 28.dp)
                    PixelText(f.label, size = 11, center = true)
                    PixelText("x$left", size = 11, color = Color(0xFF7A6A8A), center = true)
                }
            }
            repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
        }
    }
    Spacer(Modifier.height(6.dp))
    PixelText("Petunjuk resep rahasia ada di tab Buku Menu.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun MenuBook(g: Game) {
    val found = Recipe.entries.count { it in g.recipes }
    PixelText("Buku Menu: $found dari ${Recipe.entries.size} resep", size = 15, color = Pal.yellow)
    ProgressBar(found / Recipe.entries.size.toFloat(), Pal.yellow)
    PixelText("Temukan 5, 10, dan semua resep untuk hadiah Prestasi.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(6.dp))
    for (r in Recipe.entries) {
        val known = r in g.recipes
        val d = r.dish
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .pixelPanel(if (known) Color(0xFFFFF0B3) else Color(0xFFCFC6DA))
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (known) FoodIcon(d, 32.dp, Modifier.padding(end = 6.dp))
            else Canvas(Modifier.padding(end = 6.dp).size(32.dp)) {
                val (art, _) = Sprites.food(d)
                val w = art.maxOf { it.length }
                val px = size.width / 8f
                drawSilhouette(art, Color(0xFF7A6A8A), (8 - w) / 2f * px, (8 - art.size) / 2f * px, px)
            }
            Column(Modifier.weight(1f)) {
                if (known) {
                    PixelText(d.label, size = 15)
                    PixelText(r.needs.entries.joinToString(" + ") { (f, n) -> "$n ${f.label}" }, size = 11, color = Color(0xFF7A6A8A))
                    PixelText(
                        "Kenyang +${d.hunger}  Senang +${d.happy}  Jual ${d.sell} koin",
                        size = 11, color = Color(0xFF3E9A52),
                    )
                } else {
                    PixelText("??? (${r.needs.values.sum()} bahan)", size = 15)
                    PixelText("Petunjuk: ${r.hint}", size = 11, color = Color(0xFF5A4A6A))
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

// ---------- drawing ----------

/** The kitchen: tiled wall, window, counter with a stove, and the kitchen decorations in [placed]. */
fun DrawScope.drawKitchen(placed: Set<Decor>, now: Long, px: Float) {
    val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
    val night = Engine.isNight(hour)
    // wall tiles
    drawRect(Color(0xFFFFF6E0), Offset.Zero, Size(KIT_W * px, 21 * px))
    for (y in 0 until 21 step 4) for (x in 0 until 64 step 4) {
        drawRect(Color(0xFFE9DFC9), Offset(x * px, y * px), Size(px * 0.4f, 4 * px))
        drawRect(Color(0xFFE9DFC9), Offset(x * px, y * px), Size(4 * px, px * 0.4f))
    }
    // floor
    drawRect(Color(0xFFD9C3A0), Offset(0f, 30 * px), Size(KIT_W * px, 4 * px))
    for (x in 0 until 64 step 6) drawRect(Color(0xFFC4AC86), Offset(x * px, 30 * px), Size(3 * px, 2 * px))
    drawRect(Color(0xFFC4AC86), Offset(3 * px, 32 * px), Size(KIT_W * px, 2 * px))

    // window
    val wx = 46f; val wy = 3f; val ww = 14f; val wh = 10f
    val sky = when {
        night -> Color(0xFF1E2A5A)
        hour in 17..18 -> Color(0xFFFF9E6B)
        else -> Color(0xFF8FD3FF)
    }
    drawRect(Pal.outline, Offset((wx - 1) * px, (wy - 1) * px), Size((ww + 2) * px, (wh + 2) * px))
    drawRect(sky, Offset(wx * px, wy * px), Size(ww * px, wh * px))
    if (!night) {
        val drift = ((now / 260) % 18).toFloat()
        drawRect(Color.White, Offset((wx + drift - 4).coerceIn(wx, wx + ww - 5) * px, (wy + 2) * px), Size(5 * px, 1.5f * px))
    } else drawRect(Color(0xFFFFF3C4), Offset((wx + 9) * px, (wy + 2) * px), Size(2.5f * px, 2.5f * px))
    drawRect(Pal.outline, Offset((wx + ww / 2 - 0.4f) * px, wy * px), Size(px * 0.8f, wh * px))
    drawRect(Color(0xFFFFFFFF), Offset((wx - 1.5f) * px, (wy + wh + 0.5f) * px), Size((ww + 3) * px, 1.2f * px))
    if (Decor.TIRAI in placed) {
        val sway = (sin(now / 900.0) * 0.4).toFloat()
        for (side in 0..1) {
            val cx = if (side == 0) wx - 2 else wx + ww - 2
            for (row in 0 until 11) for (col in 0 until 4) {
                val c = if ((row + col) % 2 == 0) Color(0xFFE84A5F) else Color.White
                val off = if (row > 6) sway * (row - 6) / 4 else 0f
                drawRect(c, Offset((cx + col + off) * px, (wy - 1 + row) * px), Size(px + 0.5f, px + 0.5f))
            }
        }
        drawRect(Color(0xFF8B5E3C), Offset((wx - 3) * px, (wy - 2) * px), Size((ww + 6) * px, px * 0.8f))
    }
    if (Decor.POT_KEMANGI in placed) {
        val s = (sin(now / 700.0) * 0.3).toFloat()
        val bx = wx + 9
        drawRect(Color(0xFF3E9A52), Offset((bx + 0.5f + s) * px, (wy + wh - 3) * px), Size(3 * px, 2 * px))
        drawRect(Color(0xFF6BCB77), Offset((bx + s) * px, (wy + wh - 2) * px), Size(4 * px, px))
        drawRect(Pal.outline, Offset(bx * px, (wy + wh - 1) * px), Size(4 * px, 2 * px))
        drawRect(Color(0xFFD9782E), Offset((bx + 0.5f) * px, (wy + wh - 1) * px), Size(3 * px, 1.5f * px))
    }

    // spice rack
    if (Decor.RAK_BUMBU in placed) {
        drawRect(Color(0xFF8B5E3C), Offset(12 * px, 9 * px), Size(13 * px, px))
        val jars = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFFF7A34B))
        jars.forEachIndexed { k, c ->
            val x = 13f + k * 3
            drawRect(Pal.outline, Offset(x * px, 6 * px), Size(2.4f * px, 3 * px))
            drawRect(c, Offset((x + 0.3f) * px, 7 * px), Size(1.8f * px, 1.8f * px))
            drawRect(Color(0xFFB0703C), Offset(x * px, 5.5f * px), Size(2.4f * px, px * 0.6f))
        }
    }
    // wall clock with the real time
    if (Decor.JAM_DINDING in placed) {
        val cx = 30f; val cy = 4f
        drawRect(Pal.outline, Offset((cx - 3) * px, (cy - 3) * px), Size(6 * px, 6 * px))
        drawRect(Pal.outline, Offset((cx - 3.5f) * px, (cy - 2) * px), Size(7 * px, 4 * px))
        drawRect(Color.White, Offset((cx - 2.5f) * px, (cy - 2.5f) * px), Size(5 * px, 5 * px))
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val m = cal.get(Calendar.MINUTE)
        val h = cal.get(Calendar.HOUR) + m / 60f
        val am = Math.toRadians(m * 6.0 - 90)
        val ah = Math.toRadians(h * 30.0 - 90)
        for (k in 1..4) drawRect(Pal.outline, Offset((cx + cos(am).toFloat() * k * 0.5f - 0.2f) * px, (cy + sin(am).toFloat() * k * 0.5f - 0.2f) * px), Size(px * 0.45f, px * 0.45f))
        for (k in 1..3) drawRect(Color(0xFFE84A5F), Offset((cx + cos(ah).toFloat() * k * 0.45f - 0.25f) * px, (cy + sin(ah).toFloat() * k * 0.45f - 0.25f) * px), Size(px * 0.5f, px * 0.5f))
    }

    if (Decor.OBOR in placed) {
        for (tx in listOf(36f, 41f)) {
            drawRect(Color(0xFF6B4226), Offset(tx * px, 9 * px), Size(px, 4 * px))
            drawRect(Pal.outline, Offset((tx - 0.5f) * px, 8.5f * px), Size(2 * px, px))
            val f = ((now / 110 + tx.toLong()) % 3).toFloat()
            drawRect(Color(0xFFF7A34B), Offset((tx - 0.3f) * px, (6 + f * 0.3f) * px), Size(1.6f * px, (2.5f - f * 0.3f) * px))
            drawRect(Color(0xFFFFD23F), Offset((tx + 0.1f) * px, (7 + f * 0.3f) * px), Size(0.8f * px, 1.4f * px))
            drawRect(Color(0x22FFB347), Offset((tx - 3) * px, 4 * px), Size(7 * px, 9 * px))
        }
    }
    if (Decor.LAYAR_HOLO in placed) {
        val a = 0.55f + 0.2f * sin(now / 400.0).toFloat()
        drawRect(Color(0xFF4FE3F0).copy(alpha = a * 0.5f), Offset(12 * px, 11 * px), Size(11 * px, 7 * px))
        drawRect(Color(0xFF4FE3F0).copy(alpha = a), Offset(12 * px, 11 * px), Size(11 * px, px * 0.5f))
        drawRect(Color(0xFF4FE3F0).copy(alpha = a), Offset(12 * px, 17.5f * px), Size(11 * px, px * 0.5f))
        for (k in 0 until 3) drawRect(Color.White.copy(alpha = a), Offset(13.5f * px, (12.5f + k * 1.6f) * px), Size((4 + (k * 3) % 5) * px, px * 0.6f))
        drawRect(Color(0xFFFF7BCB).copy(alpha = a), Offset(19.5f * px, 12.5f * px), Size(2 * px, 2 * px))
    }
    if (Decor.LAMPU_PLANET in placed) {
        val swing = (sin(now / 1000.0) * 0.4).toFloat()
        drawRect(Pal.outline, Offset((10 + swing * 0.3f) * px, 0f), Size(px * 0.3f, 3 * px))
        drawRect(Color(0x33FFD27A), Offset((6 + swing) * px, 2 * px), Size(9 * px, 8 * px))
        drawRect(Pal.outline, Offset((8.5f + swing) * px, 2.6f * px), Size(4 * px, 4 * px))
        drawRect(Color(0xFFF7A34B), Offset((9 + swing) * px, 3 * px), Size(3 * px, 3 * px))
        drawRect(Color(0xFFFFD27A), Offset((7 + swing) * px, 4.3f * px), Size(7 * px, px * 0.6f))
    }
    if (Decor.KERANJANG_BUAH in placed) {
        val bx = 47f
        drawRect(Color(0xFFE84A5F), Offset((bx + 1) * px, 9.5f * px), Size(1.6f * px, 1.6f * px))
        drawRect(Color(0xFFFFD23F), Offset((bx + 2.6f) * px, 9 * px), Size(1.6f * px, 2 * px))
        drawRect(Color(0xFF6BCB77), Offset((bx + 4.2f) * px, 9.6f * px), Size(1.4f * px, 1.4f * px))
        drawRect(Pal.outline, Offset(bx * px, 11 * px), Size(6.5f * px, 2.6f * px))
        drawRect(Color(0xFFC9A86A), Offset((bx + 0.4f) * px, 11.4f * px), Size(5.7f * px, 1.8f * px))
        drawRect(Color(0xFF9B7B45), Offset((bx + 0.4f) * px, 12.2f * px), Size(5.7f * px, px * 0.4f))
    }

    // fridge on the left
    if (Decor.KULKAS in placed) {
        drawRect(Pal.outline, Offset(0.5f * px, 8 * px), Size(10 * px, 22 * px))
        drawRect(Color(0xFFDDEFF7), Offset(1 * px, 8.5f * px), Size(9 * px, 21 * px))
        drawRect(Pal.outline, Offset(1 * px, 16 * px), Size(9 * px, px * 0.5f))
        drawRect(Color(0xFF9A8FA8), Offset(8 * px, 11 * px), Size(px * 0.8f, 3 * px))
        drawRect(Color(0xFF9A8FA8), Offset(8 * px, 18 * px), Size(px * 0.8f, 4 * px))
        drawRect(Color(0xFFFF8FA3), Offset(3 * px, 10 * px), Size(1.5f * px, 1.5f * px))
        drawRect(Color(0xFFFFD23F), Offset(5 * px, 12 * px), Size(1.5f * px, 1.5f * px))
    }

    // counter with a stove in the middle
    val left = if (Decor.KULKAS in placed) 11f else 0f
    drawRect(Pal.outline, Offset(left * px, 20 * px), Size((44 - left) * px, 10 * px))
    drawRect(Color(0xFFB0703C), Offset((left + 0.5f) * px, 21 * px), Size((43 - left) * px, 9 * px))
    drawRect(Color(0xFFE9DFC9), Offset(left * px, 20 * px), Size((44 - left) * px, 1.2f * px))
    for (x in (left + 3).toInt() until 42 step 10) {
        drawRect(Color(0xFF8B5E3C), Offset(x * px, 22.5f * px), Size(7 * px, 6 * px))
        drawRect(Color(0xFFD9935A), Offset((x + 3) * px, 25 * px), Size(px, px * 0.8f))
    }
    drawRect(Pal.outline, Offset(21 * px, 19 * px), Size(20 * px, 1.4f * px))
    if (Decor.TEKO_ANTIK in placed) {
        val tx = left + 3
        drawRect(Pal.outline, Offset(tx * px, 15 * px), Size(5 * px, 5 * px))
        drawRect(Color(0xFFC8794A), Offset((tx + 0.5f) * px, 15.5f * px), Size(4 * px, 4 * px))
        drawRect(Color(0xFFE8A070), Offset((tx + 1) * px, 16 * px), Size(px, 2 * px))
        drawRect(Pal.outline, Offset((tx + 5) * px, 16 * px), Size(1.5f * px, px * 0.6f))
        drawRect(Pal.outline, Offset((tx + 2) * px, 14 * px), Size(px, px))
        val rise = ((now / 150) % 4).toFloat()
        drawRect(Color(0x99FFFFFF), Offset((tx + 6) * px, (14.5f - rise) * px), Size(px * 0.6f, px))
    }

    // hanging lamp over the stove
    if (Decor.LAMPU_GANTUNG in placed) {
        val swing = (sin(now / 1100.0) * 0.5).toFloat()
        drawRect(Pal.outline, Offset((31 + swing * 0.3f) * px, 0f), Size(px * 0.4f, 3 * px))
        if (night || hour >= 17) drawRect(Color(0x33FFE27A), Offset((25 + swing) * px, 4 * px), Size(13 * px, 10 * px))
        drawRect(Pal.outline, Offset((28.5f + swing) * px, 3 * px), Size(5.5f * px, 2.5f * px))
        drawRect(Color(0xFF6BCB77), Offset((29 + swing) * px, 3.4f * px), Size(4.5f * px, 1.6f * px))
        drawRect(Color(0xFFFFE27A), Offset((30 + swing) * px, 5.4f * px), Size(2.5f * px, px * 0.8f))
    }
}

/** The pot on the stove. While cooking ([t] in 0..1) flames rise and a spoon stirs. */
fun DrawScope.drawStovePot(now: Long, px: Float, contents: List<Food>, t: Float) {
    val cooking = t >= 0f
    // flames
    if (cooking) {
        val ph = (now / 90) % 3
        for (k in 0 until 5) {
            val h = 1f + ((k + ph) % 3) * 0.7f
            drawRect(Color(0xFFF7A34B), Offset((24 + k * 3) * px, (19 - h) * px), Size(1.6f * px, h * px))
            drawRect(Color(0xFFFFD23F), Offset((24.4f + k * 3) * px, (19 - h * 0.5f) * px), Size(0.8f * px, h * 0.5f * px))
        }
    }
    // pot
    val shake = if (cooking) (sin(now / 40.0) * 0.25).toFloat() else 0f
    val x0 = 24f + shake
    drawRect(Pal.outline, Offset(x0 * px, 12 * px), Size(15 * px, 7 * px))
    drawRect(Color(0xFF7D6E91), Offset((x0 + 0.6f) * px, 12.6f * px), Size(13.8f * px, 5.8f * px))
    drawRect(Color(0xFFA99FB6), Offset((x0 + 0.6f) * px, 12.6f * px), Size(13.8f * px, px))
    drawRect(Pal.outline, Offset((x0 - 2) * px, 13.5f * px), Size(2 * px, 1.5f * px))
    drawRect(Pal.outline, Offset((x0 + 15) * px, 13.5f * px), Size(2 * px, 1.5f * px))

    // ingredients waiting above the pot, bobbing gently
    contents.forEachIndexed { k, f ->
        val (art, pal) = Sprites.food(f)
        val bob = (sin(now / 380.0 + k * 1.3) * 0.6).toFloat()
        drawSprite(art, pal, (x0 + 0.5f + k * 3.6f) * px, (6.5f + bob) * px, px * 0.6f)
    }

    if (cooking) {
        // soup surface turning and a spoon going round
        val ang = now / 160.0
        drawRect(Color(0xFFFFD27A), Offset((x0 + 1) * px, 12.8f * px), Size(13 * px, px * 0.8f))
        val sx = x0 + 7.5f + (cos(ang) * 4).toFloat()
        drawRect(Color(0xFF8B5E3C), Offset(sx * px, 6 * px), Size(px * 0.8f, 7 * px))
        drawRect(Color(0xFF8B5E3C), Offset((sx - 0.5f) * px, 12 * px), Size(1.8f * px, px))
        // bubbles and steam
        for (k in 0 until 4) {
            val rise = ((now / 70 + k * 9) % 24) / 24f
            val bx = x0 + 2 + k * 3.3f + (sin(now / 200.0 + k) * 0.6).toFloat()
            drawRect(Color(0xAAFFFFFF), Offset(bx * px, (11 - rise * 9) * px), Size(px * 0.9f, px * 0.9f))
        }
        // progress dots
        val done = (t * 5).toInt()
        for (k in 0 until 5) {
            drawRect(if (k <= done) Pal.yellow else Color(0x55FFFFFF), Offset((x0 + 2 + k * 2.4f) * px, 1.2f * px), Size(1.5f * px, 1.5f * px))
        }
    }
}

/** The finished dish jumps out of the pot; a new recipe gets a sparkly burst. */
private fun DrawScope.drawDishPop(dish: Food, isNew: Boolean, sinceDone: Long, px: Float) {
    if (sinceDone < 0) return
    val t = (sinceDone / 500f).coerceAtMost(1f)
    val y = 12f - 8f * (1 - (1 - t) * (1 - t))
    val (art, pal) = Sprites.food(dish)
    val w = art.maxOf { it.length }
    if (isNew) {
        for (k in 0 until 8) {
            val a = k * Math.PI / 4 + sinceDone / 400.0
            val r = 5f + 2f * sin(sinceDone / 150.0 + k).toFloat()
            drawRect(
                if (k % 2 == 0) Pal.yellow else Color.White,
                Offset((31.5f + cos(a).toFloat() * r) * px, (y + 2 + sin(a).toFloat() * r) * px),
                Size(px * 0.8f, px * 0.8f),
            )
        }
    }
    drawSprite(art, pal, (31.5f - w / 2f) * px, y * px, px)
    if (isNew) {
        val cell = px * 0.4f
        val text = "BARU!"
        val tw = PixelFont.lineWidth(text.length, cell)
        drawRect(Pal.outline, Offset(32 * px - tw / 2 - cell * 2, (y - 5) * px - cell), Size(tw + cell * 4, cell * 10))
        drawRect(Pal.yellow, Offset(32 * px - tw / 2 - cell, (y - 5) * px), Size(tw + cell * 2, cell * 8))
        drawPixelText(text, 32 * px - tw / 2, (y - 5) * px + cell, cell, Pal.ink)
    } else {
        drawHeart(38 * px, (y - 3) * px, px * 0.8f)
    }
}

private fun DrawScope.drawKitchenPet(g: Game, now: Long, px: Float, cooking: Boolean) {
    if (g.exploring != null || g.runaway || g.retired || g.asleep || g.stage == Stage.TELUR) return
    val bob = (sin(now / 300.0) * 0.5).toFloat()
    val hop = if (cooking) (kotlin.math.abs(sin(now / 160.0)) * 1.5).toFloat() else 0f
    val x = 46f
    val top = 33f - 16 + bob - hop
    drawRect(Color(0x33000000), Offset((x + 3) * px, 33.2f * px), Size(10 * px, px * 0.8f))
    drawPet(g, x * px, top * px, px, eyesClosed = (now % 3600) < 160, flip = true)
    g.wish?.let { drawWish(it, (x + 1) * px, (top - 9) * px, px, now) }
}

/** A thought bubble with the food the pet wants. */
fun DrawScope.drawWish(f: Food, left: Float, top: Float, px: Float, now: Long) {
    val float = (sin(now / 500.0) * 0.6).toFloat() * px
    drawRect(Pal.outline, Offset(left, top + float), Size(10 * px, 8 * px))
    drawRect(Color.White, Offset(left + 0.6f * px, top + float + 0.6f * px), Size(8.8f * px, 6.8f * px))
    drawRect(Color.White, Offset(left + 6 * px, top + float + 8.4f * px), Size(1.4f * px, 1.4f * px))
    drawRect(Color.White, Offset(left + 7.6f * px, top + float + 10f * px), Size(px, px))
    val (art, pal) = Sprites.food(f)
    val w = art.maxOf { it.length }
    val cell = px * 0.8f
    drawSprite(art, pal, left + 5 * px - w * cell / 2, top + float + 4 * px - art.size * cell / 2, cell)
}

/** Ingredients and dishes that can be fed as they are. */
fun feedable(g: Game): List<Food> = Food.entries.filter {
    it.edible && (it.kind == FoodKind.FEED || (g.pantry[it] ?: 0) > 0)
}
