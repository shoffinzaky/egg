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
import com.telurku.app.game.Book
import com.telurku.app.game.Decor
import com.telurku.app.game.Engine
import com.telurku.app.game.Feature
import com.telurku.app.game.Food
import com.telurku.app.game.FoodKind
import com.telurku.app.game.Game
import com.telurku.app.game.Meta
import com.telurku.app.game.DecorSlot
import com.telurku.app.game.Offer
import com.telurku.app.game.Rarity
import com.telurku.app.game.Place
import com.telurku.app.game.PriceLevel
import com.telurku.app.game.Stage
import com.telurku.app.net.Social
import com.telurku.app.net.SocialStore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import kotlin.math.sin

const val TOWN_SUPER = 0
const val TOWN_TOKO = 1
const val TOWN_TRIPS = 2
const val TOWN_MERCHANT = 3
const val TOWN_POST = 4
const val TOWN_FRIENDS = 5

/** Outside: Toko (your stall), Supermarket (groceries, theme items, yard decorations), Post Office, and trips. */
@Composable
fun TownPanel(g: Game, now: Long, onChange: () -> Unit, tab: Int, setTab: (Int) -> Unit, onWrite: () -> Unit, onFriends: () -> Unit) {
    val away = g.exploring != null
    // the travelling merchant now lives inside the supermarket
    val lockedTab = when (tab) {
        TOWN_TOKO -> !Meta.open(g, Feature.TOKO)
        TOWN_TRIPS -> !Meta.open(g, Feature.JALAN)
        TOWN_POST -> !Meta.open(g, Feature.TEMAN)
        else -> false
    }
    val picked = if (tab == TOWN_MERCHANT || tab == TOWN_FRIENDS || lockedTab) TOWN_SUPER else tab
    val shown = if (away) TOWN_TRIPS else picked
    val tabs = listOf(
        TOWN_SUPER to "Supermarket", TOWN_TOKO to "Toko", TOWN_TRIPS to "Jalan2",
        TOWN_POST to "Kantor Pos", TOWN_FRIENDS to "Teman",
    )
    fun need(i: Int): Feature? = when (i) {
        TOWN_TOKO -> Feature.TOKO
        TOWN_TRIPS -> Feature.JALAN
        TOWN_POST, TOWN_FRIENDS -> Feature.TEMAN
        else -> null
    }
    for (row in tabs.chunked(3)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((i, label) in row) {
                val f = need(i)
                val open = f == null || Meta.open(g, f)
                PixelButton(
                    if (open) label else "$label\nLv ${f?.level}",
                    if (shown == i) Pal.yellow else if (open) Pal.grey else Color(0xFF8A80A0), Modifier.weight(1f),
                    enabled = !away || i == TOWN_TRIPS, textSize = 11, padH = 2.dp,
                    badge = i == TOWN_FRIENDS && open && com.telurku.app.net.Social.requests.isNotEmpty(),
                    locked = !open,
                ) {
                    when {
                        !open && f != null -> { Sound.play(Sfx.WRONG); Toast.show(Meta.lockedText(f)) }
                        i == TOWN_FRIENDS -> { Sound.play(Sfx.TAP); onFriends() }
                        else -> { Sound.play(Sfx.TAP); setTab(i) }
                    }
                }
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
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

/** Supermarket: groceries (limited stock per day, any amount up to it), theme items, and yard decorations. */
@Composable
private fun Supermarket(g: Game, now: Long, onChange: () -> Unit) {
    var sub by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 28f)) {
            drawSupermarket(now, size.width / 64f)
        }
    }
    Spacer(Modifier.height(6.dp))
    // 2 x 2 tabs: four buttons in one row are too narrow on small phones
    listOf(listOf("Makanan", "Dekorasi"), listOf("Baju", "Buku")).forEachIndexed { r, labels ->
        if (r > 0) Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            labels.forEachIndexed { c, label ->
                val i = r * 2 + c
                val need = when (i) {
                    1, 2 -> Feature.GAYA
                    3 -> Feature.BUKU
                    else -> null
                }
                val open = need == null || Meta.open(g, need)
                PixelButton(
                    if (open) label else "$label · Lv ${need?.level}",
                    if (sub == i) Pal.mint else if (open) Pal.grey else Color(0xFF8A80A0),
                    Modifier.weight(1f), textSize = 12, padH = 2.dp, locked = !open,
                ) {
                    if (open) { Sound.play(Sfx.TAP); sub = i }
                    else if (need != null) { Sound.play(Sfx.WRONG); Toast.show(Meta.lockedText(need)) }
                }
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    when (sub) {
        0 -> {
            PixelText("Kulkas ${Engine.fridgeUsed(g)}/${Engine.fridgeCap(g)} · stok baru tiap hari", size = 12, color = Pal.mint)
            for (f in Food.entries.filter { it.kind == FoodKind.GROCERY }) GroceryRow(g, f, now, onChange)
        }
        1 -> {
            val offers = Meta.offers(g, clothes = false, now = now)
            if (offers.isNotEmpty()) PixelText("Diskon hari ini", size = 14, color = Pal.yellow)
            for (o in offers) OfferRow(g, o, now, onChange)
            Spacer(Modifier.height(6.dp))
            DecorShop(g, onChange)
        }
        2 -> {
            val offers = Meta.offers(g, clothes = true, now = now)
            if (offers.isNotEmpty()) PixelText("Diskon hari ini", size = 14, color = Pal.yellow)
            for (o in offers) OfferRow(g, o, now, onChange)
            Spacer(Modifier.height(6.dp))
            AccessoryShop(g, onChange)
        }
        else -> {
            PixelText("Punya ${g.booksOwned.size}/${Book.entries.size} · baca di Kamar > Buku", size = 12, color = Pal.mint)
            for (b in Book.entries) BookShopRow(g, b, onChange)
        }
    }
    Spacer(Modifier.height(16.dp))
}

/** One grocery: stock left today, and a - / + picker to buy any amount up to it. */
@Composable
private fun GroceryRow(g: Game, f: Food, now: Long, onChange: () -> Unit) {
    var want by remember(f) { mutableIntStateOf(1) }
    val open = Meta.level(g) >= f.level
    val left = Engine.stockLeft(g, f, now)
    val qty = want.coerceIn(1, left.coerceAtLeast(1))
    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel(if (open && left > 0) Pal.panel else Color(0xFFE4DCEB)).padding(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FoodIcon(f, 30.dp, Modifier.padding(end = 6.dp))
            Column(Modifier.weight(1f)) {
                PixelText("${f.label} · ${f.price} koin", size = 15)
                PixelText(
                    when {
                        !open -> "Buka di Level ${f.level}"
                        left <= 0 -> "Habis. Besok ada lagi."
                        else -> "Stok $left/${f.stock} · punya ${g.pantry[f] ?: 0}"
                    },
                    size = 11, color = Color(0xFF7A6A8A),
                )
            }
        }
        if (open && left > 0) {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PixelButton("-", Pal.grey, Modifier.width(52.dp), enabled = qty > 1, padH = 2.dp) { want = qty - 1 }
                PixelText("$qty", size = 18, modifier = Modifier.width(36.dp), center = true)
                PixelButton("+", Pal.grey, Modifier.width(52.dp), enabled = qty < left, padH = 2.dp) { want = qty + 1 }
                PixelButton("Beli ${f.price * qty}", Pal.yellow, Modifier.weight(1f), enabled = g.coins >= f.price * qty, textSize = 12, padH = 2.dp) {
                    if (Engine.buyGrocery(g, f, qty, now)) {
                        Sound.play(Sfx.BUY)
                        want = 1
                    } else Sound.play(Sfx.WRONG)
                    onChange()
                }
            }
        }
    }
}

