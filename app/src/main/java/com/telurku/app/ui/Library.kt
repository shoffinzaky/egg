package com.telurku.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import com.telurku.app.game.PagePic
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

// ---------- small pictures above the text on each page (24 x 14 art pixels) ----------

private val PIC_PAL: Map<Char, Color> = COVER_PAL + mapOf(
    'l' to Color(0xFFA8E06A), 'v' to Color(0xFF2A2350), 'h' to Color(0xFF3A2A2A), 'i' to Color(0xFFC8F4FF),
)

/** Any sprite drawn in greys: statues, stones, a dark cloud. */
private val STONE_PAL: Map<Char, Color> = PIC_PAL.mapValues { (k, c) ->
    if (k == 'k') {
        Color(0xFF4A4458)
    } else {
        val l = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue
        val v = 0.42f + l * 0.4f
        Color(v, v, v + 0.03f, 1f)
    }
}
private val PINK_PAL: Map<Char, Color> = PIC_PAL + mapOf('b' to Color(0xFFFF8FA3), 'B' to Color(0xFFC2455A), 'i' to Color(0xFFFFD6E0))
private val GREEN_PAL: Map<Char, Color> = PIC_PAL + mapOf('b' to Color(0xFF6BCB77), 'B' to Color(0xFF3E8E4A), 'i' to Color(0xFFD8F8D0))
private val ORANGE_PAL: Map<Char, Color> = PIC_PAL + mapOf('p' to Color(0xFFF7A34B))
private val LANT_Y: Map<Char, Color> = PIC_PAL + mapOf('r' to Color(0xFFFFD23F), 'y' to Color.White)
private val LANT_P: Map<Char, Color> = PIC_PAL + mapOf('r' to Color(0xFFFF8FA3), 'y' to Color.White)

/** A rectangle of a sprite, e.g. one animal out of a cover picture. */
private fun artCut(rows: List<String>, x: Int, y: Int, w: Int, h: Int): List<String> =
    rows.drop(y).take(h).map { r -> if (x >= r.length) "" else r.substring(x, minOf(x + w, r.length)) }

// pieces of the cover pictures, reused on the pages
private val SP_DRAGON = coverArt(Book.NAGA_EMAS)
private val SP_ROOSTER = coverArt(Book.CINDELARAS).dropLast(1)
private val SP_SNAIL = artCut(coverArt(Book.KEONG_MAS), 0, 1, 16, 10)
private val SP_KANCIL = artCut(coverArt(Book.KANCIL_BUAYA), 3, 0, 7, 5)
private val SP_ELEPHANT = artCut(coverArt(Book.GAJAH_SEMUT), 0, 0, 14, 9)
private val SP_ANTS = artCut(coverArt(Book.GAJAH_SEMUT), 0, 10, 16, 2)
private val SP_LUTUNG = artCut(coverArt(Book.LUTUNG_KASARUNG), 1, 0, 15, 11)
private val SP_BANANA = coverArt(Book.KURA_MONYET).dropLast(1)
private val SP_SCARECROW = coverArt(Book.KANCIL_TIMUN).dropLast(1)
private val SP_PAPERBOAT = artCut(coverArt(Book.PERAHU_KERTAS), 0, 1, 16, 9)
private val SP_LETTER = artCut(coverArt(Book.LEMBAH_BANTAL), 1, 3, 14, 8)
private val SP_POT = coverArt(Book.RESEP_NENEK)
private val SP_STALLS = artCut(coverArt(Book.PASAR_MALAM), 0, 3, 16, 10)
private val SP_CUKE = artCut(coverArt(Book.TIMUN_MAS), 2, 0, 12, 13)
private val SP_CANDI = artCut(coverArt(Book.RORO_JONGGRANG), 1, 0, 14, 13)
private val SP_WEEP = artCut(coverArt(Book.BATU_MENANGIS), 0, 1, 16, 10)
private val SP_EGG = artCut(coverArt(Book.TELUR_TERDAMPAR), 3, 0, 10, 9)

