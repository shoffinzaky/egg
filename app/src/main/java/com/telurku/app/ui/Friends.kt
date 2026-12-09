package com.telurku.app.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.telurku.app.game.Accessory
import com.telurku.app.game.Engine
import com.telurku.app.game.Food
import com.telurku.app.game.Form
import com.telurku.app.game.Game
import com.telurku.app.game.Meta
import com.telurku.app.game.Rarity
import com.telurku.app.game.Species
import com.telurku.app.game.Stage
import com.telurku.app.net.Friend
import com.telurku.app.net.Letter
import com.telurku.app.net.Mail
import com.telurku.app.net.Profile
import com.telurku.app.net.Social
import com.telurku.app.net.SocialStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random



/** Friends: my code, add by code, requests, the friend list and the mailbox. */
@Composable
fun FriendsScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var note by remember { mutableStateOf("") }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        Social.start(ctx, g)
        Social.refreshProfiles()
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            FriendList(g, now, note) { note = it }
            Spacer(Modifier.height(16.dp))
        }
        BackBar { onBack() }
    }
}

@Composable
private fun FriendList(
    g: Game,
    now: Long,
    note: String,
    setNote: (String) -> Unit,
) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var options by remember { mutableStateOf<Friend?>(null) }
    val online = Social.status == Social.Status.ONLINE

    PixelText("TEMAN", size = 22, color = Pal.yellow)
    Spacer(Modifier.height(6.dp))
    when (Social.status) {
        Social.Status.ONLINE -> Unit
        Social.Status.ERROR -> Row(verticalAlignment = Alignment.CenterVertically) {
            PixelText("Tidak tersambung. Cek internet.", size = 13, color = Pal.pink, modifier = Modifier.weight(1f))
            PixelButton("Coba lagi", Pal.mint) { Social.start(ctx, g) }
        }
        else -> PixelText("Menyambung ke internet...", size = 13, color = Pal.grey)
    }
    Spacer(Modifier.height(6.dp))

    // my code, to share once over WhatsApp
    Column(Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFF0B3)).padding(8.dp)) {
        PixelText("Kode kamu", size = 12, color = Color(0xFF7A6A8A))
        PixelText(Social.myCode.ifEmpty { "..." }, size = 19)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PixelButton("Bagikan", Pal.mint, Modifier.weight(1f), enabled = Social.myCode.isNotEmpty()) {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Ayo berteman di egg! Kodeku: ${Social.myCode}")
                }
                ctx.startActivity(Intent.createChooser(send, "Bagikan kode"))
            }
            PixelButton("Salin", Pal.blue, Modifier.weight(1f), enabled = Social.myCode.isNotEmpty()) {
                clipboard.setText(AnnotatedString(Social.myCode))
                setNote("Kode disalin.")
            }
        }
    }
    Spacer(Modifier.height(8.dp))

    // add a friend by code
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .weight(1f)
                .border(3.dp, Pal.outline)
                .background(Pal.panel)
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = code,
                onValueChange = { code = it.take(14) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = Pal.ink),
                singleLine = true,
                decorationBox = { field ->
                    Box {
                        if (code.isEmpty()) PixelText("Kode teman", size = 15, color = Color(0xFFA99FB6))
                        field()
                    }
                },
            )
        }
        Spacer(Modifier.width(6.dp))
        PixelButton("Tambah", Pal.yellow, enabled = online && code.isNotBlank()) {
            scope.launch {
                val msg = Social.addFriend(code)
                setNote(msg)
                if (msg.startsWith("Permintaan") || msg.startsWith("Sekarang")) code = ""
            }
        }
    }
    if (note.isNotEmpty()) {
        Spacer(Modifier.height(4.dp))
        PixelText(note, size = 13, color = Color.White)
    }
    Spacer(Modifier.height(8.dp))

    if (Social.requests.isNotEmpty()) {
        PixelText("Ingin berteman", size = 16, color = Pal.yellow)
        for (r in Social.requests.toList()) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel(Color(0xFFFFF0B3)).padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    PixelText(r.name.ifEmpty { "?" }, size = 15)
                    PixelText(r.code, size = 11, color = Color(0xFF7A6A8A))
                }
                PixelButton("Terima", Pal.green) {
                    scope.launch {
                        if (Social.accept(r.uid)) {
                            SocialStore.addBond(r.code, 1)
                            SocialStore.save(ctx)
                            setNote("Sekarang kamu berteman dengan ${r.name}!")
                        } else setNote("Gagal. Coba lagi.")
                    }
                }
                Spacer(Modifier.width(6.dp))
                PixelButton("Tolak", Pal.grey) { Social.decline(r.uid) }
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    PixelText("Daftar teman (${Social.friends.size})", size = 16, color = Pal.yellow)
    if (Social.friends.isNotEmpty()) PixelText("Kirim surat di Kota > Kantor Pos.", size = 12, color = Pal.grey)
    if (Social.friends.isEmpty()) {
        PixelText("Belum ada teman. Bagikan kodemu, atau masukkan kode teman.", size = 13, color = Pal.grey)
    }
    for (f in Social.friends.toList()) {
        FriendCard(f, now) { options = f }
    }
    options?.let { f -> FriendOptions(f) { options = null } }
}