/** One yard decoration with a picture of the front yard wearing it. */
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
        val host = if (out == Place.RUMAH_TEMAN) Social.friends.firstOrNull { it.profile?.code == g.visitCode }?.profile else null
        Box(Modifier.fillMaxWidth().pixelBorder()) {
            PetScene(g, now, null, Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H.toFloat()), trip = true, friend = host)
        }
        Spacer(Modifier.height(6.dp))
        PixelText("${g.name} sedang ${Engine.awayText(g)}.", size = 14, color = Color.White)
        Spacer(Modifier.height(16.dp))
        return
    }
    PixelText("Pilih tujuan. Pet pulang bawa hadiah.", size = 13, color = Color.White)
    val guest = Engine.hosting(g, now)
    if (guest) PixelText("Ada tamu. Tunggu tamu pulang.", size = 12, color = Pal.yellow)
    Spacer(Modifier.height(6.dp))
    for (place in Place.entries.filter { it != Place.RUMAH_TEMAN }) {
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
            PixelButton("Pergi", Pal.yellow, enabled = g.stage != Stage.TELUR && !g.runaway && !g.retired && !guest) {
                Engine.advance(g)
                val ok = Engine.startTrip(g, place)
                Sound.play(if (ok) Sfx.TRIP else Sfx.WRONG)
                if (ok) Social.publishProfile(g)   // friends see the pet is out: no visits meanwhile
                onChange()
            }
        }
    }
    if (Meta.open(g, Feature.TEMAN)) FriendVisits(g, now, onChange)
    Spacer(Modifier.height(16.dp))
}

