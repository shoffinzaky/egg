package com.telurku.app.game

// NOTE: saves store enum constant NAMES. Never rename or remove a constant below;
// only add new ones, so an update never loses the player's data.

enum class Rarity(val label: String) {
    BIASA("Biasa"), JARANG("Jarang"), LANGKA("Langka"), SUPER("Super Langka")
}

/** [art] names the sprite set in SpriteData (a species may reuse another's art with new colours). */
enum class Species(val label: String, val rarity: Rarity, val art: String) {
    KUCING("Kucing", Rarity.BIASA, "KUCING"),
    KELINCI("Kelinci", Rarity.BIASA, "KELINCI"),
    RUBAH("Rubah", Rarity.JARANG, "RUBAH"),
    PINGUIN("Pinguin", Rarity.JARANG, "PINGUIN"),
    NAGA("Naga Kecil", Rarity.LANGKA, "NAGA"),
    NAGA_EMAS("Naga Emas", Rarity.SUPER, "NAGA");
}

enum class DecorSlot(val label: String) {
    DINDING("Dinding (pilih satu)"),
    KARPET("Karpet (pilih satu)"),
    PERABOT("Perabot kamar"),
    DAPUR("Hiasan dapur"),
    HALAMAN("Hiasan halaman"),
    RUMAH("Rumah (pilih satu)"),
    MANDI("Kamar mandi (pilih satu)");

    /** Only one item of this kind is placed at a time (placing one replaces the other). */
    val single: Boolean get() = this == DINDING || this == KARPET || this == RUMAH || this == MANDI
}

/** Style sets in the shop. Each item is bought on its own; a full set gives a bonus. */
enum class Theme(val label: String, val level: Int, val desc: String) {
    KLASIK("Klasik", 2, "Rumah tempo dulu"),
    TROPIS("Tropis", 3, "Pantai dan pulau"),
    KERAJAAN("Kerajaan", 4, "Kastil dan ksatria"),
    MASA_DEPAN("Masa Depan", 5, "Robot dan neon"),
    ANGKASA("Angkasa", 6, "Bintang dan roket"),
    NUSANTARA("Nusantara", 7, "Batik dan gamelan"),
    LAUT("Bawah Laut", 8, "Ikan dan terumbu"),
    PERMEN("Negeri Permen", 9, "Manis warna-warni"),
}

/** Room decorations. Walls and rugs: one at a time. Furniture and kitchen items: any number. */
enum class Decor(val label: String, val slot: DecorSlot, val price: Int, val desc: String, val theme: Theme? = null) {
    DINDING_BIRU("Dinding Biru Langit", DecorSlot.DINDING, 60, "Dinding biru muda yang sejuk."),
    DINDING_HIJAU("Dinding Hijau Daun", DecorSlot.DINDING, 60, "Dinding hijau yang segar."),
    DINDING_BINTANG("Dinding Bintang", DecorSlot.DINDING, 100, "Dinding malam penuh bintang."),
    KARPET_BIRU("Karpet Biru", DecorSlot.KARPET, 45, "Karpet biru lembut."),
    KARPET_PELANGI("Karpet Pelangi", DecorSlot.KARPET, 85, "Karpet warna-warni."),
    KASUR("Kasur Empuk", DecorSlot.PERABOT, 120, "Pet tidur di kasur. Energi pulih lebih cepat."),
    TANAMAN("Pot Tanaman", DecorSlot.PERABOT, 70, "Kamar lebih segar: kotor lebih lambat."),
    BOLA("Bola Mainan", DecorSlot.PERABOT, 55, "Rasa senang turun lebih lambat."),
    LAMPU("Lampu Dinding", DecorSlot.PERABOT, 65, "Lampu hangat yang menyala di malam hari."),
    RAK_BUKU("Rak Buku", DecorSlot.PERABOT, 80, "Rak penuh buku cerita warna-warni."),
    LUKISAN("Lukisan Pantai", DecorSlot.PERABOT, 65, "Lukisan laut di dinding kamar."),
    AKUARIUM("Akuarium", DecorSlot.PERABOT, 130, "Ikan kecil berenang. Senang turun lebih lambat."),
    KULKAS("Kulkas Besar", DecorSlot.DAPUR, 90, "Kulkas muat 10 lagi."),
    RAK_BUMBU("Rak Bumbu", DecorSlot.DAPUR, 50, "Toples bumbu warna-warni."),
    JAM_DINDING("Jam Dinding", DecorSlot.DAPUR, 55, "Jam bulat yang jarumnya bergerak."),
    LAMPU_GANTUNG("Lampu Gantung", DecorSlot.DAPUR, 70, "Lampu hangat di atas kompor."),
    TIRAI("Tirai Kotak-kotak", DecorSlot.DAPUR, 45, "Tirai merah putih di jendela dapur."),
    POT_KEMANGI("Pot Kemangi", DecorSlot.DAPUR, 35, "Tanaman kecil di jendela dapur."),
    DINDING_KLASIK("Wallpaper Klasik", DecorSlot.DINDING, 120, "Wallpaper merah anggur bermotif.", Theme.KLASIK),
    KARPET_PERSIA("Karpet Persia", DecorSlot.KARPET, 130, "Karpet bermotif tua.", Theme.KLASIK),
    GRAMOFON("Gramofon", DecorSlot.PERABOT, 180, "Memutar lagu lama.", Theme.KLASIK),
    TEKO_ANTIK("Teko Antik", DecorSlot.DAPUR, 100, "Teko tembaga di meja dapur.", Theme.KLASIK),
    DINDING_BAMBU("Dinding Bambu", DecorSlot.DINDING, 130, "Dinding anyaman bambu.", Theme.TROPIS),
    TIKAR_PANDAN("Tikar Pandan", DecorSlot.KARPET, 110, "Tikar anyaman yang sejuk.", Theme.TROPIS),
    PAPAN_SELANCAR("Papan Selancar", DecorSlot.PERABOT, 170, "Siap ke pantai!", Theme.TROPIS),
    KERANJANG_BUAH("Keranjang Buah", DecorSlot.DAPUR, 95, "Buah segar di jendela.", Theme.TROPIS),
    DINDING_BATU("Dinding Kastil", DecorSlot.DINDING, 150, "Batu kastil yang kokoh.", Theme.KERAJAAN),
    KARPET_MERAH("Karpet Kerajaan", DecorSlot.KARPET, 150, "Karpet merah bertepi emas.", Theme.KERAJAAN),
    PERISAI("Perisai dan Pedang", DecorSlot.PERABOT, 220, "Hiasan dinding ksatria.", Theme.KERAJAAN),
    OBOR("Obor Dinding", DecorSlot.DAPUR, 120, "Api kecil yang berkedip.", Theme.KERAJAAN),
    DINDING_NEON("Dinding Neon", DecorSlot.DINDING, 180, "Garis neon yang menyala.", Theme.MASA_DEPAN),
    LANTAI_HOLO("Karpet Hologram", DecorSlot.KARPET, 180, "Berkilau berganti warna.", Theme.MASA_DEPAN),
    ROBOT_MINI("Robot Mini", DecorSlot.PERABOT, 250, "Robot kecil yang mondar-mandir.", Theme.MASA_DEPAN),
    LAYAR_HOLO("Layar Hologram", DecorSlot.DAPUR, 150, "Layar resep melayang.", Theme.MASA_DEPAN),
    DINDING_GALAKSI("Dinding Galaksi", DecorSlot.DINDING, 210, "Galaksi ungu berkilau.", Theme.ANGKASA),
    KARPET_BULAN("Karpet Bulan", DecorSlot.KARPET, 200, "Permukaan bulan berkawah.", Theme.ANGKASA),
    ROKET_MAINAN("Roket Gantung", DecorSlot.PERABOT, 270, "Roket kecil tergantung.", Theme.ANGKASA),
    LAMPU_PLANET("Lampu Planet", DecorSlot.DAPUR, 170, "Planet bercincin bercahaya.", Theme.ANGKASA),
    // v9: front yard, sold at the supermarket
    RUMAH_BURUNG("Rumah Burung", DecorSlot.HALAMAN, 65, "Burung kecil mampir."),
    LAMPU_TAMAN("Lampu Taman", DecorSlot.HALAMAN, 70, "Menyala di malam hari."),
    BANGKU_TAMAN("Bangku Taman", DecorSlot.HALAMAN, 80, "Tempat duduk santai."),
    BUNGA_MATAHARI("Bunga Matahari", DecorSlot.HALAMAN, 55, "Bunga kuning tinggi."),
    KOLAM_IKAN("Kolam Ikan", DecorSlot.HALAMAN, 130, "Ikan oranye berenang."),
    AIR_MANCUR("Air Mancur", DecorSlot.HALAMAN, 160, "Air memancar terus."),
    KINCIR("Kincir Angin", DecorSlot.HALAMAN, 50, "Berputar kena angin."),
    // v13: three new themes, and a house front for every theme (shown on the front yard)
    DINDING_BATIK("Dinding Batik", DecorSlot.DINDING, 220, "Motif batik parang.", Theme.NUSANTARA),
    KARPET_SONGKET("Karpet Songket", DecorSlot.KARPET, 210, "Tenun berbenang emas.", Theme.NUSANTARA),
    GAMELAN("Gamelan Mini", DecorSlot.PERABOT, 280, "Bonang kecil berdenting.", Theme.NUSANTARA),
    KENDI("Kendi Tanah Liat", DecorSlot.DAPUR, 170, "Air minum tetap sejuk.", Theme.NUSANTARA),
    DINDING_LAUT("Dinding Bawah Laut", DecorSlot.DINDING, 240, "Biru laut dan gelembung.", Theme.LAUT),
    KARPET_PASIR("Karpet Pasir Laut", DecorSlot.KARPET, 220, "Pasir dan kerang kecil.", Theme.LAUT),
    TERUMBU("Terumbu Karang", DecorSlot.PERABOT, 300, "Karang dan ikan kecil.", Theme.LAUT),
    JENDELA_KAPAL("Jendela Kapal", DecorSlot.DAPUR, 180, "Jendela bulat berbaut.", Theme.LAUT),
    DINDING_PERMEN("Dinding Permen", DecorSlot.DINDING, 260, "Garis-garis permen.", Theme.PERMEN),
    KARPET_COKELAT("Karpet Cokelat", DecorSlot.KARPET, 240, "Seperti cokelat batang.", Theme.PERMEN),
    LOLIPOP("Lolipop Raksasa", DecorSlot.PERABOT, 320, "Lolipop pelangi.", Theme.PERMEN),
    TOPLES_PERMEN("Toples Permen", DecorSlot.DAPUR, 200, "Penuh permen bulat.", Theme.PERMEN),
    RUMAH_KLASIK("Rumah Klasik", DecorSlot.RUMAH, 300, "Rumah tua beratap merah.", Theme.KLASIK),
    RUMAH_TROPIS("Rumah Pantai", DecorSlot.RUMAH, 320, "Rumah panggung beratap daun.", Theme.TROPIS),
    RUMAH_KASTIL("Kastil Mini", DecorSlot.RUMAH, 380, "Menara dan bendera.", Theme.KERAJAAN),
    RUMAH_ROBOT("Rumah Masa Depan", DecorSlot.RUMAH, 420, "Kubah kaca dan lampu neon.", Theme.MASA_DEPAN),
    RUMAH_ROKET("Rumah Roket", DecorSlot.RUMAH, 460, "Siap meluncur!", Theme.ANGKASA),
    RUMAH_JOGLO("Rumah Joglo", DecorSlot.RUMAH, 480, "Rumah adat Jawa.", Theme.NUSANTARA),
    RUMAH_KERANG("Rumah Kerang", DecorSlot.RUMAH, 500, "Rumah dari kerang raksasa.", Theme.LAUT),
    RUMAH_PERMEN("Rumah Permen", DecorSlot.RUMAH, 520, "Atap biskuit, pintu cokelat.", Theme.PERMEN),