private val SP_SUN = listOf(".yy.", "yyyy", "yyyy", ".yy.")
private val SP_MOON = listOf(".cc.", "cc..", "cc..", ".cc.")
private val SP_CLOUD = listOf("..ww...", ".wwwww.", "wwwwwww")
private val SP_BIRD = listOf("k.k", ".k.")
private val SP_SHIP = listOf(
    ".....kr.....",
    ".....kww....",
    ".....kwww...",
    "....kwwwww..",
    "...kwwwwwww.",
    ".....k......",
    "NnnnnnnnnnnN",
    ".NnnnnnnnnN.",
    "..NNNNNNNN..",
)
private val SP_BOAT = listOf("...k....", "...kw...", "nnnnnnnn", ".NNNNNN.")
private val SP_HOUSE = listOf(
    "....R....",
    "...RRR...",
    "..RRRRR..",
    ".RRRRRRR.",
    "RRRRRRRRR",
    ".ccccccc.",
    ".cbbcnnc.",
    ".cbbcnnc.",
    ".ccccnnc.",
)
private val SP_HUT = listOf(
    "...mm...",
    "..mmmm..",
    ".mmmmmm.",
    "mmmmmmmm",
    ".nnnnnn.",
    ".nNnnNn.",
    ".nNnnNn.",
)
private val SP_TREE = listOf("..GG..", ".GgGG.", "GgGGgG", "GGgGGG", ".GGGG.", "..nn..", "..nn..", "..nn..")
private val SP_PALM = listOf(".G...G.", "GGG.GGG", "G.GGG.G", "..NnN..", "...n...", "...n...", "....n..", "....n..", "...nnn.")
private val SP_CASTLE = listOf(
    "..r......r..",
    "..k......k..",
    ".aaa.aa.aaa.",
    ".aAa.aa.aAa.",
    ".aaaaaaaaaa.",
    ".aaaaaaaaaa.",
    ".aAaaNNaaAa.",
    ".aaaaNNaaaa.",
    ".aaaaNNaaaa.",
)
private val SP_TEMPLE = listOf("...k...", "...a...", "..aAa..", "..aaa..", ".aAaAa.", ".aaaaa.", "aaAaAaa", "aaaNaaa", "aaaNaaa")
private val SP_WOMAN = listOf(".hhh.", "hsssh", ".sss.", ".uuu.", "uuuuu", "suuus", "uuuuu", ".s.s.")
private val SP_GIRL = listOf(".hhh.", "hsssh", "hsssh", "hppph", ".ppp.", "sppps", "ppppp", ".s.s.")
private val SP_MAN = listOf(".hhh.", ".sss.", ".sss.", "BBBBB", "sBBBs", ".BBB.", ".n.n.", ".N.N.")
private val SP_PRINCESS = listOf("y.y.y", "yyyyy", "hsssh", "hsssh", "hrrrh", ".rrr.", "srrrs", "rrrrr", ".s.s.")
private val SP_KING = listOf("y.y.y", "yyyyy", ".sss.", ".sss.", "RRRRR", "sRyRs", ".RRR.", ".R.R.", ".N.N.")
private val SP_GRANNY = listOf(".aaa.", "asssa", ".sss.", ".ggg.", "ggggg", "sgggs", "ggggg", ".s.s.")
private val SP_WITCH = listOf("..k...", "..kk..", ".kkkk.", "kkkkkk", ".lkl..", ".lll..", ".uuu..", "uuuuu.", ".n.n..")
private val SP_GIANT = listOf(
    "..GGGGG..",
    ".GgggggG.",
    ".gkgggkg.",
    ".gwkwkwg.",
    "..ggggg..",
    "GgggggggG",
    "g.ggggg.g",
    "g.NNNNN.g",
    "..gg.gg..",
    ".GGG.GGG.",
)
private val SP_FISH = listOf("..mmm...", ".myyym.m", "mkyyyymm", ".myyym.m", "..mmm...")
private val SP_FIRE = listOf("..r..", ".roo.", ".oyo.", "royyo", "nNnNn")
private val SP_CRYSTAL = listOf("..w..", ".wib.", ".ibb.", "ibbbB", "ibbbB", ".bbB.")
private val SP_CAT = listOf("o...o..", "ooooo..", "okoko..", "ooooo.o", ".ooo..o", "ooooooo", "ooooo..", "o.o.o..")
private val SP_HEART = listOf(".rr.rr.", "rwrrrrr", "rrrrrrr", ".rrrrr.", "..rrr..", "...r...")
private val SP_CUKE_PLANT = listOf("GG..GG", "GgGGgG", ".GGGG.", ".l..l.", ".g..g.", ".g..g.")
private val SP_SPROUT = listOf("g...g", "gg.gg", ".ggg.", "..g..", "nnnnn")
private val SP_PUMPKIN = listOf("...G...", ".ooooo.", "oomoomo", "oomoomo", ".ooooo.")
private val SP_PUMPKIN_S = listOf(".G.", "ooo", "omo")
private val SP_FLOWER = listOf(".p.", "pyp", ".p.", ".g.")
private val SP_DOG = listOf("......N.", ".....nkn", "n...nnnn", ".nnnnnn.", ".nnnnnn.", ".n..n.n.")
private val SP_RABBIT = listOf(".w.w.", ".w.w.", ".www.", "wkwkw", ".wpw.", "wwwww")
private val SP_DUCK = listOf("...ww..", "..wkwoo", "...ww..", "wwwwww.", ".wwwww.", "..o.o..")
private val SP_TURTLE = listOf("...GGG...", "..GgGgG..", ".GGGGGGss", "..s...s..")
private val SP_BAT = listOf("uu...uu", "uuuuuuu", ".uwuwu.", "..uuu..")
private val SP_DOLPHIN = listOf("....B....", ".BBBBBBB.", "BBbbbbbkB", "B......BB")
private val SP_CHEST = listOf(".y.y.y.", "yyyyyyy", "NnnynnN", "NnnnnnN", "NNNNNNN")
private val SP_COINS = listOf(".yy..", "yyyyy")
private val SP_LANTERN = listOf(".k.", "rrr", "ryr", "rrr")
private val SP_CRAB = listOf("r.kk.r", "rrrrrr", ".rrrr.", "r.rr.r")
private val SP_SNAKE = listOf("......gg", "g....gkg", "gg..gg..", ".gggg...")
private val SP_SPIDER = listOf("k.k.k", ".kkk.", "kkrkk", "k.k.k")
private val SP_CORAL = listOf("p.p.p", "pp.pp", ".ppp.", "..p..", ".ppp.")
private val SP_BOTTLE = listOf(".n.", ".b.", "bcb", "bcb", "bbb")
private val SP_DOOR = listOf(".AAAA.", "AaaaaA", "AayyaA", "AaaaaA", "AaaaaA", "AaakaA", "AaaaaA", "AaaaaA")
private val SP_STAR = listOf("..y..", ".yyy.", "yyyyy", ".yyy.", ".y.y.")
private val SP_TEAPOT = listOf("..r....", ".rrrr..", "rrwrrrr", ".rrrr..")
private val SP_CUP = listOf("www", "www")
private val SP_LIGHTNING = listOf("..y", ".y.", "yyy", ".y.", "y..")
private val SP_HATCH = listOf("..bb..", ".bbbb.", "bkbbkb", "bbbbbb", "ckcckc", "cccccc", ".cccc.")
private val SP_MONKEY = listOf(".nnn..", "nskskn", "nssssn", ".nnnn.", "nnnnnn", ".n..n.")
private val SP_GULL = listOf("....ww.", "...wkwo", "wwwwww.", ".aawww.", "...o...")
private val SP_CROC = listOf("..G.G.G.....", "GGGGGGGGGkGG", "GgGgGgGgGGGG")
private val SP_CLOTH = listOf("rrRr", "Rrr.")

private val SKY = Color(0xFF9ED8F5)
private val GRASS = Color(0xFF6BCB77)
private val GRASS_D = Color(0xFF4FA85C)
private val SEA_C = Color(0xFF3A8FD0)
private val SEA_L = Color(0xFF7FC8F8)
private val SAND = Color(0xFFF2D58A)
private val WOOD = Color(0xFF8A5A2E)
private val ROCK = Color(0xFF8A8494)

private enum class PicBg { DAY, SEA, SHORE, NIGHT, STORM, DUSK, DAWN, CAVE, ROOM, RIVER, FOREST, FIELD, RAIN, LAKE, DEEP, HILLS, SWAMP, VALLEY }

