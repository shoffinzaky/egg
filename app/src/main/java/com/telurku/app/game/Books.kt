package com.telurku.app.game

/** One quiz question at the end of a book. [answer] is the index of the right option. */
class Quiz(val q: String, val options: List<String>, val answer: Int)

enum class Genre(val label: String) {
    LEGENDA("Legenda"),
    FABEL("Fabel"),
    PULAU("Cerita Pulau"),
    PILIHAN("Pilih Cerita"),
}

/**
 * Books sold in the Supermarket and read in the Kamar. The names are saved: only add new ones.
 * [cover] is the colour of the book, [short] the title lines printed on the pixel cover.
 * The stories are retold in our own words, short and gentle for children.
 */
enum class Book(
    val title: String,
    val short: List<String>,
    val origin: String,
    val genre: Genre,
    val price: Int,
    val cover: Long,
) {
    MALIN_KUNDANG("Malin Kundang", listOf("MALIN", "KUNDANG"), "Sumatera Barat", Genre.LEGENDA, 30, 0xFF3A6FB0),
    TIMUN_MAS("Timun Mas", listOf("TIMUN", "MAS"), "Jawa Tengah", Genre.LEGENDA, 30, 0xFF3E8E4A),
    BAWANG_MERAH("Bawang Merah Bawang Putih", listOf("BAWANG", "MERAH", "PUTIH"), "Riau", Genre.LEGENDA, 30, 0xFFC2455A),
    SANGKURIANG("Sangkuriang dan Gunung Tangkuban Perahu", listOf("SANGKU-", "RIANG"), "Jawa Barat", Genre.LEGENDA, 35, 0xFF6B4FA0),
    DANAU_TOBA("Legenda Danau Toba", listOf("DANAU", "TOBA"), "Sumatera Utara", Genre.LEGENDA, 35, 0xFF2D8A99),
    KEONG_MAS("Keong Mas", listOf("KEONG", "MAS"), "Jawa Timur", Genre.LEGENDA, 35, 0xFFB5651D),
    RORO_JONGGRANG("Roro Jonggrang dan Seribu Candi", listOf("RORO", "JONG-", "GRANG"), "Yogyakarta", Genre.LEGENDA, 40, 0xFF8A3B2E),
    BATU_MENANGIS("Batu Menangis", listOf("BATU", "MENANGIS"), "Kalimantan Barat", Genre.LEGENDA, 35, 0xFF5E6A7A),
    BANYUWANGI("Asal-usul Banyuwangi", listOf("BANYU-", "WANGI"), "Jawa Timur", Genre.LEGENDA, 40, 0xFF2F7F6F),
    MANDALIKA("Putri Mandalika", listOf("PUTRI", "MANDA-", "LIKA"), "Nusa Tenggara Barat", Genre.LEGENDA, 40, 0xFFD0606E),
    LUTUNG_KASARUNG("Lutung Kasarung", listOf("LUTUNG", "KASA-", "RUNG"), "Jawa Barat", Genre.LEGENDA, 45, 0xFF4A6B2A),
    CINDELARAS("Cindelaras dan Ayam Jago", listOf("CINDE-", "LARAS"), "Jawa Timur", Genre.LEGENDA, 45, 0xFFB83A3A),
    KANCIL_BUAYA("Si Kancil dan Buaya", listOf("KANCIL", "DAN", "BUAYA"), "Fabel Nusantara", Genre.FABEL, 25, 0xFF5A9A3A),
    KANCIL_TIMUN("Si Kancil Mencuri Timun", listOf("KANCIL", "& TIMUN"), "Fabel Nusantara", Genre.FABEL, 25, 0xFFC98A2A),
    KURA_MONYET("Kura-kura dan Monyet", listOf("KURA2", "DAN", "MONYET"), "Fabel Nusantara", Genre.FABEL, 25, 0xFF8A6A3A),
    GAJAH_SEMUT("Gajah dan Semut", listOf("GAJAH", "DAN", "SEMUT"), "Fabel Nusantara", Genre.FABEL, 25, 0xFF7A5AA0),
    TELUR_TERDAMPAR("Telur yang Terdampar di Pantai", listOf("TELUR", "TERDAM-", "PAR"), "Pulau Cangkang", Genre.PULAU, 30, 0xFFE07A5F),
    NAGA_EMAS("Petualangan Naga Emas", listOf("NAGA", "EMAS"), "Pulau Cangkang", Genre.PULAU, 50, 0xFF3B2A6A),
    LEMBAH_BANTAL("Surat dari Lembah Bantal", listOf("SURAT", "LEMBAH", "BANTAL"), "Pulau Cangkang", Genre.PULAU, 40, 0xFF6A9AD0),
    RESEP_NENEK("Rahasia Resep Nenek Kepiting", listOf("RESEP", "NENEK", "KEPITING"), "Pulau Cangkang", Genre.PULAU, 40, 0xFFD06A3A),
    GUA_KRISTAL("Misteri Gua Kristal", listOf("GUA", "KRISTAL"), "Pulau Cangkang", Genre.PILIHAN, 50, 0xFF2A4A7A),
    PASAR_MALAM("Pasar Malam Bulan Purnama", listOf("PASAR", "MALAM"), "Pulau Cangkang", Genre.PILIHAN, 50, 0xFF5A2A6A),
    PERAHU_KERTAS("Perahu Kertas Kepi", listOf("PERAHU", "KERTAS"), "Pulau Cangkang", Genre.PILIHAN, 50, 0xFF2A7A8A),
    ;

    /** Pilih Cerita: the reader picks the path; no quiz, several endings. */
    val branching: Boolean get() = genre == Genre.PILIHAN

    val pages: List<String> get() = BookText.pages(this)
    val quiz: List<Quiz> get() = BookText.quiz(this)

    /** The picture above each page, same order as [pages]. */
    val pics: List<PagePic> get() = BookText.pics(this)
}

/** Buying, bookmarks and the reward for finishing a book. */
object Reading {
    const val COINS_FIRST = 10
    const val COINS_PER_RIGHT = 5

    fun buy(g: Game, b: Book): Boolean {
        if (b in g.booksOwned) return false
        if (g.coins < b.price) { g.message = "Koinnya kurang. Buku ${b.title} harganya ${b.price} koin."; return false }
        g.coins -= b.price
        g.booksOwned.add(b)
        Meta.addXp(g, 3)
        g.message = "Buku ${b.title} masuk ke rak buku di Kamar!"
        return true
    }

    /**
     * Reading a book again gives its small reward once a day per book (v19: it could be repeated
     * without end for XP). True when the reward is still open today, and marks it taken.
     */
    internal fun takeRereadReward(g: Game, b: Book): Boolean {
        val today = WorldRules.dayKey(System.currentTimeMillis())
        if (g.rereadDay != today) { g.rereadDay = today; g.rereadToday.clear() }
        return g.rereadToday.add(b)
    }

    /** Finished the book with [right] quiz answers correct. Returns the reward lines. */
    fun finish(g: Game, b: Book, right: Int): List<String> {
        val first = b !in g.booksRead
        val perfect = right == b.quiz.size
        val out = mutableListOf<String>()
        g.readTimes++
        g.bookmarks.remove(b)
        DreamRules.note(g, "Kamu membacakan ${b.title}.")
        val rewarded = first || takeRereadReward(g, b)
        if (rewarded) g.happy = (g.happy + if (first) 10 else 5).coerceAtMost(100.0)
        if (first) {
            g.booksRead.add(b)
            val coins = COINS_FIRST + COINS_PER_RIGHT * right
            g.coins += coins
            Meta.addXp(g, 15)
            out.add("+$coins koin")
            out.add("+15 XP")
        } else if (rewarded) {
            Meta.addXp(g, 3)
            out.add("+3 XP")
        } else {
            out.add("Hadiah baca ulang: besok lagi.")
        }
        if (rewarded) out.add("Pet ikut senang!")
        if (perfect && g.quizPerfect.add(b)) out.add("Kuis sempurna!")
        g.message = "Selesai membaca ${b.title}. Kuis benar $right/${b.quiz.size}."
        return out
    }
}

