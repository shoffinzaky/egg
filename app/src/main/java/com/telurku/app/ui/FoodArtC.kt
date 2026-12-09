package com.telurku.app.ui

import androidx.compose.ui.graphics.Color
import com.telurku.app.game.Food

/** 12x12 pictures of the regional foods and their groceries. */
object FoodArtC {
    val PAL: Map<Char, Color> = mapOf(
        'o' to Color(0xFF3B2A4A), 'w' to Color(0xFFFFFFFF), 'W' to Color(0xFFFFF3D6),
        'e' to Color(0xFFE4E0EA), 'E' to Color(0xFFA9A2B8),
        's' to Color(0xCCFFFFFF), 'i' to Color(0xFFD6F0FF),
        'g' to Color(0xFF6BCB77), 'G' to Color(0xFF2E8B45), 'l' to Color(0xFFB5E68A),
        'y' to Color(0xFFFFD23F), 'Y' to Color(0xFFFFF09A), 'u' to Color(0xFFE0A020),
        'k' to Color(0xFFF7A34B), 'K' to Color(0xFFD9661E),
        'r' to Color(0xFFE84A5F), 'R' to Color(0xFFA82838),
        'm' to Color(0xFFC8504E), 'M' to Color(0xFF8A2E32), 'q' to Color(0xFFE88A78),
        'a' to Color(0xFFC0582E), 'A' to Color(0xFF8E3A1E),
        't' to Color(0xFFE6B870), 'T' to Color(0xFFF7DDA8), 'b' to Color(0xFFB0703C),
        'd' to Color(0xFF8B5E3C), 'c' to Color(0xFF6B3E26), 'x' to Color(0xFF3A2418),
        'n' to Color(0xFFC8873A),
    )

    private val GULA_MERAH = listOf(
        "............",
        "............",
        ".ooooo......",
        "odnnddo.....",
        "ocdddco.....",
        "occccoooooo.",
        "occcodnnnddo",
        "occcocddddco",
        ".oooocccccxo",
        "....occcccxo",
        "....occcccxo",
        ".....oooooo.",
    )
    private val TEPUNG_KETAN = listOf(
        "............",
        ".oooooooooo.",
        ".oewewewewo.",
        ".oooooooooo.",
        ".owwwwwwwEo.",
        ".owwwwwwwEo.",
        ".oGGGgGGGEo.",
        ".oGGwWwGGEo.",
        ".oGGGgGGGEo.",
        ".owwwwwwwEo.",
        ".oeeeeeeeEo.",
        ".oooooooooo.",
    )
    private val SAGU = listOf(
        "............",
        "...oooooo...",
        "..owwwwWWo..",
        ".owwwwwwWeo.",
        "otTttTttTtbo",
        ".oTtTtTtTbo.",
        "otTtTtTtTtbo",
        "oTtTtTtTtTbo",
        "otTtTtTtTtbo",
        "oTtTtTtTtTbo",
        ".obbbbbbbbo.",
        "..oooooooo..",
    )
    private val NANGKA = listOf(
        "....oo......",
        "....oGo.....",
        "..ooooo.....",
        ".olglgGo....",
        "oglglglGo...",
        "olglglgGo...",
        "oglglglGo...",
        "olglooooooo.",
        "oglgoGgggGo.",
        ".oGgoWTWTWo.",
        "..oooTWTWTo.",
        "....ooooooo.",
    )
    private val MIE_ACEH = listOf(
        ".s....s.....",
        "..s....s....",
        "...oooooo...",
        "..oyuyuyyo..",
        ".ooyuyuyuooo",
        "oaynyuyuycdo",
        "oAyuAnyAdcgo",
        "oAaAaAaAaGlo",
        "owwwwwwwwweo",
        ".owwwwwwweo.",
        "..oewwwweo..",
        "...oooooo...",
    )
    private val GUDEG = listOf(
        "............",
        "............",
        "..ooo..oooo.",
        ".owwWoonnnbo",
        "owwwwWonyybo",
        "owwwwwonuubo",
        "onnbdnbnnbdo",
        "obdnbcdbndbo",
        "oGcbdcbdcbGo",
        "owwwwwwwwwwo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )
    private val AYAM_BETUTU = listOf(
        "............",
        "..........oo",
        "....oooo.owo",
        "..ooykkKoowo",
        ".oykkkyKokKo",
        "oykykkkKkkKo",
        "okkKykkKKKKo",
        "GKkkKkkKKKoG",
        "lGKKKKKKKGgl",
        "owwwwwwwwwwo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )
    private val SOTO_BANJAR = listOf(
        ".s.....s....",
        "..s...s.....",
        "..oooo..ooo.",
        ".owyywoobnbo",
        "oYowwoYodbbo",
        "oTtYkYgYoooo",
        "oYtTYkYtYYgo",
        "owwwwwwwwweo",
        ".owwwwwwweo.",
        "..oewwwweo..",
        "...oooooo...",
        "............",
    )
    private val TINUTUAN = listOf(
        "..s....s....",
        ".s....s.....",
        "...oooooo...",
        ".ooYgGkYyoo.",
        "oYgGYkKyuYYo",
        "oyuYgYYgGkYo",
        "oYkKYyuYgYTo",
        "owwwwwwwwweo",
        ".owwwwwwweo.",
        "..oewwwweo..",
        "...oooooo...",
        "............",
    )
    private val PAPEDA = listOf(
        ".........tb.",
        "..oooo..tb..",
        ".oiwwiotb...",
        "oiwiwwbo....",
        "owiwwiwo....",
        "onnnnnbo....",
        ".obbbbooooo.",
        "..ooooyWWyGo",
        ".....ouEEyuo",
        ".....owwwweo",
        "......owweo.",
        ".......ooo..",
    )
    private val SEI = listOf(
        "............",
        "............",
        "...oooooo...",
        "..oxMmqxMo..",
        ".omqxMmqxMo.",
        "oxMmqxMmqxoo",
        "oqxMmqxMmogo",
        ".oqxMmqxoGgo",
        "..oooooorRro",
        "owwwwwwwwwwo",
        ".oeeeeeeeeo.",
        "..oooooooo..",
    )

    /** Exactly 12 rows of 12 chars; '.' = transparent. null for foods not in this part. */
    fun art(f: Food): List<String>? = when (f) {
        Food.GULA_MERAH -> GULA_MERAH
        Food.TEPUNG_KETAN -> TEPUNG_KETAN
        Food.SAGU -> SAGU
        Food.NANGKA -> NANGKA
        Food.MIE_ACEH -> MIE_ACEH
        Food.GUDEG -> GUDEG
        Food.AYAM_BETUTU -> AYAM_BETUTU
        Food.SOTO_BANJAR -> SOTO_BANJAR
        Food.TINUTUAN -> TINUTUAN
        Food.PAPEDA -> PAPEDA
        Food.SEI -> SEI
        else -> null
    }
}
