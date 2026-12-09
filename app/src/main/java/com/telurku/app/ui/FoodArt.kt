package com.telurku.app.ui

import androidx.compose.ui.graphics.Color
import com.telurku.app.game.Food

/**
 * 12x12 food pictures (twice the detail of Sprites.food).
 * Part A: every food that existed before v13 (NASI .. GADO_GADO).
 * Each picture is exactly 12 rows of exactly 12 chars; '.' = transparent, other chars look up [PAL].
 */
object FoodArt {
    val PAL: Map<Char, Color> = mapOf(
        'o' to Color(0xFF3B2A4A), // outline
        'W' to Color(0xFFFFFFFF), // white
        'i' to Color(0xFFFFF6E0), // cream
        'e' to Color(0xFFC9D1DC), // light grey
        'E' to Color(0xFF8E98A8), // grey
        's' to Color(0x99FFFFFF), // steam
        'f' to Color(0x55FFFFFF), // glass
        'Y' to Color(0xFFFFF3A0), // light yellow
        'y' to Color(0xFFFFD23F), // yellow
        'j' to Color(0xFFE0A82E), // dark yellow
        'K' to Color(0xFFFFC27A), // light orange
        'k' to Color(0xFFF7A34B), // orange
        'h' to Color(0xFFD9782E), // dark orange
        'R' to Color(0xFFFF7B86), // light red
        'r' to Color(0xFFE84A5F), // red
        'u' to Color(0xFFB02E44), // dark red
        'p' to Color(0xFFFFB6C9), // light pink
        'q' to Color(0xFFFF8FA3), // pink
        'L' to Color(0xFFC6EC9A), // pale green
        'G' to Color(0xFF7FCB6A), // light green
        'g' to Color(0xFF3E9A52), // green
        'c' to Color(0xFF23663A), // dark green
        'l' to Color(0xFFFFE2B8), // peach
        't' to Color(0xFFE6B870), // tan
        'b' to Color(0xFFB0703C), // brown
        'd' to Color(0xFF8B5E3C), // dark brown
        'C' to Color(0xFF6B3E26), // chocolate
        'z' to Color(0xFF452517), // dark chocolate
        'x' to Color(0xFF2A1E33), // black
        'a' to Color(0xFF5E5468), // smoke dark
        'A' to Color(0xFF9A8FA6), // smoke light
        'v' to Color(0xFFD9A8D9), // lilac
        'P' to Color(0xFFB07ACB), // light purple
        'm' to Color(0xFF7A3E9A), // purple
        'M' to Color(0xFF52286A), // dark purple
        'n' to Color(0xFF7FC8F8), // light blue
        'N' to Color(0xFF4A86C8), // blue
        'B' to Color(0xFFC9A86A), // potato
        'T' to Color(0xFFE8D29A), // light potato
    )

