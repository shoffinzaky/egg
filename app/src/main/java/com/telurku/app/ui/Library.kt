package com.telurku.app.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.telurku.app.game.Book
import com.telurku.app.game.BookPaths
import com.telurku.app.game.reachEnding
import com.telurku.app.game.Game
import com.telurku.app.game.Reading
import kotlinx.coroutines.launch

// ---------- pixel covers ----------

private val COVER_PAL = mapOf(
    'k' to Pal.outline, 'w' to Color.White, 'c' to Color(0xFFFFF1D0),
    'y' to Color(0xFFFFD23F), 'm' to Color(0xFFE0A21A), 'o' to Color(0xFFF7A34B),
    'r' to Color(0xFFE8504A), 'R' to Color(0xFFA8323A), 'p' to Color(0xFFFF8FA3),
    'u' to Color(0xFF9B7BFF), 'g' to Color(0xFF6BCB77), 'G' to Color(0xFF3E8E4A),
    'b' to Color(0xFF7FC8F8), 'B' to Color(0xFF3A6FB0), 'n' to Color(0xFFB0703C),
    'N' to Color(0xFF6E4424), 's' to Color(0xFFF4C9A0), 'a' to Color(0xFFB9B1C6),
    'A' to Color(0xFF6F6680),
)

/** The picture on each cover, 16 art pixels wide. */
private fun coverArt(b: Book): List<String> = when (b) {
    Book.MALIN_KUNDANG -> listOf(
        "..........k.....",
        "..........kw....",
        ".........kwww...",
        "........kwwww...",
        "......Nnnnnnnn..",
        ".......nnnnnn...",
        "bbbbbbbbbbbbbbbb",
        "bbbBbbbbbbBbbbbb",
        "bbbbbbbbbbbbbbbb",
        "yyyaAayyyyyyyyyy",
        "yyaaaaayyyyyyyyy",
        "yaAaaaAayyyyyyyy",
        "yaaaaaaaayyyyyyy",
        "yyyyyyyyyyyyyyyy",
    )
    Book.TIMUN_MAS -> listOf(
        "......GG........",
        ".....GgG..GG....",
        "......G..GgG....",
        ".......k..G.....",
        "......kmk.......",
        ".....kmymk......",
        "....kmyyymk.....",
        "....kmywymk.....",
        "....kmyyymk.....",
        "....kmyyymk.....",
        "....kmyyymk.....",
        ".....kmymk......",
        "......kmk.......",
        "gggggggggggggggg",
    )
    Book.BAWANG_MERAH -> listOf(
        "...G........G...",
        "...G........G...",
        "..kGk......kGk..",
        ".krrrk....kwwwk.",
        "krrRrrk..kwwawwk",
        "krRrRrk..kwawawk",
        "krRrRrk..kwawawk",
        "krrRrrk..kwwawwk",
        ".krrrk....kwwwk.",
        "..kkk......kkk..",
        "................",
        "nnnnnnnnnnnnnnnn",
    )
    Book.SANGKURIANG -> listOf(
        "............yy..",
        "...........yyyy.",
        "............yy..",
        "................",
        "....kkkkkkkk....",
        "...kGGGGGGGGk...",
        "..kGgGGGGGgGGk..",
        ".kGGGGgGGGGGGGk.",
        "kGGgGGGGGGgGGGGk",
        "GGGGGGGGgGGGGGGG",
        "gggggggggggggggg",
        "bbbbbbbbbbbbbbbb",
        "bBbbbbBbbbbbBbbb",
    )
    Book.DANAU_TOBA -> listOf(
        "..G..........G..",
        ".GGG........GGG.",
        "GGGGG......GGGGG",
        "bbbbbbbbbbbbbbbb",
        "bbbbbgggggbbbbbb",
        "bbbbgGGgGGgbbbbb",
        "bbbbbbbbbbbbbbbb",
        "bbbbmmmbbmbbbbbb",
        "bbbmyykmmmbbbbbb",
        "bbbbmmmbbmbbbbbb",
        "bbbbbbbbbbbbbbbb",
        "BBBBBBBBBBBBBBBB",
    )
    Book.KEONG_MAS -> listOf(
        "................",
        ".....kkkk.....k.",
        "....kmyymk...k..",
        "...kmykkymk.k...",
        "...kmkyykmk.k...",
        "...kmkykymkkmk..",
        "...kmykkymkmyk..",
        "....kmyymkmyk...",
        ".kkkkkkkkkmyk...",
        "kmyyyyyyyyyyk...",
        ".kkkkkkkkkkkk...",
        "gggggggggggggggg",
    )
    Book.RORO_JONGGRANG -> listOf(
        ".......k........",
        ".......a........",
        "......aAa.......",
        "......aaa.......",
        ".....aAaAa......",
        ".....aaaaa......",
        "....aAaaaAa.....",
        "....aaaaaaa.....",
        "...aaAaAaAaa....",
        "...aaaaaaaaa....",
        "..aaaaaAaaaaa...",
        "..aaaaakaaaaa...",
        ".aaaaaakaaaaaa..",
        "nnnnnnnnnnnnnnnn",
    )
    Book.BATU_MENANGIS -> listOf(
        "................",
        "......aaaa......",
        ".....aAaaAa.....",
        "....aakaakaa....",
        "....aaaaaaaa....",
        "....abaaaaba....",
        "...aabaaaabaa...",
        "...aaaaAAaaaaa..",
        "..aaaaaaaaaaaa..",
        "..aAaaaaaaaaAa..",
        ".aaaaaaaaaaaaaa.",
        "GGGGGGGGGGGGGGGG",
    )
    Book.BANYUWANGI -> listOf(
        "...p.......p....",
        "..p.p.....p.p...",
        "...p...p...p....",
        "......p.p.......",
        ".......p........",
        "bbbbbbbbbbbbbbbb",
        "bbbwbbbbbbbbbbbb",
        "bbwywbbbbbbwbbbb",
        "bbbwbbbbbbwywbbb",
        "bbbbbbbbbbbwbbbb",
        "bBbbbbbBbbbbbBbb",
        "GGGGGGGGGGGGGGGG",
    )
    Book.MANDALIKA -> listOf(
        ".......yy.......",
        "......yyyy......",
        "oooooooooooooooo",
        "bbbbbbbbbbbbbbbb",
        "bbwwbbbbbbbbwwbb",
        "bbbbbbbbbbbbbbbb",
        "bpbbbbubbbbgbbbb",
        "bbpbbbbubbbbgbbb",
        "bpbbbbubbbbgbbbb",
        "bbbbbbbbbbbbbbbb",
        "yyyyyyyyyyyyyyyy",
    )
    Book.LUTUNG_KASARUNG -> listOf(
        "....kkkkkk......",
        "...kAAAAAAk.....",
        "..kAssAAssAk....",
        "..kAskssksAk....",
        "..kAssssssAk....",
        "...kAssssAk.....",
        "....kAkkAk....k.",
        "...kAAAAAAk..kA.",
        "..kAAAAAAAAkkA..",
        "..kAAkAAkAAkA...",
        "...kk.kk.kk.....",
        "GGGGGGGGGGGGGGGG",
    )
    Book.CINDELARAS -> listOf(
        ".....r..........",
        "....rrr.........",
        "...kkrkk........",
        "..kwwwwk........",
        ".okwkwwk........",
        "oo.kwwwk...GG...",
        "...kwwwwk.GgG...",
        "...krwwwwkkG....",
        "...kwwwwwwwk....",
        "....kwwwwwwk....",
        ".....kwwwwk.....",
        "......o..o......",
        ".....oo..oo.....",
        "nnnnnnnnnnnnnnnn",
    )
    Book.KANCIL_BUAYA -> listOf(
        "......nn........",
        ".....nNnk.......",
        "....nnnn........",
        "...n.nn.n.......",
        "....n..n........",
        "................",
        "bbbbbbbbbbbbbbbb",
        "GGGgbGGGgbGGGgbb",
        "GGGGbGGGGbGGGGbb",
        "bbbbbbbbbbbbbbbb",
        "bBbbbbBbbbbbBbbb",
    )
    Book.KANCIL_TIMUN -> listOf(
        "....yyyyyy......",
        "..yyyyyyyyyy....",
        "....ysssssy.....",
        "....skssks......",
        "....ssssss......",
        ".nnnnBBBBnnnnn..",
        "y...BBBBBB....y.",
        "....BBBBBB......",
        ".....BBBB.......",
        "......nn........",
        "......nn...GgG..",
        "..GgG.nn..GgggG.",
        "gggggggggggggggg",
    )
    Book.KURA_MONYET -> listOf(
        "..GG......GG....",
        "...GGG..GGG.....",
        ".....GGGG.......",
        "...yy.nn.yy.....",
        "..yyy.nn.yyy....",
        "......nn........",
        "......nn........",
        "......nn........",
        "..GGG.nn........",
        ".GgGgGnn........",
        "kGGGGGkn........",
        ".kk.kk.n........",
        "gggggggggggggggg",
    )
    Book.GAJAH_SEMUT -> listOf(
        "....aaaaaa......",
        "..aaaaaaaaa.....",
        ".aaaaaaakaaa....",
        ".aaaaaaaaaaaa...",
        "aAaaaaaaaaa.aa..",
        "aAaaaaaaaaa..a..",
        ".aaaaaaaaaa..a..",
        ".aa.aa.aa.a..a..",
        ".aa.aa.aa.a.....",
        "................",
        "..k.k....k.k..k.",
        ".kkkkk..kkkkk.kk",
        "gggggggggggggggg",
    )
    Book.TELUR_TERDAMPAR -> listOf(
        "......kkkk......",
        ".....kcccck.....",
        "....kccnccck....",
        "....kcccccnk....",
        "...kcncccccck...",
        "...kccccnccck...",
        "...kcccccccck.rr",
        "....kccnccck.rrr",
        ".....kkkkkk..r.r",
        "yyyyyyyyyyyyyyyy",
        "yyyyyyyyyyyyyyyy",
        "bbbbbbbbbbbbbbbb",
    )
    Book.NAGA_EMAS -> listOf(
        "...k...k........",
        "...mk.km........",
        "..kmmmmmk.......",
        ".kmykmyymk......",
        ".kmyyyyyyyk.o...",
        "..kmmyyyyyk.oy..",
        "...kmyyymk..o...",
        "..kmyyyyymk.....",
        ".kmyymyyyymk.mk.",
        ".kmyyymyyyymmyk.",
        "..kmyyyyyyyyymk.",
        "...kmmk..kmmkk..",
        "...kk.....kk....",
    )
    Book.LEMBAH_BANTAL -> listOf(
        "..ww.......www..",
        ".wwww.....wwwww.",
        "................",
        ".kkkkkkkkkkkkkk.",
        ".kwkwwwwwwwwkwk.",
        ".kwwkwwwwwwkwwk.",
        ".kwwwkwwwwkwwwk.",
        ".kwwwwkrrkwwwwk.",
        ".kwwwwwrrwwwwwk.",
        ".kwwwwwwwwwwwwk.",
        ".kkkkkkkkkkkkkk.",
        "gggggggggggggggg",
    )
    Book.RESEP_NENEK -> listOf(
        "...w...w...w....",
        "....w...w...w...",
        "...w...w...w....",
        "................",
        ".kkkkkkkkkkkkk..",
        "kAgGgrgGgrgGgAk.",
        "kAaaaaaaaaaaaAk.",
        "kaaaaaaaaaaaaak.",
        ".kaaaaaaaaaaak..",
        "..kaaaaaaaaak...",
        "...kkkkkkkkk....",
        "..oyooyooyooy...",
    )
    Book.GUA_KRISTAL -> listOf(
        "................",
        "....kkkkkkkk....",
        "..kkAAAAAAAAkk..",
        ".kAAAkkkkkkAAAk.",
        "kAAAkkkkkkkkAAAk",
        "kAAkkkkbkkkkkAAk",
        "kAkkkkbbbkkpkkAk",
        "kAkkkbbwbkpppkAk",
        "kAkkbbbbbbpwpkAk",
        "kAkkkkkkkkkkkkAk",
        "AAAAAAAAAAAAAAAA",
    )
    Book.PASAR_MALAM -> listOf(
        "............ww..",
        "...........wwww.",
        "............ww..",
        "kkkkkkkkkkkkkkkk",
        ".k...k...k...k..",
        "rrr.yyy.ooo.ppp.",
        "rRr.yoy.oyo.pwp.",
        "rrr.yyy.ooo.ppp.",
        ".y...o...y...o..",
        "................",
        "..nnnn....nnnn..",
        "..rwrw....ywyw..",
        "..n..n....n..n..",
        "NNNNNNNNNNNNNNNN",
    )
    Book.PERAHU_KERTAS -> listOf(
        "................",
        ".......k........",
        ".......kw.......",
        ".......kww......",
        ".......kwww.....",
        ".......k...r.r..",
        ".kkkkkkkkkkkkkk.",
        "..kwwwwwwwwwwk..",
        "...kwwwwwwwwk...",
        "....kkkkkkkk....",
        "bbbbbbbbbbbbbbbb",
        "bBbbbBbbbbBbbbBb",
        "BBBBBBBBBBBBBBBB",
    )
}

