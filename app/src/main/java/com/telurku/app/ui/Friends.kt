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

private enum class FView { LIST, MAIL, WRITE, READ }

/** Stamps: name, price in coins, and how long the letter travels. */
private data class Stamp(val label: String, val price: Int, val note: String)

private val STAMPS = listOf(
    Stamp("Biasa", 5, "tiba 4-8 jam"),
    Stamp("Kilat", 20, "tiba 1 jam"),
)

/** Friends: my code, add by code, requests, the friend list and the mailbox. */
@Composable
fun FriendsScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var view by remember { mutableStateOf(FView.LIST) }
    var writeTo by remember { mutableStateOf<Friend?>(null) }
    var reading by remember { mutableStateOf<Letter?>(null) }
    var readingSent by remember { mutableStateOf(false) }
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
    fun back() {
        when (view) {
            FView.LIST -> onBack()
            FView.READ -> view = FView.MAIL
            else -> view = FView.LIST
        }
    }
    BackHandler { back() }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            when (view) {
                FView.LIST -> FriendList(
                    g, now, note, { note = it },
                    onMail = { view = FView.MAIL },
                    onWrite = { writeTo = it; view = FView.WRITE },
                )
                FView.MAIL -> MailBox(g, now, onChange) { l, sent ->
                    reading = l
                    readingSent = sent
                    view = FView.READ
                }
                FView.WRITE -> writeTo?.let { f ->
                    WriteLetter(g, f, onChange) { msg ->
                        note = msg
                        view = FView.LIST
                    }
                }
                FView.READ -> reading?.let { ReadLetter(it, readingSent) }
            }
            Spacer(Modifier.height(16.dp))
        }
        BackBar { back() }
    }
}

@Composable
private fun FriendList(
    g: Game,
    now: Long,
    note: String,
    setNote: (String) -> Unit,
    onMail: () -> Unit,
    onWrite: (Friend) -> Unit,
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

    val arrived = Social.inbox.count { it.arrived(now) }
    PixelButton(
        if (arrived > 0) "Kotak Pos ($arrived baru)" else "Kotak Pos",
        Pal.orange, Modifier.fillMaxWidth(), badge = arrived > 0,
    ) { Sound.play(Sfx.TAP); onMail() }
    Spacer(Modifier.height(10.dp))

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
    if (Social.friends.isEmpty()) {
        PixelText("Belum ada teman. Bagikan kodemu, atau masukkan kode teman.", size = 13, color = Pal.grey)
    }
    for (f in Social.friends.toList()) {
        FriendCard(f, now, onWrite = { onWrite(f) }, onMore = { options = f })
    }
    options?.let { f -> FriendOptions(f) { options = null } }
}

