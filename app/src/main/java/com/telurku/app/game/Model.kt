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
}

/** Style sets in the shop. Each item is bought on its own; a full set gives a bonus. */
enum class Theme(val label: String, val level: Int, val desc: String) {
    KLASIK("Klasik", 2, "Rumah tempo dulu"),
    TROPIS("Tropis", 3, "Pantai dan pulau"),
    KERAJAAN("Kerajaan", 4, "Kastil dan ksatria"),
    MASA_DEPAN("Masa Depan", 5, "Robot dan neon"),
    ANGKASA("Angkasa", 6, "Bintang dan roket"),
}

/** Room decorations. Walls and rugs: one at a time. Furniture and kitchen items: any number. */
enum class Decor(val label: String, val slot: DecorSlot, val price: Int, val desc: String, val theme: Theme? = null) {
    DINDING_BIRU("Dinding Biru Langit", DecorSlot.DINDING, 40, "Dinding biru muda yang sejuk."),
    DINDING_HIJAU("Dinding Hijau Daun", DecorSlot.DINDING, 40, "Dinding hijau yang segar."),
    DINDING_BINTANG("Dinding Bintang", DecorSlot.DINDING, 70, "Dinding malam penuh bintang."),
    KARPET_BIRU("Karpet Biru", DecorSlot.KARPET, 30, "Karpet biru lembut."),
    KARPET_PELANGI("Karpet Pelangi", DecorSlot.KARPET, 60, "Karpet warna-warni."),
    KASUR("Kasur Empuk", DecorSlot.PERABOT, 80, "Pet tidur di kasur. Energi pulih lebih cepat."),
    TANAMAN("Pot Tanaman", DecorSlot.PERABOT, 50, "Kamar lebih segar: kotor lebih lambat."),
    BOLA("Bola Mainan", DecorSlot.PERABOT, 40, "Rasa senang turun lebih lambat."),
    LAMPU("Lampu Dinding", DecorSlot.PERABOT, 45, "Lampu hangat yang menyala di malam hari."),
    RAK_BUKU("Rak Buku", DecorSlot.PERABOT, 55, "Rak penuh buku cerita warna-warni."),
    LUKISAN("Lukisan Pantai", DecorSlot.PERABOT, 45, "Lukisan laut di dinding kamar."),
    AKUARIUM("Akuarium", DecorSlot.PERABOT, 90, "Ikan kecil berenang. Senang turun lebih lambat."),
    KULKAS("Kulkas Besar", DecorSlot.DAPUR, 60, "Kulkas muat 10 lagi."),
    RAK_BUMBU("Rak Bumbu", DecorSlot.DAPUR, 35, "Toples bumbu warna-warni."),
    JAM_DINDING("Jam Dinding", DecorSlot.DAPUR, 40, "Jam bulat yang jarumnya bergerak."),
    LAMPU_GANTUNG("Lampu Gantung", DecorSlot.DAPUR, 50, "Lampu hangat di atas kompor."),
    TIRAI("Tirai Kotak-kotak", DecorSlot.DAPUR, 30, "Tirai merah putih di jendela dapur."),
    POT_KEMANGI("Pot Kemangi", DecorSlot.DAPUR, 25, "Tanaman kecil di jendela dapur."),
    DINDING_KLASIK("Wallpaper Klasik", DecorSlot.DINDING, 70, "Wallpaper merah anggur bermotif.", Theme.KLASIK),
    KARPET_PERSIA("Karpet Persia", DecorSlot.KARPET, 80, "Karpet bermotif tua.", Theme.KLASIK),
    GRAMOFON("Gramofon", DecorSlot.PERABOT, 110, "Memutar lagu lama.", Theme.KLASIK),
    TEKO_ANTIK("Teko Antik", DecorSlot.DAPUR, 60, "Teko tembaga di meja dapur.", Theme.KLASIK),
    DINDING_BAMBU("Dinding Bambu", DecorSlot.DINDING, 70, "Dinding anyaman bambu.", Theme.TROPIS),
    TIKAR_PANDAN("Tikar Pandan", DecorSlot.KARPET, 60, "Tikar anyaman yang sejuk.", Theme.TROPIS),
    PAPAN_SELANCAR("Papan Selancar", DecorSlot.PERABOT, 100, "Siap ke pantai!", Theme.TROPIS),
    KERANJANG_BUAH("Keranjang Buah", DecorSlot.DAPUR, 55, "Buah segar di jendela.", Theme.TROPIS),
    DINDING_BATU("Dinding Kastil", DecorSlot.DINDING, 90, "Batu kastil yang kokoh.", Theme.KERAJAAN),
    KARPET_MERAH("Karpet Kerajaan", DecorSlot.KARPET, 90, "Karpet merah bertepi emas.", Theme.KERAJAAN),
    PERISAI("Perisai dan Pedang", DecorSlot.PERABOT, 130, "Hiasan dinding ksatria.", Theme.KERAJAAN),
    OBOR("Obor Dinding", DecorSlot.DAPUR, 70, "Api kecil yang berkedip.", Theme.KERAJAAN),
    DINDING_NEON("Dinding Neon", DecorSlot.DINDING, 110, "Garis neon yang menyala.", Theme.MASA_DEPAN),
    LANTAI_HOLO("Karpet Hologram", DecorSlot.KARPET, 110, "Berkilau berganti warna.", Theme.MASA_DEPAN),
    ROBOT_MINI("Robot Mini", DecorSlot.PERABOT, 150, "Robot kecil yang mondar-mandir.", Theme.MASA_DEPAN),
    LAYAR_HOLO("Layar Hologram", DecorSlot.DAPUR, 90, "Layar resep melayang.", Theme.MASA_DEPAN),
    DINDING_GALAKSI("Dinding Galaksi", DecorSlot.DINDING, 130, "Galaksi ungu berkilau.", Theme.ANGKASA),
    KARPET_BULAN("Karpet Bulan", DecorSlot.KARPET, 120, "Permukaan bulan berkawah.", Theme.ANGKASA),
    ROKET_MAINAN("Roket Gantung", DecorSlot.PERABOT, 160, "Roket kecil tergantung.", Theme.ANGKASA),
    LAMPU_PLANET("Lampu Planet", DecorSlot.DAPUR, 100, "Planet bercincin bercahaya.", Theme.ANGKASA),
    // v9: front yard, sold at the supermarket
    RUMAH_BURUNG("Rumah Burung", DecorSlot.HALAMAN, 45, "Burung kecil mampir."),
    LAMPU_TAMAN("Lampu Taman", DecorSlot.HALAMAN, 50, "Menyala di malam hari."),
    BANGKU_TAMAN("Bangku Taman", DecorSlot.HALAMAN, 55, "Tempat duduk santai."),
    BUNGA_MATAHARI("Bunga Matahari", DecorSlot.HALAMAN, 40, "Bunga kuning tinggi."),
    KOLAM_IKAN("Kolam Ikan", DecorSlot.HALAMAN, 90, "Ikan oranye berenang."),
    AIR_MANCUR("Air Mancur", DecorSlot.HALAMAN, 110, "Air memancar terus."),
    KINCIR("Kincir Angin", DecorSlot.HALAMAN, 35, "Berputar kena angin."),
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
    PERKEDEL("Perkedel Kentang", FoodKind.DISH, 0, 50, 18, 6, sell = 18),
    PUDING("Puding Stroberi", FoodKind.DISH, 0, 18, 35, 4, snack = true, sell = 18),
    SALAD("Salad Kebun", FoodKind.DISH, 0, 45, 25, 15, sell = 20),
    NASI_GORENG("Nasi Goreng Sayur", FoodKind.DISH, 0, 60, 22, 8, sell = 24),
    TELUR_DADAR("Telur Dadar", FoodKind.DISH, 0, 30, 10, 5, sell = 9),
    KUE_COKELAT("Kue Cokelat", FoodKind.DISH, 0, 20, 40, 0, snack = true, sell = 28),
    PANCAKE("Pancake Stroberi", FoodKind.DISH, 0, 35, 30, 4, sell = 26),
    MIE_GORENG("Mie Goreng", FoodKind.DISH, 0, 55, 20, 3, sell = 20),
    SUP_TOMAT("Sup Tomat", FoodKind.DISH, 0, 38, 14, 12, sell = 14),
    KENTANG_KEJU("Kentang Keju", FoodKind.DISH, 0, 45, 24, 4, sell = 20),
    PIZZA("Pizza Mini", FoodKind.DISH, 0, 50, 30, 5, sell = 30),
    SUSU_COKELAT("Susu Cokelat", FoodKind.DISH, 0, 10, 28, 3, snack = true, sell = 14),
    JUS_STROBERI("Jus Stroberi", FoodKind.DISH, 0, 8, 22, 6, sell = 10),
    BUBUR_JAGUNG("Bubur Jagung", FoodKind.DISH, 0, 40, 22, 6, sell = 18),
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
    TERONG_BALADO("Terong Balado", FoodKind.DISH, 0, 40, 16, 8, sell = 16),
    CAPCAY("Capcay", FoodKind.DISH, 0, 48, 18, 14, sell = 22),
    ACAR_TIMUN("Acar Timun", FoodKind.DISH, 0, 15, 12, 10, sell = 10),
    CHIKURO("Chikuro", FoodKind.DISH, 0, 55, 35, 4, sell = 34),
    ES_PISANG_IJO("Es Pisang Ijo", FoodKind.DISH, 0, 25, 40, 4, snack = true, sell = 30),
    DIMSUM("Dimsum", FoodKind.DISH, 0, 50, 32, 6, sell = 36),
    MARTABAK("Martabak Manis", FoodKind.DISH, 0, 45, 40, 0, snack = true, sell = 34),
    TAKOYAKI("Takoyaki", FoodKind.DISH, 0, 42, 30, 5, sell = 30),
    MOCHI("Mochi Stroberi", FoodKind.DISH, 0, 15, 38, 3, snack = true, sell = 24),
    KOLAK_LABU("Kolak Labu", FoodKind.DISH, 0, 35, 30, 8, sell = 26),
    GADO_GADO("Gado-gado", FoodKind.DISH, 0, 55, 25, 16, sell = 32);

