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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.clipToBounds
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
import com.telurku.app.game.Meta
import com.telurku.app.net.Social
import com.telurku.app.notify.Reminders
import kotlinx.coroutines.delay

private enum class Screen { HOME, CATCH, GUESS, JUMP, BLOCKS, CARDS, CRAB, FISH, RUSH, TRACK, KOLEKSI, SHOP, MORE, PRESTASI, MISI, TEMAN, SURAT, TULIS, PUSTAKA }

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
        Social.resume()
        Social.start(applicationContext, game)
    }

    override fun onPause() {
        super.onPause()
        resumed = false
        Store.save(this, game)
        // alarms for news whose time is known (letters, cooking, harvest, sales, trip, hunger)
        Reminders.schedule(applicationContext, game)
        Sound.stopMusic()
        Social.pause()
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
    var room by remember { mutableStateOf(Room.KAMAR) }
    var townTab by remember { mutableStateOf(TOWN_TOKO) }
    BackHandler(enabled = screen != Screen.HOME || room != Room.KAMAR) {
        if (screen != Screen.HOME) screen = Screen.HOME else room = Room.KAMAR
    }

    Box(
        Modifier
            .fillMaxSize()
            .pixelBackdrop()
            .safeDrawingPadding()
    ) {
        when (screen) {
            Screen.HOME -> HomeScreen(g, room, { room = it }, townTab, { townTab = it }, onChange) { s, _ -> screen = s }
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
            Screen.FISH -> FishGame(g) { fish, rare ->
                Engine.advance(g)
                Engine.finishFish(g, fish, rare)
                onChange()
                screen = Screen.HOME
            }
            Screen.RUSH -> RushGame(g) { served, tips ->
                Engine.advance(g)
                Engine.finishRush(g, served, tips)
                onChange()
                screen = Screen.HOME
            }
            Screen.SHOP -> DecorScreen(g, onChange) { screen = Screen.HOME }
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
            Screen.PRESTASI -> AchievementScreen(g, onChange) { screen = Screen.HOME }
            Screen.MISI -> MissionScreen(g, onChange) { screen = Screen.HOME }
            Screen.TEMAN -> FriendsScreen(g, onChange) { screen = Screen.HOME }
            Screen.SURAT -> MailboxScreen(g, onChange) { screen = Screen.HOME }
            Screen.TULIS -> WriteLetterScreen(g, onChange) { screen = Screen.HOME }
            Screen.PUSTAKA -> LibraryScreen(g, onChange) { screen = Screen.HOME }
        }
        if (g.lastLevelUp > 0) {
            val lv = g.lastLevelUp
            InfoDialog(
                "Naik ke Level $lv!",
                listOf("+${Meta.levelReward(lv)} koin") + Meta.unlocksAt(lv).map { "Baru: $it" },
            ) {
                g.lastLevelUp = 0
                onChange()
            }
        }
    }
}

@Composable
private fun HomeScreen(
    g: Game,
    room: Room,
    setRoom: (Room) -> Unit,
    townTab: Int,
    setTownTab: (Int) -> Unit,
    onChange: () -> Unit,
    go: (Screen, Int) -> Unit,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        var lastAdvance = System.currentTimeMillis()
        while (true) {
            delay(60)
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

    Column(Modifier.fillMaxSize()) {
        // header: app name, pet, day / trip countdown, coins and level, then the latest news
        Column(Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PixelText("EGG", size = 26, color = Pal.yellow)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    PixelText(titleLine(g), size = 16, color = Color.White)
                    PixelText(subLine(g, now), size = 13, color = if (g.exploring != null) Pal.yellow else Pal.mint)
                }
                Column(horizontalAlignment = Alignment.End) {
                    PixelText("${g.coins} koin", size = 16, color = Pal.yellow)
                    PixelText("Lv ${Meta.level(g)}", size = 13, color = Pal.mint)
                }
            }
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().background(Color(0xFF3A3150)).padding(horizontal = 8.dp, vertical = 6.dp)) {
                PixelText(g.message, size = 13, color = Color.White)
            }
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF3A3150))) {
                Box(Modifier.fillMaxWidth(Meta.progress(g)).height(4.dp).background(Pal.mint))
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            when (room) {
                Room.KAMAR -> BedroomPanel(g, now, onChange, go)
                Room.DAPUR -> KitchenPanel(g, now, onChange)
                Room.MANDI -> BathPanel(g, now, onChange)
                Room.KEBUN -> GardenPanel(g, now, onChange) { go(Screen.SURAT, 0) }
                Room.KOTA -> TownPanel(g, now, onChange, townTab, setTownTab) { go(Screen.TULIS, 0) }
            }
            Spacer(Modifier.height(12.dp))
        }

        // bottom bar: rooms, then the menu
        Column(Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val ripe = (0 until g.plotsOwned).any { g.plots[it].ready }
                val sold = g.stall.any { it.sold(now) }
                for (r in Room.entries) {
                    val badge = when (r) {
                        Room.KEBUN -> ripe || Social.inbox.any { it.arrived(now) }
                        Room.KOTA -> sold
                        Room.MANDI -> g.clean < 40 && g.stage != Stage.TELUR
                        Room.DAPUR -> g.wish != null || Engine.cookReady(g, now)
                        Room.KAMAR -> g.poops > 0 || g.sick || g.giftBox
                    }
                    PixelButton(r.label, if (room == r) r.color else Color(0xFF8A80A0), Modifier.weight(1f), textSize = 11, padH = 2.dp, badge = badge && room != r) {
                        Sound.play(Sfx.TAP)
                        setRoom(r)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PixelButton("Misi", Pal.orange, Modifier.weight(1f), textSize = 11, padH = 2.dp, badge = Engine.missionsWaiting(g) > 0) {
                    Sound.play(Sfx.TAP); go(Screen.MISI, 0)
                }
                PixelButton("Prestasi", Pal.yellow, Modifier.weight(1f), textSize = 11, padH = 2.dp, badge = Engine.claimable(g) > 0) {
                    Sound.play(Sfx.TAP); go(Screen.PRESTASI, 0)
                }
                val social = Social.requests.isNotEmpty()
                PixelButton("Teman", Pal.mint, Modifier.weight(1f), textSize = 11, padH = 2.dp, badge = social) {
                    Sound.play(Sfx.TAP); go(Screen.TEMAN, 0)
                }
                PixelButton("Pengaturan", Pal.grey, Modifier.weight(1f), textSize = 11, padH = 2.dp) { Sound.play(Sfx.TAP); go(Screen.MORE, 0) }
            }
        }
    }
}

