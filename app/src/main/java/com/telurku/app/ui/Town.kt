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
import androidx.compose.ui.draw.clipToBounds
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
import com.telurku.app.game.DecorSlot
import com.telurku.app.game.Offer
import com.telurku.app.game.Rarity
import com.telurku.app.game.Place
import com.telurku.app.game.PriceLevel
import com.telurku.app.game.Recipe
import com.telurku.app.game.Stage
import kotlin.math.sin

const val TOWN_SUPER = 0
const val TOWN_TOKO = 1
const val TOWN_TRIPS = 2
const val TOWN_MERCHANT = 3
const val TOWN_POST = 4

/** Outside: Toko (your stall), Supermarket, travelling merchant, and trips. */
@Composable
fun TownPanel(g: Game, now: Long, onChange: () -> Unit, tab: Int, setTab: (Int) -> Unit, onWrite: () -> Unit) {
    val away = g.exploring != null
    val shown = if (away) TOWN_TRIPS else tab
    val tabs = listOf(
        TOWN_TOKO to "Toko", TOWN_SUPER to "Supermarket", TOWN_MERCHANT to "Pedagang",
        TOWN_POST to "Kantor Pos", TOWN_TRIPS to "Jalan2",
    )
    for (row in tabs.chunked(3)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (row.size < 3) Spacer(Modifier.weight(0.5f))
            for ((i, label) in row) {
                val badge = !away && i == TOWN_MERCHANT && shown != TOWN_MERCHANT && Meta.merchantHere(now)
                PixelButton(
                    label, if (shown == i) Pal.yellow else Pal.grey, Modifier.weight(1f),
                    enabled = !away || i == TOWN_TRIPS, textSize = 12, badge = badge,
                ) { Sound.play(Sfx.TAP); setTab(i) }
            }
            if (row.size < 3) Spacer(Modifier.weight(0.5f))
        }
        Spacer(Modifier.height(6.dp))
    }
    if (away) {
        PixelText("Tunggu ${g.name} pulang dulu.", size = 12, color = Pal.grey)
        Spacer(Modifier.height(6.dp))
    }
    when (shown) {
        TOWN_SUPER -> Supermarket(g, now, onChange)
        TOWN_TOKO -> Market(g, now, onChange)
        TOWN_MERCHANT -> Merchant(g, now, onChange)
        TOWN_POST -> PostOfficePanel(g, now, onWrite)
        else -> Trips(g, now, onChange)
    }
}

