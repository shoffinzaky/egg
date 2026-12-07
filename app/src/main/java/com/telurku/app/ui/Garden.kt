package com.telurku.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Achievement
import com.telurku.app.game.Crop
import com.telurku.app.game.Engine
import com.telurku.app.game.Food
import com.telurku.app.game.Game
import com.telurku.app.game.Weather
import kotlinx.coroutines.delay

internal object CropArt {
    val SEED = listOf(
        "........",
        "........",
        "........",
        "........",
        "........",
        "........",
        "..d..d..",
        "...d....",
    )
    val SPROUT = listOf(
        "........",
        "........",
        "........",
        "...gg...",
        "..g.g...",
        "....g...",
        "....g...",
        "....g...",
    )
    val WORTEL = listOf(
        "..g.g...",
        "...gg.g.",
        "..ggg...",
        "..oooo..",
        "..okko..",
        "..okko..",
        "...oko..",
        "....o...",
    )
    val JAGUNG = listOf(
        "...gg...",
        "..oyyo..",
        "..oyyo..",
        ".goyyog.",
        ".goyyog.",
        "..gyyg..",
        "...gg...",
        "...gg...",
    )
    val STROBERI = listOf(
        "........",
        "..g.g...",
        "..ggg...",
        ".orrro..",
        ".rrwrr..",
        ".rrrrr..",
        "..rrr...",
        "...r....",
    )
    val PAL = mapOf(
        'g' to Color(0xFF3E9A52), 'd' to Color(0xFF6B4A2E), 'o' to Pal.outline,
        'k' to Color(0xFFF7A34B), 'y' to Color(0xFFFFD23F), 'r' to Color(0xFFE84A5F), 'w' to Color.White,
    )

    fun grown(c: Crop) = when (c) {
        Crop.WORTEL -> WORTEL
        Crop.JAGUNG -> JAGUNG
        Crop.STROBERI -> STROBERI
    }
}

