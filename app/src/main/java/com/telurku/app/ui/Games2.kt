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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Game
import kotlin.random.Random

private const val W = 64
private const val H = 48
private const val GUESS_ROUNDS = 5

/** Mini-game: guess whether the pet will turn left or right. */
@Composable
fun GuessGame(g: Game, onDone: (Int, Int) -> Unit) {
    var round by remember { mutableIntStateOf(1) }
    var correct by remember { mutableIntStateOf(0) }
    var facing by remember { mutableIntStateOf(0) }       // -1 left, 0 front, 1 right
    var result by remember { mutableStateOf<Boolean?>(null) }
    var now by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            now = withFrameMillis { it }
        }
    }

    fun guess(dir: Int) {
        if (result != null) return
        facing = if (Random.nextBoolean()) 1 else -1
        result = facing == dir
        if (facing == dir) correct++
        Sound.play(if (facing == dir) Sfx.COIN else Sfx.WRONG)
    }

    fun next() {
        if (round >= GUESS_ROUNDS) {
            onDone(correct, GUESS_ROUNDS)
        } else {
            round++
            facing = 0
            result = null
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Tebak Arah", size = 20, color = Pal.yellow)
            PixelText("Ronde $round/$GUESS_ROUNDS", size = 16, color = Color.White)
        }
        PixelText("Benar: $correct", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(W / H.toFloat())
                .pixelBorder()
        ) {
            Canvas(Modifier.clipToBounds().fillMaxSize()) {
                @Suppress("UNUSED_VARIABLE") val t = now
                val px = size.width / W
                drawRect(Color(0xFFFFE9C7), Offset.Zero, size)
                drawRect(Color(0xFFC98B5B), Offset(0f, 38 * px), Size(size.width, 10 * px))
                val shift = facing * 8
                val bob = if (result == null && (now / 300) % 2 == 0L) 1 else 0
                drawPet(g, (24 + shift) * px, (23 + bob) * px, px, eyesClosed = false, flip = facing < 0)
                when (result) {
                    true -> drawHeart((29.5f + shift) * px, 16 * px, px)
                    false -> drawSilhouette(QUESTION, Pal.blue, (30 + shift) * px, 15 * px, px)
                    null -> drawSilhouette(QUESTION, Pal.ink, 30.5f * px, 15 * px, px)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val res = result
        if (res == null) {
            PixelText("${g.name} akan menoleh ke mana?", size = 15, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelButton("< Kiri", Pal.blue, Modifier.weight(1f)) { guess(-1) }
                PixelButton("Kanan >", Pal.pink, Modifier.weight(1f)) { guess(1) }
            }
        } else {
            PixelText(if (res) "Benar!" else "Yah, salah...", size = 18, color = if (res) Pal.mint else Pal.pink)
            Spacer(Modifier.height(8.dp))
            PixelButton(if (round >= GUESS_ROUNDS) "Selesai" else "Lanjut", Pal.mint, Modifier.fillMaxWidth()) { next() }
        }
    }
}

private val QUESTION = listOf("ooo", "..o", ".oo", "...", ".o.")

private class Rock(var x: Float, val w: Int, var passed: Boolean = false)

/** Mini-game: tap to jump over rocks rolling along the beach. */
@Composable
fun JumpGame(g: Game, onDone: (Int) -> Unit) {
    val rocks = remember { ArrayList<Rock>() }
    var petY by remember { mutableFloatStateOf(0f) }      // height above ground, art px
    var vy by remember { mutableFloatStateOf(0f) }
    var jumped by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }
    var frame by remember { mutableLongStateOf(0L) }
    val groundY = 38f
    val petX = 8f

    LaunchedEffect(Unit) {
        var last = withFrameMillis { it }
        var spawn = 1.0f
        var speed = 34f
        while (!over) {
            val nowMs = withFrameMillis { it }
            val dt = ((nowMs - last) / 1000f).coerceAtMost(0.05f)
            last = nowMs
            speed = (speed + dt * 1.4f).coerceAtMost(75f)
            if (petY > 0f || vy > 0f) {
                vy -= 230f * dt
                petY = (petY + vy * dt).coerceAtLeast(0f)
                if (petY == 0f) vy = 0f
            }
            spawn -= dt
            if (spawn <= 0f) {
                rocks.add(Rock(W.toFloat(), if (Random.nextInt(4) == 0) 6 else 4))
                // gap in art pixels, wide enough to land and jump again at any speed
                val gap = Random.nextInt(30, 60) + speed * 0.35f
                spawn = gap / speed
            }
            val iter = rocks.iterator()
            while (iter.hasNext()) {
                val r = iter.next()
                r.x -= speed * dt
                val overlapX = r.x < petX + 13 && r.x + r.w > petX + 3
                if (overlapX && petY < 4f) {
                    over = true
                    Sound.play(Sfx.WRONG)
                }
                if (!r.passed && r.x + r.w < petX + 3) {
                    r.passed = true
                    jumped++
                }
                if (r.x < -8) iter.remove()
            }
            frame = nowMs
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Lompat Batu", size = 20, color = Pal.yellow)
            PixelText("Batu: $jumped", size = 18, color = Color.White)
        }
        PixelText("Rekor: ${g.bestJump}", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(W / H.toFloat())
                .pixelBorder()
        ) {
            Canvas(
                Modifier.clipToBounds()
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures {
                            if (!over && petY == 0f) {
                                vy = 72f
                                Sound.play(Sfx.JUMP)
                            }
                        }
                    }
            ) {
                @Suppress("UNUSED_VARIABLE") val f = frame
                val px = size.width / W
                drawRect(Color(0xFF8FD3FF), Offset.Zero, size)
                drawRect(Color(0xFF7FC8F8), Offset(0f, 30 * px), Size(size.width, 8 * px))
                drawRect(Color(0xFFFFE9A8), Offset(0f, groundY * px), Size(size.width, 10 * px))
                for (r in rocks) {
                    drawRect(Pal.outline, Offset(r.x * px, (groundY - 4) * px), Size(r.w * px, 4 * px))
                    drawRect(Color(0xFF9A8FA8), Offset((r.x + 1) * px, (groundY - 3) * px), Size((r.w - 2) * px, 3 * px))
                }
                drawPet(g, petX * px, (groundY - 16 + 1 - petY) * px, px, eyesClosed = over)
            }
            if (over) {
                Column(
                    Modifier.align(Alignment.Center).pixelPanel().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelText("Aduh, tersandung!", size = 18, color = Pal.ink)
                    PixelText("$jumped batu dilompati", size = 15, color = Pal.ink)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Selesai", Pal.mint) { onDone(jumped) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (!over) {
            PixelText("Ketuk layar untuk melompat.", size = 13, color = Pal.grey)
            Spacer(Modifier.height(8.dp))
            PixelButton("Berhenti", Pal.pink) { onDone(jumped) }
        }
    }
}
