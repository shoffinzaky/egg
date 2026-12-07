package com.telurku.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.telurku.app.game.Engine
import com.telurku.app.game.Food
import com.telurku.app.game.Form
import com.telurku.app.game.Place
import com.telurku.app.game.Game
import com.telurku.app.game.Rarity
import com.telurku.app.game.Species
import com.telurku.app.game.Stage
import com.telurku.app.game.Store
import kotlinx.coroutines.delay

private enum class Screen { HOME, CATCH, GUESS, JUMP, BLOCKS, CARDS, CRAB, TRACK, KOLEKSI, SHOP, MORE, KEBUN, MASAK, PRESTASI }

class MainActivity : ComponentActivity() {

    private var game by mutableStateOf(Game(), neverEqualPolicy())

    private val askNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        game = Store.load(this).also { Engine.advance(it) }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            TelurkuUi(game, onChange = { changed() })
        }
    }

    private var lastStage: Stage? = null

    override fun onResume() {
        super.onResume()
        resumed = true
        Engine.advance(game)
        if (Engine.claimDailyGift(game)) Sound.play(Sfx.COIN)
        changed()
        if (game.musicOn) Sound.startMusic()
    }

    override fun onPause() {
        super.onPause()
        resumed = false
        Store.save(this, game)
        Sound.stopMusic()
    }

    /** Called after the game object was changed in place: check goals, save and redraw. */
    private fun changed() {
        Sound.effectsOn = game.soundOn
        Sound.musicOn = game.musicOn
        if (lastStage == Stage.TELUR && game.stage != Stage.TELUR) Sound.play(Sfx.HATCH)
        lastStage = game.stage
        if (Engine.checkAchievements(game).isNotEmpty()) Sound.play(Sfx.ACHIEVE)
        Store.save(this, game)
        game = game
    }

    companion object {
        /** False while the app is in the background, so screens stop running the clock
         *  (the time away is caught up on return, which lets the pet rest). */
        @Volatile
        var resumed = false
    }
}

@Composable
private fun TelurkuUi(g: Game, onChange: () -> Unit) {
    var screen by remember { mutableStateOf(Screen.HOME) }
    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }

    Box(
        Modifier
            .fillMaxSize()
            .pixelBackdrop()
            .safeDrawingPadding()
    ) {
        when (screen) {
            Screen.HOME -> HomeScreen(g, onChange) { screen = it }
            Screen.CATCH -> CatchGame(g) { caught ->
                Engine.advance(g)
                Engine.finishCatch(g, caught)
                onChange()
                screen = Screen.HOME
            }
            Screen.GUESS -> GuessGame(g) { correct, rounds ->
                Engine.advance(g)
                Engine.finishGuess(g, correct, rounds)
                onChange()
                screen = Screen.HOME
            }
            Screen.JUMP -> JumpGame(g) { jumped ->
                Engine.advance(g)
                Engine.finishJump(g, jumped)
                onChange()
                screen = Screen.HOME
            }
            Screen.BLOCKS -> BlocksGame(g) { lines ->
                Engine.advance(g)
                Engine.finishBlocks(g, lines)
                onChange()
                screen = Screen.HOME
            }
            Screen.CARDS -> CardsGame(g) { pairs, moves, all ->
                Engine.advance(g)
                Engine.finishCards(g, pairs, moves, all)
                onChange()
                screen = Screen.HOME
            }
            Screen.CRAB -> CrabGame(g) { hits ->
                Engine.advance(g)
                Engine.finishCrab(g, hits)
                onChange()
                screen = Screen.HOME
            }
            Screen.SHOP -> ShopScreen(g, onChange) { screen = Screen.HOME }
            Screen.MASAK -> KitchenScreen(g, onChange) { screen = Screen.HOME }
            Screen.MORE -> MoreScreen(g, onChange) { screen = Screen.HOME }
            Screen.TRACK -> TrackGame(
                g,
                onFound = {
                    Engine.bringBack(g)
                    onChange()
                    screen = Screen.HOME
                },
                onCancel = { screen = Screen.HOME },
            )
            Screen.KOLEKSI -> CollectionScreen(g) { screen = Screen.HOME }
            Screen.KEBUN -> GardenScreen(g, onChange) { screen = Screen.HOME }
            Screen.PRESTASI -> AchievementScreen(g) { screen = Screen.HOME }
        }
    }
}