private fun shade(c: Color, f: Float) = Color(c.red * f, c.green * f, c.blue * f, 1f)

/** A book cover, 24 x 32 art pixels: spine, title in pixel letters and a framed picture. */
fun DrawScope.drawBookCover(b: Book, left: Float, top: Float, px: Float) {
    val c = Color(b.cover)
    val dark = shade(c, 0.6f)
    val light = lerp(c, Color.White, 0.6f)
    fun r(x: Float, y: Float, w: Float, h: Float, col: Color) =
        drawRect(col, Offset(left + x * px, top + y * px), Size(w * px, h * px))
    r(0f, 0f, 24f, 32f, Pal.outline)
    r(1f, 1f, 22f, 30f, c)
    r(1f, 1f, 3f, 30f, dark)
    r(3.5f, 1f, 0.5f, 30f, lerp(c, Color.White, 0.3f))
    // gold bands top and bottom
    r(5f, 2f, 17f, 0.5f, Color(0xFFFFD23F))
    r(5f, 29.5f, 17f, 0.5f, Color(0xFFFFD23F))
    // title, centred in the area right of the spine
    val cell = px / 3.2f
    var y = 3.2f
    for (line in b.short) {
        val w = PixelFont.lineWidth(line.length, cell) / px
        drawPixelText(line, left + (4f + (19f - w) / 2f) * px, top + y * px, cell, Color.White, Color(0x88000000))
        y += PixelFont.LINE * cell / px
    }
    // picture in a light frame, sitting on the bottom band
    val art = coverArt(b)
    val ph = art.size.toFloat()
    val pTop = 28.5f - ph
    r(4.5f, pTop - 0.5f, 17f, ph + 1f, Pal.outline)
    r(5f, pTop, 16f, ph, light)
    drawSprite(art, COVER_PAL, left + 5f * px, top + pTop * px, px)
}

