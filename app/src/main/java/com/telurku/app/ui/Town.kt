package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Engine
import com.telurku.app.game.Food
import com.telurku.app.game.FoodKind
import com.telurku.app.game.Game
import com.telurku.app.game.Meta
import com.telurku.app.game.Place
import com.telurku.app.game.PriceLevel
import com.telurku.app.game.Recipe
import com.telurku.app.game.Stage
import kotlin.math.sin

val TOWN_INFO = listOf(
    "Supermarket: beli bahan masak.",
    "Pasar: pajang barang, tunggu pembeli. Mahal = 2x koin tapi lama.",
    "Pedagang: datang sebentar tiap hari, jual barang tema lebih murah.",
    "Jalan2: pet pergi, pulang bawa hadiah.",
)

/** The town: supermarket, market stall, and trips. */
@Composable
fun TownPanel(g: Game, now: Long, onChange: () -> Unit) {
    var tab by remember { mutableIntStateOf(1) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf("Pasar", "Super\nmarket", "Pedagang", "Jalan2").forEachIndexed { k, label ->
            val i = listOf(1, 0, 3, 2)[k]
            val badge = i == 3 && tab != 3 && Meta.merchantHere(now)
            PixelButton(label, if (tab == i) Pal.yellow else Pal.grey, Modifier.weight(1f), textSize = 12, badge = badge) { Sound.play(Sfx.TAP); tab = i }
        }
        InfoButton("Tentang Kota", TOWN_INFO)
    }
    Spacer(Modifier.height(8.dp))
    when (tab) {
        0 -> Supermarket(g, onChange)
        1 -> Market(g, now, onChange)
        3 -> Merchant(g, now, onChange)
        else -> Trips(g, now, onChange)
    }
}

