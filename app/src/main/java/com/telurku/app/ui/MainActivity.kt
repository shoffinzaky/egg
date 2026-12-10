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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import com.telurku.app.game.Feature
import com.telurku.app.net.Backup
import kotlinx.coroutines.delay

private enum class Screen { HOME, CATCH, GUESS, JUMP, BLOCKS, CARDS, CRAB, FISH, RUSH, TRACK, KOLEKSI, MORE, PRESTASI, MISI, TEMAN, SURAT, TULIS, PUSTAKA }

class MainActivity : ComponentActivity() {

    private var game by mutableStateOf(Game(), neverEqualPolicy())

    private val askNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        game = Store.load(this).also { Engine.advance(it) }
        lastSeq = game.messageSeq
        Sound.setMusic(game.music)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            TelurkuUi(game, onChange = { changed() }, onRestore = { restore(it) })
        }
    }

    private var lastStage: Stage? = null
    private var lastSeq = 0

    override fun onResume() {
        super.onResume()
        resumed = true
        Engine.advance(game)
        if (Engine.claimDailyGift(game)) Sound.play(Sfx.COIN)
        changed()
        if (game.musicOn) Sound.startMusic()
        Social.resume()
        Social.start(applicationContext, game)
        // cloud backup at most once an hour, while online (the database goes offline on pause)
        // changed(): saves, and shows the notice when the backup had to make a new code
        Backup.maybeUpload(applicationContext, game) { changed() }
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

    /** Replaces the whole game with one restored from the cloud backup. */
    private fun restore(g: Game) {
        Engine.advance(g)
        g.seenNews = NEWS_KEY
        g.tutorialDone = true
        game = g
        lastSeq = g.messageSeq
        Sound.setMusic(g.music)
        Store.save(this, g)
        Social.start(applicationContext, g)
        // the restore screen already said so (with "catat kode baru" when a new code is needed)
        changed()
    }

    /** Called after the game object was changed in place: check goals, save and redraw. */
    private fun changed() {
        Sound.effectsOn = game.soundOn
        Sound.musicOn = game.musicOn
        if (lastStage == Stage.TELUR && game.stage != Stage.TELUR) Sound.play(Sfx.HATCH)
        lastStage = game.stage
        game.bestHearts = maxOf(game.bestHearts, com.telurku.app.net.SocialStore.bestHearts())
        if (Engine.checkAchievements(game).isNotEmpty()) Sound.play(Sfx.ACHIEVE)
        // v21: the pet's dream came true (after achievements, so its message is the one shown)
        if (Engine.checkDream(game)) Sound.play(Sfx.ACHIEVE)
        // every new message pops up for a moment as the cream notice
        if (game.messageSeq != lastSeq) {
            lastSeq = game.messageSeq
            Toast.show(game.message)
        }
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

/** The four places of the bottom bar. */
private enum class Tab(val label: String, val color: Color) {
    RUMAH("Rumah", Pal.pink),
    HALAMAN("Halaman", Pal.green),
    KOTA("Kota", Pal.yellow),
    TUGAS("Tugas", Pal.orange),
}

/** The three rooms of the house: swipe or tap to move between them. */
private enum class Room(val label: String) {
    KAMAR("Kamar"),
    DAPUR("Dapur"),
    MANDI("Mandi"),
}

@Composable
private fun TelurkuUi(g: Game, onChange: () -> Unit, onRestore: (Game) -> Unit) {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var tab by remember { mutableStateOf(Tab.RUMAH) }
    var room by remember { mutableStateOf(Room.KAMAR) }
    var townTab by remember { mutableStateOf(TOWN_SUPER) }
    BackHandler(enabled = screen != Screen.HOME || tab != Tab.RUMAH || room != Room.KAMAR) {
        when {
            screen != Screen.HOME -> screen = Screen.HOME
            tab != Tab.RUMAH -> tab = Tab.RUMAH
            else -> room = Room.KAMAR
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .pixelBackdrop()
            .safeDrawingPadding()
    ) {
        when (screen) {
            Screen.HOME -> HomeScreen(
                g, tab, { tab = it }, room, { room = it }, townTab, { townTab = it }, onChange,
            ) { s -> screen = s }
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
            Screen.MORE -> MoreScreen(g, onChange, onRestore = { restored ->
                screen = Screen.HOME
                onRestore(restored)
            }) { screen = Screen.HOME }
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
        ToastHost(Modifier.align(Alignment.Center))
        when {
            // first start: a short guide instead of the update notes (nothing is "new" yet)
            !g.tutorialDone -> TutorialDialog(firstTime = true) {
                g.tutorialDone = true
                g.seenNews = NEWS_KEY
                onChange()
            }
            g.lastLevelUp > 0 -> LevelUpDialog(g.lastLevelUp) {
                g.lastLevelUp = 0
                onChange()
            }
            g.seenNews != NEWS_KEY -> WhatsNewDialog {
                g.seenNews = NEWS_KEY
                onChange()
            }
        }
    }
}

/** "Naik ke Level N!": coins, then every feature that just opened with one line on how to use it. */
@Composable
private fun LevelUpDialog(lv: Int, onClose: () -> Unit) {
    val lines = mutableListOf("+${Meta.levelReward(lv)} koin")
    Meta.featuresAt(lv).forEach { lines.add("Baru terbuka: ${it.label}. ${it.desc}") }
    Meta.unlocksAt(lv).forEach { lines.add("Baru: $it") }
    InfoDialog("Naik ke Level $lv!", lines, onClose)
}

@Composable
private fun HomeScreen(
    g: Game,
    tab: Tab,
    setTab: (Tab) -> Unit,
    room: Room,
    setRoom: (Room) -> Unit,
    townTab: Int,
    setTownTab: (Int) -> Unit,
    onChange: () -> Unit,
    go: (Screen) -> Unit,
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
                // a friend's pet just came to play
                Social.guests.firstOrNull { it.until > now && it.id !in g.guestsSeen }?.let { gu ->
                    if (Engine.welcomeGuest(g, gu.id, gu.profile.name, gu.until)) {
                        Sound.play(Sfx.ACHIEVE)
                        com.telurku.app.net.SocialStore.addBond(gu.profile.code, com.telurku.app.net.SocialStore.BOND_VISIT)
                        Social.publishProfile(g)
                    }
                }
                Social.guests.filter { it.until <= now }.forEach { Social.endVisit(it.id) }
                onChange()
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        // header: pet, one short line, coins and settings, then the level bar with the next unlock
        Column(Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    PixelText(titleLine(g), size = 16, color = Color.White)
                    PixelText(subLine(g, now), size = 12, color = if (g.exploring != null) Pal.yellow else Pal.mint)
                }
                CoinText(g.coins, size = 17)
                Spacer(Modifier.width(8.dp))
                GearButton { go(Screen.MORE) }
            }
            Spacer(Modifier.height(6.dp))
            LevelBar(g)
        }

        // the house: three rooms side by side, swipe left or right to move
        var drag by remember { mutableFloatStateOf(0f) }
        // the detector is set up once, so it reads the current room through these
        val roomNow by rememberUpdatedState(room)
        val setRoomNow by rememberUpdatedState(setRoom)
        val swipe = if (tab != Tab.RUMAH) Modifier else Modifier.pointerInput(Unit) {
            detectHorizontalDragGestures(
                onDragStart = { drag = 0f },
                onHorizontalDrag = { _, d -> drag += d },
                onDragEnd = {
                    val step = when {
                        drag < -140f -> 1
                        drag > 140f -> -1
                        else -> 0
                    }
                    drag = 0f
                    if (step != 0) {
                        val next = (roomNow.ordinal + step).coerceIn(0, Room.entries.size - 1)
                        if (next != roomNow.ordinal) { Sound.play(Sfx.TAP); setRoomNow(Room.entries[next]) }
                    }
                },
            )
        }
        // the brush in each room opens its decorations (Dekorasi & Baju level)
        var decorRoom by remember { mutableStateOf<Int?>(null) }
        val decorOpen = Meta.open(g, Feature.GAYA)
        val brush: @Composable () -> Unit = {
            BrushButton(locked = !decorOpen) {
                if (decorOpen) {
                    decorRoom = if (tab == Tab.HALAMAN) 3 else room.ordinal
                } else { Sound.play(Sfx.WRONG); Toast.show(Meta.lockedText(Feature.GAYA)) }
            }
        }
        decorRoom?.let { r -> DecorPicker(g, r, onChange) { decorRoom = null } }
        if (tab == Tab.HALAMAN) {
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp),
                horizontalArrangement = Arrangement.End,
            ) { brush() }
        }
        if (tab == Tab.RUMAH) {
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (r in Room.entries) {
                    val badge = when (r) {
                        Room.KAMAR -> g.poops > 0 || g.giftBox
                        Room.DAPUR -> g.wish != null || Engine.cookReady(g, now) ||
                            (g.hunger < 40 && g.stage != Stage.TELUR && g.exploring == null)
                        Room.MANDI -> (g.clean < 40 || g.sick) && g.stage != Stage.TELUR
                    }
                    PixelButton(
                        r.label, if (room == r) Pal.pink else Color(0xFF8A80A0), Modifier.weight(1f),
                        textSize = 11, padH = 2.dp, badge = badge && room != r,
                    ) { Sound.play(Sfx.TAP); setRoom(r) }
                }
                brush()
            }
        }

        Column(
            Modifier
                .weight(1f)
                .then(swipe)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            when (tab) {
                Tab.RUMAH -> when (room) {
                    Room.KAMAR -> BedroomPanel(g, now, onChange, go, setTab, setRoom)
                    Room.DAPUR -> KitchenPanel(g, now, onChange)
                    Room.MANDI -> BathPanel(g, now, onChange)
                }
                Tab.HALAMAN -> GardenPanel(g, now, onChange) { go(Screen.SURAT) }
                Tab.KOTA -> TownPanel(g, now, onChange, townTab, setTownTab, { go(Screen.TULIS) }, { go(Screen.TEMAN) })
                Tab.TUGAS -> TasksPanel(g, onChange) { go(Screen.PRESTASI) }
            }
            Spacer(Modifier.height(12.dp))
        }

        // bottom bar: four places
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val ripe = (0 until g.plotsOwned).any { g.plots[it].ready }
            val sold = g.stall.any { it.sold(now) }
            for (t in Tab.entries) {
                val badge = when (t) {
                    Tab.RUMAH -> g.poops > 0 || g.giftBox || (g.clean < 40 || g.sick) && g.stage != Stage.TELUR ||
                        Engine.cookReady(g, now) || (g.hunger < 40 && g.stage != Stage.TELUR && g.exploring == null)
                    Tab.HALAMAN -> ripe || Social.inbox.any { it.arrived(now) }
                    Tab.KOTA -> sold || Social.requests.isNotEmpty()
                    Tab.TUGAS -> Engine.missionsWaiting(g) > 0 || Engine.claimable(g) > 0
                }
                PixelButton(
                    t.label, if (tab == t) t.color else Color(0xFF8A80A0), Modifier.weight(1f),
                    textSize = 12, padH = 2.dp, badge = badge && tab != t,
                ) {
                    Sound.play(Sfx.TAP)
                    setTab(t)
                }
            }
        }
    }
}

