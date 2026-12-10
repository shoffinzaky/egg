package com.telurku.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Achievement
import com.telurku.app.game.Crop
import com.telurku.app.game.Engine
import com.telurku.app.game.Game
import com.telurku.app.game.Meta
import com.telurku.app.game.Recipe
import com.telurku.app.game.Season
import com.telurku.app.game.Weather
import kotlin.math.sin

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
        "........",
        "...gg...",
        "..g.g...",
        "....g...",
        "....g...",
    )
    val GROWING = listOf(
        "........",
        "........",
        "..g..g..",
        ".ggg.gg.",
        "..gggg..",
        "...gg...",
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
    val TOMAT = listOf(
        "........",
        "...gg...",
        "..gggg..",
        ".orrrro.",
        ".rrwrrr.",
        ".rrrrrr.",
        "..rrrr..",
        "........",
    )
    val KENTANG = listOf(
        ".g...g..",
        "ggg.ggg.",
        ".ggggg..",
        "...g....",
        "..obbo..",
        ".obbdbo.",
        ".obdbbo.",
        "..oooo..",
    )
    val KENTANG_ITEM = listOf(
        ".obbo.",
        "obbdbo",
        "obdbbo",
        "obbbbo",
        ".oooo.",
    )
    val BAYAM = listOf(
        "........",
        ".g..g...",
        "gGg.gGg.",
        "gGgggGg.",
        ".gGgGg..",
        "..ggg...",
        "...w....",
        "...w....",
    )
    val CABAI = listOf(
        "..g..g..",
        "..g..g..",
        ".orr.rr.",
        ".rr.orr.",
        ".rr..rr.",
        "orr..rr.",
        "rr..or..",
        "r...r...",
    )
    val TERONG = listOf(
        "...gg...",
        "..gggg..",
        "..oppo..",
        ".opPppo.",
        ".opPppo.",
        ".oppppo.",
        "..oppo..",
        "...oo...",
    )
    val TIMUN = listOf(
        "......g.",
        ".....gg.",
        "....occo",
        "...occGo",
        "..occco.",
        ".occGo..",
        "occco...",
        ".oo.....",
    )
    val KUBIS = listOf(
        "........",
        "..oGGo..",
        ".oGlGlo.",
        "oGlGGlGo",
        "oGGlGGGo",
        "oGlGGlGo",
        ".oGGGGo.",
        "..oooo..",
    )
    val BUNCIS = listOf(
        "..g.....",
        "..gg.g..",
        ".cG..gg.",
        ".cG.cG..",
        ".cG.cG..",
        "..cGcG..",
        "..cG.cG.",
        "...c..c.",
    )
    val LABU = listOf(
        "...gd...",
        "....d...",
        ".onnnno.",
        "onNnnNno",
        "onNnnNno",
        "onNnnNno",
        ".onnnno.",
        "..oooo..",
    )
    val PAL = mapOf(
        'g' to Color(0xFF3E9A52), 'd' to Color(0xFF6B4A2E), 'o' to Pal.outline,
        'k' to Color(0xFFF7A34B), 'y' to Color(0xFFFFD23F), 'r' to Color(0xFFE84A5F), 'w' to Color.White,
        'b' to Color(0xFFC9A86A),
        'G' to Color(0xFF7FCB6A), 'l' to Color(0xFFC6EC9A), 'c' to Color(0xFF2E7D43),
        'p' to Color(0xFF7A3E9A), 'P' to Color(0xFFB07ACB), 'n' to Color(0xFFE8812E), 'N' to Color(0xFFF7A34B),
    )

    fun grown(c: Crop) = when (c) {
        Crop.WORTEL -> WORTEL
        Crop.JAGUNG -> JAGUNG
        Crop.STROBERI -> STROBERI
        Crop.TOMAT -> TOMAT
        Crop.KENTANG -> KENTANG
        Crop.BAYAM -> BAYAM
        Crop.TIMUN -> TIMUN
        Crop.CABAI -> CABAI
        Crop.BUNCIS -> BUNCIS
        Crop.TERONG -> TERONG
        Crop.KUBIS -> KUBIS
        Crop.LABU -> LABU
        else -> KUBIS
    }

    /** The ripe plant and its palette: newer crops are drawn in CropArt2. */
    fun ripe(c: Crop): Pair<List<String>, Map<Char, Color>> =
        CropArt2.grown(c)?.let { it to CropArt2.PAL } ?: (grown(c) to PAL)
}