/** Reaching an ending in a Pilih Cerita book. Returns the reward lines. */
fun Reading.reachEnding(g: Game, b: Book, id: String): List<String> {
    val firstBook = b !in g.booksRead
    val newEnding = g.endings.add(BookPaths.key(b, id))
    val out = mutableListOf<String>()
    g.readTimes++
    g.bookmarks.remove(b)
    DreamRules.note(g, "Kamu membacakan ${b.title}.")
    when {
        firstBook -> {
            g.booksRead.add(b)
            g.coins += 20
            Meta.addXp(g, 15)
            g.happy = (g.happy + 10).coerceAtMost(100.0)
            out.add("+20 koin")
            out.add("+15 XP")
        }
        newEnding -> {
            g.coins += 10
            Meta.addXp(g, 5)
            g.happy = (g.happy + 5).coerceAtMost(100.0)
            out.add("Akhir baru! +10 koin")
            out.add("+5 XP")
        }
        else -> {
            if (Reading.takeRereadReward(g, b)) Meta.addXp(g, 2)
            out.add("Akhir ini sudah pernah ditemukan.")
        }
    }
    out.add("Akhir ditemukan: ${BookPaths.found(g, b)}/${BookPaths.endingIds(b).size}")
    g.message = "Selesai membaca ${b.title}."
    return out
}

private fun q(text: String, vararg options: String, answer: Int) = Quiz(text, options.toList(), answer)

/**
 * The small picture above the text on each page. Only a picture id: the drawing is in the UI.
 * Pictures are shared between books, so new pages can reuse them.
 */
enum class PagePic {
    VILLAGE_SEA, SHIP, FAREWELL, RICHES, REUNION, STORM, STONE, HUT_NIGHT, GIANT, GOLD_CUCUMBER,
    MOUNTAIN, CHASE, CUCUMBER_FIELD, MUD, HUG, HOUSE, RIVER, GRANNY_HUT, SOUP, PUMPKINS,
    SNAKES, HEART, DOG_FOREST, DEER, PATH, VILLAGE, LAKE_BOAT, FOREST, DAWN_ROOSTER, GOLD_FISH,
    GIRL, FIELD, MEAL, RAIN, LAKE_ISLAND, CASTLE, WITCH, SNAIL, PRINCESS, KING,
    TEMPLE, TEMPLES_NIGHT, FIRE_NIGHT, STATUE, MARKET, FLOWERS, NIGHT, BEACH, WAVES, NYALE,
    MONKEY, POND, EGG_FALL, ROOSTER, ROOSTERS, FRUIT_TREE, CROCS, KANCIL_HOP, SCARECROW, CAGE,
    DOG, SPROUT, BANANA, TURTLE, BANANA_MONKEY, ELEPHANT, ANTS, EGG_BEACH, SEA, PALM_EGG,
    EGG_CRACK, HATCHLING, DRAGON, RABBIT, FIRE, VALLEY, LETTER, DUCK, TEA, CRAB,
    CAVE, CAVE_FORK, CRYSTALS, STONE_DOOR, BAT, UNDER_RIVER, LEAF_BOAT, SUNSET, STAIRS, HILLTOP,
    LANTERNS, MARKET_NIGHT, RING_TOSS, STAR_DOLL, CAT, GRILLED_FISH, PAPER_BOAT, TURTLE_NET, CORAL, GULL,
    DOLPHINS, TREEHOUSE,
}

object BookText {
    fun pages(b: Book): List<String> = spreads(b).map { it.second }

    fun pics(b: Book): List<PagePic> = spreads(b).map { it.first }

