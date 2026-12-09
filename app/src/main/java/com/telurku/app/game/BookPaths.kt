package com.telurku.app.game

/** A choice at the bottom of a page in a Pilih Cerita book: the button text and the page it leads to. */
class Choice(val label: String, val to: String)

/**
 * One page of a Pilih Cerita book. A page has a [next] page, or [choices], or is an [ending]
 * (the ending's name). Pages are found by id; every book starts at [BookPaths.START].
 */
class StoryNode(
    val text: String,
    val next: String? = null,
    val choices: List<Choice> = emptyList(),
    val ending: String? = null,
    val pic: PagePic = PagePic.HEART,
)

private fun page(pic: PagePic, text: String, next: String) = StoryNode(text, next = next, pic = pic)
private fun pick(pic: PagePic, text: String, vararg choices: Pair<String, String>) =
    StoryNode(text, choices = choices.map { Choice(it.first, it.second) }, pic = pic)
private fun end(pic: PagePic, text: String, name: String) = StoryNode(text, ending = name, pic = pic)

/** The stories of the Pilih Cerita books, where the reader picks the path. Written for the game. */
object BookPaths {
    const val START = "awal"

    fun story(b: Book): Map<String, StoryNode> = when (b) {
        Book.GUA_KRISTAL -> GUA
        Book.PASAR_MALAM -> PASAR
        Book.PERAHU_KERTAS -> PERAHU
        else -> emptyMap()
    }

    /** The pages read one after another from [from] until a choice or an ending. */
    fun follow(b: Book, from: String): List<String> {
        val s = story(b)
        val out = mutableListOf(from)
        var id = from
        while (true) {
            val next = s[id]?.next ?: break
            if (next in out) break
            out.add(next)
            id = next
        }
        return out
    }

    fun endingIds(b: Book): List<String> = story(b).filter { it.value.ending != null }.keys.toList()

    fun key(b: Book, id: String) = "${b.name}:$id"

    fun found(g: Game, b: Book): Int = endingIds(b).count { key(b, it) in g.endings }

    fun allEndingsFound(g: Game, b: Book): Boolean {
        val ids = endingIds(b)
        return ids.isNotEmpty() && ids.all { key(b, it) in g.endings }
    }

    private val GUA = mapOf(
        START to page(PagePic.CAVE,
            "Pagi itu, kamu dan sahabatmu, Kepi si kepiting, menemukan sebuah gua di balik air terjun. Dari dalam gua terlihat cahaya berkilauan. \"Ayo kita lihat!\" kata Kepi bersemangat.",
            "cabang",
        ),
        "cabang" to pick(PagePic.CAVE_FORK,
            "Di dalam gua, jalannya bercabang dua. Jalan kiri terang karena ada kristal biru di dindingnya. Jalan kanan gelap, tapi terdengar suara gemericik air.",
            "Lewat jalan kiri yang terang" to "kiri",
            "Lewat jalan kanan yang gelap" to "kanan",
        ),
        "kiri" to page(PagePic.CRYSTALS,
            "Kalian berjalan di antara kristal biru yang berkilau seperti bintang. Semakin dalam, kristalnya berganti warna: hijau, kuning, lalu merah muda. Indah sekali!",
            "pintu",
        ),
        "pintu" to pick(PagePic.STONE_DOOR,
            "Di ujung lorong ada pintu batu dengan teka-teki: \"Aku punya banyak kunci, tapi tidak bisa membuka pintu. Siapakah aku?\" Kepi menggaruk kepalanya dengan capit.",
            "Jawab: piano" to "piano",
            "Ketuk pintunya saja" to "ketuk",
        ),
        "piano" to page(PagePic.CRYSTALS,
            "\"Piano!\" jawabmu. Piano punya tuts yang disebut kunci nada. Pintu batu bergeser pelan... Di baliknya ada ruangan penuh kristal pelangi yang bersinar terang!",
            "akhir_kristal",
        ),
        "akhir_kristal" to end(PagePic.NIGHT,
            "Kristal-kristal itu berdenting lembut saat tertiup angin. Kalian membawa pulang satu kristal kecil sebagai kenang-kenangan. Sejak itu, kamarmu selalu berkilau di malam hari.",
            "Kristal Pelangi",
        ),
        "ketuk" to page(PagePic.BAT,
            "Tok, tok, tok! Di balik pintu ternyata ada seekor kelelawar tua yang terbangun. \"Siapa itu?\" tanyanya sambil mengucek mata. Kalian minta maaf karena sudah membangunkannya.",
            "kelelawar",
        ),
        "kelelawar" to page(PagePic.TEA,
            "Kelelawar tua itu ternyata ramah. Ia mengajak kalian minum teh daun mint dan bercerita tentang gua ini. Katanya, dulu gua ini rumah seekor naga emas!",
            "akhir_kelelawar",
        ),
        "akhir_kelelawar" to end(PagePic.SUNSET,
            "Hari sudah sore saat kalian pamit. Kelelawar tua berjanji akan datang berkunjung. Kadang, teman baru lebih berharga daripada harta karun.",
            "Sahabat Kelelawar",
        ),
        "kanan" to page(PagePic.UNDER_RIVER,
            "Jalan kanan gelap dan licin. Kepi memegang tanganmu erat-erat. Suara air makin keras, dan kalian tiba di tepi sungai bawah tanah.",
            "sungai",
        ),
        "sungai" to pick(PagePic.UNDER_RIVER,
            "Di tepi sungai ada perahu kecil dari daun teratai raksasa. Ada juga tangga batu yang menuju ke atas. \"Mau lewat mana?\" bisik Kepi.",
            "Naik perahu daun" to "perahu",
            "Naik tangga batu" to "tangga",
        ),
        "perahu" to page(PagePic.LEAF_BOAT,
            "Perahu daun meluncur pelan mengikuti arus. Ikan-ikan kecil yang bercahaya berenang di sekitar kalian, seperti lampu-lampu mungil. Arus membawa kalian keluar gua menuju laguna.",
            "akhir_peta",
        ),
        "akhir_peta" to end(PagePic.SUNSET,
            "Di laguna, matahari terbenam berwarna jingga. Kalian menemukan botol berisi peta tua yang mengapung. Petualangan berikutnya sudah menunggu!",
            "Peta Rahasia",
        ),
        "tangga" to page(PagePic.STAIRS,
            "Tangga batu itu panjang sekali. Napas kalian terengah-engah, tapi kalian terus naik. Akhirnya kalian tiba di puncak bukit, tepat di atas gua!",
            "akhir_puncak",
        ),
        "akhir_puncak" to end(PagePic.HILLTOP,
            "Dari puncak bukit, seluruh Pulau Cangkang terlihat jelas: pantai, kebun, dan rumahmu yang kecil. Kalian duduk makan bekal sambil menikmati angin. Pemandangan terindah didapat dengan kerja keras.",
            "Puncak Bukit",
        ),
    )