private const val GW = 64f
private const val GH = 34f
private const val PER_PAGE = 4

private fun plotX(slot: Int) = 2f + slot * 15.5f

/**
 * The garden, shown in the Kebun room: two pages of four plots. Plant, water (the soil turns dark
 * and shiny), and harvest into the pantry. Each plot shows a countdown.
 */
@Composable
fun GardenPanel(g: Game, now: Long, onChange: () -> Unit, onMailbox: () -> Unit) {
    var view by remember { mutableIntStateOf(0) }    // 0 = front of the house, 1..2 = garden pages
    val page = (view - 1).coerceAtLeast(0)
    var choosing by remember { mutableIntStateOf(-1) }
    val wateredAt = remember { HashMap<Int, Long>() }
    val harvestedAt = remember { HashMap<Int, Long>() }
    val rain = Engine.weatherAt(now) == Weather.HUJAN
    // the tap detector below lives as long as the page: it reads the weather through this
    val rainNow by rememberUpdatedState(rain)

    fun water(i: Int) {
        Engine.advance(g)
        if (Engine.water(g, i)) {
            wateredAt[i] = System.currentTimeMillis()
            Sound.play(Sfx.BATH)
        } else Sound.play(Sfx.WRONG)
        onChange()
    }

    fun harvest(i: Int) {
        Engine.advance(g)
        if (Engine.harvest(g, i)) {
            harvestedAt[i] = System.currentTimeMillis()
            Sound.play(Sfx.HARVEST)
        } else Sound.play(Sfx.WRONG)
        onChange()
    }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        PixelButton("<", Pal.green, enabled = view > 0) { Sound.play(Sfx.TAP); view--; choosing = -1 }
        PixelText(if (view == 0) "Depan Rumah" else "Kebun $view/2", size = 16, color = Color.White, modifier = Modifier.weight(1f), center = true)
        PixelButton(">", Pal.green, enabled = view < 2) { Sound.play(Sfx.TAP); view++; choosing = -1 }
    }
    val season = Engine.seasonAt(now)
    val left = Engine.seasonDaysLeft(now)
    PixelText(
        "${season.label} · ganti ${if (left <= 1) "besok" else "$left hari lagi"}",
        size = 12, color = if (season == Season.HUJAN) Pal.blue else Pal.yellow,
        modifier = Modifier.fillMaxWidth(), center = true,
    )
    Spacer(Modifier.height(6.dp))
    if (view == 0) {
        FrontYard(g, now, onMailbox)
        return
    }

    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(
            Modifier.clipToBounds()
                .fillMaxWidth()
                .aspectRatio(GW / GH)
                .pointerInput(page) {
                    detectTapGestures { pos ->
                        val px = size.width / GW
                        val slot = ((pos.x / px - 2f) / 15.5f).toInt().coerceIn(0, PER_PAGE - 1)
                        val i = page * PER_PAGE + slot
                        val p = g.plots[i]
                        when {
                            i >= g.plotsOwned -> Unit
                            p.ready -> harvest(i)
                            p.crop != null && !p.watered && !rainNow -> water(i)
                            p.crop == null -> { Sound.play(Sfx.TAP); choosing = if (choosing == i) -1 else i }
                        }
                    }
                }
        ) {
            drawGarden(g, page, now, size.width / GW, rain, wateredAt, harvestedAt)
        }
    }
    Spacer(Modifier.height(4.dp))

    for (slot in 0 until PER_PAGE) {
        val i = page * PER_PAGE + slot
        val plot = g.plots[i]
        val crop = plot.crop
        val locked = i >= g.plotsOwned
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .pixelPanel(if (locked) Color(0xFFE4DCEB) else Pal.panel)
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                when {
                    locked -> {
                        PixelText("Petak ${i + 1} terkunci", size = 15)
                        PixelText(
                            when {
                                i != g.plotsOwned -> "Buka petak sebelumnya dulu"
                                i >= Meta.maxPlots(g) -> "Buka di Level ${i - 2}"
                                else -> "Buka dengan ${Engine.PLOT_PRICES[i]} koin"
                            },
                            size = 12, color = Color(0xFF7A6A8A),
                        )
                    }
                    crop == null -> {
                        PixelText("Petak ${i + 1}: kosong", size = 15)
                        PixelText("Ketuk Tanam lalu pilih benih", size = 12, color = Color(0xFF7A6A8A))
                    }
                    plot.ready -> {
                        PixelText("Petak ${i + 1}: ${crop.label}", size = 15)
                        PixelText("Siap panen! Dapat ${crop.harvest + Engine.seasonBonus(crop, now)} ${crop.label}", size = 12, color = Color(0xFF3E9A52))
                    }
                    else -> {
                        PixelText("Petak ${i + 1}: ${crop.label}", size = 15)
                        val left = Engine.clock(Engine.plotSecondsLeft(g, plot, now))
                        PixelText(
                            "Matang $left" + when {
                                plot.watered -> " - sudah disiram"
                                rain -> " - kena hujan"
                                else -> " - belum disiram"
                            },
                            size = 12, color = Color(0xFF7A6A8A),
                        )
                        ProgressBar(plot.progress.toFloat(), if (plot.watered || rain) Pal.blue else Pal.green)
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            when {
                locked -> if (i == g.plotsOwned && i < Meta.maxPlots(g)) {
                    PixelButton("Buka", Pal.yellow, enabled = g.coins >= Engine.PLOT_PRICES[i]) {
                        Sound.play(if (Engine.buyPlot(g)) Sfx.BUY else Sfx.WRONG)
                        onChange()
                    }
                }
                crop == null -> PixelButton(if (choosing == i) "Tutup" else "Tanam", Pal.mint) {
                    Sound.play(Sfx.TAP)
                    choosing = if (choosing == i) -1 else i
                }
                plot.ready -> PixelButton("Panen", Pal.yellow) { harvest(i) }
                !plot.watered && !rain -> PixelButton("Siram", Pal.blue) { water(i) }
                else -> Unit
            }
        }
        if (choosing == i && crop == null && !locked) {
            SeedPicker(g, now) { c ->
                Engine.advance(g)
                Sound.play(if (Engine.plant(g, i, c)) Sfx.PLANT else Sfx.WRONG)
                choosing = -1
                onChange()
            }
        }
    }
}