    // v17: a whole bathroom in each theme (pick one)
    MANDI_KLASIK("Kamar Mandi Klasik", DecorSlot.MANDI, 160, "Ubin hitam putih dan cermin emas.", Theme.KLASIK),
    MANDI_TROPIS("Kamar Mandi Tropis", DecorSlot.MANDI, 170, "Dinding bambu dan lantai kerikil.", Theme.TROPIS),
    MANDI_KERAJAAN("Kamar Mandi Kerajaan", DecorSlot.MANDI, 200, "Batu kastil dan lantai marmer.", Theme.KERAJAAN),
    MANDI_MASA_DEPAN("Kamar Mandi Masa Depan", DecorSlot.MANDI, 220, "Panel putih bergaris neon.", Theme.MASA_DEPAN),
    MANDI_ANGKASA("Kamar Mandi Angkasa", DecorSlot.MANDI, 240, "Jendela bulat ke luar angkasa.", Theme.ANGKASA),
    MANDI_NUSANTARA("Kamar Mandi Nusantara", DecorSlot.MANDI, 250, "Batik, ukiran kayu, dan gentong.", Theme.NUSANTARA),
    MANDI_LAUT("Kamar Mandi Bawah Laut", DecorSlot.MANDI, 260, "Mozaik ikan dan gelembung.", Theme.LAUT),
    MANDI_PERMEN("Kamar Mandi Permen", DecorSlot.MANDI, 280, "Garis permen dan cermin lolipop.", Theme.PERMEN),
}

enum class Weather(val label: String) { CERAH("Cerah"), BERAWAN("Berawan"), HUJAN("Hujan") }

/** Two seasons take turns every week (Monday to Sunday). */
enum class Season(val label: String) { HUJAN("Musim Hujan"), KEMARAU("Musim Kemarau") }

enum class GameEvent(val label: String) {
    TAHUN_BARU("Tahun Baru"),
    KEMERDEKAAN("Hari Kemerdekaan"),
    LIBURAN("Bulan Liburan"),
    AKHIR_PEKAN("Akhir Pekan"),
}

/** Inborn personality. Multipliers change how fast each stat drops. */
enum class Trait(
    val label: String,
    val desc: String,
    val hungerRate: Double,
    val happyRate: Double,
    val energyRate: Double,
    val cleanRate: Double,
    val destination: String,
) {
    RAKUS("Rakus", "Cepat lapar, tapi senang sekali saat makan.", 1.5, 1.0, 1.0, 1.0, "Kota Kuliner"),
    PEMALAS("Pemalas", "Energinya cepat habis dan suka tidur.", 1.0, 1.0, 1.5, 1.0, "Lembah Bantal"),
    CERIA("Ceria", "Rasa senangnya lebih awet.", 1.0, 0.6, 1.0, 1.0, "Festival Pelangi"),
    MANJA("Manja", "Sering minta perhatian.", 1.0, 1.4, 1.0, 1.0, "Istana Pelukan"),
    JOROK("Jorok", "Lebih cepat kotor.", 1.0, 1.0, 1.0, 1.6, "Rawa Lumpur Ceria"),
}

enum class Stage(val label: String) {
    TELUR("Telur"), BAYI("Bayi"), ANAK("Anak"), REMAJA("Remaja"), DEWASA("Dewasa")
}

/** Adult look, decided by how the pet was raised. */
enum class Form(val label: String) {
    BINTANG("Bintang"), BIASA("Biasa"), GEMBUL("Gembul")
}

enum class FoodKind {
    FEED,      // bought with coins right when feeding (Nasi is free)
    CROP,      // grown in the garden
    GROCERY,   // bought at the supermarket, used for cooking
    DISH,      // cooked in the kitchen
    FAIL,      // a cooking experiment that went wrong
    PREP,      // v13: cooked first, then used in another recipe (two-step cooking)
}

/**
 * Everything the pet can eat or cook with. All of it can wait in the pantry.
 * [price]: coins when feeding (FEED) or at the supermarket (GROCERY).
 * [sell]: base price at the market stall (0 = cannot be sold). [edible] = false must be cooked first.
 */
