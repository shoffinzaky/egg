package com.telurku.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.telurku.app.game.Engine
import com.telurku.app.game.Game

private val DIARY_INK = Color(0xFF7A6A8A)

/** The pet's diary: one short page per day of its life, written by the pet. Opens at today. */
@Composable
fun DiaryDialog(g: Game, onClose: () -> Unit) {
    val pages = remember { Engine.diaryPages(g) }
    var i by remember { mutableIntStateOf(pages.size - 1) }
    Dialog(onDismissRequest = onClose) {
        Column(Modifier.fillMaxWidth().heightIn(min = 260.dp).pixelPanel(Color(0xFFFFFBEA)).padding(12.dp)) {
            PixelText("Buku Harian ${g.name}", size = 17)
            Spacer(Modifier.height(8.dp))
            val lines = pages[i].split('\n')
            PixelText(lines.first(), size = 13, color = DIARY_INK)
            Spacer(Modifier.height(4.dp))
            for (l in lines.drop(1)) {
                PixelText(l, size = 14)
                Spacer(Modifier.height(2.dp))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PixelButton("<", Pal.grey, Modifier.weight(1f), enabled = i > 0) { if (i > 0) { Sound.play(Sfx.TAP); i-- } }
                PixelButton(">", Pal.grey, Modifier.weight(1f), enabled = i < pages.size - 1) { if (i < pages.size - 1) { Sound.play(Sfx.TAP); i++ } }
                PixelButton("Tutup", Pal.mint, Modifier.weight(1f)) { onClose() }
            }
        }
    }
}