@Composable
private fun Supermarket(g: Game, onChange: () -> Unit) {
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(64f / 14f)) {
            val px = size.width / 64f
            drawRect(Color(0xFFFFF6E0), Offset.Zero, size)
            // awning stripes
            for (x in 0 until 64 step 4) {
                drawRect(if (x % 8 == 0) Color(0xFF6BCB77) else Color.White, Offset(x * px, 0f), Size(4 * px, 3 * px))
                drawRect(if (x % 8 == 0) Color(0xFF6BCB77) else Color.White, Offset((x + 1) * px, 3 * px), Size(2 * px, px))
            }
            drawPixelText("SUPERMARKET", 10 * px, 5.5f * px, px * 0.65f, Pal.ink)
            // shelves with goods
            val goods = Food.entries.filter { it.kind == FoodKind.GROCERY }
            goods.forEachIndexed { k, f ->
                val (art, pal) = Sprites.food(f)
                drawSprite(art, pal, (2 + k * 7.6f) * px, 7.5f * px, px * 0.75f)
            }
            drawRect(Color(0xFF8B5E3C), Offset(0f, 12.5f * px), Size(size.width, 1.5f * px))
        }
    }
    Spacer(Modifier.height(4.dp))
    PixelText(g.message, size = 13, color = Pal.grey)
    Spacer(Modifier.height(6.dp))
    for (f in Food.entries.filter { it.kind == FoodKind.GROCERY }) {
        val open = Meta.level(g) >= f.level
        val uses = Recipe.entries.filter { f in it.needs }
        val usesText = uses.joinToString(", ") { if (it in g.recipes) it.dish.label else "???" }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FoodIcon(f, 30.dp, Modifier.padding(end = 6.dp))
            Column(Modifier.weight(1f)) {
                PixelText("${f.label} - ${f.price} koin", size = 15)
                if (!open) {
                    PixelText("Buka di Level ${f.level}", size = 11, color = Color(0xFF7A6A8A))
                } else {
                    PixelText("Punya: ${g.pantry[f] ?: 0}" + if (f.edible) " · bisa dimakan" else "", size = 11, color = Color(0xFF7A6A8A))
                    PixelText("Untuk: $usesText", size = 11, color = Color(0xFF5A6A4A))
                }
            }
            if (open) Column(horizontalAlignment = Alignment.End) {
                PixelButton("Beli 1", Pal.mint, enabled = g.coins >= f.price) {
                    Sound.play(if (Engine.buyGrocery(g, f, 1)) Sfx.BUY else Sfx.WRONG)
                    onChange()
                }
                Spacer(Modifier.height(4.dp))
                PixelButton("Beli 5", Pal.yellow, enabled = g.coins >= f.price * 5) {
                    Sound.play(if (Engine.buyGrocery(g, f, 5)) Sfx.BUY else Sfx.WRONG)
                    onChange()
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun Market(g: Game, now: Long, onChange: () -> Unit) {
    var picking by remember { mutableIntStateOf(-1) }
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(64f / 30f)) {
            drawMarket(g, now, size.width / 64f)
        }
    }
    Spacer(Modifier.height(4.dp))
    PixelText(g.message, size = 13, color = Pal.grey)
    Spacer(Modifier.height(6.dp))

    for (i in 0 until Engine.STALL_SLOTS) {
        val s = g.stall[i]
        val f = s.food
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .pixelPanel(if (f != null && s.sold(now)) Color(0xFFFFF0B3) else Pal.panel)
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (f != null) FoodIcon(f, 30.dp, Modifier.padding(end = 6.dp))
            Column(Modifier.weight(1f)) {
                if (f == null) {
                    PixelText("Rak ${i + 1}: kosong", size = 15)
                    PixelText("Pajang barang dari dapur", size = 12, color = Color(0xFF7A6A8A))
                } else if (s.sold(now)) {
                    PixelText("${s.count} ${f.label}: LAKU!", size = 15)
                    PixelText("Pembeli membayar ${s.coins} koin", size = 12, color = Color(0xFF3E9A52))
                } else {
                    PixelText("${s.count} ${f.label} - ${s.coins} koin", size = 15)
                    PixelText("Menunggu pembeli... ${Engine.clock((s.sellAt - now) / 1000)}", size = 12, color = Color(0xFF7A6A8A))
                    val total = (s.sellAt - s.listedAt).coerceAtLeast(1)
                    ProgressBar((now - s.listedAt) / total.toFloat(), Pal.yellow)
                }
            }
            Spacer(Modifier.width(6.dp))
            when {
                f == null -> PixelButton(if (picking == i) "Tutup" else "Pajang", Pal.mint) {
                    Sound.play(Sfx.TAP)
                    picking = if (picking == i) -1 else i
                }
                s.sold(now) -> PixelButton("Ambil", Pal.yellow) {
                    Sound.play(if (Engine.collectStall(g, i, now)) Sfx.COIN else Sfx.WRONG)
                    onChange()
                }
                else -> PixelButton("Tarik", Pal.grey) {
                    Sound.play(if (Engine.collectStall(g, i, now)) Sfx.TAP else Sfx.WRONG)
                    onChange()
                }
            }
        }
        if (picking == i && f == null) {
            ListPicker(g) { food, n, level ->
                if (Engine.listItem(g, i, food, n, level)) {
                    Sound.play(Sfx.BUY)
                    picking = -1
                } else Sound.play(Sfx.WRONG)
                onChange()
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    PixelText("Lapak menjual ke penduduk kota. Makin mahal, makin lama pembeli datang.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun ListPicker(g: Game, onList: (Food, Int, PriceLevel) -> Unit) {
    val items = Food.entries.filter { it.sell > 0 && (g.pantry[it] ?: 0) > 0 }
    var food by remember { mutableStateOf<Food?>(null) }
    var count by remember { mutableIntStateOf(1) }
    var level by remember { mutableStateOf(PriceLevel.PAS) }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, bottom = 6.dp)
            .border(3.dp, Pal.outline)
            .background(Color(0xFFFFF0DC))
            .padding(6.dp)
    ) {
        if (items.isEmpty()) {
            PixelText("Dapur kosong. Panen, masak, atau belanja dulu.", size = 13)
            return@Column
        }
        PixelText("1. Pilih barang", size = 14)
        for (rowItems in items.chunked(4)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (f in rowItems) {
                    Column(
                        Modifier
                            .weight(1f)
                            .pixelPanel(if (food == f) Pal.yellow else Pal.panel)
                            .clickable { Sound.play(Sfx.TAP); food = f; count = 1 }
                            .padding(3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        FoodIcon(f, 24.dp)
                        PixelText(f.label, size = 10, center = true)
                        PixelText("x${g.pantry[f] ?: 0}", size = 10, color = Color(0xFF7A6A8A), center = true)
                    }
                }
                repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        val f = food ?: return@Column
        val max = minOf(g.pantry[f] ?: 0, 10)
        Spacer(Modifier.height(6.dp))
        PixelText("2. Berapa banyak?", size = 14)
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelButton("-", Pal.grey, enabled = count > 1) { count-- }
            PixelText("$count ${f.label}", size = 15, modifier = Modifier.weight(1f), center = true)
            PixelButton("+", Pal.grey, enabled = count < max) { count++ }
            Spacer(Modifier.width(4.dp))
            PixelButton("Semua", Pal.grey) { count = max }
        }
        Spacer(Modifier.height(6.dp))
        PixelText("3. Pasang harga", size = 14)
        val factor = if (g.fastMode) Engine.FAST_FACTOR else 1
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (l in PriceLevel.entries) {
                PixelButton(
                    "${l.label}\n${Engine.stallPrice(f, count, l)} koin\n~${Engine.clock(l.minutes * 60L / factor)}",
                    if (level == l) Pal.yellow else Pal.grey,
                    Modifier.weight(1f),
                ) { Sound.play(Sfx.TAP); level = l }
            }
        }
        Spacer(Modifier.height(6.dp))
        PixelButton("Pajang $count ${f.label}", Pal.orange, Modifier.fillMaxWidth()) { onList(f, count, level) }
    }
}

/** A roadside stall with four shelves; townsfolk walk up to buy. */
private fun DrawScope.drawMarket(g: Game, now: Long, px: Float) {
    val hour = java.util.Calendar.getInstance().apply { timeInMillis = now }.get(java.util.Calendar.HOUR_OF_DAY)
    val night = Engine.isNight(hour)
    drawRect(if (night) Color(0xFF1E2A5A) else Color(0xFF8FD3FF), Offset.Zero, Size(64 * px, 20 * px))
    // houses in the back
    listOf(Triple(2f, Color(0xFFFFB6C9), 7f), Triple(48f, Color(0xFFB5DEFF), 8f), Triple(57f, Color(0xFFFFE27A), 6f)).forEach { (x, c, h) ->
        drawRect(Pal.outline, Offset(x * px, (20 - h) * px), Size(7 * px, h * px))
        drawRect(c, Offset((x + 0.5f) * px, (20.5f - h) * px), Size(6 * px, (h - 0.5f) * px))
        drawRect(Color(0xFFB0703C), Offset((x - 0.5f) * px, (19 - h) * px), Size(8 * px, 1.5f * px))
        drawRect(if (night) Color(0xFFFFE27A) else Color(0xFF7FC8F8), Offset((x + 2) * px, (22 - h) * px), Size(2 * px, 2 * px))
    }
    // road
    drawRect(Color(0xFFD9C3A0), Offset(0f, 20 * px), Size(64 * px, 10 * px))
    for (x in 0 until 64 step 8) drawRect(Color(0xFFC4AC86), Offset((x + 2) * px, 25 * px), Size(3 * px, px * 0.6f))

    // stall
    val sx = 14f; val sw = 32f
    drawRect(Color(0xFF8B5E3C), Offset(sx * px, 4 * px), Size(px, 16 * px))
    drawRect(Color(0xFF8B5E3C), Offset((sx + sw - 1) * px, 4 * px), Size(px, 16 * px))
    for (k in 0 until 8) {
        val c = if (k % 2 == 0) Color(0xFFE84A5F) else Color.White
        drawRect(c, Offset((sx - 1 + k * 4.25f) * px, 2 * px), Size(4.25f * px, 3 * px))
        drawRect(c, Offset((sx - 0.5f + k * 4.25f) * px, 5 * px), Size(3.25f * px, px))
    }
    drawRect(Pal.outline, Offset((sx - 1) * px, 1.5f * px), Size((sw + 2) * px, px * 0.5f))
    // sign
    drawRect(Pal.outline, Offset((sx + 9) * px, 6.5f * px), Size(14 * px, 5 * px))
    drawRect(Color(0xFFFFE2B8), Offset((sx + 9.5f) * px, 7 * px), Size(13 * px, 4 * px))
    drawPixelText("LAPAK ${g.name.take(5).uppercase()}", (sx + 10.2f) * px, 7.8f * px, px * 0.36f, Pal.ink)
    // counter
    drawRect(Pal.outline, Offset((sx - 0.5f) * px, 15 * px), Size((sw + 1) * px, 6 * px))
    drawRect(Color(0xFFD9935A), Offset(sx * px, 15.5f * px), Size(sw * px, 5 * px))
    drawRect(Color(0xFFFFD27A), Offset(sx * px, 15.5f * px), Size(sw * px, px))
    // goods on the counter
    for (i in 0 until Engine.STALL_SLOTS) {
        val s = g.stall[i]
        val f = s.food ?: continue
        val x = sx + 1.5f + i * 7.8f
        val sold = s.sold(now)
        if (!sold) {
            val (art, pal) = Sprites.food(f)
            drawSprite(art, pal, x * px, (15 - art.size * 0.8f) * px, px * 0.8f)
            if (s.count > 1) drawPixelText("${s.count}", (x + 4.8f) * px, (16.3f) * px, px * 0.35f, Pal.ink)
        } else {
            // a coin bag waiting to be collected, bouncing
            val bob = (sin(now / 220.0 + i) * 0.6).toFloat()
            drawSprite(Sprites.BAG, Sprites.BAG_PAL, x * px, (9 + bob) * px, px * 0.9f)
        }
    }

    // the pet behind the counter
    if (g.exploring == null && !g.runaway && !g.retired && !g.asleep && g.stage != Stage.TELUR) {
        val bob = (sin(now / 350.0) * 0.4).toFloat()
        drawPet(g, (sx + 11) * px, (7 + bob) * px, px * 0.55f, eyesClosed = (now % 3600) < 160)
    }

    // buyers: one walks in and out for each shelf sold within the last few seconds,
    // and passers-by stroll along the road
    for (i in 0 until Engine.STALL_SLOTS) {
        val s = g.stall[i]
        if (s.food == null) continue
        val since = now - s.sellAt
        if (since in 0L until 4_000L) {
            val t = since / 4_000f
            val target = sx + 1.5f + i * 7.8f
            val x = if (t < 0.5f) -6 + (target + 6) * (t / 0.5f) else target
            drawBuyer(x, 21f, px, i, now, t >= 0.5f)
        }
    }
    val walkX = ((now / 90) % 90).toFloat() - 10f
    drawBuyer(walkX, 23f, px, 7, now, false)
}

private fun DrawScope.drawBuyer(x: Float, feet: Float, px: Float, seed: Int, now: Long, happy: Boolean) {
    val shirts = listOf(Color(0xFF7FC8F8), Color(0xFFFF8FA3), Color(0xFF6BCB77), Color(0xFFF7A34B), Color(0xFF9B7BFF))
    val hair = listOf(Color(0xFF3B2A4A), Color(0xFF8B5E3C), Color(0xFFFFD23F))
    val step = ((now / 160) % 2).toInt()
    val top = feet - 9
    // legs
    drawRect(Pal.outline, Offset((x + 1) * px, (top + 7) * px), Size(px, (2 - step * 0.5f) * px))
    drawRect(Pal.outline, Offset((x + 3) * px, (top + 7) * px), Size(px, (1.5f + step * 0.5f) * px))
    // body
    drawRect(Pal.outline, Offset(x * px, (top + 3.5f) * px), Size(5 * px, 4 * px))
    drawRect(shirts[seed % shirts.size], Offset((x + 0.4f) * px, (top + 4) * px), Size(4.2f * px, 3 * px))
    // head
    drawRect(Pal.outline, Offset((x + 0.5f) * px, top * px), Size(4 * px, 4 * px))
    drawRect(Color(0xFFFFE2B8), Offset((x + 0.9f) * px, (top + 0.6f) * px), Size(3.2f * px, 3 * px))
    drawRect(hair[seed % hair.size], Offset((x + 0.5f) * px, top * px), Size(4 * px, 1.2f * px))
    drawRect(Pal.outline, Offset((x + 2.8f) * px, (top + 1.8f) * px), Size(px * 0.5f, px * 0.5f))
    if (happy) drawHeart((x + 1) * px, (top - 5) * px, px * 0.6f)
}

@Composable
private fun Trips(g: Game, now: Long, onChange: () -> Unit) {
    val out = g.exploring
    if (out != null) {
        Box(Modifier.fillMaxWidth().pixelPanel().padding(8.dp)) {
            Column {
                PixelText("${g.name} sedang di ${out.label}", size = 15)
                ProgressBar(Engine.tripProgress(g, now), Pal.yellow)
            }
        }
        Spacer(Modifier.height(16.dp))
        return
    }
    PixelText("Pilih tujuan. Pet pulang bawa hadiah.", size = 13, color = Color.White)
    Spacer(Modifier.height(6.dp))
    for (place in Place.entries) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                PixelText(place.label, size = 15)
                PixelText(place.desc, size = 11, color = Color(0xFF7A6A8A))
                val factor = if (g.fastMode) Engine.FAST_FACTOR else 1
                PixelText("${Engine.clock(place.minutes * 60L / factor)} | energi -${place.energy}", size = 11, color = Color(0xFF7A6A8A))
            }
            PixelButton("Pergi", Pal.yellow, enabled = g.stage != Stage.TELUR && !g.runaway && !g.retired) {
                Engine.advance(g)
                Sound.play(if (Engine.startTrip(g, place)) Sfx.TRIP else Sfx.WRONG)
                onChange()
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    PixelText(g.message, size = 13, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}

/** The travelling merchant: here a few hours a day, sells theme items cheaper, even ones not unlocked yet. */
@Composable
private fun Merchant(g: Game, now: Long, onChange: () -> Unit) {
    val here = Meta.merchantHere(now)
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(64f / 18f)) {
            val px = size.width / 64f
            drawRect(Color(0xFFBFE6FF), Offset.Zero, size)
            drawRect(Color(0xFFC9A86A), Offset(0f, 15 * px), Size(size.width, 3 * px))
            if (here) {
                // a cart with a striped roof
                for (x in 0 until 22 step 4) {
                    drawRect(if (x % 8 == 0) Color(0xFF9B7BFF) else Color.White, Offset((22 + x) * px, 3 * px), Size(4 * px, 2 * px))
                }
                drawRect(Pal.outline, Offset(23 * px, 5 * px), Size(px, 8 * px))
                drawRect(Pal.outline, Offset(42 * px, 5 * px), Size(px, 8 * px))
                drawRect(Pal.outline, Offset(21.5f * px, 9.5f * px), Size(23 * px, 4 * px))
                drawRect(Color(0xFFB97A4B), Offset(22 * px, 10 * px), Size(22 * px, 3 * px))
                for (k in 0 until 4) {
                    val bob = if (((now / 300 + k) % 2).toInt() == 0) 0f else 0.4f
                    drawRect(listOf(Pal.yellow, Pal.pink, Pal.mint, Pal.blue)[k], Offset((26 + k * 4) * px, (7.5f + bob) * px), Size(2 * px, 2 * px))
                }
                drawRect(Pal.outline, Offset(25 * px, 13 * px), Size(3 * px, 3 * px))
                drawRect(Pal.outline, Offset(38 * px, 13 * px), Size(3 * px, 3 * px))
                drawBuyer(48f, 15f, px, 4, now, true)
            } else {
                drawPixelText("TUTUP", 22 * px, 7 * px, px * 0.9f, Pal.ink)
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    if (!here) {
        PixelText("Pedagang datang lagi dalam ${Engine.clock(Meta.merchantSeconds(now))}.", size = 13, color = Color.White)
        Spacer(Modifier.height(16.dp))
        return
    }
    PixelText("Pergi dalam ${Engine.clock(Meta.merchantSeconds(now))} · diskon 25%", size = 13, color = Pal.yellow)
    PixelText(g.message, size = 13, color = Pal.grey)
    Spacer(Modifier.height(6.dp))
    val offers = Meta.offers(g, now)
    if (offers.isEmpty()) PixelText("Semua barang sudah kamu punya!", size = 13, color = Color.White)
    for (o in offers) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                PixelText(o.label + if (o.acc?.outfit == true) " (baju)" else "", size = 15)
                PixelText("Tema ${o.theme?.label ?: "-"} · ${o.basePrice} > ${o.price} koin", size = 11, color = Color(0xFF7A6A8A))
            }
            PixelButton("Beli", Pal.yellow, enabled = g.coins >= o.price) {
                Sound.play(if (Meta.buyOffer(g, o)) Sfx.BUY else Sfx.WRONG)
                onChange()
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}