    private val PASAR = mapOf(
        START to page(PagePic.LANTERNS,
            "Malam ini bulan purnama, dan Pulau Cangkang mengadakan pasar malam! Lampion warna-warni bergantungan di mana-mana. Nenek memberimu lima koin untuk bersenang-senang.",
            "pilih_kios",
        ),
        "pilih_kios" to pick(PagePic.MARKET_NIGHT,
            "Banyak sekali yang menarik. Di kiri ada kios lempar gelang. Di kanan ada kios kue putu yang harum sekali. Mau ke mana dulu?",
            "Main lempar gelang" to "gelang",
            "Beli kue putu" to "kue",
        ),
        "gelang" to pick(PagePic.RING_TOSS,
            "Penjaga kios, Pak Kura, memberimu tiga gelang. Gelang pertama meleset. Gelang kedua juga meleset. Tinggal satu lagi!",
            "Lempar pelan sambil membidik" to "bidik",
            "Lempar sekuat tenaga" to "kuat",
        ),
        "bidik" to page(PagePic.RING_TOSS,
            "Kamu menarik napas, membidik dengan hati-hati, lalu melempar pelan. Gelang berputar di udara... dan masuk! Semua orang bertepuk tangan.",
            "akhir_boneka",
        ),
        "akhir_boneka" to end(PagePic.STAR_DOLL,
            "Hadiahnya boneka bintang yang lembut. Kamu memberikannya pada anak kecil yang menangis karena tersesat, lalu membantunya menemukan ibunya. Malam itu terasa hangat sekali.",
            "Boneka Bintang",
        ),
        "kuat" to page(PagePic.LANTERNS,
            "Wusss! Gelangmu terbang tinggi, melewati kios, dan tersangkut di tiang lampion. Lampion itu bergoyang, dan ternyata ada surat terselip di dalamnya!",
            "akhir_undian",
        ),
        "akhir_undian" to end(PagePic.LETTER,
            "Isi suratnya: \"Siapa pun yang menemukan ini, datanglah ke panggung.\" Di sana, kamu diumumkan sebagai pemenang undian rahasia: kue gratis selama sebulan! Kadang kejutan datang dari kesalahan.",
            "Undian Rahasia",
        ),
        "kue" to pick(PagePic.MARKET_NIGHT,
            "Kue putu buatan Bu Bebek masih hangat, dengan gula merah yang meleleh di dalamnya. Saat sedang makan, kamu melihat seekor kucing kecil menatap kuemu dengan lapar.",
            "Bagi kuemu dengan kucing" to "bagi",
            "Habiskan sendiri" to "habis",
        ),
        "bagi" to page(PagePic.CAT,
            "Kamu memberinya separuh kue. Kucing kecil makan dengan lahap, lalu mengeong senang dan mengikutimu ke mana-mana sepanjang malam. Ekornya bergoyang-goyang gembira.",
            "akhir_kucing",
        ),
        "akhir_kucing" to end(PagePic.CAT,
            "Saat pasar tutup, kucing itu ikut pulang. Ternyata ia kucing Bu Bebek yang hilang! Bu Bebek senang sekali dan mengajarimu resep kue putu.",
            "Kucing yang Hilang",
        ),
        "habis" to page(PagePic.CAT,
            "Kamu menghabiskan kuenya sendiri. Enak sekali! Tapi kucing kecil itu masih menatapmu dengan sedih, dan kamu jadi merasa tidak enak.",
            "ikan",
        ),
        "ikan" to page(PagePic.GRILLED_FISH,
            "Kamu memakai koin terakhirmu untuk membeli ikan bakar kecil untuk kucing itu. Ia makan dengan gembira. Ternyata berbagi membuat hatimu ikut kenyang.",
            "akhir_ikan",
        ),
        "akhir_ikan" to end(PagePic.HEART,
            "Kamu pulang tanpa koin, tapi dengan hati yang senang. Kucing kecil itu mengantarmu sampai ke ujung jalan. Kebaikan kecil, walau datang terlambat, tetap berarti.",
            "Ikan Bakar Kecil",
        ),
    )

