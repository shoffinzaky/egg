package com.telurku.app.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Lays out and draws text with the game's own pixel font (see tools/font.py). */
object PixelFont {
    const val ADVANCE = 6        // cells per character (5 wide + 1 gap)
    const val LINE = 10          // cells per line (8 tall + 2 gap)

    fun charsFit(width: Float, cell: Float): Int = ((width + cell) / (ADVANCE * cell)).toInt().coerceAtLeast(1)

    /** Word wrap to at most [maxChars] per line; very long words are cut. */
    fun wrap(text: String, maxChars: Int): List<String> {
        val out = ArrayList<String>()
        for (para in text.split('\n')) {
            var line = StringBuilder()
            for (word0 in para.split(' ')) {
                var word = word0
                while (word.length > maxChars) {
                    if (line.isNotEmpty()) { out.add(line.toString()); line = StringBuilder() }
                    out.add(word.substring(0, maxChars))
                    word = word.substring(maxChars)
                }
                val need = if (line.isEmpty()) word.length else line.length + 1 + word.length
                if (need <= maxChars) {
                    if (line.isNotEmpty()) line.append(' ')
                    line.append(word)
                } else {
                    out.add(line.toString())
                    line = StringBuilder(word)
                }
            }
            out.add(line.toString())
        }
        return out
    }

    fun lineWidth(chars: Int, cell: Float): Float = if (chars <= 0) 0f else (chars * ADVANCE - 1) * cell
    fun height(lines: Int, cell: Float): Float = (lines * LINE - 2) * cell

    fun drawLine(scope: DrawScope, line: String, left: Float, top: Float, cell: Float, color: Color) {
        var x = left
        for (ch in line) {
            val rows = FontData.GLYPHS[ch] ?: FontData.GLYPHS['?']!!
            for (r in rows.indices) {
                val bits = rows[r]
                if (bits == 0) continue
                var c = 0
                while (c < 5) {
                    if (bits and (1 shl (4 - c)) != 0) {
                        var run = 1
                        while (c + run < 5 && bits and (1 shl (4 - c - run)) != 0) run++
                        scope.drawRect(color, Offset(x + c * cell, top + r * cell), Size(run * cell, cell))
                        c += run
                    } else {
                        c++
                    }
                }
            }
            x += ADVANCE * cell
        }
    }
}

/** Draws pixel text inside a Canvas, e.g. a countdown on the scene. Returns its width. */
fun DrawScope.drawPixelText(text: String, left: Float, top: Float, cell: Float, color: Color, shadow: Color? = null): Float {
    if (shadow != null) PixelFont.drawLine(this, text, left + cell, top + cell, cell, shadow)
    PixelFont.drawLine(this, text, left, top, cell, color)
    return PixelFont.lineWidth(text.length, cell)
}

@Composable
fun PixelText(
    text: String,
    size: Int = 15,
    color: Color = Pal.ink,
    modifier: Modifier = Modifier,
    center: Boolean = false,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        lineHeight = (size + 8).sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        textAlign = if (center) TextAlign.Center else null,
        // a drop shadow only for light titles on the dark backdrop; on a light panel it looked like doubled text
        style = if (size >= 20 && color.luminance() > 0.5f) TextStyle(shadow = Shadow(Color(0xFF15101F), Offset(3f, 3f), 0f)) else TextStyle.Default,
    )
}

/** A small round "?" button that opens an explanation. */
@Composable
fun InfoButton(title: String, lines: List<String>, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    PixelButton("?", Pal.blue, modifier) { Sound.play(Sfx.TAP); open = true }
    if (open) InfoDialog(title, lines) { open = false }
}

