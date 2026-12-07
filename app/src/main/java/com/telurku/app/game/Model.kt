package com.telurku.app.game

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

enum class DecorSlot { DINDING, KARPET, PERABOT }

/** Room decorations. Walls and rugs: one at a time. Furniture: any number, some with effects. */
enum class Decor(val label: String, val slot: DecorSlot, val price: Int, val desc: String) {
    DINDING_BIRU("Dinding Biru Langit", DecorSlot.DINDING, 40, "Dinding biru muda yang sejuk."),
    DINDING_HIJAU("Dinding Hijau Daun", DecorSlot.DINDING, 40, "Dinding hijau yang segar."),
    DINDING_BINTANG("Dinding Bintang", DecorSlot.DINDING, 70, "Dinding malam penuh bintang."),
    KARPET_BIRU("Karpet Biru", DecorSlot.KARPET, 30, "Karpet biru lembut."),
    KARPET_PELANGI("Karpet Pelangi", DecorSlot.KARPET, 60, "Karpet warna-warni."),
    KASUR("Kasur Empuk", DecorSlot.PERABOT, 80, "Tidur memulihkan energi jauh lebih cepat."),
    TANAMAN("Pot Tanaman", DecorSlot.PERABOT, 50, "Kamar lebih segar: kotor lebih lambat."),
    BOLA("Bola Mainan", DecorSlot.PERABOT, 40, "Rasa senang turun lebih lambat."),
    LAMPU("Lampu Dinding", DecorSlot.PERABOT, 45, "Lampu hangat yang menyala di malam hari."),
}

enum class Weather(val label: String) { CERAH("Cerah"), BERAWAN("Berawan"), HUJAN("Hujan") }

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

/**
 * Food. Buyable food is paid with coins at feeding time (Nasi is free).
 * Garden crops and cooked dishes are not sold in the shop: they wait in the pantry.
 * [sell] is what the shop pays for one (0 = cannot be sold).
 */
enum class Food(
    val label: String,
    val price: Int,
    val hunger: Int,
    val happy: Int,
    val health: Int,
    val snack: Boolean,
    val buyable: Boolean = true,
    val sell: Int = 0,
    val dish: Boolean = false,
) {
    NASI("Nasi", 0, 25, 2, 1, false),
    BUAH("Buah", 5, 15, 4, 6, false),
    IKAN("Ikan", 8, 35, 6, 2, false),
    KUE("Kue", 4, 10, 15, 0, true),
    ES_KRIM("Es Krim", 10, 5, 25, -2, true),
    WORTEL("Wortel", 0, 15, 4, 8, false, buyable = false, sell = 3),
    JAGUNG("Jagung", 0, 25, 6, 4, false, buyable = false, sell = 4),
    STROBERI("Stroberi", 0, 10, 14, 6, false, buyable = false, sell = 6),
    // cooked dishes (v5): each has its own fullness and happiness
    SUP_WORTEL("Sup Wortel", 0, 40, 12, 10, false, buyable = false, sell = 10, dish = true),
    JAGUNG_BAKAR("Jagung Bakar", 0, 32, 16, 3, false, buyable = false, sell = 8, dish = true),
    PERKEDEL("Perkedel Jagung", 0, 50, 18, 6, false, buyable = false, sell = 16, dish = true),
    PUDING("Puding Stroberi", 0, 18, 35, 4, true, buyable = false, sell = 15, dish = true),
    SALAD("Salad Kebun", 0, 45, 25, 15, false, buyable = false, sell = 18, dish = true),
    NASI_GORENG("Nasi Goreng Sayur", 0, 60, 22, 8, false, buyable = false, sell = 20, dish = true),
}

/** Cooking: pantry ingredients (and sometimes coins) become a dish in the pantry. */
enum class Recipe(val dish: Food, val needs: Map<Food, Int>, val coins: Int = 0) {
    SUP_WORTEL(Food.SUP_WORTEL, mapOf(Food.WORTEL to 2)),
    JAGUNG_BAKAR(Food.JAGUNG_BAKAR, mapOf(Food.JAGUNG to 1)),
    PUDING(Food.PUDING, mapOf(Food.STROBERI to 2)),
    PERKEDEL(Food.PERKEDEL, mapOf(Food.JAGUNG to 2, Food.WORTEL to 1)),
    SALAD(Food.SALAD, mapOf(Food.WORTEL to 1, Food.JAGUNG to 1, Food.STROBERI to 1)),
    NASI_GORENG(Food.NASI_GORENG, mapOf(Food.WORTEL to 1, Food.JAGUNG to 1), coins = 5),
}

/** Garden crops: seed price, real growing time in game minutes, harvest amount. */
enum class Crop(val label: String, val seedPrice: Int, val growMinutes: Int, val harvest: Int, val food: Food) {
    WORTEL("Wortel", 3, 2 * 60, 2, Food.WORTEL),
    JAGUNG("Jagung", 6, 4 * 60, 3, Food.JAGUNG),
    STROBERI("Stroberi", 10, 6 * 60, 3, Food.STROBERI),
}

/** One garden plot. [grown] counts game minutes of growth; watering makes it grow 1.5x faster. */
class Plot {
    var crop: Crop? = null
    var grown: Double = 0.0
    var watered: Boolean = false

    val ready: Boolean get() = crop?.let { grown >= it.growMinutes } ?: false
    val progress: Double get() = crop?.let { (grown / it.growMinutes).coerceIn(0.0, 1.0) } ?: 0.0
}

/** Places on Pulau Cangkang the pet can visit. Longer trips bring better finds. */
enum class Place(val label: String, val minutes: Int, val energy: Int, val desc: String) {
    PANTAI("Pantai", 30, 15, "Dekat. Sering ada koin dan ikan terdampar."),
    HUTAN("Hutan", 60, 25, "Banyak buah dan benih liar."),
    GUNUNG("Gunung", 120, 35, "Jauh dan melelahkan, tapi kadang ada harta langka."),
}

/** Achievements: unlocked once per save, each gives coins. */
enum class Achievement(val label: String, val desc: String, val reward: Int) {
    MENETAS("Halo Dunia", "Tetaskan telur pertamamu.", 10),
    RAJIN_MAKAN("Juru Masak", "Beri makan 50 kali.", 30),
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
    KAMAR_IMPIAN("Kamar Impian", "Miliki semua dekorasi.", 80),
    KOLEKTOR("Kolektor", "Temukan semua 6 jenis hewan.", 100),
    NAGA_EMAS("Legenda Emas", "Dapatkan Naga Emas.", 100),
    KOKI("Koki Cilik", "Masak 10 kali.", 30),
    PEDAGANG("Pedagang Pasar", "Jual 20 barang di toko.", 30),
    SUSUN_10("Ahli Susun", "Hapus 10 baris dalam satu permainan Susun Balok.", 40),
    KARTU("Ingatan Tajam", "Selesaikan Kartu Kembar dalam 12 langkah atau kurang.", 40),
    KEPITING_25("Pemburu Kepiting", "Ketuk 25 kepiting dalam satu permainan.", 40),
}

/** Wearable items. Bought once, kept across generations. [hat] items sit on the head. */
enum class Accessory(val label: String, val price: Int, val hat: Boolean = false) {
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
}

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
    val plots: List<Plot> = List(3) { Plot() }
    var exploring: Place? = null
    var exploreLeft: Int = 0                 // old saves only (game minutes); v5 uses the times below
    var tripEndsAt: Long = 0                 // real time the pet comes home
    var tripLength: Long = 0                 // real length of the trip in ms, for the progress bar
    val unlocked: MutableSet<Achievement> = mutableSetOf()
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