    /** The 12x12 picture of [f], or null for foods not drawn here (v13 and later). */
    fun art(f: Food): List<String>? = when (f) {
        Food.NASI -> NASI
        Food.BUAH -> BUAH
        Food.IKAN -> IKAN
        Food.KUE -> KUE
        Food.ES_KRIM -> ES_KRIM
        Food.WORTEL -> WORTEL
        Food.JAGUNG -> JAGUNG
        Food.STROBERI -> STROBERI
        Food.TOMAT -> TOMAT
        Food.KENTANG -> KENTANG
        Food.TELUR -> TELUR
        Food.SUSU -> SUSU
        Food.TEPUNG -> TEPUNG
        Food.GULA -> GULA
        Food.KEJU -> KEJU
        Food.BAWANG -> BAWANG
        Food.COKELAT -> COKELAT
        Food.MIE -> MIE
        Food.SUP_WORTEL -> SUP_WORTEL
        Food.JAGUNG_BAKAR -> JAGUNG_BAKAR
        Food.PERKEDEL -> PERKEDEL
        Food.PUDING -> PUDING
        Food.SALAD -> SALAD
        Food.NASI_GORENG -> NASI_GORENG
        Food.TELUR_DADAR -> TELUR_DADAR
        Food.KUE_COKELAT -> KUE_COKELAT
        Food.PANCAKE -> PANCAKE
        Food.MIE_GORENG -> MIE_GORENG
        Food.SUP_TOMAT -> SUP_TOMAT
        Food.KENTANG_KEJU -> KENTANG_KEJU
        Food.PIZZA -> PIZZA
        Food.SUSU_COKELAT -> SUSU_COKELAT
        Food.JUS_STROBERI -> JUS_STROBERI
        Food.BUBUR_JAGUNG -> BUBUR_JAGUNG
        Food.GOSONG -> GOSONG
        Food.BAYAM -> BAYAM
        Food.CABAI -> CABAI
        Food.TERONG -> TERONG
        Food.TIMUN -> TIMUN
        Food.KUBIS -> KUBIS
        Food.BUNCIS -> BUNCIS
        Food.LABU -> LABU
        Food.AYAM -> AYAM
        Food.UDANG -> UDANG
        Food.PISANG -> PISANG
        Food.SAYUR_BAYAM -> SAYUR_BAYAM
        Food.TERONG_BALADO -> TERONG_BALADO
        Food.CAPCAY -> CAPCAY
        Food.ACAR_TIMUN -> ACAR_TIMUN
        Food.CHIKURO -> CHIKURO
        Food.ES_PISANG_IJO -> ES_PISANG_IJO
        Food.DIMSUM -> DIMSUM
        Food.MARTABAK -> MARTABAK
        Food.TAKOYAKI -> TAKOYAKI
        Food.MOCHI -> MOCHI
        Food.KOLAK_LABU -> KOLAK_LABU
        Food.GADO_GADO -> GADO_GADO
        else -> null
    }

    private val NASI = listOf(
        "..s.....s...",
        "...s...s....",
        "..s.....s...",
        "....oooo....",
        "..ooWWWWoo..",
        ".oWWiWWWiWo.",
        "oWiWWWiWWWeo",
        "onnnnnnnnnno",
        "oNnnnnnnnnNo",
        ".oNNnWWnNNo.",
        "..oNNNNNNo..",
        "...oooooo...",
    )

    private val BUAH = listOf(
        "........ooo.",
        ".....od.oGGo",
        "......doGgo.",
        "..ooo.dooo..",
        ".oRRrrorrro.",
        "oRWRrrrrrruo",
        "oRWrrrrrrruo",
        "oRrrrrrrrruo",
        "orrrrrrrruuo",
        ".orrrrrruuo.",
        "..ouurruuo..",
        "...oo..oo...",
    )

    private val IKAN = listOf(
        "............",
        "...oooooo.oo",
        "..oKKKKKkoko",
        ".oWokhkkhkko",
        "okkkhkkhkkko",
        "orkhkkhkkoko",
        ".ohhhhhhhoko",
        "gGooooooogoo",
        "gGGGGLGGGGGg",
        ".gGGGGGGGGg.",
        "..gggggggg..",
        "............",
    )

    private val KUE = listOf(
        "......d.....",
        ".....orro...",
        ".....oRro...",
        "..oooooooo..",
        ".oWpWppWppo.",
        ".oppqppqpqo.",
        ".olqlllqllo.",
        ".ollllllllo.",
        ".orRrrrrruo.",
        ".otllllllto.",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
    )

    private val ES_KRIM = listOf(
        "...oooooo...",
        "..oWpppnpo..",
        ".oWppGppppo.",
        ".opppppypqo.",
        ".opnpppppqo.",
        ".oqqpqqqqqo.",
        "..oqtbtbqo..",
        "..obtbtbto..",
        "...otbtbo...",
        "...obtbto...",
        "....otbo....",
        ".....oo.....",
    )

    private val WORTEL = listOf(
        "........g.G.",
        ".....G.gGG..",
        "......GgGg.g",
        ".....ooogGg.",
        "....oKKkko..",
        "...oKkkhko..",
        "...oKhkkko..",
        "..oKkkhko...",
        "..okkhkko...",
        ".okkkkho....",
        ".ohkhoo.....",
        ".ooo........",
    )