enum class Food(
    val label: String,
    val kind: FoodKind,
    val price: Int = 0,
    val hunger: Int = 0,
    val happy: Int = 0,
    val health: Int = 0,
    val snack: Boolean = false,
    val sell: Int = 0,
    val edible: Boolean = true,
    val level: Int = 1,
    /** Supermarket: how many can be bought per day. */
    val stock: Int = 0,
) {
    NASI("Nasi", FoodKind.FEED, 3, 25, 2, 1),
    BUAH("Buah", FoodKind.FEED, 5, 15, 4, 6),
    IKAN("Ikan", FoodKind.FEED, 8, 35, 6, 2),
    KUE("Kue", FoodKind.FEED, 4, 10, 15, 0, snack = true),
    ES_KRIM("Es Krim", FoodKind.FEED, 10, 5, 25, -2, snack = true),

    WORTEL("Wortel", FoodKind.CROP, 0, 15, 4, 8, sell = 3),
    JAGUNG("Jagung", FoodKind.CROP, 0, 25, 6, 4, sell = 4),
    STROBERI("Stroberi", FoodKind.CROP, 0, 10, 14, 6, sell = 6),
    TOMAT("Tomat", FoodKind.CROP, 0, 10, 6, 8, sell = 4),
    KENTANG("Kentang", FoodKind.CROP, sell = 5, edible = false),

    TELUR("Telur", FoodKind.GROCERY, 4, sell = 2, edible = false, stock = 6),
    SUSU("Susu", FoodKind.GROCERY, 5, 10, 10, 4, sell = 2, stock = 5),
    TEPUNG("Tepung", FoodKind.GROCERY, 3, sell = 1, edible = false, level = 2, stock = 6),
    GULA("Gula", FoodKind.GROCERY, 2, sell = 1, edible = false, level = 2, stock = 6),
    KEJU("Keju", FoodKind.GROCERY, 8, 10, 12, 2, sell = 4, level = 3, stock = 3),
    BAWANG("Bawang", FoodKind.GROCERY, 2, sell = 1, edible = false, stock = 8),
    COKELAT("Cokelat", FoodKind.GROCERY, 6, 5, 20, -1, snack = true, sell = 3, level = 4, stock = 3),
    MIE("Mie", FoodKind.GROCERY, 4, sell = 2, edible = false, level = 3, stock = 4),

    SUP_WORTEL("Sup Wortel", FoodKind.DISH, 0, 40, 12, 10, sell = 12),
    JAGUNG_BAKAR("Jagung Bakar", FoodKind.DISH, 0, 32, 16, 3, sell = 8),
    PERKEDEL("Perkedel Kentang", FoodKind.DISH, 0, 50, 18, 6, sell = 20),
    PUDING("Puding Stroberi", FoodKind.DISH, 0, 18, 35, 4, snack = true, sell = 26),
    SALAD("Salad", FoodKind.DISH, 0, 45, 25, 15, sell = 18),
    NASI_GORENG("Nasi Goreng", FoodKind.DISH, 0, 60, 22, 8, sell = 30),
    TELUR_DADAR("Telur Dadar", FoodKind.DISH, 0, 30, 10, 5, sell = 12),
    KUE_COKELAT("Kue Cokelat", FoodKind.DISH, 0, 20, 40, 0, snack = true, sell = 28),
    PANCAKE("Pancake Stroberi", FoodKind.DISH, 0, 35, 30, 4, sell = 30),
    MIE_GORENG("Mie Goreng", FoodKind.DISH, 0, 55, 20, 3, sell = 20),
    SUP_TOMAT("Sup Tomat", FoodKind.DISH, 0, 38, 14, 12, sell = 14),
    KENTANG_KEJU("Kentang Keju", FoodKind.DISH, 0, 45, 24, 4, sell = 22),
    PIZZA("Pizza", FoodKind.DISH, 0, 50, 30, 5, sell = 26),
    SUSU_COKELAT("Susu Cokelat", FoodKind.DISH, 0, 10, 28, 3, snack = true, sell = 20),
    JUS_STROBERI("Jus Stroberi", FoodKind.DISH, 0, 8, 22, 6, sell = 14),
    BUBUR_JAGUNG("Bubur Jagung", FoodKind.DISH, 0, 40, 22, 6, sell = 20),
    GOSONG("Masakan Gosong", FoodKind.FAIL, 0, 8, -5, 0, sell = 1),

    // v9: vegetables from the garden
    BAYAM("Bayam", FoodKind.CROP, sell = 3, edible = false),
    CABAI("Cabai", FoodKind.CROP, sell = 4, edible = false),
    TERONG("Terong", FoodKind.CROP, sell = 5, edible = false),
    TIMUN("Timun", FoodKind.CROP, 0, 8, 4, 8, sell = 3),
    KUBIS("Kubis", FoodKind.CROP, sell = 4, edible = false),
    BUNCIS("Buncis", FoodKind.CROP, sell = 3, edible = false),
    LABU("Labu", FoodKind.CROP, sell = 7, edible = false),

    // v9: supermarket only
    AYAM("Ayam", FoodKind.GROCERY, 8, sell = 4, edible = false, level = 2, stock = 3),
    UDANG("Udang", FoodKind.GROCERY, 9, sell = 4, edible = false, level = 3, stock = 3),
    PISANG("Pisang", FoodKind.GROCERY, 4, 12, 8, 4, sell = 2, stock = 5),

    // v9: new dishes (the last eight are secret recipes)
    SAYUR_BAYAM("Sayur Bayam", FoodKind.DISH, 0, 38, 12, 14, sell = 14),
    TERONG_BALADO("Terong Balado", FoodKind.DISH, 0, 40, 16, 8, sell = 20),
    CAPCAY("Capcay", FoodKind.DISH, 0, 48, 18, 14, sell = 20),
    ACAR_TIMUN("Acar Timun", FoodKind.DISH, 0, 15, 12, 10, sell = 12),
    CHIKURO("Chikuro", FoodKind.DISH, 0, 55, 35, 4, sell = 34),
    ES_PISANG_IJO("Es Pisang Ijo", FoodKind.DISH, 0, 25, 40, 4, snack = true, sell = 34),
    DIMSUM("Dimsum", FoodKind.DISH, 0, 50, 32, 6, sell = 46),
    MARTABAK("Martabak Manis", FoodKind.DISH, 0, 45, 40, 0, snack = true, sell = 46),
    TAKOYAKI("Takoyaki", FoodKind.DISH, 0, 42, 30, 5, sell = 38),
    MOCHI("Mochi Stroberi", FoodKind.DISH, 0, 15, 38, 3, snack = true, sell = 26),
    KOLAK_LABU("Kolak Labu", FoodKind.DISH, 0, 35, 30, 8, sell = 38),
    GADO_GADO("Gado-gado", FoodKind.DISH, 0, 55, 25, 16, sell = 36),

    // v13: more garden vegetables and spices
    SELADA("Selada", FoodKind.CROP, 0, 8, 4, 8, sell = 3),
    KANGKUNG("Kangkung", FoodKind.CROP, sell = 3, edible = false),
    JAHE("Jahe", FoodKind.CROP, sell = 4, edible = false),
    KUNYIT("Kunyit", FoodKind.CROP, sell = 4, edible = false),
    SERAI("Serai", FoodKind.CROP, sell = 3, edible = false),

    // v13: more supermarket ingredients
    BERAS("Beras", FoodKind.GROCERY, 3, sell = 1, edible = false, stock = 8),
    KECAP("Kecap", FoodKind.GROCERY, 3, sell = 1, edible = false, stock = 4),
    BAWANG_PUTIH("Bawang Putih", FoodKind.GROCERY, 2, sell = 1, edible = false, stock = 8),
    TAHU("Tahu", FoodKind.GROCERY, 3, sell = 1, edible = false, stock = 4),
    TEMPE("Tempe", FoodKind.GROCERY, 3, sell = 1, edible = false, stock = 4),
    KELAPA("Kelapa", FoodKind.GROCERY, 5, sell = 2, edible = false, level = 2, stock = 4),
    MENTEGA("Mentega", FoodKind.GROCERY, 5, sell = 2, edible = false, level = 2, stock = 4),
    KACANG("Kacang Tanah", FoodKind.GROCERY, 4, sell = 2, edible = false, level = 2, stock = 4),
    DAGING("Daging Sapi", FoodKind.GROCERY, 12, sell = 6, edible = false, level = 4, stock = 2),

    // v13: cooked bases, used again in a second recipe
    ROTI("Roti", FoodKind.PREP, 0, 20, 6, 2, sell = 14),
    BUMBU("Bumbu Halus", FoodKind.PREP, sell = 6, edible = false),
    SANTAN("Santan", FoodKind.PREP, sell = 6, edible = false),
    KALDU("Kaldu Ayam", FoodKind.PREP, sell = 14, edible = false),

    // v13: new dishes; two-step ones need a base above
    SANDWICH("Sandwich", FoodKind.DISH, 0, 50, 26, 10, sell = 42),
    BURGER("Burger", FoodKind.DISH, 0, 60, 30, 6, sell = 50),
    ROTI_BAKAR("Roti Bakar Cokelat", FoodKind.DISH, 0, 35, 34, 2, snack = true, sell = 32),
    TUMIS_KANGKUNG("Tumis Kangkung", FoodKind.DISH, 0, 32, 12, 14, sell = 12),
    TEMPE_GORENG("Tempe Goreng", FoodKind.DISH, 0, 30, 12, 8, sell = 11),
    TAHU_ISI("Tahu Isi", FoodKind.DISH, 0, 38, 18, 8, sell = 20),

    // v13: traditional food of Indonesia (secret recipes)
    RENDANG("Rendang", FoodKind.DISH, 0, 65, 40, 6, sell = 56),
    SOTO_AYAM("Soto Ayam", FoodKind.DISH, 0, 55, 32, 14, sell = 46),
    SATE_AYAM("Sate Ayam", FoodKind.DISH, 0, 50, 36, 4, sell = 36),
    NASI_UDUK("Nasi Uduk", FoodKind.DISH, 0, 55, 26, 6, sell = 30),
    TUMPENG("Nasi Tumpeng", FoodKind.DISH, 0, 70, 45, 10, sell = 48),
    PECEL("Pecel", FoodKind.DISH, 0, 45, 22, 18, sell = 24),
    KLEPON("Klepon", FoodKind.DISH, 0, 18, 34, 2, snack = true, sell = 26),
    SERABI("Serabi", FoodKind.DISH, 0, 30, 32, 3, snack = true, sell = 34),
    ES_CENDOL("Es Cendol", FoodKind.DISH, 0, 15, 38, 3, snack = true, sell = 30),
    WEDANG_JAHE("Wedang Jahe", FoodKind.DISH, 0, 8, 26, 14, sell = 19),
    BAKSO("Bakso", FoodKind.DISH, 0, 60, 38, 6, sell = 60),
    SAYUR_LODEH("Sayur Lodeh", FoodKind.DISH, 0, 50, 24, 16, sell = 38),
    OPOR_AYAM("Opor Ayam", FoodKind.DISH, 0, 58, 34, 8, sell = 44),
    PEMPEK("Pempek", FoodKind.DISH, 0, 45, 32, 6, sell = 32),

    // v15: ingredients for truer traditional recipes
    GULA_MERAH("Gula Merah", FoodKind.GROCERY, 3, sell = 1, edible = false, stock = 6),
    TEPUNG_KETAN("Tepung Ketan", FoodKind.GROCERY, 3, sell = 1, edible = false, level = 2, stock = 5),
    SAGU("Sagu", FoodKind.GROCERY, 4, sell = 2, edible = false, level = 3, stock = 4),
    NANGKA("Nangka Muda", FoodKind.GROCERY, 5, sell = 2, edible = false, level = 3, stock = 3),
    // v15: dishes from every corner of the Peta Nusantara (secret recipes)
    MIE_ACEH("Mie Aceh", FoodKind.DISH, 0, 60, 36, 5, sell = 48),
    GUDEG("Gudeg", FoodKind.DISH, 0, 55, 36, 6, sell = 46),
    AYAM_BETUTU("Ayam Betutu", FoodKind.DISH, 0, 60, 38, 6, sell = 50),
    SOTO_BANJAR("Soto Banjar", FoodKind.DISH, 0, 55, 34, 7, sell = 44),
    TINUTUAN("Tinutuan", FoodKind.DISH, 0, 50, 30, 9, sell = 36),
    PAPEDA("Papeda", FoodKind.DISH, 0, 50, 32, 7, sell = 40),
    SEI("Se'i Sapi", FoodKind.DISH, 0, 60, 36, 5, sell = 50);

    /** Paid with coins at feeding time when there is none in the pantry. */
    val buyable: Boolean get() = kind == FoodKind.FEED
    val dish: Boolean get() = kind == FoodKind.DISH
    /** Can go into the pot: garden and shop goods, cooked bases, plain rice and fish. */
    val ingredient: Boolean get() = kind == FoodKind.CROP || kind == FoodKind.GROCERY || kind == FoodKind.PREP ||
        this == NASI || this == IKAN
}