@Composable
fun BookCover(b: Book, modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(24f / 32f)) { drawBookCover(b, 0f, 0f, size.width / 24f) }
}

// ---------- library (bookshelf in the Kamar) ----------

@Composable
fun LibraryScreen(g: Game, onChange: () -> Unit, onBack: () -> Unit) {
    var open by remember { mutableStateOf<Book?>(null) }
    val book = open
    if (book != null) {
        if (book.branching) BranchReader(g, book, onChange) { open = null } else Reader(g, book, onChange) { open = null }
        return
    }
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PixelText("RAK BUKU", size = 22, color = Pal.yellow, modifier = Modifier.weight(1f))
                PixelText("Dibaca ${g.booksRead.size}/${Book.entries.size}", size = 14, color = Pal.mint)
            }
            Spacer(Modifier.height(8.dp))
            val owned = Book.entries.filter { it in g.booksOwned }
            if (owned.isEmpty()) {
                Column(Modifier.fillMaxWidth().pixelPanel().padding(12.dp)) {
                    PixelText("Rak masih kosong.", size = 16)
                    PixelText("Beli buku di Kota > Supermarket > Buku.", size = 13, color = Color(0xFF7A6A8A))
                }
            }
            for (row in owned.chunked(3)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (b in row) {
                        Column(
                            Modifier.weight(1f).clickable { Sound.play(Sfx.TAP); open = b }.padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            BookCover(b, Modifier.fillMaxWidth())
                            Spacer(Modifier.height(3.dp))
                            val mark = g.bookmarks[b]
                            PixelText(
                                when {
                                    b.branching -> "Akhir ${BookPaths.found(g, b)}/${BookPaths.endingIds(b).size}"
                                    b in g.quizPerfect -> "Sempurna"
                                    b in g.booksRead -> "Selesai"
                                    mark != null -> "Hal. $mark"
                                    else -> "Baru"
                                },
                                size = 11,
                                color = if (b in g.booksRead) Pal.green else Pal.yellow,
                                center = true,
                            )
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                // the shelf board
                Box(Modifier.fillMaxWidth().height(8.dp).background(Color(0xFF8A5A2E)).border(2.dp, Pal.outline))
                Spacer(Modifier.height(8.dp))
            }
        }
        BackBar(onBack)
    }
}