private fun DrawScope.drawPicBg(bg: PicBg, left: Float, top: Float, px: Float) {
    fun r(x: Float, y: Float, w: Float, h: Float, c: Color) =
        drawRect(c, Offset(left + x * px, top + y * px), Size(w * px, h * px))
    fun sky() = r(0f, 0f, 24f, 14f, SKY)
    fun tufts(y: Float) {
        r(2f, y + 1f, 1f, 1f, GRASS_D); r(7f, y + 2f, 1f, 1f, GRASS_D); r(13f, y + 1f, 1f, 1f, GRASS_D)
        r(19f, y + 2.5f, 1f, 1f, GRASS_D); r(22f, y + 0.5f, 1f, 1f, GRASS_D)
    }
    fun bands() {
        r(0f, 0f, 24f, 3f, Color(0xFF9B6BC8)); r(0f, 3f, 24f, 3f, Color(0xFFE8708A)); r(0f, 6f, 24f, 4f, Color(0xFFF7A34B))
    }
    when (bg) {
        PicBg.DAY -> { sky(); r(0f, 10f, 24f, 4f, GRASS); tufts(10f) }
        PicBg.SEA -> {
            sky(); r(0f, 8f, 24f, 6f, SEA_C); r(0f, 8f, 24f, 0.5f, SEA_L)
            r(3f, 10f, 2f, 0.5f, SEA_L); r(11f, 11f, 3f, 0.5f, SEA_L); r(18f, 9.5f, 2f, 0.5f, SEA_L)
            r(6f, 12.5f, 2f, 0.5f, SEA_L); r(15f, 12.5f, 3f, 0.5f, SEA_L)
        }
        PicBg.SHORE -> {
            sky(); r(0f, 7f, 24f, 3f, SEA_C); r(0f, 7f, 24f, 0.5f, SEA_L); r(4f, 8f, 2f, 0.5f, SEA_L); r(14f, 8.5f, 3f, 0.5f, SEA_L)
            r(0f, 10f, 24f, 4f, SAND); r(0f, 9.6f, 24f, 0.6f, Color.White)
            r(5f, 12f, 1f, 0.5f, Color(0xFFE0B860)); r(17f, 13f, 1f, 0.5f, Color(0xFFE0B860))
        }
        PicBg.NIGHT -> {
            r(0f, 0f, 24f, 14f, Color(0xFF2A2350))
            val stars = listOf(1f to 1f, 5f to 3f, 9f to 1f, 13f to 4f, 16f to 2f, 3f to 6f, 22f to 7f, 11f to 7f)
            for (st in stars) r(st.first, st.second, 0.5f, 0.5f, Color.White)
            drawSprite(SP_MOON, PIC_PAL, left + 19f * px, top + 1f * px, px)
            r(0f, 11f, 24f, 3f, Color(0xFF2E4A3A)); r(0f, 11f, 24f, 0.5f, Color(0xFF3E6A4A))
        }
        PicBg.STORM -> {
            r(0f, 0f, 24f, 14f, Color(0xFF5E6A7A)); r(0f, 0f, 24f, 3f, Color(0xFF3E4656))
            r(2f, 3f, 6f, 1f, Color(0xFF3E4656)); r(13f, 3f, 8f, 1f, Color(0xFF3E4656))
            for (i in 0 until 14) r((i * 7 % 24).toFloat(), (i * 5 % 9).toFloat() + 1f, 0.4f, 1.4f, Color(0xFFB9C4D4))
            r(0f, 9f, 24f, 5f, Color(0xFF2A5A8A))
            r(1f, 9f, 3f, 0.5f, Color.White); r(9f, 9.5f, 4f, 0.5f, Color.White); r(17f, 9f, 3f, 0.5f, Color.White); r(5f, 11.5f, 3f, 0.5f, Color.White)
        }
        PicBg.DUSK -> {
            bands(); r(9f, 6.5f, 6f, 2.5f, Color(0xFFFFD23F)); r(10f, 5.5f, 4f, 1f, Color(0xFFFFD23F))
            r(0f, 9f, 24f, 5f, Color(0xFF5A4A9A))
            r(9f, 10f, 6f, 0.5f, Color(0xFFF7A34B)); r(10f, 11.5f, 4f, 0.5f, Color(0xFFF7A34B)); r(11f, 13f, 2f, 0.5f, Color(0xFFF7A34B))
        }
        PicBg.DAWN -> {
            bands(); r(16f, 7f, 5f, 3f, Color(0xFFFFD23F)); r(17f, 6f, 3f, 1f, Color(0xFFFFD23F))
            r(0f, 10f, 24f, 4f, Color(0xFF3E6A3A)); r(0f, 10f, 24f, 0.5f, Color(0xFF5A8A4A))
        }
        PicBg.CAVE -> {
            val d = Color(0xFF1C1630)
            r(0f, 0f, 24f, 14f, Color(0xFF3A3058)); r(0f, 0f, 24f, 1.5f, d)
            r(3f, 1.5f, 2f, 1f, d); r(3.5f, 2.5f, 1f, 1f, d); r(10f, 1.5f, 3f, 1f, d); r(11f, 2.5f, 1f, 1.5f, d)
            r(18f, 1.5f, 2f, 1f, d); r(18.5f, 2.5f, 1f, 1f, d)
            r(0f, 0f, 1.5f, 14f, d); r(22.5f, 0f, 1.5f, 14f, d)
            r(0f, 12f, 24f, 2f, Color(0xFF4A3E60)); r(6f, 12.5f, 1f, 0.5f, Color(0xFF5E5078)); r(15f, 13f, 1.5f, 0.5f, Color(0xFF5E5078))
        }
        PicBg.ROOM -> {
            r(0f, 0f, 24f, 10f, Color(0xFFF4DDB8))
            for (x in listOf(10f, 14f, 18f, 22f)) r(x, 0f, 0.5f, 10f, Color(0xFFEBCFA4))
            r(2f, 2f, 6f, 5f, Pal.outline); r(2.5f, 2.5f, 5f, 4f, SKY)
            r(4.75f, 2.5f, 0.5f, 4f, Pal.outline); r(2.5f, 4.25f, 5f, 0.5f, Pal.outline)
            r(0f, 9.5f, 24f, 0.5f, Color(0xFFB0703C)); r(0f, 10f, 24f, 4f, Color(0xFFC98A4A))
            r(0f, 12f, 24f, 0.3f, Color(0xFFA8703A)); r(6f, 10f, 0.3f, 2f, Color(0xFFA8703A)); r(15f, 12f, 0.3f, 2f, Color(0xFFA8703A))
        }
        PicBg.RIVER -> {
            r(0f, 0f, 24f, 6f, SKY); r(0f, 6f, 24f, 8f, GRASS)
            r(0f, 9.5f, 24f, 3f, SEA_C); r(0f, 9.5f, 24f, 0.4f, GRASS_D)
            r(2f, 10f, 3f, 0.5f, SEA_L); r(10f, 11f, 4f, 0.5f, SEA_L); r(18f, 10.3f, 3f, 0.5f, SEA_L)
            r(3f, 7f, 1f, 1f, GRASS_D); r(15f, 7.5f, 1f, 1f, GRASS_D); r(21f, 13f, 1f, 1f, GRASS_D)
        }
        PicBg.FOREST -> {
            sky()
            for (i in 0..5) {
                val x = i * 4f
                val y = (i % 2).toFloat()
                r(x, 4f + y, 4f, 7f, Color(0xFF3E8E4A)); r(x + 1f, 3f + y, 2f, 1f, Color(0xFF3E8E4A))
            }
            r(0f, 10f, 24f, 4f, GRASS); tufts(10f)
        }
        PicBg.FIELD -> {
            val m = Color(0xFF8AA8C8)
            sky(); r(0f, 5f, 6f, 3f, m); r(1f, 4f, 4f, 1f, m); r(2f, 3f, 2f, 1f, m)
            r(14f, 5f, 10f, 3f, m); r(16f, 4f, 6f, 1f, m); r(18f, 3f, 2f, 1f, m)
            r(0f, 8f, 24f, 6f, Color(0xFFA8E06A)); r(0f, 8f, 24f, 0.4f, Color(0xFF8A6A3A))
            for (y in listOf(9.5f, 11f, 12.5f)) r(0f, y, 24f, 0.4f, GRASS)
        }
        PicBg.RAIN -> {
            val cl = Color(0xFF6E7888)
            r(0f, 0f, 24f, 14f, Color(0xFF9AA4B4)); r(0f, 0f, 24f, 2f, cl); r(3f, 2f, 7f, 1.5f, cl); r(14f, 2f, 8f, 1.5f, cl)
            r(0f, 11f, 24f, 3f, GRASS_D); r(4f, 12f, 6f, 1f, Color(0xFF7FA8D0))
            for (i in 0 until 16) r((i * 5 % 24).toFloat(), 3f + (i * 3 % 8).toFloat(), 0.4f, 1.2f, Color(0xFF3A6FB0))
        }
        PicBg.LAKE -> {
            sky(); r(0f, 5f, 9f, 3f, GRASS_D); r(1f, 4f, 6f, 1f, GRASS_D); r(15f, 6f, 9f, 2f, GRASS_D); r(17f, 5f, 5f, 1f, GRASS_D)
            r(0f, 8f, 24f, 6f, SEA_C); r(0f, 7.6f, 24f, 0.5f, SAND)
            r(3f, 9.5f, 3f, 0.5f, SEA_L); r(14f, 11f, 4f, 0.5f, SEA_L); r(8f, 12.5f, 2f, 0.5f, SEA_L)
        }
        PicBg.DEEP -> {
            r(0f, 0f, 24f, 5f, Color(0xFF4A8FD0)); r(0f, 5f, 24f, 5f, Color(0xFF3A6FB0)); r(0f, 10f, 24f, 2f, Color(0xFF2A5A9A))
            r(0f, 12f, 24f, 2f, SAND)
            r(5f, 2f, 0.6f, 0.6f, SEA_L); r(6f, 4f, 0.5f, 0.5f, SEA_L); r(20f, 3f, 0.6f, 0.6f, SEA_L); r(19f, 6f, 0.5f, 0.5f, SEA_L)
        }
        PicBg.HILLS -> {
            sky()
            for (i in 0 until 8) r(12f - i * 1.5f, 2f + i, 3f + i * 3f, 1f, Color(0xFF7A8AA0))
            r(12f, 2f, 3f, 1f, Color.White); r(11f, 3f, 5f, 0.6f, Color.White)
            r(0f, 10f, 24f, 4f, GRASS); tufts(10f)
        }
        PicBg.SWAMP -> {
            val mud = Color(0xFF7A5A3A)
            val bub = Color(0xFF9A7A5A)
            sky(); r(0f, 6f, 24f, 2f, GRASS); r(0f, 8f, 24f, 6f, mud)
            r(3f, 9f, 1f, 1f, bub); r(15f, 10f, 1.2f, 1.2f, bub); r(20f, 12f, 1f, 1f, bub); r(6f, 12f, 0.8f, 0.8f, bub)
            r(9f, 11f, 5f, 0.5f, Color(0xFF5A3E26))
        }
        PicBg.VALLEY -> {
            val h1 = Color(0xFFA8E06A)
            val h2 = Color(0xFF8AD07A)
            r(0f, 0f, 24f, 14f, Color(0xFFB8E4F8))
            r(0f, 7f, 10f, 7f, h1); r(1f, 6f, 7f, 1f, h1); r(2f, 5f, 4f, 1f, h1)
            r(9f, 8f, 15f, 6f, h2); r(12f, 7f, 10f, 1f, h2); r(14f, 6f, 6f, 1f, h2)
            r(0f, 11f, 24f, 3f, GRASS)
        }
    }
}

