package com.telurku.app.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.telurku.app.R
import com.telurku.app.game.Engine
import com.telurku.app.game.Stage
import com.telurku.app.game.Store
import com.telurku.app.ui.MainActivity
import java.util.concurrent.TimeUnit

/**
 * Every 30 minutes: run the pet's clock on a copy of the save (the save itself
 * is left alone) and send one notification when the pet needs something.
 */
class CareWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val ctx = applicationContext
        val g = Store.load(ctx)
        Engine.advance(g)

        val (key, text) = when {
            g.retired -> "retired" to "${g.name} sudah dewasa dan siap bertualang. Ayo ucapkan selamat jalan!"
            g.runaway -> "runaway" to "${g.name} kabur! Ada surat di kamar..."
            g.stage == Stage.TELUR -> return Result.success()
            g.exploring != null -> return Result.success()
            g.message.contains(" pulang dari ") -> "back" to g.message
            g.sick && !g.asleep -> "sick" to "${g.name} sakit. Beri obat, ya."
            g.hunger < 25 && !g.asleep -> "hungry" to "${g.name} lapar!"
            g.poops >= 3 && !g.asleep -> "dirty" to "Kamar ${g.name} kotor sekali..."
            g.happy < 25 && !g.asleep -> "lonely" to "${g.name} kesepian. Ajak main, yuk!"
            g.energy < 15 && !g.asleep -> "sleepy" to "${g.name} ngantuk berat."
            g.plots.any { it.ready } -> "harvest" to "Ada tanaman yang siap dipanen di kebun!"
            else -> {
                prefs(ctx).edit().remove(KEY_LAST).apply()
                return Result.success()
            }
        }

        val p = prefs(ctx)
        val sameAsBefore = p.getString(KEY_LAST, null) == key
        val recently = System.currentTimeMillis() - p.getLong(KEY_TIME, 0) < 3 * 60 * 60 * 1000L
        if (sameAsBefore && recently) return Result.success()

        if (sendNotification(ctx, text)) {
            p.edit().putString(KEY_LAST, key).putLong(KEY_TIME, System.currentTimeMillis()).apply()
        }
        return Result.success()
    }

    companion object {
        private const val CHANNEL = "pet"
        private const val KEY_LAST = "last_alert"
        private const val KEY_TIME = "last_alert_time"

        private fun prefs(ctx: Context) = ctx.getSharedPreferences("telurku_notify", Context.MODE_PRIVATE)

        fun setup(ctx: Context) {
            if (Build.VERSION.SDK_INT >= 26) {
                val ch = NotificationChannel(CHANNEL, "Kabar pet", NotificationManager.IMPORTANCE_DEFAULT)
                ch.description = "Pengingat saat pet lapar, kotor, sakit, atau kabur"
                ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
            }
            val req = PeriodicWorkRequestBuilder<CareWorker>(30, TimeUnit.MINUTES).build()
            WorkManager.getInstance(ctx)
                .enqueueUniquePeriodicWork("care", ExistingPeriodicWorkPolicy.KEEP, req)
        }

        private fun sendNotification(ctx: Context, text: String): Boolean {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) return false
            val open = PendingIntent.getActivity(
                ctx, 0,
                Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val n = NotificationCompat.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_egg)
                .setContentTitle("Telurku")
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(ctx).notify(1, n)
            return true
        }
    }
}