// ---------- the reader: cover, pages, then a quiz ----------

@Composable
private fun Reader(g: Game, b: Book, onChange: () -> Unit, onClose: () -> Unit) {
    BackHandler { onClose() }
    val pages = b.pages
    val quiz = b.quiz
    val total = pages.size + 2              // cover + story + quiz
    val pager = rememberPagerState(initialPage = (g.bookmarks[b] ?: 0).coerceIn(0, total - 1)) { total }
    val scope = rememberCoroutineScope()
    val answers = remember(b) { mutableStateListOf<Int>().apply { repeat(quiz.size) { add(-1) } } }
    var reward by remember { mutableStateOf<List<String>?>(null) }

    // a bookmark at the page being read, so the book opens there next time
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.collect { p ->
            if (reward != null) return@collect
            val keep = p
            if ((g.bookmarks[b] ?: 0) != keep) {
                if (keep == 0) g.bookmarks.remove(b) else g.bookmarks[b] = keep
                onChange()
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                PixelText(b.title, size = 14, color = Color.White)
                PixelText("${b.genre.label} · ${b.origin}", size = 11, color = Pal.mint)
            }
            PixelButton("Tutup", Pal.mint, padH = 4.dp) { onClose() }
        }
        HorizontalPager(
            state = pager,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            pageSpacing = 12.dp,
        ) { p ->
            Box(Modifier.fillMaxSize().padding(12.dp)) {
                when {
                    p == 0 -> CoverPage(g, b)
                    p <= pages.size -> StoryPage(pages[p - 1], p, pages.size)
                    else -> QuizPage(b, answers, done = reward != null) {
                        val right = quiz.indices.count { answers[it] == quiz[it].answer }
                        reward = Reading.finish(g, b, right)
                        Sound.play(Sfx.ACHIEVE)
                        onChange()
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val cur = pager.currentPage
            PixelButton("<", Pal.grey, enabled = cur > 0, padH = 2.dp) {
                scope.launch { pager.animateScrollToPage(cur - 1) }
            }
            // the pet reads along in the corner
            Canvas(Modifier.size(44.dp).clipToBounds()) {
                val px = size.width / 16f
                drawPet(g, 0f, 0f, px, eyesClosed = false)
                drawRect(Pal.outline, Offset(3f * px, 11f * px), Size(10f * px, 5f * px))
                drawRect(Color(b.cover), Offset(3.5f * px, 11.5f * px), Size(4.3f * px, 4f * px))
                drawRect(Color(b.cover), Offset(8.2f * px, 11.5f * px), Size(4.3f * px, 4f * px))
                drawRect(PAPER, Offset(4f * px, 12f * px), Size(3.8f * px, 3f * px))
                drawRect(PAPER, Offset(8.2f * px, 12f * px), Size(3.8f * px, 3f * px))
            }
            PixelText(
                when (cur) {
                    0 -> "Sampul"
                    total - 1 -> "Kuis"
                    else -> "Hal. $cur/${pages.size}"
                },
                size = 14, color = Color.White, modifier = Modifier.weight(1f), center = true,
            )
            PixelButton(">", Pal.yellow, enabled = cur < total - 1, padH = 2.dp) {
                scope.launch { pager.animateScrollToPage(cur + 1) }
            }
        }
    }

    reward?.let { lines ->
        InfoDialog("Buku selesai!", lines) {
            reward = null
            onClose()
        }
    }
}

@Composable
private fun CoverPage(g: Game, b: Book) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(8.dp))
        BookCover(b, Modifier.fillMaxWidth(0.62f))
        Spacer(Modifier.height(12.dp))
        PixelText(b.title, size = 18, color = Pal.yellow, center = true)
        PixelText("Cerita ${b.origin}", size = 13, color = Pal.mint, center = true)
        Spacer(Modifier.height(10.dp))
        val mark = g.bookmarks[b]
        if (b.branching) {
            PixelText("Kamu yang memilih jalan ceritanya!", size = 13, color = Pal.yellow, center = true)
            PixelText("Akhir ditemukan ${BookPaths.found(g, b)}/${BookPaths.endingIds(b).size}", size = 13, color = Pal.mint, center = true)
        }
        PixelText(if (mark != null && !b.branching) "Lanjut hal. $mark  >" else "Geser untuk baca  >", size = 13, color = Color.White, center = true)
    }
}

