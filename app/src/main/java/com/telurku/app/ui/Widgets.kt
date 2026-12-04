package com.telurku.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
        lineHeight = (size + 5).sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        textAlign = if (center) TextAlign.Center else null,
    )
}

/** Chunky 2-step border that reads as pixel art. */
fun Modifier.pixelBorder(color: Color = Pal.outline): Modifier =
    this.border(4.dp, color).padding(4.dp)

fun Modifier.pixelPanel(bg: Color = Pal.panel): Modifier =
    this.border(4.dp, Pal.outline).background(bg).padding(2.dp)

@Composable
fun PixelButton(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .border(4.dp, Pal.outline)
            .background(color)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        PixelText(label, size = 15, color = Pal.ink, center = true)
    }
}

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
                Box(Modifier.weight(1f).height(10.dp).background(c))
            }
        }
    }
}