@Composable
fun InfoDialog(title: String, lines: List<String>, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .pixelPanel()
                .padding(12.dp)
        ) {
            PixelText(title, size = 18, color = Pal.ink)
            Spacer(Modifier.height(8.dp))
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                for (l in lines) {
                    PixelText("- $l", size = 14, color = Pal.ink)
                    Spacer(Modifier.height(6.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            PixelButton("Mengerti", Pal.mint, Modifier.fillMaxWidth()) { onClose() }
        }
    }
}

/** Chunky 2-step border that reads as pixel art. */
fun Modifier.pixelBorder(color: Color = Pal.outline): Modifier =
    this.border(4.dp, color).padding(4.dp)

fun Modifier.pixelPanel(bg: Color = Pal.panel): Modifier =
    this.border(4.dp, Pal.outline)
        .background(bg)
        .drawBehind {
            val o = 4.dp.toPx()
            val s = 3.dp.toPx()
            drawRect(Color(0x22000000), Offset(o, size.height - o - s), Size(size.width - 2 * o, s))
            drawRect(Color(0x33FFFFFF), Offset(o, o), Size(size.width - 2 * o, s))
        }
        .padding(2.dp)

/** Dark backdrop with a faint pixel dot pattern. */
fun Modifier.pixelBackdrop(): Modifier =
    this.background(Pal.bg).drawBehind {
        val step = 24.dp.toPx()
        val dot = 2.dp.toPx()
        var y = step / 2
        var row = 0
        while (y < size.height) {
            var x = if (row % 2 == 0) step / 2 else step
            while (x < size.width) {
                drawRect(Color(0xFF34295A), Offset(x, y), Size(dot, dot))
                x += step
            }
            y += step
            row++
        }
    }

@Composable
fun PixelButton(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textSize: Int = 13,
    badge: Boolean = false,
    padH: Dp = 10.dp,
    locked: Boolean = false,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier
            .defaultMinSize(minWidth = 84.dp, minHeight = 50.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .border(4.dp, Pal.outline)
            .background(color)
            .drawBehind {
                val o = 4.dp.toPx()
                val b = 3.dp.toPx()
                val light = Color(0x66FFFFFF)
                val dark = Color(0x44000000)
                val (top, bottom) = if (pressed) dark to light else light to dark
                drawRect(top, Offset(o, o), Size(size.width - 2 * o, b))
                drawRect(top, Offset(o, o), Size(b, size.height - 2 * o))
                drawRect(bottom, Offset(o, size.height - o - b), Size(size.width - 2 * o, b))
                drawRect(bottom, Offset(size.width - o - b, o), Size(b, size.height - 2 * o))
                if (pressed) drawRect(Color(0x22000000), Offset(o, o), Size(size.width - 2 * o, size.height - 2 * o))
                if (locked) {
                    // small padlock in the top-right corner: this menu opens at a higher level
                    val lp = 1.8f.dp.toPx()
                    drawSprite(LOCK, LOCK_PAL, size.width - o - 1.dp.toPx() - 7 * lp, o + 1.dp.toPx(), lp)
                }
                if (badge) {
                    val d = 9.dp.toPx()
                    drawRect(Pal.outline, Offset(size.width - d - o + 2.dp.toPx(), o - 2.dp.toPx()), Size(d, d))
                    drawRect(Color(0xFFE84A5F), Offset(size.width - d - o + 4.dp.toPx(), o), Size(d - 4.dp.toPx(), d - 4.dp.toPx()))
                }
            }
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) {
                // every button makes a sound: a tap, unless the action already played its own
                val before = Sound.plays
                onClick()
                if (Sound.plays == before) Sound.play(Sfx.TAP)
            }
            .padding(start = padH, end = padH, top = if (pressed) 14.dp else 12.dp, bottom = if (pressed) 10.dp else 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        PixelText(label, size = textSize, color = Pal.ink, center = true)
    }
}

/** A small padlock drawn on locked buttons. */
val LOCK = listOf(
    "..ooo..",
    ".oEEEo.",
    ".oE.Eo.",
    "ooooooo",
    "oyYYYyo",
    "oyyoyyo",
    "oyyoyyo",
    "ooooooo",
)
val LOCK_PAL = mapOf('o' to Pal.outline, 'E' to Color(0xFFC9C2D3), 'y' to Color(0xFFE0A82E), 'Y' to Color(0xFFFFE27A))

/** v22: a shaded 15 x 15 gear (light from the top left). */
private val GEAR = listOf(
    ".....ooooo.....",
    ".....oWWWo.....",
    ".ooo.oWWWo.ooo.",
    ".oWWoWWWWWoGGo.",
    ".oWWWWWWWWGGGo.",
    ".ooWWWoooWGGoo.",
    "ooWWWo...oGGGoo",
    "oWWWWo...oGGDDo",
    "ooWWWo...oGDDoo",
    ".ooWGGoooGDDoo.",
    ".oGGGGGGDDDDDo.",
    ".oGGoGDDDDoDDo.",
    ".ooo.oDDDo.ooo.",
    ".....oDDDo.....",
    ".....ooooo.....",
)

private val BRUSH = listOf(
    "........oo.",
    ".......obbo",
    "......obbo.",
    ".....obbo..",
    "....oEEo...",
    "...oEEo....",
    "..oppo.....",
    ".oppqo.....",
    "oppqo......",
    "oqqo.......",
    ".oo........",
)
private val BRUSH_PAL = mapOf(
    'o' to Pal.outline, 'b' to Color(0xFFB0703C), 'E' to Color(0xFFC9C2D3),
    'p' to Color(0xFFFF8FA3), 'q' to Color(0xFFE84A5F),
)

/** A square button with a small 11x11 pixel icon. */
@Composable
fun PixelIconButton(icon: List<String>, pal: Map<Char, Color>, color: Color = Pal.grey, locked: Boolean = false, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        Modifier
            .size(46.dp)
            .border(4.dp, Pal.outline)
            .background(if (pressed) Color(0xFFB8B0C4) else color)
            .clickable(interactionSource = interaction, indication = null) {
                val before = Sound.plays
                onClick()
                if (Sound.plays == before) Sound.play(Sfx.TAP)
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(26.dp).alpha(if (locked) 0.5f else 1f)) {
            val px = size.width / maxOf(11, icon.maxOf { it.length })
            drawSprite(icon, pal, 0f, if (pressed) px * 0.5f else 0f, px)
        }
        if (locked) {
            Canvas(Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 5.dp).size(11.dp, 12.dp)) {
                drawSprite(LOCK, LOCK_PAL, 0f, 0f, size.width / 7f)
            }
        }
    }
}

