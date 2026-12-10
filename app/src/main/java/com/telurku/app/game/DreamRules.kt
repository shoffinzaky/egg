package com.telurku.app.game

/**
 * v21: every pet hatches with one dream, picked by its trait. Reaching it during the pet's life is
 * the thing to strive for; nothing bad happens when it is not reached. [trait] null = special.
 * [needs]: the dream is only picked once that part of the game is open.
 */
enum class Dream(
    val label: String,
    val wish: String,
    val goal: Int,
    val unit: String,
    val thanks: String,
    val trait: Trait?,
    val needs: Feature? = null,
) {
    PENCICIP("Pencicip Ulung", "Aku ingin mencicipi banyak masakan!", 8, "masakan",
        "Terima kasih sudah memberiku makanan enak setiap hari.", Trait.RAKUS),
    KOKI("Koki Kecil", "Aku ingin lihat kamu masak terus!", 10, "kali masak",
        "Masakanmu yang terbaik!", Trait.RAKUS),
    PENJELAJAH("Penjelajah", "Aku ingin ke pantai, hutan, dan gunung!", 3, "tempat",
        "Petualangan kita seru sekali!", Trait.CERIA, Feature.JALAN),
    JUARA_MAIN("Juara Main", "Ayo main sampai puas!", 15, "game",
        "Main bersamamu paling seru!", Trait.CERIA),
    KAMAR_IMPIAN("Kamar Impian", "Aku ingin kamar paling nyaman.", 4, "dekorasi",
        "Kamarku nyaman sekali. Terima kasih!", Trait.PEMALAS, Feature.GAYA),
    DONGENG("Pendengar Dongeng", "Bacakan aku cerita, ya.", 5, "buku",
        "Aku suka semua ceritamu.", Trait.PEMALAS, Feature.BUKU),
    DISAYANG("Disayang", "Penuhi keinginanku, ya!", 6, "keinginan",
        "Kamu selalu tahu yang aku mau.", Trait.MANJA),
    KENALI("Kenali Aku", "Tebak makanan kesukaanku!", 4, "selera",
        "Kamu kenal aku luar dalam!", Trait.MANJA),
    PETANI("Petani Lumpur", "Aku suka main tanah di kebun!", 10, "panen",
        "Kebun kita paling subur!", Trait.JOROK),
    WANGI("Wangi Sekali Saja", "Kali ini aku mau mandi... mungkin.", 10, "mandi",
        "Ternyata wangi itu enak juga.", Trait.JOROK),
    NUSANTARA("Keliling Nusantara", "Aku ingin rasa dari banyak daerah!", 5, "daerah",
        "Rasa Nusantara luar biasa!", null),
}

/** The pet's dream (pick, progress, came true) and its diary (one short page per day of its life). */
internal object DreamRules {
    const val COINS = 30
    const val HAPPY = 30.0
    /** Diary pages kept (a long time away adds a quiet page per day). */
    const val DIARY_PAGES = 20
    private const val LINES_PER_DAY = 4
    private val BEDROOM = setOf(DecorSlot.DINDING, DecorSlot.KARPET, DecorSlot.PERABOT)

    // ---------- the dream ----------

    private fun open(g: Game, d: Dream): Boolean = d.needs == null || Meta.open(g, d.needs)

    /** One of the two dreams of the pet's trait (only ones already open); the golden dragon has its own. */
    fun choose(g: Game): Dream {
        if (g.species == Species.NAGA_EMAS) return Dream.NUSANTARA
        return Dream.entries.filter { it.trait == g.trait && open(g, it) }.randomOrNull() ?: Dream.DISAYANG
    }

    /** Dreams counted from a game counter; the rest are counted in this pet's own sets. */
    private fun counter(g: Game, d: Dream): Int = when (d) {
        Dream.KOKI -> g.cooks
        Dream.JUARA_MAIN -> g.gamesPlayed
        Dream.DONGENG -> g.readTimes
        Dream.DISAYANG -> g.wishesDone
        Dream.PETANI -> g.harvests
        Dream.WANGI -> g.totalBaths
        else -> 0
    }

    /** A new dream, counted from now. */
    fun begin(g: Game) {
        val d = choose(g)
        g.dream = d
        g.dreamBase = counter(g, d)
        g.dreamDone = false
    }

    /** A pet already alive when this update came gets a dream counted from today. */
    fun ensure(g: Game) {
        if (g.dream != null || g.stage == Stage.TELUR || g.retired) return
        begin(g)
        g.diaryDay = day(g)
    }

