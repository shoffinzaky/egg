package com.telurku.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.telurku.app.game.Achievement
import com.telurku.app.game.Engine
import com.telurku.app.game.Feature
import com.telurku.app.game.Food
import com.telurku.app.game.Game
import com.telurku.app.game.Meta
import com.telurku.app.game.Stage

private val SOFT_INK = Color(0xFF7A6A8A)

/** Section title in the Tugas tab. */
@Composable
private fun Title(text: String) {
    Spacer(Modifier.height(10.dp))
    PixelText(text, size = 16, color = Pal.yellow)
    Spacer(Modifier.height(4.dp))
}

/**
 * Tugas: everything that asks something of the player in one place: the pet's wish, the riddle
 * wish, today's three missions and the achievements.
 */
@Composable
fun TasksPanel(g: Game, onChange: () -> Unit, onAchievements: () -> Unit) {
    // missions and the riddle are renewed by Engine.advance (every few seconds), not while drawing

    // the pet's wish: always clear and specific
    Title("KEINGINAN ${g.name.uppercase()}")
    val wish = g.wish
    Row(
        Modifier.fillMaxWidth().pixelPanel().padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (wish != null) FoodIcon(wish, 30.dp)
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            PixelText(
                when {
                    g.stage == Stage.TELUR -> "Tunggu telurnya menetas."
                    wish != null -> "Ingin ${wish.label}"
                    else -> "Belum ingin apa-apa."
                },
                size = 15,
            )
            if (wish != null) PixelText("Beri makan: +${Engine.WISH_COINS} koin", size = 12, color = SOFT_INK)
        }
    }

    // the riddle wish: optional, a bonus for thinkers
    Title("TEKA-TEKI RASA")
    RiddleCard(g, onChange)

    // today's missions
    Title("MISI HARI INI")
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
                PixelText(m.desc, size = 14)
                PixelText("$prog/${m.goal} · ${m.reward} koin", size = 12, color = SOFT_INK)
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
    val allDone = g.missions.size == 3 && g.missionClaimed.all { it }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel(Color(0xFFFFF0B3)).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PixelText(
            when {
                g.missionBonus -> "Bonus sudah diambil. Sampai besok!"
                allDone -> "Semua beres! Ambil bonusnya."
                else -> "3 misi beres: bonus +${Engine.MISSION_BONUS} koin"
            },
            size = 13, modifier = Modifier.weight(1f),
        )
        if (allDone && !g.missionBonus) PixelButton("Bonus", Pal.yellow) {
            Sound.play(if (Engine.claimMissionBonus(g)) Sfx.ACHIEVE else Sfx.WRONG)
            onChange()
        }
    }

    // achievements
    Title("PRESTASI")
    val ready = Engine.claimable(g)
    Row(
        Modifier.fillMaxWidth().pixelPanel().padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            PixelText("${g.unlocked.size}/${Achievement.entries.size} terbuka", size = 14)
            if (ready > 0) PixelText("$ready hadiah menunggu!", size = 12, color = Color(0xFF3E9A52))
        }
        PixelButton("Lihat", Pal.yellow, badge = ready > 0) { Sound.play(Sfx.TAP); onAchievements() }
    }
}

