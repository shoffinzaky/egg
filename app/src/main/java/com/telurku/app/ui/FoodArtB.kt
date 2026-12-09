package com.telurku.app.ui

import androidx.compose.ui.graphics.Color
import com.telurku.app.game.Crop
import com.telurku.app.game.Food

/** 12x12 pictures of the v13 foods. */
object FoodArtB {
    val PAL: Map<Char, Color> = mapOf(
        'o' to Color(0xFF3B2A4A), 'w' to Color(0xFFFFFFFF), 'W' to Color(0xFFFFF3D6),
        'e' to Color(0xFFE4E0EA), 'E' to Color(0xFFA9A2B8), 'z' to Color(0xFF6E6880),
        's' to Color(0xCCFFFFFF),
        'g' to Color(0xFF6BCB77), 'G' to Color(0xFF2E8B45), 'l' to Color(0xFFB5E68A),
        'y' to Color(0xFFFFD23F), 'Y' to Color(0xFFFFF09A), 'u' to Color(0xFFE0A020),
        'k' to Color(0xFFF7A34B), 'K' to Color(0xFFD9661E),
        'r' to Color(0xFFE84A5F), 'R' to Color(0xFFA82838), 'q' to Color(0xFFFF8FA3),
        'm' to Color(0xFFC8504E), 'M' to Color(0xFF8A2E32),
        't' to Color(0xFFE6B870), 'T' to Color(0xFFF7DDA8), 'b' to Color(0xFFB0703C),
        'd' to Color(0xFF8B5E3C), 'c' to Color(0xFF6B3E26), 'x' to Color(0xFF3A2418),
        'n' to Color(0xFFC8873A), 'B' to Color(0xFF7FC8F8), 'i' to Color(0xFFD6F0FF),
        'v' to Color(0xFFC9A8D9), 'p' to Color(0xFF7A3E9A),
    )