/**
 * A recipe: exactly these ingredients in the pot. [starter] recipes are in the menu book from
 * the start; the others are found by trying ingredients in the pot.
 */
enum class Recipe(val dish: Food, val needs: Map<Food, Int>, val starter: Boolean, val hint: String, val secret: Boolean = false) {
    SUP_WORTEL(Food.SUP_WORTEL, mapOf(Food.WORTEL to 2, Food.BAWANG to 1), true, "Sayur oranye dan bumbu."),
    JAGUNG_BAKAR(Food.JAGUNG_BAKAR, mapOf(Food.JAGUNG to 1), true, "Cukup satu bahan dari kebun."),
    TELUR_DADAR(Food.TELUR_DADAR, mapOf(Food.TELUR to 1, Food.BAWANG to 1), true, "Telur dan bumbu."),
    PUDING(Food.PUDING, mapOf(Food.STROBERI to 2, Food.SUSU to 1), false, "Dua buah merah dan sesuatu yang putih."),
    PERKEDEL(Food.PERKEDEL, mapOf(Food.KENTANG to 2, Food.TELUR to 1), false, "Dua umbi dari kebun dan satu bahan dari supermarket."),
    SALAD(Food.SALAD, mapOf(Food.WORTEL to 1, Food.TOMAT to 1, Food.STROBERI to 1), false, "Tiga hasil kebun yang berbeda warna."),
    NASI_GORENG(Food.NASI_GORENG, mapOf(Food.NASI to 1, Food.BUMBU to 1, Food.TELUR to 1, Food.KECAP to 1), false, "Nasi, bumbu halus, telur, kecap."),
    KUE_COKELAT(Food.KUE_COKELAT, mapOf(Food.TEPUNG to 1, Food.TELUR to 1, Food.COKELAT to 1, Food.GULA to 1), false, "Bahan kue biasa, ditambah dua yang manis."),
    PANCAKE(Food.PANCAKE, mapOf(Food.TEPUNG to 1, Food.TELUR to 1, Food.SUSU to 1, Food.STROBERI to 1), false, "Adonan tepung, telur, susu, dan buah merah."),
    MIE_GORENG(Food.MIE_GORENG, mapOf(Food.MIE to 1, Food.TELUR to 1, Food.BAWANG to 1), false, "Mie dengan dua teman gurih."),
    SUP_TOMAT(Food.SUP_TOMAT, mapOf(Food.TOMAT to 2, Food.BAWANG to 1), false, "Mirip sup wortel, tapi warnanya merah."),
    KENTANG_KEJU(Food.KENTANG_KEJU, mapOf(Food.KENTANG to 1, Food.KEJU to 1), false, "Umbi kebun dan sesuatu yang kuning dari supermarket."),
    PIZZA(Food.PIZZA, mapOf(Food.TEPUNG to 1, Food.TOMAT to 1, Food.KEJU to 1), false, "Adonan, saus merah, dan lelehan kuning."),
    SUSU_COKELAT(Food.SUSU_COKELAT, mapOf(Food.SUSU to 1, Food.COKELAT to 1), false, "Minuman dari dua bahan supermarket."),
    JUS_STROBERI(Food.JUS_STROBERI, mapOf(Food.STROBERI to 1, Food.GULA to 1), false, "Satu buah merah dan pemanis."),
    BUBUR_JAGUNG(Food.BUBUR_JAGUNG, mapOf(Food.JAGUNG to 1, Food.SUSU to 1, Food.GULA to 1), false, "Jagung dimasak dengan susu dan pemanis."),
    SAYUR_BAYAM(Food.SAYUR_BAYAM, mapOf(Food.BAYAM to 1, Food.JAGUNG to 1, Food.BAWANG to 1), false, "Daun hijau, jagung, bumbu."),
    TERONG_BALADO(Food.TERONG_BALADO, mapOf(Food.TERONG to 1, Food.BUMBU to 1), false, "Sayur ungu dan bumbu halus."),
    CAPCAY(Food.CAPCAY, mapOf(Food.KUBIS to 1, Food.WORTEL to 1, Food.BUNCIS to 1, Food.BAWANG to 1), false, "Tiga sayur kebun dan bumbu."),
    ACAR_TIMUN(Food.ACAR_TIMUN, mapOf(Food.TIMUN to 1, Food.WORTEL to 1, Food.GULA to 1), false, "Sayur hijau, oranye, manis."),
    CHIKURO(Food.CHIKURO, mapOf(Food.AYAM to 1, Food.TEPUNG to 1, Food.TELUR to 1), false, "Ayam digulung, dibalut tepung renyah.", true),
    ES_PISANG_IJO(Food.ES_PISANG_IJO, mapOf(Food.PISANG to 1, Food.TEPUNG to 1, Food.SUSU to 1, Food.GULA to 1), false, "Buah kuning dibungkus adonan.", true),
    DIMSUM(Food.DIMSUM, mapOf(Food.AYAM to 1, Food.UDANG to 1, Food.TEPUNG to 1, Food.WORTEL to 1), false, "Ayam, udang, kulit, sayur oranye.", true),
    MARTABAK(Food.MARTABAK, mapOf(Food.TEPUNG to 1, Food.TELUR to 1, Food.COKELAT to 1, Food.KEJU to 1), false, "Adonan, cokelat, dan keju.", true),
    TAKOYAKI(Food.TAKOYAKI, mapOf(Food.TEPUNG to 1, Food.TELUR to 1, Food.UDANG to 1), false, "Bola adonan isi laut.", true),
    MOCHI(Food.MOCHI, mapOf(Food.TEPUNG_KETAN to 1, Food.GULA to 1, Food.STROBERI to 1), false, "Kenyal, manis, buah merah.", true),
    KOLAK_LABU(Food.KOLAK_LABU, mapOf(Food.LABU to 1, Food.PISANG to 1, Food.SANTAN to 1, Food.GULA_MERAH to 1), false, "Labu, pisang, santan, gula merah.", true),
    GADO_GADO(Food.GADO_GADO, mapOf(Food.KUBIS to 1, Food.KENTANG to 1, Food.TELUR to 1, Food.KACANG to 1), false, "Sayur, telur, saus kacang.", true),