/** Three plots: plant seeds with coins, water them, harvest into the pantry. */
@Composable
fun GardenScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    BackHandler { onBack() }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var choosing by remember { mutableIntStateOf(-1) }   // plot index waiting for a seed choice

    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            delay(200)
            if (!MainActivity.resumed) continue
            now = System.currentTimeMillis()
            if (now - last > 5_000) {
                last = now
                Engine.advance(g)
                onChange()
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PixelText("KEBUN", size = 22, color = Pal.yellow, modifier = Modifier.weight(1f))
            PixelButton("Kembali", Pal.mint) { onBack() }
        }
        Spacer(Modifier.height(4.dp))
        PixelText("Koin: ${g.coins}", size = 15, color = Pal.yellow)
        val rain = Engine.weatherAt(now) == Weather.HUJAN
        if (rain) PixelText("Sedang hujan: semua tanaman tersiram sendiri!", size = 12, color = Pal.blue)
        Spacer(Modifier.height(8.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(64f / 28f)
                .pixelBorder()
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val px = size.width / 64f
                drawRect(if (rain) Color(0xFF8E9BB0) else Color(0xFF8FD3FF), Offset.Zero, Size(size.width, 12 * px))
                drawRect(Color(0xFF9ED67A), Offset(0f, 12 * px), Size(size.width, 16 * px))
                if (rain) {
                    val fall = ((now / 120) % 4).toInt()
                    for (i in 0 until 14) {
                        drawRect(Color(0xFFCFE8FF), Offset(((i * 9) % 64) * px, ((i * 5 + fall * 3) % 26) * px), Size(px * 0.5f, px * 1.5f))
                    }
                }
                g.plots.forEachIndexed { i, plot ->
                    val x = 4f + i * 20f
                    drawRect(Color(0xFF6B4A2E), Offset(x * px, 18 * px), Size(16 * px, 8 * px))
                    drawRect(if (plot.watered || rain) Color(0xFF4A3426) else Color(0xFF8B5E3C), Offset((x + 1) * px, 19 * px), Size(14 * px, 6 * px))
                    val crop = plot.crop ?: return@forEachIndexed
                    val art = when {
                        plot.ready -> CropArt.grown(crop)
                        plot.progress >= 0.4 -> CropArt.SPROUT
                        else -> CropArt.SEED
                    }
                    val sway = if (plot.ready && (now / 500) % 2 == 0L) 1 else 0
                    drawSprite(art, CropArt.PAL, (x + 4 + sway) * px, 12 * px, px)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        PixelText(g.message, size = 13, color = Pal.grey)
        Spacer(Modifier.height(8.dp))

        g.plots.forEachIndexed { i, plot ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel()
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val crop = plot.crop
                Column(Modifier.weight(1f)) {
                    PixelText("Petak ${i + 1}", size = 15)
                    val status = when {
                        crop == null -> "Kosong"
                        plot.ready -> "${crop.label}: siap panen!"
                        else -> {
                            val m = Engine.minutesLeft(plot)
                            "${crop.label}: ${m / 60} jam ${m % 60} menit lagi" + if (plot.watered) " (disiram)" else ""
                        }
                    }
                    PixelText(status, size = 12, color = Color(0xFF7A6A8A))
                }
                when {
                    crop == null -> PixelButton("Tanam", Pal.mint) { choosing = if (choosing == i) -1 else i }
                    plot.ready -> PixelButton("Panen", Pal.yellow) {
                        Engine.advance(g)
                        Sound.play(if (Engine.harvest(g, i)) Sfx.HARVEST else Sfx.WRONG)
                        onChange()
                    }
                    !plot.watered && !rain -> PixelButton("Siram", Pal.blue) {
                        Sound.play(if (Engine.water(g, i)) Sfx.BATH else Sfx.WRONG)
                        onChange()
                    }
                    else -> Unit
                }
            }
            if (choosing == i) {
                Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in Crop.entries) {
                        PixelButton("${c.label}\n${c.seedPrice} koin", Pal.green, Modifier.weight(1f), enabled = g.coins >= c.seedPrice) {
                            Sound.play(if (Engine.plant(g, i, c)) Sfx.PLANT else Sfx.WRONG)
                            choosing = -1
                            onChange()
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        PixelText("DAPUR", size = 17, color = Pal.yellow)
        val stock = Food.entries.filter { (g.pantry[it] ?: 0) > 0 }
        PixelText(
            if (stock.isEmpty()) "Masih kosong. Panen dari kebun atau ajak jalan-jalan."
            else stock.joinToString(", ") { "${it.label} x${g.pantry[it]}" },
            size = 13, color = Color.White,
        )
        Spacer(Modifier.height(10.dp))
        PixelText("- Wortel 2 jam, Jagung 4 jam, Stroberi 6 jam (waktu game).", size = 12, color = Pal.grey)
        PixelText("- Disiram atau kena hujan: tumbuh 1,5x lebih cepat.", size = 12, color = Pal.grey)
        PixelText("- Hasil panen masuk Dapur dan bisa diberikan lewat tombol Makan.", size = 12, color = Pal.grey)
        Spacer(Modifier.height(16.dp))
    }
}

/** All achievements, unlocked ones first. */
@Composable
fun AchievementScreen(g: Game, onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PixelText("PRESTASI", size = 22, color = Pal.yellow, modifier = Modifier.weight(1f))
            PixelButton("Kembali", Pal.mint) { onBack() }
        }
        Spacer(Modifier.height(4.dp))
        PixelText("${g.unlocked.size} dari ${Achievement.entries.size} terbuka", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        val sorted = Achievement.entries.sortedBy { if (it in g.unlocked) 0 else 1 }
        for (a in sorted) {
            val done = a in g.unlocked
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (done) Color(0xFFFFF0B3) else Color(0xFFCFC6DA))
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.padding(end = 6.dp).width(28.dp).height(28.dp)) {
                    val px = size.width / 7f
                    val medal = listOf(".ooooo.", "oyyyyyo", "oywyyyo", "oyyyyyo", "oyyyyyo", ".oyyyo.", "..ooo..")
                    val pal = if (done) mapOf('o' to Pal.outline, 'y' to Pal.yellow, 'w' to Color.White)
                    else mapOf('o' to Color(0xFF7A6A8A), 'y' to Color(0xFFA99FB6), 'w' to Color(0xFFA99FB6))
                    drawSprite(medal, pal, 0f, 0f, px)
                }
                Column(Modifier.weight(1f)) {
                    PixelText(a.label, size = 15)
                    PixelText(a.desc, size = 12, color = Color(0xFF7A6A8A))
                }
                PixelText(if (done) "Selesai" else "+${a.reward}", size = 12, color = Color(0xFF7A6A8A))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