@Composable
private fun SeedPicker(g: Game, now: Long, onPick: (Crop) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, bottom = 6.dp)
            .border(3.dp, Pal.outline)
            .background(Color(0xFFE8F6DC))
            .padding(6.dp)
    ) {
        PixelText("Pilih benih:", size = 15)
        val season = Engine.seasonAt(now)
        // seeds of the other season go to the bottom
        for (c in Crop.entries.sortedBy { it.season != null && it.season != season }) {
            val uses = Recipe.entries.filter { c.food in it.needs }
                .joinToString(", ") { if (it in g.recipes) it.dish.label else "???" }
            val factor = if (g.fastMode) Engine.FAST_FACTOR else 1
            val realSec = c.growMinutes * 60L / factor
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.clipToBounds().padding(end = 6.dp).width(30.dp).height(30.dp)) {
                    drawSprite(CropArt3.ripe(c), CropArt3.PAL, 0f, 0f, size.width / 12f)
                }
                val open = Meta.level(g) >= c.level
                val inSeason = c.season == null || c.season == season
                Column(Modifier.weight(1f)) {
                    PixelText("${c.label} - ${c.seedPrice} koin", size = 14)
                    if (!open) {
                        PixelText("Buka di Level ${c.level}", size = 11, color = Color(0xFF7A6A8A))
                    } else {
                        PixelText(
                            "Tumbuh ${Engine.clock(realSec)} · panen ${c.harvest} · jual ${c.food.sell}",
                            size = 11, color = Color(0xFF5A6A4A),
                        )
                        PixelText("Untuk: $uses", size = 11, color = Color(0xFF5A6A4A))
                        c.season?.let { s ->
                            if (inSeason) PixelText("Sedang musim: panen +1", size = 11, color = Color(0xFF2E8B57))
                            else PixelText("Hanya di ${s.label}", size = 11, color = Color(0xFFC0406A))
                        }
                    }
                }
                if (open && inSeason) PixelButton("Tanam", Pal.green, enabled = g.coins >= c.seedPrice) { onPick(c) }
            }
        }
        if (Engine.weatherAt(now) == Weather.HUJAN) PixelText("Sedang hujan: benih langsung tersiram!", size = 11, color = Color(0xFF3A7AB0))
    }
}

