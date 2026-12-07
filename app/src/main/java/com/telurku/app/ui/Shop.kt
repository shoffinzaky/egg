package com.telurku.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import com.telurku.app.game.Accessory
import com.telurku.app.game.Decor
import com.telurku.app.game.DecorSlot
import kotlinx.coroutines.delay
import com.telurku.app.game.Engine
import com.telurku.app.game.Game
import com.telurku.app.game.Rarity
import com.telurku.app.game.Stage
import com.telurku.app.game.Store

/** Accessory shop: preview each item on the current pet, buy, wear or take off. */
@Composable
fun ShopScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    BackHandler { onBack() }
    var preview by remember { mutableStateOf(g.equipped) }
    var tab by remember { mutableStateOf(0) }   // 0 accessories, 1 decor, 2 sell

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PixelText("TOKO", size = 22, color = Pal.yellow, modifier = Modifier.weight(1f))
            PixelButton("Kembali", Pal.mint) { onBack() }
        }
        Spacer(Modifier.height(4.dp))
        PixelText("Koin: ${g.coins}", size = 16, color = Pal.yellow)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PixelButton("Aksesori", if (tab == 0) Pal.yellow else Pal.grey, Modifier.weight(1f)) { tab = 0 }
            PixelButton("Dekorasi", if (tab == 1) Pal.yellow else Pal.grey, Modifier.weight(1f)) { tab = 1 }
            PixelButton("Jual", if (tab == 2) Pal.yellow else Pal.grey, Modifier.weight(0.7f)) { tab = 2 }
        }
        Spacer(Modifier.height(8.dp))

        if (tab == 1) {
            DecorShop(g, onChange)
        } else if (tab == 2) {
            SellShop(g, onChange)
        } else {

        // preview of the pet wearing the selected item
        Box(
            Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFE9C7)).padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(140.dp)) {
                val px = size.width / 20f
                val stage = if (g.stage == Stage.TELUR) Stage.BAYI else g.stage
                drawPetOf(g.species, stage, g.form, Rarity.BIASA, 2 * px, 3 * px, px, accessory = preview)
            }
        }
        Spacer(Modifier.height(4.dp))
        PixelText(g.message, size = 13, color = Pal.grey)
        Spacer(Modifier.height(8.dp))

        for (a in Accessory.entries) {
            val owned = a in g.owned
            val wearing = g.equipped == a
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (preview == a) Color(0xFFFFF0B3) else Pal.panel)
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    PixelText(a.label, size = 15)
                    PixelText(if (owned) "Sudah punya" else "${a.price} koin", size = 12, color = Color(0xFF7A6A8A))
                }
                PixelButton("Lihat", Pal.grey) { preview = a }
                Spacer(Modifier.width(6.dp))
                when {
                    wearing -> PixelButton("Lepas", Pal.pink) {
                        Engine.wear(g, null); preview = null; onChange()
                    }
                    owned -> PixelButton("Pakai", Pal.mint) {
                        Engine.wear(g, a); preview = a; onChange()
                    }
                    else -> PixelButton("Beli", Pal.yellow, enabled = g.coins >= a.price) {
                        if (Engine.buy(g, a)) preview = a
                        onChange()
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PixelText("Aksesori tetap kamu miliki walau pet berganti generasi.", size = 12, color = Pal.grey)
        PixelText("Dapatkan koin dari mini-game, hadiah harian, dan pet yang pensiun.", size = 12, color = Pal.grey)
        Spacer(Modifier.height(16.dp))
        }
    }
}