@Composable
private fun FriendCard(f: Friend, now: Long, onWrite: () -> Unit, onMore: () -> Unit) {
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
            val h = SocialStore.hearts(p?.code ?: "")
            PixelText("♥".repeat(h) + "♡".repeat(5 - h), size = 13, color = Color(0xFFE84A5F))
            when {
                incoming > 0 -> PixelText("Ada surat untukmu", size = 11, color = Color(0xFF3E9A52))
                travelling != null -> PixelText(
                    "Suratmu tiba ${Engine.clock((travelling.arriveAt - now) / 1000)}",
                    size = 11, color = Color(0xFF7A6A8A),
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            PixelButton("Surat", Pal.yellow, enabled = p != null) { Sound.play(Sfx.TAP); onWrite() }
            Spacer(Modifier.height(4.dp))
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

// ---------- writing a letter ----------

@Composable
private fun WriteLetter(g: Game, f: Friend, onChange: () -> Unit, onDone: (String) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var sticker by remember { mutableStateOf("") }
    var gift by remember { mutableStateOf("") }
    var stamp by remember { mutableIntStateOf(0) }
    var sending by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf("") }
    val name = f.profile?.name?.ifEmpty { null } ?: "teman"
    val friendCode = f.profile?.code ?: ""

    PixelText("TULIS SURAT", size = 22, color = Pal.yellow)
    PixelText("Untuk $name", size = 14, color = Color.White)
    Spacer(Modifier.height(6.dp))

    // the paper
    Box(
        Modifier
            .fillMaxWidth()
            .border(3.dp, Pal.outline)
            .background(Color(0xFFFFFBEF))
            .padding(10.dp)
    ) {
        BasicTextField(
            value = text,
            onValueChange = { text = it.take(Social.TEXT_MAX) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = Pal.ink),
            decorationBox = { field ->
                Column {
                    Box(Modifier.heightIn(min = 100.dp)) {
                        if (text.isEmpty()) PixelText("Tulis suratmu di sini...", size = 15, color = Color(0xFFA99FB6))
                        field()
                    }
                    PixelText(
                        "${text.length}/${Social.TEXT_MAX}", size = 11, color = Color(0xFFA99FB6),
                        modifier = Modifier.align(Alignment.End),
                    )
                }
            },
        )
    }
    Spacer(Modifier.height(10.dp))

    PixelText("Stiker", size = 16, color = Pal.yellow)
    for (row in STICKERS.chunked(4)) {
        Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((key, _) in row) {
                val on = sticker == key
                Box(
                    Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .border(3.dp, if (on) Pal.yellow else Pal.outline)
                        .background(if (on) Color(0xFFFFF0B3) else Pal.panel)
                        .clickable { Sound.play(Sfx.TAP); sticker = if (on) "" else key }
                ) {
                    Canvas(Modifier.clipToBounds().fillMaxSize()) { drawSticker(key) }
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))

    PixelText("Hadiah (boleh kosong)", size = 16, color = Pal.yellow)
    val foods = g.pantry.filter { it.value > 0 }.keys.toList().take(6)
    val giftOptions = listOf("" to "Tanpa", "COIN:10" to "10 koin", "COIN:25" to "25 koin") +
        foods.map { "FOOD:${it.name}:1" to "1 ${it.label}" }
    for (row in giftOptions.chunked(3)) {
        Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((key, label) in row) {
                PixelButton(label, if (gift == key) Pal.yellow else Pal.grey, Modifier.weight(1f), textSize = 12) { gift = key }
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
    Spacer(Modifier.height(10.dp))

    PixelText("Perangko", size = 16, color = Pal.yellow)
    Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        STAMPS.forEachIndexed { i, s ->
            PixelButton("${s.label} · ${s.price} koin\n${s.note}", if (stamp == i) Pal.yellow else Pal.grey, Modifier.weight(1f), textSize = 12) { stamp = i }
        }
    }
    Spacer(Modifier.height(10.dp))

    val giftCoins = if (gift.startsWith("COIN:")) gift.removePrefix("COIN:").toIntOrNull() ?: 0 else 0
    val cost = STAMPS[stamp].price + giftCoins
    val left = SocialStore.lettersLeftToday()
    PixelText("Total $cost koin · sisa surat hari ini $left", size = 13, color = Color.White)
    if (info.isNotEmpty()) PixelText(info, size = 13, color = Pal.pink)
    Spacer(Modifier.height(6.dp))
    PixelButton(
        if (sending) "Mengirim..." else "Kirim",
        Pal.orange, Modifier.fillMaxWidth(),
        enabled = !sending && left > 0 && g.coins >= cost && (text.isNotBlank() || sticker.isNotEmpty()) &&
            Social.status == Social.Status.ONLINE,
    ) {
        sending = true
        scope.launch {
            val delayMin = if (stamp == 1) 60 else Random.nextInt(240, 481)
            val ok = Social.sendLetter(f.uid, text.trim(), sticker, gift, delayMin)
            sending = false
            if (!ok) {
                info = "Gagal mengirim. Cek internet lalu coba lagi."
                return@launch
            }
            g.coins -= cost
            if (gift.startsWith("FOOD:")) {
                Food.entries.firstOrNull { it.name == gift.split(":")[1] }?.let { food ->
                    val n = (g.pantry[food] ?: 0) - 1
                    if (n <= 0) g.pantry.remove(food) else g.pantry[food] = n
                }
            }
            val sentAt = System.currentTimeMillis()
            SocialStore.keep(
                SocialStore.sent,
                Letter("", name, friendCode, text.trim(), sticker, gift, sentAt, sentAt + delayMin * 60_000L),
            )
            SocialStore.countSent()
            SocialStore.addBond(friendCode, 1)
            SocialStore.save(ctx)
            Meta.addXp(g, 3)
            Sound.play(Sfx.COIN)
            onChange()
            onDone("Surat untuk $name dikirim! Tiba ${if (stamp == 1) "sekitar 1 jam lagi" else "dalam 4-8 jam"}.")
        }
    }
}

// ---------- mailbox ----------

@Composable
private fun MailBox(g: Game, now: Long, onChange: () -> Unit, onRead: (Letter, Boolean) -> Unit) {
    val ctx = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    PixelText("KOTAK POS", size = 22, color = Pal.yellow)
    Spacer(Modifier.height(6.dp))
    Box(Modifier.fillMaxWidth().pixelBorder()) {
        Canvas(Modifier.clipToBounds().fillMaxWidth().aspectRatio(64f / 20f)) {
            drawPostScene(now, size.width / 64f, Social.inbox.any { !it.arrived(now) } || SocialStore.sent.any { it.arriveAt > now })
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PixelButton("Masuk", if (tab == 0) Pal.yellow else Pal.grey, Modifier.weight(1f)) { tab = 0 }
        PixelButton("Terkirim", if (tab == 1) Pal.yellow else Pal.grey, Modifier.weight(1f)) { tab = 1 }
    }
    Spacer(Modifier.height(6.dp))

    if (tab == 0) {
        val incoming = Social.inbox.toList()
        if (incoming.isEmpty() && SocialStore.received.isEmpty()) PixelText("Belum ada surat.", size = 13, color = Pal.grey)
        for (m in incoming) {
            val here = m.arrived(now)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel(if (here) Color(0xFFFFF0B3) else Pal.panel).padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.size(40.dp)) { drawEnvelope(size.width / 10f, here) }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    PixelText("Dari ${m.fromName.ifEmpty { "teman" }}", size = 15)
                    PixelText(
                        if (here) "Sudah sampai!" else "Dalam perjalanan · tiba ${Engine.clock((m.arriveAt - now) / 1000)}",
                        size = 11, color = Color(0xFF7A6A8A),
                    )
                }
                if (here) PixelButton("Buka", Pal.yellow, badge = true) {
                    val l = openMail(g, m)
                    SocialStore.save(ctx)
                    Sound.play(Sfx.ACHIEVE)
                    onChange()
                    onRead(l, false)
                }
            }
        }
        for (l in SocialStore.received.toList()) {
            LetterRow("Dari ${l.other}", l.text.ifEmpty { "(stiker)" }) { onRead(l, false) }
        }
    } else {
        if (SocialStore.sent.isEmpty()) PixelText("Belum ada surat terkirim.", size = 13, color = Pal.grey)
        for (l in SocialStore.sent.toList()) {
            val status = if (l.arriveAt > now) "Dalam perjalanan · tiba ${Engine.clock((l.arriveAt - now) / 1000)}" else "Sudah sampai"
            LetterRow("Untuk ${l.other}", status) { onRead(l, true) }
        }
    }
}

@Composable
private fun LetterRow(title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel().padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            PixelText(title, size = 15)
            PixelText(sub.replace('\n', ' ').take(40), size = 11, color = Color(0xFF7A6A8A))
        }
        PixelButton("Baca", Pal.mint) { onClick() }
    }
}

