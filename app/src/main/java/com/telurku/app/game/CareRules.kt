package com.telurku.app.game

import kotlin.math.max

/** Looking after the pet: feeding, bathing, sweeping, sleep, medicine and its name. */
internal object CareRules {

    /** True (with a message when it is a trip) when the pet cannot be looked after now. */
    fun busy(g: Game): Boolean {
        if (g.exploring != null) {
            g.message = "${g.name} sedang ${TripRules.awayText(g)}."
            return true
        }
        return g.stage == Stage.TELUR || g.runaway || g.retired
    }

    /** Keeps every stat between 0 and 100. */
    fun clamp(g: Game) {
        g.hunger = g.hunger.coerceIn(0.0, 100.0)
        g.happy = g.happy.coerceIn(0.0, 100.0)
        g.energy = g.energy.coerceIn(0.0, 100.0)
        g.clean = g.clean.coerceIn(0.0, 100.0)
        g.health = g.health.coerceIn(0.0, 100.0)
    }

    fun feed(g: Game, food: Food): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        if (!food.edible) { g.message = "${food.label} harus dimasak dulu di dapur."; return false }
        val full = if (food.snack) 98 else 95
        if (g.hunger >= full) { g.message = "${g.name} sudah kenyang!"; return false }
        if (PantryRules.stock(g, food) > 0) {
            PantryRules.take(g, food, 1)
        } else if (food.buyable) {
            if (g.coins < food.price) { g.message = "Koinnya kurang. ${food.label} harganya ${food.price} koin."; return false }
            g.coins -= food.price
        } else {
            g.message = "Stok ${food.label} habis."
            return false
        }
        g.totalMeals++
        // food you cooked yourself is worth more than bought food
        Meta.addXp(g, if (food.dish) 5 else 2)
        g.hunger += food.hunger
        g.happy += food.happy + (if (g.trait == Trait.RAKUS) 6 else 0) + (if (food.dish) 5 else 0)
        g.health += food.health
        if (food.snack) g.snacks++ else g.meals++
        val liked = TasteRules.taste(g, food)
        if (liked != 0) g.tasteKnown.add(food)
        DreamRules.ate(g, food, liked)
        g.happy += if (liked > 0) 10 else if (liked < 0) -5 else 0
        g.message = when (food) {
            Food.NASI -> "Nyam nyam! ${g.name} makan nasi."
            Food.BUAH -> "Segar! ${g.name} makan buah."
            Food.IKAN -> "Ikan bakar! ${g.name} kenyang sekali."
            Food.KUE -> "Kue! ${g.name} senang sekali."
            Food.ES_KRIM -> "Es krim! ${g.name} kegirangan."
            Food.GOSONG -> "Hmm... gosong. ${g.name} memaksakan diri makan."
            else -> if (food.dish) "${food.label} buatanmu! ${g.name} makan dengan lahap." else "${g.name} makan ${food.label}."
        }
        if (liked > 0) g.message = "${food.label} favorit ${g.name}! Senang sekali."
        if (liked < 0) g.message = "${g.name} kurang suka ${food.label}..."
        if (g.riddle == food && !g.riddleDone) {
            g.riddleDone = true
            g.riddlesSolved++
            g.coins += Engine.RIDDLE_COINS
            g.happy += 20
            Meta.addXp(g, 15)
            g.message = "Tebakanmu benar: ${food.label}! +${Engine.RIDDLE_COINS} koin"
        }
        if (g.wish == food) {
            g.wish = null
            g.wishCooldown = 150
            g.wishesDone++
            DreamRules.note(g, "Keinginanku dipenuhi!")
            g.coins += Engine.WISH_COINS
            g.happy += 15
            g.message = "Hore, ${food.label}! Keinginan ${g.name} terpenuhi. +${Engine.WISH_COINS} koin"
        }
        clamp(g)
        return true
    }

    fun bathe(g: Game): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        g.clean = 100.0
        g.totalBaths++
        Meta.addXp(g, 3)
        g.happy += if (g.trait == Trait.JOROK) -3 else 6
        DreamRules.note(g, if (g.trait == Trait.JOROK) "Aku dimandikan... brr!" else "Aku mandi. Wangi!")
        clamp(g)
        g.message = "${g.name} sudah bersih, kering, dan wangi!"
        return true
    }

    /** Can the bath start now? Sets a message when not. */
    fun canBathe(g: Game): Boolean {
        if (busy(g)) return false
        if (g.asleep) { g.message = "Ssst... ${g.name} sedang tidur."; return false }
        if (g.clean >= 90) { g.message = "${g.name} masih bersih, belum perlu mandi."; return false }
        return true
    }

    /** Sweeps one poop off the bedroom floor. */
    fun cleanPoop(g: Game): Boolean {
        if (g.poops <= 0) return false
        g.poops--
        Meta.addXp(g, 1)
        g.clean += 8
        clamp(g)
        g.message = if (g.poops == 0) "Lantai kamar bersih lagi!" else "Satu dibersihkan. Masih ada ${g.poops}."
        return true
    }

    fun toggleSleep(g: Game): Boolean {
        if (busy(g)) return false
        g.asleep = !g.asleep
        g.message = if (g.asleep) "Lampu dimatikan. Selamat tidur, ${g.name}." else "Lampu dinyalakan. ${g.name} bangun."
        return true
    }

    fun medicine(g: Game): Boolean {
        if (busy(g)) return false
        if (!g.sick) { g.message = "${g.name} sehat, tidak perlu obat."; return false }
        g.sick = false
        g.health = max(g.health, 60.0)
        g.happy -= 10
        clamp(g)
        DreamRules.note(g, "Aku sakit, minum obat pahit.")
        g.message = "Obatnya pahit, tapi ${g.name} sudah sembuh! Jaga makan dan kebersihannya, ya."
        return true
    }

    fun rename(g: Game, newName: String): Boolean {
        val n = newName.trim().split(' ').filter { it.isNotEmpty() }.joinToString(" ")
        if (n.isEmpty()) { g.message = "Namanya tidak boleh kosong."; return false }
        if (n.length > Engine.NAME_MAX) { g.message = "Nama maksimal ${Engine.NAME_MAX} huruf."; return false }
        val old = g.name
        g.name = n
        g.message = if (old == n) "Namanya tetap $n." else "Mulai sekarang $old dipanggil $n!"
        return true
    }
}