@Composable
private fun BedroomPanel(g: Game, now: Long, onChange: () -> Unit, go: (Screen, Int) -> Unit) {
    var treat by remember { mutableStateOf<Food?>(null) }
    var treatUntil by remember { mutableLongStateOf(0L) }
    var feeding by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var giftText by remember { mutableStateOf("") }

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

    Box(Modifier.fillMaxWidth().pixelBorder()) {
        PetScene(
            g, now, if (now < treatUntil) treat else null,
            Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H.toFloat()),
            onPoop = { act({ Engine.cleanPoop(g) }, Sfx.BATH) },
            onGift = {
                giftText = Meta.openGift(g)
                Sound.play(Sfx.ACHIEVE)
                onChange()
            },
        )
    }
    if (giftText.isNotEmpty()) InfoDialog("Kejutan!", listOf(giftText)) { giftText = "" }
    Spacer(Modifier.height(6.dp))

    val hint = when {
        g.exploring != null -> "Kamar sepi. Lihat ${g.name} di Kota > Jalan2."
        g.giftBox -> "Ada kotak di pintu. Ketuk!"
        g.poops > 0 && !g.asleep -> "Ketuk pup untuk membersihkan."
        else -> ""
    }
    if (hint.isNotEmpty()) {
        Box(Modifier.fillMaxWidth().pixelPanel().padding(8.dp)) {
            PixelText(hint, size = 14, color = Pal.ink)
        }
        Spacer(Modifier.height(6.dp))
    }

    if (g.stage != Stage.TELUR && !g.runaway && !g.retired) {
        PixelText(if (g.sick) "SAKIT" else "Status", size = 14, color = if (g.sick) Pal.pink else Pal.yellow)
        StatBar("Kenyang", g.hunger, Pal.orange)
        StatBar("Senang", g.happy, Pal.pink)
        StatBar("Energi", g.energy, Pal.yellow)
        StatBar("Bersih", g.clean, Pal.blue)
        StatBar("Sehat", g.health, Pal.green)
        g.wish?.let { PixelText("Ingin: ${it.label} (+${Engine.WISH_COINS} koin)", size = 12, color = Pal.mint) }
        Spacer(Modifier.height(8.dp))
    }

    when {
        g.runaway -> {
            PixelButton("Cari jejak ${g.name}", Pal.yellow, Modifier.fillMaxWidth()) { go(Screen.TRACK, 0) }
            Spacer(Modifier.height(8.dp))
            PixelButton("Koleksi", Pal.purple, Modifier.fillMaxWidth()) { go(Screen.KOLEKSI, 0) }
        }
        g.retired -> {
            PixelButton("Terima telur baru", Pal.yellow, Modifier.fillMaxWidth()) {
                Engine.nextEgg(g)
                onChange()
            }
            Spacer(Modifier.height(8.dp))
            PixelButton("Koleksi", Pal.purple, Modifier.fillMaxWidth()) { go(Screen.KOLEKSI, 0) }
        }
        feeding -> {
            PixelText("Mau makan apa?", size = 14, color = Color.White)
            Spacer(Modifier.height(6.dp))
            for (rowFoods in feedable(g).chunked(3)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (f in rowFoods) {
                        val have = g.pantry[f] ?: 0
                        val label = when {
                            have > 0 -> "${f.label}\nstok $have"
                            f.price == 0 -> "${f.label}\ngratis"
                            else -> "${f.label}\n${f.price} koin"
                        }
                        val color = when {
                            g.wish == f -> Pal.yellow
                            have > 0 -> Pal.green
                            f.snack -> Pal.pink
                            else -> Pal.mint
                        }
                        PixelButton(label, color, Modifier.weight(1f), enabled = have > 0 || g.coins >= f.price) {
                            feeding = false
                            act({ Engine.feed(g, f) }, Sfx.EAT, f)
                        }
                    }
                    repeat(3 - rowFoods.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(6.dp))
            }
            PixelButton("Batal", Pal.grey, Modifier.fillMaxWidth()) { feeding = false }
        }
        picking -> {
            PixelText("Main apa?", size = 14, color = Color.White)
            Spacer(Modifier.height(6.dp))
            val lv = Meta.level(g)
            val games = listOf(
                Triple("Tangkap\nBuah", Pal.orange, Screen.CATCH),
                Triple("Tebak\nArah", Pal.blue, Screen.GUESS),
                Triple("Lompat\nBatu", Pal.green, Screen.JUMP),
                Triple("Susun\nBalok", Pal.purple, Screen.BLOCKS),
                Triple("Kartu\nKembar", Pal.yellow, Screen.CARDS),
                Triple("Ketuk\nKepiting", Pal.pink, Screen.CRAB),
                Triple(if (lv >= Meta.FISH_LEVEL) "Mancing\n " else "Mancing\nLv ${Meta.FISH_LEVEL}", Pal.blue, Screen.FISH),
                Triple(if (lv >= Meta.RUSH_LEVEL) "Masak\nKilat" else "Masak\nLv ${Meta.RUSH_LEVEL}", Pal.orange, Screen.RUSH),
            )
            for (rowGames in games.chunked(3)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((label, color, screen) in rowGames) {
                        val open = when (screen) {
                            Screen.FISH -> lv >= Meta.FISH_LEVEL
                            Screen.RUSH -> lv >= Meta.RUSH_LEVEL
                            else -> true
                        }
                        PixelButton(label, color, Modifier.weight(1f), enabled = open) {
                            picking = false
                            Sound.play(Sfx.TAP)
                            go(screen, 0)
                        }
                    }
                    repeat(3 - rowGames.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(8.dp))
            }
            PixelButton("Batal", Pal.grey, Modifier.fillMaxWidth()) { picking = false }
        }
        else -> {
            val egg = g.stage == Stage.TELUR
            val away = g.exploring != null
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelButton("Makan", Pal.orange, Modifier.weight(1f), enabled = !egg && !away) {
                    Sound.play(Sfx.TAP)
                    feeding = true
                }
                PixelButton("Main", Pal.pink, Modifier.weight(1f), enabled = !egg && !away) {
                    Engine.advance(g)
                    if (Engine.canPlay(g)) { Sound.play(Sfx.TAP); picking = true } else { Sound.play(Sfx.WRONG); onChange() }
                }
                PixelButton(if (g.asleep) "Bangun" else "Tidur", Pal.yellow, Modifier.weight(1f), enabled = !egg && !away) {
                    act({ Engine.toggleSleep(g) }, if (g.asleep) Sfx.WAKE else Sfx.SLEEP)
                }
            }
            Spacer(Modifier.height(8.dp))
            if (g.sick) {
                PixelButton("Obat", Pal.green, Modifier.fillMaxWidth(), badge = true) { act({ Engine.medicine(g) }, Sfx.MEDICINE) }
                Spacer(Modifier.height(8.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelButton("Dekorasi", Pal.mint, Modifier.weight(1f), enabled = !away, padH = 2.dp) { Sound.play(Sfx.TAP); go(Screen.SHOP, 0) }
                PixelButton("Buku", Pal.orange, Modifier.weight(1f), padH = 2.dp) { Sound.play(Sfx.TAP); go(Screen.PUSTAKA, 0) }
                PixelButton("Koleksi", Pal.purple, Modifier.weight(1f), padH = 2.dp) { Sound.play(Sfx.TAP); go(Screen.KOLEKSI, 0) }
            }
        }
    }
}

