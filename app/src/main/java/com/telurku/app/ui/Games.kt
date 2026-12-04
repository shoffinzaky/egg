package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Game
import kotlin.random.Random

private const val FIELD_W = 64
private const val FIELD_H = 80
private const val CATCH_SECONDS = 30f

private class Fruit(var x: Float, var y: Float, val speed: Float, val kind: Int)

private val FRUIT_COLORS = listOf(Color(0xFFE84A5F), Color(0xFFF7A34B), Color(0xFF9B7BFF))

/** Mini-game: slide the pet left and right to catch falling fruit for 30 seconds. */
@Composable
fun CatchGame(g: Game, onDone: (Int) -> Unit) {
    var petX by remember { mutableFloatStateOf(24f) }
    val fruits = remember { ArrayList<Fruit>() }
    var caught by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableFloatStateOf(CATCH_SECONDS) }
    var frame by remember { mutableLongStateOf(0L) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var last = withFrameMillis { it }
        var spawn = 0f
        while (timeLeft > 0f) {
            val nowMs = withFrameMillis { it }
            val dt = ((nowMs - last) / 1000f).coerceAtMost(0.1f)
            last = nowMs
            timeLeft -= dt
            val elapsed = CATCH_SECONDS - timeLeft
            spawn -= dt
            if (spawn <= 0f) {
                fruits.add(Fruit(Random.nextInt(1, FIELD_W - 6).toFloat(), -6f, 16f + elapsed * 0.9f, Random.nextInt(3)))
                spawn = (0.9f - elapsed * 0.015f).coerceAtLeast(0.4f)
            }
            val petTop = (FIELD_H - 16 + 3).toFloat()
            val iter = fruits.iterator()
            while (iter.hasNext()) {
                val f = iter.next()
                f.y += f.speed * dt
                val hit = f.y + 5 >= petTop && f.y < FIELD_H - 4 && f.x + 5 > petX + 2 && f.x < petX + 14
                if (hit) {
                    caught++
                    Sound.play(Sfx.CATCH)
                    iter.remove()
                } else if (f.y > FIELD_H) {
                    iter.remove()
                }
            }
            frame = nowMs
        }
        timeLeft = 0f
        finished = true
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Tangkap Buah", size = 20, color = Pal.yellow)
            PixelText("${timeLeft.toInt()} dtk", size = 20, color = Color.White)
        }
        PixelText("Buah: $caught   Rekor: ${g.bestCatch}", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(FIELD_W / FIELD_H.toFloat())
                .pixelBorder()
        ) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, drag ->
                            val px = size.width / FIELD_W.toFloat()
                            petX = (petX + drag / px).coerceIn(0f, (FIELD_W - 16).toFloat())
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val px = size.width / FIELD_W.toFloat()
                            petX = (pos.x / px - 8f).coerceIn(0f, (FIELD_W - 16).toFloat())
                        }
                    }
            ) {
                @Suppress("UNUSED_VARIABLE") val f = frame
                val px = size.width / FIELD_W
                drawRect(Color(0xFF8FD3FF), Offset.Zero, size)
                drawRect(Color(0xFFFFFFFF), Offset(6 * px, 8 * px), Size(10 * px, 3 * px))
                drawRect(Color(0xFFFFFFFF), Offset(40 * px, 18 * px), Size(12 * px, 3 * px))
                drawRect(Color(0xFF6BCB77), Offset(0f, (FIELD_H - 4) * px), Size(size.width, 4 * px))
                for (fr in fruits) {
                    val pal = mapOf('r' to FRUIT_COLORS[fr.kind], 'g' to Color(0xFF3E9A52), 'w' to Color.White)
                    drawSprite(Sprites.FRUIT, pal, fr.x * px, fr.y * px, px)
                }
                drawPet(g, petX * px, (FIELD_H - 16 - 3) * px, px, eyesClosed = false)
            }
            if (finished) {
                Column(
                    Modifier.align(Alignment.Center).pixelPanel().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelText("Waktu habis!", size = 20, color = Pal.ink)
                    PixelText("${g.name} menangkap $caught buah", size = 15, color = Pal.ink)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Selesai", Pal.mint) { onDone(caught) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (!finished) {
            PixelText("Geser atau ketuk layar untuk menggerakkan ${g.name}.", size = 13, color = Pal.grey)
            Spacer(Modifier.height(8.dp))
            PixelButton("Berhenti", Pal.pink) { onDone(caught) }
        }
    }
}