/** Sky, clouds or stars, and a row of little houses and trees, drawn with half-size pixels down to [groundY]. */
internal fun DrawScope.drawTownBack(now: Long, px: Float, groundY: Float) {
    val hour = java.util.Calendar.getInstance().apply { timeInMillis = now }.get(java.util.Calendar.HOUR_OF_DAY)
    val night = Engine.isNight(hour)
    val s = px / 2f
    val w = (size.width / s).toInt() + 1
    val gy = (groundY * 2).toInt()
    fun r(x: Number, y: Number, rw: Number, rh: Number, c: Color) =
        drawRect(c, Offset(x.toFloat() * s, y.toFloat() * s), Size(rw.toFloat() * s + 0.4f, rh.toFloat() * s + 0.4f))

    val top = if (night) Color(0xFF0F1838) else Color(0xFF4A9BE8)
    val low = if (night) Color(0xFF2E3D78) else Color(0xFFCDEBFF)
    val bands = 10
    for (i in 0 until bands) {
        r(0, gy * i / bands.toFloat(), w, gy / bands.toFloat() + 1, androidx.compose.ui.graphics.lerp(top, low, i / (bands - 1f)))
    }
    if (night) {
        for (i in 0 until 12) {
            if (((now / 400 + i) % 5).toInt() != 0) r((i * 37 + 5) % w, (i * 7 + 2) % (gy / 2 + 1), 1, 1, Color.White)
        }
    } else {
        val drift = (now / 140) % (w + 30)
        for (i in 0 until 2) {
            val cx = ((drift + i * 61) % (w + 30)) - 24f
            val cy = 4f + i * 6
            r(cx + 4, cy, 10, 2, Color.White)
            r(cx, cy + 2, 18, 3, Color.White)
            r(cx + 1, cy + 5, 16, 1, Color(0xFFDCEBFA))
        }
    }
    // back trees
    val tree = if (night) Color(0xFF1E4A34) else Color(0xFF5FB46D)
    val treeDark = if (night) Color(0xFF173A28) else Color(0xFF3E9A52)
    for (i in 0 until 9) {
        val tx = i * 15 + (i * 7) % 5
        val th = 8 + (i * 5) % 5
        for (dy in 0 until th) {
            val half = kotlin.math.sqrt((th * th / 4f - (dy - th / 2f) * (dy - th / 2f)).coerceAtLeast(0f))
            r(tx - half, gy - th - 2 + dy, half * 2, 1, if (dy > th / 2) treeDark else tree)
        }
    }
    // houses: body, stepped roof, windows (lit at night), door
    val houses = listOf<List<Long>>(
        listOf<Long>(2, 16, 14, 0xFFFFB6C9, 0xFFB0603C),
        listOf<Long>(22, 14, 11, 0xFFFFF1C9, 0xFF8B5E3C),
        listOf<Long>(94, 16, 15, 0xFFB5DEFF, 0xFF5A6FA8),
        listOf<Long>(112, 14, 12, 0xFFFFE27A, 0xFFB0603C),
    )
    for (hh in houses) {
        val hx = hh[0].toInt(); val hw = hh[1].toInt(); val ht = hh[2].toInt()
        val body = Color(hh[3]); val roof = Color(hh[4])
        val by = gy - ht
        r(hx, by, hw, ht, Pal.outline)
        r(hx + 1, by + 1, hw - 2, ht - 1, body)
        r(hx + 1, by + 1, 1, ht - 1, Color.White.copy(alpha = 0.3f))
        for (k in 0 until 5) r(hx - 1 + k, by - 1 - k, hw + 2 - k * 2, 1, roof)
        r(hx - 1, by - 1, hw + 2, 1, Pal.outline)
        val win = if (night) Color(0xFFFFE27A) else Color(0xFF7FC8F8)
        r(hx + 3, by + 3, 3, 3, Pal.outline); r(hx + 3.5f, by + 3.5f, 2, 2, win)
        r(hx + hw - 6, by + 3, 3, 3, Pal.outline); r(hx + hw - 5.5f, by + 3.5f, 2, 2, win)
        r(hx + hw / 2 - 1.5f, gy - 5, 3, 5, Pal.outline)
        r(hx + hw / 2 - 1f, gy - 4.5f, 2, 4.5f, Color(0xFF8B5E3C))
    }
}

@Composable
private fun Supermarket(g: Game, now: Long, onChange: () -> Unit) {
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 28f)) {
            drawSupermarket(now, size.width / 64f)
        }
    }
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
        Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 30f)) {
            drawMarket(g, now, size.width / 64f)
        }
    }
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