    /** Each page: its picture and its text. */
    private fun spreads(b: Book): List<Pair<PagePic, String>> = when (b) {
        Book.MALIN_KUNDANG -> listOf(
            PagePic.VILLAGE_SEA to "Di sebuah kampung nelayan di pantai Sumatera Barat, hiduplah seorang ibu dan anaknya, Malin Kundang. Ayah Malin sudah lama pergi berlayar dan tidak pernah pulang. Ibunya bekerja keras setiap hari agar Malin bisa makan dan tumbuh sehat.",
            PagePic.SHIP to "Malin tumbuh menjadi pemuda yang cerdas dan kuat. Suatu hari, sebuah kapal dagang besar singgah di pantai. Malin ingin ikut berlayar dan mencari rezeki di negeri seberang. Ia ingin pulang membawa banyak uang untuk ibunya.",
            PagePic.HUG to "Ibunya sedih, tapi akhirnya mengizinkan. \"Jangan lupakan Ibu, Nak. Pulanglah kalau sudah berhasil,\" pesannya sambil menangis. Malin berjanji, lalu kapal pun berangkat. Sang ibu terus melambaikan tangan sampai kapal itu hilang dari pandangan.",
            PagePic.RICHES to "Bertahun-tahun berlalu. Malin bekerja keras dan menjadi saudagar yang kaya raya. Ia punya kapal sendiri, banyak anak buah, dan menikah dengan seorang gadis bangsawan. Tapi makin kaya, Malin makin jarang mengingat ibunya.",
            PagePic.REUNION to "Suatu hari kapal Malin berlabuh di kampung halamannya. Ibunya yang sudah tua mendengar kabar itu dan bergegas ke pantai. \"Malin, anakku! Ibu rindu sekali,\" serunya sambil memeluk Malin.",
            PagePic.FAREWELL to "Malin malu melihat ibunya yang miskin dan berbaju lusuh. Di depan istrinya ia berkata, \"Aku tidak kenal perempuan ini!\" Ia menyuruh anak buahnya segera berlayar pergi. Ibunya hanya bisa menangis melihat kapal itu menjauh.",
            PagePic.STORM to "Hati sang ibu hancur. Ia berdoa sambil menangis di tepi pantai. Tak lama, langit menjadi gelap dan badai besar datang mengguncang kapal Malin. Petir menyambar dan ombak setinggi bukit menghantam kapal.",
            PagePic.STONE to "Kapal itu pecah, dan Malin terdampar di pantai. Tubuhnya perlahan berubah menjadi batu. Konon, batu Malin Kundang masih bisa dilihat di Pantai Air Manis. Sayangi dan hormati orang tua kita, ya.",
        )
        Book.TIMUN_MAS -> listOf(
            PagePic.HUT_NIGHT to "Mbok Srini tinggal sendirian di tepi hutan. Setiap hari ia berdoa agar diberi seorang anak. Suatu malam, datanglah raksasa hijau yang besar sekali. Langkahnya membuat tanah bergetar.",
            PagePic.GIANT to "Raksasa itu memberinya biji mentimun. \"Tanamlah ini. Kau akan dapat anak, tapi saat ia berumur tujuh belas tahun, serahkan ia padaku,\" katanya. Karena sangat ingin punya anak, Mbok Srini setuju.",
            PagePic.GOLD_CUCUMBER to "Biji itu tumbuh menjadi pohon timun dengan satu buah emas yang besar. Saat dibelah, di dalamnya ada bayi perempuan yang cantik. Mbok Srini menamainya Timun Mas dan merawatnya dengan penuh kasih.",
            PagePic.MOUNTAIN to "Timun Mas tumbuh menjadi gadis yang rajin dan baik hati. Tapi Mbok Srini makin cemas, karena ulang tahun ketujuh belas sudah dekat. Ia pergi menemui seorang pertapa di gunung untuk minta tolong. Jalannya mendaki dan berbatu, tapi ia tidak menyerah.",
            PagePic.CHASE to "Pertapa memberinya empat bungkusan kecil: biji timun, jarum, garam, dan terasi. Saat raksasa datang, Timun Mas berlari secepat-cepatnya ke dalam hutan. Raksasa mengejarnya dengan langkah yang berdebum.",
            PagePic.CUCUMBER_FIELD to "Timun Mas melempar biji timun, dan tumbuhlah ladang timun yang lebat. Raksasa berhenti untuk makan timun, lalu mengejar lagi. Jarum yang dilempar menjadi hutan bambu, dan garam berubah menjadi lautan luas.",
            PagePic.MUD to "Raksasa masih bisa berenang menyeberang. Akhirnya Timun Mas melempar terasi, dan muncullah lautan lumpur yang mendidih. Gelembungnya meletup-letup, blub, blub! Raksasa terjebak di dalamnya dan tidak pernah kembali.",
            PagePic.HUG to "Timun Mas pulang dan memeluk ibunya erat-erat. Mereka berterima kasih kepada pertapa yang baik hati. Sejak itu mereka hidup tenang dan bahagia. Keberanian dan akal yang cerdik bisa mengalahkan lawan yang jauh lebih besar.",
        )
        Book.BAWANG_MERAH -> listOf(
            PagePic.HOUSE to "Bawang Putih adalah gadis yang baik dan rajin. Setelah ayahnya meninggal, ia tinggal bersama ibu tiri dan saudara tirinya, Bawang Merah. Mereka berdua malas dan selalu menyuruh Bawang Putih mengerjakan semua pekerjaan rumah.",
            PagePic.RIVER to "Suatu pagi, Bawang Putih mencuci baju di sungai. Tanpa sadar, kain kesayangan ibu tirinya hanyut terbawa arus. Ibu tirinya marah dan menyuruhnya mencari kain itu sampai ketemu. Bawang Putih menangis, tapi ia tetap berangkat.",
            PagePic.GRANNY_HUT to "Bawang Putih menyusuri sungai sampai hari gelap. Ia tiba di sebuah gubuk dan bertemu seorang nenek. \"Kain itu ada padaku, Nak. Tapi temani aku dulu selama seminggu, ya,\" kata nenek.",
            PagePic.SOUP to "Bawang Putih membantu nenek memasak, menyapu, dan mencuci dengan riang. Saat pulang, nenek mengembalikan kainnya dan menyuruhnya memilih satu labu sebagai hadiah. Bawang Putih memilih labu yang paling kecil.",
            PagePic.RICHES to "Di rumah, labu itu dibelah. Ternyata isinya penuh emas dan permata! Ibu tiri dan Bawang Merah iri sekali. Mereka ingin mendapat hadiah yang sama.",
            PagePic.PUMPKINS to "Bawang Merah sengaja menghanyutkan kain di sungai, lalu pergi ke gubuk nenek. Tapi selama di sana ia malas dan suka membantah. Saat pulang, ia langsung memilih labu yang paling besar.",
            PagePic.SNAKES to "Sampai di rumah, labu besar itu dibelah dengan tidak sabar. Isinya ternyata binatang-binatang yang menakutkan! Ada ular dan laba-laba besar. Bawang Merah dan ibunya menjerit dan lari ketakutan.",
            PagePic.HEART to "Mereka akhirnya sadar bahwa sifat iri dan serakah hanya membawa celaka. Mereka meminta maaf kepada Bawang Putih, dan Bawang Putih memaafkan mereka. Kebaikan hati selalu membawa berkah.",
        )
        Book.SANGKURIANG -> listOf(
            PagePic.DOG_FOREST to "Di tanah Pasundan hidup seorang putri bernama Dayang Sumbi bersama anaknya, Sangkuriang. Mereka ditemani seekor anjing setia bernama Tumang. Sangkuriang suka sekali berburu ke hutan bersama Tumang.",
            PagePic.DEER to "Suatu hari Sangkuriang tidak mendapat buruan sama sekali. Ia kesal karena Tumang tidak mau mengejar rusa. Dengan marah ia mengusir Tumang, dan anjing itu tidak pernah kembali.",
            PagePic.PATH to "Dayang Sumbi sangat sedih dan marah mendengarnya. Tanpa sengaja, ia memukul kepala Sangkuriang dengan sendok nasi hingga terluka. Sangkuriang pergi dari rumah dan mengembara jauh sekali, melewati banyak hutan dan gunung.",
            PagePic.VILLAGE to "Bertahun-tahun kemudian, Sangkuriang menjadi pemuda yang gagah dan sakti. Ia tiba di sebuah desa dan bertemu wanita cantik. Ia tidak tahu bahwa wanita itu adalah Dayang Sumbi, ibunya sendiri, yang tetap awet muda.",
            PagePic.LAKE_BOAT to "Sangkuriang ingin menikahinya. Tapi Dayang Sumbi melihat bekas luka di kepala pemuda itu dan sadar bahwa ia anaknya. Untuk menolak, ia memberi syarat yang mustahil: buatlah danau dan perahu besar dalam satu malam!",
            PagePic.FOREST to "Sangkuriang menyanggupi. Dengan bantuan makhluk gaib, ia membendung sungai Citarum dan menebang pohon besar untuk perahu. Suara kapak terdengar sepanjang malam. Pekerjaannya hampir selesai sebelum fajar.",
            PagePic.DAWN_ROOSTER to "Dayang Sumbi cemas. Ia membentangkan kain putih dan memukul lesung, sehingga ayam-ayam berkokok seperti pagi sudah tiba. Makhluk gaib pun pergi, dan perahu itu tidak selesai.",
            PagePic.MOUNTAIN to "Sangkuriang marah dan menendang perahunya hingga terbalik. Konon, perahu terbalik itulah yang menjadi Gunung Tangkuban Perahu di dekat Bandung. Sabar itu lebih baik daripada marah.",
        )
        Book.DANAU_TOBA -> listOf(
            PagePic.GOLD_FISH to "Dahulu kala di Sumatera Utara, ada seorang petani bernama Toba yang tinggal sendirian. Selain bertani, ia suka memancing di sungai. Suatu hari, kailnya mendapat ikan besar bersisik keemasan.",
            PagePic.GIRL to "Saat Toba hendak memasaknya, ikan itu tiba-tiba berubah menjadi wanita cantik. \"Aku ikan yang kau tangkap,\" katanya. Rambutnya panjang dan berkilau. Toba terpesona dan mengajaknya menikah.",
            PagePic.HEART to "Wanita itu setuju, dengan satu syarat. \"Jangan pernah kau ceritakan kepada siapa pun bahwa aku berasal dari seekor ikan.\" Toba pun berjanji dengan sungguh-sungguh. \"Rahasia ini akan kujaga,\" katanya.",
            PagePic.FIELD to "Mereka hidup bahagia dan dikaruniai anak laki-laki bernama Samosir. Samosir anak yang lucu, tapi makannya banyak sekali. Setiap hari ia mengantar bekal makan siang untuk ayahnya di ladang.",
            PagePic.MEAL to "Suatu siang, Samosir sangat lapar dan memakan bekal ayahnya di jalan. Toba yang lelah dan lapar menjadi sangat marah. Tanpa sadar ia berteriak, \"Dasar anak ikan!\"",
            PagePic.MOUNTAIN to "Samosir menangis dan mengadu pada ibunya. Sang ibu sedih karena Toba telah melanggar janji. Ia menyuruh Samosir berlari naik ke bukit secepatnya. Samosir berlari sampai ke puncak tanpa menoleh.",
            PagePic.RAIN to "Tak lama, langit gelap dan hujan deras turun tanpa henti. Air memancar dari tanah dan membanjiri lembah. Ibu Samosir pun kembali berubah menjadi ikan dan hilang di dalam air.",
            PagePic.LAKE_ISLAND to "Lembah itu berubah menjadi danau yang sangat luas, yaitu Danau Toba. Bukit tempat Samosir berlindung menjadi Pulau Samosir di tengahnya. Kita harus selalu menepati janji.",
        )
        Book.KEONG_MAS -> listOf(
            PagePic.CASTLE to "Di Kerajaan Daha, ada dua putri raja bernama Candra Kirana dan Dewi Galuh. Candra Kirana bertunangan dengan Raden Inu Kertapati, pangeran yang baik hati. Dewi Galuh merasa iri dan ingin merebut sang pangeran.",
            PagePic.WITCH to "Dewi Galuh pergi ke seorang penyihir jahat. Penyihir itu mengutuk Candra Kirana menjadi seekor keong berwarna emas. Dalam sekejap, sang putri hilang dari istana. Keong itu lalu dibuang ke sungai.",
            PagePic.SNAIL to "Suatu hari, seorang nenek miskin yang sedang mencari ikan menemukan keong emas itu. Karena cantik, keong itu dibawa pulang dan ditaruh di dalam tempayan. Nenek merawatnya dengan baik dan mengganti airnya setiap hari.",
            PagePic.MEAL to "Keesokan harinya, nenek heran. Setiap pulang mencari ikan, rumahnya sudah bersih dan makanan lezat sudah tersedia. Nasi hangat dan ikan bakar tertata rapi di meja. Siapa yang melakukannya?",
            PagePic.PRINCESS to "Nenek pura-pura pergi, lalu mengintip dari balik pintu. Ia melihat keong emas berubah menjadi putri cantik yang sedang memasak. Candra Kirana menceritakan kisahnya, dan nenek menyayanginya seperti cucu sendiri.",
            PagePic.PATH to "Sementara itu, Raden Inu Kertapati terus mencari tunangannya ke mana-mana. Ia menyamar sebagai rakyat biasa dan berjalan jauh. Ia bertanya pada setiap orang yang ditemuinya. Suatu hari ia singgah di gubuk nenek untuk minta minum.",
            PagePic.HUG to "Di sana ia melihat Candra Kirana dan langsung mengenalinya. Pertemuan itu membuat kutukan sang penyihir lenyap. Candra Kirana tidak akan menjadi keong lagi! Nenek ikut menangis karena bahagia.",
            PagePic.CASTLE to "Raden Inu membawa Candra Kirana dan nenek ke istana. Kejahatan Dewi Galuh terbongkar, dan ia pun meminta maaf. Candra Kirana dan Raden Inu menikah dan hidup bahagia.",
        )
        Book.RORO_JONGGRANG -> listOf(
            PagePic.CASTLE to "Dahulu di dekat Yogyakarta, ada kerajaan yang dipimpin Prabu Boko. Putrinya, Roro Jonggrang, terkenal sangat cantik. Suatu hari, kerajaan itu kalah perang melawan Bandung Bondowoso yang sakti.",
            PagePic.PRINCESS to "Bandung Bondowoso ingin menikahi Roro Jonggrang. Roro Jonggrang tidak mau, karena Bandung telah mengalahkan ayahnya. Tapi ia takut menolak terang-terangan. Hatinya sedih dan bingung.",
            PagePic.TEMPLE to "Roro Jonggrang pun memberi syarat. \"Buatkan aku seribu candi dalam satu malam,\" katanya. Ia yakin tidak ada yang mampu melakukannya. Bandung Bondowoso terdiam sejenak, lalu tersenyum.",
            PagePic.TEMPLES_NIGHT to "Bandung Bondowoso menyanggupinya. Malam itu ia memanggil ribuan makhluk halus untuk membantu. Candi demi candi berdiri dengan cepat sekali. Suara batu yang disusun terdengar sampai ke desa.",
            PagePic.FIRE_NIGHT to "Menjelang pagi, sudah berdiri sembilan ratus sembilan puluh sembilan candi. Roro Jonggrang panik! Ia membangunkan gadis-gadis desa untuk menumbuk padi dan membakar jerami.",
            PagePic.DAWN_ROOSTER to "Suara lesung dan cahaya api membuat ayam berkokok, seolah pagi sudah datang. Para makhluk halus pergi meninggalkan pekerjaannya. Candi keseribu pun tidak selesai.",
            PagePic.STATUE to "Bandung Bondowoso tahu ia telah ditipu. Dengan marah ia berkata, \"Kalau begitu, kaulah candi yang keseribu!\" Seketika Roro Jonggrang berubah menjadi arca batu.",
            PagePic.TEMPLE to "Konon arca itu masih ada di Candi Prambanan hingga sekarang. Cerita ini mengajarkan kita untuk berkata jujur. Menipu orang lain bisa berbalik merugikan diri sendiri.",
        )
        Book.BATU_MENANGIS -> listOf(
            PagePic.HOUSE to "Di sebuah bukit di Kalimantan Barat, tinggal seorang janda miskin dan putrinya, Darmi. Darmi sangat cantik, tapi ia malas dan sombong. Ia hanya suka berdandan dan tidak mau membantu ibunya.",
            PagePic.FIELD to "Ibunya bekerja di ladang dari pagi sampai sore. Tangannya kasar karena bekerja keras setiap hari. Uangnya selalu habis untuk membeli bedak dan baju Darmi. Meski begitu, sang ibu tetap menyayangi putrinya.",
            PagePic.PATH to "Suatu hari, mereka pergi ke pasar di desa. Jalannya jauh dan berdebu. Darmi berjalan di depan dengan baju bagus, sementara ibunya mengikuti di belakang dengan baju lusuh. Darmi malu berjalan bersama ibunya.",
            PagePic.MARKET to "Di jalan, orang-orang bertanya, \"Siapa wanita tua di belakangmu itu?\" Darmi menjawab, \"Oh, itu pembantuku.\" Ibunya diam saja walau hatinya sakit sekali.",
            PagePic.RAIN to "Setiap kali ada yang bertanya, Darmi memberi jawaban yang sama. Akhirnya sang ibu tidak kuat lagi menahan sedih. Ia berdoa sambil menangis, memohon agar putrinya diberi pelajaran.",
            PagePic.STATUE to "Tiba-tiba kaki Darmi terasa berat dan kaku. Perlahan-lahan tubuhnya berubah menjadi batu. \"Ibu, maafkan aku!\" teriak Darmi sambil menangis.",
            PagePic.STONE to "Tapi semuanya sudah terlambat. Darmi menjadi batu, namun dari batu itu air mata terus mengalir. Orang-orang menyebutnya Batu Menangis.",
            PagePic.HEART to "Jangan sombong dan jangan malu pada orang tua. Mereka menyayangi kita dengan sepenuh hati. Sudahkah kamu berterima kasih pada mereka hari ini?",
        )
        Book.BANYUWANGI -> listOf(
            PagePic.CASTLE to "Dahulu di ujung timur Pulau Jawa, ada seorang raja bernama Prabu Sulahkromo. Ia punya patih yang setia bernama Patih Sidopekso. Istri sang patih, Sri Tanjung, cantik dan baik hati.",
            PagePic.PATH to "Raja diam-diam ingin merebut Sri Tanjung. Ia menyuruh Patih Sidopekso pergi bertugas ke tempat yang sangat jauh. Selama patih pergi, raja membujuk Sri Tanjung, tapi Sri Tanjung tetap setia pada suaminya.",
            PagePic.KING to "Raja kesal karena ditolak. Saat Patih Sidopekso pulang, raja menyebarkan cerita bohong. \"Istrimu tidak setia selama kau pergi,\" katanya. Raja berharap sang patih membenci istrinya.",
            PagePic.RIVER to "Patih Sidopekso percaya pada sang raja. Ia marah dan membawa Sri Tanjung ke tepi sungai yang keruh. Airnya cokelat dan berbau tidak sedap. Sri Tanjung bersumpah bahwa ia tidak bersalah.",
            PagePic.GIRL to "\"Jika aku jujur, air sungai ini akan menjadi jernih dan harum,\" kata Sri Tanjung. Ia lalu mencelupkan selendangnya ke dalam air sungai. Semua orang menahan napas.",
            PagePic.FLOWERS to "Ajaib! Air yang keruh berubah menjadi jernih dan berbau harum seperti bunga. Ikan-ikan kecil terlihat berenang di dalamnya. Patih Sidopekso terkejut dan sadar bahwa istrinya berkata benar.",
            PagePic.HUG to "Ia menyesal karena lebih percaya pada kabar bohong. Sambil meminta maaf ia berseru, \"Banyu wangi! Banyu wangi!\" yang artinya air yang harum.",
            PagePic.VILLAGE to "Sejak itu, daerah tersebut dinamai Banyuwangi. Jangan mudah percaya pada kabar bohong, ya. Selalu cari tahu kebenarannya dulu.",
        )
        Book.MANDALIKA -> listOf(
            PagePic.PRINCESS to "Di Pulau Lombok, hiduplah seorang putri bernama Putri Mandalika. Ia cantik, pintar, dan sangat ramah kepada semua rakyat. Ia suka menolong warga yang sedang kesusahan. Semua orang menyayanginya.",
            PagePic.CASTLE to "Kabar tentang kebaikan sang putri tersebar ke mana-mana. Banyak pangeran dari berbagai kerajaan datang untuk melamarnya. Mereka membawa hadiah yang mewah. Masing-masing ingin menjadikan Mandalika permaisuri.",
            PagePic.KING to "Para pangeran mulai bertengkar. Mereka mengancam akan berperang jika lamarannya ditolak. Suasana kerajaan menjadi tegang. Putri Mandalika sangat sedih dan bingung.",
            PagePic.NIGHT to "Ia tidak ingin rakyatnya celaka karena perang. Berhari-hari ia berpikir dan berdoa. Akhirnya ia meminta semua pangeran dan rakyat berkumpul di Pantai Seger saat subuh.",
            PagePic.BEACH to "Di depan semua orang, Mandalika berkata, \"Aku tidak bisa memilih satu di antara kalian. Aku ingin menjadi milik semua orang, agar tidak ada yang bertengkar.\" Lalu ia berjalan menuju laut.",
            PagePic.WAVES to "Ombak datang, dan sang putri menghilang di antara buih. Orang-orang mencarinya, tapi yang mereka temukan hanyalah ribuan cacing laut warna-warni. Mereka percaya itulah jelmaan sang putri.",
            PagePic.NYALE to "Cacing laut itu disebut nyale. Setiap tahun, nyale muncul lagi di pantai Lombok. Warga datang beramai-ramai untuk menangkapnya dalam tradisi Bau Nyale.",
            PagePic.HEART to "Putri Mandalika mengajarkan kita untuk mengutamakan kedamaian. Ia ingin semua orang tetap rukun. Sampai sekarang, kisahnya dikenang dengan gembira setiap tahun.",
        )
        Book.LUTUNG_KASARUNG -> listOf(
            PagePic.CASTLE to "Di Kerajaan Pasir Batang, Prabu Tapa Agung punya dua putri: Purbararang si sulung dan Purbasari si bungsu. Raja memilih Purbasari yang baik hati untuk menjadi ratu. Purbararang sangat iri.",
            PagePic.FOREST to "Purbararang meminta bantuan dukun. Kulit Purbasari pun dibuat penuh bintik-bintik hitam. Dengan alasan itu, Purbararang mengusir adiknya ke hutan. Purbasari pergi sambil menangis, tapi ia tidak membalas.",
            PagePic.MONKEY to "Di hutan, Purbasari tinggal di sebuah gubuk sederhana. Ia ditemani seekor kera hitam yang disebut Lutung Kasarung. Lutung itu sangat baik dan selalu menjaganya.",
            PagePic.POND to "Ternyata Lutung Kasarung adalah jelmaan dewa bernama Guruminda. Suatu malam ia berdoa, dan muncullah sebuah telaga yang jernih. Lutung menyuruh Purbasari mandi di sana.",
            PagePic.PRINCESS to "Ajaib, kulit Purbasari kembali bersih dan bercahaya. Kabar ini membuat Purbararang cemas. Ia menantang adiknya untuk adu panjang rambut. Rakyat pun berkumpul untuk melihat.",
            PagePic.MONKEY to "Rambut Purbasari ternyata lebih panjang. Purbararang menantang lagi: siapa yang tunangannya lebih tampan. Purbasari malu, lalu menggandeng Lutung Kasarung.",
            PagePic.KING to "Purbararang tertawa terbahak-bahak. Tiba-tiba Lutung Kasarung berubah menjadi pemuda yang sangat tampan. Wajahnya bercahaya dan senyumnya ramah. Semua orang terdiam.",
            PagePic.CASTLE to "Purbararang mengakui kesalahannya dan meminta maaf. Purbasari memaafkan kakaknya dengan tulus. Purbasari menjadi ratu yang adil dan menikah dengan Guruminda.",
        )
        Book.CINDELARAS -> listOf(
            PagePic.CASTLE to "Raden Putra, raja Jenggala, punya permaisuri yang baik hati dan seorang selir yang licik. Selir itu iri dan ingin menjadi permaisuri. Ia membuat rencana jahat bersama tabib istana.",
            PagePic.FOREST to "Selir pura-pura sakit, dan tabib berkata permaisurilah yang meracuninya. Raja percaya dan sangat marah. Permaisuri yang sedang mengandung pun dibuang ke hutan. Di sana ia membangun gubuk kecil seorang diri.",
            PagePic.EGG_FALL to "Di hutan, permaisuri melahirkan anak laki-laki bernama Cindelaras. Cindelaras tumbuh cerdas dan bersahabat dengan binatang. Suatu hari, seekor elang menjatuhkan sebutir telur di dekatnya.",
            PagePic.ROOSTER to "Cindelaras merawat telur itu sampai menetas menjadi anak ayam jantan. Ayam itu tumbuh gagah dan kuat. Ajaibnya, ia bisa berkokok, \"Kukuruyuk! Tuanku Cindelaras, rumahnya di hutan, ayahnya Raden Putra!\"",
            PagePic.PATH to "Cindelaras ingin tahu arti kokok ayamnya. Ibunya lalu menceritakan semuanya. Cindelaras memutuskan pergi ke istana bersama ayam jagonya. Perjalanannya jauh, berhari-hari lamanya.",
            PagePic.ROOSTERS to "Di istana, Raden Putra suka mengadu ayam. Cindelaras menantang ayam jago sang raja. Ternyata ayam Cindelaras menang dengan mudah! Orang-orang bersorak melihatnya.",
            PagePic.KING to "Lalu ayam itu berkokok lagi, \"Tuanku Cindelaras, ayahnya Raden Putra!\" Raja terkejut dan mendengarkan cerita Cindelaras. Raja sadar ia telah ditipu oleh selirnya.",
            PagePic.HUG to "Selir dan tabib yang licik dihukum. Permaisuri dijemput kembali ke istana dengan penuh hormat. Cindelaras menjadi putra mahkota, dan keluarga itu berkumpul lagi dengan bahagia.",
        )
        Book.KANCIL_BUAYA -> listOf(
            PagePic.FRUIT_TREE to "Si Kancil adalah hewan kecil yang terkenal cerdik. Suatu hari ia lapar sekali. Di seberang sungai, ia melihat pohon-pohon yang penuh buah ranum. Perutnya berbunyi, kruuuk!",
            PagePic.CROCS to "Sayangnya, sungai itu lebar dan airnya deras. Di dalamnya juga banyak buaya yang sedang lapar. Kancil berpikir keras, bagaimana caranya menyeberang?",
            PagePic.RIVER to "Kancil mendapat ide. Ia berteriak, \"Hai para buaya! Raja hutan mengadakan pesta dan ingin membagikan daging untuk kalian!\" Buaya-buaya pun bermunculan dari dalam air.",
            PagePic.CROCS to "\"Tapi Raja perlu tahu berapa jumlah kalian,\" lanjut Kancil. \"Berbarislah dari sini sampai ke seberang, biar kuhitung.\" Buaya-buaya segera berbaris rapi seperti jembatan.",
            PagePic.KANCIL_HOP to "Kancil melompat dari punggung buaya satu ke buaya berikutnya. \"Satu, dua, tiga, empat...\" hitungnya sambil terus melompat. Akhirnya ia sampai di seberang sungai.",
            PagePic.RIVER to "\"Terima kasih, buaya! Sebenarnya tidak ada pesta, aku cuma mau menyeberang,\" seru Kancil sambil tertawa. Para buaya kesal sekali karena tertipu. Mereka menggertakkan gigi, tapi Kancil sudah aman di darat.",
            PagePic.FRUIT_TREE to "Kancil makan buah-buahan sampai kenyang. Tapi sejak hari itu, para buaya tidak mau percaya lagi pada Kancil. Akal cerdik itu bagus, tapi jangan dipakai untuk menipu, ya.",
        )
        Book.KANCIL_TIMUN -> listOf(
            PagePic.CUCUMBER_FIELD to "Pak Tani punya kebun timun yang hijau dan segar. Setiap pagi ia kaget, karena banyak timunnya hilang. Ada jejak kaki kecil di tanah. Ternyata pencurinya adalah Si Kancil!",
            PagePic.SCARECROW to "Pak Tani pun membuat orang-orangan sawah dari jerami. Ia mengoleskan getah nangka yang lengket ke seluruh tubuhnya. Lalu boneka itu dipasang di tengah kebun. Dari jauh, boneka itu mirip sekali dengan Pak Tani.",
            PagePic.NIGHT to "Malamnya, Kancil datang lagi. Ia melihat sosok di tengah kebun dan mengira itu Pak Tani. \"Maaf, Pak, aku cuma minta sedikit,\" katanya. Tapi boneka itu diam saja.",
            PagePic.SCARECROW to "Kancil kesal dan menendang boneka itu. Kakinya langsung menempel! Ia mencoba menendang dengan kaki lain, dan kaki itu juga menempel. \"Lepaskan aku!\" teriaknya. Kancil terjebak.",
            PagePic.CAGE to "Pagi harinya, Pak Tani menangkap Kancil dan mengurungnya di kandang. \"Besok kau akan kuberi pelajaran,\" katanya. Kancil mulai cemas dan berpikir mencari jalan keluar.",
            PagePic.DOG to "Malam itu, Anjing penjaga lewat. Kancil berkata, \"Aku akan diundang pesta oleh Pak Tani, lho!\" Anjing iri dan mau bertukar tempat. Ia membuka kandang, lalu masuk menggantikan Kancil.",
            PagePic.FOREST to "Kancil lari ke hutan secepat kilat. Pagi harinya Pak Tani heran melihat anjingnya di kandang. Sejak itu Kancil kapok dan tidak mau mencuri lagi. Mengambil milik orang lain itu tidak baik.",
        )
        Book.KURA_MONYET -> listOf(
            PagePic.RIVER to "Monyet dan Kura-kura bersahabat. Suatu hari mereka menemukan sebatang pohon pisang hanyut di sungai. \"Ayo kita bagi dua!\" kata Monyet. Kura-kura setuju dengan gembira.",
            PagePic.SPROUT to "Monyet yang licik mengambil bagian atas yang penuh daun hijau. Kura-kura mendapat bagian bawah yang ada akarnya. Mereka pun menanam bagiannya masing-masing. Monyet bersiul karena merasa menang.",
            PagePic.BANANA to "Beberapa hari kemudian, tanaman Monyet layu dan mati. Tapi pohon pisang Kura-kura tumbuh subur dan berbuah lebat. Pisangnya kuning dan harum. Kura-kura senang sekali melihatnya.",
            PagePic.TURTLE to "Kura-kura ingin makan pisangnya, tapi ia tidak bisa memanjat. \"Monyet, tolong petikkan pisangku. Nanti kita bagi,\" pintanya. Monyet setuju dan cepat-cepat naik.",
            PagePic.BANANA_MONKEY to "Di atas, Monyet memakan pisang itu sendirian. Kulitnya ia lempar ke bawah. \"Mana bagianku?\" tanya Kura-kura. \"Ini pisangku sekarang!\" jawab Monyet sambil tertawa.",
            PagePic.BANANA to "Kura-kura sedih, tapi ia punya ide. Ia menaruh ranting-ranting berduri di sekeliling batang pisang. Saat Monyet turun dengan perut kekenyangan, ia terkena duri. \"Aduh! Aduh!\" teriaknya.",
            PagePic.HEART to "Monyet sadar bahwa ia telah serakah. Ia meminta maaf kepada Kura-kura dan berjanji akan berbagi. Sejak itu mereka memetik pisang bersama dan membaginya dengan adil.",
        )
        Book.GAJAH_SEMUT -> listOf(
            PagePic.ELEPHANT to "Di sebuah hutan, hiduplah seekor gajah yang besar dan sombong. Ia suka mengejek hewan-hewan kecil. \"Kalian kecil dan lemah, tidak berguna!\" katanya.",
            PagePic.ANTS to "Suatu hari, Gajah menginjak sarang semut tanpa peduli. Rumah para semut pun rusak. Ratu Semut meminta Gajah lebih berhati-hati, tapi Gajah hanya tertawa. Banyak semut kehilangan tempat tinggal.",
            PagePic.ANTS to "Para semut bekerja sama membangun sarang baru. Mereka mengangkut tanah dan daun, sedikit demi sedikit. Ada yang membawa daun, ada yang menggali terowongan. Walau kecil, mereka tidak pernah menyerah.",
            PagePic.MUD to "Beberapa hari kemudian, Gajah terperosok ke dalam lubang lumpur yang dalam. Ia mencoba keluar, tapi kakinya terus tenggelam. \"Tolong! Tolong!\" teriaknya.",
            PagePic.FOREST to "Hewan-hewan lain bingung tidak tahu caranya menolong. Lalu para semut datang berbaris panjang. Mereka memanggil burung dan monyet, lalu bersama-sama menjatuhkan ranting ke dalam lubang.",
            PagePic.ELEPHANT to "Perlahan, ranting-ranting itu menjadi pijakan yang kuat. Gajah menginjaknya dan akhirnya bisa keluar dari lumpur. Badannya penuh lumpur, tapi ia selamat. Ia lega sekali.",
            PagePic.HEART to "Gajah menunduk malu. \"Terima kasih, Semut. Maafkan aku yang sombong,\" katanya. Sejak itu Gajah berteman dengan semua hewan. Tidak ada yang terlalu kecil untuk menolong.",
        )
        Book.TELUR_TERDAMPAR -> listOf(
            PagePic.EGG_BEACH to "Suatu pagi di Pulau Cangkang, ombak membawa sebuah telur bulat ke tepi pantai. Telur itu berwarna krem dengan bintik-bintik kecil. Seekor kepiting bernama Kepi menemukannya di antara kerang.",
            PagePic.SEA to "\"Telur siapa ini?\" tanya Kepi. Ia bertanya pada burung camar, pada penyu, dan pada ikan di pinggir laut. Tidak ada yang tahu. Semua hanya menggeleng.",
            PagePic.PALM_EGG to "Kepi tidak tega meninggalkan telur itu sendirian. Ia menggulingkannya pelan-pelan ke bawah pohon kelapa agar tidak kepanasan. Malamnya, ia menyelimutinya dengan daun pisang.",
            PagePic.NIGHT to "Hari demi hari, Kepi menjaga telur itu. Ia bernyanyi dan bercerita tentang indahnya pulau. Kadang telur itu bergoyang sedikit, seperti sedang mendengarkan. Bintang-bintang ikut berkelip di langit.",
            PagePic.EGG_CRACK to "Suatu malam, terdengar bunyi \"krek... krek...\" Cangkang telur itu retak! Angin malam seolah berhenti bertiup. Kepi menahan napas sambil menunggu.",
            PagePic.HATCHLING to "Dari dalam telur, muncul makhluk kecil yang mungil dan lucu. Ia mengedip-ngedipkan mata, lalu memeluk capit Kepi. \"Kamu keluargaku,\" katanya pelan.",
            PagePic.BEACH to "Sejak hari itu, mereka berdua menjadi sahabat. Mereka bermain pasir dan berlari mengejar ombak. Setiap telur yang datang ke Pulau Cangkang punya cerita sendiri. Mungkin, telurmu juga begitu!",
        )
        Book.NAGA_EMAS -> listOf(
            PagePic.DRAGON to "Di puncak Gunung Kabut, Pulau Cangkang, tinggal seekor naga kecil berwarna emas bernama Kilau. Sisiknya bersinar seperti matahari pagi. Tapi Kilau kesepian, karena hewan lain takut padanya.",
            PagePic.MOUNTAIN to "\"Mereka pikir naga itu galak,\" keluh Kilau. Suatu hari ia memutuskan turun gunung untuk mencari teman. Ia membawa sekantong buah beri sebagai hadiah.",
            PagePic.RABBIT to "Di hutan, ia bertemu kelinci yang ketakutan dan bersembunyi. Kilau duduk diam dan menaruh buah beri di tanah. Pelan-pelan, kelinci itu keluar dan mencicipinya. \"Manis!\" katanya.",
            PagePic.RAIN to "Tiba-tiba langit gelap, dan badai datang. Api unggun di desa kaki gunung padam semua. Penduduk kedinginan dan bingung dalam gelap.",
            PagePic.FIRE to "Kilau terbang ke desa itu. Sisik emasnya bersinar terang menerangi jalan. Dengan napas hangatnya, ia menyalakan api unggun satu per satu.",
            PagePic.VILLAGE to "Penduduk desa bersorak gembira. \"Terima kasih, Naga Emas!\" seru mereka. Kelinci kecil pun bercerita bahwa Kilau adalah naga yang baik hati.",
            PagePic.FIRE to "Sejak itu Kilau punya banyak sekali teman. Setiap malam ia ikut duduk di dekat api unggun dan mendengarkan cerita. Jangan menilai seseorang hanya dari penampilannya, ya.",
        )
        Book.LEMBAH_BANTAL -> listOf(
            PagePic.VALLEY to "Di Lembah Bantal, rumputnya selembut kapas dan awannya rendah sekali. Di sana tinggal seekor kelinci pos bernama Pipo. Tugasnya mengantar surat ke seluruh Pulau Cangkang.",
            PagePic.LETTER to "Suatu hari, Pipo menemukan surat tanpa nama pengirim. Di amplopnya hanya tertulis, \"Untuk teman yang sedang sedih.\" Pipo bingung, harus diantar ke mana?",
            PagePic.VILLAGE to "Pipo mendatangi rumah demi rumah. \"Apakah ada yang sedang sedih?\" tanyanya. Semua menjawab tidak, sampai ia tiba di rumah Bebek Tua di tepi danau.",
            PagePic.DUCK to "Bebek Tua duduk sendirian di beranda. Anak-anaknya sudah pindah jauh, dan ia jarang dikunjungi. Ia menatap danau sambil menghela napas. Pipo memberikan surat itu dengan hati-hati.",
            PagePic.LETTER to "Isi suratnya sederhana: \"Kamu tidak sendirian. Ada yang selalu mengingatmu.\" Bebek Tua tersenyum, matanya berkaca-kaca. Ia memeluk surat itu erat-erat.",
            PagePic.TEA to "Sejak itu, Pipo sering mampir untuk minum teh bersama Bebek Tua. Teman-teman lain juga mulai berkunjung. Beranda yang dulu sepi kini ramai dengan tawa.",
            PagePic.VALLEY to "Siapa pengirim surat itu? Tidak ada yang tahu. Mungkin angin Lembah Bantal yang baik hati. Kirimlah surat untuk temanmu, siapa tahu itu membuatnya bahagia!",
        )
        Book.GUA_KRISTAL, Book.PASAR_MALAM, Book.PERAHU_KERTAS -> emptyList()
        Book.RESEP_NENEK -> listOf(
            PagePic.SOUP to "Nenek Kepiting terkenal dengan sup rumput lautnya, yang paling enak di Pulau Cangkang. Setiap hari pembeli antre panjang di warungnya. Semua orang penasaran, apa rahasia resepnya?",
            PagePic.CRAB to "Cucunya, Kiki, juga penasaran. \"Nek, ajari aku masak sup itu, dong!\" pintanya. Nenek tersenyum, \"Boleh, tapi kamu harus menemukan bahan rahasianya sendiri.\"",
            PagePic.MARKET to "Kiki ikut nenek ke pasar. Pasar pagi itu ramai dan berbau laut. Nenek memilih rumput laut yang paling segar, tomat merah, dan sedikit garam laut. \"Itu saja?\" tanya Kiki heran.",
            PagePic.SOUP to "Di rumah, Kiki mencoba memasak sendiri. Ia terburu-buru karena ingin cepat main. Sup buatannya terlalu asin dan rumput lautnya masih keras. Kiki cemberut sambil menjulurkan lidah.",
            PagePic.CRAB to "Kiki hampir menangis. Nenek duduk di sampingnya dan berkata, \"Coba lagi pelan-pelan. Cicipi sambil masak, dan pikirkan siapa yang akan memakannya.\"",
            PagePic.SOUP to "Kiki memasak lagi dengan sabar. Ia mengaduk perlahan sambil membayangkan teman-temannya tersenyum. Kali ini, supnya harum dan rasanya pas!",
            PagePic.HEART to "\"Sekarang kamu tahu bahan rahasianya,\" kata Nenek. \"Kesabaran dan kasih sayang.\" Kiki tertawa senang. Coba masak sesuatu untuk petmu dengan sepenuh hati, ya!",
        )
    }