    /** Paid with coins at feeding time when there is none in the pantry. */
    val buyable: Boolean get() = kind == FoodKind.FEED
    val dish: Boolean get() = kind == FoodKind.DISH
    val ingredient: Boolean get() = kind == FoodKind.CROP || kind == FoodKind.GROCERY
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
    NASI_GORENG(Food.NASI_GORENG, mapOf(Food.WORTEL to 1, Food.JAGUNG to 1, Food.TELUR to 1, Food.BAWANG to 1), false, "Empat bahan: dua dari kebun, dua dari supermarket."),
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
    TERONG_BALADO(Food.TERONG_BALADO, mapOf(Food.TERONG to 1, Food.CABAI to 1, Food.BAWANG to 1), false, "Sayur ungu yang pedas."),
    CAPCAY(Food.CAPCAY, mapOf(Food.KUBIS to 1, Food.WORTEL to 1, Food.BUNCIS to 1, Food.BAWANG to 1), false, "Tiga sayur kebun dan bumbu."),
    ACAR_TIMUN(Food.ACAR_TIMUN, mapOf(Food.TIMUN to 1, Food.WORTEL to 1, Food.GULA to 1), false, "Sayur hijau, oranye, manis."),
    CHIKURO(Food.CHIKURO, mapOf(Food.AYAM to 1, Food.TEPUNG to 1, Food.BUNCIS to 1), false, "Ayam digulung, ada sayur hijau.", true),
    ES_PISANG_IJO(Food.ES_PISANG_IJO, mapOf(Food.PISANG to 1, Food.TEPUNG to 1, Food.SUSU to 1, Food.GULA to 1), false, "Buah kuning dibungkus adonan.", true),
    DIMSUM(Food.DIMSUM, mapOf(Food.AYAM to 1, Food.UDANG to 1, Food.TEPUNG to 1, Food.WORTEL to 1), false, "Ayam, udang, kulit, sayur oranye.", true),
    MARTABAK(Food.MARTABAK, mapOf(Food.TEPUNG to 1, Food.TELUR to 1, Food.COKELAT to 1, Food.KEJU to 1), false, "Adonan, cokelat, dan keju.", true),
    TAKOYAKI(Food.TAKOYAKI, mapOf(Food.TEPUNG to 1, Food.TELUR to 1, Food.UDANG to 1), false, "Bola adonan isi laut.", true),
    MOCHI(Food.MOCHI, mapOf(Food.TEPUNG to 1, Food.GULA to 1, Food.STROBERI to 1), false, "Kenyal, manis, buah merah.", true),
    KOLAK_LABU(Food.KOLAK_LABU, mapOf(Food.LABU to 1, Food.PISANG to 1, Food.GULA to 1), false, "Labu, pisang, manis.", true),
    GADO_GADO(Food.GADO_GADO, mapOf(Food.KUBIS to 1, Food.TIMUN to 1, Food.KENTANG to 1, Food.TELUR to 1), false, "Tiga sayur dan telur.", true),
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
    JAGUNG("Jagung", 6, 45, 3, Food.JAGUNG),
    STROBERI("Stroberi", 10, 90, 3, Food.STROBERI),
    TOMAT("Tomat", 4, 30, 2, Food.TOMAT, 2, Season.KEMARAU),
    KENTANG("Kentang", 7, 60, 3, Food.KENTANG, 3),
    BAYAM("Bayam", 3, 25, 3, Food.BAYAM, season = Season.HUJAN),
    TIMUN("Timun", 4, 30, 3, Food.TIMUN, season = Season.HUJAN),
    CABAI("Cabai", 4, 35, 3, Food.CABAI, 2, Season.KEMARAU),
    BUNCIS("Buncis", 4, 40, 3, Food.BUNCIS, 2, Season.KEMARAU),
    TERONG("Terong", 5, 50, 2, Food.TERONG, 2, Season.KEMARAU),
    KUBIS("Kubis", 6, 60, 2, Food.KUBIS, 3, Season.HUJAN),
    LABU("Labu", 9, 100, 2, Food.LABU, 4, Season.HUJAN),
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
    PITA("Pita", 30),
    BUNGA("Bunga Telinga", 30),
    DASI_KUPU("Dasi Kupu-kupu", 35),
    LONCENG("Kalung Lonceng", 40),
    TOPI_PESTA("Topi Pesta", 40, hat = true),
    SYAL("Syal", 45),
    KACAMATA("Kacamata", 50),
    KACAMATA_HITAM("Kacamata Hitam", 55),
    BARET("Baret Pelukis", 60, hat = true),
    MAHKOTA_BUNGA("Mahkota Bunga", 60, hat = true),
    TOPI_SANTA("Topi Santa", 70, hat = true),
    HEADPHONE("Headphone", 75, hat = true),
    TOPI_PENYIHIR("Topi Penyihir", 80, hat = true),
    TOPI_KOBOI("Topi Koboi", 90, hat = true),
    MAHKOTA_EMAS("Mahkota Emas", 150, hat = true),
    TOPI_BOWLER("Topi Bundar", 70, hat = true, theme = Theme.KLASIK),
    JAS_KLASIK("Jas Klasik", 90, outfit = true, theme = Theme.KLASIK),
    TOPI_JERAMI("Topi Jerami", 70, hat = true, theme = Theme.TROPIS),
    BAJU_PANTAI("Kemeja Pantai", 85, outfit = true, theme = Theme.TROPIS),
    HELM_KSATRIA("Helm Ksatria", 100, hat = true, theme = Theme.KERAJAAN),
    ZIRAH("Baju Zirah", 120, outfit = true, theme = Theme.KERAJAAN),
    VISOR("Kacamata Neon", 110, theme = Theme.MASA_DEPAN),
    BAJU_ROBOT("Baju Robot", 130, outfit = true, theme = Theme.MASA_DEPAN),
    HELM_ASTRONOT("Helm Astronot", 140, hat = true, theme = Theme.ANGKASA),
    BAJU_ASTRONOT("Baju Astronot", 150, outfit = true, theme = Theme.ANGKASA),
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
    var message: String = "Sebuah telur misterius terdampar di pantai..."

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
    val endings: MutableSet<String> = mutableSetOf()          // "BOOK:node" endings found in Pilih Cerita books
    var seasonHarvests: Int = 0

    // v11: visiting a friend's house
    var visitName: String = ""                // the friend the pet is visiting (or visited last)
    var visitCode: String = ""
    var visitDay: Long = 0                    // local day of [visitedToday]
    val visitedToday: MutableSet<String> = mutableSetOf()   // friend codes visited today
    var visits: Int = 0
    val guestsSeen: MutableSet<String> = mutableSetOf()     // guest visits already welcomed here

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
