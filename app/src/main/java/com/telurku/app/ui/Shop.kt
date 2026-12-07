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
import com.telurku.app.game.Meta
import com.telurku.app.game.Theme

/** Shop: accessories and outfits on the pet, decorations in the room. Grouped by theme. */
@Composable
fun ShopScreen(g: Game, onChange: () -> Unit, initialTab: Int = 0, onBack: () -> Unit) {
    BackHandler { onBack() }
    var tab by remember { mutableStateOf(initialTab) }   // 0 accessories, 1 decor
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PixelText("TOKO", size = 22, color = Pal.yellow, modifier = Modifier.weight(1f))
                PixelText("${g.coins} koin", size = 16, color = Pal.yellow)
            }
            PixelText("Level ${Meta.level(g)}", size = 13, color = Pal.mint)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PixelButton("Aksesori", if (tab == 0) Pal.yellow else Pal.grey, Modifier.weight(1f)) { tab = 0 }
                PixelButton("Dekorasi", if (tab == 1) Pal.yellow else Pal.grey, Modifier.weight(1f)) { tab = 1 }
            }
            Spacer(Modifier.height(8.dp))
            if (tab == 1) DecorShop(g, onChange) else AccessoryShop(g, onChange)
        }
        BackBar(onBack)
    }
}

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
private fun AccessoryShop(g: Game, onChange: () -> Unit) {
    var head by remember { mutableStateOf(g.equipped) }
    var body by remember { mutableStateOf(g.outfit) }
    Box(
        Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFE9C7)).padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(140.dp)) {
            val px = size.width / 20f
            val stage = if (g.stage == Stage.TELUR) Stage.BAYI else g.stage
            drawPetOf(g.species, stage, g.form, Rarity.BIASA, 2 * px, 3 * px, px, accessory = head, outfit = body)
        }
    }
    Spacer(Modifier.height(4.dp))
    PixelText(g.message, size = 13, color = Pal.grey)

    val groups: List<Theme?> = listOf<Theme?>(null) + Theme.entries
    for (t in groups) {
        ThemeHeader(g, t)
        for (a in Accessory.entries.filter { it.theme == t }) {
            val owned = a in g.owned
            val wearing = g.equipped == a || g.outfit == a
            val trying = head == a || body == a
            val open = Meta.themeOpen(g, a.theme)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel(if (trying) Color(0xFFFFF0B3) else if (open || owned) Pal.panel else Color(0xFFE4DCEB))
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
                PixelButton("Coba", Pal.blue, textSize = 13) {
                    Sound.play(Sfx.TAP)
                    if (a.outfit) body = a else head = a
                }
                Spacer(Modifier.width(6.dp))
                when {
                    wearing -> PixelButton("Lepas", Pal.pink, textSize = 13) {
                        Engine.takeOff(g, a)
                        if (body == a) body = null
                        if (head == a) head = null
                        onChange()
                    }
                    owned -> PixelButton("Pakai", Pal.mint, textSize = 13) {
                        Engine.wear(g, a)
                        if (a.outfit) body = a else head = a
                        onChange()
                    }
                    else -> PixelButton("Beli", Pal.yellow, enabled = open && g.coins >= a.price, textSize = 13) {
                        if (Engine.buy(g, a)) {
                            Sound.play(Sfx.BUY)
                            if (a.outfit) body = a else head = a
                        } else Sound.play(Sfx.WRONG)
                        onChange()
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    PixelText("Topi/kacamata dan baju bisa dipakai bersamaan.", size = 12, color = Pal.grey)
    Spacer(Modifier.height(16.dp))
}

/** Decorations: try any of them on the room first ("Coba"), then buy the ones you like. */
@Composable
private fun DecorShop(g: Game, onChange: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var room by remember { mutableStateOf(0) }       // 0 bedroom, 1 kitchen
    var trying by remember { mutableStateOf<Decor?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(80)
            now = System.currentTimeMillis()
        }
    }
    val shown: Set<Decor> = g.placedDecor.toMutableSet().also { set ->
        trying?.let { t ->
            if (t.slot == DecorSlot.DINDING || t.slot == DecorSlot.KARPET) set.removeAll { it.slot == t.slot }
            set.add(t)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PixelButton("Kamar", if (room == 0) Pal.mint else Pal.grey, Modifier.weight(1f)) { room = 0; trying = null }
        PixelButton("Dapur", if (room == 1) Pal.mint else Pal.grey, Modifier.weight(1f)) { room = 1; trying = null }
    }
    Spacer(Modifier.height(6.dp))
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        if (room == 0) {
            PetScene(g, now, null, Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H.toFloat()), placed = shown)
        } else {
            Canvas(Modifier.fillMaxWidth().aspectRatio(KIT_W / KIT_H)) {
                val px = size.width / KIT_W
                drawKitchen(shown, now, px)
                drawStovePot(now, px, emptyList(), -1f)
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Box(Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFF0B3)).padding(6.dp)) {
        val t = trying
        PixelText(if (t != null) "Mencoba: ${t.label}" else g.message, size = 13)
    }

    val slots = if (room == 0) listOf(DecorSlot.DINDING, DecorSlot.KARPET, DecorSlot.PERABOT) else listOf(DecorSlot.DAPUR)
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
                    PixelButton(if (trying == d) "Batal" else "Coba", Pal.blue, textSize = 13) {
                        Sound.play(Sfx.TAP)
                        trying = if (trying == d) null else d
                    }
                    Spacer(Modifier.width(6.dp))
                }
                when {
                    placed -> PixelButton("Lepas", Pal.pink, textSize = 13) { Engine.unplace(g, d); onChange() }
                    owned -> PixelButton("Pasang", Pal.mint, textSize = 13) { Engine.place(g, d); onChange() }
                    else -> PixelButton("Beli", Pal.yellow, enabled = open && g.coins >= d.price, textSize = 13) {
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

/** Pet name, sound and fast test mode. */
@Composable
fun MoreScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    BackHandler { onBack() }
    var newName by remember { mutableStateOf(g.name) }
    var info by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PixelText("LAINNYA", size = 22, color = Pal.yellow)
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
        PixelText("MODE CEPAT (UJI COBA)", size = 17, color = Pal.yellow)
        PixelText("1 menit = 1 jam di game. Status juga turun lebih cepat.", size = 12, color = Pal.grey)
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
    BackBar(onBack)
    }
}