@Composable
fun ProgressBar(value: Float, color: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 3.dp)
            .border(2.dp, Pal.outline)
            .background(Color(0xFF3A3150))
            .padding(2.dp)
    ) {
        Box(Modifier.fillMaxWidth(value.coerceIn(0f, 1f)).height(6.dp).background(color))
    }
}

private fun DrawScope.drawGarden(
    g: Game,
    page: Int,
    now: Long,
    px: Float,
    rain: Boolean,
    wateredAt: Map<Int, Long>,
    harvestedAt: Map<Int, Long>,
) {
    val hour = java.util.Calendar.getInstance().apply { timeInMillis = now }.get(java.util.Calendar.HOUR_OF_DAY)
    val night = Engine.isNight(hour)
    val sky = when {
        night -> Color(0xFF1E2A5A)
        rain -> Color(0xFF8E9BB0)
        hour in 17..18 -> Color(0xFFFFB38A)
        else -> Color(0xFF8FD3FF)
    }
    drawRect(sky, Offset.Zero, Size(size.width, 14 * px))
    drawRect(Color.White.copy(alpha = 0.15f), Offset(0f, 8 * px), Size(size.width, 6 * px))
    if (!rain) {
        if (night) {
            drawRect(Color(0xFFFFF3C4), Offset(54 * px, 2 * px), Size(4 * px, 4 * px))
            listOf(6 to 3, 19 to 6, 33 to 2, 44 to 5).forEach { (x, y) ->
                if (((now / 450 + x) % 5).toInt() != 0) drawRect(Color.White, Offset(x * px, y * px), Size(px * 0.6f, px * 0.6f))
            }
        } else {
            val glow = 0.25f + 0.12f * sin(now / 700.0).toFloat()
            drawRect(Color(0xFFFFE27A).copy(alpha = glow), Offset(52 * px, 0.5f * px), Size(7 * px, 7 * px))
            drawRect(Color(0xFFFFE27A), Offset(53 * px, 1.5f * px), Size(5 * px, 5 * px))
        }
    }
    // two clouds drifting slowly
    val cloud = if (night) Color(0xFF4A4F66) else Color.White
    for (k in 0 until 2) {
        val cx = (((now / 140.0) + k * 41) % (GW + 16)).toFloat() - 12f
        val cy = 2.5f + k * 3
        drawRect(cloud, Offset(cx * px, cy * px), Size(9 * px, 2 * px))
        drawRect(cloud, Offset((cx + 2) * px, (cy - 1) * px), Size(4 * px, px))
    }
    // hills, then a wooden fence; in the dry season the grass turns yellow
    val dry = Engine.seasonAt(now) == Season.KEMARAU
    val hill = if (dry) Color(0xFFBDBF72) else Color(0xFF7CC67E)
    val hillTop = if (dry) Color(0xFFCFCF86) else Color(0xFF8FD18A)
    drawRect(hill, Offset(0f, 10 * px), Size(size.width, 4 * px))
    drawRect(hillTop, Offset(8 * px, 9 * px), Size(16 * px, px))
    drawRect(hillTop, Offset(38 * px, 9 * px), Size(12 * px, px))
    for (x in 0 until 64 step 4) {
        drawRect(Color(0xFFD9B98A), Offset(x * px, 10 * px), Size(px, 4 * px))
        drawRect(Color(0xFFB08A5A), Offset(x * px, 10 * px), Size(px * 0.35f, 4 * px))
    }
    drawRect(Color(0xFFD9B98A), Offset(0f, 11 * px), Size(size.width, px * 0.8f))
    // grass with tufts
    val tuft = if (dry) Color(0xFFB8AE60) else Color(0xFF7FC26A)
    drawRect(if (dry) Color(0xFFD6CF8A) else Color(0xFF9ED67A), Offset(0f, 14 * px), Size(size.width, (GH - 14) * px))
    for (k in 0 until 18) {
        val gx = (k * 37 % 64).toFloat()
        val gy = 15f + (k * 11 % 18)
        drawRect(tuft, Offset(gx * px, gy * px), Size(px, px))
        drawRect(tuft, Offset((gx + 1) * px, (gy - 0.6f) * px), Size(px * 0.5f, px * 0.6f))
    }
    if (dry) {
        // little cracks in the dry ground
        listOf(6f to 16f, 27f to 15.5f, 45f to 16.5f, 58f to 15f).forEach { (x, y) ->
            drawRect(Color(0xFFB09A5A), Offset(x * px, y * px), Size(2 * px, px * 0.35f))
            drawRect(Color(0xFFB09A5A), Offset((x + 1.6f) * px, (y + 0.3f) * px), Size(px * 0.35f, px))
        }
    } else {
        // puddles from the rainy season
        listOf(9f to 35.5f, 40f to 36f).forEach { (x, y) ->
            drawRect(Color(0xFF7FB6D8), Offset(x * px, y * px), Size(6 * px, px))
            drawRect(Color(0xFF7FB6D8), Offset((x + 1) * px, (y - 0.5f) * px), Size(4 * px, px * 0.5f))
            drawRect(Color(0xFFCFE9F7), Offset((x + 1.5f) * px, y * px), Size(1.5f * px, px * 0.3f))
        }
    }
    // flowers along the bottom, gently swaying
    listOf(3 to 33, 18 to 33, 33 to 33, 49 to 33, 61 to 33).forEachIndexed { k, (x, y) ->
        val c = listOf(Color(0xFFFF8FA3), Color(0xFFFFD23F), Color.White)[k % 3]
        val s = (sin(now / 600.0 + k) * 0.3).toFloat()
        drawRect(Color(0xFF3E9A52), Offset(x * px, (y - 2) * px), Size(px * 0.5f, 2 * px))
        drawRect(c, Offset((x - 0.5f + s) * px, (y - 3) * px), Size(1.5f * px, 1.5f * px))
        drawRect(Color(0xFFF7A34B), Offset((x + s) * px, (y - 2.5f) * px), Size(px * 0.5f, px * 0.5f))
    }

    for (slot in 0 until PER_PAGE) {
        val i = page * PER_PAGE + slot
        val plot = g.plots[i]
        val x = plotX(slot)
        val top = 19f
        if (i >= g.plotsOwned) {
            // overgrown patch with a sign
            drawRect(Color(0xFF6FB25C), Offset(x * px, (top + 1) * px), Size(13 * px, 9 * px))
            for (k in 0 until 5) drawRect(Color(0xFF4F9E5A), Offset((x + 1 + k * 2.5f) * px, (top + 2 + k % 3 * 2) * px), Size(px, 2 * px))
            drawRect(Color(0xFF8B5E3C), Offset((x + 6) * px, (top - 3) * px), Size(px, 8 * px))
            drawRect(Pal.outline, Offset((x + 3) * px, (top - 6) * px), Size(7 * px, 5 * px))
            drawRect(Color(0xFFFFE2B8), Offset((x + 3.5f) * px, (top - 5.5f) * px), Size(6 * px, 4 * px))
            drawRect(Pal.outline, Offset((x + 5.5f) * px, (top - 4.8f) * px), Size(2 * px, 2.5f * px))
            drawRect(Color(0xFFFFE2B8), Offset((x + 6) * px, (top - 4.3f) * px), Size(px, px))
            continue
        }
        val wet = plot.watered || rain
        // raised bed with furrows
        drawRect(Pal.outline, Offset((x - 0.5f) * px, (top - 0.5f) * px), Size(14 * px, 11 * px))
        drawRect(Color(0xFF8B5E3C), Offset(x * px, top * px), Size(13 * px, 10 * px))
        drawRect(if (wet) Color(0xFF5A3A22) else Color(0xFFB07A4A), Offset((x + 0.6f) * px, (top + 0.6f) * px), Size(11.8f * px, 8.8f * px))
        for (row in 0 until 3) {
            drawRect(
                if (wet) Color(0xFF3E2716) else Color(0xFF8E5E36),
                Offset((x + 1.2f) * px, (top + 2.2f + row * 2.8f) * px), Size(10.6f * px, px * 0.8f),
            )
        }
        if (wet) {
            // shiny wet soil: twinkling glints and small puddles
            for (k in 0 until 5) {
                val on = ((now / 330 + k * 3 + i) % 6) < 3
                if (on) drawRect(
                    Color(0xDDCFEFFF),
                    Offset((x + 1.5f + (k * 2.3f) % 10) * px, (top + 1.4f + (k * 1.9f) % 7) * px),
                    Size(px * 0.6f, px * 0.6f),
                )
            }
            drawRect(Color(0x887FC8F8), Offset((x + 2) * px, (top + 8f) * px), Size(3 * px, px * 0.7f))
            drawRect(Color(0x887FC8F8), Offset((x + 8) * px, (top + 5f) * px), Size(2.5f * px, px * 0.6f))
            drawRect(Color(0x55FFFFFF), Offset((x + 2.3f) * px, (top + 8f) * px), Size(px, px * 0.3f))
        }

        val crop = plot.crop
        if (crop != null) {
            // detailed 12x12 plant at 0.8 scale, standing in the bed
            val art = when {
                plot.ready -> CropArt3.ripe(crop)
                plot.progress >= 0.6 -> CropArt3.growing(crop)
                plot.progress >= 0.25 -> CropArt3.SPROUT
                else -> CropArt3.SEED
            }
            val sway = (sin(now / 520.0 + i) * 0.3).toFloat()
            val pop = if (plot.ready) (sin(now / 260.0 + i) * 0.4).toFloat() else 0f
            drawSprite(art, CropArt3.PAL, (x + 1.7f + sway) * px, (top - 6.4f + pop) * px, px * 0.8f)
            if (plot.ready) {
                for (k in 0 until 3) {
                    val ph = ((now / 180 + k * 5 + i * 2) % 10).toInt()
                    if (ph < 5) {
                        val sx = x + 0.5f + k * 5.5f
                        val sy = top - 7 + ph * 0.8f
                        drawRect(Color(0xFFFFF3C4), Offset(sx * px, sy * px), Size(px * 0.7f, px * 0.7f))
                    }
                }
            } else {
                // small countdown label above the plot
                val left = Engine.clock(Engine.plotSecondsLeft(g, plot, now))
                val cell = px * 0.3f
                val w = PixelFont.lineWidth(left.length, cell)
                val lx = (x + 6.5f) * px - w / 2
                drawRect(Color(0xCC3B2A4A), Offset(lx - cell * 2, (top - 9.5f) * px), Size(w + cell * 4, cell * 12))
                drawPixelText(left, lx, (top - 9.5f) * px + cell * 2, cell, Color.White)
            }
        }

        // watering: a can pours, drops fall and splash on the soil
        val wAt = wateredAt[i]
        if (wAt != null && now - wAt < 1600) {
            val t = (now - wAt) / 1600f
            val cx = x + 8f
            val cy = 8f
            drawRect(Pal.outline, Offset(cx * px, cy * px), Size(6 * px, 4 * px))
            drawRect(Color(0xFF7FC8F8), Offset((cx + 0.5f) * px, (cy + 0.5f) * px), Size(5 * px, 3 * px))
            drawRect(Pal.outline, Offset((cx + 1.5f) * px, (cy - 1.5f) * px), Size(3 * px, px * 0.6f))
            drawRect(Pal.outline, Offset((cx - 2.5f) * px, (cy + 1) * px), Size(3 * px, px * 0.8f))
            for (k in 0 until 7) {
                val dy = ((t * 3.5f + k / 7f) % 1f) * (top - cy)
                drawRect(Color(0xFF9FD8FF), Offset((cx - 3 + (k % 3) * 0.8f) * px, (cy + 2 + dy) * px), Size(px * 0.5f, px * 1.2f))
            }
            if (t > 0.25f) {
                val r = (t - 0.25f) * 7
                for (k in 0 until 6) {
                    val dir = if (k % 2 == 0) -1 else 1
                    val spread = r * (0.6f + k / 4f)
                    drawRect(
                        Color(0xCCCFE8FF),
                        Offset((cx - 3 + dir * spread) * px, (top + 1.5f - r * 0.5f + (k / 2) * 0.4f) * px),
                        Size(px * 0.6f, px * 0.6f),
                    )
                }
                // a ring spreading over the soil
                drawRect(Color(0x667FC8F8), Offset((cx - 3 - r) * px, (top + 4) * px), Size((2 * r + 1) * px, px * 0.5f))
            }
        }
        // harvest pop: the crop jumps into the air
        val hAt = harvestedAt[i]
        if (hAt != null && now - hAt < 900) {
            val t = (now - hAt) / 900f
            val y = top - 6 - 12 * t + 8 * t * t
            drawRect(Color(0xFFFFF3C4), Offset((x + 3) * px, (y - 1) * px), Size(px * 0.7f, px * 0.7f))
            drawRect(Color(0xFFFFF3C4), Offset((x + 10) * px, (y + 1) * px), Size(px * 0.7f, px * 0.7f))
            drawPixelText("+", (x + 5.5f) * px, (y - 2) * px, px * 0.5f, Pal.yellow, Pal.outline)
        }
    }

    // a bee buzzing around
    val bx = (32 + 26 * sin(now / 1700.0)).toFloat()
    val by = (15 + 3 * sin(now / 230.0)).toFloat()
    if (!night && !rain) {
        drawRect(Color(0xFFFFD23F), Offset(bx * px, by * px), Size(1.5f * px, px))
        drawRect(Pal.outline, Offset((bx + 0.6f) * px, by * px), Size(px * 0.4f, px))
        if ((now / 80) % 2 == 0L) drawRect(Color(0xCCFFFFFF), Offset(bx * px, (by - 0.8f) * px), Size(px, px * 0.6f))
    }

    if (rain) {
        val fall = (now / 70) % 40
        for (k in 0 until 22) {
            val rx = (k * 7 + fall) % 64
            val ry = (k * 5 + fall * 2) % 34
            drawRect(Color(0xFFCFE8FF), Offset(rx * px, ry * px), Size(px * 0.4f, px * 1.4f))
        }
    }
}