/** Draws the page picture [pic], 24 x 14 art pixels of size [px]. */
private fun DrawScope.drawPagePic(pic: PagePic, left: Float, top: Float, px: Float) {
    fun r(x: Float, y: Float, w: Float, h: Float, c: Color) =
        drawRect(c, Offset(left + x * px, top + y * px), Size(w * px, h * px))
    fun s(rows: List<String>, x: Float, y: Float, scale: Float = 1f, pal: Map<Char, Color> = PIC_PAL, flip: Boolean = false) =
        drawSprite(rows, pal, left + x * px, top + y * px, px * scale, flip = flip)
    fun bg(b: PicBg) = drawPicBg(b, left, top, px)
    fun table() {
        r(4f, 9f, 16f, 1f, WOOD); r(5f, 10f, 1f, 3.5f, WOOD); r(18f, 10f, 1f, 3.5f, WOOD)
    }
    fun cage(x: Float, y: Float, w: Float, h: Float) {
        r(x, y, w, 0.6f, WOOD); r(x, y + h - 0.6f, w, 0.6f, WOOD)
        for (i in 0..5) r(x + i * (w - 0.5f) / 5f, y, 0.5f, h, WOOD)
    }
    fun ring(x: Float, y: Float) {
        val c = Color(0xFFFFD23F)
        r(x, y, 2.6f, 0.5f, c); r(x, y + 1.1f, 2.6f, 0.5f, c); r(x, y, 0.5f, 1.6f, c); r(x + 2.1f, y, 0.5f, 1.6f, c)
    }
    val red = Color(0xFFE8504A)
    when (pic) {
        PagePic.VILLAGE_SEA -> { bg(PicBg.SHORE); s(SP_SUN, 19f, 1f); s(SP_HOUSE, 2f, 3f); s(SP_PALM, 11f, 2f, 0.9f); s(SP_BOAT, 15f, 6f) }
        PagePic.SHIP -> { bg(PicBg.SEA); s(SP_SUN, 2f, 1f); s(SP_SHIP, 6f, 2f); s(SP_BIRD, 18f, 2f); s(SP_BIRD, 21f, 4f) }
        PagePic.FAREWELL -> { bg(PicBg.SHORE); s(SP_CLOUD, 2f, 1f); s(SP_SHIP, 14f, 3.2f, 0.5f); s(SP_WOMAN, 5f, 5f) }
        PagePic.RICHES -> {
            bg(PicBg.ROOM); s(SP_CHEST, 9f, 7.8f, 1.2f); s(SP_COINS, 3f, 12f); s(SP_COINS, 18f, 12.5f)
            s(SP_STAR, 13f, 4f, 0.5f); s(SP_STAR, 18f, 6f, 0.5f)
        }
        PagePic.REUNION -> { bg(PicBg.SHORE); s(SP_SHIP, 16f, 3.2f, 0.5f); s(SP_WOMAN, 6f, 5f); s(SP_MAN, 11f, 5f); s(SP_HEART, 8.5f, 1.5f, 0.5f) }
        PagePic.STORM -> { bg(PicBg.STORM); s(SP_SHIP, 5f, 2.5f); s(SP_LIGHTNING, 18f, 1f, 1.2f) }
        PagePic.STONE -> { bg(PicBg.SHORE); s(SP_WEEP, 4f, 4.5f, 0.75f); r(18f, 12f, 2f, 1f, ROCK); s(SP_BIRD, 17f, 2f) }
        PagePic.HUT_NIGHT -> { bg(PicBg.NIGHT); s(SP_HUT, 4f, 5f); s(SP_TREE, 13f, 3.5f); s(SP_TREE, 18f, 5f, 0.8f) }
        PagePic.GIANT -> { bg(PicBg.FOREST); s(SP_HUT, 17f, 7.5f, 0.6f); s(SP_GIANT, 6f, 3.5f, 1.05f) }
        PagePic.GOLD_CUCUMBER -> { bg(PicBg.DAY); s(SP_CUKE, 6.5f, 0.5f, 0.85f); s(SP_FLOWER, 2f, 9f); s(SP_FLOWER, 20f, 9.5f) }
        PagePic.MOUNTAIN -> { bg(PicBg.HILLS); s(SP_CLOUD, 1f, 2f); s(SP_WOMAN, 17f, 8.5f, 0.6f) }
        PagePic.CHASE -> { bg(PicBg.FOREST); s(SP_GIANT, 2f, 6f, 0.75f); s(SP_GIRL, 15f, 6f) }
        PagePic.CUCUMBER_FIELD -> {
            bg(PicBg.FIELD); s(SP_SUN, 19.5f, 0.5f)
            s(SP_CUKE_PLANT, 2f, 7.5f); s(SP_CUKE_PLANT, 9f, 7.5f); s(SP_CUKE_PLANT, 16f, 7.5f)
        }
        PagePic.MUD -> { bg(PicBg.SWAMP); s(SP_GIANT.take(4), 8f, 4.2f); r(6f, 8f, 12f, 0.5f, Color(0xFF7A5A3A)) }
        PagePic.HUG -> { bg(PicBg.ROOM); s(SP_WOMAN, 9f, 5.5f); s(SP_GIRL, 13f, 5.5f); s(SP_HEART, 11f, 2f, 0.6f) }
        PagePic.HOUSE -> { bg(PicBg.DAY); s(SP_CLOUD, 14f, 0.5f); s(SP_HOUSE, 3f, 2f); s(SP_TREE, 14f, 3f); s(SP_FLOWER, 19f, 9f); s(SP_FLOWER, 21f, 9.5f) }
        PagePic.RIVER -> { bg(PicBg.RIVER); s(SP_TREE, 2f, 1f); s(SP_TREE, 19f, 1.5f, 0.9f); s(SP_CLOTH, 11f, 10.2f) }
        PagePic.GRANNY_HUT -> { bg(PicBg.FOREST); s(SP_HUT, 3f, 5f); s(SP_GRANNY, 14f, 5.5f) }
        PagePic.SOUP -> { bg(PicBg.ROOM); s(SP_POT, 10f, 3f, 0.7f) }
        PagePic.PUMPKINS -> { bg(PicBg.DAY); s(SP_PUMPKIN_S, 4f, 10.5f); s(SP_PUMPKIN, 8.5f, 9f); s(SP_PUMPKIN, 14.5f, 7.5f, 1.3f) }
        PagePic.SNAKES -> {
            bg(PicBg.ROOM); s(SP_PUMPKIN, 9f, 8.5f, 1.2f); s(SP_SNAKE, 2f, 10f)
            s(SP_SPIDER, 18f, 9.5f, 1.2f); s(SP_SNAKE, 15f, 11f, 1f, PIC_PAL, true)
        }
        PagePic.HEART -> {
            bg(PicBg.DAY); s(SP_HEART, 7.5f, 1.5f, 1.3f); s(SP_STAR, 3f, 2f, 0.5f); s(SP_STAR, 19f, 3f, 0.5f)
            s(SP_FLOWER, 3f, 9f); s(SP_FLOWER, 6f, 10f); s(SP_FLOWER, 19f, 9.5f)
        }
        PagePic.DOG_FOREST -> { bg(PicBg.FOREST); s(SP_MAN, 6f, 5.5f); s(SP_DOG, 12f, 7.8f) }
        PagePic.DEER -> { bg(PicBg.FOREST); s(SP_KANCIL, 7f, 5f, 1.5f); s(SP_TREE, 18f, 3f) }
        PagePic.PATH -> { bg(PicBg.DAY); r(0f, 11f, 24f, 2f, SAND); s(SP_TREE, 1f, 2.5f); s(SP_TREE, 18f, 3f, 0.9f); s(SP_MAN, 10f, 4.5f) }
        PagePic.VILLAGE -> { bg(PicBg.DAY); s(SP_HOUSE, 1f, 2f); s(SP_HOUSE, 11.5f, 3.8f, 0.8f); s(SP_TREE, 19.5f, 3f) }
        PagePic.LAKE_BOAT -> { bg(PicBg.LAKE); s(SP_SUN, 19f, 1f); s(SP_BOAT, 7f, 6.5f, 1.3f) }
        PagePic.FOREST -> { bg(PicBg.FOREST); s(SP_TREE, 2f, 3f); s(SP_TREE, 9f, 1.5f, 1.15f); s(SP_TREE, 17f, 3f) }
        PagePic.DAWN_ROOSTER -> { bg(PicBg.DAWN); s(SP_ROOSTER, 4f, 1.5f, 0.68f) }
        PagePic.GOLD_FISH -> { bg(PicBg.LAKE); s(SP_CLOUD, 15f, 1f); r(9.2f, 0f, 0.3f, 10.8f, Pal.outline); s(SP_FISH, 9f, 8.6f, 1.1f) }
        PagePic.GIRL -> { bg(PicBg.RIVER); s(SP_TREE, 20f, 0f, 0.8f); s(SP_GIRL, 5f, 1.8f); s(SP_FLOWER, 14f, 6.5f); s(SP_FLOWER, 17f, 7f) }
        PagePic.FIELD -> { bg(PicBg.FIELD); s(SP_SUN, 8f, 0.5f); s(SP_HUT, 16f, 3.5f, 0.7f); s(SP_MAN, 5f, 5f) }
        PagePic.MEAL -> {
            bg(PicBg.ROOM); table(); s(SP_POT, 6f, 4.4f, 0.38f)
            r(12f, 8.5f, 6f, 0.5f, Color.White); s(SP_FISH, 12.5f, 5.3f, 0.65f)
        }
        PagePic.RAIN -> { bg(PicBg.RAIN); s(SP_HOUSE, 3f, 4.5f, 0.75f); s(SP_TREE, 16f, 4f) }
        PagePic.LAKE_ISLAND -> { bg(PicBg.LAKE); r(7f, 10f, 10f, 1.5f, SAND); r(8f, 9.4f, 8f, 1f, GRASS); s(SP_TREE, 10f, 2.2f, 0.9f); s(SP_BIRD, 4f, 2f) }
        PagePic.CASTLE -> { bg(PicBg.DAY); s(SP_CLOUD, 1f, 1f); s(SP_CLOUD, 17f, 2f); s(SP_CASTLE, 6f, 1.5f) }
        PagePic.WITCH -> { bg(PicBg.NIGHT); s(SP_WITCH, 8f, 2.5f, 1.05f); s(SP_SNAIL, 15f, 9f, 0.35f) }
        PagePic.SNAIL -> { bg(PicBg.RIVER); s(SP_FLOWER, 2f, 6.5f); s(SP_SNAIL, 6f, 2f, 0.75f) }
        PagePic.PRINCESS -> { bg(PicBg.ROOM); s(SP_PRINCESS, 10f, 4.5f); s(SP_FLOWER, 17f, 9f); s(SP_FLOWER, 19f, 9.5f) }
        PagePic.KING -> { bg(PicBg.ROOM); r(0f, 0f, 24f, 1f, Color(0xFFA8323A)); r(19f, 1f, 3f, 9f, red); s(SP_KING, 10f, 4.5f) }
        PagePic.TEMPLE -> { bg(PicBg.DAY); s(SP_CLOUD, 1f, 1f); s(SP_CANDI, 5.5f, 0.6f, 0.75f) }
        PagePic.TEMPLES_NIGHT -> { bg(PicBg.NIGHT); s(SP_TEMPLE, 1f, 3f); s(SP_TEMPLE, 8.5f, 2f); s(SP_TEMPLE, 15f, 3f) }
        PagePic.FIRE_NIGHT -> { bg(PicBg.NIGHT); s(SP_FIRE, 9.5f, 7f, 1.2f); s(SP_GIRL, 3f, 5.5f); s(SP_GIRL, 16f, 5.5f, 1f, PIC_PAL, true) }
        PagePic.STATUE -> {
            bg(PicBg.DAY); r(8f, 11f, 8f, 2f, ROCK); r(8f, 11f, 8f, 0.5f, Color(0xFFB0AABB))
            s(SP_PRINCESS, 9.5f, 2f, 1f, STONE_PAL)
        }
        PagePic.MARKET -> { bg(PicBg.DAY); s(SP_STALLS, 4f, 1.5f, 0.85f); s(SP_GIRL, 0.5f, 5.5f); s(SP_GRANNY, 19f, 5.5f) }
        PagePic.FLOWERS -> {
            bg(PicBg.RIVER); s(SP_FLOWER, 2f, 6.5f); s(SP_FLOWER, 6f, 7f); s(SP_FLOWER, 15f, 6.5f); s(SP_FLOWER, 19f, 7f)
            s(SP_STAR, 8f, 9.8f, 0.4f); s(SP_STAR, 13f, 10.4f, 0.4f); s(SP_FISH, 17f, 10.3f, 0.3f)
        }
        PagePic.NIGHT -> { bg(PicBg.NIGHT); s(SP_HOUSE, 8f, 5f, 0.7f); s(SP_STAR, 3f, 2f, 0.6f); s(SP_STAR, 12f, 1f, 0.5f) }
        PagePic.BEACH -> { bg(PicBg.SHORE); s(SP_SUN, 18f, 1f); s(SP_PALM, 3f, 2f); s(SP_CRAB, 15f, 11f) }
        PagePic.WAVES -> {
            bg(PicBg.SEA); s(SP_CLOUD, 3f, 1f); s(SP_CLOUD, 15f, 2f)
            for (i in 0 until 5) {
                val x = i * 5f
                r(x, 7.5f, 3f, 1f, Color.White); r(x + 1f, 6.8f, 1.5f, 0.7f, Color.White)
            }
            r(0f, 9f, 24f, 0.6f, SEA_L)
        }
        PagePic.NYALE -> {
            bg(PicBg.SHORE); s(SP_MAN, 19f, 4f, 0.8f)
            val cols = listOf(Pal.pink, Pal.purple, Pal.green, Pal.yellow, Pal.blue, Pal.orange)
            for (i in 0 until 9) {
                val x = 1f + i * 1.9f
                val y = 11f + (i % 3) * 0.9f
                val c = cols[i % cols.size]
                r(x, y, 1.2f, 0.5f, c); r(x + 0.8f, y + 0.4f, 0.8f, 0.5f, c)
            }
        }
        PagePic.MONKEY -> { bg(PicBg.FOREST); s(SP_HUT, 16f, 5f); s(SP_LUTUNG, 4.5f, 3f, 0.7f) }
        PagePic.POND -> {
            bg(PicBg.FOREST); r(6f, 10.5f, 12f, 2.5f, SEA_C); r(7f, 10f, 10f, 0.5f, SEA_C)
            r(8f, 11f, 3f, 0.4f, SEA_L); r(13f, 12f, 3f, 0.4f, SEA_L)
            s(SP_FLOWER, 3f, 9.5f); s(SP_FLOWER, 19f, 9.5f); s(SP_STAR, 11f, 6f, 0.5f)
        }
        PagePic.EGG_FALL -> { bg(PicBg.DAY); s(SP_BIRD, 14f, 1f, 2f); s(SP_EGG, 11f, 6f, 0.35f); s(SP_MAN, 3f, 3.5f, 0.85f) }
        PagePic.ROOSTER -> { bg(PicBg.DAY); s(SP_SUN, 19f, 1f); s(SP_ROOSTER, 5f, 1f, 0.72f) }
        PagePic.ROOSTERS -> {
            bg(PicBg.DAY); s(SP_STAR, 10.5f, 2f, 0.5f)
            s(SP_ROOSTER, 0.5f, 3f, 0.55f); s(SP_ROOSTER, 12.5f, 3f, 0.55f, PIC_PAL, true)
        }
        PagePic.FRUIT_TREE -> {
            bg(PicBg.DAY); s(SP_TREE, 12f, 0f, 1.3f)
            r(13.5f, 2.5f, 1f, 1f, red); r(16.5f, 1.8f, 1f, 1f, red); r(15f, 4.5f, 1f, 1f, red); r(18f, 4f, 1f, 1f, red)
            s(SP_KANCIL, 2f, 5.5f, 1.3f)
        }
        PagePic.CROCS -> { bg(PicBg.RIVER); s(SP_KANCIL, 16f, 3.5f); s(SP_CROC, 1f, 9.6f); s(SP_CROC, 11f, 10.4f, 1f, PIC_PAL, true) }
        PagePic.KANCIL_HOP -> {
            bg(PicBg.RIVER); s(SP_CROC, 0f, 10f, 0.75f); s(SP_CROC, 8f, 10f, 0.75f); s(SP_CROC, 16f, 10f, 0.75f)
            s(SP_KANCIL, 9.5f, 5f)
        }
        PagePic.SCARECROW -> { bg(PicBg.DAY); s(SP_SCARECROW, 3f, 0.5f, 0.82f); s(SP_CUKE_PLANT, 17f, 7.5f) }
        PagePic.CAGE -> { bg(PicBg.DAY); s(SP_KANCIL, 9f, 7f, 1.1f); cage(7f, 4f, 10f, 8.5f) }
        PagePic.DOG -> { bg(PicBg.NIGHT); s(SP_KANCIL, 3f, 8f); cage(1.5f, 6f, 8f, 7f); s(SP_DOG, 13f, 6.8f, 1.2f) }
        PagePic.SPROUT -> {
            bg(PicBg.DAY); s(SP_SUN, 19.5f, 0.5f); s(SP_SPROUT, 4f, 7.5f, 1.3f); s(SP_SPROUT, 15f, 7.5f, 1.3f)
            s(SP_MONKEY, 9.5f, 6.5f, 0.8f)
        }
        PagePic.BANANA -> { bg(PicBg.DAY); s(SP_SUN, 19f, 1f); s(SP_BANANA, 4f, 0.5f, 0.8f) }
        PagePic.TURTLE -> { bg(PicBg.RIVER); s(SP_BANANA, 14f, 0f, 0.55f); s(SP_TURTLE, 2f, 5.5f, 1.4f) }
        PagePic.BANANA_MONKEY -> { bg(PicBg.DAY); s(SP_BANANA, 4f, 0.5f, 0.8f); s(SP_MONKEY, 8.5f, 0.5f, 0.85f) }
        PagePic.ELEPHANT -> { bg(PicBg.FOREST); s(SP_ELEPHANT, 4f, 3.5f, 0.85f); s(SP_ANTS, 15f, 12.5f, 0.55f) }
        PagePic.ANTS -> {
            bg(PicBg.DAY); s(SP_CLOUD, 2f, 1f)
            val n = Color(0xFFB0703C)
            r(14f, 9f, 7f, 3f, n); r(15f, 8f, 5f, 1f, n); r(16f, 7f, 3f, 1f, n); r(17f, 9.5f, 1f, 1.5f, Color(0xFF6E4424))
            s(SP_ANTS, 1f, 12f)
        }
        PagePic.EGG_BEACH -> { bg(PicBg.SHORE); s(SP_SUN, 19f, 1f); s(SP_EGG, 7f, 6f, 0.7f); s(SP_CRAB, 16f, 10.5f) }
        PagePic.SEA -> {
            bg(PicBg.SEA); s(SP_SUN, 19f, 1f); s(SP_BIRD, 4f, 2f); s(SP_BIRD, 8f, 3.5f)
            s(SP_TURTLE, 12f, 9.5f, 0.8f); s(SP_FISH, 3f, 11f, 0.5f)
        }
        PagePic.PALM_EGG -> {
            bg(PicBg.SHORE); s(SP_PALM, 3f, 1f, 1.1f); s(SP_EGG, 10.5f, 8.5f, 0.5f)
            r(10.7f, 8.6f, 4.6f, 1f, GRASS); s(SP_CRAB, 17f, 10.5f)
        }
        PagePic.EGG_CRACK -> {
            bg(PicBg.NIGHT); s(SP_EGG, 7f, 4.5f, 0.7f)
            r(8f, 8f, 1f, 0.4f, Pal.outline); r(9f, 7.6f, 1f, 0.4f, Pal.outline); r(10f, 8f, 1f, 0.4f, Pal.outline)
            r(11f, 7.6f, 1f, 0.4f, Pal.outline); r(12f, 8f, 1f, 0.4f, Pal.outline)
            s(SP_STAR, 4f, 3f, 0.4f); s(SP_STAR, 16f, 5f, 0.4f)
        }
        PagePic.HATCHLING -> { bg(PicBg.SHORE); s(SP_HATCH, 8f, 5f, 1.2f); s(SP_CRAB, 15f, 9f, 1.2f); s(SP_HEART, 12.5f, 2.5f, 0.4f) }
        PagePic.DRAGON -> { bg(PicBg.HILLS); s(SP_DRAGON, 5f, 1f, 0.75f) }
        PagePic.RABBIT -> {
            bg(PicBg.FOREST); s(SP_DRAGON, 1f, 4f, 0.5f); s(SP_RABBIT, 15f, 7.2f, 1.1f)
            r(11f, 12f, 0.8f, 0.8f, red); r(12.2f, 11.6f, 0.8f, 0.8f, red); r(11.6f, 12.6f, 0.8f, 0.8f, Pal.purple)
        }
        PagePic.FIRE -> { bg(PicBg.NIGHT); s(SP_DRAGON, 2f, 4f, 0.5f); s(SP_FIRE, 13f, 7f, 1.2f); s(SP_HOUSE, 19f, 6.5f, 0.5f) }
        PagePic.VALLEY -> { bg(PicBg.VALLEY); s(SP_CLOUD, 2f, 4f); s(SP_CLOUD, 13f, 5f); s(SP_RABBIT, 17f, 8f, 0.9f) }
        PagePic.LETTER -> { bg(PicBg.ROOM); s(SP_LETTER, 9.5f, 3f, 0.8f) }
        PagePic.DUCK -> { bg(PicBg.LAKE); s(SP_HOUSE, 1f, 3f, 0.55f); s(SP_DUCK, 9f, 6f, 1.3f) }
        PagePic.TEA -> { bg(PicBg.ROOM); table(); s(SP_TEAPOT, 7f, 5f); s(SP_CUP, 13f, 6.6f, 1.2f); s(SP_CUP, 16.5f, 6.6f, 1.2f) }
        PagePic.CRAB -> { bg(PicBg.SHORE); s(SP_CRAB, 5f, 8f, 1.5f); s(SP_CRAB, 14f, 10f); s(SP_HEART, 11f, 4f, 0.4f) }
        PagePic.CAVE -> {
            bg(PicBg.DAY)
            val dark = Color(0xFF1C1630)
            r(4f, 1f, 16f, 10f, Color(0xFF7A7088)); r(5f, 0.5f, 14f, 0.5f, Color(0xFF7A7088))
            r(8f, 4f, 8f, 7f, dark); r(9f, 3f, 6f, 1f, dark)
            s(SP_STAR, 13.5f, 5f, 0.4f)
            r(10f, 1f, 4f, 10f, Color(0xAA7FC8F8)); r(10.8f, 1f, 0.4f, 10f, Color(0xCCFFFFFF)); r(12.6f, 2f, 0.4f, 9f, Color(0xCCFFFFFF))
            r(7f, 10.5f, 10f, 1.5f, SEA_C); s(SP_CRAB, 2f, 10.5f)
        }
        PagePic.CAVE_FORK -> {
            bg(PicBg.CAVE)
            val hole = Color(0xFF15101F)
            r(3f, 5f, 6f, 7f, hole); r(4f, 4f, 4f, 1f, hole); r(15f, 5f, 6f, 7f, hole); r(16f, 4f, 4f, 1f, hole)
            s(SP_CRYSTAL, 4.5f, 7f, 0.6f); s(SP_CRYSTAL, 6.5f, 8.5f, 0.5f); r(16f, 11f, 4f, 0.6f, SEA_L)
            s(SP_CRAB, 10.5f, 10f)
        }
        PagePic.CRYSTALS -> {
            bg(PicBg.CAVE); s(SP_CRYSTAL, 3f, 6f, 1.2f); s(SP_CRYSTAL, 8.5f, 3.5f, 1.6f, PINK_PAL)
            s(SP_CRYSTAL, 15f, 5f, 1.3f, GREEN_PAL); s(SP_CRYSTAL, 19f, 7.5f, 0.9f, PINK_PAL); s(SP_STAR, 13f, 3f, 0.35f)
        }
        PagePic.STONE_DOOR -> { bg(PicBg.CAVE); s(SP_CRYSTAL, 3f, 7f, 0.7f); s(SP_DOOR, 8.5f, 2.5f, 1.15f); s(SP_CRAB, 17f, 10f) }
        PagePic.BAT -> { bg(PicBg.CAVE); s(SP_BAT, 8f, 3.5f, 1.4f); s(SP_TEAPOT, 15f, 9f); s(SP_CRAB, 3f, 10f) }
        PagePic.UNDER_RIVER -> {
            bg(PicBg.CAVE); r(1.5f, 10f, 21f, 2.5f, SEA_C); r(4f, 10.6f, 3f, 0.4f, SEA_L); r(14f, 11.4f, 4f, 0.4f, SEA_L)
            r(15f, 9.6f, 5f, 0.8f, GRASS); s(SP_CRAB, 4f, 6f)
        }
        PagePic.LEAF_BOAT -> {
            bg(PicBg.CAVE); r(0f, 10f, 24f, 4f, Color(0xFF2A5A9A))
            r(6f, 9f, 11f, 1.2f, GRASS); r(7f, 10.2f, 9f, 0.8f, Color(0xFF3E8E4A)); s(SP_CRAB, 9.5f, 5.2f)
            s(SP_FISH, 2f, 11.5f, 0.35f); s(SP_FISH, 18f, 12f, 0.35f, PIC_PAL, true)
        }
        PagePic.SUNSET -> { bg(PicBg.DUSK); s(SP_BIRD, 4f, 2f); s(SP_BIRD, 7f, 3f); s(SP_BOTTLE, 16f, 9f, 1.1f) }
        PagePic.STAIRS -> {
            bg(PicBg.CAVE); r(20f, 0f, 3f, 2f, Color(0xFFFFE08A))
            for (i in 0 until 6) {
                r(3f + i * 3f, 11f - i * 1.6f, 3.2f, 1f + i * 1.6f, Color(0xFF6F6680))
                r(3f + i * 3f, 11f - i * 1.6f, 3.2f, 0.4f, Color(0xFF9A90AA))
            }
            s(SP_CRAB, 3.5f, 7f)
        }
        PagePic.HILLTOP -> {
            bg(PicBg.SEA); s(SP_CLOUD, 2f, 1f); s(SP_SUN, 19f, 1f)
            r(3f, 9f, 18f, 2f, SAND); r(5f, 7.5f, 14f, 1.5f, GRASS); r(7f, 6.5f, 10f, 1f, GRASS)
            s(SP_PALM, 6f, 3.6f, 0.45f); s(SP_HOUSE, 12f, 3.4f, 0.35f); s(SP_TREE, 16f, 3.8f, 0.35f)
        }
        PagePic.LANTERNS -> {
            bg(PicBg.NIGHT); r(0f, 6f, 24f, 0.3f, Color(0xFF8A7A9A))
            s(SP_LANTERN, 1.5f, 6.1f); s(SP_LANTERN, 6f, 6.1f, 1f, LANT_Y); s(SP_LANTERN, 10.5f, 6.1f, 1f, LANT_P)
            s(SP_LANTERN, 15f, 6.1f); s(SP_LANTERN, 19.5f, 6.1f, 1f, LANT_Y)
            s(SP_GIRL, 10f, 8.5f, 0.7f)
        }
        PagePic.MARKET_NIGHT -> { bg(PicBg.NIGHT); s(SP_STALLS, 4f, 2.5f, 0.9f) }
        PagePic.RING_TOSS -> {
            bg(PicBg.NIGHT); s(SP_LANTERN, 1f, 1f); s(SP_LANTERN, 13f, 1.5f, 1f, LANT_Y)
            r(3f, 9f, 18f, 1f, WOOD); r(4f, 10f, 1f, 3f, WOOD); r(19f, 10f, 1f, 3f, WOOD)
            val peg = Color(0xFFFFF1D0)
            r(7f, 6f, 0.8f, 3f, peg); r(12f, 6f, 0.8f, 3f, peg); r(17f, 6f, 0.8f, 3f, peg)
            ring(6.1f, 7.3f); ring(15.5f, 3.5f)
        }
        PagePic.STAR_DOLL -> { bg(PicBg.NIGHT); s(SP_STAR, 9.5f, 4f, 1.5f); s(SP_GIRL, 4f, 6f, 0.8f); s(SP_WOMAN, 17f, 5.5f, 0.9f) }
        PagePic.CAT -> { bg(PicBg.NIGHT); s(SP_LANTERN, 3f, 2f); s(SP_LANTERN, 15f, 5f, 1f, LANT_Y); s(SP_CAT, 9f, 4.5f, 1.1f) }
        PagePic.GRILLED_FISH -> {
            bg(PicBg.NIGHT); s(SP_FIRE, 4f, 7.5f); r(9f, 8.5f, 6f, 0.4f, WOOD); s(SP_FISH, 9.5f, 6.4f, 0.7f)
            s(SP_CAT, 16f, 6.5f, 0.75f)
        }
        PagePic.PAPER_BOAT -> { bg(PicBg.SEA); s(SP_SUN, 19f, 1f); s(SP_BIRD, 17f, 5f); s(SP_PAPERBOAT, 4f, 2.2f, 0.75f) }
        PagePic.TURTLE_NET -> {
            bg(PicBg.SHORE); s(SP_CRAB, 1.5f, 10f); s(SP_TURTLE, 7f, 8.5f, 1.3f)
            val nc = Color(0xFF6F6680)
            for (i in 0..5) r(7f + i * 2.2f, 8f, 0.25f, 5f, nc)
            for (j in 0..3) r(6.5f, 8.2f + j * 1.4f, 12.5f, 0.25f, nc)
        }
        PagePic.CORAL -> {
            bg(PicBg.DEEP); s(SP_CORAL, 2f, 7.5f); s(SP_CORAL, 18f, 7f, 1.1f, ORANGE_PAL); s(SP_CORAL, 6f, 8.5f, 0.7f, ORANGE_PAL)
            s(SP_TURTLE, 8f, 3.5f, 1.2f); s(SP_FISH, 17f, 2f, 0.5f); s(SP_CRAB, 12f, 10.5f, 0.7f)
        }
        PagePic.GULL -> { bg(PicBg.SHORE); s(SP_STAR, 3f, 2f, 0.5f); s(SP_GULL, 8f, 4f, 1.5f); s(SP_TURTLE, 15f, 9.5f, 0.8f) }
        PagePic.DOLPHINS -> {
            bg(PicBg.SEA); s(SP_CLOUD, 15f, 0.5f, 1.2f, STONE_PAL)
            s(SP_DOLPHIN, 2f, 5.5f, 1.1f); s(SP_DOLPHIN, 13f, 4.5f, 1.1f, PIC_PAL, true)
        }
        PagePic.TREEHOUSE -> {
            bg(PicBg.SEA); r(4f, 10.5f, 16f, 2f, SAND); r(5f, 10f, 14f, 0.6f, SAND)
            s(SP_TREE, 8f, -0.5f, 1.4f); s(SP_HUT, 9.6f, 2f, 0.65f); s(SP_DOLPHIN, 19f, 11f, 0.5f)
        }
    }
}