    fun quiz(b: Book): List<Quiz> = when (b) {
        Book.MALIN_KUNDANG -> listOf(
            q("Ke mana Malin pergi?", "Bertani di gunung", "Berlayar ke negeri seberang", "Sekolah di kota", answer = 1),
            q("Apa yang Malin lakukan saat bertemu ibunya lagi?", "Memeluk ibunya", "Memberi hadiah", "Pura-pura tidak kenal", answer = 2),
            q("Apa pesan cerita ini?", "Hormati orang tua", "Jangan naik kapal", "Rajin menabung", answer = 0),
        )
        Book.TIMUN_MAS -> listOf(
            q("Timun Mas lahir dari apa?", "Telur emas", "Buah timun emas", "Bunga melati", answer = 1),
            q("Bungkusan terakhir yang dilempar Timun Mas adalah...", "Garam", "Jarum", "Terasi", answer = 2),
            q("Garam yang dilempar berubah menjadi...", "Lautan luas", "Hutan bambu", "Gunung batu", answer = 0),
        )
        Book.BAWANG_MERAH -> listOf(
            q("Apa yang hanyut di sungai?", "Sepatu", "Kain ibu tiri", "Keranjang ikan", answer = 1),
            q("Labu mana yang dipilih Bawang Putih?", "Paling kecil", "Paling besar", "Yang berwarna merah", answer = 0),
            q("Apa isi labu Bawang Merah?", "Emas", "Kue", "Binatang menakutkan", answer = 2),
        )
        Book.SANGKURIANG -> listOf(
            q("Siapa nama anjing setia di cerita ini?", "Tumang", "Belang", "Kancil", answer = 0),
            q("Apa syarat dari Dayang Sumbi?", "Mencari emas", "Danau dan perahu dalam semalam", "Menangkap rusa", answer = 1),
            q("Gunung apa yang terbentuk?", "Gunung Bromo", "Gunung Rinjani", "Gunung Tangkuban Perahu", answer = 2),
        )
        Book.DANAU_TOBA -> listOf(
            q("Istri Toba berasal dari...", "Seekor burung", "Seekor ikan", "Sebatang pohon", answer = 1),
            q("Janji apa yang dilanggar Toba?", "Tidak boleh memancing", "Tidak boleh ke ladang", "Merahasiakan asal istrinya", answer = 2),
            q("Pulau apa yang ada di tengah Danau Toba?", "Pulau Samosir", "Pulau Bali", "Pulau Komodo", answer = 0),
        )
        Book.KEONG_MAS -> listOf(
            q("Candra Kirana dikutuk menjadi apa?", "Katak hijau", "Keong emas", "Kupu-kupu", answer = 1),
            q("Siapa yang menemukan keong emas?", "Nenek miskin", "Raja Daha", "Penyihir", answer = 0),
            q("Apa yang aneh di rumah nenek?", "Rumahnya kebanjiran", "Rumahnya hilang", "Rumah bersih dan ada makanan", answer = 2),
        )
        Book.RORO_JONGGRANG -> listOf(
            q("Berapa candi yang diminta Roro Jonggrang?", "Seratus", "Seribu", "Sepuluh", answer = 1),
            q("Bagaimana Roro Jonggrang menggagalkan Bandung?", "Membuat seolah pagi tiba", "Menyembunyikan batu", "Memanggil hujan", answer = 0),
            q("Arcanya ada di candi mana?", "Borobudur", "Mendut", "Prambanan", answer = 2),
        )
        Book.BATU_MENANGIS -> listOf(
            q("Bagaimana sifat Darmi?", "Rajin dan ramah", "Malas dan sombong", "Pemalu dan baik", answer = 1),
            q("Darmi menyebut ibunya sebagai...", "Pembantu", "Nenek", "Bibi", answer = 0),
            q("Darmi berubah menjadi...", "Pohon", "Burung", "Batu yang menangis", answer = 2),
        )
        Book.BANYUWANGI -> listOf(
            q("Siapa yang menyebarkan cerita bohong?", "Sri Tanjung", "Sang raja", "Seorang nelayan", answer = 1),
            q("Air sungai berubah menjadi...", "Jernih dan harum", "Merah dan panas", "Beku seperti es", answer = 0),
            q("Apa arti \"banyu wangi\"?", "Sungai panjang", "Hutan lebat", "Air yang harum", answer = 2),
        )
        Book.MANDALIKA -> listOf(
            q("Putri Mandalika berasal dari pulau...", "Lombok", "Sumatera", "Papua", answer = 0),
            q("Kenapa Mandalika sedih?", "Ia sakit", "Para pangeran mau berperang", "Istananya rusak", answer = 1),
            q("Apa nama tradisi menangkap nyale?", "Karapan Sapi", "Pasola", "Bau Nyale", answer = 2),
        )
        Book.LUTUNG_KASARUNG -> listOf(
            q("Lutung Kasarung sebenarnya adalah...", "Seorang raja", "Jelmaan dewa", "Penyihir jahat", answer = 1),
            q("Kulit Purbasari sembuh setelah...", "Mandi di telaga", "Minum jamu", "Tidur panjang", answer = 0),
            q("Apa yang Purbasari lakukan pada kakaknya?", "Marah", "Mengusir", "Memaafkan", answer = 2),
        )
        Book.CINDELARAS -> listOf(
            q("Siapa yang menjatuhkan telur ayam?", "Seekor elang", "Seekor kancil", "Sang raja", answer = 0),
            q("Apa yang istimewa dari ayam Cindelaras?", "Bisa terbang tinggi", "Bisa berkokok kata-kata", "Bulunya emas", answer = 1),
            q("Siapa ayah Cindelaras?", "Tabib istana", "Seorang petani", "Raden Putra", answer = 2),
        )
        Book.KANCIL_BUAYA -> listOf(
            q("Kenapa Kancil ingin menyeberang?", "Mencari buah", "Mencari teman", "Mau berenang", answer = 0),
            q("Apa alasan Kancil menyuruh buaya berbaris?", "Mau lomba lari", "Mau dihitung untuk pesta", "Mau difoto", answer = 1),
            q("Bagaimana perasaan buaya di akhir cerita?", "Senang", "Mengantuk", "Kesal karena tertipu", answer = 2),
        )
        Book.KANCIL_TIMUN -> listOf(
            q("Apa yang dicuri Kancil?", "Jagung", "Timun", "Pisang", answer = 1),
            q("Boneka jerami dioles apa?", "Getah nangka", "Madu", "Lumpur", answer = 0),
            q("Siapa yang menggantikan Kancil di kandang?", "Kambing", "Ayam", "Anjing", answer = 2),
        )
        Book.KURA_MONYET -> listOf(
            q("Bagian pisang mana yang diambil Monyet?", "Bagian atas berdaun", "Bagian bawah berakar", "Buahnya saja", answer = 0),
            q("Kenapa Kura-kura minta tolong Monyet?", "Ia sedang sakit", "Ia tidak bisa memanjat", "Ia takut gelap", answer = 1),
            q("Apa pelajaran dari cerita ini?", "Rajin memanjat", "Tidur cepat", "Jangan serakah, berbagilah", answer = 2),
        )
        Book.GAJAH_SEMUT -> listOf(
            q("Bagaimana sifat Gajah di awal cerita?", "Sombong", "Pemalu", "Penakut", answer = 0),
            q("Gajah terjebak di mana?", "Pohon tinggi", "Lubang lumpur", "Gua gelap", answer = 1),
            q("Siapa yang mengajak hewan lain menolong Gajah?", "Harimau", "Buaya", "Para semut", answer = 2),
        )
        Book.TELUR_TERDAMPAR -> listOf(
            q("Siapa yang menemukan telur?", "Burung camar", "Kepi si kepiting", "Penyu tua", answer = 1),
            q("Kepi menyelimuti telur dengan...", "Daun pisang", "Kain sarung", "Pasir hangat", answer = 0),
            q("Bunyi apa saat telur menetas?", "Dug dug", "Cip cip", "Krek krek", answer = 2),
        )
        Book.NAGA_EMAS -> listOf(
            q("Siapa nama naga emas?", "Sinar", "Kilau", "Bara", answer = 1),
            q("Kenapa Kilau kesepian?", "Hewan lain takut padanya", "Ia tinggal di laut", "Ia tidak bisa terbang", answer = 0),
            q("Apa yang Kilau lakukan saat badai?", "Bersembunyi di gua", "Tidur nyenyak", "Menyalakan api unggun desa", answer = 2),
        )
        Book.LEMBAH_BANTAL -> listOf(
            q("Apa pekerjaan Pipo?", "Tukang roti", "Pengantar surat", "Petani", answer = 1),
            q("Surat itu untuk siapa?", "Teman yang sedang sedih", "Raja pulau", "Kepala desa", answer = 0),
            q("Siapa yang menerima surat?", "Kucing Hitam", "Burung Hantu", "Bebek Tua", answer = 2),
        )
        Book.GUA_KRISTAL, Book.PASAR_MALAM, Book.PERAHU_KERTAS -> emptyList()
        Book.RESEP_NENEK -> listOf(
            q("Apa masakan terkenal Nenek Kepiting?", "Nasi goreng", "Sup rumput laut", "Kue pukis", answer = 1),
            q("Kenapa sup pertama Kiki gagal?", "Ia terburu-buru", "Kompornya rusak", "Bahannya habis", answer = 0),
            q("Apa bahan rahasianya?", "Gula aren", "Merica hitam", "Kesabaran dan kasih sayang", answer = 2),
        )
    }
}