@Composable
private fun RiddleCard(g: Game, onChange: () -> Unit) {
    Column(Modifier.fillMaxWidth().pixelPanel(Color(0xFFEDE4FF)).padding(8.dp)) {
        val r = g.riddle
        when {
            !Meta.open(g, Feature.TEKA_TEKI) -> {
                PixelText("Terkunci · Level ${Feature.TEKA_TEKI.level}", size = 14, color = SOFT_INK)
                PixelText(Feature.TEKA_TEKI.desc, size = 12, color = SOFT_INK)
            }
            r == null -> PixelText("Besok ada teka-teki baru.", size = 14)
            g.riddleDone -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FoodIcon(r, 30.dp)
                    Spacer(Modifier.width(6.dp))
                    PixelText("Terjawab: ${r.label}! Besok ada lagi.", size = 14, modifier = Modifier.weight(1f))
                }
            }
            else -> {
                PixelText("${g.name} ingin sesuatu...", size = 14)
                Spacer(Modifier.height(4.dp))
                val clues = Engine.riddleClues(g)
                clues.take(g.riddleHints.coerceIn(1, clues.size)).forEachIndexed { i, c ->
                    PixelText("${i + 1}. $c", size = 13, color = Pal.ink)
                }
                Spacer(Modifier.height(6.dp))
                PixelText("Tebak, masak, lalu beri makan. +${Engine.RIDDLE_COINS} koin", size = 12, color = SOFT_INK)
                if (Engine.canBuyClue(g)) {
                    Spacer(Modifier.height(6.dp))
                    PixelButton("Petunjuk lagi · ${Engine.CLUE_PRICE} koin", Pal.purple, Modifier.fillMaxWidth()) {
                        Sound.play(if (Engine.buyClue(g)) Sfx.TAP else Sfx.WRONG)
                        onChange()
                    }
                }
            }
        }
    }
}

/** Tapping the pet: who it is, what it likes, and the way to the collection. */
@Composable
fun PetCardDialog(g: Game, onCollection: () -> Unit, onClose: () -> Unit) {
    var diary by remember { mutableStateOf(false) }
    if (diary) DiaryDialog(g) { diary = false }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().heightIn(max = 600.dp).pixelPanel().padding(12.dp),
        ) {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(64.dp).pixelPanel(Color(0xFFCDEBFF))) {
                        Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(1f)) {
                            val px = size.width / 18f
                            drawPet(g, px, px, px, eyesClosed = g.asleep)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        PixelText(g.name, size = 18)
                        PixelText(petKind(g), size = 13, color = SOFT_INK)
                        PixelText("Sifat: ${g.trait.label}", size = 13, color = SOFT_INK)
                    }
                }
                Spacer(Modifier.height(6.dp))
                PixelText(g.trait.desc, size = 12, color = SOFT_INK)

                // v21: the pet's dream, the thing to reach before it retires
                g.dream?.let { d ->
                    Spacer(Modifier.height(10.dp))
                    PixelText("CITA-CITA", size = 15, color = Pal.ink)
                    PixelText("${d.label}: \"${d.wish}\"", size = 12, color = SOFT_INK)
                    PixelText(
                        if (g.dreamDone) "Terwujud!" else "${Engine.dreamProgress(g)}/${d.goal} ${d.unit}",
                        size = 14, color = if (g.dreamDone) Color(0xFF3E9A52) else Pal.ink,
                    )
                }

                Spacer(Modifier.height(10.dp))
                PixelText("SELERA", size = 15, color = Pal.ink)
                PixelText(Engine.tasteHint(g.species), size = 12, color = SOFT_INK)
                Spacer(Modifier.height(4.dp))
                val loved = g.tasteKnown.filter { Engine.taste(g, it) > 0 }
                val nope = g.tasteKnown.filter { Engine.taste(g, it) < 0 }
                if (loved.isEmpty() && nope.isEmpty()) {
                    PixelText("Coba beri berbagai makanan untuk tahu seleranya.", size = 12, color = SOFT_INK)
                }
                if (loved.isNotEmpty()) FoodRow("Suka", loved, Color(0xFF3E9A52))
                if (nope.isNotEmpty()) FoodRow("Kurang suka", nope, Pal.pink)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PixelButton("Buku\nHarian", Pal.orange, Modifier.weight(1f)) { Sound.play(Sfx.TAP); diary = true }
                PixelButton("Koleksi", Pal.purple, Modifier.weight(1f)) { onClose(); onCollection() }
                PixelButton("Tutup", Pal.mint, Modifier.weight(1f)) { onClose() }
            }
        }
    }
}

@Composable
private fun FoodRow(label: String, foods: List<Food>, color: Color) {
    PixelText(label, size = 13, color = color)
    for (row in foods.take(12).chunked(6)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (f in row) FoodIcon(f, 30.dp)
        }
        Spacer(Modifier.height(4.dp))
    }
}
