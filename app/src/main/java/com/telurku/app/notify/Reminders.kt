package com.telurku.app.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.telurku.app.game.Engine
import com.telurku.app.game.Game
import com.telurku.app.game.NotifyKind
import com.telurku.app.game.Stage
import com.telurku.app.net.Social

/**
 * The periodic check runs at most every 15 minutes, and Android often delays it more. Things whose
 * time is known (a letter arriving, food done, a crop ripe, a sale, the pet coming home, the pet
 * getting hungry) get an alarm at that moment instead. The alarm only starts a check: [CareWorker]
 * looks at the real state and decides what to say, so a guess that is a bit off never sends a wrong message.
 */
object Reminders {
    private const val FIRST_CODE = 100
    private const val SLOTS = 10
    private const val MARGIN_MS = 20_000L
    private const val HORIZON_MS = 26L * 60 * 60 * 1000

    /** Real moments (ms) when something worth a notification should be true. */
    fun upcoming(g: Game, letters: List<Long>, now: Long = System.currentTimeMillis()): List<Long> {
        val out = mutableListOf<Long>()
        val factor = if (g.fastMode) Engine.FAST_FACTOR else 1
        fun inGameMinutes(min: Double) = now + (min * 60_000.0 / factor).toLong()
        // v14: no alarm for kinds the player switched off
        fun on(k: NotifyKind) = k !in g.notifyOff

        if (on(NotifyKind.MASAK)) g.cookFood?.let { out.add(g.cookEndsAt) }
        if (on(NotifyKind.KABAR) && g.exploring != null) out.add(g.tripEndsAt)
        if (on(NotifyKind.KABAR)) g.stall.forEach { if (it.food != null) out.add(it.sellAt) }
        if (on(NotifyKind.KEBUN)) {
            for (i in 0 until g.plotsOwned) {
                val p = g.plots[i]
                if (p.crop != null && !p.ready) out.add(now + Engine.plotSecondsLeft(g, p, now) * 1000)
            }
        }
        if (on(NotifyKind.SURAT)) {
            out.addAll(letters)
        }

        // the pet's needs only change while it is home and awake
        val home = g.exploring == null && !g.asleep && !g.runaway && !g.retired && g.stage != Stage.TELUR
        if (home) {
            val t = g.trait
            val care = on(NotifyKind.RAWAT)
            if (care && g.hunger > 25) out.add(inGameMinutes((g.hunger - 25) / (7 * t.hungerRate) * 60))
            if (care && g.happy > 25) out.add(inGameMinutes((g.happy - 25) / (5 * t.happyRate) * 60))
            if (care && g.poops < 3) out.add(inGameMinutes(((3 - g.poops) * 240 - g.poopTimer).toDouble()))
            if (care && g.clean > 30) out.add(inGameMinutes((g.clean - 30) / (3 * t.cleanRate + 4 * g.poops) * 60))
            if (on(NotifyKind.KABAR) && !g.giftBox) out.add(inGameMinutes(g.giftTimer.toDouble()))
            if (care && g.wish == null) out.add(inGameMinutes(g.wishCooldown.toDouble()))
        }
        return out.filter { it > now && it < now + HORIZON_MS }.sorted()
    }

    /** Replaces the alarms with ones for the next few known moments. */
    fun schedule(ctx: Context, g: Game) {
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        for (k in 0 until SLOTS) am.cancel(intent(ctx, k))
        // moments closer than a minute apart share one alarm
        val times = mutableListOf<Long>()
        for (t in upcoming(g, letterTimes(ctx))) if (times.isEmpty() || t - times.last() > 60_000) times.add(t)
        times.take(SLOTS).forEachIndexed { k, t ->
            try {
                // allowed while the phone dozes; no special permission needed
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t + MARGIN_MS, intent(ctx, k))
            } catch (e: Exception) {
            }
        }
    }

    /**
     * When the letters in the inbox arrive. Only the app knows the inbox (the background check starts
     * with an empty one), so the times are remembered while the app is connected and reused otherwise.
     * Without this, every background check cancelled the letter alarms set when the app closed.
     */
    private fun letterTimes(ctx: Context): List<Long> {
        val prefs = ctx.getSharedPreferences("telurku_notify", Context.MODE_PRIVATE)
        if (Social.status == Social.Status.ONLINE) {
            val times = Social.inbox.map { it.arriveAt }
            prefs.edit().putString(KEY_LETTERS, times.joinToString(",")).apply()
            return times
        }
        return prefs.getString(KEY_LETTERS, "").orEmpty().split(',').mapNotNull { it.toLongOrNull() }
    }

    private const val KEY_LETTERS = "letter_times"

    private fun intent(ctx: Context, k: Int): PendingIntent = PendingIntent.getBroadcast(
        ctx, FIRST_CODE + k,
        Intent(ctx, CheckReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** Runs the check now (one at a time). */
    fun checkNow(ctx: Context) {
        WorkManager.getInstance(ctx).enqueueUniqueWork(
            "care-now", ExistingWorkPolicy.REPLACE, OneTimeWorkRequestBuilder<CareWorker>().build(),
        )
    }
}

/** An alarm went off: check the pet now. */
class CheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.checkNow(context.applicationContext)
    }
}