    private val JAGUNG = listOf(
        "....oooo....",
        "...oYyYyo...",
        "...oyYyjo...",
        "..oYyYyYjo..",
        "..oyYyYyjo..",
        "g.oYyYyYjo.g",
        "gGoyYyYyjoGg",
        ".gGoYyYjoGg.",
        ".cgGoyjoGgc.",
        "..cgGooGgc..",
        "...cgGGgc...",
        "....cggc....",
    )

    private val STROBERI = listOf(
        ".....g......",
        "...GgGgGg...",
        "..oGgGGgGo..",
        ".orrgrrgrro.",
        "oRWrrYrrrruo",
        "oRrYrrrrYruo",
        "orrrrrYrrruo",
        ".orYrrrrruo.",
        ".orrrrYruuo.",
        "..orrrruuo..",
        "...orruuo...",
        "....oooo....",
    )

    private val TOMAT = listOf(
        ".....gd.....",
        "...gGgGgg...",
        "..ooGgGgoo..",
        ".oRRrgrgrro.",
        "oRWWrrrrrruo",
        "oRWrrrrrrruo",
        "oRrrrrrrrruo",
        "orrrrrrrrruo",
        "orrrrrrrruuo",
        ".orrrrrruuo.",
        "..ouuuuuuo..",
        "...oooooo...",
    )

    private val KENTANG = listOf(
        "............",
        "............",
        "....ooooo...",
        "..ooTTBBBoo.",
        ".oTTBBBdBBBo",
        "oTBBdBBBBBbo",
        "oBBBBBBBdBbo",
        "oBBdBBBBBbbo",
        ".obBBBBbBbo.",
        "..obbbbbbo..",
        "...oooooo...",
        "............",
    )

    private val TELUR = listOf(
        ".....oo.....",
        "....oiio....",
        "...oWiiio...",
        "..oWWiiilo..",
        "..oWiiiilo..",
        ".oiWiiiiilo.",
        ".oiiiiiiilo.",
        ".oiiiiiillo.",
        ".oiiiiiillo.",
        "..oiiiillo..",
        "...ollllo...",
        "....oooo....",
    )

    private val SUSU = listOf(
        "....oooo....",
        "...oWWWWo...",
        "..oWWWWWeo..",
        ".oWWWWWWWeo.",
        ".oooooooooo.",
        ".oWWWWWWWeo.",
        ".onnnWnnnNo.",
        ".onnWWWnnNo.",
        ".onWWWWWnNo.",
        ".onnWWWnnNo.",
        ".onnnnnnnNo.",
        ".oooooooooo.",
    )

    private val TEPUNG = listOf(
        "..o......o..",
        "..oWo..oWo..",
        "..oWWooWWo..",
        "..oeWWWWeo..",
        "...obbbbo...",
        "..oWWWWWWo..",
        ".oWWWtWWWeo.",
        ".oWWtjtWWeo.",
        "oWWWtjtWWWeo",
        "oWWWWtWWWWeo",
        "oeWWWWWWWeeo",
        ".oooooooooo.",
    )

    private val GULA = listOf(
        "...oooooo...",
        "...oWWWWo...",
        "...oiiieo...",
        "...oieieo...",
        "...oiiieo...",
        "oooooooooooo",
        "oWWWWooWWWWo",
        "oiiieooiiieo",
        "oieieooeiieo",
        "oiiieooiieeo",
        "oeeeeooeeeeo",
        "oooooooooooo",
    )

    private val KEJU = listOf(
        "............",
        ".........oo.",
        ".......ooYYo",
        ".....ooYYYYo",
        "...ooYYYYYYo",
        ".ooYYYYYYYYo",
        "oooooooooooo",
        "oyyjyyyyyyjo",
        "oyjjyyyjyyjo",
        "oyyyyyjjyyjo",
        "oyyyyyyyyjjo",
        "oooooooooooo",
    )

    private val BAWANG = listOf(
        ".....g......",
        ".....gG.....",
        "......g.....",
        ".....oPo....",
        "....oPvPo...",
        "...oPvvvPo..",
        "..oPvWvvvPo.",
        ".oPvWvvvvvmo",
        ".oPvvvPvvvmo",
        ".oPvvvPvvmmo",
        "..oPvvPvmmo.",
        "...oooooo...",
    )