/** Opens a letter that arrived: keep it here, give the gift, remove it from the server. */
private fun openMail(g: Game, m: Mail): Letter {
    val giftText = claimGift(g, m.gift)
    val l = Letter(m.id, m.fromName, m.fromCode, m.text, m.sticker, m.gift, m.sentAt, m.arriveAt)
    SocialStore.keep(SocialStore.received, l)
    SocialStore.addBond(m.fromCode, 1)
    Social.removeMail(m.id)
    Meta.addXp(g, 2)
    g.message = "Surat dari ${m.fromName} dibuka.$giftText"
    return l
}

private fun claimGift(g: Game, gift: String): String {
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

private fun giftLabel(gift: String): String? {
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

@Composable
private fun ReadLetter(l: Letter, sent: Boolean) {
    val date = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id")).format(Date(l.sentAt))
    PixelText(if (sent) "Untuk ${l.other}" else "Dari ${l.other}", size = 18, color = Pal.yellow)
    Spacer(Modifier.height(6.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .border(3.dp, Pal.outline)
            .background(Color(0xFFFFFBEF))
            .padding(12.dp)
    ) {
        if (l.sticker.isNotEmpty()) {
            Canvas(Modifier.size(84.dp).align(Alignment.CenterHorizontally)) { drawSticker(l.sticker) }
            Spacer(Modifier.height(8.dp))
        }
        if (l.text.isNotEmpty()) PixelText(l.text, size = 15)
        Spacer(Modifier.height(10.dp))
        giftLabel(l.gift)?.let { PixelText("Hadiah: $it", size = 13, color = Color(0xFF3E9A52)) }
        PixelText(date, size = 11, color = Color(0xFF9A8AAA))
    }
}

// ---------- pictures ----------

private fun petLine(p: Profile): String {
    val sp = Species.entries.firstOrNull { it.name == p.species }?.label ?: "?"
    val st = Stage.entries.firstOrNull { it.name == p.stage }?.label ?: ""
    return "$sp $st · Gen ${p.gen}".replace("  ", " ")
}

private fun DrawScope.drawProfilePet(p: Profile, left: Float, top: Float, px: Float) {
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

private val STICKER_PAL = mapOf(
    'k' to Color(0xFF3B2A4A), 'r' to Color(0xFFE84A5F), 'p' to Color(0xFFFF8FA3), 'y' to Color(0xFFFFD23F),
    'o' to Color(0xFFF7A34B), 'w' to Color.White, 'g' to Color(0xFF6BCB77), 'b' to Color(0xFF7FC8F8),
    'n' to Color(0xFF8B5E3C), 'u' to Color(0xFF9B7BFF),
)

/** Built-in stickers, drawn from small pixel maps. */
private val STICKERS: List<Pair<String, List<String>>> = listOf(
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

private fun DrawScope.drawSticker(key: String) {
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

/** A small envelope; a red heart seal when it has arrived. */
private fun DrawScope.drawEnvelope(px: Float, arrived: Boolean) {
    drawRect(Pal.outline, Offset(0f, 2 * px), Size(10 * px, 7 * px))
    drawRect(Color(0xFFFFFBEF), Offset(0.5f * px, 2.5f * px), Size(9 * px, 6 * px))
    for (i in 0 until 5) {
        drawRect(Pal.outline, Offset((0.5f + i) * px, (2.5f + i * 0.6f) * px), Size(px, px * 0.5f))
        drawRect(Pal.outline, Offset((8.5f - i) * px, (2.5f + i * 0.6f) * px), Size(px, px * 0.5f))
    }
    if (arrived) drawHeart(3.8f * px, 4.5f * px, px * 0.5f)
}

/** The post office: a red mailbox, and a pigeon flying while letters are on their way. */
private fun DrawScope.drawPostScene(now: Long, px: Float, flying: Boolean) {
    val s = px / 2f
    fun r(x: Number, y: Number, w: Number, h: Number, c: Color) =
        drawRect(c, Offset(x.toFloat() * s, y.toFloat() * s), Size(w.toFloat() * s + 0.4f, h.toFloat() * s + 0.4f))
    for (i in 0 until 8) {
        r(0, i * 4, 128, 4.5f, androidx.compose.ui.graphics.lerp(Color(0xFF4A9BE8), Color(0xFFCDEBFF), i / 7f))
    }
    r(0, 32, 128, 8, Color(0xFF8CCB96))
    r(0, 32, 128, 1, Color(0xFFB5E4BD))
    // post office building
    r(70, 8, 50, 25, Pal.outline)
    r(71, 9, 48, 23, Color(0xFFFFE9C7))
    r(68, 5, 54, 4, Color(0xFFE84A5F))
    r(68, 5, 54, 0.6f, Pal.outline)
    val cell = px * 0.33f
    drawPixelText("POS", 95 * s - PixelFont.lineWidth(3, cell) / 2, 10.5f * s, cell, Pal.ink)
    r(90, 18, 10, 15, Pal.outline)
    r(91, 19, 8, 14, Color(0xFF8B5E3C))
    r(75, 18, 10, 7, Pal.outline)
    r(76, 19, 8, 5, Color(0xFF7FC8F8))
    r(105, 18, 10, 7, Pal.outline)
    r(106, 19, 8, 5, Color(0xFF7FC8F8))
    // red mailbox on a post
    r(30, 22, 2, 11, Color(0xFF5A3E2B))
    r(24, 13, 14, 10, Pal.outline)
    r(25, 14, 12, 8, Color(0xFFE84A5F))
    r(25, 14, 12, 2, Color(0xFFFF7B8A))
    r(27, 17, 8, 1, Pal.outline)
    // the pigeon
    if (flying) {
        val t = (now % 6000) / 6000f
        val x = -10 + t * 150
        val y = 10 + 3 * kotlin.math.sin(now / 300.0).toFloat()
        val flap = ((now / 160) % 2).toInt()
        r(x, y, 6, 3, Color(0xFFDDE3EE))
        r(x + 5, y - 1, 2, 2, Color(0xFFDDE3EE))
        r(x + 6.5f, y - 0.5f, 1, 0.6f, Color(0xFFF7A34B))
        r(x + 1, y - 2 + flap * 3, 3, 2, Color(0xFFB8C2D6))
        r(x - 1, y + 3, 3, 1.4f, Color(0xFFFFFBEF))
    }
}