    // v13: bases (cook these first, then use them in another recipe)
    NASI_PUTIH(Food.NASI, mapOf(Food.BERAS to 1), true, "Beras dimasak jadi nasi."),
    ROTI(Food.ROTI, mapOf(Food.TEPUNG to 1, Food.TELUR to 1, Food.MENTEGA to 1), true, "Tepung, telur, mentega."),
    BUMBU(Food.BUMBU, mapOf(Food.BAWANG to 1, Food.BAWANG_PUTIH to 1, Food.CABAI to 1), true, "Dua bawang dan cabai."),
    SANTAN(Food.SANTAN, mapOf(Food.KELAPA to 1), true, "Kelapa diperas."),
    KALDU(Food.KALDU, mapOf(Food.AYAM to 1, Food.JAHE to 1, Food.BAWANG_PUTIH to 1), false, "Ayam direbus dengan jahe dan bawang."),
    // v13: new dishes
    SANDWICH(Food.SANDWICH, mapOf(Food.ROTI to 1, Food.SELADA to 1, Food.TOMAT to 1, Food.KEJU to 1), false, "Roti, daun hijau, tomat, keju."),
    BURGER(Food.BURGER, mapOf(Food.ROTI to 1, Food.DAGING to 1, Food.SELADA to 1, Food.TOMAT to 1), false, "Roti, daging, daun hijau, tomat."),
    ROTI_BAKAR(Food.ROTI_BAKAR, mapOf(Food.ROTI to 1, Food.COKELAT to 1), false, "Roti dan sesuatu yang manis cokelat."),
    TUMIS_KANGKUNG(Food.TUMIS_KANGKUNG, mapOf(Food.KANGKUNG to 1, Food.BAWANG_PUTIH to 1, Food.CABAI to 1), false, "Sayur air, bawang, pedas."),
    TEMPE_GORENG(Food.TEMPE_GORENG, mapOf(Food.TEMPE to 1, Food.BAWANG_PUTIH to 1), false, "Tempe dan bawang putih."),
    TAHU_ISI(Food.TAHU_ISI, mapOf(Food.TAHU to 1, Food.KUBIS to 1, Food.WORTEL to 1, Food.TEPUNG to 1), false, "Tahu diisi sayur, dibalut tepung."),
    // v13: traditional food of Indonesia
    RENDANG(Food.RENDANG, mapOf(Food.DAGING to 1, Food.SANTAN to 1, Food.BUMBU to 1), false, "Daging, santan, bumbu halus.", true),
    SOTO_AYAM(Food.SOTO_AYAM, mapOf(Food.KALDU to 1, Food.TELUR to 1, Food.KUNYIT to 1), false, "Kaldu, telur, rimpang kuning.", true),
    SATE_AYAM(Food.SATE_AYAM, mapOf(Food.AYAM to 1, Food.KACANG to 1, Food.KECAP to 1), false, "Ayam, saus kacang, kecap.", true),
    NASI_UDUK(Food.NASI_UDUK, mapOf(Food.NASI to 1, Food.SANTAN to 1, Food.SERAI to 1), false, "Nasi, santan, serai.", true),
    TUMPENG(Food.TUMPENG, mapOf(Food.NASI to 1, Food.KUNYIT to 1, Food.SANTAN to 1, Food.AYAM to 1), false, "Nasi kuning dan lauk ayam.", true),
    PECEL(Food.PECEL, mapOf(Food.BAYAM to 1, Food.KANGKUNG to 1, Food.KACANG to 1, Food.CABAI to 1), false, "Dua sayur hijau, saus kacang pedas.", true),
    KLEPON(Food.KLEPON, mapOf(Food.TEPUNG_KETAN to 1, Food.GULA_MERAH to 1, Food.KELAPA to 1), false, "Ketan, gula merah, kelapa.", true),
    SERABI(Food.SERABI, mapOf(Food.TEPUNG to 1, Food.SANTAN to 1, Food.TELUR to 1), false, "Tepung, santan, telur.", true),
    ES_CENDOL(Food.ES_CENDOL, mapOf(Food.TEPUNG to 1, Food.SANTAN to 1, Food.GULA_MERAH to 1), false, "Tepung, santan, gula merah.", true),
    WEDANG_JAHE(Food.WEDANG_JAHE, mapOf(Food.JAHE to 1, Food.GULA_MERAH to 1, Food.SERAI to 1), false, "Minuman hangat rimpang pedas.", true),
    BAKSO(Food.BAKSO, mapOf(Food.DAGING to 1, Food.TEPUNG to 1, Food.KALDU to 1), false, "Bola daging di kuah kaldu.", true),
    SAYUR_LODEH(Food.SAYUR_LODEH, mapOf(Food.SANTAN to 1, Food.LABU to 1, Food.TERONG to 1, Food.BUNCIS to 1), false, "Santan dan tiga sayur.", true),
    OPOR_AYAM(Food.OPOR_AYAM, mapOf(Food.AYAM to 1, Food.SANTAN to 1, Food.BAWANG_PUTIH to 1, Food.SERAI to 1), false, "Ayam, santan, bawang, serai.", true),
    PEMPEK(Food.PEMPEK, mapOf(Food.IKAN to 1, Food.SAGU to 1, Food.BAWANG_PUTIH to 1), false, "Ikan, sagu, bawang putih.", true),
    // v15: regional dishes
    MIE_ACEH(Food.MIE_ACEH, mapOf(Food.MIE to 1, Food.DAGING to 1, Food.BUMBU to 1), false, "Mie tebal, daging, bumbu pedas.", true),
    GUDEG(Food.GUDEG, mapOf(Food.NANGKA to 1, Food.SANTAN to 1, Food.GULA_MERAH to 1, Food.TELUR to 1), false, "Nangka muda, santan, gula merah, telur.", true),
    AYAM_BETUTU(Food.AYAM_BETUTU, mapOf(Food.AYAM to 1, Food.BUMBU to 1, Food.KUNYIT to 1, Food.JAHE to 1), false, "Ayam, bumbu halus, kunyit, jahe.", true),
    SOTO_BANJAR(Food.SOTO_BANJAR, mapOf(Food.KALDU to 1, Food.TELUR to 1, Food.KENTANG to 1, Food.WORTEL to 1), false, "Kaldu, telur, kentang, wortel.", true),
    TINUTUAN(Food.TINUTUAN, mapOf(Food.BERAS to 1, Food.JAGUNG to 1, Food.LABU to 1, Food.BAYAM to 1), false, "Beras, jagung, labu, daun hijau.", true),
    PAPEDA(Food.PAPEDA, mapOf(Food.SAGU to 1, Food.IKAN to 1, Food.KUNYIT to 1), false, "Sagu, ikan, kuah kuning.", true),
    SEI(Food.SEI, mapOf(Food.DAGING to 1, Food.CABAI to 1, Food.BAWANG_PUTIH to 1), false, "Daging asap dan sambal.", true),
}

