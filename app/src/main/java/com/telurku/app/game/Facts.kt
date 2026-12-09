package com.telurku.app.game

/**
 * Where a dish comes from. Indonesian ones have a spot on the Peta Nusantara ([x], [y] in map units,
 * see ui/RecipeBook.kt); foreign ones are only listed. [area] groups neighbours (Madura is in Jawa
 * Timur), so a quiz never offers two answers that could both be right. Not saved; can change freely.
 */
enum class Region(val label: String, val area: String, val x: Float = 0f, val y: Float = 0f, val foreign: Boolean = false) {
    ACEH("Aceh", "Sumatra", 2.4f, 2.2f),
    SUMBAR("Sumatra Barat", "Sumatra", 8.5f, 9.8f),
    PALEMBANG("Palembang", "Sumatra", 12.5f, 12.2f),
    BANGKA("Bangka Belitung", "Sumatra", 16.2f, 11f),
    JAKARTA("Jakarta", "Jawa", 16f, 16.9f),
    JABAR("Jawa Barat", "Jawa", 17.8f, 17.8f),
    JATENG("Jawa Tengah", "Jawa", 19.8f, 17.3f),
    YOGYA("Yogyakarta", "Jawa", 21.2f, 18.5f),
    JATIM("Jawa Timur", "Jawa", 23f, 18.4f),
    MADURA("Madura", "Jawa", 24.9f, 16.8f),
    MAKASSAR("Makassar", "Sulawesi", 33.3f, 15f),
    BALI("Bali", "Bali", 27.4f, 19.3f),
    NTT("Nusa Tenggara Timur", "Nusa Tenggara", 35.8f, 20.3f),
    KALSEL("Kalimantan Selatan", "Kalimantan", 25f, 13f),
    MANADO("Manado", "Sulawesi Utara", 39.2f, 6.6f),
    PAPUA("Maluku dan Papua", "Papua", 55f, 13.5f),

    ITALIA("Italia", "Italia", foreign = true),
    JEPANG("Jepang", "Jepang", foreign = true),
    TIONGKOK("Tiongkok", "Tiongkok", foreign = true),
    INGGRIS("Inggris", "Inggris", foreign = true),
    BELANDA("Belanda", "Belanda", foreign = true),
    AMERIKA("Amerika Serikat", "Amerika", foreign = true),
}