@Composable
private fun FriendCard(f: Friend, now: Long, onMore: () -> Unit) {
    val p = f.profile
    val incoming = Social.inbox.count { it.from == f.uid }
    val travelling = SocialStore.sent.firstOrNull { p != null && it.otherCode == p.code && it.arriveAt > now }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(70.dp).pixelBorder()) {
            Canvas(Modifier.clipToBounds().fillMaxSize().background(Color(0xFFCDEBFF))) {
                if (p != null) {
                    val px = size.width / 20f
                    drawRect(Color(0xFFC98B5B), Offset(0f, 17 * px), Size(size.width, 3 * px))
                    drawProfilePet(p, 2 * px, 2 * px, px)
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            PixelText(p?.name?.ifEmpty { "?" } ?: "Memuat...", size = 15)
            if (p != null) PixelText(petLine(p), size = 11, color = Color(0xFF7A6A8A))
            val code = p?.code ?: ""
            val h = SocialStore.hearts(code)
            PixelText("♥".repeat(h) + "♡".repeat(5 - h) + " " + SocialStore.title(code), size = 13, color = Color(0xFFE84A5F))
            val next = SocialStore.toNextHeart(code)
            if (next > 0) PixelText("Surat & main bareng = hati naik", size = 10, color = Color(0xFF7A6A8A))
            when {
                incoming > 0 -> PixelText("Ada surat di kotak surat", size = 11, color = Color(0xFF3E9A52))
                travelling != null -> PixelText(
                    "Suratmu tiba ${Engine.clock((travelling.arriveAt - now) / 1000)}",
                    size = 11, color = Color(0xFF7A6A8A),
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            PixelButton("Atur", Pal.grey) { onMore() }
        }
    }
}

@Composable
private fun FriendOptions(f: Friend, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose) {
        Column(Modifier.fillMaxWidth().pixelPanel().padding(12.dp)) {
            PixelText(f.profile?.name ?: "Teman", size = 18)
            Spacer(Modifier.height(4.dp))
            PixelText("Blokir: dia tidak bisa kirim surat atau minta berteman lagi.", size = 12, color = Color(0xFF7A6A8A))
            Spacer(Modifier.height(10.dp))
            PixelButton("Hapus teman", Pal.orange, Modifier.fillMaxWidth()) { Social.removeFriend(f.uid, false); onClose() }
            Spacer(Modifier.height(6.dp))
            PixelButton("Blokir", Pal.pink, Modifier.fillMaxWidth()) { Social.removeFriend(f.uid, true); onClose() }
            Spacer(Modifier.height(6.dp))
            PixelButton("Batal", Pal.grey, Modifier.fillMaxWidth()) { onClose() }
        }
    }
}

/** Opens a letter that arrived: keep it here, give the gift, remove it from the server. */
internal fun openMail(g: Game, m: Mail): Letter {
    val giftText = claimGift(g, m.gift)
    val l = Letter(m.id, m.fromName, m.fromCode, m.text, m.sticker, m.gift, m.sentAt, m.arriveAt)
    SocialStore.keep(SocialStore.received, l)
    SocialStore.addBond(m.fromCode, SocialStore.BOND_LETTER)
    Social.removeMail(m.id)
    Meta.addXp(g, 2)
    g.message = "Surat dari ${m.fromName} dibuka.$giftText"
    return l
}

internal fun claimGift(g: Game, gift: String): String {
    val parts = gift.split(":")
    return when (parts.getOrNull(0)) {
        "COIN" -> {
            val n = (parts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, 50)
            g.coins += n
            " Hadiah +$n koin!"
        }
        "FOOD" -> {
            val f = Food.entries.firstOrNull { it.name == parts.getOrNull(1) } ?: return ""
            val n = (parts.getOrNull(2)?.toIntOrNull() ?: 1).coerceIn(1, 3)
            Engine.give(g, f, n)
            " Hadiah $n ${f.label}!"
        }
        else -> ""
    }
}

internal fun giftLabel(gift: String): String? {
    val parts = gift.split(":")
    return when (parts.getOrNull(0)) {
        "COIN" -> "${parts.getOrNull(1) ?: "?"} koin"
        "FOOD" -> {
            val f = Food.entries.firstOrNull { it.name == parts.getOrNull(1) } ?: return null
            "${parts.getOrNull(2) ?: "1"} ${f.label}"
        }
        else -> null
    }
}

// ---------- pictures ----------

internal fun petLine(p: Profile): String {
    val sp = Species.entries.firstOrNull { it.name == p.species }?.label ?: "?"
    val st = Stage.entries.firstOrNull { it.name == p.stage }?.label ?: ""
    return "$sp $st · Gen ${p.gen}".replace("  ", " ")
}

internal fun DrawScope.drawProfilePet(p: Profile, left: Float, top: Float, px: Float) {
    drawPetOf(
        Species.entries.firstOrNull { it.name == p.species } ?: Species.KUCING,
        Stage.entries.firstOrNull { it.name == p.stage } ?: Stage.BAYI,
        Form.entries.firstOrNull { it.name == p.form } ?: Form.BIASA,
        Rarity.entries.firstOrNull { it.name == p.rarity } ?: Rarity.BIASA,
        left, top, px,
        accessory = Accessory.entries.firstOrNull { it.name == p.hat },
        outfit = Accessory.entries.firstOrNull { it.name == p.outfit },
    )
}

internal val STICKER_PAL = mapOf(
    'k' to Color(0xFF3B2A4A), 'r' to Color(0xFFE84A5F), 'p' to Color(0xFFFF8FA3), 'y' to Color(0xFFFFD23F),
    'o' to Color(0xFFF7A34B), 'w' to Color.White, 'g' to Color(0xFF6BCB77), 'b' to Color(0xFF7FC8F8),
    'n' to Color(0xFF8B5E3C), 'u' to Color(0xFF9B7BFF),
)

/** Built-in stickers, drawn from small pixel maps. */
internal val STICKERS: List<Pair<String, List<String>>> = listOf(
    "HATI" to listOf(
        ".kk.kk.",
        "kpwkrrk",
        "kprrrrk",
        "krrrrrk",
        ".krrrk.",
        "..krk..",
        "...k...",
    ),
    "SENYUM" to listOf(
        "..kkkk..",
        ".kyyyyk.",
        "kykyykyk",
        "kyyyyyyk",
        "kykyykyk",
        "kyykkyyk",
        ".kyyyyk.",
        "..kkkk..",
    ),
    "BINTANG" to listOf(
        "...k...",
        "..kyk..",
        "kkyyykk",
        "kyyyyyk",
        ".kyyyk.",
        ".kykyk.",
        ".k...k.",
    ),
    "BUNGA" to listOf(
        ".pp.pp.",
        "ppppppp",
        ".ppypp.",
        ".ppppp.",
        "...g...",
        ".gg.g..",
        "..ggg..",
        "...g...",
    ),
    "KUE" to listOf(
        "...o...",
        "...y...",
        ".wwwww.",
        ".ppppp.",
        ".wwwww.",
        ".nnnnn.",
        "kkkkkkk",
    ),
    "MATAHARI" to listOf(
        "y..y..y",
        ".yyyyy.",
        ".yoooy.",
        "yyoooyy",
        ".yoooy.",
        ".yyyyy.",
        "y..y..y",
    ),
    "PELANGI" to listOf(
        "..rrrr..",
        ".roooor.",
        "royyyyor",
        "oyg..gyo",
        "yg.bb.gy",
        "g.b..b.g",
    ),
    "JEJAK" to listOf(
        ".n.n.n.",
        ".n.n.n.",
        ".......",
        "..nnn..",
        ".nnnnn.",
        ".nnnnn.",
        "..n.n..",
    ),
)

internal fun DrawScope.drawSticker(key: String) {
    val rows = STICKERS.firstOrNull { it.first == key }?.second ?: return
    val cols = rows.maxOf { it.length }
    val cell = minOf(size.width / (cols + 2), size.height / (rows.size + 2))
    val left = (size.width - cols * cell) / 2
    val top = (size.height - rows.size * cell) / 2
    rows.forEachIndexed { y, row ->
        row.forEachIndexed { x, ch ->
            val c = STICKER_PAL[ch] ?: return@forEachIndexed
            drawRect(c, Offset(left + x * cell, top + y * cell), Size(cell + 0.5f, cell + 0.5f))
        }
    }
}