/** Garden crops: seed price, growing time in game minutes, harvest amount. */
/** [season]: only planted in that season, and gives +1 harvest when picked in it. null = any time. */
enum class Crop(
    val label: String,
    val seedPrice: Int,
    val growMinutes: Int,
    val harvest: Int,
    val food: Food,
    val level: Int = 1,
    val season: Season? = null,
) {
    WORTEL("Wortel", 3, 20, 2, Food.WORTEL),
    JAGUNG("Jagung", 6, 45, 2, Food.JAGUNG),
    STROBERI("Stroberi", 10, 90, 2, Food.STROBERI),
    TOMAT("Tomat", 4, 30, 2, Food.TOMAT, 2, Season.KEMARAU),
    KENTANG("Kentang", 7, 60, 2, Food.KENTANG, 3),
    BAYAM("Bayam", 3, 25, 2, Food.BAYAM, season = Season.HUJAN),
    TIMUN("Timun", 4, 30, 2, Food.TIMUN, season = Season.HUJAN),
    CABAI("Cabai", 4, 35, 2, Food.CABAI, 2, Season.KEMARAU),
    BUNCIS("Buncis", 4, 40, 2, Food.BUNCIS, 2, Season.KEMARAU),
    TERONG("Terong", 5, 50, 2, Food.TERONG, 2, Season.KEMARAU),
    KUBIS("Kubis", 6, 60, 2, Food.KUBIS, 3, Season.HUJAN),
    LABU("Labu", 9, 100, 2, Food.LABU, 4, Season.HUJAN),
    SELADA("Selada", 4, 30, 2, Food.SELADA),
    KANGKUNG("Kangkung", 3, 25, 2, Food.KANGKUNG, season = Season.HUJAN),
    JAHE("Jahe", 5, 60, 2, Food.JAHE, 2),
    SERAI("Serai", 4, 45, 2, Food.SERAI, 2, Season.KEMARAU),
    KUNYIT("Kunyit", 5, 60, 2, Food.KUNYIT, 3, Season.KEMARAU),
}

/** One garden plot. [grown] counts game minutes of growth; watering makes it grow 1.5x faster. */
class Plot {
    var crop: Crop? = null
    var grown: Double = 0.0
    var watered: Boolean = false

    val ready: Boolean get() = crop?.let { grown >= it.growMinutes } ?: false
    val progress: Double get() = crop?.let { (grown / it.growMinutes).coerceIn(0.0, 1.0) } ?: 0.0
}

/** Market stall price choice: higher price, longer wait for a buyer. */
enum class PriceLevel(val label: String, val mult: Double, val minutes: Int) {
    MURAH("Murah", 1.0, 2),
    PAS("Pas", 1.5, 6),
    MAHAL("Mahal", 2.0, 15),
}

/** One shelf of the market stall. Sold when the real time passes [sellAt]. */
class StallSlot {
    var food: Food? = null
    var count: Int = 0
    var coins: Int = 0
    var sellAt: Long = 0
    var listedAt: Long = 0

    fun sold(now: Long) = food != null && now >= sellAt
}

/** Places on Pulau Cangkang the pet can visit. Longer trips bring better finds. */
enum class Place(val label: String, val minutes: Int, val energy: Int, val desc: String) {
    PANTAI("Pantai", 30, 15, "Dekat. Sering ada koin dan ikan terdampar."),
    HUTAN("Hutan", 60, 25, "Banyak buah dan benih liar."),
    GUNUNG("Gunung", 120, 35, "Jauh dan melelahkan, tapi kadang ada harta langka."),
    RUMAH_TEMAN("Rumah Teman", 60, 10, "Main bareng pet teman."),   // started from the friends list
}

/** Daily missions: three are picked each day. Progress counts from the start of the day. */
/** v14: parts of the game that open with the player level (new players are not flooded). */
enum class Feature(val label: String, val level: Int, val desc: String) {
    RACIK("Racik", 2, "Campur bahan sendiri, temukan resep rahasia."),
    JALAN("Jalan-jalan", 2, "Ajak pet ke pantai, hutan, atau gunung."),
    TOKO("Toko", 3, "Jual hasil kebun dan masakan di lapak."),
    BUKU("Buku", 3, "Baca cerita, jawab kuis, dapat koin."),
    GAYA("Dekorasi & Baju", 4, "Hias rumah dan dandani pet."),
    TEKA_TEKI("Teka-teki Rasa", 4, "Tebak masakan dari petunjuk. Hadiahnya besar!"),
    TEMAN("Teman & Surat", 5, "Kirim surat dan main ke rumah teman."),
}

/** v14: kinds of notifications the player can switch off one by one. */
enum class NotifyKind(val label: String) {
    RAWAT("Pet butuh dirawat"),
    MASAK("Masakan matang"),
    KEBUN("Panen siap"),
    SURAT("Surat & teman"),
    KABAR("Kabar lain"),
}

enum class Mission(val desc: String, val goal: Int, val reward: Int) {
    MAKAN("Beri makan 3 kali", 3, 15),
    MAIN("Main mini-game 2 kali", 2, 15),
    MANDI("Mandikan pet", 1, 10),
    PANEN("Panen 2 kali", 2, 20),
    MASAK("Masak 2 masakan", 2, 20),
    JUAL("Laku 2 kali di Pasar", 2, 20),
    BELANJA("Beli 3 bahan di Supermarket", 3, 10),
    JALAN("Ajak jalan-jalan", 1, 15),
    TANAM("Tanam 3 benih", 3, 15),
}