private val GEAR_PAL = mapOf(
    'o' to Pal.outline, 'W' to Color(0xFFF4F1F8), 'G' to Color(0xFFC9C2D3), 'D' to Color(0xFF9A8FA8),
)

/** Opens the settings. */
@Composable
fun GearButton(onClick: () -> Unit) =
    PixelIconButton(GEAR, GEAR_PAL, onClick = onClick)

/** Opens the decorations of the room you are in. */
@Composable
fun BrushButton(locked: Boolean, onClick: () -> Unit) =
    PixelIconButton(BRUSH, BRUSH_PAL, color = Color(0xFFFFE9C7), locked = locked, onClick = onClick)

/** A stat as a row of 10 blocks. */
@Composable
fun StatBar(label: String, value: Double, color: Color) {
    val filled = ((value + 9.99) / 10).toInt().coerceIn(0, 10)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PixelText(label, size = 13, color = Color.White, modifier = Modifier.width(92.dp))
        Row(
            Modifier.weight(1f).border(3.dp, Pal.outline).background(Color(0xFF1A1428)).padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            for (i in 0 until 10) {
                val c = when {
                    i >= filled -> Color(0xFF3A3150)
                    value < 25 -> Pal.pink
                    else -> color
                }
                Box(
                    Modifier.weight(1f).height(10.dp).background(c).drawBehind {
                        if (i < filled) drawRect(Color(0x55FFFFFF), Offset.Zero, Size(size.width, 3.dp.toPx()))
                    }
                )
            }
        }
    }
}


/** The cream notice in the middle of the screen: shows the latest news for a moment, then fades away. */
object Toast {
    var text by mutableStateOf("")
        private set
    var seq by mutableIntStateOf(0)
        private set

    fun show(t: String) {
        if (t.isBlank()) return
        text = t
        seq++
    }
}

@Composable
fun ToastHost(modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    val seq = Toast.seq
    LaunchedEffect(seq) {
        if (seq == 0) return@LaunchedEffect
        visible = true
        kotlinx.coroutines.delay(2400L + Toast.text.length * 30L)
        visible = false
    }
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.85f),
        exit = androidx.compose.animation.fadeOut(),
    ) {
        Box(Modifier.padding(horizontal = 28.dp).pixelPanel().padding(horizontal = 10.dp, vertical = 8.dp)) {
            PixelText(Toast.text, size = 14, color = Pal.ink, center = true)
        }
    }
}

/** A small round gold coin, used instead of the word "koin". */
@Composable
fun CoinIcon(size: Dp = 16.dp) {
    androidx.compose.foundation.Canvas(Modifier.size(size)) {
        val p = this.size.width / 8f
        val rows = listOf("..oooo..", ".oyyyyo.", "oyywyyyo", "oywyyddo", "oyyyyddo", "oyyyddyo", ".oyddyo.", "..oooo..")
        val pal = mapOf('o' to Color(0xFF8A5A10), 'y' to Color(0xFFFFD23F), 'w' to Color(0xFFFFF6C0), 'd' to Color(0xFFE0A82A))
        drawSprite(rows, pal, 0f, 0f, p)
    }
}

/** Coins with the coin picture: "[o] 120". */
@Composable
fun CoinText(n: Int, size: Int = 15, color: Color = Pal.yellow) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CoinIcon((size + 3).dp)
        Spacer(Modifier.width(4.dp))
        PixelText("$n", size = size, color = color)
    }
}