/** Jalan2 > Rumah Teman: the pet plays at a friend's house for an hour and shows up in their bedroom. */
@Composable
private fun FriendVisits(g: Game, now: Long, onChange: () -> Unit) {
    val scope = rememberCoroutineScope()
    var sending by remember { mutableStateOf(false) }
    Spacer(Modifier.height(10.dp))
    PixelText("Rumah Teman", size = 16, color = Pal.yellow)
    val online = Social.status == Social.Status.ONLINE
    val pals = Social.friends.filter { it.profile != null }
    when {
        !online -> PixelText("Perlu internet. Buka Kantor Pos dulu.", size = 12, color = Pal.grey)
        pals.isEmpty() -> PixelText("Belum ada teman. Tambah di Kantor Pos.", size = 12, color = Pal.grey)
    }
    if (!online) return
    val factor = if (g.fastMode) Engine.FAST_FACTOR else 1
    val hosting = Engine.hosting(g, now)
    if (hosting) PixelText("Ada tamu di rumahmu. Main nanti.", size = 12, color = Pal.yellow)
    for (f in pals) {
        val p = f.profile ?: continue
        val left = Engine.visitsLeft(g, p.code, now)
        val busy = when {
            p.awayUntil > now -> "Pet-nya sedang pergi"
            p.hostUntil > now -> "Sedang ada tamu"
            else -> ""
        }
        val done = left <= 0
        Row(
            Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(52.dp).pixelBorder()) {
                Canvas(Modifier.clipToBounds().fillMaxSize().background(Color(0xFFCDEBFF))) {
                    val px = size.width / 20f
                    drawRect(Color(0xFFC98B5B), Offset(0f, 17 * px), Size(size.width, 3 * px))
                    drawProfilePet(p, 2 * px, 2 * px, px)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                PixelText("Rumah ${p.name}", size = 15)
                val h = SocialStore.hearts(p.code)
                PixelText("♥".repeat(h) + "♡".repeat(5 - h) + " " + SocialStore.title(p.code), size = 11, color = Color(0xFFE84A5F))
                PixelText(
                    when {
                        busy.isNotEmpty() -> busy
                        done -> "Sudah ${Engine.VISITS_PER_DAY}x hari ini"
                        else -> "${Engine.clock(Place.RUMAH_TEMAN.minutes * 60L / factor)} | sisa ${left}x hari ini"
                    },
                    size = 11, color = Color(0xFF7A6A8A),
                )
            }
            PixelButton(
                "Main", Pal.pink,
                enabled = !done && busy.isEmpty() && !hosting && !sending && g.stage != Stage.TELUR && !g.runaway && !g.retired,
            ) {
                Engine.advance(g)
                if (!Engine.canVisit(g, p.code, p.name)) {
                    Sound.play(Sfx.WRONG)
                    onChange()
                } else {
                    sending = true
                    scope.launch {
                        // NonCancellable: switching tab mid-send must not leave the friend with a guest
                        // whose pet never left (or a pet that left without the friend knowing)
                        withContext(NonCancellable) {
                            // the friend may have gone out or got another guest meanwhile: ask the server first
                            val blocked = Social.visitBlocked(f.uid)
                            // the pet leaves here first, so the friend never sees a guest that is still at home
                            Engine.advance(g)
                            val left = blocked == null && Engine.startVisit(g, p.code, p.name, SocialStore.hearts(p.code))
                            val sent = if (left) Social.sendVisit(f.uid, g, g.tripLength) else Social.Sent.FAILED
                            sending = false
                            if (left && sent == Social.Sent.FAILED) {
                                Engine.undoVisit(g)
                                g.message = "Gagal berangkat. Cek internet."
                            }
                            if (left && sent != Social.Sent.FAILED) {
                                SocialStore.addBond(p.code, SocialStore.BOND_VISIT)
                                Social.publishProfile(g)
                                Sound.play(Sfx.TRIP)
                            } else {
                                if (blocked != null) g.message = blocked
                                Sound.play(Sfx.WRONG)
                            }
                            onChange()
                        }
                    }
                }
            }
        }
    }
}