/** The supermarket front, with half-size pixels: sign, striped awning, windows full of goods, sliding door. */
private fun DrawScope.drawSupermarket(now: Long, px: Float) {
    val groundY = 24f
    drawTownBack(now, px, groundY)
    val s = px / 2f
    fun r(x: Number, y: Number, rw: Number, rh: Number, c: Color) =
        drawRect(c, Offset(x.toFloat() * s, y.toFloat() * s), Size(rw.toFloat() * s + 0.4f, rh.toFloat() * s + 0.4f))
    val gy = (groundY * 2).toInt()
    val bx = 18; val bw = 92; val top = 8
    // building
    r(bx - 1, top - 1, bw + 2, gy - top + 1, Pal.outline)
    r(bx, top, bw, gy - top, Color(0xFFFFF6E0))
    for (y in top + 4 until gy step 4) r(bx, y, bw, 0.5f, Color(0xFFF0E2C4))
    // sign board
    r(bx + 6, top - 6, bw - 12, 9, Pal.outline)
    r(bx + 7, top - 5, bw - 14, 7, Color(0xFF3E9A52))
    val cell = px * 0.45f
    val tw = PixelFont.lineWidth(11, cell)
    drawPixelText("SUPERMARKET", (bx + bw / 2f) * s - tw / 2, (top - 4) * s, cell, Color.White)
    // awning with scallops
    for (k in 0 until bw / 6) {
        val c = if (k % 2 == 0) Color(0xFF6BCB77) else Color.White
        r(bx + k * 6, top + 4, 6, 5, c)
        r(bx + k * 6 + 1, top + 9, 4, 1, c)
    }
    r(bx, top + 4, bw, 0.6f, Pal.outline)
    // two windows with shelves of goods
    val goods = Food.entries.filter { it.kind == FoodKind.GROCERY }
    for (wi in 0 until 2) {
        val wx = if (wi == 0) bx + 4 else bx + bw - 36
        r(wx - 1, top + 13, 34, 22, Pal.outline)
        r(wx, top + 14, 32, 20, Color(0xFFDDF3FF))
        r(wx, top + 24, 32, 1, Color(0xFF8B5E3C))
        r(wx, top + 33, 32, 1, Color(0xFF8B5E3C))
        for (k in 0 until 4) {
            val f = goods.getOrNull(wi * 4 + k) ?: continue
            val (art, pal) = Sprites.food(f)
            drawSprite(art, pal, (wx + 1 + k * 8) * s, (top + 16) * s, px * 0.42f)
            drawSprite(art, pal, (wx + 1 + k * 8) * s, (top + 25.5f) * s, px * 0.42f)
        }
        r(wx + 2, top + 15, 1, 6, Color.White.copy(alpha = 0.7f))
        r(wx + 4, top + 15, 1, 3, Color.White.copy(alpha = 0.7f))
    }
    // sliding glass door that opens now and then
    val open = ((now / 2500) % 3).toInt() == 0
    val dx = bx + bw / 2 - 9
    r(dx - 1, top + 13, 20, gy - top - 13, Pal.outline)
    r(dx, top + 14, 18, gy - top - 14, Color(0xFF5A6A8A))
    val slide = if (open) 6 else 0
    r(dx + 1 - slide, top + 15, 8, gy - top - 15, Color(0xFFBFE6FF))
    r(dx + 9 + slide, top + 15, 8, gy - top - 15, Color(0xFFBFE6FF))
    r(dx + 2 - slide, top + 16, 1, 8, Color.White)
    r(dx + 10 + slide, top + 16, 1, 8, Color.White)
    // pavement
    r(0, gy, size.width / s, 8, Color(0xFFC9C2D3))
    r(0, gy, size.width / s, 1, Color(0xFFE4DFEB))
    for (x in 0 until (size.width / s).toInt() step 10) r(x, gy + 1, 0.6f, 7, Color(0xFFB0A8BD))
}

/** A roadside stall with four shelves; townsfolk walk up to buy. */
private fun DrawScope.drawMarket(g: Game, now: Long, px: Float) {
    drawTownBack(now, px, 20f)
    // road, with half-size pixels
    val hp = px / 2f
    drawRect(Color(0xFFC9C2D3), Offset(0f, 20 * px), Size(64 * px, 2 * px))
    drawRect(Color(0xFFE4DFEB), Offset(0f, 20 * px), Size(64 * px, hp))
    drawRect(Color(0xFFD9C3A0), Offset(0f, 22 * px), Size(64 * px, 8 * px))
    for (x in 0 until 128 step 7) drawRect(Color(0xFFC4AC86), Offset((x + 2) * hp, (44 + (x % 3)) * hp + 4 * px), Size(2 * hp, hp))
    for (x in 0 until 128 step 16) drawRect(Color(0xFFF5EEDD), Offset((x + 4) * hp, 26 * px), Size(6 * hp, hp))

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
    val signCell = px * 0.5f
    drawPixelText("TOKO", (sx + 16) * px - PixelFont.lineWidth(4, signCell) / 2, 7.5f * px, signCell, Pal.ink)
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
        Box(Modifier.fillMaxWidth().pixelBorder()) {
            PetScene(g, now, null, Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H.toFloat()), trip = true)
        }
        Spacer(Modifier.height(6.dp))
        PixelText("${g.name} sedang di ${out.label}.", size = 14, color = Color.White)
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
    Spacer(Modifier.height(16.dp))
}