@Composable
private fun StoryPage(text: String, n: Int, of: Int) {
    Column(
        Modifier
            .fillMaxSize()
            .border(3.dp, Pal.outline)
            .background(PAPER)
            .drawBehind {
                // red margin line and a soft shadow at the spine side
                drawRect(Color(0xFFF2A7A7), Offset(20.dp.toPx(), 0f), Size(1.5f.dp.toPx(), size.height))
                drawRect(Color(0x22000000), Offset(0f, 0f), Size(6.dp.toPx(), size.height))
            }
            .padding(start = 28.dp, end = 12.dp, top = 14.dp, bottom = 10.dp)
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PixelText(text, size = 17, modifier = Modifier.fillMaxWidth().ruled(25))
        }
        PixelText("- $n -", size = 12, color = Color(0xFF9A8AAA), modifier = Modifier.fillMaxWidth(), center = true)
        if (n == of) PixelText("Geser untuk kuis  >", size = 12, color = Color(0xFFC0392B), modifier = Modifier.fillMaxWidth(), center = true)
    }
}

// ---------- Pilih Cerita: the reader picks the path ----------

@Composable
private fun BranchReader(g: Game, b: Book, onChange: () -> Unit, onClose: () -> Unit) {
    BackHandler { onClose() }
    val story = remember(b) { BookPaths.story(b) }
    // the pages read so far in this run, and the option picked on each choice page
    val path = remember(b) { mutableStateListOf<String>().apply { addAll(BookPaths.follow(b, BookPaths.START)) } }
    val picked = remember(b) { mutableStateMapOf<Int, Int>() }
    var claimed by remember(b) { mutableStateOf(false) }
    var reward by remember { mutableStateOf<List<String>?>(null) }
    val pager = rememberPagerState { path.size + 1 }
    val scope = rememberCoroutineScope()

    fun restart() {
        path.clear()
        path.addAll(BookPaths.follow(b, BookPaths.START))
        picked.clear()
        claimed = false
        scope.launch { pager.animateScrollToPage(1) }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                PixelText(b.title, size = 14, color = Color.White)
                PixelText("${b.genre.label} · akhir ${BookPaths.found(g, b)}/${BookPaths.endingIds(b).size}", size = 11, color = Pal.mint)
            }
            PixelButton("Tutup", Pal.mint, padH = 4.dp) { onClose() }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth(), pageSpacing = 12.dp) { p ->
            Box(Modifier.fillMaxSize().padding(12.dp)) {
                if (p == 0) {
                    CoverPage(g, b)
                } else {
                    val idx = p - 1
                    val id = path.getOrNull(idx)
                    val node = id?.let { story[it] }
                    if (node != null) {
                        BranchPage(
                            text = node.text,
                            n = p,
                            choices = node.choices.map { it.label },
                            picked = picked[idx],
                            canPick = idx == path.size - 1,
                            ending = node.ending,
                            found = id != null && BookPaths.key(b, id) in g.endings,
                            claimed = claimed,
                            onPick = { k ->
                                picked[idx] = k
                                while (path.size > idx + 1) path.removeAt(path.size - 1)
                                path.addAll(BookPaths.follow(b, node.choices[k].to))
                                scope.launch { pager.animateScrollToPage(idx + 2) }
                            },
                            onFinish = {
                                reward = Reading.reachEnding(g, b, id!!)
                                claimed = true
                                Sound.play(Sfx.ACHIEVE)
                                onChange()
                            },
                            onRestart = { restart() },
                        )
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF221A36)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val cur = pager.currentPage
            PixelButton("<", Pal.grey, enabled = cur > 0, padH = 2.dp) {
                scope.launch { pager.animateScrollToPage(cur - 1) }
            }
            Canvas(Modifier.size(44.dp).clipToBounds()) {
                val px = size.width / 16f
                drawPet(g, 0f, 0f, px, eyesClosed = false)
                drawRect(Pal.outline, Offset(3f * px, 11f * px), Size(10f * px, 5f * px))
                drawRect(Color(b.cover), Offset(3.5f * px, 11.5f * px), Size(9f * px, 4f * px))
                drawRect(PAPER, Offset(4f * px, 12f * px), Size(3.8f * px, 3f * px))
                drawRect(PAPER, Offset(8.2f * px, 12f * px), Size(3.8f * px, 3f * px))
            }
            PixelText(if (cur == 0) "Sampul" else "Hal. $cur", size = 14, color = Color.White, modifier = Modifier.weight(1f), center = true)
            PixelButton(">", Pal.yellow, enabled = cur < path.size, padH = 2.dp) {
                scope.launch { pager.animateScrollToPage(cur + 1) }
            }
        }
    }

    reward?.let { lines -> InfoDialog("Tamat!", lines) { reward = null } }
}

