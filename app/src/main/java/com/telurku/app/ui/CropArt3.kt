package com.telurku.app.ui

import androidx.compose.ui.graphics.Color
import com.telurku.app.game.Crop

/** Detailed 12x12 garden crop art: seed, sprout, and each crop growing and ripe, standing on the soil bed. */
internal object CropArt3 {
    val PAL: Map<Char, Color> = mapOf(
        'o' to Color(0xFF3B2A4A), // outline
        'W' to Color(0xFFFFFFFF), // white
        'L' to Color(0xFFC6EC9A), // pale green
        'G' to Color(0xFF7FCB6A), // light green
        'g' to Color(0xFF3E9A52), // green
        'c' to Color(0xFF23663A), // dark green
        'A' to Color(0xFFDDF2C4), // cabbage pale
        'a' to Color(0xFF9ED09A), // cabbage
        'Y' to Color(0xFFFFF3A0), // light yellow
        'y' to Color(0xFFFFD23F), // yellow
        'j' to Color(0xFFE0A82E), // dark yellow
        'K' to Color(0xFFFFC27A), // light orange
        'k' to Color(0xFFF7A34B), // orange
        'h' to Color(0xFFD9782E), // dark orange
        'R' to Color(0xFFFF7B86), // light red
        'r' to Color(0xFFE84A5F), // red
        'u' to Color(0xFFB02E44), // dark red
        'q' to Color(0xFFFFB6C9), // pink
        'P' to Color(0xFFB07ACB), // light purple
        'm' to Color(0xFF7A3E9A), // purple
        'M' to Color(0xFF52286A), // dark purple
        'T' to Color(0xFFF7DDA8), // light tan
        't' to Color(0xFFE6B870), // tan
        'b' to Color(0xFFB0703C), // brown
        'd' to Color(0xFF8B5E3C), // dark brown
        'C' to Color(0xFF6B3E26), // soil dark
        'B' to Color(0xFFC9A86A), // potato
        'n' to Color(0xFFE8D29A), // light potato
    )

    val SEED = listOf(
        "............",
        "............",
        "............",
        "............",
        "............",
        "............",
        "............",
        "............",
        ".....oo.....",
        "....oTto....",
        "..oobttboo..",
        ".obdbdbbdbo.",
    )
    val SPROUT = listOf(
        "............",
        "............",
        "............",
        "............",
        "..ooo..ooo..",
        ".oLLGooGLGo.",
        ".oLGGggGGgo.",
        "..ogGcgcgo..",
        "...ooogoo...",
        ".....ogo....",
        ".....ogo....",
        "....odgdo...",
    )

