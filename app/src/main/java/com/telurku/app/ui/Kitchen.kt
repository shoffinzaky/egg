package com.telurku.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Engine
import com.telurku.app.game.Food
import com.telurku.app.game.Game
import com.telurku.app.game.Recipe
import kotlinx.coroutines.delay

private const val COOK_MS = 1_600L

/** Kitchen: turn garden crops into dishes. Each dish has its own fullness and happiness. */
@Composable
fun KitchenScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    BackHandler { onBack() }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var cookStart by remember { mutableLongStateOf(0L) }
    var dish by remember { mutableStateOf<Food?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(100)
            now = System.currentTimeMillis()
        }
    }
    val cooking = now - cookStart < COOK_MS

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PixelText("DAPUR", size = 22, color = Pal.yellow, modifier = Modifier.weight(1f))
            PixelButton("Kembali", Pal.mint) { onBack() }
        }
        Spacer(Modifier.height(4.dp))
        PixelText("Koin: ${g.coins}", size = 15, color = Pal.yellow)
        Spacer(Modifier.height(8.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(64f / 28f)
                .pixelBorder()
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val px = size.width / 64f
                // tiled wall and a counter
                drawRect(Color(0xFFFFF6E0), Offset.Zero, size)
                for (y in 0 until 18 step 4) for (x in 0 until 64 step 4) {
                    drawRect(Color(0xFFE9DFC9), Offset(x * px, y * px), Size(px * 0.4f, 4 * px))
                    drawRect(Color(0xFFE9DFC9), Offset(x * px, y * px), Size(4 * px, px * 0.4f))
                }
                drawRect(Color(0xFFB0703C), Offset(0f, 18 * px), Size(size.width, 10 * px))
                drawRect(Color(0xFFD9935A), Offset(0f, 18 * px), Size(size.width, px))
                drawRect(Pal.outline, Offset(0f, 18 * px), Size(size.width, px * 0.4f))
                // stove
                drawRect(Pal.outline, Offset(22 * px, 15 * px), Size(20 * px, 3 * px))
                drawRect(Color(0xFF9A8FA8), Offset(23 * px, 15.5f * px), Size(18 * px, 2 * px))
                // pot
                drawRect(Pal.outline, Offset(24 * px, 7 * px), Size(16 * px, 8 * px))
                drawRect(Color(0xFF7D6E91), Offset(25 * px, 8 * px), Size(14 * px, 6 * px))
                drawRect(Color(0xFFA99FB6), Offset(25 * px, 8 * px), Size(14 * px, px))
                drawRect(Pal.outline, Offset(22 * px, 9 * px), Size(2 * px, 2 * px))
                drawRect(Pal.outline, Offset(40 * px, 9 * px), Size(2 * px, 2 * px))
                if (cooking) {
                    // flames and steam
                    val t = (now / 120) % 3
                    for (i in 0 until 4) {
                        val h = 1f + ((i + t) % 3)
                        drawRect(Color(0xFFF7A34B), Offset((25 + i * 4) * px, (18 - h) * px), Size(2 * px, h * px))
                        drawRect(Color(0xFFFFD23F), Offset((25.5f + i * 4) * px, (18 - h / 2) * px), Size(px, h / 2 * px))
                    }
                    val rise = ((now / 90) % 6).toFloat()
                    for (i in 0 until 3) {
                        drawRect(Color(0xAAFFFFFF), Offset((27 + i * 5 + (rise % 2)) * px, (5 - rise / 2 - i % 2) * px), Size(px, 2 * px))
                    }
                } else {
                    dish?.let { d ->
                        val (art, pal) = Sprites.food(d)
                        val w = art.maxOf { it.length }
                        val bob = if ((now / 300) % 2 == 0L) 0f else 1f
                        drawSprite(art, pal, (32 - w / 2f) * px, (1 + bob) * px, px)
                        drawHeart(44 * px, 2 * px, px)
                    }
                }
                // the pet helping in the kitchen
                drawPet(g, 46 * px, 3 * px, px, eyesClosed = cooking && (now / 400) % 2 == 0L)
            }
        }
        Spacer(Modifier.height(4.dp))
        PixelText(if (cooking) "Sedang dimasak..." else g.message, size = 13, color = Pal.grey)
        Spacer(Modifier.height(8.dp))

        PixelText("BAHAN", size = 16, color = Pal.yellow)
        val crops = listOf(Food.WORTEL, Food.JAGUNG, Food.STROBERI)
        PixelText(crops.joinToString("   ") { "${it.label} ${g.pantry[it] ?: 0}" }, size = 13, color = Color.White)
        Spacer(Modifier.height(8.dp))

        PixelText("RESEP", size = 16, color = Pal.yellow)
        Spacer(Modifier.height(4.dp))
        for (r in Recipe.entries) {
            val d = r.dish
            val ok = Engine.canCook(g, r)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (ok) Pal.panel else Color(0xFFE4DCEB))
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.padding(end = 6.dp).width(30.dp).height(30.dp)) {
                    val px = size.width / 8f
                    val (art, pal) = Sprites.food(d)
                    val w = art.maxOf { it.length }
                    drawSprite(art, pal, (8 - w) / 2f * px, (8 - art.size) / 2f * px, px)
                }
                Column(Modifier.weight(1f)) {
                    PixelText(d.label, size = 15)
                    val needs = r.needs.entries.joinToString(", ") { (f, n) -> "$n ${f.label} (${g.pantry[f] ?: 0})" } +
                        if (r.coins > 0) ", ${r.coins} koin" else ""
                    PixelText("Bahan: $needs", size = 11, color = Color(0xFF7A6A8A))
                    PixelText(
                        "Kenyang +${d.hunger}  Senang +${d.happy}" + if (d.health > 0) "  Sehat +${d.health}" else "",
                        size = 11, color = Color(0xFF3E9A52),
                    )
                    PixelText("Stok: ${g.pantry[d] ?: 0}", size = 11, color = Color(0xFF7A6A8A))
                }
                PixelButton("Masak", Pal.orange, enabled = ok && !cooking) {
                    Engine.advance(g)
                    if (Engine.cook(g, r)) {
                        dish = d
                        cookStart = System.currentTimeMillis()
                        now = cookStart
                        Sound.play(Sfx.HARVEST)
                    } else {
                        Sound.play(Sfx.WRONG)
                    }
                    onChange()
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelText("- Bahan didapat dari kebun dan jalan-jalan.", size = 12, color = Pal.grey)
        PixelText("- Masakan masuk dapur, lalu diberikan lewat tombol Makan.", size = 12, color = Pal.grey)
        PixelText("- Masakan juga bisa dijual di Toko, tab Jual.", size = 12, color = Pal.grey)
        Spacer(Modifier.height(16.dp))
    }
}