@Composable
private fun BranchPage(
    text: String,
    n: Int,
    choices: List<String>,
    picked: Int?,
    canPick: Boolean,
    ending: String?,
    found: Boolean,
    claimed: Boolean,
    onPick: (Int) -> Unit,
    onFinish: () -> Unit,
    onRestart: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .border(3.dp, Pal.outline)
            .background(PAPER)
            .drawBehind {
                drawRect(Color(0xFFF2A7A7), Offset(20.dp.toPx(), 0f), Size(1.5f.dp.toPx(), size.height))
                drawRect(Color(0x22000000), Offset(0f, 0f), Size(6.dp.toPx(), size.height))
            }
            .padding(start = 28.dp, end = 12.dp, top = 14.dp, bottom = 10.dp)
            .verticalScroll(rememberScrollState())
    ) {
        PixelText(text, size = 17, modifier = Modifier.fillMaxWidth().ruled(25))
        Spacer(Modifier.height(10.dp))
        if (choices.isNotEmpty()) {
            PixelText("Pilih:", size = 14, color = Color(0xFFC0392B))
            choices.forEachIndexed { k, label ->
                val color = when {
                    picked == k -> Pal.yellow
                    picked != null -> Pal.grey
                    else -> Pal.mint
                }
                PixelButton(
                    label, color, Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    enabled = canPick || picked == k, textSize = 13, padH = 6.dp,
                ) { if (canPick) onPick(k) }
            }
            if (!canPick && picked != null) {
                PixelText("Mau pilih lain? Baca ulang dari awal.", size = 11, color = Color(0xFF9A8AAA))
            }
        } else if (ending != null) {
            PixelText("TAMAT", size = 20, color = Color(0xFFC0392B), modifier = Modifier.fillMaxWidth(), center = true)
            PixelText("Akhir: $ending" + if (found && !claimed) " (sudah pernah)" else "", size = 14, modifier = Modifier.fillMaxWidth(), center = true)
            Spacer(Modifier.height(8.dp))
            if (!claimed) PixelButton("Selesai!", Pal.yellow, Modifier.fillMaxWidth()) { onFinish() }
            else PixelButton("Baca lagi, pilih jalan lain", Pal.mint, Modifier.fillMaxWidth(), textSize = 12) { onRestart() }
        }
        Spacer(Modifier.height(6.dp))
        PixelText("- $n -", size = 12, color = Color(0xFF9A8AAA), modifier = Modifier.fillMaxWidth(), center = true)
    }
}