@Composable
private fun HomeScreen(g: Game, onChange: () -> Unit, go: (Screen) -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var treat by remember { mutableStateOf<Food?>(null) }
    var treatUntil by remember { mutableLongStateOf(0L) }
    var feeding by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var tripping by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var lastAdvance = System.currentTimeMillis()
        while (true) {
            delay(100)
            if (!MainActivity.resumed) continue
            now = System.currentTimeMillis()
            val tripOver = g.exploring != null && now >= g.tripEndsAt
            if (now - lastAdvance > 5_000 || tripOver) {
                lastAdvance = now
                Engine.advance(g)
                if (tripOver && g.exploring == null) Sound.play(Sfx.COIN)
                onChange()
            }
        }
    }

    fun act(block: () -> Boolean, sfx: Sfx, show: Food? = null) {
        Engine.advance(g)
        val ok = block()
        Sound.play(if (ok) sfx else Sfx.WRONG)
        if (ok && show != null) {
            treat = show
            treatUntil = System.currentTimeMillis() + 1_800
        }
        onChange()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PixelText("TELURKU", size = 24, color = Pal.yellow, modifier = Modifier.weight(1f))
            PixelText("${g.coins} koin", size = 15, color = Pal.yellow)
        }
        Spacer(Modifier.height(4.dp))
        PixelText(titleLine(g), size = 16, color = Color.White)
        PixelText(subLine(g, now), size = 13, color = Pal.mint)
        val event = Engine.eventAt(now)
        PixelText(
            "Cuaca: ${Engine.weatherAt(now).label}" + (event?.let { " | ${it.label}!" } ?: ""),
            size = 13,
            color = Pal.yellow,
        )
        if (g.fastMode) PixelText("MODE CEPAT menyala (1 menit = 1 jam)", size = 12, color = Pal.pink)
        Spacer(Modifier.height(8.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(SCENE_W / SCENE_H.toFloat())
                .pixelBorder()
        ) {
            PetScene(g, now, if (now < treatUntil) treat else null, Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(8.dp))

        Box(Modifier.fillMaxWidth().pixelPanel().padding(8.dp)) {
            val out = g.exploring
            val shown = if (out != null && !g.runaway && !g.retired) {
                "${g.name} sedang menjelajah ${out.label}... Pulang dalam ${Engine.clock(Engine.tripSecondsLeft(g, now))}."
            } else g.message
            PixelText(shown, size = 14, color = Pal.ink)
        }
        Spacer(Modifier.height(8.dp))

        if (g.stage != Stage.TELUR && !g.runaway && !g.retired) {
            StatBar("Kenyang", g.hunger, Pal.orange)
            StatBar("Senang", g.happy, Pal.pink)
            StatBar("Energi", g.energy, Pal.yellow)
            StatBar("Bersih", g.clean, Pal.blue)
            StatBar("Sehat", g.health, Pal.green)
            Spacer(Modifier.height(10.dp))
        }

        when {
            g.runaway -> {
                PixelButton("Cari jejak ${g.name}", Pal.yellow, Modifier.fillMaxWidth()) { go(Screen.TRACK) }
                Spacer(Modifier.height(8.dp))
                PixelButton("Koleksi", Pal.purple, Modifier.fillMaxWidth()) { go(Screen.KOLEKSI) }
            }
            g.retired -> {
                PixelButton("Terima telur baru", Pal.yellow, Modifier.fillMaxWidth()) {
                    Engine.nextEgg(g)
                    onChange()
                }
                Spacer(Modifier.height(8.dp))
                PixelButton("Koleksi", Pal.purple, Modifier.fillMaxWidth()) { go(Screen.KOLEKSI) }
            }
            feeding -> {
                PixelText("Mau kasih makan apa? (koin: ${g.coins})", size = 14, color = Color.White)
                Spacer(Modifier.height(6.dp))
                val foods = Food.entries.filter { it.buyable || (g.pantry[it] ?: 0) > 0 }
                for (rowFoods in foods.chunked(3)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (f in rowFoods) {
                            val label = when {
                                !f.buyable -> "${f.label}\nstok ${g.pantry[f] ?: 0}"
                                f.price == 0 -> "${f.label}\ngratis"
                                else -> "${f.label}\n${f.price} koin"
                            }
                            val color = when {
                                !f.buyable -> Pal.green
                                f.snack -> Pal.pink
                                else -> Pal.mint
                            }
                            PixelButton(label, color, Modifier.weight(1f), enabled = !f.buyable || g.coins >= f.price) {
                                feeding = false
                                act({ Engine.feed(g, f) }, Sfx.EAT, f)
                            }
                        }
                        if (rowFoods.size < 3) {
                            PixelButton("Batal", Pal.grey, Modifier.weight((3 - rowFoods.size).toFloat())) { feeding = false }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            tripping -> {
                PixelText("Jalan-jalan ke mana?", size = 14, color = Color.White)
                Spacer(Modifier.height(6.dp))
                for (place in Place.entries) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            PixelText(place.label, size = 15)
                            PixelText(place.desc, size = 11, color = Color(0xFF7A6A8A))
                            PixelText("${place.minutes} menit | energi -${place.energy}", size = 11, color = Color(0xFF7A6A8A))
                        }
                        PixelButton("Pergi", Pal.yellow) {
                            tripping = false
                            act({ Engine.startTrip(g, place) }, Sfx.TRIP)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                PixelButton("Batal", Pal.grey, Modifier.fillMaxWidth()) { tripping = false }
            }
            picking -> {
                PixelText("Main apa?", size = 14, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("Tangkap\nBuah", Pal.orange, Modifier.weight(1f)) { picking = false; Sound.play(Sfx.TAP); go(Screen.CATCH) }
                    PixelButton("Tebak\nArah", Pal.blue, Modifier.weight(1f)) { picking = false; Sound.play(Sfx.TAP); go(Screen.GUESS) }
                    PixelButton("Lompat\nBatu", Pal.green, Modifier.weight(1f)) { picking = false; Sound.play(Sfx.TAP); go(Screen.JUMP) }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("Susun\nBalok", Pal.purple, Modifier.weight(1f)) { picking = false; Sound.play(Sfx.TAP); go(Screen.BLOCKS) }
                    PixelButton("Kartu\nKembar", Pal.yellow, Modifier.weight(1f)) { picking = false; Sound.play(Sfx.TAP); go(Screen.CARDS) }
                    PixelButton("Ketuk\nKepiting", Pal.pink, Modifier.weight(1f)) { picking = false; Sound.play(Sfx.TAP); go(Screen.CRAB) }
                }
                Spacer(Modifier.height(8.dp))
                PixelButton("Batal", Pal.grey, Modifier.fillMaxWidth()) { picking = false }
            }
            else -> {
                val egg = g.stage == Stage.TELUR
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("Makan", Pal.orange, Modifier.weight(1f), enabled = !egg) {
                        Sound.play(Sfx.TAP)
                        if (g.exploring != null) act({ Engine.feed(g, Food.NASI) }, Sfx.EAT) else feeding = true
                    }
                    PixelButton("Main", Pal.pink, Modifier.weight(1f), enabled = !egg) {
                        Engine.advance(g)
                        if (Engine.canPlay(g)) { Sound.play(Sfx.TAP); picking = true } else { Sound.play(Sfx.WRONG); onChange() }
                    }
                    PixelButton("Mandi", Pal.blue, Modifier.weight(1f), enabled = !egg) { act({ Engine.bathe(g) }, Sfx.BATH) }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton(if (g.asleep) "Bangun" else "Tidur", Pal.yellow, Modifier.weight(1f), enabled = !egg) {
                        act({ Engine.toggleSleep(g) }, if (g.asleep) Sfx.WAKE else Sfx.SLEEP)
                    }
                    PixelButton("Obat", Pal.green, Modifier.weight(1f), enabled = !egg) { act({ Engine.medicine(g) }, Sfx.MEDICINE) }
                    PixelButton("Toko", Pal.mint, Modifier.weight(1f)) { Sound.play(Sfx.TAP); go(Screen.SHOP) }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("Kebun", Pal.green, Modifier.weight(1f)) { Sound.play(Sfx.TAP); go(Screen.KEBUN) }
                    PixelButton("Jalan2", Pal.orange, Modifier.weight(1f), enabled = !egg) {
                        Engine.advance(g)
                        if (g.exploring != null) act({ Engine.startTrip(g, Place.PANTAI) }, Sfx.TRIP)
                        else { Sound.play(Sfx.TAP); tripping = true }
                    }
                    PixelButton("Prestasi", Pal.yellow, Modifier.weight(1f)) { Sound.play(Sfx.TAP); go(Screen.PRESTASI) }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("Masak", Pal.orange, Modifier.weight(1f)) { Sound.play(Sfx.TAP); go(Screen.MASAK) }
                    PixelButton("Koleksi", Pal.purple, Modifier.weight(1f)) { Sound.play(Sfx.TAP); go(Screen.KOLEKSI) }
                    PixelButton("Lainnya", Pal.grey, Modifier.weight(1f)) { Sound.play(Sfx.TAP); go(Screen.MORE) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun titleLine(g: Game): String = when {
    g.stage == Stage.TELUR -> when (g.eggRarity) {
        Rarity.BIASA -> "Telur polos"
        Rarity.JARANG -> "Telur bertotol"
        Rarity.LANGKA -> "Telur berkilau"
        Rarity.SUPER -> "Telur pelangi"
    }
    g.runaway -> "${g.name} kabur!"
    g.stage == Stage.DEWASA && g.form != Form.BIASA -> "${g.name} - ${g.species.label} ${g.form.label}"
    else -> "${g.name} - ${g.species.label} ${g.stage.label}"
}

private fun subLine(g: Game, now: Long): String {
    if (g.stage == Stage.TELUR) return "Sebentar lagi menetas..."
    g.exploring?.let { return "Di ${it.label} | pulang dalam ${Engine.clock(Engine.tripSecondsLeft(g, now))}" }
    val days = g.ageMinutes / (24 * 60)
    val hours = (g.ageMinutes / 60) % 24
    return "Umur $days hari $hours jam | Sifat: ${g.trait.label}"
}

@Composable
private fun CollectionScreen(g: Game, onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PixelText("BUKU KOLEKSI", size = 22, color = Pal.yellow, modifier = Modifier.weight(1f))
            PixelButton("Kembali", Pal.mint) { onBack() }
        }
        Spacer(Modifier.height(10.dp))

        for (sp in Species.entries) {
            val known = sp.name in g.discovered
            PixelText(
                if (known) "${sp.label} (${sp.rarity.label})" else "??? (${sp.rarity.label})",
                size = 15,
                color = Color.White,
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CollectionCell(sp, Stage.BAYI, Form.BIASA, known, "Bayi", Modifier.weight(1f))
                for (f in Form.entries) {
                    CollectionCell(sp, Stage.DEWASA, f, "${sp.name}:${f.name}" in g.discovered, f.label, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        PixelText("KENANGAN", size = 18, color = Pal.yellow)
        Spacer(Modifier.height(4.dp))
        if (g.memories.isEmpty()) {
            PixelText("Belum ada. Pet yang sudah dewasa akan berangkat bertualang dan tercatat di sini.", size = 13, color = Pal.grey)
        }
        for (m in g.memories) {
            Box(Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp)) {
                PixelText(
                    "${m.name}: ${m.species.label} ${m.form.label}, sifat ${m.trait.label}. Dirawat ${m.days} hari, lalu bertualang ke ${m.destination}.",
                    size = 13,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        PixelText("PANDUAN", size = 18, color = Pal.yellow)
        Spacer(Modifier.height(4.dp))
        val tips = listOf(
            "Waktu tetap berjalan walau aplikasi ditutup.",
            "Cuaca berganti tiap 3 jam. Saat hujan pet lebih cepat murung (kecuali yang Ceria); saat cerah lebih awet senang.",
            "Dekorasi di Toko: Kasur Empuk mempercepat tidur, Pot Tanaman bikin kamar lambat kotor, Bola Mainan bikin senang lebih awet.",
            "Event: akhir pekan hadiah harian dobel, Desember bulan liburan, 1 Januari dan 17 Agustus hadiah 100 koin.",
            "Ada telur pelangi super langka. Rawat pet dengan baik supaya peluangnya naik!",
            "Kebun: tanam benih, siram, lalu panen. Hasilnya masuk Dapur dan bisa jadi makanan gratis.",
            "Jalan2: pet pergi ke Pantai, Hutan, atau Gunung dan pulang membawa koin, makanan, kadang harta langka.",
            "Prestasi: selesaikan tantangan untuk hadiah koin.",
            "Saat tidur (lampu mati), status tidak turun dan energi cepat pulih.",
            "Kalau HP ditinggal (aplikasi ditutup), pet ikut beristirahat: energinya pelan-pelan naik.",
            "Masak: ubah hasil kebun jadi masakan. Tiap masakan punya kenyang dan senang sendiri.",
            "Toko tab Jual: jual hasil panen dan masakan untuk koin.",
            "Ganti nama pet di menu Lainnya.",
            "Pup yang dibiarkan bikin kotor dan bisa sakit.",
            "Kalau lapar atau sedih terlalu lama (12 jam), dia kabur. Cari jejaknya untuk membawanya pulang.",
            "Wujud dewasa tergantung perawatan: rajin = Bintang, kebanyakan kue = Gembul.",
            "Setelah sekitar 13 hari dia bertualang. Makin baik perawatannya, makin besar peluang telur berikutnya langka.",
            "Koin didapat dari mini-game, hadiah harian (sekali sehari), dan pet yang pensiun.",
            "Rekor Tangkap Buah: ${g.bestCatch} | Rekor Lompat Batu: ${g.bestJump}",
            "Rekor Susun Balok: ${g.bestLines} baris | Rekor Kepiting: ${g.bestCrab}",
            "Generasi sekarang: ${g.generation}",
        )
        tips.forEach { PixelText("- $it", size = 13, color = Pal.grey) }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CollectionCell(
    species: Species,
    stage: Stage,
    form: Form,
    known: Boolean,
    label: String,
    modifier: Modifier,
) {
    Column(modifier.pixelPanel(if (known) Pal.panel else Color(0xFF4A4060)), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.padding(4.dp).size(56.dp)) {
            val px = size.width / 16f
            if (known) {
                drawPetOf(species, stage, form, Rarity.BIASA, 0f, 0f, px)
            } else {
                drawSilhouette(Sprites.forPet(species, stage, form), Color(0xFF2B2140), 0f, 0f, px)
            }
        }
        PixelText(if (known) label else "?", size = 11, center = true)
    }
}