private enum class Room(val label: String, val color: Color) {
    KAMAR("Kamar", Pal.pink),
    DAPUR("Dapur", Pal.orange),
    MANDI("Mandi", Pal.blue),
    KEBUN("Halaman", Pal.green),
    KOTA("Kota", Pal.yellow),
}

private fun titleLine(g: Game): String = when {
    g.stage == Stage.TELUR -> when (g.eggRarity) {
        Rarity.BIASA -> "Telur polos"
        Rarity.JARANG -> "Telur bertotol"
        Rarity.LANGKA -> "Telur berkilau"
        Rarity.SUPER -> "Telur pelangi"
    }
    g.runaway -> "${g.name} kabur!"
    g.stage == Stage.DEWASA && g.form != Form.BIASA -> "${g.name} · ${g.species.label} ${g.form.label}"
    else -> "${g.name} · ${g.species.label} ${g.stage.label}"
}

/** One short line: day, weather (and event); during a trip the only countdown in the app. */
private fun subLine(g: Game, now: Long): String {
    val fast = if (g.fastMode) " · CEPAT" else ""
    if (g.stage == Stage.TELUR) return "Sebentar lagi menetas...$fast"
    g.exploring?.let { return "Di ${it.label} · pulang ${Engine.clock(Engine.tripSecondsLeft(g, now))}" }
    val day = g.ageMinutes / (24 * 60) + 1
    val event = Engine.eventAt(now)?.let { " · ${it.label}" } ?: ""
    val streak = if (g.streak > 1) " · ${g.streak} hari beruntun" else ""
    return "Hari $day · ${Engine.weatherAt(now).label}$event$streak$fast"
}