/** The small picture at the top of a page. */
@Composable
private fun PagePicture(pic: PagePic, modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(24f / 14f).border(2.dp, Pal.outline).clipToBounds()) {
        drawPagePic(pic, 0f, 0f, size.width / 24f)
    }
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

/** A wooden desk under the open book, a little dimmed. */
private fun Modifier.readingDesk(): Modifier = this.background(Color(0xFF5A3A22)).drawBehind {
    val plank = 34.dp.toPx()
    val line = 2.dp.toPx()
    val seamColor = Color(0xFF452A18)
    var y = 0f
    var i = 0
    while (y < size.height) {
        drawRect(seamColor, Offset(0f, y), Size(size.width, line))
        val seam = ((i * 37 + 23) % 100) / 100f * size.width
        drawRect(seamColor, Offset(seam, y), Size(line, plank))
        y += plank
        i++
    }
    drawRect(Color(0x33000000))
}

/**
 * One open page of a book: a paper card about 86% of the width, as tall as its content
 * (at least a book-page shape, at most the space there is), centred on the desk.
 */
@Composable
private fun PageCard(content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        val cardW = (maxWidth * 0.86f).coerceAtMost(420.dp)
        val maxH = maxHeight
        val minH = (cardW * 1.25f).coerceAtMost(maxH)
        Box(Modifier.width(cardW)) {
            // the shadow on the desk
            Box(Modifier.matchParentSize().padding(start = 6.dp, top = 6.dp).background(Color(0x66000000)))
            Column(
                Modifier
                    .padding(end = 6.dp, bottom = 6.dp)
                    .fillMaxWidth()
                    .heightIn(min = minH - 6.dp, max = maxH - 6.dp)
                    .border(3.dp, Pal.outline)
                    .background(PAPER)
                    .drawBehind {
                        // red margin line and a soft shadow at the spine side
                        drawRect(Color(0xFFF2A7A7), Offset(18.dp.toPx(), 0f), Size(1.5f.dp.toPx(), size.height))
                        drawRect(Color(0x22000000), Offset(0f, 0f), Size(6.dp.toPx(), size.height))
                    }
                    .padding(start = 26.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                content = content,
            )
        }
    }
}

