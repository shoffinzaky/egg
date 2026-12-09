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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import com.telurku.app.game.Crop
import com.telurku.app.game.Decor
import com.telurku.app.game.Engine
import com.telurku.app.game.Facts
import com.telurku.app.game.Feature
import com.telurku.app.game.Food
import com.telurku.app.game.FoodKind
import com.telurku.app.game.Game
import com.telurku.app.game.Meta
import com.telurku.app.game.Recipe
import com.telurku.app.game.Stage
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

const val KIT_W = 64f
const val KIT_H = 34f

/** A food's pixel art centred in a square. */
@Composable
fun FoodIcon(f: Food, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).clipToBounds()) {
        val (art, pal) = Sprites.hi(f)
        val w = art.maxOf { it.length }
        val n = maxOf(8, w, art.size).toFloat()
        val px = this.size.width / n
        drawSprite(art, pal, (n - w) / 2f * px, (n - art.size) / 2f * px, px)
    }
}

/** The kitchen room: a scene with the stove and fridge, and tabs to cook, experiment, keep food, and read the menu book. */
@Composable
fun KitchenPanel(g: Game, now: Long, onChange: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val pot = remember { mutableStateListOf<Food>() }
    var popAt by remember { mutableLongStateOf(0L) }
    var popFood by remember { mutableStateOf<Food?>(null) }
    var popNew by remember { mutableStateOf(false) }
    var show by remember { mutableStateOf<Engine.CookResult?>(null) }
    var ateFood by remember { mutableStateOf<Food?>(null) }
    var ateAt by remember { mutableLongStateOf(0L) }
    val cooking = Engine.cooking(g)
    val ready = Engine.cookReady(g, now)

    fun collect() {
        Engine.advance(g)
        val res = Engine.collectCook(g)
        if (res == null) {
            Sound.play(Sfx.WRONG)
        } else {
            popFood = res.food
            popNew = res.isNew
            popAt = System.currentTimeMillis()
            if (res.secret) show = res
            else Sound.play(if (res.isNew) Sfx.ACHIEVE else Sfx.HARVEST)
        }
        onChange()
    }

    // keyed once; always calls the newest state (the screen redraws every 60 ms)
    val sceneTap by rememberUpdatedState<(Float) -> Unit>({ x ->
        when {
            x < 11f -> { Sound.play(Sfx.TAP); tab = TAB_FRIDGE }
            x in 20f..42f && Engine.cookReady(g) -> collect()
            else -> Unit
        }
    })

    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(
            Modifier.clipToBounds()
                .fillMaxWidth()
                .aspectRatio(KIT_W / KIT_H)
                .pointerInput(Unit) {
                    detectTapGestures { pos -> sceneTap(pos.x / (size.width / KIT_W)) }
                }
        ) {
            val px = size.width / KIT_W
            drawKitchen(g.placedDecor, now, px, Engine.fridgeUsed(g) / Engine.fridgeCap(g).toFloat())
            val t = if (cooking && !ready) Engine.cookProgress(g, now) else -1f
            drawStovePot(now, px, if (tab == 2 && !cooking) pot else emptyList(), t, ready)
            popFood?.let { if (now - popAt < 2_500) drawDishPop(it, popNew, now - popAt, px) }
            ateFood?.let { if (now - ateAt < 1_600) drawDishPop(it, false, now - ateAt, px, cx = 52f) }
            drawKitchenPet(g, now, px, cooking && !ready)
        }
    }
    Spacer(Modifier.height(4.dp))
    Box(Modifier.fillMaxWidth().pixelPanel(if (ready) Color(0xFFFFF0B3) else Pal.panel).padding(6.dp)) {
        Column {
            val f = g.cookFood
            PixelText(
                when {
                    f == null && g.exploring != null -> "${g.name} pergi. Masak nanti."
                    f == null -> "Panci kosong. Pilih menu di Masak."
                    ready -> "Matang! Ketuk panci."
                    g.cookMixed -> "Racikan dimasak... ${Engine.clock(Engine.cookSecondsLeft(g, now))}"
                    else -> "${f.label} dimasak... ${Engine.clock(Engine.cookSecondsLeft(g, now))}"
                },
                size = 13,
            )
            if (f != null && !ready) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { ProgressBar(Engine.cookProgress(g, now), Pal.orange) }
                    Spacer(Modifier.width(6.dp))
                    PixelButton("Batal", Pal.grey, textSize = 12, padH = 4.dp) {
                        Engine.advance(g)
                        Sound.play(if (Engine.cancelCook(g)) Sfx.TAP else Sfx.WRONG)
                        onChange()
                    }
                }
            }
            if (ready) {
                Spacer(Modifier.height(4.dp))
                PixelButton(
                    if (g.cookMixed) "Ambil hasil racikan" else "Ambil ${g.cookCount} ${f?.label}",
                    Pal.yellow, Modifier.fillMaxWidth(),
                ) { collect() }
            }
        }
    }
    Spacer(Modifier.height(6.dp))

    // 2 rows of 3 tabs; Racik (free mixing) opens at a level, the rest from the start
    val racikOpen = Meta.open(g, Feature.RACIK)
    val bookBadge = foodQuizWaiting(g)
    listOf("Makan", "Masak", "Racik", "Kulkas", "Menu", "Bahan").chunked(3).forEachIndexed { r, labels ->
        if (r > 0) Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            labels.forEachIndexed { c, label ->
                val i = r * 3 + c
                val locked = i == TAB_MIX && !racikOpen
                Box(Modifier.weight(1f)) {
                    PixelButton(
                        if (locked) "$label Lv ${Feature.RACIK.level}" else label,
                        when {
                            locked -> Color(0xFFCFC6DA)
                            tab == i -> Pal.yellow
                            else -> Pal.grey
                        },
                        Modifier.fillMaxWidth(), textSize = 12, padH = 2.dp, badge = i == 4 && bookBadge && tab != 4,
                    ) {
                        if (locked) {
                            Sound.play(Sfx.WRONG)
                            Toast.show(Meta.lockedText(Feature.RACIK))
                        } else {
                            Sound.play(Sfx.TAP)
                            tab = i
                        }
                    }
                    if (locked) {
                        Canvas(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp).size(12.dp)) {
                            drawSprite(LOCK_ART, LOCK_PAL, 0f, 0f, size.width / 7f)
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(6.dp))

    when (tab) {
        0 -> EatTab(g) { f ->
            Engine.advance(g)
            if (Engine.feed(g, f)) {
                Sound.play(Sfx.EAT)
                ateFood = f
                ateAt = System.currentTimeMillis()
            } else Sound.play(Sfx.WRONG)
            onChange()
        }
        1 -> CookTab(g, cooking) { r ->
            Engine.advance(g)
            Sound.play(if (Engine.cook(g, r)) Sfx.PLANT else Sfx.WRONG)
            onChange()
        }
        TAB_MIX -> if (racikOpen) {
            MixTab(g, pot, cooking) {
                Engine.advance(g)
                if (Engine.experiment(g, pot.toList())) {
                    pot.clear()
                    Sound.play(Sfx.PLANT)
                } else Sound.play(Sfx.WRONG)
                onChange()
            }
        } else {
            PixelText(Meta.lockedText(Feature.RACIK), size = 13, color = Color.White)
        }
        TAB_FRIDGE -> FridgeTab(g, onChange)
        4 -> RecipeBook(g, now, onChange) { MenuBook(g) }
        else -> IngredientTab(g)
    }

    show?.let { res -> FoodShowcase(res.food, res.isNew, res.count) { show = null } }
}

private const val TAB_MIX = 2
private const val TAB_FRIDGE = 3

/** A small padlock for locked tabs (7x7). */
private val LOCK_ART = listOf(
    "..ooo..",
    ".o...o.",
    ".o...o.",
    "ooooooo",
    "oyyoyyo",
    "oyyoyyo",
    "ooooooo",
)
private val LOCK_PAL = mapOf('o' to Pal.outline, 'y' to Pal.yellow)

/** Feeding happens in the kitchen: every food the pet can eat now, with the stock in the fridge. */
@Composable
private fun EatTab(g: Game, onEat: (Food) -> Unit) {
    val canEat = g.stage != Stage.TELUR && g.exploring == null && !g.runaway && !g.retired && !g.asleep
    Row(verticalAlignment = Alignment.CenterVertically) {
        PixelText("Kenyang ${g.hunger.toInt()}%", size = 14, color = Pal.yellow, modifier = Modifier.width(130.dp))
        Box(Modifier.weight(1f)) { ProgressBar((g.hunger / 100).toFloat(), Pal.orange) }
    }
    g.wish?.let { PixelText("Ingin: ${it.label} (+${Engine.WISH_COINS} koin)", size = 12, color = Pal.mint) }
    when {
        g.stage == Stage.TELUR -> PixelText("Telur belum bisa makan.", size = 13, color = Color.White)
        g.exploring != null -> PixelText("${g.name} sedang jalan-jalan.", size = 13, color = Color.White)
        g.asleep -> PixelText("${g.name} sedang tidur.", size = 13, color = Color.White)
    }
    Spacer(Modifier.height(6.dp))
    for (rowFoods in feedable(g).chunked(3)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (f in rowFoods) {
                val have = g.pantry[f] ?: 0
                val color = when {
                    g.wish == f -> Pal.yellow
                    have > 0 -> Pal.green
                    f.snack -> Pal.pink
                    else -> Pal.mint
                }
                val can = canEat && (have > 0 || g.coins >= f.price)
                Column(
                    Modifier
                        .weight(1f)
                        .pixelPanel(if (can) color else Color(0xFFE4DCEB))
                        .clickable(enabled = can) { onEat(f) }
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FoodIcon(f, 30.dp)
                    PixelText(f.label, size = 12, center = true)
                    PixelText(
                        when {
                            have > 0 -> "stok $have"
                            f.price == 0 -> "gratis"
                            else -> "${f.price} koin"
                        },
                        size = 11, color = Pal.ink, center = true,
                    )
                }
            }
            repeat(3 - rowFoods.size) { Spacer(Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(6.dp))
    }
    Spacer(Modifier.height(16.dp))
}

/** Every ingredient in the game and where it comes from, so a recipe can be guessed. Tap one for its recipes. */
@Composable
private fun IngredientTab(g: Game) {
    var info by remember { mutableStateOf<Food?>(null) }
    val lv = Meta.level(g)
    for ((title, kind) in listOf("Dari Kebun" to FoodKind.CROP, "Dari Supermarket" to FoodKind.GROCERY, "Bahan Olahan" to FoodKind.PREP)) {
        PixelText(title, size = 15, color = Pal.yellow)
        Spacer(Modifier.height(4.dp))
        val items = if (kind == FoodKind.PREP) listOf(Food.NASI) + Food.entries.filter { it.kind == kind } + Food.IKAN
        else Food.entries.filter { it.kind == kind }
        for (rowItems in items.chunked(4)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (f in rowItems) {
                    val need = openLevel(f)
                    Column(
                        Modifier
                            .weight(1f)
                            .pixelPanel(if (lv >= need) Pal.panel else Color(0xFFE4DCEB))
                            .clickable { Sound.play(Sfx.TAP); info = f }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        FoodIcon(f, 28.dp)
                        PixelText(f.label, size = 11, center = true)
                        PixelText(
                            if (lv >= need) "x${g.pantry[f] ?: 0}" else "Lv $need",
                            size = 11, color = Color(0xFF7A6A8A), center = true,
                        )
                    }
                }
                repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
    PixelText("Ketuk bahan: lihat resepnya.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
    info?.let { f ->
        val uses = Recipe.entries.filter { f in it.needs }
        val crop = Crop.entries.firstOrNull { it.food == f }
        val lines = mutableListOf(
            when {
                f == Food.IKAN -> "Dapat dari Mancing."
                f.kind == FoodKind.PREP || f == Food.NASI -> "Masak dulu di Dapur."
                f.kind != FoodKind.CROP -> "Beli di Supermarket."
                else -> crop?.season?.let { "Tanam di Kebun saat ${it.label}." } ?: "Tanam di Kebun."
            }
        )
        if (uses.isEmpty()) {
            lines.add("Belum dipakai di resep.")
        } else {
            lines.add("Dipakai di ${uses.size} resep:")
            for (r in uses) {
                lines.add(
                    when {
                        r in g.recipes -> "- ${r.dish.label}"
                        r.secret -> "- ??? (rahasia)"
                        else -> "- ???"
                    }
                )
            }
        }
        InfoDialog(f.label, lines) { info = null }
    }
}

/** The player level at which an ingredient can first be grown or bought. */
private fun openLevel(f: Food): Int =
    if (f.kind == FoodKind.CROP) Crop.entries.firstOrNull { it.food == f }?.level ?: 1
    else if (f.kind == FoodKind.GROCERY) f.level else 1

@Composable
private fun CookTab(g: Game, cooking: Boolean, onCook: (Recipe) -> Unit) {
    PixelText("Kulkas ${Engine.fridgeUsed(g)}/${Engine.fridgeCap(g)}", size = 12, color = Pal.mint)
    if (g.exploring != null) PixelText("${g.name} sedang pergi.", size = 12, color = Pal.yellow)
    Spacer(Modifier.height(4.dp))
    val known = Recipe.entries.filter { it in g.recipes }
    for (r in known) {
        val d = r.dish
        val ok = Engine.hasIngredients(g, r.needs)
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
                PixelText(if (r.secret) "${d.label} *" else d.label, size = 15)
                if (d.kind == FoodKind.PREP || d == Food.NASI) PixelText("Bahan olahan", size = 11, color = Color(0xFFB0703C))
                PixelText(
                    r.needs.entries.joinToString(", ") { (f, n) -> "$n ${f.label} (${g.pantry[f] ?: 0})" },
                    size = 11, color = Color(0xFF7A6A8A),
                )
                PixelText(
                    "${Engine.clock(Engine.cookMillis(g, r.needs.values.sum()) / 1000)}" + if (have > 0) " · stok $have" else "",
                    size = 11, color = Color(0xFF3E9A52),
                )
            }
            PixelButton("Masak", Pal.orange, enabled = ok && !cooking && g.exploring == null) { onCook(r) }
        }
    }
    Spacer(Modifier.height(6.dp))
    PixelText(
        if (Meta.open(g, Feature.RACIK)) "Resep lain? Coba di Racik!" else Meta.lockedText(Feature.RACIK),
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
    PixelText("Ketuk bahan di panci untuk keluarkan.", size = 11, color = Pal.grey)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PixelButton("Masak!", Pal.orange, Modifier.weight(1f), enabled = pot.isNotEmpty() && !cooking && g.exploring == null) { onCook() }
        PixelButton("Kosongkan", Pal.grey, Modifier.weight(1f), enabled = pot.isNotEmpty() && !cooking) {
            Sound.play(Sfx.TAP)
            pot.clear()
        }
    }
    if (cooking) PixelText("Tunggu panci kosong dulu.", size = 12, color = Pal.yellow)
    Spacer(Modifier.height(10.dp))
    PixelText("Bahan di kulkas", size = 15, color = Pal.yellow)
    Spacer(Modifier.height(4.dp))
    val items = Food.entries.filter { it.ingredient && (g.pantry[it] ?: 0) > 0 }
    if (items.isEmpty()) {
        PixelText("Kosong. Panen atau belanja dulu.", size = 13, color = Color.White)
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
    PixelText("Petunjuk ada di tab Menu.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}

/** The fridge: everything the pet owns to eat or cook with. It has a limit; it can be made bigger. */
@Composable
private fun FridgeTab(g: Game, onChange: () -> Unit) {
    val used = Engine.fridgeUsed(g)
    val cap = Engine.fridgeCap(g)
    Row(verticalAlignment = Alignment.CenterVertically) {
        PixelText("Kulkas $used/$cap", size = 15, color = if (used >= cap) Pal.pink else Pal.yellow, modifier = Modifier.weight(1f))
        val price = Engine.fridgeUpgradePrice(g)
        if (price > 0) {
            PixelButton("Perbesar\n$price koin", Pal.mint, enabled = g.coins >= price, textSize = 12) {
                Sound.play(if (Engine.upgradeFridge(g)) Sfx.BUY else Sfx.WRONG)
                onChange()
            }
        }
    }
    ProgressBar(used / cap.toFloat(), if (used >= cap) Pal.pink else Pal.blue)
    if (used >= cap) PixelText("Penuh! Makan, jual, atau buang.", size = 12, color = Pal.pink)
    Spacer(Modifier.height(6.dp))
    val items = Food.entries.filter { (g.pantry[it] ?: 0) > 0 }
    if (items.isEmpty()) PixelText("Kulkas kosong.", size = 13, color = Color.White)
    for (f in items) {
        val n = g.pantry[f] ?: 0
        Row(
            Modifier.fillMaxWidth().padding(vertical = 2.dp).pixelPanel().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FoodIcon(f, 28.dp, Modifier.padding(end = 6.dp))
            Column(Modifier.weight(1f)) {
                PixelText(f.label, size = 14)
                PixelText("x$n" + if (f.edible) "" else " · bahan", size = 11, color = Color(0xFF7A6A8A))
            }
            if (f.edible) {
                PixelButton("Makan", Pal.green, textSize = 12, padH = 4.dp) {
                    Engine.advance(g)
                    Sound.play(if (Engine.feed(g, f)) Sfx.EAT else Sfx.WRONG)
                    onChange()
                }
                Spacer(Modifier.width(4.dp))
            }
            PixelButton("Buang", Pal.grey, textSize = 12, padH = 4.dp) {
                Sound.play(if (Engine.discard(g, f)) Sfx.TAP else Sfx.WRONG)
                onChange()
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun MenuBook(g: Game) {
    val found = Recipe.entries.count { it in g.recipes }
    PixelText("Buku Menu: $found/${Recipe.entries.size}", size = 15, color = Pal.yellow)
    ProgressBar(found / Recipe.entries.size.toFloat(), Pal.yellow)
    Spacer(Modifier.height(6.dp))
    for (secret in listOf(false, true)) {
        if (secret) {
            Spacer(Modifier.height(8.dp))
            PixelText("RESEP RAHASIA", size = 16, color = Pal.pink)
        }
        for (r in Recipe.entries.filter { it.secret == secret }) RecipeRow(g, r)
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun RecipeRow(g: Game, r: Recipe) {
    val known = r in g.recipes
    val d = r.dish
    var fact by remember { mutableStateOf(false) }
    if (fact) InfoDialog(d.label, listOf(Facts.of(d))) { fact = false }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .pixelPanel(
                when {
                    known && r.secret -> Color(0xFFFFE0EC)
                    known -> Color(0xFFFFF0B3)
                    else -> Color(0xFFCFC6DA)
                }
            )
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (known) FoodIcon(d, 32.dp, Modifier.padding(end = 6.dp))
        else Canvas(Modifier.clipToBounds().padding(end = 6.dp).size(32.dp)) {
            val (art, _) = Sprites.hi(d)
            val w = art.maxOf { it.length }
            val n = maxOf(8, w, art.size).toFloat()
            val px = size.width / n
            drawSilhouette(art, Color(0xFF7A6A8A), (n - w) / 2f * px, (n - art.size) / 2f * px, px)
        }
        Column(Modifier.weight(1f)) {
            if (known) {
                PixelText(d.label, size = 15)
                PixelText(r.needs.entries.joinToString(" + ") { (f, n) -> "$n ${f.label}" }, size = 11, color = Color(0xFF7A6A8A))
                PixelText("Kenyang +${d.hunger}  Senang +${d.happy}  Jual ${d.sell}", size = 11, color = Color(0xFF3E9A52))
            } else {
                PixelText(if (r.secret) "??? (rahasia)" else "???", size = 15)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for ((f, n) in r.needs) {
                        FoodIcon(f, 20.dp)
                        PixelText("${n}x ", size = 11, color = Color(0xFF5A4A6A))
                    }
                }
                PixelText(r.needs.entries.joinToString(" + ") { (f, n) -> "$n ${f.label}" }, size = 11, color = Color(0xFF5A4A6A))
                PixelText("Racik bahan ini untuk membukanya.", size = 11, color = Color(0xFF7A6A8A))
            }
        }
        if (known) PixelButton("Info", Pal.mint, textSize = 12, padH = 4.dp) { Sound.play(Sfx.TAP); fact = true }
    }
}

// ---------- drawing ----------

/**
 * The kitchen: tiled wall, window, the fridge, counter with a stove, and the kitchen decorations in [placed].
 * [fill] (0..1) shows how full the fridge is on its little gauge.
 */
fun DrawScope.drawKitchen(placed: Set<Decor>, now: Long, px: Float, fill: Float = 0f) {
    val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
    val night = Engine.isNight(hour)
    // wall tiles, all the way down to the floor (nothing behind the room may show through)
    drawRect(Color(0xFFFFF6E0), Offset.Zero, Size(KIT_W * px, 30 * px))
    for (y in 0 until 30 step 4) for (x in 0 until 64 step 4) {
        drawRect(Color(0xFFE9DFC9), Offset(x * px, y * px), Size(px * 0.4f, 4 * px))
        drawRect(Color(0xFFE9DFC9), Offset(x * px, y * px), Size(4 * px, px * 0.4f))
    }
    drawRect(Color(0xFFC9B48E), Offset(0f, 28.8f * px), Size(KIT_W * px, 1.2f * px))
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

    // the fridge on the left (always there; the big one is taller and mint)
    val big = Decor.KULKAS in placed
    val ft = if (big) 6f else 9f
    drawRect(Pal.outline, Offset(0.5f * px, ft * px), Size(10 * px, (30 - ft) * px))
    drawRect(if (big) Color(0xFFBFEFE3) else Color(0xFFDDEFF7), Offset(1 * px, (ft + 0.5f) * px), Size(9 * px, (29 - ft) * px))
    drawRect(Color.White.copy(alpha = 0.5f), Offset(1.4f * px, (ft + 1) * px), Size(px * 0.6f, (27 - ft) * px))
    drawRect(Pal.outline, Offset(1 * px, 16 * px), Size(9 * px, px * 0.5f))
    drawRect(Color(0xFF9A8FA8), Offset(8 * px, (ft + 2.5f) * px), Size(px * 0.8f, 3 * px))
    drawRect(Color(0xFF9A8FA8), Offset(8 * px, 18 * px), Size(px * 0.8f, 4 * px))
    drawRect(Color(0xFFFF8FA3), Offset(3 * px, (ft + 1.5f) * px), Size(1.5f * px, 1.5f * px))
    drawRect(Color(0xFFFFD23F), Offset(5 * px, (ft + 3.5f) * px), Size(1.5f * px, 1.5f * px))
    // gauge: how full the fridge is
    drawRect(Pal.outline, Offset(2.5f * px, 24.5f * px), Size(4 * px, 3 * px))
    drawRect(Color(0xFF3A3150), Offset(3 * px, 25 * px), Size(3 * px, 2 * px))
    val fc = if (fill >= 1f) Color(0xFFE84A5F) else if (fill > 0.75f) Color(0xFFF7A34B) else Color(0xFF6BCB77)
    drawRect(fc, Offset(3 * px, 25 * px), Size(3 * px * fill.coerceIn(0f, 1f), 2 * px))

    // counter with a stove in the middle
    val left = 11f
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

    drawThemeKitchen2(placed, px, now)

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

/** The pot on the stove. While cooking ([t] in 0..1) flames rise and a spoon stirs; [ready] = done, waiting to be taken. */
fun DrawScope.drawStovePot(now: Long, px: Float, contents: List<Food>, t: Float, ready: Boolean = false) {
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
        val (art, pal) = Sprites.hi(f)
        val bob = (sin(now / 380.0 + k * 1.3) * 0.6).toFloat()
        drawSprite(art, pal, (x0 + 0.5f + k * 3.6f) * px, (6.5f + bob) * px, px * 0.6f * 6f / art.maxOf { it.length })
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
    if (ready) {
        // done: steam, a soft glow and a bouncing "SIAP!" tag over the pot
        for (k in 0 until 3) {
            val rise = ((now / 90 + k * 8) % 24) / 24f
            drawRect(Color(0x99FFFFFF), Offset((x0 + 3 + k * 4) * px, (11 - rise * 7) * px), Size(px * 0.8f, px * 1.4f))
        }
        drawRect(Color(0x33FFE27A), Offset((x0 - 2) * px, 9 * px), Size(19 * px, 10 * px))
        val bob = (kotlin.math.abs(sin(now / 200.0)) * 1.2).toFloat()
        val cell = px * 0.45f
        val text = "SIAP!"
        val tw = PixelFont.lineWidth(text.length, cell)
        val cx = (x0 + 7.5f) * px
        drawRect(Pal.outline, Offset(cx - tw / 2 - cell * 2, (2.5f - bob) * px - cell * 2), Size(tw + cell * 4, cell * 12))
        drawRect(Pal.yellow, Offset(cx - tw / 2 - cell, (2.5f - bob) * px - cell), Size(tw + cell * 2, cell * 10))
        drawPixelText(text, cx - tw / 2, (2.5f - bob) * px, cell, Pal.ink)
    }
}

/** The finished dish jumps out of the pot; a new recipe gets a sparkly burst. */
private fun DrawScope.drawDishPop(dish: Food, isNew: Boolean, sinceDone: Long, px: Float, cx: Float = 31.5f) {
    if (sinceDone < 0) return
    val t = (sinceDone / 500f).coerceAtMost(1f)
    val y = 12f - 8f * (1 - (1 - t) * (1 - t))
    val (art, pal) = Sprites.hi(dish)
    val cell = px * 7f / maxOf(7, art.maxOf { it.length })   // about 7 scene pixels wide, finer pixels
    val w = art.maxOf { it.length } * cell / px
    if (isNew) {
        for (k in 0 until 8) {
            val a = k * Math.PI / 4 + sinceDone / 400.0
            val r = 5f + 2f * sin(sinceDone / 150.0 + k).toFloat()
            drawRect(
                if (k % 2 == 0) Pal.yellow else Color.White,
                Offset((cx + cos(a).toFloat() * r) * px, (y + 2 + sin(a).toFloat() * r) * px),
                Size(px * 0.8f, px * 0.8f),
            )
        }
    }
    drawSprite(art, pal, (cx - w / 2f) * px, y * px, cell)
    if (isNew) {
        val cell = px * 0.4f
        val text = "BARU!"
        val tw = PixelFont.lineWidth(text.length, cell)
        drawRect(Pal.outline, Offset((cx + 0.5f) * px - tw / 2 - cell * 2, (y - 5) * px - cell), Size(tw + cell * 4, cell * 10))
        drawRect(Pal.yellow, Offset((cx + 0.5f) * px - tw / 2 - cell, (y - 5) * px), Size(tw + cell * 2, cell * 8))
        drawPixelText(text, (cx + 0.5f) * px - tw / 2, (y - 5) * px + cell, cell, Pal.ink)
    } else {
        drawHeart((cx + 6.5f) * px, (y - 3) * px, px * 0.8f)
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
    val (art, pal) = Sprites.hi(f)
    val w = art.maxOf { it.length }
    val cell = px * 6f / maxOf(6, w, art.size)
    drawSprite(art, pal, left + 5 * px - w * cell / 2, top + float + 4 * px - art.size * cell / 2, cell)
}

/** Ingredients and dishes that can be fed as they are. */
fun feedable(g: Game): List<Food> = Food.entries.filter {
    it.edible && (it.kind == FoodKind.FEED || (g.pantry[it] ?: 0) > 0)
}
