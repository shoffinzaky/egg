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
import androidx.compose.ui.window.Dialog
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
import androidx.compose.ui.draw.clipToBounds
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
import com.telurku.app.game.Meta
import com.telurku.app.game.Theme

/** Dekorasi (from the bedroom): decorations for the rooms, and accessories/outfits for the pet. Grouped by theme. */
/** The bottom "Kembali" bar used by full screens. */
@Composable
fun BackBar(onBack: () -> Unit) {
    Box(Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 12.dp, vertical = 8.dp)) {
        PixelButton("Kembali", Pal.mint, Modifier.fillMaxWidth()) { Sound.play(Sfx.TAP); onBack() }
    }
}

/** Header of one theme group: name, level needed, and how much of it is owned. */
@Composable
private fun ThemeHeader(g: Game, t: Theme?) {
    Spacer(Modifier.height(6.dp))
    if (t == null) {
        PixelText("Biasa", size = 16, color = Color.White)
    } else {
        val open = Meta.themeOpen(g, t)
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelText("Tema ${t.label}", size = 16, color = if (open) Pal.yellow else Pal.grey, modifier = Modifier.weight(1f))
            PixelText(
                when {
                    t in g.themeSets -> "LENGKAP"
                    open -> "${Meta.themeOwned(g, t)}/${Meta.themeSize(t)}"
                    else -> "Level ${t.level}"
                },
                size = 12, color = if (t in g.themeSets) Pal.yellow else Pal.grey,
            )
        }
        PixelText(
            t.desc + if (t !in g.themeSets) ". Lengkapi: +${Meta.THEME_BONUS} koin" else "",
            size = 11, color = Pal.grey,
        )
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
internal fun AccessoryShop(g: Game, onChange: () -> Unit) {
    var trying by remember { mutableStateOf<Accessory?>(null) }
    val tried = trying
    val head = if (tried != null && !tried.outfit) tried else g.equipped
    val body = if (tried != null && tried.outfit) tried else g.outfit
    Box(
        Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFE9C7)).padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.clipToBounds().size(140.dp)) {
            val px = size.width / 20f
            val stage = if (g.stage == Stage.TELUR) Stage.BAYI else g.stage
            drawPetOf(g.species, stage, g.form, Rarity.BIASA, 2 * px, 3 * px, px, accessory = head, outfit = body)
        }
    }
    if (tried != null) {
        Spacer(Modifier.height(4.dp))
        PixelText("Mencoba: ${tried.label}", size = 13, color = Pal.yellow)
    }

    val groups: List<Theme?> = listOf<Theme?>(null) + Theme.entries
    for (t in groups) {
        ThemeHeader(g, t)
        for (a in Accessory.entries.filter { it.theme == t }) {
            val owned = a in g.owned
            val wearing = g.equipped == a || g.outfit == a
            val isTrying = tried == a
            val open = Meta.themeOpen(g, a.theme)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (isTrying) Color(0xFFFFF0B3) else if (open || owned) Pal.panel else Color(0xFFE4DCEB))
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    PixelText(a.label + if (a.outfit) " (baju)" else "", size = 15)
                    PixelText(
                        when {
                            wearing -> "Dipakai"
                            owned -> "Sudah punya"
                            !open -> "${a.price} koin - Level ${a.theme?.level}"
                            else -> "${a.price} koin"
                        },
                        size = 12, color = Color(0xFF7A6A8A),
                    )
                }
                if (!owned) {
                    PixelButton(if (isTrying) "Batal" else "Coba", Pal.blue) {
                        Sound.play(Sfx.TAP)
                        trying = if (isTrying) null else a
                    }
                    Spacer(Modifier.width(6.dp))
                }
                when {
                    wearing -> PixelButton("Lepas", Pal.pink) {
                        Engine.takeOff(g, a)
                        onChange()
                    }
                    owned -> PixelButton("Pakai", Pal.mint) {
                        Engine.wear(g, a)
                        onChange()
                    }
                    else -> PixelButton("Beli", Pal.yellow, enabled = open && g.coins >= a.price, locked = !open) {
                        if (Engine.buy(g, a)) {
                            Sound.play(Sfx.BUY)
                            trying = null
                        } else Sound.play(Sfx.WRONG)
                        onChange()
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    PixelText("Topi dan baju bisa dipakai bersamaan.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}

/** Decorations: try any of them on the room first ("Coba"), then buy the ones you like. */
@Composable
internal fun DecorShop(g: Game, onChange: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var room by remember { mutableStateOf(0) }       // 0 bedroom, 1 kitchen, 2 bathroom, 3 front yard
    var trying by remember { mutableStateOf<Decor?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(80)
            now = System.currentTimeMillis()
        }
    }
    val shown: Set<Decor> = g.placedDecor.toMutableSet().also { set ->
        trying?.let { t ->
            if (t.slot.single) set.removeAll { it.slot == t.slot }
            set.add(t)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PixelButton("Kamar", if (room == 0) Pal.mint else Pal.grey, Modifier.weight(1f), textSize = 11, padH = 2.dp) { room = 0; trying = null }
        PixelButton("Dapur", if (room == 1) Pal.mint else Pal.grey, Modifier.weight(1f), textSize = 11, padH = 2.dp) { room = 1; trying = null }
        PixelButton("Mandi", if (room == 2) Pal.mint else Pal.grey, Modifier.weight(1f), textSize = 11, padH = 2.dp) { room = 2; trying = null }
        PixelButton("Halaman", if (room == 3) Pal.mint else Pal.grey, Modifier.weight(1f), textSize = 11, padH = 2.dp) { room = 3; trying = null }
    }
    Spacer(Modifier.height(6.dp))
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        when (room) {
            0 -> PetScene(g, now, null, Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H.toFloat()), placed = shown)
            1 -> Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(KIT_W / KIT_H)) {
                val px = size.width / KIT_W
                drawKitchen(shown, now, px)
                drawStovePot(now, px, emptyList(), -1f)
            }
            2 -> Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(BATH_W / BATH_H)) {
                drawBathPreview(shown, now, size.width / BATH_W)
            }
            else -> Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 34f)) {
                drawFrontYard(g, now, size.width / 64f, false, shown)
            }
        }
    }
    trying?.let {
        Spacer(Modifier.height(4.dp))
        PixelText("Mencoba: ${it.label}", size = 13, color = Pal.yellow)
    }

    val slots = when (room) {
        0 -> listOf(DecorSlot.DINDING, DecorSlot.KARPET, DecorSlot.PERABOT)
        1 -> listOf(DecorSlot.DAPUR)
        2 -> listOf(DecorSlot.MANDI)
        else -> listOf(DecorSlot.RUMAH, DecorSlot.HALAMAN)
    }
    val groups: List<Theme?> = listOf<Theme?>(null) + Theme.entries
    for (t in groups) {
        val items = Decor.entries.filter { it.theme == t && it.slot in slots }
        if (items.isEmpty()) continue
        ThemeHeader(g, t)
        for (d in items) {
            val owned = d in g.ownedDecor
            val placed = d in g.placedDecor
            val open = Meta.themeOpen(g, d.theme)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(
                        when {
                            trying == d -> Color(0xFFDDF3FF)
                            placed -> Color(0xFFFFF0B3)
                            open || owned -> Pal.panel
                            else -> Color(0xFFE4DCEB)
                        }
                    )
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    PixelText(d.label, size = 15)
                    PixelText(
                        when {
                            placed -> "Terpasang"
                            owned -> "Sudah punya"
                            !open -> "${d.price} koin - Level ${d.theme?.level}"
                            else -> "${d.price} koin - ${d.desc}"
                        },
                        size = 11, color = Color(0xFF7A6A8A),
                    )
                }
                if (!owned) {
                    PixelButton(if (trying == d) "Batal" else "Coba", Pal.blue) {
                        Sound.play(Sfx.TAP)
                        trying = if (trying == d) null else d
                    }
                    Spacer(Modifier.width(6.dp))
                }
                when {
                    placed -> PixelButton("Lepas", Pal.pink) { Engine.unplace(g, d); onChange() }
                    owned -> PixelButton("Pasang", Pal.mint) { Engine.place(g, d); onChange() }
                    else -> PixelButton("Beli", Pal.yellow, enabled = open && g.coins >= d.price, locked = !open) {
                        if (Engine.buyDecor(g, d)) {
                            Sound.play(Sfx.BUY)
                            if (trying == d) trying = null
                        } else Sound.play(Sfx.WRONG)
                        onChange()
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    PixelText("Coba dulu, beli kalau suka.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}

/**
 * Arrange decorations right where you are: [room] 0 bedroom, 1 kitchen, 2 bathroom, 3 front yard.
 * Only owned items, with a live preview; buying stays in the Supermarket.
 */
@Composable
fun DecorPicker(g: Game, room: Int, onChange: () -> Unit, onClose: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(80)
            now = System.currentTimeMillis()
        }
    }
    val slots = when (room) {
        0 -> listOf(DecorSlot.DINDING, DecorSlot.KARPET, DecorSlot.PERABOT)
        1 -> listOf(DecorSlot.DAPUR)
        2 -> listOf(DecorSlot.MANDI)
        else -> listOf(DecorSlot.RUMAH, DecorSlot.HALAMAN)
    }
    val title = listOf("Hias Kamar", "Hias Dapur", "Hias Kamar Mandi", "Hias Halaman")[room.coerceIn(0, 3)]
    val shown = g.placedDecor.toSet()
    Dialog(onDismissRequest = onClose) {
        Column(Modifier.fillMaxWidth().pixelPanel().padding(10.dp)) {
            PixelText(title, size = 18)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().pixelBorder()) {
                when (room) {
                    0 -> PetScene(g, now, null, Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H.toFloat()), placed = shown)
                    1 -> Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(KIT_W / KIT_H)) {
                        val px = size.width / KIT_W
                        drawKitchen(shown, now, px)
                        drawStovePot(now, px, emptyList(), -1f)
                    }
                    2 -> Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(BATH_W / BATH_H)) {
                        drawBathPreview(shown, now, size.width / BATH_W)
                    }
                    else -> Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 34f)) {
                        drawFrontYard(g, now, size.width / 64f, false, shown)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            val mine = Decor.entries.filter { it.slot in slots && it in g.ownedDecor }
            Column(Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState())) {
                if (mine.isEmpty()) {
                    PixelText("Belum punya hiasan di sini. Beli di Kota > Supermarket > Dekorasi.", size = 13, color = Color(0xFF7A6A8A))
                }
                for (d in mine) {
                    val placed = d in g.placedDecor
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            .pixelPanel(if (placed) Color(0xFFFFF0B3) else Pal.panel).padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            PixelText(d.label, size = 14)
                            PixelText(
                                if (placed) "Terpasang" else (d.theme?.let { "Tema ${it.label}" } ?: d.slot.label),
                                size = 11, color = Color(0xFF7A6A8A),
                            )
                        }
                        if (placed) PixelButton("Lepas", Pal.pink, textSize = 12, padH = 6.dp) { Engine.unplace(g, d); onChange() }
                        else PixelButton("Pasang", Pal.mint, textSize = 12, padH = 6.dp) { Engine.place(g, d); onChange() }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            PixelButton("Selesai", Pal.yellow, Modifier.fillMaxWidth()) { onClose() }
        }
    }
}