/** One short, true fun fact for each dish, shown in the menu book and after the dish photo. */
object Facts {
    fun of(f: Food): String = when (f) {
        Food.NASI -> "Padi sudah ditanam di Nusantara sejak ribuan tahun lalu. Nasi jadi makanan pokok kebanyakan orang Indonesia."
        Food.ROTI -> "Roti termasuk makanan tertua buatan manusia. Orang Mesir kuno sudah memanggang roti."
        Food.BUMBU -> "Bumbu halus biasa diulek di cobek batu. Nusantara terkenal sebagai negeri rempah sejak dulu."
        Food.SANTAN -> "Santan dibuat dari parutan daging kelapa yang diperas dengan air."
        Food.KALDU -> "Kaldu dibuat dengan merebus daging atau tulang lama-lama, supaya rasa gurihnya keluar."
        Food.SUP_WORTEL -> "Dulu wortel banyak yang berwarna ungu dan kuning. Wortel oranye mulai populer dari Belanda sekitar abad ke-17."
        Food.JAGUNG_BAKAR -> "Jagung berasal dari Meksiko. Satu tongkol jagung bisa punya ratusan biji!"
        Food.PERKEDEL -> "Nama perkedel berasal dari kata Belanda frikadel, sejenis bola daging cincang."
        Food.PUDING -> "Dulu puding di Eropa justru makanan asin. Puding manis yang lembut baru populer belakangan."
        Food.SALAD -> "Kata salad berasal dari bahasa Latin sal, artinya garam. Orang Romawi makan sayur mentah dengan garam."
        Food.NASI_GORENG -> "Nasi goreng diduga mendapat pengaruh dari masakan Tiongkok, lalu jadi khas Indonesia berkat kecap manis."
        Food.TELUR_DADAR -> "Telur dadar ada di banyak negara. Di Prancis namanya omelette."
        Food.KUE_COKELAT -> "Cokelat dibuat dari biji kakao. Suku Maya dan Aztec dulu meminumnya sebagai minuman pahit."
        Food.PANCAKE -> "Pancake termasuk kue tertua di dunia. Orang Yunani kuno sudah membuat kue dadar dari tepung."
        Food.MIE_GORENG -> "Mie berasal dari Tiongkok. Mie tertua yang pernah ditemukan berumur sekitar 4.000 tahun!"
        Food.SUP_TOMAT -> "Tomat berasal dari Amerika. Dulu sebagian orang Eropa mengira tomat itu beracun."
        Food.KENTANG_KEJU -> "Kentang berasal dari Pegunungan Andes di Amerika Selatan dan sudah ditanam sejak ribuan tahun lalu."
        Food.PIZZA -> "Pizza modern berasal dari Napoli, Italia. Pizza Margherita berwarna merah, putih, hijau seperti bendera Italia."
        Food.SUSU_COKELAT -> "Minuman cokelat dengan susu mulai populer di Eropa lebih dari 300 tahun lalu."
        Food.JUS_STROBERI -> "Bintik kecil di kulit stroberi sebenarnya buah mungil berisi biji. Satu stroberi punya sekitar 200 bintik!"
        Food.BUBUR_JAGUNG -> "Di Manado ada bubur tinutuan, berisi jagung, labu, dan sayuran hijau."
        Food.SAYUR_BAYAM -> "Bayam mengandung zat besi dan vitamin yang baik untuk tubuh."
        Food.TERONG_BALADO -> "Balado adalah sambal cabai khas Minangkabau, Sumatra Barat."
        Food.CAPCAY -> "Capcay berasal dari bahasa Hokkian cap cai, artinya sepuluh sayur."
        Food.ACAR_TIMUN -> "Acar membuat sayur lebih awet karena direndam cuka. Acar sering menemani nasi goreng dan sate."
        Food.CHIKURO -> "Chikuro singkatan dari chicken crispy roll: ayam gulung berbalut tepung roti yang renyah, bergaya jajanan Jepang."
        Food.ES_PISANG_IJO -> "Es pisang ijo khas Makassar, Sulawesi Selatan. Pisangnya dibalut adonan hijau dari daun pandan atau suji."
        Food.DIMSUM -> "Dim sum berasal dari Kanton, Tiongkok, dan biasa dinikmati bersama teh."
        Food.MARTABAK -> "Martabak manis juga disebut terang bulan. Konon asalnya dari Bangka, di sana disebut hok lo pan."
        Food.TAKOYAKI -> "Takoyaki berasal dari Osaka, Jepang. Tako artinya gurita, isi aslinya."
        Food.MOCHI -> "Mochi dibuat dari beras ketan yang ditumbuk. Di Jepang, mochi biasa dimakan saat Tahun Baru."
        Food.KOLAK_LABU -> "Kolak sering jadi menu buka puasa saat Ramadan. Isinya bisa pisang, ubi, atau labu."
        Food.GADO_GADO -> "Gado-gado terkenal dari Betawi, Jakarta. Namanya berarti campur-campur."
        Food.SANDWICH -> "Sandwich dinamai dari Earl of Sandwich di Inggris, yang konon makan roti isi sambil bermain kartu."
        Food.BURGER -> "Nama burger berasal dari kota Hamburg di Jerman. Burger modern populer dari Amerika Serikat."
        Food.ROTI_BAKAR -> "Roti bakar membuat roti yang mulai keras jadi renyah dan enak lagi."
        Food.TUMIS_KANGKUNG -> "Kangkung bisa tumbuh di air. Batangnya berongga, jadi bisa mengapung."
        Food.TEMPE_GORENG -> "Tempe asli Indonesia dari Jawa. Kedelainya disatukan oleh jamur baik bernama Rhizopus."
        Food.TAHU_ISI -> "Tahu berasal dari Tiongkok. Di tanah Sunda, tahu isi tauge disebut gehu."
        Food.RENDANG -> "Rendang dari Minangkabau dimasak berjam-jam sampai kering, jadi bisa awet berhari-hari."
        Food.SOTO_AYAM -> "Hampir tiap daerah punya soto sendiri: Soto Lamongan, Soto Betawi, Soto Kudus, dan banyak lagi."
        Food.SATE_AYAM -> "Sate diduga terinspirasi kebab dari pedagang India dan Arab. Sate ayam Madura terkenal di mana-mana."
        Food.NASI_UDUK -> "Nasi uduk khas Betawi. Nasinya dimasak dengan santan dan serai sehingga harum."
        Food.TUMPENG -> "Tumpeng dari tradisi Jawa berbentuk kerucut seperti gunung. Biasa disajikan saat syukuran."
        Food.PECEL -> "Pecel terkenal dari Madiun, Jawa Timur. Sayurannya disiram sambal kacang."
        Food.KLEPON -> "Klepon, kue tradisional Jawa, berisi gula merah cair yang meletus di mulut saat digigit!"
        Food.SERABI -> "Serabi dimasak di wajan kecil dari tanah liat. Ada serabi Bandung dan serabi Solo."
        Food.ES_CENDOL -> "Warna hijau cendol berasal dari daun suji atau pandan. Orang Sunda menyebutnya cendol, orang Jawa menyebutnya dawet."
        Food.WEDANG_JAHE -> "Wedang artinya minuman hangat dalam bahasa Jawa. Jahe membuat badan terasa hangat."
        Food.BAKSO -> "Kata bakso diduga dari bahasa Hokkian bak-so, artinya daging cincang."
        Food.SAYUR_LODEH -> "Sayur lodeh adalah masakan Jawa yang memakai banyak sayur dan santan."
        Food.OPOR_AYAM -> "Opor ayam adalah masakan Jawa yang biasa dimakan bersama ketupat saat Lebaran."
        Food.PEMPEK -> "Pempek berasal dari Palembang, dibuat dari ikan dan sagu, dimakan dengan kuah cuko."
        Food.MIE_ACEH -> "Mie Aceh memakai mie kuning tebal dan bumbu kari yang kaya rempah. Konon rempahnya dipengaruhi pedagang India dan Arab."
        Food.GUDEG -> "Gudeg khas Yogyakarta dibuat dari nangka muda yang dimasak berjam-jam dengan santan dan gula merah. Warna cokelatnya dari daun jati."
        Food.AYAM_BETUTU -> "Ayam betutu khas Bali dimasak lama dengan base genep, bumbu Bali yang berisi banyak rempah."
        Food.SOTO_BANJAR -> "Soto Banjar dari Kalimantan Selatan kuahnya harum kayu manis dan cengkih, biasa dimakan dengan ketupat dan perkedel."
        Food.TINUTUAN -> "Tinutuan atau bubur Manado berisi beras, jagung, labu, dan sayuran hijau. Sehat dan mengenyangkan!"
        Food.PAPEDA -> "Papeda adalah bubur sagu khas Maluku dan Papua. Teksturnya lengket seperti lem, dimakan dengan ikan kuah kuning."
        Food.SEI -> "Se'i adalah daging asap khas Nusa Tenggara Timur. Konon dalam bahasa Rote artinya daging yang disayat tipis."
        Food.SAGU -> "Sagu diambil dari batang pohon sagu. Di Maluku dan Papua, sagu jadi makanan pokok seperti nasi."
        Food.GULA_MERAH -> "Gula merah dibuat dari nira, air manis dari bunga pohon kelapa atau aren."
        Food.TEPUNG_KETAN -> "Tepung ketan dibuat dari beras ketan yang digiling. Hasil masakannya jadi kenyal."
        Food.NANGKA -> "Nangka muda dimasak jadi sayur. Kalau sudah matang, buahnya manis dan harum."
        Food.GOSONG -> "Masakan gosong terjadi kalau bahannya tidak cocok. Coba campuran lain!"
        else -> "${f.label} buatanmu sendiri. Enak dan bergizi!"
    }