/** All achievements; finished ones have a button to collect their coins. */
@Composable
fun AchievementScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PixelText("PRESTASI", size = 22, color = Pal.yellow)
        Spacer(Modifier.height(4.dp))
        PixelText("${g.unlocked.size} dari ${Achievement.entries.size} terbuka  |  ${g.coins} koin", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        val sorted = Achievement.entries.sortedBy {
            when {
                it in g.unlocked && it !in g.claimed -> 0
                it !in g.unlocked -> 1
                else -> 2
            }
        }
        for (a in sorted) {
            val done = a in g.unlocked
            val claimed = a in g.claimed
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (done) Color(0xFFFFF0B3) else Color(0xFFCFC6DA))
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.clipToBounds().padding(end = 6.dp).width(28.dp).height(28.dp)) {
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
                when {
                    done && !claimed -> PixelButton("Ambil\n+${a.reward}", Pal.yellow) {
                        Sound.play(if (Engine.claimAchievement(g, a)) Sfx.COIN else Sfx.WRONG)
                        onChange()
                    }
                    claimed -> PixelText("Sudah\ndiambil", size = 12, color = Color(0xFF7A6A8A), center = true)
                    else -> PixelText("+${a.reward}\nkoin", size = 12, color = Color(0xFF7A6A8A), center = true)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
    BackBar(onBack)
    }
}

