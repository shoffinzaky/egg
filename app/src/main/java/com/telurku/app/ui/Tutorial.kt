package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** One page of the "Cara main" guide: a small picture, a title and a few short lines. */
private class GuidePage(val title: String, val lines: List<String>, val pic: List<String>, val pal: Map<Char, Color>)

private val INK = mapOf('o' to Pal.outline)

/** The guide shown on the first start, and again from Settings > Cara Main. Short on purpose. */
private val GUIDE = listOf(
    GuidePage(
        "Selamat datang!",
        listOf("Telurmu sebentar lagi menetas.", "Rawat pet-mu setiap hari."),
        listOf(
            "...oooo...",
            "..oyyyyo..",
            ".oywyyyyo.",
            ".oywyyyyo.",
            "oyyyyyyyyo",
            "oyypyyyyyo",
            "oyyyyypyyo",
            "oyyyyyyyyo",
            ".oyyyyyyo.",
            "..oooooo..",
        ),
        INK + mapOf('y' to Color(0xFFFFF1D6), 'w' to Color.White, 'p' to Pal.pink),
    ),
    GuidePage(
        "Rumah",
        listOf(
            "Kamar: main dan tidur.",
            "Dapur: makan dan masak.",
            "Mandi: mandi dan obat.",
            "Geser layar untuk pindah ruangan.",
        ),
        listOf(
            "....oo....",
            "...orro...",
            "..orrrro..",
            ".orrrrrro.",
            "oooooooooo",
            ".owwwwwwo.",
            ".owbbwddo.",
            ".owbbwddo.",
            ".owwwwddo.",
            ".oooooooo.",
        ),
        INK + mapOf('r' to Pal.pink, 'w' to Color(0xFFFFF6E0), 'b' to Pal.blue, 'd' to Color(0xFFC98B5B)),
    ),
    GuidePage(
        "Jaga status",
        listOf(
            "Kenyang, Senang, Energi, Bersih, Sehat.",
            "Jangan biarkan habis, nanti pet kabur!",
            "Tanda merah = ada yang perlu dicek.",
        ),
        listOf(
            "..........",
            ".oo....oo.",
            "orro..orro",
            "orrrooorro",
            "orwrrrrrro",
            ".orrrrrro.",
            "..orrrro..",
            "...orro...",
            "....oo....",
            "..........",
        ),
        INK + mapOf('r' to Pal.pink, 'w' to Color.White),
    ),
    GuidePage(
        "Halaman dan Kota",
        listOf(
            "Halaman: tanam sayur, cek surat.",
            "Kota: belanja, jual, jalan-jalan.",
        ),
        listOf(
            "..........",
            "...gg.....",
            "..gggg.gg.",
            "...gggggg.",
            "....gg....",
            ".....g....",
            ".....g....",
            "dddddddddd",
            "dkdddkdddk",
            "dddddddddd",
        ),
        mapOf('g' to Pal.green, 'd' to Color(0xFFC98B5B), 'k' to Color(0xFF8A5A3B)),
    ),
    GuidePage(
        "Tugas dan Level",
        listOf(
            "Selesaikan tugas: dapat koin dan XP.",
            "Naik level: fitur baru terbuka.",
        ),
        listOf(
            "...oooo...",
            "..oyyyyo..",
            ".oyywyyyo.",
            "oyyywyyyyo",
            "oyyywyyyyo",
            "oyyywyyyyo",
            "oyyywyyyyo",
            ".oyyyyyyo.",
            "..oyyyyo..",
            "...oooo...",
        ),
        INK + mapOf('y' to Pal.yellow, 'w' to Color(0xFFFFF6B0)),
    ),
    GuidePage(
        "Siap main!",
        listOf(
            "Ketuk pet: cita-cita & buku harian.",
            "Cara Main ada lagi di Pengaturan.",
        ),
        listOf(
            "..........",
            "....yy....",
            "....yy....",
            ".yyyyyyyy.",
            "..yyyyyy..",
            "...yyyy...",
            "..yy..yy..",
            ".yy....yy.",
            "..........",
            "..........",
        ),
        mapOf('y' to Pal.yellow),
    ),
)

/**
 * "Cara main": a short guide, one page at a time. [onClose] runs when it is finished or skipped.
 * On the first start it cannot be closed by tapping outside, only with Lewati / Mulai.
 */
@Composable
fun TutorialDialog(firstTime: Boolean, onClose: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val p = GUIDE[page]
    val last = page == GUIDE.size - 1
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(dismissOnClickOutside = !firstTime),
    ) {
        Column(
            Modifier.fillMaxWidth().pixelPanel().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Canvas(Modifier.clipToBounds().size(64.dp)) {
                val px = size.width / 10f
                drawSprite(p.pic, p.pal, 0f, 0f, px)
            }
            Spacer(Modifier.height(8.dp))
            PixelText(p.title, size = 18, color = Pal.ink, center = true)
            Spacer(Modifier.height(8.dp))
            Column(Modifier.fillMaxWidth()) {
                for (l in p.lines) {
                    PixelText("- $l", size = 14, color = Pal.ink)
                    Spacer(Modifier.height(4.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            // page dots
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in GUIDE.indices) {
                    Box(Modifier.size(8.dp).background(if (i == page) Pal.pink else Pal.grey))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (page == 0) {
                    PixelButton("Lewati", Pal.grey, Modifier.weight(1f)) { Sound.play(Sfx.TAP); onClose() }
                } else {
                    PixelButton("Kembali", Pal.grey, Modifier.weight(1f)) { Sound.play(Sfx.TAP); page-- }
                }
                PixelButton(if (last) "Mulai!" else "Lanjut", Pal.mint, Modifier.weight(1f)) {
                    Sound.play(Sfx.TAP)
                    if (last) onClose() else page++
                }
            }
        }
    }
}