/** Room decorations: the room above shows what is placed right now. */
@Composable
private fun DecorShop(g: Game, onChange: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(200)
            now = System.currentTimeMillis()
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(SCENE_W / SCENE_H.toFloat())
            .pixelBorder()
    ) {
        PetScene(g, now, null, Modifier.fillMaxSize())
    }
    Spacer(Modifier.height(4.dp))
    PixelText(g.message, size = 13, color = Pal.grey)
    Spacer(Modifier.height(8.dp))

    for (slot in DecorSlot.entries) {
        PixelText(
            when (slot) {
                DecorSlot.DINDING -> "Dinding (pilih satu)"
                DecorSlot.KARPET -> "Karpet (pilih satu)"
                DecorSlot.PERABOT -> "Perabot"
            },
            size = 15, color = Color.White,
        )
        Spacer(Modifier.height(4.dp))
        for (d in Decor.entries.filter { it.slot == slot }) {
            val owned = d in g.ownedDecor
            val placed = d in g.placedDecor
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (placed) Color(0xFFFFF0B3) else Pal.panel)
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    PixelText(d.label, size = 15)
                    PixelText(d.desc, size = 11, color = Color(0xFF7A6A8A))
                    PixelText(if (owned) "Sudah punya" else "${d.price} koin", size = 12, color = Color(0xFF7A6A8A))
                }
                when {
                    placed -> PixelButton("Lepas", Pal.pink) { Engine.unplace(g, d); onChange() }
                    owned -> PixelButton("Pasang", Pal.mint) { Engine.place(g, d); onChange() }
                    else -> PixelButton("Beli", Pal.yellow, enabled = g.coins >= d.price) {
                        Engine.buyDecor(g, d); onChange()
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
    PixelText("Dekorasi tetap ada di kamar walau pet berganti generasi.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}

/** Pet name, sound and fast test mode. */
@Composable
fun MoreScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    BackHandler { onBack() }
    var newName by remember { mutableStateOf(g.name) }
    var info by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PixelText("LAINNYA", size = 22, color = Pal.yellow, modifier = Modifier.weight(1f))
            PixelButton("Kembali", Pal.mint) { onBack() }
        }
        Spacer(Modifier.height(12.dp))

        PixelText("NAMA PET", size = 17, color = Pal.yellow)
        PixelText("Ketik nama baru (maksimal ${Engine.NAME_MAX} huruf), lalu tekan Simpan.", size = 12, color = Pal.grey)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .weight(1f)
                    .border(4.dp, Pal.outline)
                    .background(Pal.panel)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                BasicTextField(
                    value = newName,
                    onValueChange = { newName = it.take(Engine.NAME_MAX) },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = Pal.ink),
                    singleLine = true,
                )
            }
            Spacer(Modifier.width(8.dp))
            PixelButton("Simpan", Pal.yellow, enabled = newName.isNotBlank()) {
                val ok = Engine.rename(g, newName)
                Sound.play(if (ok) Sfx.COIN else Sfx.WRONG)
                info = g.message
                if (ok) newName = g.name
                onChange()
            }
        }
        if (info.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            PixelText(info, size = 13, color = Pal.mint)
        }

        Spacer(Modifier.height(18.dp))
        PixelText("SUARA", size = 17, color = Pal.yellow)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelButton(
                if (g.soundOn) "Efek: NYALA" else "Efek: MATI",
                if (g.soundOn) Pal.mint else Pal.grey,
                Modifier.weight(1f),
            ) {
                g.soundOn = !g.soundOn
                Sound.effectsOn = g.soundOn
                Sound.play(Sfx.TAP)
                onChange()
            }
            PixelButton(
                if (g.musicOn) "Musik: NYALA" else "Musik: MATI",
                if (g.musicOn) Pal.mint else Pal.grey,
                Modifier.weight(1f),
            ) {
                g.musicOn = !g.musicOn
                Sound.musicOn = g.musicOn
                if (g.musicOn) Sound.startMusic() else Sound.stopMusic()
                onChange()
            }
        }

        Spacer(Modifier.height(18.dp))
        PixelText("MODE CEPAT (UJI COBA)", size = 17, color = Pal.yellow)
        PixelText(
            "1 menit asli = 1 jam di game. Berguna untuk mencoba pertumbuhan sampai dewasa " +
                "dalam beberapa jam. Status juga turun 60x lebih cepat, jadi rawat lebih sering!",
            size = 12, color = Pal.grey,
        )
        Spacer(Modifier.height(6.dp))
        PixelButton(
            if (g.fastMode) "Mode cepat: NYALA (matikan)" else "Mode cepat: MATI (nyalakan)",
            if (g.fastMode) Pal.pink else Pal.grey,
            Modifier.fillMaxWidth(),
        ) {
            Engine.advance(g)
            g.fastMode = !g.fastMode
            g.message = if (g.fastMode) "Mode cepat menyala: waktu berjalan 60x." else "Mode cepat dimatikan."
            onChange()
        }
        Spacer(Modifier.height(16.dp))
    }
}