    /**
     * Clues for the "Teka-teki Rasa" riddle wish, from vague to clear (taste, colour, region, one
     * ingredient). The answer itself is added by the game as the last clue. Empty = never a riddle.
     */
    fun clues(f: Food): List<String> = when (f) {
        Food.RENDANG -> listOf("Rasanya gurih dan pedas.", "Warnanya cokelat tua.", "Asalnya dari Sumatra Barat.", "Pakai daging sapi.")
        Food.SOTO_AYAM -> listOf("Makanan berkuah hangat.", "Kuahnya kuning.", "Hampir tiap daerah punya versinya.", "Pakai kaldu ayam dan kunyit.")
        Food.SATE_AYAM -> listOf("Rasanya manis dan gurih.", "Potongan kecil ditusuk lidi.", "Dibakar di atas arang.", "Pakai saus kacang dan kecap.")
        Food.NASI_UDUK -> listOf("Rasanya gurih dan harum.", "Warnanya putih.", "Khas Betawi, Jakarta.", "Nasinya dimasak dengan santan.")
        Food.TUMPENG -> listOf("Rasanya gurih.", "Bentuknya kerucut seperti gunung.", "Disajikan saat syukuran.", "Nasinya kuning karena kunyit.")
        Food.PECEL -> listOf("Rasanya pedas dan manis.", "Isinya sayur hijau.", "Terkenal dari Madiun.", "Pakai bayam, kangkung, dan saus kacang.")
        Food.KLEPON -> listOf("Rasanya manis dan kenyal.", "Bulat kecil, warnanya hijau.", "Isinya gula merah cair.", "Ditaburi parutan kelapa.")
        Food.SERABI -> listOf("Rasanya manis dan gurih.", "Bentuknya bulat pipih.", "Ada versi Bandung dan Solo.", "Adonannya pakai santan.")
        Food.ES_CENDOL -> listOf("Rasanya manis dan segar.", "Ada butiran hijau kenyal.", "Di Jawa disebut juga dawet.", "Pakai santan dan gula merah.")
        Food.WEDANG_JAHE -> listOf("Ini minuman hangat.", "Rasanya agak pedas.", "Enak diminum saat malam dingin.", "Pakai serai dan gula merah.")
        Food.BAKSO -> listOf("Rasanya gurih, kuahnya hangat.", "Bentuknya bulat-bulat.", "Sering dijual pedagang keliling.", "Pakai daging sapi dan kaldu.")
        Food.SAYUR_LODEH -> listOf("Rasanya gurih, berkuah.", "Kuahnya putih kekuningan.", "Masakan khas Jawa.", "Pakai labu, terong, dan buncis.")
        Food.OPOR_AYAM -> listOf("Rasanya gurih dan lembut.", "Kuahnya kental, warnanya krem.", "Teman ketupat saat Lebaran.", "Pakai ayam dan santan.")
        Food.MIE_ACEH -> listOf("Rasanya pedas dan kaya rempah.", "Mienya kuning dan tebal.", "Asalnya dari ujung barat Indonesia.", "Pakai daging sapi.")
        Food.GUDEG -> listOf("Rasanya manis dan gurih.", "Warnanya cokelat.", "Asalnya dari Yogyakarta.", "Pakai nangka muda.")
        Food.AYAM_BETUTU -> listOf("Rasanya pedas berempah.", "Warnanya kuning kemerahan.", "Asalnya dari Pulau Dewata.", "Pakai ayam.")
        Food.SOTO_BANJAR -> listOf("Kuahnya harum rempah.", "Ada telur dan kentang.", "Asalnya dari Kalimantan Selatan.", "Pakai kaldu ayam.")
        Food.TINUTUAN -> listOf("Rasanya gurih dan segar.", "Berupa bubur penuh sayur.", "Asalnya dari Manado.", "Pakai labu dan jagung.")
        Food.PAPEDA -> listOf("Teksturnya lengket dan kenyal.", "Warnanya putih bening.", "Asalnya dari Maluku dan Papua.", "Pakai sagu.")
        Food.SEI -> listOf("Rasanya gurih berasap.", "Berupa irisan daging merah.", "Asalnya dari Nusa Tenggara Timur.", "Pakai daging sapi.")
        Food.PEMPEK -> listOf("Rasanya gurih dan kenyal.", "Kuahnya cokelat, asam, pedas.", "Asalnya dari Palembang.", "Pakai ikan.")
        Food.NASI_GORENG -> listOf("Rasanya gurih dan agak manis.", "Warnanya cokelat.", "Sering dijual malam hari di gerobak.", "Pakai nasi, telur, dan kecap.")
        Food.GADO_GADO -> listOf("Rasanya gurih dan manis.", "Isinya sayur campur-campur.", "Khas Betawi, Jakarta.", "Ada kentang, telur, saus kacang.")
        Food.TERONG_BALADO -> listOf("Rasanya pedas.", "Warnanya merah dan ungu.", "Khas Sumatra Barat.", "Pakai bumbu halus yang pedas.")
        Food.ES_PISANG_IJO -> listOf("Rasanya manis dan dingin.", "Kulitnya hijau.", "Khas Makassar.", "Isinya pisang.")
        Food.KOLAK_LABU -> listOf("Rasanya manis dan hangat.", "Kuahnya cokelat muda.", "Menu buka puasa saat Ramadan.", "Pakai labu, pisang, dan santan.")
        Food.MARTABAK -> listOf("Rasanya manis sekali.", "Tebal, bulat, lalu dilipat.", "Juga disebut terang bulan.", "Isinya cokelat dan keju.")
        Food.TEMPE_GORENG -> listOf("Rasanya gurih dan renyah.", "Warnanya cokelat keemasan.", "Asli Jawa, dari kedelai.", "Pakai bawang putih.")
        Food.TAHU_ISI -> listOf("Rasanya gurih dan renyah.", "Kulitnya kuning keemasan.", "Di tanah Sunda ada yang disebut gehu.", "Isinya kubis dan wortel.")
        Food.TUMIS_KANGKUNG -> listOf("Rasanya gurih dan agak pedas.", "Warnanya hijau.", "Sayurnya bisa tumbuh di air.", "Pakai bawang putih dan cabai.")
        Food.PERKEDEL -> listOf("Rasanya gurih dan lembut.", "Bulat pipih, kuning kecokelatan.", "Namanya dari bahasa Belanda.", "Pakai kentang dan telur.")
        Food.CAPCAY -> listOf("Rasanya gurih dan segar.", "Penuh sayur warna-warni.", "Namanya dari bahasa Hokkian.", "Pakai kubis, wortel, dan buncis.")
        Food.PIZZA -> listOf("Rasanya gurih.", "Bulat pipih, dipotong segitiga.", "Asalnya dari Italia.", "Pakai tomat dan keju.")
        Food.CHIKURO -> listOf("Rasanya gurih dan renyah.", "Bentuknya gulungan, dipotong-potong.", "Gayanya jajanan Jepang.", "Isinya ayam.")
        Food.TAKOYAKI -> listOf("Rasanya gurih.", "Bentuknya bola-bola kecil.", "Asalnya dari Osaka, Jepang.", "Di resepku isinya udang.")
        Food.MOCHI -> listOf("Rasanya manis dan kenyal.", "Bulat, putih, lembut.", "Asalnya dari Jepang.", "Isinya stroberi.")
        Food.DIMSUM -> listOf("Rasanya gurih.", "Kecil-kecil dan dikukus.", "Dari Kanton, Tiongkok.", "Isinya ayam dan udang.")
        Food.BURGER -> listOf("Rasanya gurih.", "Bulat dan bertumpuk.", "Namanya dari kota di Jerman.", "Ada daging dan selada.")
        Food.SANDWICH -> listOf("Rasanya segar dan gurih.", "Dua lapis roti dengan isi.", "Namanya dari Inggris.", "Isinya selada, tomat, keju.")
        else -> emptyList()
    }