/** Achievements: unlocked once per save; the coins are collected with a tap. */
enum class Achievement(val label: String, val desc: String, val reward: Int) {
    MENETAS("Halo Dunia", "Tetaskan telur pertamamu.", 10),
    RAJIN_MAKAN("Juru Makan", "Beri makan 50 kali.", 30),
    BERSIH("Si Bersih", "Mandikan pet 20 kali.", 20),
    JAGO_MAIN("Teman Bermain", "Mainkan mini-game 30 kali.", 30),
    TANGKAP_20("Tangan Cekatan", "Tangkap 20 buah dalam satu permainan.", 40),
    LOMPAT_15("Kaki Pegas", "Lompati 15 batu dalam satu permainan.", 40),
    TEBAK_SEMPURNA("Pembaca Pikiran", "Tebak Arah benar 5 dari 5.", 30),
    BINTANG("Bintang Kecil", "Besarkan pet sampai wujud Bintang.", 50),
    TANPA_KABUR("Sahabat Setia", "Pensiunkan pet yang tidak pernah kabur.", 50),
    TIGA_GENERASI("Keluarga Besar", "Capai generasi ke-3.", 50),
    PETANI("Petani Muda", "Panen 10 kali.", 30),
    PENJELAJAH("Penjelajah", "Jalan-jalan 10 kali.", 30),
    KAYA("Celengan Penuh", "Punya 500 koin sekaligus.", 30),
    FASHIONISTA("Fashionista", "Miliki semua aksesori.", 80),
    KAMAR_IMPIAN("Rumah Impian", "Miliki semua dekorasi.", 80),
    KOLEKTOR("Kolektor", "Temukan semua 6 jenis hewan.", 100),
    NAGA_EMAS("Legenda Emas", "Dapatkan Naga Emas.", 100),
    KOKI("Koki Cilik", "Masak 10 kali.", 30),
    PEDAGANG("Pedagang Pasar", "Jual 20 barang.", 30),
    SUSUN_10("Ahli Susun", "Hapus 10 baris dalam satu permainan Susun Balok.", 40),
    KARTU("Ingatan Tajam", "Selesaikan Kartu Kembar dalam 12 langkah atau kurang.", 40),
    KEPITING_25("Pemburu Kepiting", "Ketuk 25 kepiting dalam satu permainan.", 40),
    RESEP_5("Penemu Resep", "Punya 5 resep di Buku Menu.", 30),
    RESEP_10("Koki Penasaran", "Punya 10 resep di Buku Menu.", 60),
    RESEP_SEMUA("Buku Menu Lengkap", "Temukan semua resep.", 150),
    PASAR_10("Juragan Pasar", "Laku 10 kali di kios Pasar.", 40),
    KEBUN_PENUH("Kebun Luas", "Buka semua 8 petak kebun.", 60),
    MISI_10("Rajin Misi", "Selesaikan 10 misi harian.", 50),
    LEVEL_5("Naik Kelas", "Capai Level 5.", 60),
    TEMA_LENGKAP("Gaya Lengkap", "Lengkapi satu tema di Toko.", 80),
    BERUNTUN_7("Setia Tiap Hari", "Main 7 hari berturut-turut.", 70),
    NELAYAN("Nelayan Cilik", "Dapat 10 ikan dalam satu kali Mancing.", 40),
    KOKI_KILAT("Koki Kilat", "Layani 8 pelanggan di Masak Kilat.", 40),
    BELANJA_20("Pelanggan Setia", "Beli 20 bahan di Supermarket.", 20),
    KEINGINAN_5("Pengertian", "Penuhi 5 keinginan pet.", 40),
    BACA_1("Pembaca Pemula", "Selesaikan 1 buku.", 15),
    BACA_5("Kutu Buku", "Selesaikan 5 buku.", 50),
    BACA_10("Pustakawan", "Selesaikan 10 buku.", 80),
    BACA_SEMUA("Perpustakaan Lengkap", "Selesaikan semua buku.", 200),
    KUIS_SEMPURNA("Pintar Sekali", "Jawab kuis buku benar semua.", 20),
    KUIS_10("Juara Kuis", "Kuis sempurna di 10 buku.", 100),
    AKHIR_SEMUA("Penjelajah Cerita", "Temukan semua akhir di satu buku Pilih Cerita.", 40),
    PANEN_MUSIM("Petani Musim", "Panen 10 sayur yang sedang musim.", 40),
    // v13: one per complete theme; each also unlocks that theme's music
    GAYA_KLASIK("Gaya Klasik", "Lengkapi tema Klasik.", 60),
    GAYA_TROPIS("Gaya Tropis", "Lengkapi tema Tropis.", 60),
    GAYA_KERAJAAN("Gaya Kerajaan", "Lengkapi tema Kerajaan.", 70),
    GAYA_MASA_DEPAN("Gaya Masa Depan", "Lengkapi tema Masa Depan.", 80),
    GAYA_ANGKASA("Gaya Angkasa", "Lengkapi tema Angkasa.", 90),
    GAYA_NUSANTARA("Gaya Nusantara", "Lengkapi tema Nusantara.", 100),
    GAYA_LAUT("Gaya Bawah Laut", "Lengkapi tema Bawah Laut.", 110),
    GAYA_PERMEN("Gaya Permen", "Lengkapi tema Negeri Permen.", 120),
    MASAK_DUA("Koki Bertahap", "Masak resep yang memakai bahan olahan.", 30),
    KULINER_NUSANTARA("Duta Kuliner", "Temukan 10 resep rahasia.", 120),
    SAHABAT("Sahabat Sejati", "Capai 5 hati dengan satu teman.", 80),
}

/** Wearable items. Bought once, kept across generations. [hat] items sit on the head. */
/** [outfit] items are clothes worn on the body, next to one head/face item. */
enum class Accessory(
    val label: String,
    val price: Int,
    val hat: Boolean = false,
    val outfit: Boolean = false,
    val theme: Theme? = null,
) {
    PITA("Pita", 40),
    BUNGA("Bunga Telinga", 40),
    DASI_KUPU("Dasi Kupu-kupu", 50),
    LONCENG("Kalung Lonceng", 55),
    TOPI_PESTA("Topi Pesta", 55, hat = true),
    SYAL("Syal", 60),
    KACAMATA("Kacamata", 70),
    KACAMATA_HITAM("Kacamata Hitam", 75),
    BARET("Baret Pelukis", 85, hat = true),
    MAHKOTA_BUNGA("Mahkota Bunga", 85, hat = true),
    TOPI_SANTA("Topi Santa", 95, hat = true),
    HEADPHONE("Headphone", 105, hat = true),
    TOPI_PENYIHIR("Topi Penyihir", 110, hat = true),
    TOPI_KOBOI("Topi Koboi", 120, hat = true),
    MAHKOTA_EMAS("Mahkota Emas", 220, hat = true),
    TOPI_BOWLER("Topi Bundar", 120, hat = true, theme = Theme.KLASIK),
    JAS_KLASIK("Jas Klasik", 150, outfit = true, theme = Theme.KLASIK),
    TOPI_JERAMI("Topi Jerami", 120, hat = true, theme = Theme.TROPIS),
    BAJU_PANTAI("Kemeja Pantai", 140, outfit = true, theme = Theme.TROPIS),
    HELM_KSATRIA("Helm Ksatria", 170, hat = true, theme = Theme.KERAJAAN),
    ZIRAH("Baju Zirah", 200, outfit = true, theme = Theme.KERAJAAN),
    VISOR("Kacamata Neon", 180, theme = Theme.MASA_DEPAN),
    BAJU_ROBOT("Baju Robot", 220, outfit = true, theme = Theme.MASA_DEPAN),
    HELM_ASTRONOT("Helm Astronot", 230, hat = true, theme = Theme.ANGKASA),
    BAJU_ASTRONOT("Baju Astronot", 250, outfit = true, theme = Theme.ANGKASA),
    BLANGKON("Blangkon", 220, hat = true, theme = Theme.NUSANTARA),
    BAJU_BATIK("Baju Batik", 260, outfit = true, theme = Theme.NUSANTARA),
    TOPI_PELAUT("Topi Pelaut", 230, hat = true, theme = Theme.LAUT),
    BAJU_SELAM("Baju Selam", 270, outfit = true, theme = Theme.LAUT),
    TOPI_CUPCAKE("Topi Cupcake", 250, hat = true, theme = Theme.PERMEN),
    BAJU_PERMEN("Baju Permen", 280, outfit = true, theme = Theme.PERMEN),
}

/** A moment kept in the photo album. */
data class Photo(
    val title: String,
    val species: Species,
    val stage: Stage,
    val form: Form,
    val day: Int,
    val time: Long,
)

data class Memory(
    val name: String,
    val species: Species,
    val form: Form,
    val trait: Trait,
    val days: Int,
    val destination: String,
    val dream: Dream? = null,        // v21: the pet's dream, and whether it came true
    val dreamDone: Boolean = false,
)

/**
 * The whole saved game. Mutable on purpose: the UI holds it in a
 * neverEqualPolicy state and reassigns it after each change.
 */
class Game {
    // pet identity
    var name: String = "Mochi"
    var species: Species = Species.KUCING
    var trait: Trait = Trait.CERIA
    var eggRarity: Rarity = Rarity.BIASA      // pattern shown on the egg (a hint)
    var stage: Stage = Stage.TELUR
    var form: Form = Form.BIASA
    var ageMinutes: Long = 0

    // stats, 0..100
    var hunger: Double = 80.0   // 100 = kenyang
    var happy: Double = 80.0
    var energy: Double = 100.0
    var clean: Double = 100.0
    var health: Double = 100.0

    var poops: Int = 0
    var poopTimer: Int = 0      // awake minutes since last poop
    var sick: Boolean = false
    var asleep: Boolean = false

    // history that decides the adult form
    var careMistakes: Int = 0
    var meals: Int = 0
    var snacks: Int = 0
    var runawayCount: Int = 0
    var neglectMinutes: Int = 0

    var runaway: Boolean = false
    var retired: Boolean = false   // waiting for the player to see the farewell

    var lastUpdate: Long = System.currentTimeMillis()
    /** The latest news. Each new message pops up for a moment in the middle of the screen. */
    var message: String = "Sebuah telur misterius terdampar di pantai..."
        set(value) {
            field = value
            messageSeq++
        }
    var messageSeq: Int = 0                   // not saved: counts messages so the same text can pop up again