    private val WORTEL_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        ".....oo.....",
        "..o.oGLo.o..",
        ".oGooGgooGo.",
        ".oLgoGgogLo.",
        "..oGgGggGo..",
        "...ogggco...",
        "....okKo....",
        "....ohko....",
    )
    private val WORTEL_RIPE = listOf(
        "..o..oo..o..",
        ".oLooLGooGo.",
        ".oGLoGgoLgo.",
        "oLGgoggogGLo",
        ".oGgoGgogGo.",
        "oGLgGggGgLGo",
        ".oGggggggGo.",
        "..oocggcoo..",
        "...oKKKko...",
        "..oKKkkkho..",
        "..oKkkhkho..",
        "...okkkho...",
    )

    private val JAGUNG_GROW = listOf(
        "............",
        "............",
        ".....oo.....",
        ".....oGo....",
        ".oo..oGo.oo.",
        ".oGo.oGooGgo",
        "..oGooGgGgo.",
        "...oGoGgoLLo",
        "....oGGgoGLo",
        ".....oGgoGo.",
        ".....oGgoo..",
        "....ocGgco..",
    )
    private val JAGUNG_RIPE = listOf(
        ".....oo.....",
        "....otto....",
        "....oGgo.o..",
        ".o..oGgoobo.",
        ".oGooGgoYyjo",
        "..oGoGgoyYjo",
        "...ooGgoYyjo",
        "..oooGgoyYjo",
        ".oGgoGgoGYGo",
        "..oGgGgoGgo.",
        "....oGgooo..",
        "...ocGgco...",
    )

    private val STROBERI_GROW = listOf(
        "............",
        "............",
        "..oo....oo..",
        ".oGLo..oLGo.",
        ".oGgGooGgGo.",
        ".oWoGgGgGgo.",
        "oWyWocgcooo.",
        ".oWoogoogcgo",
        "..o.ogo.oLGo",
        "...oGgo.oGgo",
        "...oGgGo.oo.",
        "..ocgggco...",
    )
    private val STROBERI_RIPE = listOf(
        "...oo...oWo.",
        "..oGLoooWyWo",
        ".oGgLGo.oWo.",
        ".oLgcGgoGLGo",
        "oGLgcgGgcgGo",
        ".oGgcgcgGgo.",
        "..oogcGcgoo.",
        "ogGgoGcogGgo",
        "oRYrogcoRrYo",
        "orrYoGgoYrro",
        ".ouoocgoouo.",
        "..o.occo.o..",
    )

    private val TOMAT_GROW = listOf(
        "............",
        "........oo..",
        "...ooo.otdo.",
        "..oGLGooddo.",
        ".oGgGgGotdo.",
        "..oogcoGtdo.",
        "..oLLoggtdo.",
        ".oLGgoootdo.",
        "..ooo.GGtdo.",
        "....oGgotdo.",
        "...oGgcotdo.",
        "...ocggotdo.",
    )
    private val TOMAT_RIPE = listOf(
        "........oo..",
        "...ooo.otdo.",
        "..oGLGootdo.",
        ".oGgGgGgtdo.",
        ".ooRrgcotdo.",
        ".oRWrroGtdo.",
        ".orrruoGtdo.",
        "..ouuoGgtdo.",
        "..oGgGoRrto.",
        ".oGgoooWruo.",
        "..oo.Ggouuo.",
        "....ocgotdo.",
    )

    private val KENTANG_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        "...oo..oo...",
        "..oGLooLGo..",
        ".oGgGgGgGgo.",
        ".oLgcGgcgLo.",
        "..ooGgcGoo..",
        "....oGgo....",
        "....oGgo....",
        "...ocggco...",
    )
    private val KENTANG_RIPE = listOf(
        "...o....o...",
        "..oWo..oWo..",
        ".oWyWooWyWo.",
        ".oGWGgGgWGo.",
        "oLGgcGLcgLGo",
        "oGgcGgGgcgGo",
        ".ogGgcgcGgo.",
        "..oocGgcoo..",
        "....oGgo....",
        ".ooooGgoooo.",
        "onBBoGgonBBo",
        "oBBdocgcoBdo",
    )

    private val BAYAM_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        "......o.....",
        ".....oLo....",
        "..o.ogLco.o.",
        ".oLoogLcooLo",
        ".ogLcoLoocgo",
        "..ogLcgcLgo.",
        "...oocggco..",
        "....occco...",
    )
    private val BAYAM_RIPE = listOf(
        "......o.....",
        ".....oLo....",
        ".oo.ogLco.o.",
        "oGcoogLcooGo",
        "ogLcogLcoGLo",
        ".ogLcoLoocLo",
        "..ogLcgocLgo",
        "...oocggLco.",
        "..oGgoggooo.",
        ".oGLgcgoGgo.",
        "..oocgggcoo.",
        "....occco...",
    )

    private val TIMUN_GROW = listOf(
        "............",
        "............",
        "............",
        "..oo...oo...",
        ".oGLo.oGLo..",
        "oGgGLoGgGLo.",
        ".ocgGgGgcgo.",
        "..oocgcgoyo.",
        ".oGo.ogo.o..",
        ".oLgoogo....",
        "..oo.ogo....",
        "....ocgco...",
    )
    private val TIMUN_RIPE = listOf(
        "..oo...oyo..",
        ".oGLo.oyYyo.",
        "oGgGLooGyGo.",
        "oLgcGgGgcgGo",
        ".ocgcgcgcgo.",
        "..oco.gooco.",
        ".oLgo.goLgco",
        ".ogco.goLGco",
        ".oLgo.goLgco",
        "..oo..goLGco",
        "....oGgoLgco",
        "...ocggcoyo.",
    )

    private val CABAI_GROW = listOf(
        "............",
        "............",
        "............",
        "...oo..oo...",
        "..oGLooLGo..",
        ".oGgGgGgGgo.",
        ".oLgcgcgcLo.",
        "..oocGgooWo.",
        "...oGoGgoWyo",
        "...oGooGgoo.",
        "....o.oGo...",
        "....ocggco..",
    )
    private val CABAI_RIPE = listOf(
        "............",
        "...oo..oo...",
        "..oGLooLGo..",
        ".oGgGgGgGgo.",
        ".oLgcgcgcLo.",
        "..ocRoGoRco.",
        "..oRuoGorRo.",
        "..oRuoGgoRuo",
        "..oruoGgoruo",
        "...ouoGgoou.",
        "....oGgo.oo.",
        "...ocggco...",
    )

    private val BUNCIS_GROW = listOf(
        "............",
        "............",
        ".......oo...",
        "......otdo..",
        "....ooGtdo..",
        "...oGLotdo..",
        "..oGgGGtdoo.",
        "...oogotdoGo",
        "...oLoGtdoLo",
        "...oLoctdoo.",
        "....o.otdo..",
        "....ocgtdo..",
    )
    private val BUNCIS_RIPE = listOf(
        ".....oo.....",
        "..oo.otdo...",
        ".oGLotdoooo.",
        "oGgGgtdoGLGo",
        "ocgcotdGgGgo",
        ".oLGotdocgco",
        ".oLGotdoogo.",
        ".oLGotdoLGo.",
        ".oLGotdoLGo.",
        ".oLoctdoLGo.",
        "..o.otdoLoo.",
        "...octdo.o..",
    )

    private val TERONG_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        ".ooo....ooo.",
        "oGLGo..oGLGo",
        "oGgLGooGLgGo",
        ".ogcGgGgcgo.",
        "..ooocgooPo.",
        "....oGgoPyPo",
        "....oGgooPo.",
        "...ocggco...",
    )
    private val TERONG_RIPE = listOf(
        "...oo..oo...",
        "..oGLooLGo..",
        ".oGgGgGgGgo.",
        ".oLgcgcgcLo.",
        "..oocGoooco.",
        "..ogcGoGgco.",
        ".oPmoGoPWmo.",
        ".oPmoGoPmmo.",
        ".oPmMoGPmmMo",
        ".oPmMoGmmMMo",
        "..oMoGgoMMo.",
        "...ocggcoo..",
    )

    private val KUBIS_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        "............",
        "............",
        "....oooo....",
        "..ooAAAAoo..",
        ".oaGAAAAGao.",
        ".oGaaAAaaGo.",
        "..oGgaagGo..",
        "...occcco...",
    )
    private val KUBIS_RIPE = listOf(
        "............",
        "............",
        "....oooo....",
        "..ooAAAAoo..",
        ".oGaAAWAAaGo",
        "oGgaAAAAAgGo",
        "oGgaaAAaagGo",
        "oGLgaaaaagLo",
        ".oGLggggLGo.",
        "oGgGLccLGgGo",
        ".occgggggco.",
        "..oooooooo..",
    )

    private val LABU_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        ".ooo....oo..",
        "oGLGo..oGLo.",
        "oGgLGooGgGLo",
        ".ocgGgcgoyo.",
        "...ooodoo...",
        "..oLGgLGgo..",
        "..oGgcGgco..",
        "...oooooo...",
    )
    private val LABU_RIPE = listOf(
        "............",
        "..oo....oo..",
        ".oGLo..oGLo.",
        ".oGgGooGgGo.",
        "..oocgocgoo.",
        "...ooodoo...",
        "..oKKkdKkoo.",
        ".oKKkhkKkkho",
        ".oKkkhkkkhho",
        ".okkkhkkhhho",
        ".ohkhhkhhhho",
        "..oooooooo..",
    )

    private val SELADA_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        "............",
        "............",
        "...oo..oo...",
        "..oLGooGLo..",
        ".oLLGLLGLLo.",
        ".oGLLGGLLGo.",
        "..oGgLLgGo..",
        "...occcco...",
    )
    private val SELADA_RIPE = listOf(
        "............",
        "............",
        "...o.oo.o...",
        "..oLoLLoLo..",
        ".oLLGLLGLLo.",
        "oLGLLGGLLGLo",
        "oGLGLLLLGLGo",
        "oGLLGLLGLLGo",
        ".oGLLGGLLGo.",
        "oGgGLLLLGgGo",
        ".ogGgGGgGgo.",
        "..occgcgco..",
    )

    private val KANGKUNG_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        "......oo....",
        ".....oGgo...",
        "...ooGgcgo..",
        "..oGo.oLo.o.",
        ".oGgGooLooGo",
        "..oLo.oLoGgG",
        "...oLoLLooLo",
        "....ocLLco..",
    )
    private val KANGKUNG_RIPE = listOf(
        ".....oo.....",
        "....oGgo....",
        "..ooGgcgo...",
        ".oGo.oLo.o..",
        "oGgGooLooGo.",
        ".oLo.oLoGgGo",
        "..oLooLooLo.",
        "...oLoLoLo..",
        ".oGgoLLLo...",
        "..oooLLLoGgo",
        "....oLLLooo.",
        "...ocLLLco..",
    )

    private val JAHE_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        ".....o......",
        "..o.oGo..o..",
        ".oGooGo.oGo.",
        "..oGoGgooGo.",
        "...oGGgoGo..",
        "....oGgGo...",
        "....oGgGo...",
        "...ocggco...",
    )
    private val JAHE_RIPE = listOf(
        "....o.......",
        "...oGo...o..",
        ".o.oGo..oGo.",
        "oGooGgo.oGo.",
        ".oGooGo.oGo.",
        "..oGoGgooGo.",
        "...oGGgoGo..",
        "....oGgGo...",
        "...ooGgGoo..",
        "..oTtoqotto.",
        ".oTttbttbdo.",
        ".otbtdtbtdo.",
    )

    private val SERAI_GROW = listOf(
        "............",
        "............",
        "............",
        ".......o....",
        "...o..oG....",
        "...oGooGo...",
        "....oGoGo...",
        "....oGGGo...",
        "....oGLGo...",
        "....oLLLo...",
        "....oLWLo...",
        "....oWqWo...",
    )
    private val SERAI_RIPE = listOf(
        "..o......o..",
        "..oGo...oGo.",
        "...oGo.oGo..",
        "...oGooGgo..",
        "..o.oGoGo...",
        ".oGooGGGoo..",
        "..oGoGLGoGo.",
        "...ooLLLGo..",
        "....oLLLo...",
        "....oLWLo...",
        "....oWLWo...",
        "....oqWqo...",
    )

    private val KUNYIT_GROW = listOf(
        "............",
        "............",
        "............",
        "............",
        "....oo......",
        "...oGLo.oo..",
        "..oGgGooGLo.",
        "..oGgcoGgGo.",
        "...oGcoGco..",
        "....ocGco...",
        "....oGgGo...",
        "...ocggco...",
    )
    private val KUNYIT_RIPE = listOf(
        "...oo.......",
        "..oGLo..oo..",
        ".oGgLGooGLo.",
        ".oGgcGoGgLGo",
        ".oGgcGoGcgGo",
        "..oGcgoGcgo.",
        "...oGcGcgo..",
        "....ocGco...",
        "....oGgGo...",
        "..ookKhkoo..",
        ".oKkkhKkkho.",
        ".okhkohkhko.",
    )

    /** Young plant, fruit still small and unripe. */
    fun growing(c: Crop): List<String> = when (c) {
        Crop.WORTEL -> WORTEL_GROW
        Crop.JAGUNG -> JAGUNG_GROW
        Crop.STROBERI -> STROBERI_GROW
        Crop.TOMAT -> TOMAT_GROW
        Crop.KENTANG -> KENTANG_GROW
        Crop.BAYAM -> BAYAM_GROW
        Crop.TIMUN -> TIMUN_GROW
        Crop.CABAI -> CABAI_GROW
        Crop.BUNCIS -> BUNCIS_GROW
        Crop.TERONG -> TERONG_GROW
        Crop.KUBIS -> KUBIS_GROW
        Crop.LABU -> LABU_GROW
        Crop.SELADA -> SELADA_GROW
        Crop.KANGKUNG -> KANGKUNG_GROW
        Crop.JAHE -> JAHE_GROW
        Crop.SERAI -> SERAI_GROW
        Crop.KUNYIT -> KUNYIT_GROW
    }

    /** Fully grown plant with the ripe produce showing. */
    fun ripe(c: Crop): List<String> = when (c) {
        Crop.WORTEL -> WORTEL_RIPE
        Crop.JAGUNG -> JAGUNG_RIPE
        Crop.STROBERI -> STROBERI_RIPE
        Crop.TOMAT -> TOMAT_RIPE
        Crop.KENTANG -> KENTANG_RIPE
        Crop.BAYAM -> BAYAM_RIPE
        Crop.TIMUN -> TIMUN_RIPE
        Crop.CABAI -> CABAI_RIPE
        Crop.BUNCIS -> BUNCIS_RIPE
        Crop.TERONG -> TERONG_RIPE
        Crop.KUBIS -> KUBIS_RIPE
        Crop.LABU -> LABU_RIPE
        Crop.SELADA -> SELADA_RIPE
        Crop.KANGKUNG -> KANGKUNG_RIPE
        Crop.JAHE -> JAHE_RIPE
        Crop.SERAI -> SERAI_RIPE
        Crop.KUNYIT -> KUNYIT_RIPE
    }
}