@Composable
private fun CollectionScreen(g: Game, onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            PixelText("BUKU KOLEKSI", size = 22, color = Pal.yellow)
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

            PixelText("ALBUM", size = 18, color = Pal.yellow)
            Spacer(Modifier.height(4.dp))
            if (g.album.isEmpty()) PixelText("Momen penting pet akan tersimpan di sini.", size = 13, color = Pal.grey)
            for (rowPhotos in g.album.chunked(3)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (ph in rowPhotos) {
                        Column(
                            Modifier.weight(1f).padding(vertical = 3.dp).pixelPanel(Color.White).padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(1f).background(Color(0xFFCDEBFF))) {
                                val px = size.width / 18f
                                drawRect(Color(0xFFC98B5B), androidx.compose.ui.geometry.Offset(0f, 15 * px), androidx.compose.ui.geometry.Size(size.width, 3 * px))
                                drawPetOf(ph.species, ph.stage, ph.form, Rarity.BIASA, px, 0f, px)
                            }
                            PixelText(ph.title, size = 11, center = true)
                            PixelText("Hari ${ph.day}", size = 10, color = Color(0xFF7A6A8A), center = true)
                        }
                    }
                    repeat(3 - rowPhotos.size) { Spacer(Modifier.weight(1f)) }
                }
            }

            Spacer(Modifier.height(12.dp))
            PixelText("KENANGAN", size = 18, color = Pal.yellow)
            Spacer(Modifier.height(4.dp))
            if (g.memories.isEmpty()) {
                PixelText("Pet dewasa yang bertualang tercatat di sini.", size = 13, color = Pal.grey)
            }
            for (m in g.memories) {
                Box(Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp)) {
                    PixelText("${m.name}: ${m.species.label} ${m.form.label}, ${m.days} hari, kini di ${m.destination}.", size = 13)
                }
            }

            Spacer(Modifier.height(12.dp))
            PixelText("CATATAN", size = 18, color = Pal.yellow)
            Spacer(Modifier.height(4.dp))
            val notes = listOf(
                "Generasi ${g.generation} · Level ${Meta.level(g)}",
                "Resep ${g.recipes.size}/${com.telurku.app.game.Recipe.entries.size} · Tema lengkap ${g.themeSets.size}",
                "Tangkap Buah ${g.bestCatch} · Lompat Batu ${g.bestJump}",
                "Susun Balok ${g.bestLines} · Kepiting ${g.bestCrab}",
                "Mancing ${g.bestFish} · Masak Kilat ${g.bestRush}",
            )
            notes.forEach { PixelText("- $it", size = 13, color = Pal.grey) }
            Spacer(Modifier.height(16.dp))
        }
        BackBar(onBack)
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
    Column(modifier.pixelPanel(if (known) Pal.panel else Color(0xFF4A4060)).padding(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(1f)) {
            val px = size.width / 16f
            if (known) {
                drawPetOf(species, stage, form, Rarity.BIASA, 0f, 0f, px)
            } else {
                drawSilhouette(Sprites.forPet(species, stage, form), Color(0xFF2B2140), 0f, 0f, px)
            }
        }
        PixelText(if (known) label else "?", size = 11, center = true, color = if (known) Pal.ink else Color.White)
        Spacer(Modifier.height(2.dp))
    }
}
