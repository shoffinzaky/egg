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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Food
import com.telurku.app.game.Game
import com.telurku.app.game.Recipe
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private const val FW = 64f
private const val FH = 48f
private const val FISH_LIVES = 3

private enum class FishPhase { WAIT, BITE, REEL, CAUGHT, ESCAPED }

private val FISH = listOf(
    "..oo....",
    ".obbo.o.",
    "obwbbobo",
    "obbbbbbo",
    ".obbo.o.",
    "..oo....",
)

/**
 * Mancing: wait for the float to dip, tap to hook, then tap again when the moving marker is
 * in the green zone. The gold middle gives a rare fish. Three escapes end the game.
 */
@Composable
fun FishGame(g: Game, onDone: (fish: Int, rare: Int) -> Unit) {
    var phase by remember { mutableStateOf(FishPhase.WAIT) }
    var timer by remember { mutableFloatStateOf(1.5f) }
    var marker by remember { mutableFloatStateOf(0f) }
    var dir by remember { mutableFloatStateOf(1f) }
    var zone by remember { mutableFloatStateOf(0.5f) }
    var fish by remember { mutableIntStateOf(0) }
    var rare by remember { mutableIntStateOf(0) }
    var lastRare by remember { mutableStateOf(false) }
    var lives by remember { mutableIntStateOf(FISH_LIVES) }
    var frame by remember { mutableLongStateOf(0L) }
    fun zoneWidth() = (0.28f - fish * 0.012f).coerceAtLeast(0.12f)

    LaunchedEffect(Unit) {
        var last = withFrameMillis { it }
        while (lives > 0) {
            val now = withFrameMillis { it }
            val dt = ((now - last) / 1000f).coerceAtMost(0.1f)
            last = now
            timer -= dt
            when (phase) {
                FishPhase.WAIT -> if (timer <= 0f) {
                    phase = FishPhase.BITE
                    timer = (0.9f - fish * 0.02f).coerceAtLeast(0.45f)
                    Sound.play(Sfx.TAP)
                }
                FishPhase.BITE -> if (timer <= 0f) {
                    phase = FishPhase.ESCAPED
                    lives--
                    timer = 0.9f
                    Sound.play(Sfx.WRONG)
                }
                FishPhase.REEL -> {
                    val speed = 0.9f + fish * 0.06f
                    marker += dir * speed * dt
                    if (marker > 1f) { marker = 1f; dir = -1f }
                    if (marker < 0f) { marker = 0f; dir = 1f }
                }
                FishPhase.CAUGHT, FishPhase.ESCAPED -> if (timer <= 0f) {
                    phase = FishPhase.WAIT
                    timer = Random.nextFloat() * 2f + 1f
                }
            }
            frame = now
        }
    }

    fun tap() {
        when (phase) {
            FishPhase.WAIT -> Unit
            FishPhase.BITE -> {
                phase = FishPhase.REEL
                marker = 0f
                dir = 1f
                zone = Random.nextFloat() * (1f - zoneWidth()) + zoneWidth() / 2
            }
            FishPhase.REEL -> {
                val d = abs(marker - zone)
                if (d <= zoneWidth() / 2) {
                    fish++
                    lastRare = d <= 0.035f
                    if (lastRare) rare++
                    phase = FishPhase.CAUGHT
                    Sound.play(if (lastRare) Sfx.ACHIEVE else Sfx.CATCH)
                } else {
                    lives--
                    phase = FishPhase.ESCAPED
                    Sound.play(Sfx.WRONG)
                }
                timer = 1.0f
            }
            else -> Unit
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Mancing", size = 20, color = Pal.yellow)
            PixelText("Nyawa $lives", size = 16, color = Color.White)
        }
        PixelText("Ikan: $fish  Langka: $rare  Rekor: ${g.bestFish}", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().pixelBorder()) {
            Canvas(
                Modifier.clipToBounds()
                    .fillMaxWidth()
                    .aspectRatio(FW / FH)
                    .pointerInput(Unit) { detectTapGestures { if (lives > 0) tap() } }
            ) {
                @Suppress("UNUSED_VARIABLE") val f = frame
                val px = size.width / FW
                val t = System.currentTimeMillis()
                // sky, far hills, trees
                drawRect(Color(0xFFA8DCF5), Offset.Zero, Size(size.width, 18 * px))
                drawRect(Color(0xFFCDEBFA), Offset(0f, 12 * px), Size(size.width, 6 * px))
                drawRect(Color(0xFF8FC7A0), Offset(0f, 14 * px), Size(size.width, 4 * px))
                for (k in 0 until 6) {
                    val tx = k * 11f + 2
                    drawRect(Color(0xFF3E8A5A), Offset(tx * px, (10 + k % 2) * px), Size(6 * px, 6 * px))
                    drawRect(Color(0xFF6B4A2E), Offset((tx + 2.5f) * px, 16 * px), Size(px, 2 * px))
                }
                // pond
                drawRect(Color(0xFF3F8FC9), Offset(0f, 18 * px), Size(size.width, 30 * px))
                for (k in 0 until 10) {
                    val wx = ((k * 13 + t / 120) % 70).toFloat() - 4
                    val wy = 21f + (k * 7 % 22)
                    drawRect(Color(0x667FC8F8), Offset(wx * px, wy * px), Size(4 * px, px * 0.5f))
                }
                // dock and the pet
                drawRect(Color(0xFF8B5E3C), Offset(0f, 22 * px), Size(16 * px, 3 * px))
                drawRect(Color(0xFF6B4226), Offset(3 * px, 25 * px), Size(px, 8 * px))
                drawRect(Color(0xFF6B4226), Offset(12 * px, 25 * px), Size(px, 8 * px))
                drawPet(g, 1 * px, 9.5f * px, px * 0.8f, eyesClosed = false)
                // rod and line
                val bobX = 40f
                val dip = when (phase) {
                    FishPhase.BITE -> 1.5f + sin(t / 40.0).toFloat() * 0.8f
                    FishPhase.REEL -> 1f
                    else -> sin(t / 400.0).toFloat() * 0.4f
                }
                val bobY = 26f + dip
                for (k in 0..10) drawRect(Color(0xFF8B5E3C), Offset((12 + k * 1.2f) * px, (14 - k * 0.6f) * px), Size(px * 0.8f, px * 0.8f))
                val tipX = 24f
                val tipY = 8f
                for (k in 0..20) {
                    val u = k / 20f
                    drawRect(Color(0xCCFFFFFF), Offset((tipX + (bobX - tipX) * u) * px, (tipY + (bobY - tipY) * u + sin(u * 3.14).toFloat() * 2) * px), Size(px * 0.3f, px * 0.3f))
                }
                drawRect(Color(0xFFE84A5F), Offset((bobX - 0.8f) * px, (bobY - 1.5f) * px), Size(1.6f * px, 1.5f * px))
                drawRect(Color.White, Offset((bobX - 0.8f) * px, bobY * px), Size(1.6f * px, px))
                if (phase == FishPhase.BITE) {
                    drawPixelText("!", (bobX + 2) * px, (bobY - 8) * px, px * 0.8f, Pal.yellow, Pal.outline)
                    drawRect(Color(0x88FFFFFF), Offset((bobX - 3) * px, (bobY + 1) * px), Size(6 * px, px * 0.5f))
                }
                if (phase == FishPhase.CAUGHT) {
                    val up = (1f - timer).coerceIn(0f, 1f)
                    val pal = mapOf('o' to Pal.outline, 'b' to if (lastRare) Color(0xFFFFD23F) else Color(0xFFF7A34B), 'w' to Color.White)
                    drawSprite(FISH, pal, (bobX - 4) * px, (bobY - 4 - up * 10) * px, px)
                    if (lastRare) drawPixelText("LANGKA!", (bobX - 10) * px, (bobY - 20) * px, px * 0.5f, Pal.yellow, Pal.outline)
                }
                if (phase == FishPhase.ESCAPED) {
                    for (k in 0 until 4) drawRect(Color(0xCCFFFFFF), Offset((bobX - 3 + k * 2) * px, (bobY - 1 - k % 2) * px), Size(px * 0.7f, px * 0.7f))
                }
                // reel bar
                if (phase == FishPhase.REEL) {
                    val bx = 6f
                    val bw = 52f
                    val by = 40f
                    drawRect(Pal.outline, Offset((bx - 0.6f) * px, (by - 0.6f) * px), Size((bw + 1.2f) * px, 4.2f * px))
                    drawRect(Color(0xFF3A3150), Offset(bx * px, by * px), Size(bw * px, 3 * px))
                    drawRect(Pal.green, Offset((bx + (zone - zoneWidth() / 2) * bw) * px, by * px), Size(zoneWidth() * bw * px, 3 * px))
                    drawRect(Pal.yellow, Offset((bx + (zone - 0.035f) * bw) * px, by * px), Size(0.07f * bw * px, 3 * px))
                    drawRect(Color.White, Offset((bx + marker * bw - 0.5f) * px, (by - 1) * px), Size(px, 5 * px))
                }
                drawLives(lives, FISH_LIVES, px)
            }
            if (lives <= 0) {
                Column(
                    Modifier.align(Alignment.Center).pixelPanel().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelText("Selesai!", size = 20)
                    PixelText("$fish ikan, $rare langka", size = 15)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Pulang", Pal.mint) { onDone(fish, rare) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (lives > 0) {
            PixelText(
                when (phase) {
                    FishPhase.WAIT -> "Tunggu pelampungnya bergerak..."
                    FishPhase.BITE -> "Sekarang! Ketuk!"
                    FishPhase.REEL -> "Ketuk saat garis putih di hijau. Emas = langka."
                    FishPhase.CAUGHT -> "Dapat!"
                    FishPhase.ESCAPED -> "Ikannya lepas..."
                },
                size = 14, color = Pal.grey,
            )
            Spacer(Modifier.height(8.dp))
            PixelButton("Berhenti", Pal.pink) { onDone(fish, rare) }
        }
    }
}

// ---------- Masak Kilat ----------

private const val RUSH_LIVES = 3

/**
 * Masak Kilat: a customer orders one of your known dishes. Tap its ingredients before their
 * patience runs out. A wrong ingredient spills the plate.
 */
@Composable
fun RushGame(g: Game, onDone: (served: Int, tips: Int) -> Unit) {
    val known = remember { Recipe.entries.filter { it in g.recipes }.ifEmpty { Recipe.entries.filter { it.starter } } }
    val palette = remember { known.flatMap { it.needs.keys }.distinct() }
    var order by remember { mutableStateOf(known.random()) }
    val plate = remember { mutableStateListOf<Food>() }
    var patience by remember { mutableFloatStateOf(1f) }
    var served by remember { mutableIntStateOf(0) }
    var tips by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(RUSH_LIVES) }
    var happyUntil by remember { mutableLongStateOf(0L) }
    var sadUntil by remember { mutableLongStateOf(0L) }
    var frame by remember { mutableLongStateOf(0L) }

    fun nextCustomer() {
        order = known.random()
        plate.clear()
        patience = 1f
    }

    LaunchedEffect(Unit) {
        var last = withFrameMillis { it }
        while (lives > 0) {
            val now = withFrameMillis { it }
            val dt = ((now - last) / 1000f).coerceAtMost(0.1f)
            last = now
            val seconds = (10f - served * 0.35f).coerceAtLeast(4f)
            patience -= dt / seconds
            if (patience <= 0f) {
                lives--
                sadUntil = System.currentTimeMillis() + 900
                Sound.play(Sfx.WRONG)
                nextCustomer()
            }
            frame = now
        }
    }

    fun add(f: Food) {
        if (lives <= 0) return
        val need = order.needs[f] ?: 0
        val have = plate.count { it == f }
        if (have >= need) {
            plate.clear()
            patience -= 0.15f
            Sound.play(Sfx.WRONG)
            return
        }
        plate.add(f)
        Sound.play(Sfx.TAP)
        if (order.needs.all { (food, n) -> plate.count { it == food } == n }) {
            served++
            val tip = (patience * 4).toInt()
            tips += tip
            happyUntil = System.currentTimeMillis() + 900
            Sound.play(Sfx.COIN)
            nextCustomer()
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Masak Kilat", size = 20, color = Pal.yellow)
            PixelText("Nyawa $lives", size = 16, color = Color.White)
        }
        PixelText("Dilayani: $served  Tip: $tips  Rekor: ${g.bestRush}", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().pixelBorder()) {
            Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 36f)) {
                @Suppress("UNUSED_VARIABLE") val f = frame
                val px = size.width / 64f
                val t = System.currentTimeMillis()
                // diner wall and counter
                drawRect(Color(0xFFFFE9C7), Offset.Zero, Size(size.width, 24 * px))
                for (x in 0 until 64 step 8) drawRect(Color(0xFFFFDDB0), Offset(x * px, 0f), Size(4 * px, 24 * px))
                drawRect(Color(0xFFE84A5F), Offset(0f, 0f), Size(size.width, 2 * px))
                // customer
                val bob = (sin(t / 300.0) * 0.5).toFloat()
                val cx = 8f
                val shirt = listOf(Color(0xFF7FC8F8), Color(0xFFFF8FA3), Color(0xFF6BCB77), Color(0xFF9B7BFF))[served % 4]
                drawRect(Pal.outline, Offset(cx * px, (8 + bob) * px), Size(10 * px, 9 * px))
                drawRect(Color(0xFFFFE2B8), Offset((cx + 0.6f) * px, (8.6f + bob) * px), Size(8.8f * px, 7.8f * px))
                drawRect(Color(0xFF8B5E3C), Offset(cx * px, (7 + bob) * px), Size(10 * px, 2.5f * px))
                drawRect(Pal.outline, Offset((cx + 2.5f) * px, (11.5f + bob) * px), Size(px, px))
                drawRect(Pal.outline, Offset((cx + 6.5f) * px, (11.5f + bob) * px), Size(px, px))
                val mood = when {
                    t < happyUntil -> 1
                    t < sadUntil || patience < 0.3f -> -1
                    else -> 0
                }
                if (mood >= 0) drawRect(Pal.outline, Offset((cx + 3.5f) * px, (14 + bob) * px), Size(3 * px, px * 0.6f))
                if (mood > 0) drawHeart((cx + 11) * px, (5 + bob) * px, px)
                if (mood < 0) drawRect(Color(0xFF7FC8F8), Offset((cx + 8.5f) * px, (12 + bob) * px), Size(px * 0.7f, 2 * px))
                drawRect(Pal.outline, Offset((cx - 1) * px, 17 * px), Size(12 * px, 7 * px))
                drawRect(shirt, Offset((cx - 0.4f) * px, 17.6f * px), Size(10.8f * px, 6.4f * px))
                // speech bubble with the dish
                drawRect(Pal.outline, Offset(22 * px, 2 * px), Size(16 * px, 12 * px))
                drawRect(Color.White, Offset(22.6f * px, 2.6f * px), Size(14.8f * px, 10.8f * px))
                drawRect(Color.White, Offset(21 * px, 10 * px), Size(2 * px, 2 * px))
                val (art, pal) = Sprites.food(order.dish)
                val w = art.maxOf { it.length }
                drawSprite(art, pal, (30 - w * 0.65f) * px, (8 - art.size * 0.65f) * px, px * 1.3f)
                // patience bar
                drawRect(Pal.outline, Offset(42 * px, 4 * px), Size(18 * px, 3 * px))
                drawRect(if (patience < 0.3f) Pal.pink else Pal.green, Offset(42.5f * px, 4.5f * px), Size(17 * px * patience.coerceIn(0f, 1f), 2 * px))
                // counter and plate
                drawRect(Color(0xFFB0703C), Offset(0f, 24 * px), Size(size.width, 12 * px))
                drawRect(Color(0xFFD9935A), Offset(0f, 24 * px), Size(size.width, px))
                drawRect(Pal.outline, Offset(26 * px, 27 * px), Size(26 * px, 6 * px))
                drawRect(Color.White, Offset(26.6f * px, 27.6f * px), Size(24.8f * px, 4.8f * px))
                plate.forEachIndexed { k, food ->
                    val (a2, p2) = Sprites.food(food)
                    drawSprite(a2, p2, (27.5f + k * 6) * px, (29.8f - a2.size * 0.6f) * px, px * 0.6f)
                }
                drawLives(lives, RUSH_LIVES, px)
            }
            if (lives <= 0) {
                Column(
                    Modifier.align(Alignment.Center).pixelPanel().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelText("Tutup warung!", size = 20)
                    PixelText("$served pelanggan, tip $tips", size = 15)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Selesai", Pal.mint) { onDone(served, tips) }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        PixelText(
            "${order.dish.label}: " + order.needs.entries.joinToString(" + ") { (f, n) -> "$n ${f.label}" },
            size = 14, color = Color.White,
        )
        Spacer(Modifier.height(6.dp))
        for (rowItems in palette.chunked(4)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (f in rowItems) {
                    Column(
                        Modifier
                            .weight(1f)
                            .pixelPanel()
                            .clickable(enabled = lives > 0) { add(f) }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        FoodIcon(f, 30.dp)
                        PixelText(f.label, size = 11, center = true)
                    }
                }
                repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (lives > 0) PixelButton("Berhenti", Pal.pink) { onDone(served, tips) }
        PixelText("Resep baru dari Dapur ikut muncul di sini.", size = 12, color = Pal.grey)
    }
}