@Composable
private fun Reader(g: Game, b: Book, onChange: () -> Unit, onClose: () -> Unit) {
    BackHandler { onClose() }
    val pages = remember(b) { b.pages }
    val pics = remember(b) { b.pics }
    val quiz = remember(b) { b.quiz }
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
            modifier = Modifier.weight(1f).fillMaxWidth().readingDesk(),
            pageSpacing = 12.dp,
        ) { p ->
            when {
                p == 0 -> CoverPage(g, b)
                p <= pages.size -> StoryPage(pages[p - 1], pics.getOrElse(p - 1) { PagePic.HEART }, p, pages.size)
                else -> QuizPage(b, answers, done = reward != null) {
                    val right = quiz.indices.count { answers[it] == quiz[it].answer }
                    reward = Reading.finish(g, b, right)
                    Sound.play(Sfx.ACHIEVE)
                    onChange()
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
    BoxWithConstraints(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
        val coverW = (maxWidth * 0.55f).coerceAtMost((maxHeight - 140.dp) * 0.75f).coerceAtLeast(90.dp)
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // the closed book lying on the desk
            Box {
                Box(Modifier.matchParentSize().padding(start = 6.dp, top = 6.dp).background(Color(0x66000000)))
                BookCover(b, Modifier.padding(end = 6.dp, bottom = 6.dp).width(coverW))
            }
            Spacer(Modifier.height(10.dp))
            PixelText(b.title, size = 18, color = Pal.yellow, center = true)
            PixelText("Cerita ${b.origin}", size = 13, color = Pal.mint, center = true)
            Spacer(Modifier.height(8.dp))
            val mark = g.bookmarks[b]
            if (b.branching) {
                PixelText("Kamu yang memilih jalan ceritanya!", size = 13, color = Pal.yellow, center = true)
                PixelText("Akhir ditemukan ${BookPaths.found(g, b)}/${BookPaths.endingIds(b).size}", size = 13, color = Pal.mint, center = true)
            }
            PixelText(if (mark != null && !b.branching) "Lanjut hal. $mark  >" else "Geser untuk baca  >", size = 13, color = Color.White, center = true)
        }
    }
}

@Composable
private fun StoryPage(text: String, pic: PagePic, n: Int, of: Int) {
    PageCard {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            PagePicture(pic, Modifier.fillMaxWidth(0.82f).align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(8.dp))
            PixelText(text, size = 15, modifier = Modifier.fillMaxWidth().ruled(23))
        }
        Column(Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(4.dp))
            PixelText("- $n -", size = 12, color = Color(0xFF9A8AAA), modifier = Modifier.fillMaxWidth(), center = true)
            if (n == of) PixelText("Geser untuk kuis  >", size = 12, color = Color(0xFFC0392B), modifier = Modifier.fillMaxWidth(), center = true)
        }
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
        HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth().readingDesk(), pageSpacing = 12.dp) { p ->
            if (p == 0) {
                CoverPage(g, b)
            } else {
                val idx = p - 1
                val id = path.getOrNull(idx)
                val node = id?.let { story[it] }
                if (id != null && node != null) {
                    BranchPage(
                        text = node.text,
                        pic = node.pic,
                        n = p,
                        choices = node.choices.map { it.label },
                        picked = picked[idx],
                        canPick = idx == path.size - 1,
                        ending = node.ending,
                        found = BookPaths.key(b, id) in g.endings,
                        claimed = claimed,
                        onPick = { k ->
                            picked[idx] = k
                            while (path.size > idx + 1) path.removeAt(path.size - 1)
                            path.addAll(BookPaths.follow(b, node.choices[k].to))
                            scope.launch { pager.animateScrollToPage(idx + 2) }
                        },
                        onFinish = {
                            reward = Reading.reachEnding(g, b, id)
                            claimed = true
                            Sound.play(Sfx.ACHIEVE)
                            onChange()
                        },
                        onRestart = { restart() },
                    )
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
    pic: PagePic,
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
    PageCard {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            PagePicture(pic, Modifier.fillMaxWidth(0.82f).align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(8.dp))
            PixelText(text, size = 15, modifier = Modifier.fillMaxWidth().ruled(23))
            Spacer(Modifier.height(8.dp))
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
        }
        Column(Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(4.dp))
            PixelText("- $n -", size = 12, color = Color(0xFF9A8AAA), modifier = Modifier.fillMaxWidth(), center = true)
        }
    }
}

@Composable
private fun QuizPage(b: Book, answers: MutableList<Int>, done: Boolean, onFinish: () -> Unit) {
    val quiz = b.quiz
    PageCard {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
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