@Composable
private fun QuizPage(b: Book, answers: MutableList<Int>, done: Boolean, onFinish: () -> Unit) {
    val quiz = b.quiz
    Column(
        Modifier
            .fillMaxSize()
            .border(3.dp, Pal.outline)
            .background(PAPER)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        PixelText("KUIS", size = 20, color = Color(0xFFC0392B))
        quiz.forEachIndexed { i, qz ->
            Spacer(Modifier.height(8.dp))
            PixelText("${i + 1}. ${qz.q}", size = 15)
            Spacer(Modifier.height(4.dp))
            val picked = answers[i]
            qz.options.forEachIndexed { k, opt ->
                val color = when {
                    picked < 0 -> Pal.panel
                    k == qz.answer -> Pal.green
                    k == picked -> Pal.pink
                    else -> Pal.grey
                }
                PixelButton(opt, color, Modifier.fillMaxWidth().padding(vertical = 2.dp), enabled = picked < 0 || k == picked || k == qz.answer, textSize = 13, padH = 6.dp) {
                    if (answers[i] >= 0) return@PixelButton
                    answers[i] = k
                    Sound.play(if (k == qz.answer) Sfx.COIN else Sfx.WRONG)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val all = answers.all { it >= 0 }
        val right = quiz.indices.count { answers[it] == quiz[it].answer }
        if (all) PixelText("Benar $right/${quiz.size}", size = 16, color = if (right == quiz.size) Color(0xFF2E8B57) else Pal.ink)
        PixelButton(if (done) "Sudah selesai" else "Selesai!", Pal.yellow, Modifier.fillMaxWidth(), enabled = all && !done) { onFinish() }
    }
}

// ---------- a book in the Supermarket ----------

@Composable
internal fun BookShopRow(g: Game, b: Book, onChange: () -> Unit) {
    val have = b in g.booksOwned
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).pixelPanel(if (have) Color(0xFFE4DCEB) else Pal.panel).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BookCover(b, Modifier.width(46.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            PixelText(b.title, size = 14)
            PixelText("${b.genre.label} · ${b.origin}", size = 11, color = Color(0xFF7A6A8A))
        }
        Spacer(Modifier.width(4.dp))
        if (have) {
            PixelText(if (b in g.booksRead) "Dibaca" else "Punya", size = 12, color = Color(0xFF2E8B57))
        } else {
            PixelButton("${b.price}", Pal.yellow, enabled = g.coins >= b.price, textSize = 13, padH = 4.dp) {
                if (Reading.buy(g, b)) Sound.play(Sfx.BUY) else Sound.play(Sfx.WRONG)
                onChange()
            }
        }
    }
}