private const val TRACK_NEEDED = 6
private const val TRACK_SECONDS = 25f

/** Mini-game: tap the footprints before they fade to find the pet that ran away. */
@Composable
fun TrackGame(g: Game, onFound: () -> Unit, onCancel: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    var found by remember(round) { mutableIntStateOf(0) }
    var timeLeft by remember(round) { mutableFloatStateOf(TRACK_SECONDS) }
    var footX by remember(round) { mutableFloatStateOf(30f) }
    var footY by remember(round) { mutableFloatStateOf(40f) }
    var footAge by remember(round) { mutableFloatStateOf(0f) }
    var state by remember(round) { mutableIntStateOf(0) }  // 0 playing, 1 won, 2 lost

    fun moveFoot() {
        footX = Random.nextInt(4, FIELD_W - 10).toFloat()
        footY = Random.nextInt(6, FIELD_H - 12).toFloat()
        footAge = 0f
    }

    LaunchedEffect(round) {
        moveFoot()
        var last = withFrameMillis { it }
        while (state == 0) {
            val nowMs = withFrameMillis { it }
            val dt = ((nowMs - last) / 1000f).coerceAtMost(0.1f)
            last = nowMs
            timeLeft -= dt
            footAge += dt
            if (footAge > 2.4f) moveFoot()
            if (found >= TRACK_NEEDED) state = 1 else if (timeLeft <= 0f) state = 2
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelText("Cari Jejak", size = 20, color = Pal.yellow)
            PixelText("${timeLeft.coerceAtLeast(0f).toInt()} dtk", size = 20, color = Color.White)
        }
        PixelText("Jejak ditemukan: $found / $TRACK_NEEDED", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(FIELD_W / FIELD_H.toFloat())
                .pixelBorder()
        ) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .pointerInput(round) {
                        detectTapGestures { pos ->
                            if (state != 0) return@detectTapGestures
                            val px = size.width / FIELD_W.toFloat()
                            val ax = pos.x / px
                            val ay = pos.y / px
                            if (ax in (footX - 4)..(footX + 9) && ay in (footY - 4)..(footY + 9)) {
                                found++
                                Sound.play(Sfx.CATCH)
                                moveFoot()
                            }
                        }
                    }
            ) {
                val px = size.width / FIELD_W
                drawRect(Color(0xFFFFE9A8), Offset.Zero, size)
                for (i in 0 until 12) {
                    val gx = (i * 23) % FIELD_W
                    val gy = (i * 37) % FIELD_H
                    drawRect(Color(0xFF9ED67A), Offset(gx * px, gy * px), Size(2 * px, px))
                }
                drawRect(Color(0xFF7FC8F8), Offset(0f, 0f), Size(size.width, 4 * px))
                if (state == 0) {
                    val alpha = (1f - footAge / 2.4f).coerceIn(0.25f, 1f)
                    drawSilhouette(Sprites.FOOT, Color(0xFF8B5E3C).copy(alpha = alpha), footX * px, footY * px, px)
                }
                if (state == 1) {
                    drawPet(g, 24 * px, 30 * px, px, eyesClosed = false)
                    drawHeart(29.5f * px, 23 * px, px)
                }
            }
            if (state == 2) {
                Column(
                    Modifier.align(Alignment.Center).pixelPanel().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelText("Jejaknya hilang...", size = 18, color = Pal.ink)
                    Spacer(Modifier.height(10.dp))
                    PixelButton("Coba lagi", Pal.mint) { round++ }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (state == 1) {
            PixelText("${g.name} ditemukan di balik semak!", size = 16, color = Color.White)
            Spacer(Modifier.height(8.dp))
            PixelButton("Ajak pulang", Pal.mint) { onFound() }
        } else {
            PixelText("Ketuk jejak kaki sebelum hilang.", size = 13, color = Pal.grey)
            Spacer(Modifier.height(8.dp))
            PixelButton("Nanti saja", Pal.pink) { onCancel() }
        }
    }
}