/** Three small goals every day, each with a coin reward, plus a bonus for all three. */
@Composable
fun MissionScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PixelText("MISI HARIAN", size = 22, color = Pal.yellow)
        Spacer(Modifier.height(4.dp))
        PixelText("${g.coins} koin  |  ${g.missionsDone} misi selesai", size = 15, color = Pal.mint)
        Spacer(Modifier.height(8.dp))
        g.missions.forEachIndexed { i, m ->
            val prog = Engine.missionProgress(g, i)
            val claimed = g.missionClaimed[i]
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (claimed) Color(0xFFDCEFD8) else Pal.panel)
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    PixelText(m.desc, size = 15)
                    PixelText("$prog / ${m.goal}  -  hadiah ${m.reward} koin", size = 12, color = Color(0xFF7A6A8A))
                    ProgressBar(prog / m.goal.toFloat(), Pal.green)
                }
                Spacer(Modifier.width(6.dp))
                when {
                    claimed -> PixelText("Beres", size = 13, color = Color(0xFF3E9A52))
                    Engine.missionReady(g, i) -> PixelButton("Ambil", Pal.yellow) {
                        Sound.play(if (Engine.claimMission(g, i)) Sfx.COIN else Sfx.WRONG)
                        onChange()
                    }
                    else -> Unit
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        val allDone = g.missions.size == 3 && g.missionClaimed.all { it }
        Box(Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFF0B3)).padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelText(
                    when {
                        g.missionBonus -> "Bonus hari ini sudah diambil. Sampai besok!"
                        allDone -> "Semua misi selesai! Ambil bonusnya."
                        else -> "Selesaikan 3 misi untuk bonus +${Engine.MISSION_BONUS} koin."
                    },
                    size = 13, modifier = Modifier.weight(1f),
                )
                if (allDone && !g.missionBonus) PixelButton("Bonus", Pal.yellow) {
                    Sound.play(if (Engine.claimMissionBonus(g)) Sfx.ACHIEVE else Sfx.WRONG)
                    onChange()
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
    BackBar(onBack)
    }
}
