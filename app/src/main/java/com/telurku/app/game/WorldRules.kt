package com.telurku.app.game

import java.util.Calendar
import kotlin.random.Random

/** The world around the pet: day and night, weather, seasons, holidays and day numbers. */
internal object WorldRules {

    fun isNight(hour: Int) = hour >= 22 || hour < 6

    fun nowHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    /** Weather changes every 3 hours; the same for a given time on every run. */
    fun weatherAt(time: Long): Weather {
        val block = time / (3L * 60 * 60 * 1000)
        val roll = Random(block * 7919 + 13).nextInt(10)
        // rainy season: rain 4 in 10; dry season: rain 1 in 10
        return if (seasonAt(time) == Season.HUJAN) {
            when (roll) {
                in 0..2 -> Weather.CERAH
                in 3..5 -> Weather.BERAWAN
                else -> Weather.HUJAN
            }
        } else {
            when (roll) {
                in 0..6 -> Weather.CERAH
                in 7..8 -> Weather.BERAWAN
                else -> Weather.HUJAN
            }
        }
    }

    /** Local day number; weeks counted from it start on Monday (1 Jan 1970 was a Thursday). */
    private fun weekDay(time: Long): Long {
        val offset = java.util.TimeZone.getDefault().getOffset(time)
        return (time + offset) / (24L * 60 * 60 * 1000) + 3
    }

    fun seasonAt(time: Long): Season =
        if ((weekDay(time) / Engine.SEASON_DAYS) % 2 == 0L) Season.HUJAN else Season.KEMARAU

    /** Days until the season changes (1 = it changes tomorrow). */
    fun seasonDaysLeft(time: Long): Int = (Engine.SEASON_DAYS - (weekDay(time) % Engine.SEASON_DAYS)).toInt()

    /** Extra harvest for a crop picked in its own season. */
    fun seasonBonus(c: Crop, time: Long): Int =
        if (c.season != null && c.season == seasonAt(time)) 1 else 0

    /** Today's special event, if any. Holidays win over the weekend. */
    fun eventAt(time: Long): GameEvent? {
        val c = Calendar.getInstance().apply { timeInMillis = time }
        val month = c.get(Calendar.MONTH) + 1
        val day = c.get(Calendar.DAY_OF_MONTH)
        val dow = c.get(Calendar.DAY_OF_WEEK)
        return when {
            month == 1 && day == 1 -> GameEvent.TAHUN_BARU
            month == 8 && day == 17 -> GameEvent.KEMERDEKAAN
            dow == Calendar.SATURDAY || dow == Calendar.SUNDAY -> GameEvent.AKHIR_PEKAN
            month == 12 -> GameEvent.LIBURAN
            else -> null
        }
    }

    /** "12:05" or "1:02:05". */
    fun clock(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds / 60) % 60
        val sec = seconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
    }

    /** Calendar day as a number like 20261210 (daily missions, riddle, supermarket stock, gift). */
    fun dayKey(now: Long): Int {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)
    }

    /** Days since 1970 in local time (friend visits per day). */
    fun localDay(now: Long): Long =
        (now + java.util.TimeZone.getDefault().getOffset(now)) / (24L * 60 * 60 * 1000)

    /** Speed of the game clock: 60x in the old fast mode, else 1. */
    fun speed(g: Game): Int = if (g.fastMode) Engine.FAST_FACTOR else 1
}