/** Shop tab: sell harvest and dishes from the pantry for coins. */
@Composable
fun SellShop(g: Game, onChange: () -> Unit) {
    PixelText(g.message, size = 13, color = Pal.grey)
    Spacer(Modifier.height(8.dp))
    val items = Food.entries.filter { it.sell > 0 && (g.pantry[it] ?: 0) > 0 }
    if (items.isEmpty()) {
        PixelText("Belum ada yang bisa dijual. Panen di kebun atau masak di dapur dulu.", size = 13, color = Color.White)
    }
    for (f in items) {
        val have = g.pantry[f] ?: 0
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .pixelPanel()
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Canvas(Modifier.padding(end = 6.dp).width(26.dp).height(26.dp)) {
                val px = size.width / 8f
                val (art, pal) = Sprites.food(f)
                val w = art.maxOf { it.length }
                drawSprite(art, pal, (8 - w) / 2f * px, (8 - art.size) / 2f * px, px)
            }
            Column(Modifier.weight(1f)) {
                PixelText("${f.label} x$have", size = 15)
                PixelText("${f.sell} koin per buah", size = 12, color = Color(0xFF7A6A8A))
            }
            PixelButton("Jual 1", Pal.yellow) {
                Sound.play(if (Engine.sell(g, f, 1)) Sfx.COIN else Sfx.WRONG)
                onChange()
            }
            Spacer(Modifier.width(6.dp))
            PixelButton("Semua", Pal.orange) {
                Sound.play(if (Engine.sell(g, f, have)) Sfx.COIN else Sfx.WRONG)
                onChange()
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    PixelText("Harga jual: Wortel 3, Jagung 4, Stroberi 6. Masakan lebih mahal!", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}
