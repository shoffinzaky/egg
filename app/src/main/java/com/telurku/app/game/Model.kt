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
    KASUR("Kasur Empuk", DecorSlot.PERABOT, 80, "Tidur memulihkan energi lebih cepat."),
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

/** Food bought with coins at feeding time. Nasi is always free. */
enum class Food(
    val label: String,
    val price: Int,
    val hunger: Int,
    val happy: Int,
    val health: Int,
    val snack: Boolean,
) {
    NASI("Nasi", 0, 25, 2, 1, false),
    BUAH("Buah", 5, 15, 4, 6, false),
    IKAN("Ikan", 8, 35, 6, 2, false),
    KUE("Kue", 4, 10, 15, 0, true),
    ES_KRIM("Es Krim", 10, 5, 25, -2, true),
}

/** Wearable items. Bought once, kept across generations. */
enum class Accessory(val label: String, val price: Int) {
    PITA("Pita", 30),
    TOPI_PESTA("Topi Pesta", 40),
    SYAL("Syal", 45),
    KACAMATA("Kacamata", 50),
    MAHKOTA_BUNGA("Mahkota Bunga", 60),
    TOPI_PENYIHIR("Topi Penyihir", 80),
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