    private val COKELAT = listOf(
        ".oooooooooo.",
        ".oddCzddCzo.",
        ".odCCzdCCzo.",
        ".oCCCzCCCzo.",
        ".ozzzzzzzzo.",
        ".oddCzddCzo.",
        ".oyjyjyjyjo.",
        ".oRrrrrrruo.",
        ".oRWWrrrruo.",
        ".oRryyyyruo.",
        ".oRrrrrrruo.",
        ".oooooooooo.",
    )

    private val MIE = listOf(
        "............",
        "oooooooooooo",
        "ouruuruuruuo",
        "oRrrrrrrrruo",
        "oRYyjYyjYyuo",
        "oRyjYyjYyjuo",
        "oRYyjYyjYyuo",
        "oRyjYyjYyjuo",
        "oRrrWWWWrruo",
        "ouruuruuruuo",
        "oooooooooooo",
        "............",
    )

    private val SUP_WORTEL = listOf(
        "...s....s...",
        "..s....s....",
        "...s....s...",
        "..oooooooo..",
        ".oKKKGKKKKo.",
        "oKkhKKKkhKKo",
        "oKhkKGKhkKKo",
        "oWWWWWWWWWWo",
        "onnnnnnnnnno",
        ".oeWWWWWWeo.",
        "..oeeeeeeo..",
        "...oooooo...",
    )

    private val JAGUNG_BAKAR = listOf(
        "....oooo....",
        "...oYyydo...",
        "..oYdyYyjo..",
        "..oyYyjdjo..",
        "..oWdyYyjo..",
        "..oyYyydjo..",
        "..odyYdyjo..",
        "..oyYyYyjo..",
        "..oYdyjdjo..",
        "...oyjjjo...",
        "....otbo....",
        "....otbo....",
    )