    fun progress(g: Game): Int {
        val d = g.dream ?: return 0
        val n = when (d) {
            Dream.PENCICIP -> g.petDishes.size
            Dream.PENJELAJAH -> g.petPlaces.count { it != Place.RUMAH_TEMAN }
            Dream.KAMAR_IMPIAN -> g.petDecor.size
            Dream.KENALI -> g.petTastes.size
            Dream.NUSANTARA -> g.petDishes.mapNotNull { Facts.region(it) }.filter { !it.foreign }.distinct().size
            else -> counter(g, d) - g.dreamBase
        }
        return n.coerceIn(0, d.goal)
    }

    /** Called after every change. True the moment the dream comes true (once per pet). */
    fun check(g: Game): Boolean {
        val d = g.dream ?: return false
        if (g.dreamDone || g.retired || g.runaway || progress(g) < d.goal) return false
        g.dreamDone = true
        g.happy = (g.happy + HAPPY).coerceAtMost(100.0)
        g.coins += COINS
        Meta.snap(g, "Mimpi terwujud!")
        note(g, "Mimpiku terwujud! Terima kasih, ya!")
        g.message = "Mimpi ${g.name} terwujud: ${d.label}! +$COINS koin"
        return true
    }

    /** "Mimpi: 5/8 masakan" style line. */
    fun progressText(g: Game): String {
        val d = g.dream ?: return ""
        return if (g.dreamDone) "Mimpiku sudah terwujud!" else "Mimpiku: ${progress(g)}/${d.goal} ${d.unit}."
    }

    // ---------- what the pet did (counted for the dream and written in the diary) ----------

    fun ate(g: Game, f: Food, liked: Int) {
        if (f.dish) g.petDishes.add(f)
        if (liked != 0) g.petTastes.add(f)
        note(
            g, when {
                liked > 0 -> "Aku makan ${f.label}. Favoritku!"
                liked < 0 -> "Aku makan ${f.label}... kurang suka."
                f.dish -> "Aku makan ${f.label}. Enak!"
                else -> "Aku makan ${f.label}."
            }
        )
        fact(g, f)
    }

    fun went(g: Game, place: Place) {
        if (place != Place.RUMAH_TEMAN) g.petPlaces.add(place)
    }

    fun decorated(g: Game, d: Decor) {
        if (d.slot in BEDROOM && g.stage != Stage.TELUR) g.petDecor.add(d)
    }

    // ---------- diary ----------

    /** Day of the pet's life, 0 = the first day. */
    fun day(g: Game): Int = (g.ageMinutes / (24 * 60)).toInt()

    /** Adds one line to today's page (short, no repeats, the latest few kept). */
    fun note(g: Game, line: String) {
        if (g.stage == Stage.TELUR || line in g.diaryToday) return
        g.diaryToday.add(line)
        while (g.diaryToday.size > LINES_PER_DAY) g.diaryToday.removeAt(0)
    }

    /** Today's fun fact: where a dish comes from (the first one of the day). */
    fun fact(g: Game, f: Food) {
        if (g.diaryFact.isNotEmpty() || !f.dish) return
        val r = Facts.region(f)
        g.diaryFact = when {
            r != null -> "Katanya ${f.label} asalnya dari ${r.label}."
            Facts.widespread(f) -> "${f.label} ada di hampir seluruh Indonesia."
            else -> ""
        }
    }

    private fun page(g: Game, title: String, empty: String): String {
        val lines = mutableListOf(title)
        lines.addAll(g.diaryToday.ifEmpty { listOf(empty) })
        if (g.diaryFact.isNotEmpty()) lines.add(g.diaryFact)
        progressText(g).takeIf { it.isNotEmpty() }?.let { lines.add(it) }
        return lines.joinToString("\n")
    }

    /** Called every game minute: when a new day of the pet's life starts, yesterday's page is written. */
    fun stepDay(g: Game) {
        if (g.dream == null) return   // a pet from before v21: [ensure] starts its diary at today
        val today = day(g)
        while (g.diaryDay < today) {
            g.diary.add(page(g, "Hari ${g.diaryDay + 1}", "Hari ini sepi. Aku menunggumu..."))
            while (g.diary.size > DIARY_PAGES) g.diary.removeAt(0)
            g.diaryToday.clear()
            g.diaryFact = ""
            g.diaryDay++
        }
        if (g.diaryDay > today) g.diaryDay = today
    }

    /** Every page to show: the finished ones and today's so far (the last one). */
    fun pages(g: Game): List<String> =
        g.diary + page(g, "Hari ${day(g) + 1} (hari ini)", "Belum ada cerita hari ini.")

    /** A new egg: a new pet, a new dream and an empty diary. */
    fun reset(g: Game) {
        g.dream = null
        g.dreamBase = 0
        g.dreamDone = false
        g.petDishes.clear()
        g.petPlaces.clear()
        g.petTastes.clear()
        g.petDecor.clear()
        g.diaryDay = 0
        g.diaryToday.clear()
        g.diaryFact = ""
        g.diary.clear()
    }
}