/** Pet name, sound, songs, notifications, cloud backup and the About card. */
@Composable
fun MoreScreen(g: Game, onChange: () -> Unit, onRestore: (Game) -> Unit, onBack: () -> Unit) {
    BackHandler { onBack() }
    var newName by remember { mutableStateOf(g.name) }
    var info by remember { mutableStateOf("") }
    var guide by remember { mutableStateOf(false) }
    if (guide) TutorialDialog(firstTime = false) { guide = false }

    Column(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PixelText("PENGATURAN", size = 22, color = Pal.yellow)
        Spacer(Modifier.height(12.dp))
        PixelButton("Cara Main", Pal.mint, Modifier.fillMaxWidth()) { Sound.play(Sfx.TAP); guide = true }
        Spacer(Modifier.height(12.dp))

        PixelText("NAMA PET", size = 17, color = Pal.yellow)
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
                    decorationBox = { field ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) {
                                if (newName.isEmpty()) PixelText("Nama baru", size = 15, color = Color(0xFFA99FB6))
                                field()
                            }
                            PixelText("${newName.length}/${Engine.NAME_MAX}", size = 12, color = Color(0xFFA99FB6))
                        }
                    },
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
        PixelText("LAGU", size = 17, color = Pal.yellow)
        PixelText("Lengkapi satu tema = lagu baru.", size = 12, color = Pal.grey)
        Spacer(Modifier.height(6.dp))
        val songs: List<Pair<String, String>> =
            listOf("" to "Lagu tenang") + Theme.entries.filter { it in g.themeSets }.map { it.name to it.label }
        for ((key, label) in songs) {
            val on = g.music == key
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (on) Color(0xFFFFF0B3) else Pal.panel)
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelText(label, size = 15, modifier = Modifier.weight(1f))
                PixelButton("Dengar", Pal.blue) { Sound.preview(key) }
                Spacer(Modifier.width(6.dp))
                PixelButton(if (on) "Dipakai" else "Pakai", if (on) Pal.grey else Pal.mint, enabled = !on) {
                    Sound.stopPreview()
                    g.music = key
                    Sound.setMusic(key)
                    Sound.play(Sfx.TAP)
                    onChange()
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Spacer(Modifier.height(6.dp))
        NotifySettings(g, onChange)

        Spacer(Modifier.height(18.dp))
        BackupSettings(g, onChange, onRestore)

        Spacer(Modifier.height(18.dp))
        PixelText("TENTANG", size = 17, color = Pal.yellow)
        Spacer(Modifier.height(6.dp))
        AboutCard()
        Spacer(Modifier.height(16.dp))
    }
    BackBar(onBack)
    }
}