    private val SELADA = listOf(
        "............",
        "....oooo....",
        "..oolglGoo..",
        ".oGllglllgo.",
        ".olllWlllgo.",
        "oglllWWlllgo",
        "oGllllWlllGo",
        "oGglllllllGo",
        ".oGglllllGo.",
        ".oGGgggggGo.",
        "..ooGGGGoo..",
        "....oooo....",
    )
    private val KANGKUNG = listOf(
        ".o...oo...o.",
        "oGo.oggo.oGo",
        "oggoogGgoogo",
        ".oGgoglgoGo.",
        "..ogGlgGgo..",
        "...oglglo...",
        "...olglgo...",
        "...orrrro...",
        "...olglgo...",
        "...olglgo...",
        "...olglgo...",
        "....oooo....",
    )
    private val JAHE = listOf(
        "............",
        "............",
        "....oo..oo..",
        "...oTtooTto.",
        ".oootbttbtoo",
        "oTtttdttdtto",
        "oYttttdtttbo",
        "oYtdttttdtbo",
        ".obtttbttbo.",
        "..obbooobbo.",
        "...oo...oo..",
        "............",
    )
    private val KUNYIT = listOf(
        "............",
        "..ooooo.....",
        ".obkbbkoo...",
        "obbdbbdbbo..",
        ".oooooooooo.",
        "..obkbbkbbo.",
        "..obdbbdbbo.",
        "...oooooooo.",
        "......oKKKKo",
        "......oKkyKo",
        "......oKkkKo",
        ".......oooo.",
    )
    private val SERAI = listOf(
        "..oo.oo.oo..",
        ".oGgoGgoGgo.",
        ".olgolgolgo.",
        ".olgolgolgo.",
        ".oYloYloYlo.",
        ".oWYoWYoWYo.",
        ".oWYoWYoWYo.",
        "oGGGGGGGGGGo",
        ".oWeoWeoWeo.",
        ".oqWoqWoqWo.",
        ".oooooooooo.",
        "............",
    )
    private val BERAS = listOf(
        "...o.oo.o...",
        "....oWWo....",
        "....oRRo....",
        "...oWwwWo...",
        "..oWwwwwwo..",
        ".owwwwwwwweo",
        "owrrrrrrrreo",
        "owrwwrwwrreo",
        "owrrrrrrrreo",
        "owwwwwwwwweo",
        "oewwwwwwweeo",
        ".oooooooooo.",
    )
    private val KECAP = listOf(
        "....oooo....",
        "....orRo....",
        "....oooo....",
        "....oxzo....",
        "...oxxzxo...",
        "..oxxxxzxo..",
        "..oyyyyyyo..",
        "..oyrccryo..",
        "..oyyyyyyo..",
        "..oxxxxzxo..",
        "..oxxxxzxo..",
        "..oooooooo..",
    )
    private val BAWANG_PUTIH = listOf(
        "......o.....",
        ".....oWo....",
        ".....oWo....",
        "...oowwvoo..",
        "..owwvwwvwo.",
        ".owwvwwwvwwo",
        ".owvwwwwwvwo",
        ".oevwwwwwvwo",
        "..oevwwwveo.",
        "...ooeeeoo..",
        "....E.EE.E..",
        "............",
    )
    private val TAHU = listOf(
        "............",
        "...oooooo...",
        "...owwwwo...",
        "...oWWWTo...",
        "...oWWWTo...",
        "...oWWWTo...",
        "oooooooooooo",
        "owwwwoowwwwo",
        "oWWWTooWWWTo",
        "oWWWTooWWWTo",
        "oWWWTooWWWTo",
        "oooooooooooo",
    )
    private val TEMPE = listOf(
        "............",
        "............",
        ".oooooooooo.",
        "oWtWWtWWtWWo",
        "otWWtWtWWtWo",
        "oWWtWWWtWWto",
        "otWWtWtWWtWo",
        "oWtWWtWWtWWo",
        "oettettetteo",
        "oeeteetteeeo",
        ".oooooooooo.",
        "............",
    )
    private val KELAPA = listOf(
        "............",
        "......oooo..",
        ".....obbbdo.",
        "....obtbbbdo",
        "....obcbcbdo",
        "..oooooobcdo",
        ".owwwwwwobdo",
        "owwiiiiwwodo",
        "owwwiiwwwoo.",
        "odwwwwwwwdo.",
        ".odbbbbbddo.",
        "..oooooooo..",
    )
    private val MENTEGA = listOf(
        "............",
        "............",
        "............",
        "..oooooooo..",
        ".oYYwYYYYYo.",
        ".oYYYYYYYuo.",
        ".oyyyyyyyuo.",
        ".oyyyyyyyuo.",
        "oouuuuuuuuoo",
        "eoooooooooee",
        "oeeeeeeeeeeo",
        ".oooooooooo.",
    )
    private val KACANG = listOf(
        "............",
        ".oooo..ooo..",
        "oTtTtooTtTo.",
        "otTtTttTtTo.",
        "oTtTtooTtTo.",
        ".ooooo.oooo.",
        ".oTtTtooTtTo",
        ".otTtTttTtTo",
        ".oTtTtooTtTo",
        "..oooo..ooo.",
        "..oKko.oKko.",
        "...oo...oo..",
    )
    private val DAGING = listOf(
        "............",
        "............",
        "....ooooo...",
        "..ooWWWWWoo.",
        ".oWWmmqmmmWo",
        "oWmmmmmWmmmo",
        "oWmqmmmmmqmo",
        "oWmmmWmmmmMo",
        "omMmmmmqmMMo",
        ".omMMmmmMMo.",
        "..ooMMMMoo..",
        "....oooo....",
    )
    private val ROTI = listOf(
        "............",
        "............",
        "............",
        "...oooooo...",
        ".ootbbbbtoo.",
        "otbbTbbTbbto",
        "obbTbbTbbTbo",
        "otbbbbbbbbto",
        "oTttttttttTo",
        "oTTTTTTTTTTo",
        ".oooooooooo.",
        "............",
    )
    private val BUMBU = listOf(
        "........oo..",
        ".......oEzo.",
        "......oEzo..",
        ".....oEzo...",
        "..oooEzooo..",
        ".orrKzrkrro.",
        "ozrKrrrrKrzo",
        "oEzRrrrrRzEo",
        "oEEzzzzzzEEo",
        ".oEEEEEEEEo.",
        "..oooooooo..",
        "............",
    )
    private val SANTAN = listOf(
        "....ooooo...",
        "...owwwweo..",
        "..owwwwwweo.",
        "..ooooooooo.",
        "..owwwwwweo.",
        "..oGGGGGGEo.",
        "..owwddwweo.",
        "..owdcbdweo.",
        "..owwddwweo.",
        "..oGGGGGGEo.",
        "..owwwwwweo.",
        "..ooooooooo.",
    )
    private val KALDU = listOf(
        "............",
        "..s...s.oo..",
        ".s...s.owwo.",
        ".......otto.",
        ".oooooootto.",
        "oYyYYyYYtYyo",
        "oooooooooooo",
        "ooeweeeeeEoo",
        "zoeweeeeeEoz",
        "ooeeeeeeeEoo",
        ".oEEEEEEEEo.",
        "..oooooooo..",
    )
    private val SANDWICH = listOf(
        "............",
        ".....oo.....",
        "....otto....",
        "...otTTto...",
        "..otTTTTto..",
        ".otTTTTTTto.",
        "ogglggglgggo",
        ".orrRrrrRro.",
        "oyyyyyyyyyyo",
        "otTTTyTTTTto",
        "otttttttttto",
        ".oooooooooo.",
    )
    private val BURGER = listOf(
        "............",
        "...oooooo...",
        ".ookWkkkkoo.",
        "okkkkkWkkkbo",
        "okWkkkkkkbbo",
        "oggglgglggGo",
        "oyyyyyyyyyyo",
        "occxcccxccco",
        "orrRrrrrRrro",
        "okkkkkkkkkbo",
        ".obbbbbbbbo.",
        "..oooooooo..",
    )
    private val ROTI_BAKAR = listOf(
        "............",
        "............",
        "..oooooooo..",
        ".obwcbbcwbo.",
        ".obcbwbcbbo.",
        ".odTTTTTTdo.",
        "occxccccxcco",
        ".odTTcTTTdo.",
        "oodTTcTTTdoo",
        "owoooooooowo",
        "oeewwwwwweeo",
        ".oooooooooo.",
    )
    private val TUMIS_KANGKUNG = listOf(
        "............",
        "............",
        "............",
        "....oo.oo...",
        "...oGgoGgo..",
        "..oGlgGrlGo.",
        ".oglGWgGlgGo",
        ".oGgrlGgWGgo",
        "olGgGlrGgGlo",
        "owwwwwwwwwwo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )
    private val TEMPE_GORENG = listOf(
        "............",
        "..........G.",
        ".........olo",
        "oooooooooglo",
        "obudbudoogo.",
        "oudbudbo.o..",
        "obudoooooooo",
        "oudbobudbudo",
        "oooooudbudbo",
        "....obudbudo",
        "....oudbudbo",
        "....oooooooo",
    )
    private val TAHU_ISI = listOf(
        "............",
        "............",
        "..........G.",
        ".oooooo..olo",
        "oyKWlKyo.ogo",
        "ouuuuuuo..o.",
        "obbbboooooo.",
        ".ooooyKWlKyo",
        "....ouuuuuuo",
        "....obbbbbbo",
        ".....oooooo.",
        "............",
    )
    private val RENDANG = listOf(
        "............",
        "............",
        "............",
        "...oo..oGgo.",
        "..odcoodGco.",
        ".odccxdccxco",
        "odccxxdcxxco",
        "ocxxdbcxdbco",
        "oxdcccxdccxo",
        "owwwwwwwwwwo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )
    private val SOTO_AYAM = listOf(
        "............",
        "..s....s....",
        ".s....s.....",
        ".oooooooooo.",
        "oYTYgYwwwYyo",
        "oyTTyywkwyGo",
        "oyyGbywwwTyo",
        "owwwwwwwwweo",
        ".owwwwwwweo.",
        "..oewwwweo..",
        "...oooooo...",
        "............",
    )
    private val SATE_AYAM = listOf(
        "............",
        "............",
        "...oo.oo.oo.",
        "ttonnobnonno",
        "..odcodcodco",
        ".oooooooooo.",
        "onnobnonnott",
        "odcodcodco..",
        "ooowoowoowwo",
        "ownnnnwwwwwo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )
    private val NASI_UDUK = listOf(
        "............",
        "............",
        "............",
        "....oooo....",
        "...owwbwo...",
        "..owbwwwwo..",
        ".owwwwwbwwo.",
        "oGowwbwwwoGo",
        "oGyyorRolgGo",
        "owwwwwwwwwwo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )
    private val TUMPENG = listOf(
        "............",
        ".....oro....",
        ".....oyo....",
        "....oYyuo...",
        "...oYyyyuo..",
        "..oYYyyyuuo.",
        "..oYyyyyyuo.",
        ".oYyyyyyyuuo",
        "owkwbdglrGuo",
        "otGgGgGgGgto",
        ".oTtTtTtTto.",
        "..oooooooo..",
    )
    private val PECEL = listOf(
        "............",
        "............",
        "............",
        "....o..o....",
        "...oGo.oGo..",
        "..oGgGooggo.",
        ".oGgbbnbbGo.",
        ".ogbnbbdbbgo",
        "oWgbbdbrbWGo",
        "owwwwwwwwwwo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )
    private val KLEPON = listOf(
        "............",
        "....oooo....",
        "...olgwgo...",
        "...owggGo...",
        ".oooogGoooo.",
        "olgwgoolwggo",
        "owgggoogggwo",
        "oggwGoowgGGo",
        "oGgGGooGGgGo",
        ".oooooooooo.",
        "oGGlGGGGlGGo",
        ".oooooooooo.",
    )
    private val SERABI = listOf(
        "............",
        "...s...s....",
        "....s...s...",
        "...oooooo...",
        ".oobbbbbboo.",
        "obbWWeWWWbbo",
        "obWeWccWeWbo",
        "obWWccccWWbo",
        "oubbbbbbbbuo",
        ".ouuuuuuuuo.",
        "..oooooooo..",
        "............",
    )
    private val ES_CENDOL = listOf(
        ".......oro..",
        ".......oro..",
        ".oooooooroo.",
        ".oiwwwwwrwo.",
        ".owwwiwwrwo.",
        ".owgwwgwwwo.",
        ".ogwglgwgwo.",
        ".oglggglggo.",
        ".oggclggcgo.",
        "..ocdcdcco..",
        "..ocxcccco..",
        "...oooooo...",
    )
    private val WEDANG_JAHE = listOf(
        "..s..s......",
        ".s..s..G....",
        "..s..s.l....",
        ".s..s..l....",
        ".oooooooo...",
        "oBnnYnlnBooo",
        "oBBBBBBBBo.o",
        "owwwwwwweo.o",
        "owwwwwwweooo",
        "owwwwwwweo..",
        ".oBBBBBBo...",
        "..oooooo....",
    )
    private val BAKSO = listOf(
        ".s..s...s...",
        "..ooo..ooo..",
        ".otddootddo.",
        "oodddoodddoo",
        "oTcdcTTcdcTo",
        "oyygTWWTgyyo",
        "owwwwwwwwweo",
        "owwrRwwgwweo",
        ".owwwwwwweo.",
        "..oewwwweo..",
        "...oooooo...",
        "............",
    )
    private val SAYUR_LODEH = listOf(
        "............",
        "..s....s....",
        ".s....s.....",
        ".oooooooooo.",
        "oYllYppYYgYo",
        "oYllYppYkkYo",
        "oYgggYYYkkYo",
        "owwwwwwwwweo",
        ".owwwwwwweo.",
        "..oewwwweo..",
        "...oooooo...",
        "............",
    )
    private val OPOR_AYAM = listOf(
        "............",
        "..s....s.oo.",
        ".s....s.owwo",
        ".ooooooooto.",
        "oYTtYbwwYtto",
        "oTttYYweYbto",
        "oYYbYYYYbYYo",
        "owwwwwwwwweo",
        ".owwwwwwweo.",
        "..oewwwweo..",
        "...oooooo...",
        "............",
    )
    private val PEMPEK = listOf(
        "............",
        "............",
        "...oooooo...",
        "..ottTTtto..",
        ".otttttttbo.",
        ".obTTwwTTbo.",
        ".obTwyywTbo.",
        "oobTTwwTTboo",
        "oxxlxxxxlyxo",
        "owwwwwwwwweo",
        ".oewwwwwweo.",
        "..oooooooo..",
    )

    /** Exactly 12 rows of 12 chars; '.' = transparent. null for foods not in this part. */
    fun art(f: Food): List<String>? = when (f) {
        Food.SELADA -> SELADA
        Food.KANGKUNG -> KANGKUNG
        Food.JAHE -> JAHE
        Food.KUNYIT -> KUNYIT
        Food.SERAI -> SERAI
        Food.BERAS -> BERAS
        Food.KECAP -> KECAP
        Food.BAWANG_PUTIH -> BAWANG_PUTIH
        Food.TAHU -> TAHU
        Food.TEMPE -> TEMPE
        Food.KELAPA -> KELAPA
        Food.MENTEGA -> MENTEGA
        Food.KACANG -> KACANG
        Food.DAGING -> DAGING
        Food.ROTI -> ROTI
        Food.BUMBU -> BUMBU
        Food.SANTAN -> SANTAN
        Food.KALDU -> KALDU
        Food.SANDWICH -> SANDWICH
        Food.BURGER -> BURGER
        Food.ROTI_BAKAR -> ROTI_BAKAR
        Food.TUMIS_KANGKUNG -> TUMIS_KANGKUNG
        Food.TEMPE_GORENG -> TEMPE_GORENG
        Food.TAHU_ISI -> TAHU_ISI
        Food.RENDANG -> RENDANG
        Food.SOTO_AYAM -> SOTO_AYAM
        Food.SATE_AYAM -> SATE_AYAM
        Food.NASI_UDUK -> NASI_UDUK
        Food.TUMPENG -> TUMPENG
        Food.PECEL -> PECEL
        Food.KLEPON -> KLEPON
        Food.SERABI -> SERABI
        Food.ES_CENDOL -> ES_CENDOL
        Food.WEDANG_JAHE -> WEDANG_JAHE
        Food.BAKSO -> BAKSO
        Food.SAYUR_LODEH -> SAYUR_LODEH
        Food.OPOR_AYAM -> OPOR_AYAM
        Food.PEMPEK -> PEMPEK
        else -> null
    }
}

/** Ripe garden plants (8x8, same style as CropArt in Garden.kt) for the v13 crops. */
object CropArt2 {
    val PAL: Map<Char, Color> = mapOf(
        'o' to Color(0xFF3B2A4A), 'g' to Color(0xFF3E9A52), 'G' to Color(0xFF7FCB6A),
        'l' to Color(0xFFC6EC9A), 'c' to Color(0xFF2E7D43), 'd' to Color(0xFF6B4A2E),
        'b' to Color(0xFFC9A86A), 'k' to Color(0xFFF7A34B), 'K' to Color(0xFFD9661E),
        'W' to Color(0xFFF2F0D0), 'w' to Color(0xFFFFFFFF), 'q' to Color(0xFFD9A0C0),
    )

    private val SELADA = listOf(
        "........",
        "........",
        ".G.GG.G.",
        "GlGllGlG",
        ".GllllG.",
        "gGlGGlGg",
        ".gGGGGg.",
        "..gggg..",
    )
    private val KANGKUNG = listOf(
        "........",
        ".G...G..",
        "GGg.GGg.",
        ".g.G.g..",
        ".g.GGg.G",
        "..g.g.GG",
        "..ggg.g.",
        "...gggg.",
    )
    private val JAHE = listOf(
        "...c..c.",
        ".g.c.gc.",
        "gg.cggc.",
        "..gc..cg",
        ".ggc.gc.",
        "...ccc..",
        ".obbbbo.",
        "obdbbdbo",
    )
    private val SERAI = listOf(
        "c.....g.",
        ".c..g.g.",
        ".g.g.g..",
        "..gGgg.g",
        "..gGgGg.",
        "...GlG..",
        "...lWl..",
        "...WqW..",
    )
    private val KUNYIT = listOf(
        "..g...g.",
        ".gGg.gGg",
        "gGcGggcG",
        "gGcGgGcg",
        ".gcg.gc.",
        "..gcgc..",
        "..oKko..",
        ".okKKko.",
    )

    /** 8 rows of 8 chars, the plant as it stands ripe in the soil; null for older crops. */
    fun grown(c: Crop): List<String>? = when (c) {
        Crop.SELADA -> SELADA
        Crop.KANGKUNG -> KANGKUNG
        Crop.JAHE -> JAHE
        Crop.SERAI -> SERAI
        Crop.KUNYIT -> KUNYIT
        else -> null
    }
}