    private val PERAHU = mapOf(
        START to page(PagePic.PAPER_BOAT,
            "Kepi si kepiting membuat perahu dari kertas. \"Aku mau berlayar keliling pulau!\" katanya. Kamu ikut naik ke perahu kecil itu, yang ajaibnya bisa mengapung dengan kuat.",
            "laut_pantai",
        ),
        "laut_pantai" to pick(PagePic.SEA,
            "Angin bertiup lembut. Kalian bisa menyusuri pantai yang tenang, atau berlayar ke tengah laut tempat lumba-lumba sering bermain.",
            "Menyusuri pantai" to "pantai",
            "Ke tengah laut" to "laut",
        ),
        "pantai" to pick(PagePic.TURTLE_NET,
            "Kalian melewati batu karang dan pohon kelapa. Di pantai, ada penyu tua yang kesulitan karena kakinya terlilit jaring.",
            "Menolong penyu sendiri" to "tolong",
            "Panggil penjaga pantai" to "panggil",
        ),
        "tolong" to page(PagePic.TURTLE_NET,
            "Kepi memotong jaring itu dengan capitnya, pelan-pelan supaya tidak melukai. Akhirnya penyu tua bebas! Ia mengedipkan mata dengan senang.",
            "akhir_karang",
        ),
        "akhir_karang" to end(PagePic.CORAL,
            "Sebagai tanda terima kasih, penyu tua mengajak kalian naik ke punggungnya dan melihat taman karang yang penuh warna. Perahu kertas menunggu di permukaan.",
            "Taman Karang",
        ),
        "panggil" to page(PagePic.GULL,
            "Kalian berlayar cepat ke pos penjaga pantai. Pak Camar datang membawa gunting dan membebaskan penyu itu dengan hati-hati. Penyu tua berterima kasih sambil mengangguk pelan.",
            "akhir_lencana",
        ),
        "akhir_lencana" to end(PagePic.GULL,
            "Pak Camar memuji kalian. \"Memanggil orang dewasa saat ragu itu pilihan yang pintar.\" Kalian mendapat lencana Penjaga Pantai Cilik!",
            "Penjaga Pantai Cilik",
        ),
        "laut" to pick(PagePic.DOLPHINS,
            "Di tengah laut, lumba-lumba melompat di sekitar perahu. Tapi tiba-tiba awan gelap datang, dan ombak mulai tinggi! Perahu kertas bergoyang-goyang.",
            "Putar balik ke pantai" to "balik",
            "Ikuti lumba-lumba" to "lumba",
        ),
        "balik" to page(PagePic.RAIN,
            "Kalian mendayung sekuat tenaga kembali ke pantai. Perahu kertas mulai basah, tapi kalian mendarat tepat sebelum hujan turun. Petir menyambar di kejauhan.",
            "akhir_cokelat",
        ),
        "akhir_cokelat" to end(PagePic.TEA,
            "Dari dalam rumah, kalian melihat badai lewat sambil minum cokelat hangat. Besoknya kalian membuat perahu baru yang lebih kuat. Tahu kapan harus berhenti juga termasuk berani.",
            "Cokelat Hangat",
        ),
        "lumba" to page(PagePic.DOLPHINS,
            "Lumba-lumba berenang di depan, seolah menunjukkan jalan. Mereka membawa kalian ke sebuah pulau kecil yang terlindung dari badai.",
            "rumah_pohon",
        ),
        "rumah_pohon" to page(PagePic.TREEHOUSE,
            "Di pulau kecil itu ada rumah pohon kosong dengan tulisan \"Untuk pelaut yang tersesat\". Di dalamnya ada selimut, lampu, dan kue kering. Hujan mengetuk-ngetuk atap daun dengan lembut.",
            "akhir_pelaut",
        ),
        "akhir_pelaut" to end(PagePic.LETTER,
            "Kalian berteduh sampai badai reda. Sebelum pergi, kalian meninggalkan surat terima kasih dan sebungkus kue untuk pelaut berikutnya. Kebaikan selalu berputar.",
            "Rumah Pohon Pelaut",
        ),
    )
}
