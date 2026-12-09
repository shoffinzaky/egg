package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Decor
import com.telurku.app.game.DecorSlot
import com.telurku.app.game.Engine
import com.telurku.app.game.Game
import com.telurku.app.game.Stage
import kotlin.math.hypot
import kotlin.math.sin

internal const val BATH_W = 64f
internal const val BATH_H = 40f
private const val SOAP_GOAL = 26
private const val PET_X = 24f
private const val PET_TOP = 12f

private enum class BathStep(val hint: String) {
    IDLE("Tekan Mulai Mandi."),
    SOAP("1. Sabuni: usap-usap badannya sampai penuh busa."),
    RINSE("2. Bilas: geser pancuran ke kiri-kanan sampai busanya hilang."),
    DRY("3. Keringkan: gosok pakai handuk."),
    DONE("Bersih dan wangi!"),
}

/** The bathroom: soap the pet with your finger, rinse with the shower, rub dry with a towel. */
@Composable
fun BathPanel(g: Game, now: Long, onChange: () -> Unit) {
    var step by remember { mutableStateOf(BathStep.IDLE) }
    val bubbles = remember { mutableStateListOf<Offset>() }
    var rinsed by remember { mutableIntStateOf(0) }
    var dried by remember { mutableFloatStateOf(0f) }
    var pointer by remember { mutableStateOf<Offset?>(null) }
    var lastTouch by remember { mutableLongStateOf(0L) }
    var doneAt by remember { mutableLongStateOf(0L) }
    var lastSound by remember { mutableLongStateOf(0L) }
    val canBathe = g.stage != Stage.TELUR && g.exploring == null && !g.runaway && !g.retired && !g.asleep

    fun splash() {
        val t = System.currentTimeMillis()
        if (t - lastSound > 450) { Sound.play(Sfx.TAP); lastSound = t }
    }

    fun touch(p: Offset, moved: Float) {
        pointer = p
        lastTouch = System.currentTimeMillis()
        val onPet = p.x in PET_X - 3..PET_X + 19 && p.y in PET_TOP - 2..PET_TOP + 18
        when (step) {
            BathStep.SOAP -> if (onPet) {
                val last = bubbles.lastOrNull()
                if (last == null || hypot(last.x - p.x, last.y - p.y) > 1.6f) {
                    bubbles.add(p)
                    splash()
                    if (bubbles.size >= SOAP_GOAL) {
                        step = BathStep.RINSE
                        Sound.play(Sfx.BATH)
                    }
                }
            }
            BathStep.RINSE -> {
                val before = bubbles.size
                bubbles.removeAll { kotlin.math.abs(it.x - p.x) < 3f }
                if (bubbles.size < before) { rinsed += before - bubbles.size; splash() }
                if (bubbles.isEmpty()) {
                    step = BathStep.DRY
                    Sound.play(Sfx.BATH)
                }
            }
            BathStep.DRY -> if (onPet) {
                dried += moved / 120f
                splash()
                if (dried >= 1f) {
                    Engine.advance(g)
                    if (Engine.bathe(g)) {
                        step = BathStep.DONE
                        doneAt = System.currentTimeMillis()
                        Sound.play(Sfx.ACHIEVE)
                    } else {
                        step = BathStep.IDLE
                        Sound.play(Sfx.WRONG)
                    }
                    onChange()
                }
            }
            else -> Unit
        }
    }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        PixelText("Kamar Mandi", size = 16, color = Color.White, modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(6.dp))
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(
            Modifier.clipToBounds()
                .fillMaxWidth()
                .aspectRatio(BATH_W / BATH_H)
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val px = size.width / BATH_W
                        touch(Offset(pos.x / px, pos.y / px), 6f)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { pos ->
                            val px = size.width / BATH_W
                            touch(Offset(pos.x / px, pos.y / px), 0f)
                        },
                        onDragEnd = { pointer = null },
                    ) { change, drag ->
                        change.consume()
                        val px = size.width / BATH_W
                        touch(Offset(change.position.x / px, change.position.y / px), hypot(drag.x, drag.y) / px)
                    }
                }
        ) {
            val px = size.width / BATH_W
            drawBathRoom(g.placedDecor, now, px)
            if (canBathe || step == BathStep.DONE) {
                drawBathPet(g, now, px, step, bubbles, dried, doneAt)
            }
            drawTubFront(px, now, step)
            val p = if (now - lastTouch < 600) pointer else null
            drawTool(step, p, now, px)
            if (!canBathe && step != BathStep.DONE) {
                val text = when {
                    g.stage == Stage.TELUR -> "telur belum perlu mandi"
                    g.exploring != null -> "${g.name} sedang jalan-jalan"
                    g.asleep -> "${g.name} sedang tidur"
                    else -> "tidak ada yang mandi"
                }
                val cell = px * 0.4f
                val w = PixelFont.lineWidth(text.length, cell)
                drawRect(Pal.outline, Offset((size.width - w) / 2 - cell * 3, 14 * px), Size(w + cell * 6, cell * 14))
                drawRect(Pal.panel, Offset((size.width - w) / 2 - cell * 2, 14 * px + cell), Size(w + cell * 4, cell * 12))
                drawPixelText(text, (size.width - w) / 2, 14 * px + cell * 3, cell, Pal.ink)
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Box(Modifier.fillMaxWidth().pixelPanel().padding(6.dp)) {
        PixelText(
            when (step) {
                BathStep.IDLE -> if (g.sick) "${g.name} sakit! Beri obat dulu." else "Bersih: ${g.clean.toInt()}%. " + if (g.clean < 60) "Sudah waktunya mandi!" else "Masih cukup bersih."
                BathStep.SOAP -> step.hint + " (${(bubbles.size * 100 / SOAP_GOAL).coerceAtMost(100)}%)"
                BathStep.RINSE -> step.hint
                BathStep.DRY -> step.hint + " (${(dried * 100).toInt().coerceAtMost(100)}%)"
                BathStep.DONE -> g.message
            },
            size = 13,
        )
    }
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        when (step) {
            BathStep.IDLE, BathStep.DONE -> PixelButton("Mulai Mandi", Pal.blue, Modifier.weight(1f), enabled = canBathe) {
                Engine.advance(g)
                if (Engine.canBathe(g)) {
                    bubbles.clear(); rinsed = 0; dried = 0f
                    step = BathStep.SOAP
                    Sound.play(Sfx.TAP)
                } else Sound.play(Sfx.WRONG)
                onChange()
            }
            else -> PixelButton("Berhenti", Pal.grey, Modifier.weight(1f)) {
                bubbles.clear()
                step = BathStep.IDLE
            }
        }
        // the medicine box lives in the bathroom cabinet
        if (g.sick && (step == BathStep.IDLE || step == BathStep.DONE)) {
            PixelButton("Obat", Pal.green, Modifier.weight(1f), badge = true) {
                Engine.advance(g)
                Sound.play(if (Engine.medicine(g)) Sfx.MEDICINE else Sfx.WRONG)
                onChange()
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

/** The bathroom background: themed when a theme bathroom is placed, with its hanging decoration on top. */
internal fun DrawScope.drawBathRoom(placed: Set<Decor>, now: Long, px: Float) {
    val theme = themeIn(placed, DecorSlot.MANDI)
    if (theme != null) {
        drawThemedBathroom(theme, now, px)
        drawThemeTopper(theme, BATH_W, px, now)
    } else drawPlainBathroom(now, px)
}

/** The empty bathroom with the tub, for the decoration shop. */
internal fun DrawScope.drawBathPreview(placed: Set<Decor>, now: Long, px: Float) {
    drawBathRoom(placed, now, px)
    drawTubFront(px, now, BathStep.IDLE)
}

private fun DrawScope.drawPlainBathroom(now: Long, px: Float) {
    // tiled wall
    drawRect(Color(0xFFCFEFF5), Offset.Zero, Size(BATH_W * px, 30 * px))
    for (y in 0 until 30 step 5) for (x in 0 until 64 step 5) {
        drawRect(Color(0xFFB4E1EA), Offset(x * px, y * px), Size(px * 0.4f, 5 * px))
        drawRect(Color(0xFFB4E1EA), Offset(x * px, y * px), Size(5 * px, px * 0.4f))
    }
    drawRect(Color(0xFF7FC8D8), Offset(0f, 18 * px), Size(BATH_W * px, 1.2f * px))
    // floor
    drawRect(Color(0xFFE9E2F2), Offset(0f, 30 * px), Size(BATH_W * px, 10 * px))
    for (x in 0 until 64 step 8) for (y in 30 until 40 step 4) {
        if ((x / 8 + y / 4) % 2 == 0) drawRect(Color(0xFFD6CDE3), Offset(x * px, y * px), Size(8 * px, 4 * px))
    }
    // mirror
    drawRect(Pal.outline, Offset(3 * px, 3 * px), Size(10 * px, 12 * px))
    drawRect(Color(0xFFE6F7FF), Offset(3.6f * px, 3.6f * px), Size(8.8f * px, 10.8f * px))
    drawRect(Color.White, Offset(5 * px, 5 * px), Size(px, 4 * px))
    drawRect(Color.White, Offset(7 * px, 5 * px), Size(px * 0.6f, 2 * px))
    // towel rack
    drawRect(Color(0xFF9A8FA8), Offset(52 * px, 6 * px), Size(10 * px, px * 0.8f))
    drawRect(Color(0xFFFF8FA3), Offset(53 * px, 6.8f * px), Size(4 * px, 8 * px))
    drawRect(Color(0xFFFFB6C9), Offset(53 * px, 12 * px), Size(4 * px, px))
    drawRect(Color(0xFF7FC8F8), Offset(57.5f * px, 6.8f * px), Size(3.5f * px, 6 * px))
    // shower head and pipe above the tub
    drawRect(Color(0xFF9A8FA8), Offset(32 * px, 0f), Size(px, 4 * px))
    drawRect(Pal.outline, Offset(29 * px, 3.5f * px), Size(7 * px, 2 * px))
    drawRect(Color(0xFFC9C2D3), Offset(29.5f * px, 3.8f * px), Size(6 * px, 1.2f * px))
    // a plant in the corner
    val sway = (sin(now / 800.0) * 0.3).toFloat()
    drawRect(Color(0xFF3E9A52), Offset((2 + sway) * px, 25 * px), Size(5 * px, 3 * px))
    drawRect(Color(0xFF6BCB77), Offset((3 + sway) * px, 23 * px), Size(3 * px, 2 * px))
    drawRect(Pal.outline, Offset(2 * px, 28 * px), Size(5 * px, 4 * px))
    drawRect(Color(0xFFFFFFFF), Offset(2.5f * px, 28.5f * px), Size(4 * px, 3 * px))
    // tub back rim
    drawRect(Pal.outline, Offset(14 * px, 24 * px), Size(36 * px, 1.5f * px))
}

private fun DrawScope.drawBathPet(
    g: Game,
    now: Long,
    px: Float,
    step: BathStep,
    bubbles: List<Offset>,
    dried: Float,
    doneAt: Long,
) {
    val wiggle = when (step) {
        BathStep.SOAP, BathStep.DRY -> (sin(now / 120.0) * 0.4).toFloat()
        else -> (sin(now / 500.0) * 0.3).toFloat()
    }
    val happy = step == BathStep.DONE && now - doneAt < 2500
    val hop = if (happy) (kotlin.math.abs(sin(now / 150.0)) * 2).toFloat() else 0f
    drawPet(g, (PET_X + wiggle) * px, (PET_TOP - hop) * px, px, eyesClosed = step == BathStep.SOAP || (now % 3600) < 160)
    // dirt spots when dirty (before soaping)
    if (step == BathStep.IDLE && g.clean < 60) {
        listOf(4f to 9f, 10f to 11f, 7f to 13f, 12f to 7f).take(if (g.clean < 30) 4 else 2).forEach { (dx, dy) ->
            drawRect(Color(0x998B5E3C), Offset((PET_X + dx) * px, (PET_TOP + dy) * px), Size(1.4f * px, px))
        }
    }
    // foam
    for ((k, b) in bubbles.withIndex()) {
        val r = 1.1f + (k % 3) * 0.35f + (sin(now / 300.0 + k) * 0.15).toFloat()
        drawRect(Color(0xFFFFFFFF), Offset((b.x - r) * px, (b.y - r) * px), Size(2 * r * px, 2 * r * px))
        drawRect(Color(0xFFD6F0FF), Offset((b.x + r * 0.2f) * px, (b.y + r * 0.2f) * px), Size(r * 0.7f * px, r * 0.7f * px))
    }
    // floating soap bubbles drifting up while soapy
    if (step == BathStep.SOAP || step == BathStep.RINSE) {
        for (k in 0 until minOf(bubbles.size / 4, 6)) {
            val t = ((now / 30 + k * 37) % 100) / 100f
            val bx = PET_X + 2 + k * 2.5f + (sin(now / 250.0 + k) * 1.2).toFloat()
            val by = PET_TOP + 8 - t * 14
            drawRect(Color(0x88FFFFFF), Offset(bx * px, by * px), Size(px * 1.2f, px * 1.2f))
            drawRect(Color(0xCCFFFFFF), Offset(bx * px, by * px), Size(px * 0.4f, px * 0.4f))
        }
    }
    // wet drips while drying
    if (step == BathStep.DRY) {
        val n = ((1 - dried) * 6).toInt()
        for (k in 0 until n) {
            val t = ((now / 40 + k * 23) % 60) / 60f
            drawRect(Color(0xFF7FC8F8), Offset((PET_X + 2 + k * 2.4f) * px, (PET_TOP + 6 + t * 10) * px), Size(px * 0.5f, px))
        }
    }
    if (happy) {
        for (k in 0 until 6) {
            val a = k * Math.PI / 3 + now / 300.0
            val r = 11f
            drawRect(
                if (k % 2 == 0) Pal.yellow else Color.White,
                Offset((PET_X + 8 + kotlin.math.cos(a).toFloat() * r) * px, (PET_TOP + 7 + sin(a).toFloat() * r * 0.6f) * px),
                Size(px, px),
            )
        }
        drawHeart((PET_X + 6) * px, (PET_TOP - 7) * px, px)
    }
}

private fun DrawScope.drawTubFront(px: Float, now: Long, step: BathStep) {
    // water surface
    val wave = (sin(now / 300.0) * 0.4).toFloat()
    drawRect(Color(0xCC7FC8F8), Offset(15 * px, (25.5f + wave) * px), Size(34 * px, 2 * px))
    // tub body
    drawRect(Pal.outline, Offset(13 * px, 26 * px), Size(38 * px, 9 * px))
    drawRect(Color.White, Offset(13.6f * px, 26.6f * px), Size(36.8f * px, 7.8f * px))
    drawRect(Color(0xFFE4DCEB), Offset(13.6f * px, 32.5f * px), Size(36.8f * px, 1.9f * px))
    // feet
    drawRect(Pal.outline, Offset(16 * px, 35 * px), Size(3 * px, 2 * px))
    drawRect(Pal.outline, Offset(45 * px, 35 * px), Size(3 * px, 2 * px))
    // rubber duck bobbing
    val bob = (sin(now / 400.0) * 0.5).toFloat()
    val dx = 42f
    drawRect(Color(0xFFFFD23F), Offset(dx * px, (23.5f + bob) * px), Size(4 * px, 2.5f * px))
    drawRect(Color(0xFFFFD23F), Offset((dx + 2) * px, (22 + bob) * px), Size(2 * px, 2 * px))
    drawRect(Color(0xFFF7A34B), Offset((dx + 4) * px, (22.8f + bob) * px), Size(px, px * 0.7f))
    drawRect(Pal.outline, Offset((dx + 3) * px, (22.5f + bob) * px), Size(px * 0.5f, px * 0.5f))
    if (step == BathStep.SOAP) {
        // a bar of soap on the rim
        drawRect(Pal.outline, Offset(16 * px, 24.5f * px), Size(4 * px, 2 * px))
        drawRect(Color(0xFFFFB6C9), Offset(16.4f * px, 24.8f * px), Size(3.2f * px, 1.4f * px))
    }
}

/** What the finger holds: soap, shower water, or the towel. */
private fun DrawScope.drawTool(step: BathStep, p: Offset?, now: Long, px: Float) {
    when (step) {
        BathStep.RINSE -> {
            val x = p?.x ?: 32f
            // water stream from the head towards the finger
            val head = 32.5f
            for (k in 0 until 14) {
                val t = ((now / 25 + k * 7) % 40) / 40f
                val y = 5.5f + t * 22
                val sx = head + (x - head) * t + (k % 3 - 1) * 0.8f
                drawRect(Color(0xFF9FD8FF), Offset(sx * px, y * px), Size(px * 0.5f, px * 1.3f))
            }
            if (p != null) {
                drawRect(Color(0x667FC8F8), Offset((x - 3) * px, 25 * px), Size(6 * px, px * 0.6f))
            }
        }
        BathStep.SOAP -> if (p != null) {
            drawRect(Pal.outline, Offset((p.x - 2) * px, (p.y - 1.5f) * px), Size(4 * px, 3 * px))
            drawRect(Color(0xFFFFB6C9), Offset((p.x - 1.5f) * px, (p.y - 1f) * px), Size(3 * px, 2 * px))
            drawRect(Color.White, Offset((p.x - 1f) * px, (p.y - 0.8f) * px), Size(px, px * 0.5f))
        }
        BathStep.DRY -> if (p != null) {
            val wob = (sin(now / 60.0) * 0.6).toFloat()
            drawRect(Pal.outline, Offset((p.x - 4 + wob) * px, (p.y - 2.5f) * px), Size(8 * px, 5 * px))
            drawRect(Color(0xFFFF8FA3), Offset((p.x - 3.5f + wob) * px, (p.y - 2f) * px), Size(7 * px, 4 * px))
            drawRect(Color(0xFFFFB6C9), Offset((p.x - 3.5f + wob) * px, (p.y + 0.5f) * px), Size(7 * px, px))
        }
        else -> Unit
    }
}