/** The travelling merchant: here a few hours a day, sells 3 theme items a day cheaper, even ones not unlocked yet. */
@Composable
private fun Merchant(g: Game, now: Long, onChange: () -> Unit) {
    val here = Meta.merchantHere(now)
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 26f)) {
            drawMerchant(now, size.width / 64f, here)
        }
    }
    Spacer(Modifier.height(6.dp))
    Box(Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFF0B3)).padding(8.dp)) {
        Column {
            PixelText("Pedagang Keliling", size = 15)
            PixelText("Jual 3 barang tema tiap hari, 25% lebih murah.", size = 12, color = Color(0xFF7A6A8A))
            PixelText("Barang yang di Dekorasi masih terkunci level pun bisa dibeli di sini.", size = 12, color = Color(0xFF7A6A8A))
        }
    }
    Spacer(Modifier.height(6.dp))
    if (!here) {
        PixelText("Datang lagi dalam ${Engine.clock(Meta.merchantSeconds(now))}", size = 14, color = Pal.yellow)
        Spacer(Modifier.height(16.dp))
        return
    }
    PixelText("Pergi dalam ${Engine.clock(Meta.merchantSeconds(now))}", size = 14, color = Pal.yellow)
    Spacer(Modifier.height(4.dp))
    val offers = Meta.offers(g, now)
    if (offers.isEmpty()) PixelText("Semua barang tema sudah kamu punya!", size = 13, color = Color.White)
    for (o in offers) OfferRow(g, o, now, onChange)
    Spacer(Modifier.height(16.dp))
}

/** One item of the merchant: a picture of it in use, what it is, the old and new price, and Beli. */
@Composable
private fun OfferRow(g: Game, o: Offer, now: Long, onChange: () -> Unit) {
    val sold = Meta.soldToday(g, o, now)
    val acc = o.acc
    val decor = o.decor
    val theme = o.theme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .pixelPanel(if (sold) Color(0xFFDCEFD8) else Pal.panel)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(96.dp).pixelBorder()) {
            if (acc != null) {
                Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(1f).background(Color(0xFFFFE9C7))) {
                    val px = size.width / 20f
                    val stage = if (g.stage == Stage.TELUR) Stage.BAYI else g.stage
                    drawPetOf(
                        g.species, stage, g.form, Rarity.BIASA, 2 * px, 3 * px, px,
                        accessory = if (acc.outfit) null else acc,
                        outfit = if (acc.outfit) acc else null,
                    )
                }
            } else if (decor != null && decor.slot == DecorSlot.DAPUR) {
                Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(KIT_W / KIT_H)) {
                    drawKitchen(g.placedDecor + decor, now, size.width / KIT_W)
                }
            } else if (decor != null) {
                val shown = g.placedDecor.filter { decor.slot == DecorSlot.PERABOT || it.slot != decor.slot }.toSet() + decor
                PetScene(g, now, null, Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H.toFloat()), placed = shown)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            PixelText(o.label, size = 15)
            val kind = when {
                acc?.outfit == true -> "Baju"
                acc != null -> "Topi / aksesori"
                decor?.slot == DecorSlot.DINDING -> "Dinding kamar"
                decor?.slot == DecorSlot.KARPET -> "Karpet kamar"
                decor?.slot == DecorSlot.DAPUR -> "Hiasan dapur"
                else -> "Perabot kamar"
            }
            PixelText("$kind · Tema ${theme?.label ?: "-"}", size = 11, color = Color(0xFF7A6A8A))
            if (sold) {
                PixelText("Terjual ke kamu", size = 13, color = Color(0xFF3E9A52))
            } else {
                PixelText("Biasa ${o.basePrice} koin", size = 11, color = Color(0xFF9A8AAA))
                PixelText("Sekarang ${o.price} koin", size = 14, color = Color(0xFFB0603C))
                if (!Meta.themeOpen(g, theme)) PixelText("Di Dekorasi: Level ${theme?.level}", size = 11, color = Color(0xFFC0406A))
            }
        }
        if (!sold) {
            Spacer(Modifier.width(6.dp))
            PixelButton("Beli", Pal.yellow, enabled = g.coins >= o.price) {
                Sound.play(if (Meta.buyOffer(g, o)) Sfx.BUY else Sfx.WRONG)
                onChange()
            }
        }
    }
}