    // collection across generations
    val memories: MutableList<Memory> = mutableListOf()
    val discovered: MutableSet<String> = mutableSetOf()   // "KUCING:BINTANG"
    var generation: Int = 1
    var bestCatch: Int = 0
    var bestJump: Int = 0

    // economy (v2)
    var coins: Int = 30
    val owned: MutableSet<Accessory> = mutableSetOf()
    var equipped: Accessory? = null
    var lastGiftDay: Int = -1          // yyyymmdd of the last daily gift

    // room (v3)
    val ownedDecor: MutableSet<Decor> = mutableSetOf()
    val placedDecor: MutableSet<Decor> = mutableSetOf()

    // garden, trips, achievements, sound (v4)
    val pantry: MutableMap<Food, Int> = mutableMapOf()
    val plots: List<Plot> = List(Engine.MAX_PLOTS) { Plot() }
    var plotsOwned: Int = 3
    var exploring: Place? = null
    var exploreLeft: Int = 0                 // old saves only (game minutes); v5 uses the times below
    var tripEndsAt: Long = 0                 // real time the pet comes home
    var tripLength: Long = 0                 // real length of the trip in ms, for the progress bar
    val unlocked: MutableSet<Achievement> = mutableSetOf()
    val claimed: MutableSet<Achievement> = mutableSetOf()   // reward collected
    var totalMeals: Int = 0
    var totalBaths: Int = 0
    var gamesPlayed: Int = 0
    var harvests: Int = 0
    var trips: Int = 0
    var bestGuess: Int = 0
    var loyalRetired: Boolean = false

    // cooking, selling, new games (v5)
    var cooks: Int = 0
    var sold: Int = 0
    var bestLines: Int = 0
    var bestCardMoves: Int = 0               // fewest moves to finish Kartu Kembar, 0 = never finished
    var bestCrab: Int = 0

    // market, shop, recipes, missions, wishes (v6)
    val stall: List<StallSlot> = List(Engine.STALL_SLOTS) { StallSlot() }
    val recipes: MutableSet<Recipe> = Recipe.entries.filter { it.starter }.toMutableSet()
    var stallSales: Int = 0
    var groceries: Int = 0
    var planted: Int = 0
    var missionDay: Int = -1
    val missions: MutableList<Mission> = mutableListOf()
    val missionBase: IntArray = IntArray(3)
    val missionClaimed: BooleanArray = BooleanArray(3)
    var missionBonus: Boolean = false
    var missionsDone: Int = 0
    var wish: Food? = null
    var wishLeft: Int = 0                    // game minutes before the wish is forgotten
    var wishCooldown: Int = 90               // game minutes until the next wish
    var wishesDone: Int = 0

    // v7: player level, outfits, daily streak, surprises, album
    var xp: Int = 0
    var levelPaid: Int = 1                   // highest level whose reward was given
    var outfit: Accessory? = null
    var streak: Int = 0
    val themeSets: MutableSet<Theme> = mutableSetOf()
    var giftBox: Boolean = false
    var giftTimer: Int = 240                 // game minutes until the next surprise box
    val album: MutableList<Photo> = mutableListOf()
    var birthdayDone: Boolean = false
    var bestFish: Int = 0
    var bestRush: Int = 0
    var merchantDay: Int = 0                 // day (yyyymmdd) of merchantSold
    val merchantSold: MutableSet<String> = mutableSetOf()
    var lastLevelUp: Int = 0                 // shown once by the UI, not saved

    // v9: fridge, cooking that takes time, supermarket stock
    var fridgeLevel: Int = 0
    var cookFood: Food? = null               // what will come out of the pot
    var cookCount: Int = 0
    var cookRecipe: Recipe? = null           // null = it comes out burnt
    var cookMixed: Boolean = false           // made in Racik: the result is a surprise until done
    var cookEndsAt: Long = 0
    var cookLength: Long = 0
    val cookUsed: MutableMap<Food, Int> = mutableMapOf()   // what went into the pot, given back on cancel
    var superDay: Int = 0                    // day (yyyymmdd) of superBought
    val superBought: MutableMap<Food, Int> = mutableMapOf()

    // v10: library
    val booksOwned: MutableSet<Book> = mutableSetOf()
    val booksRead: MutableSet<Book> = mutableSetOf()
    val quizPerfect: MutableSet<Book> = mutableSetOf()
    val bookmarks: MutableMap<Book, Int> = mutableMapOf()   // page to open the book at
    var readTimes: Int = 0
    var rereadDay: Int = 0                    // v19: day of [rereadToday]
    val rereadToday: MutableSet<Book> = mutableSetOf()       // books whose re-read reward was taken today
    val endings: MutableSet<String> = mutableSetOf()          // "BOOK:node" endings found in Pilih Cerita books
    var seasonHarvests: Int = 0

    // v11: visiting a friend's house
    var visitName: String = ""                // the friend the pet is visiting (or visited last)
    var visitCode: String = ""
    var visitDay: Long = 0                    // local day of [visitedToday]
    val visitedToday: MutableSet<String> = mutableSetOf()   // friend codes visited today
    var visits: Int = 0
    val guestsSeen: MutableSet<String> = mutableSetOf()     // guest visits already welcomed here

    // v13: one guest at a time, several visits a day, theme music
    var hostUntil: Long = 0                   // a friend's pet plays here until then: nobody may leave or come
    val visitCount: MutableMap<String, Int> = mutableMapOf()   // friend code -> visits on [visitDay]
    var music: String = ""                    // chosen background music: "" = default, or a Theme name
    var visitHearts: Int = 0                  // closeness with the friend being visited (bigger present)
    var twoStepCooks: Int = 0                 // dishes cooked from a cooked base (bread, rice, spice paste...)
    var bestHearts: Int = 0                   // most hearts with any friend (for an achievement)

    // v14: riddle wish, pet tastes, food quiz, news, notifications, cloud backup
    var riddle: Food? = null                  // today's "Teka-teki Rasa" dish (guess it from clues)
    var riddleDay: Int = 0
    var riddleHints: Int = 0                  // clues shown so far
    var riddleDone: Boolean = false
    var riddlesSolved: Int = 0
    val tasteKnown: MutableSet<Food> = mutableSetOf()       // foods the pet showed it loves or dislikes
    val cookedDishes: MutableSet<Food> = mutableSetOf()     // every dish cooked at least once (Peta Nusantara)
    var foodQuizDay: Int = 0                  // day the food quiz reward was last taken
    var foodQuizzes: Int = 0
    var seenNews: String = ""                 // last "Apa yang baru" shown
    var tutorialDone: Boolean = false         // first-start guide ("Cara main") seen; old saves count as seen
    val notifyOff: MutableSet<NotifyKind> = mutableSetOf()
    var backupKey: String = ""                // secret key of the cloud backup
    var backupAt: Long = 0

    // v21: the pet's dream and diary (see DreamRules); all reset with each new egg
    var dream: Dream? = null
    var dreamBase: Int = 0                    // counter value when the dream started
    var dreamDone: Boolean = false
    val petDishes: MutableSet<Food> = mutableSetOf()       // dishes this pet ate
    val petPlaces: MutableSet<Place> = mutableSetOf()      // trips this pet made
    val petTastes: MutableSet<Food> = mutableSetOf()       // tastes this pet showed
    val petDecor: MutableSet<Decor> = mutableSetOf()       // bedroom decorations placed for this pet
    var diaryDay: Int = 0                     // pet day of [diaryToday]
    val diaryToday: MutableList<String> = mutableListOf()  // today's lines so far
    var diaryFact: String = ""                // today's fun fact
    val diary: MutableList<String> = mutableListOf()       // finished pages, oldest first

    var soundOn: Boolean = true
    var musicOn: Boolean = true

    /** Test mode: one real minute counts as one hour. */
    var fastMode: Boolean = false

    val stageEndsAtMinutes: Long
        get() = when (stage) {
            Stage.TELUR -> Engine.HATCH_MIN
            Stage.BAYI -> Engine.BABY_END
            Stage.ANAK -> Engine.CHILD_END
            Stage.REMAJA -> Engine.TEEN_END
            Stage.DEWASA -> Engine.ADULT_END
        }
}