    /** Where a dish comes from, or null when it has no single clear home. */
    fun region(f: Food): Region? = when (f) {
        Food.RENDANG, Food.TERONG_BALADO -> Region.SUMBAR
        Food.PEMPEK -> Region.PALEMBANG
        Food.MIE_ACEH -> Region.ACEH
        Food.GUDEG -> Region.YOGYA
        Food.AYAM_BETUTU -> Region.BALI
        Food.SOTO_BANJAR -> Region.KALSEL
        Food.TINUTUAN -> Region.MANADO
        Food.PAPEDA -> Region.PAPUA
        Food.SEI -> Region.NTT
        Food.MARTABAK -> Region.BANGKA
        Food.NASI_UDUK, Food.GADO_GADO -> Region.JAKARTA
        Food.ES_CENDOL -> Region.JABAR
        Food.TEMPE_GORENG, Food.KLEPON, Food.WEDANG_JAHE, Food.SAYUR_LODEH, Food.OPOR_AYAM, Food.TUMPENG -> Region.JATENG
        Food.PECEL -> Region.JATIM
        Food.SATE_AYAM -> Region.MADURA
        Food.ES_PISANG_IJO -> Region.MAKASSAR
        Food.PIZZA -> Region.ITALIA
        Food.TAKOYAKI, Food.MOCHI, Food.CHIKURO -> Region.JEPANG
        Food.DIMSUM, Food.CAPCAY -> Region.TIONGKOK
        Food.SANDWICH -> Region.INGGRIS
        Food.PERKEDEL -> Region.BELANDA
        Food.BURGER -> Region.AMERIKA
        else -> null
    }

    /** Indonesian dishes found almost everywhere in the country (no single region). */
    fun widespread(f: Food): Boolean = when (f) {
        Food.NASI_GORENG, Food.SOTO_AYAM, Food.BAKSO, Food.KOLAK_LABU, Food.TUMIS_KANGKUNG, Food.TAHU_ISI,
        Food.SERABI -> true
        else -> false
    }

    /** Every dish that comes from [r]. */
    fun dishes(r: Region): List<Food> = Food.entries.filter { region(it) == r }
}