/** The merchant's cart on the road, with half-size pixels; a closed sign when he is away. */
private fun DrawScope.drawMerchant(now: Long, px: Float, here: Boolean) {
    drawTownBack(now, px, 18f)
    val s = px / 2f
    fun r(x: Number, y: Number, rw: Number, rh: Number, c: Color) =
        drawRect(c, Offset(x.toFloat() * s, y.toFloat() * s), Size(rw.toFloat() * s + 0.4f, rh.toFloat() * s + 0.4f))
    fun disc(cx: Float, cy: Float, rad: Int, c: Color) {
        for (dy in -rad..rad) {
            val half = kotlin.math.sqrt((rad * rad - dy * dy).toFloat())
            r(cx - half, cy + dy, half * 2, 1, c)
        }
    }
    val gy = 36
    // road
    r(0, gy, 128, 16, Color(0xFFD9C3A0))
    r(0, gy, 128, 1, Color(0xFFE9D7B8))
    for (x in 0 until 128 step 9) r(x + 3, gy + 6 + (x % 3) * 2, 3, 1, Color(0xFFC4AC86))

    if (!here) {
        // a little signpost
        r(62, gy - 14, 2, 15, Color(0xFF6B4226))
        r(44, gy - 24, 38, 12, Pal.outline)
        r(45, gy - 23, 36, 10, Color(0xFFE8C987))
        val cell = px * 0.4f
        drawPixelText("TUTUP", 63 * s - PixelFont.lineWidth(5, cell) / 2, (gy - 21) * s, cell, Pal.ink)
        // a few leaves blowing past
        for (i in 0 until 3) {
            val lx = ((now / 40 + i * 47) % 150) - 10
            val ly = gy - 6 + 3 * kotlin.math.sin((now / 300.0) + i).toFloat()
            r(lx, ly, 2, 1, Color(0xFF8BC34A))
        }
        return
    }

    val cx = 12
    val cw = 52
    val top = gy - 18
    // canopy poles and a striped canopy with scallops
    r(cx + 2, top - 12, 1.5f, 13, Color(0xFF6B4226))
    r(cx + cw - 4, top - 12, 1.5f, 13, Color(0xFF6B4226))
    for (k in 0 until 9) {
        val c = if (k % 2 == 0) Color(0xFF9B7BFF) else Color.White
        r(cx - 3 + k * 6.5f, top - 14, 6.5f, 5, c)
        r(cx - 2 + k * 6.5f, top - 9, 4.5f, 1.5f, c)
    }
    r(cx - 3, top - 14.5f, 58.5f, 0.8f, Pal.outline)
    // little goods hanging from the canopy, swinging
    val hang = listOf(Color(0xFFFFD23F), Color(0xFFFF8FA3), Color(0xFF7FD4C1), Color(0xFF7FC8F8))
    for (k in 0 until 4) {
        val sw = (kotlin.math.sin(now / 500.0 + k) * 0.8).toFloat()
        r(cx + 9 + k * 11 + sw, top - 8, 0.5f, 2.5f, Pal.outline)
        r(cx + 7.5f + k * 11 + sw, top - 5.5f, 3.5f, 3, hang[k])
    }
    // boxes of goods on the cart
    val box = listOf(Color(0xFFE84A5F), Color(0xFFFFD23F), Color(0xFF6BCB77), Color(0xFF9B7BFF), Color(0xFF7FC8F8))
    for (k in 0 until 5) {
        val y = top - 4 + (k % 2)
        r(cx + 2 + k * 10, y, 7, 4 - (k % 2), Pal.outline)
        r(cx + 2.5f + k * 10, y + 0.5f, 6, 3 - (k % 2), box[k])
    }
    // the cart
    r(cx - 1, top - 1, cw + 2, 13, Pal.outline)
    r(cx, top, cw, 11, Color(0xFFB97A4B))
    r(cx, top, cw, 1.2f, Color(0xFFD9935A))
    for (y in top + 3 until top + 11 step 3) r(cx, y, cw, 0.6f, Color(0xFF8B5E3C))
    // price tag
    r(cx + cw - 22, top + 2, 20, 8, Pal.outline)
    r(cx + cw - 21.5f, top + 2.5f, 19, 7, Color(0xFFE84A5F))
    val tagCell = px * 0.33f
    drawPixelText("-25%", (cx + cw - 12) * s - PixelFont.lineWidth(4, tagCell) / 2, (top + 3.6f) * s, tagCell, Color.White)
    // handle and wheels
    r(cx + cw + 1, top + 4, 10, 1.2f, Color(0xFF6B4226))
    for (wx in listOf(cx + 9, cx + cw - 9)) {
        disc(wx.toFloat(), (gy - 3).toFloat(), 5, Pal.outline)
        disc(wx.toFloat(), (gy - 3).toFloat(), 4, Color(0xFF8B5E3C))
        r(wx - 4, gy - 3.3f, 8, 0.6f, Color(0xFF5A3E2B))
        r(wx - 0.3f, gy - 7, 0.6f, 8, Color(0xFF5A3E2B))
        disc(wx.toFloat(), (gy - 3).toFloat(), 1, Color(0xFFFFD23F))
    }

    // the merchant: hat, mustache, teal coat, waving
    val mx = 86
    val wave = ((now / 350) % 2).toInt()
    r(mx + 2, gy - 8, 2, 8, Color(0xFF3B2A4A))
    r(mx + 6, gy - 8, 2, 8, Color(0xFF3B2A4A))
    r(mx, gy - 20, 10, 13, Pal.outline)
    r(mx + 1, gy - 19, 8, 11, Color(0xFF4FA3A5))
    r(mx + 1, gy - 12, 8, 1, Color(0xFFFFD23F))
    r(mx + 10, gy - 19 - wave * 3, 2, 7, Pal.outline)
    r(mx + 10.4f, gy - 18.6f - wave * 3, 1.2f, 6, Color(0xFF4FA3A5))
    r(mx + 1, gy - 28, 8, 8, Pal.outline)
    r(mx + 2, gy - 27, 6, 6, Color(0xFFFFE2B8))
    r(mx + 3, gy - 25, 1, 1, Pal.outline)
    r(mx + 6, gy - 25, 1, 1, Pal.outline)
    r(mx + 3, gy - 23, 4, 1, Color(0xFF6B4226))
    r(mx - 1, gy - 29, 12, 1.5f, Color(0xFF7A3E9A))
    r(mx + 1, gy - 33, 8, 4, Color(0xFF9B7BFF))
    r(mx + 1, gy - 30.5f, 8, 1, Color(0xFFFFD23F))
    // speech bubble
    val bob = if (((now / 600) % 2).toInt() == 0) 0f else 1f
    r(mx + 13, gy - 34 + bob, 28, 10, Pal.outline)
    r(mx + 13.5f, gy - 33.5f + bob, 27, 9, Color.White)
    r(mx + 12, gy - 28 + bob, 2, 2, Color.White)
    val bubbleCell = px * 0.33f
    drawPixelText("MAMPIR!", (mx + 27) * s - PixelFont.lineWidth(7, bubbleCell) / 2, (gy - 32 + bob) * s, bubbleCell, Pal.ink)
}