    private val PERKEDEL = listOf(
        "............",
        ".....oooooo.",
        "....oKKkkkho",
        "..ooooooohho",
        ".oKGKKKkkoo.",
        "oKKkbKkkkko.",
        "okkkkkkbkko.",
        "ohkhkkhkhho.",
        "ooooooooooWo",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val PUDING = listOf(
        "......g.....",
        ".....oro....",
        "...ooRrroo..",
        "...oWWWWWo..",
        "..oWWWpWWWo.",
        "..oWpppWpqo.",
        "..oppWpppqo.",
        ".oppWppppqqo",
        ".oqqqqqqqquo",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val SALAD = listOf(
        "............",
        "...gG..Gg...",
        "..gLGgcGLGg.",
        ".gGLgrRgGkg.",
        ".cGgruGLkhGc",
        "oGLGgGGcGLGo",
        "ogGcLGrRGgco",
        "oWWWWWWWWWWo",
        "onnnnnnnnnno",
        ".oeWWWWWWeo.",
        "..oeeeeeeo..",
        "...oooooo...",
    )

    private val NASI_GORENG = listOf(
        "............",
        "..oooooo....",
        ".oWWyyWWo...",
        ".oWWyjWWWoo.",
        ".oKoooooKkko",
        "oKkhKgkrKhko",
        "okrkKkhKgkko",
        "ohkgkhkkrkho",
        "oohhhhhhhhoo",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val TELUR_DADAR = listOf(
        "............",
        "............",
        "............",
        "...oooooo...",
        ".ooYYYyyyoo.",
        "oYYyyGyyhyjo",
        "oYyhyyyGyyjo",
        "oyyyGyyyhjjo",
        "oooooooooooo",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val KUE_COKELAT = listOf(
        "......g.....",
        ".....oro....",
        ".....oRro...",
        "..oooooooo..",
        ".oddCCdCCCo.",
        ".oCzCCzCCzo.",
        ".obzbbzbbdo.",
        ".obbbbbbbdo.",
        ".oiiiiiiiio.",
        ".obbbbbbbdo.",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
    )

    private val PANCAKE = listOf(
        "...gg..gg...",
        "..orro.oRo..",
        "..oRuoorro..",
        ".oKKKYyKKKo.",
        "otttjttttjto",
        "obbbjbbbbjbo",
        "otttjttttjto",
        "obbbbbbbbjbo",
        "otttttttttto",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val MIE_GORENG = listOf(
        "...........r",
        "..........ru",
        "...oooooooru",
        "..oYYjhrujo.",
        ".ojYYjruYYjo",
        "ohjYYjhGjYYo",
        "oYjhhjYYjhho",
        "ojYYjhGjYYjo",
        "ohhhhhhhhhho",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val SUP_TOMAT = listOf(
        "...s....s...",
        "..s....s....",
        "...s....s...",
        "..oooooooo..",
        ".oRrrrrRrro.",
        "orrWWWrrGgro",
        "orrrrWrrrruo",
        "oWWWWWWWWWWo",
        "onnnnnnnnnno",
        ".oeWWWWWWeo.",
        "..oeeeeeeo..",
        "...oooooo...",
    )

    private val KENTANG_KEJU = listOf(
        "............",
        "....oooo....",
        "..ooYYYyoo..",
        ".oTYyyyyyjo.",
        "oTByyYyyjBbo",
        "oBBjyByjBBbo",
        "oBdBjBBjBdbo",
        ".obBBdBBbbo.",
        "oooooooooooo",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val PIZZA = listOf(
        "....oooo....",
        "..oottttoo..",
        ".ottyyyytto.",
        ".otyRryGyto.",
        "otyruyyyRrto",
        "otyGyyyyruto",
        "otyyRryyGybo",
        "obyyruyyyybo",
        ".obyyyGyRbo.",
        ".obbyyyybbo.",
        "..oobbbboo..",
        "....oooo....",
    )

    private val SUSU_COKELAT = listOf(
        ".........r..",
        "........W...",
        "....ooorooo.",
        "..ooWWWWWWo.",
        ".oWiWWWWWieo",
        ".oooooooooo.",
        ".oWdCCCCCCo.",
        ".oWdCCCCCzo.",
        "..oWCCCCzo..",
        "..odCCCCzo..",
        "..oCCCCCzo..",
        "...oooooo...",
    )

    private val JUS_STROBERI = listOf(
        "...W....g...",
        "...r...oro..",
        "...W..oRrro.",
        ".oooooorrroo",
        ".oWppppqrqo.",
        ".oWqqqqqqqo.",
        ".oWqqqqqqro.",
        "..oWqqqqro..",
        "..oqqqqqro..",
        "..oqqqqrro..",
        "..offfffeo..",
        "...oooooo...",
    )

    private val BUBUR_JAGUNG = listOf(
        "...s....s...",
        "..s....s....",
        "...s....s...",
        "..oooooooo..",
        ".oYYyYYYjYo.",
        "oYjYYYGYyYYo",
        "oYYyjYYYjYGo",
        "oWWWWWWWWWWo",
        "onnnnnnnnnno",
        ".oeWWWWWWeo.",
        "..oeeeeeeo..",
        "...oooooo...",
    )

    private val GOSONG = listOf(
        ".A..aA...A..",
        "..AaA..Aa...",
        ".aA..AaA....",
        "...a..A.....",
        "...oooooo...",
        "..oxaxxxxo..",
        ".oxxxhxaxxo.",
        "oxaxxxxxhxxo",
        "ooxxxxxxxxoo",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val BAYAM = listOf(
        ".....cc.....",
        "..cc.cGc.cc.",
        ".cGgccGLccGc",
        ".cGLgcGLcgLc",
        ".cgLGcGLcGgc",
        "..cgLcLGcgc.",
        "...cgLLLgc..",
        "....cLLLc...",
        "....rRrrr...",
        "....oLLGo...",
        "....oLGGo...",
        ".....ooo....",
    )

    private val CABAI = listOf(
        "...c......c.",
        "...gc....gc.",
        "..ogGo..ogGo",
        "..oRro..oRro",
        "..oRro..oRuo",
        "..oRruo.oRuo",
        "..oRruo.orro",
        "...oRro.oruo",
        "...oRruoorro",
        "....orruoruo",
        ".....oruo.oo",
        "......oo....",
    )

    private val TERONG = listOf(
        "..........g.",
        "........cgg.",
        ".......cGGgc",
        "......ocgGco",
        ".....oPmcco.",
        "....oPPmmmo.",
        "...oPWmmmmo.",
        "..oPPmmmmMo.",
        ".oPPmmmmMMo.",
        ".oPmmmmmMo..",
        ".ommmmMMo...",
        "..oooooo....",
    )

    private val TIMUN = listOf(
        "........ooo.",
        ".......oGLgo",
        "......oGLgco",
        ".....oGLgco.",
        "....oGLgco..",
        "...oGLgco...",
        "..oGLgcooooo",
        ".oGLgcoogggo",
        "oGLgcoogLiLg",
        "ogLgcoogiLig",
        "occco.ogLiLg",
        ".ooo...ooooo",
    )

    private val KUBIS = listOf(
        "...oooooo...",
        "..ogGGGGgo..",
        ".ogGLLLLGgo.",
        "ogGLLGGLLGgo",
        "ogLLGLLGLLgo",
        "oGgLLLLLLgGo",
        "oGLgLLLLgLGo",
        "ogGLgLLgLGgo",
        "ocgGLggLGgco",
        ".ocgGGGGgco.",
        "..occggcco..",
        "...oooooo...",
    )

    private val BUNCIS = listOf(
        "..o...co..o.",
        ".oco.oLgooco",
        "oLgo.oGgoLgo",
        "oGgo.oLgoGgo",
        ".oLgooGgoLgo",
        ".oGgooLgoGgo",
        "..oLgoGgoLgo",
        "..oGgoLgoGgo",
        "...orRrrruo.",
        "...oGgLgGgo.",
        "...oGoogogo.",
        "....o..o.o..",
    )

    private val LABU = listOf(
        "......dd.gG.",
        "......d.gGg.",
        "..ooooddooo.",
        ".oKkhKKhkhko",
        "oKKkhKKhkkho",
        "oKkkhKkhkkho",
        "oKkkhKkhkkho",
        "okkkhkkhkhho",
        "okkhhkkhhhho",
        ".ohhohhohhoo",
        "..oooooooo..",
        "............",
    )

    private val AYAM = listOf(
        "..oooo......",
        ".ollllo.....",
        "olWWlllo....",
        "olWlllllo...",
        "olllllllpo..",
        ".ollllllppo.",
        "..ollllppqo.",
        "...olppqqo..",
        "....opqWeo..",
        ".....ooWeWo.",
        ".....oWWWeo.",
        "......oooo..",
    )

    private val UDANG = listOf(
        ".r..........",
        "..r.oooo....",
        "..ooKKkkoo..",
        ".oxKkhkhkko.",
        ".oKko..ohkko",
        "..oo....okho",
        ".......okkho",
        "......okkho.",
        "..oo.ookkho.",
        ".oKkkkkhho..",
        "oKKooooo....",
        "ooo.........",
    )

    private val PISANG = listOf(
        ".........oo.",
        "........odo.",
        "........oyo.",
        ".......oyjo.",
        "......oYyjo.",
        ".....oYyyjo.",
        "...ooYyyjjo.",
        ".ooYYyyyjo..",
        "odYyyyjjo...",
        ".oojjjoo....",
        "............",
        "............",
    )

    private val SAYUR_BAYAM = listOf(
        "...s....s...",
        "..s....s....",
        "...s....s...",
        "..oooooooo..",
        ".oLgcLLyLLo.",
        "oLggLLLggLyo",
        "oLyLLgcLLjLo",
        "oWWWWWWWWWWo",
        "onnnnnnnnnno",
        ".oeWWWWWWeo.",
        "..oeeeeeeo..",
        "...oooooo...",
    )

    private val TERONG_BALADO = listOf(
        "............",
        "............",
        "...oooooo...",
        "..oRrrRuro..",
        ".omRuRrrPmo.",
        "omMrRrurmPmo",
        "oPmmuRrmMmmo",
        "oMmmMmmmMmMo",
        "oooooooooooo",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val CAPCAY = listOf(
        "............",
        "............",
        "...oooooo...",
        "..oGgokKko..",
        ".oGgGohkKyo.",
        "oLLgGqkkyyLo",
        "oLGLkhLqqLgo",
        "oLLkKkLLGgLo",
        "oooooooooooo",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val ACAR_TIMUN = listOf(
        "..oooooooo..",
        "..oyjyjyjo..",
        "..oooooooo..",
        ".oWYYYYYYeo.",
        ".oWgggYkYeo.",
        ".oWgLgYkkeo.",
        ".oYgggYYYeo.",
        ".oWYYkkgggo.",
        ".oWYYkkgLgo.",
        ".oWYYYYgggo.",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    // chicken crispy roll: two breaded slices showing the rolled chicken inside
    private val CHIKURO = listOf(
        "............",
        "..gg....gg..",
        ".gGLg..gLGg.",
        ".oooo..oooo.",
        "oKKKkooKKKko",
        "oKlbkooKlbko",
        "okbtkookbtko",
        "okkhhookkhho",
        ".oooo..oooo.",
        "oeWWWWWWWWeo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    private val ES_PISANG_IJO = listOf(
        "..ooooooooo.",
        ".oLLLGGGGgyo",
        ".oGGGGGGgjYo",
        ".oggggggcgyo",
        "oooooooooooo",
        "oWqqWqWqqWqo",
        "oqpWqqpqWqqo",
        "oWWWWWWWWWWo",
        "oeWWWWWWWWeo",
        ".oeWWWWWWeo.",
        "..oeeeeeeo..",
        "...oooooo...",
    )

    private val DIMSUM = listOf(
        "..s......s..",
        "..oo....oo..",
        ".oYYo..oYYo.",
        "oYkkYooYkkYo",
        "oYjYjooYjYjo",
        "oYYjjooYYjjo",
        "oooooooooooo",
        "otttttttttto",
        "obdbdbdbdbdo",
        "otdtdtdtdtdo",
        "otttttttttto",
        "oooooooooooo",
    )

    private val MARTABAK = listOf(
        "............",
        ".oooooooooo.",
        "oKYYKKKKKKto",
        "otttttttttbo",
        "ojyjyjyjyjjo",
        "oCYzYCYzYCYo",
        "oYCYzYCYzYCo",
        "ojyjyjyjyjjo",
        "oyjyjyjyjyjo",
        "oddddddddddo",
        "oWWWWWWWWWWo",
        ".oooooooooo.",
    )

    private val TAKOYAKI = listOf(
        "....oooo....",
        "...oCWCCo...",
        "...oKtWto...",
        "...otttbo...",
        ".oooobboooo.",
        "oCWCCooCCWCo",
        "oKtWtooWKtto",
        "oKttbootKtbo",
        "otbbbootbbbo",
        "oooooiiooooo",
        "oiiiiiiiiilo",
        ".oooooooooo.",
    )

    private val MOCHI = listOf(
        ".....gG.....",
        "....oggo....",
        "...oRrrro...",
        "..opRWrrpo..",
        ".opWpppppqo.",
        "opWpppppppqo",
        "oppppppppqqo",
        "opppppppqqqo",
        ".oqqqqqqqqo.",
        "oWooooooooWo",
        "oeWWWWWWWWeo",
        ".oooooooooo.",
    )

    private val KOLAK_LABU = listOf(
        "...s....s...",
        "..s....s....",
        "...s....s...",
        "..oooooooo..",
        ".oblbbbtbbo.",
        "obkhbYYblbbo",
        "obhkblYbkhbo",
        "oWWWWWWWWWWo",
        "onnnnnnnnnno",
        ".oeWWWWWWeo.",
        "..oeeeeeeo..",
        "...oooooo...",
    )

    private val GADO_GADO = listOf(
        "..oooo......",
        ".oiliio.....",
        "oiiliilooo..",
        "oliiiloLGGo.",
        ".oGbbbbbbLGo",
        "oGbdbWWbdbGo",
        "oLbbWyyWbbLo",
        "oGTbBWWbTBGo",
        ".oooooooooo.",
        "oWWWWWWWWWWo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )
}