/** One theme item in the supermarket: a picture of it in use, what it is, the old and new price, and Beli. */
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
            } else if (decor != null && decor.slot == DecorSlot.MANDI) {
                Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(BATH_W / BATH_H)) {
                    drawBathPreview(g.placedDecor + decor, now, size.width / BATH_W)
                }
            } else if (decor != null && (decor.slot == DecorSlot.RUMAH || decor.slot == DecorSlot.HALAMAN)) {
                val shown = g.placedDecor.filter { decor.slot == DecorSlot.HALAMAN || it.slot != decor.slot }.toSet() + decor
                Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 34f)) {
                    drawFrontYard(g, now, size.width / 64f, false, shown)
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
                decor?.slot == DecorSlot.MANDI -> "Kamar mandi"
                decor?.slot == DecorSlot.RUMAH -> "Rumah"
                decor?.slot == DecorSlot.HALAMAN -> "Hiasan halaman"
                else -> "Perabot kamar"
            }
            PixelText("$kind · Tema ${theme?.label ?: "-"}", size = 11, color = Color(0xFF7A6A8A))
            if (sold) {
                PixelText("Terjual ke kamu", size = 13, color = Color(0xFF3E9A52))
            } else {
                PixelText("Biasa ${o.basePrice} koin", size = 11, color = Color(0xFF9A8AAA))
                PixelText("Sekarang ${o.price} koin", size = 14, color = Color(0xFFB0603C))
                if (!Meta.themeOpen(g, theme)) PixelText("Terbuka di Level ${theme?.level}", size = 11, color = Color(0xFFC0406A))
            }
        }
        if (!sold) {
            Spacer(Modifier.width(6.dp))
            PixelButton("Beli", Pal.yellow, enabled = g.coins >= o.price && Meta.themeOpen(g, theme), locked = !Meta.themeOpen(g, theme)) {
                Sound.play(if (Meta.buyOffer(g, o)) Sfx.BUY else Sfx.WRONG)
                onChange()
            }
        }
    }
}