/** Up to three things worth doing now, each one tap away. */
@Composable
private fun TodayPanel(g: Game, now: Long, go: (Screen) -> Unit, setTab: (Tab) -> Unit, setRoom: (Room) -> Unit) {
    if (g.stage == Stage.TELUR || g.runaway || g.retired) return
    val items = mutableListOf<Pair<String, () -> Unit>>()
    val toKitchen = { setTab(Tab.RUMAH); setRoom(Room.DAPUR) }
    if (g.sick) items.add("${g.name} sakit: obat di Mandi" to { setTab(Tab.RUMAH); setRoom(Room.MANDI) })
    if (Engine.cookReady(g, now)) items.add("Masakan sudah matang" to toKitchen)
    g.wish?.let { items.add("Ingin ${it.label}" to toKitchen) }
    if ((0 until g.plotsOwned).any { g.plots[it].ready }) items.add("Kebun siap panen" to { setTab(Tab.HALAMAN) })
    if (Social.inbox.any { it.arrived(now) }) items.add("Ada surat datang" to { go(Screen.SURAT) })
    if (g.riddle != null && !g.riddleDone) items.add("Teka-teki Rasa menunggu" to { setTab(Tab.TUGAS) })
    if (Engine.missionsWaiting(g) > 0) items.add("Hadiah misi siap" to { setTab(Tab.TUGAS) })
    if (items.isEmpty()) return
    Column(Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFF0B3)).padding(6.dp)) {
        PixelText("Hari ini", size = 13, color = Color(0xFF7A6A8A))
        for ((text, action) in items.take(3)) {
            Row(
                Modifier.fillMaxWidth().clickable { Sound.play(Sfx.TAP); action() }.padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelText("• $text", size = 14, modifier = Modifier.weight(1f))
                PixelText(">", size = 14, color = Color(0xFF7A6A8A))
            }
        }
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun BedroomPanel(
    g: Game,
    now: Long,
    onChange: () -> Unit,
    go: (Screen) -> Unit,
    setTab: (Tab) -> Unit,
    setRoom: (Room) -> Unit,
) {
    var picking by remember { mutableStateOf(false) }
    var giftText by remember { mutableStateOf("") }
    var card by remember { mutableStateOf(false) }

    fun act(block: () -> Boolean, sfx: Sfx) {
        Engine.advance(g)
        val ok = block()
        Sound.play(if (ok) sfx else Sfx.WRONG)
        onChange()
    }

    val guest = Social.guests.firstOrNull { it.until > now }?.profile
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        PetScene(
            g, now, null,
            Modifier.fillMaxWidth().aspectRatio(SCENE_W / SCENE_H.toFloat()),
            guest = guest,
            onPoop = { act({ Engine.cleanPoop(g) }, Sfx.BATH) },
            onGift = {
                giftText = Meta.openGift(g)
                Sound.play(Sfx.ACHIEVE)
                onChange()
            },
            onPet = { if (g.stage != Stage.TELUR) { Sound.play(Sfx.TAP); card = true } },
        )
    }
    if (giftText.isNotEmpty()) InfoDialog("Kejutan!", listOf(giftText)) { giftText = "" }
    if (card) PetCardDialog(g, onCollection = { go(Screen.KOLEKSI) }) { card = false }
    Spacer(Modifier.height(6.dp))

    val hint = when {
        guest != null && g.exploring == null -> "${guest.name} sedang main di sini!"
        g.exploring != null -> "Kamar sepi. Lihat ${g.name} di Kota > Jalan2."
        g.giftBox -> "Ada kotak di pintu. Ketuk!"
        g.poops > 0 && !g.asleep -> "Ketuk pup untuk membersihkan."
        g.stage != Stage.TELUR && g.hunger < 40 && !g.asleep -> "${g.name} lapar. Beri makan di Dapur."
        else -> ""
    }
    // tips pop up for a moment as the cream notice, only when they change
    LaunchedEffect(hint) { if (hint.isNotEmpty()) Toast.show(hint) }

    TodayPanel(g, now, go, setTab, setRoom)

    if (g.stage != Stage.TELUR && !g.runaway && !g.retired) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelText(if (g.sick) "SAKIT" else "Status", size = 14, color = if (g.sick) Pal.pink else Pal.yellow, modifier = Modifier.weight(1f))
            PixelText("Ketuk pet = kartu pet", size = 11, color = Pal.grey)
        }
        g.dream?.let { d ->
            PixelText(
                if (g.dreamDone) "Mimpi terwujud: ${d.label}" else "Mimpi: ${d.label} ${Engine.dreamProgress(g)}/${d.goal}",
                size = 12, color = Pal.mint,
            )
        }
        StatBar("Kenyang", g.hunger, Pal.orange)
        StatBar("Senang", g.happy, Pal.pink)
        StatBar("Energi", g.energy, Pal.yellow)
        StatBar("Bersih", g.clean, Pal.blue)
        StatBar("Sehat", g.health, Pal.green)
        Spacer(Modifier.height(8.dp))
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
        picking -> {
            PixelText("Main apa?", size = 14, color = Color.White)
            Spacer(Modifier.height(6.dp))
            val lv = Meta.level(g)
            val games = listOf(
                Triple("Tangkap\nBuah", 1, Screen.CATCH),
                Triple("Tebak\nArah", 1, Screen.GUESS),
                Triple("Lompat\nBatu", 1, Screen.JUMP),
                Triple("Kartu\nKembar", Meta.CARDS_LEVEL, Screen.CARDS),
                Triple("Mancing\n ", Meta.FISH_LEVEL, Screen.FISH),
                Triple("Susun\nBalok", Meta.BLOCKS_LEVEL, Screen.BLOCKS),
                Triple("Masak\nKilat", Meta.RUSH_LEVEL, Screen.RUSH),
                Triple("Ketuk\nKepiting", Meta.CRAB_LEVEL, Screen.CRAB),
            )
            val colors = listOf(Pal.orange, Pal.blue, Pal.green, Pal.yellow, Pal.blue, Pal.purple, Pal.orange, Pal.pink)
            games.chunked(3).forEachIndexed { r, rowGames ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowGames.forEachIndexed { c, (label, need, screen) ->
                        val open = lv >= need
                        val name = label.substringBefore('\n')
                        PixelButton(
                            if (open) label else "$name\nLv $need",
                            if (open) colors[r * 3 + c] else Color(0xFF8A80A0),
                            Modifier.weight(1f), locked = !open,
                        ) {
                            if (open) {
                                picking = false
                                Sound.play(Sfx.TAP)
                                go(screen)
                            } else {
                                Sound.play(Sfx.WRONG)
                                Toast.show("$name terbuka di Level $need.")
                            }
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
                PixelButton("Main", Pal.pink, Modifier.weight(1f), enabled = !egg && !away) {
                    Engine.advance(g)
                    if (Engine.canPlay(g)) { Sound.play(Sfx.TAP); picking = true } else { Sound.play(Sfx.WRONG); onChange() }
                }
                PixelButton(if (g.asleep) "Bangun" else "Tidur", Pal.yellow, Modifier.weight(1f), enabled = !egg && !away) {
                    act({ Engine.toggleSleep(g) }, if (g.asleep) Sfx.WAKE else Sfx.SLEEP)
                }
                val books = Meta.open(g, Feature.BUKU)
                PixelButton(
                    if (books) "Buku" else "Buku\nLv ${Feature.BUKU.level}",
                    if (books) Pal.orange else Color(0xFF8A80A0), Modifier.weight(1f), locked = !books,
                ) {
                    if (books) { Sound.play(Sfx.TAP); go(Screen.PUSTAKA) }
                    else { Sound.play(Sfx.WRONG); Toast.show(Meta.lockedText(Feature.BUKU)) }
                }
            }
        }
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
    else -> g.name
}

/** "Anak Kucing", "Kucing Remaja", "Naga Bintang": what the pet is, in plain words. */
fun petKind(g: Game): String {
    val s = g.species.label
    return when (g.stage) {
        Stage.TELUR -> "Telur"
        Stage.BAYI -> "Bayi $s"
        Stage.ANAK -> "Anak $s"
        Stage.REMAJA -> "$s Remaja"
        Stage.DEWASA -> if (g.form != Form.BIASA) "$s ${g.form.label}" else "$s Dewasa"
    }
}

/** One short line: kind, day and weather; during a trip the only countdown in the app. */
private fun subLine(g: Game, now: Long): String {
    if (g.stage == Stage.TELUR) return "Segera menetas"
    if (g.exploring != null) return "Di ${Engine.placeText(g)} · ${Engine.clock(Engine.tripSecondsLeft(g, now))}"
    val day = g.ageMinutes / (24 * 60) + 1
    return "${petKind(g)} · Hari $day · ${Engine.weatherAt(now).label}"
}

/** "Lv 3" badge, a block bar to the next level, the XP still needed, and what opens next. */
@Composable
private fun LevelBar(g: Game) {
    val lv = Meta.level(g)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.background(Pal.mint).padding(horizontal = 6.dp, vertical = 1.dp)) {
            PixelText("Lv $lv", size = 12, color = Pal.ink)
        }
        Spacer(Modifier.width(6.dp))
        val fill = Meta.progress(g).coerceIn(0f, 1f)
        Box(
            Modifier
                .weight(1f)
                .height(12.dp)
                .background(Pal.outline)
                .padding(2.dp)
        ) {
            Box(Modifier.fillMaxSize().background(Color(0xFF3A3150)))
            if (fill > 0f) Box(Modifier.fillMaxWidth(fill).height(8.dp).background(Pal.mint))
            if (fill > 0f) Box(Modifier.fillMaxWidth(fill).height(2.dp).background(Color(0x66FFFFFF)))
        }
        Spacer(Modifier.width(6.dp))
        PixelText(if (lv >= Meta.MAX_LEVEL) "MAX" else "${Meta.xpToNext(g)} XP", size = 11, color = Pal.grey)
    }
    Meta.nextUnlock(g)?.let { (name, need) ->
        Spacer(Modifier.height(2.dp))
        PixelText("Berikutnya: $name · Lv $need", size = 11, color = Pal.grey)
    }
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
            PixelText("BUKU KENANGAN", size = 18, color = Pal.yellow)
            Spacer(Modifier.height(4.dp))
            if (g.memories.isEmpty()) {
                PixelText("Pet dewasa yang bertualang tercatat di sini.", size = 13, color = Pal.grey)
            }
            for (m in g.memories) {
                Box(Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp)) {
                    Column {
                        PixelText("${m.name}: ${m.species.label} ${m.form.label}, ${m.days} hari, kini di ${m.destination}.", size = 13)
                        m.dream?.let { d ->
                            PixelText(
                                "Mimpi: ${d.label} · " + if (m.dreamDone) "Terwujud" else "Belum sempat",
                                size = 12, color = if (m.dreamDone) Color(0xFF3E9A52) else Color(0xFF7A6A8A),
                            )
                            if (m.dreamDone) PixelText("\"${d.thanks}\"", size = 12, color = Color(0xFF7A6A8A))
                        }
                    }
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
