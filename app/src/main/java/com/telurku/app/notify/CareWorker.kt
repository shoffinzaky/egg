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
import com.telurku.app.game.Game
import com.telurku.app.game.Meta
import com.telurku.app.game.Stage
import com.telurku.app.game.Store
import com.telurku.app.ui.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Every 30 minutes: run the pet's clock on a copy of the save (the save itself
 * is left alone) and send one notification when the pet needs something.
 */
class CareWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val ctx = applicationContext
        val g = Store.load(ctx)
        val wasOut = g.exploring != null
        val tripEnd = g.tripEndsAt
        Engine.advance(g)
        sendEvents(ctx, g, wasOut, tripEnd)

        val (key, text) = when {
            g.retired -> "retired" to "${g.name} siap bertualang. Ucapkan selamat jalan!"
            g.runaway -> "runaway" to "${g.name} kabur! Ada surat di kamar..."
            g.stage == Stage.TELUR -> return Result.success()
            g.exploring != null -> return Result.success()
            g.sick && !g.asleep -> "sick" to "${g.name} sakit. Beri obat, ya."
            g.hunger < 25 && !g.asleep -> "hungry" to "${g.name} lapar!"
            g.poops >= 3 && !g.asleep -> "dirty" to "Kamar ${g.name} kotor sekali..."
            g.happy < 25 && !g.asleep -> "lonely" to "${g.name} kesepian. Ajak main, yuk!"
            g.energy < 15 && !g.asleep -> "sleepy" to "${g.name} ngantuk berat."
            else -> {
                prefs(ctx).edit().remove(KEY_LAST).apply()
                return Result.success()
            }
        }

        val p = prefs(ctx)
        val sameAsBefore = p.getString(KEY_LAST, null) == key
        val recently = System.currentTimeMillis() - p.getLong(KEY_TIME, 0) < 3 * 60 * 60 * 1000L
        if (sameAsBefore && recently) return Result.success()

        if (sendNotification(ctx, text, 1)) {
            p.edit().putString(KEY_LAST, key).putLong(KEY_TIME, System.currentTimeMillis()).apply()
        }
        return Result.success()
    }

    /**
     * Good news (harvest, sale, trip back, gift box, merchant). Each event is sent once:
     * the keys of current events are remembered, and a key can fire again only after it went away.
     */
    private fun sendEvents(ctx: Context, g: Game, wasOut: Boolean, tripEnd: Long) {
        val now = System.currentTimeMillis()
        val events = linkedMapOf<String, String>()
        if (wasOut && g.exploring == null) events["back:$tripEnd"] = "${g.name} sudah pulang bawa oleh-oleh!"
        g.stall.forEachIndexed { i, s ->
            if (s.sold(now)) events["sold:$i:${s.sellAt}"] = "${s.food?.label} laku! Ambil koinnya di Pasar."
        }
        (0 until g.plotsOwned).forEach { i ->
            val c = g.plots[i].crop
            if (c != null && g.plots[i].ready) events["harvest:$i:${c.name}"] = "${c.label} siap dipanen!"
        }
        if (g.giftBox) events["gift"] = "Ada kotak misterius di depan pintu!"
        if (Meta.merchantHere(now)) {
            val c = Calendar.getInstance()
            events["merchant:${c.get(Calendar.YEAR)}:${c.get(Calendar.DAY_OF_YEAR)}"] = "Pedagang keliling datang ke Kota!"
        }
        friendEvents(now, events)

        val p = prefs(ctx)
        val seen = p.getStringSet(KEY_EVENTS, emptySet()) ?: emptySet()
        val fresh = events.filterKeys { it !in seen }.values.toList()
        if (fresh.isNotEmpty()) {
            val text = if (fresh.size == 1) fresh[0] else fresh.take(2).joinToString(" ") + if (fresh.size > 2) " (+${fresh.size - 2})" else ""
            if (!sendNotification(ctx, text, 2)) return
        }
        p.edit().putStringSet(KEY_EVENTS, HashSet(events.keys)).apply()
    }

    /** Letters that arrived and new friend requests (only when the player has signed in before). */
    private fun friendEvents(now: Long, events: MutableMap<String, String>) {
        val uid = (try { FirebaseAuth.getInstance().currentUser?.uid } catch (e: Exception) { null }) ?: return
        val db = try { FirebaseDatabase.getInstance() } catch (e: Exception) { return }
        try {
            db.goOnline()
            runBlocking {
                withTimeoutOrNull(20_000) {
                    val mail = db.getReference("mail/$uid").get().await()
                    for (m in mail.children) {
                        val id = m.key ?: continue
                        val sentAt = (m.child("sentAt").value as? Long) ?: continue
                        val delay = (m.child("delay").value as? Long) ?: 0L
                        if (now >= sentAt + delay * 60_000L) {
                            val from = m.child("fromName").value?.toString().orEmpty().ifEmpty { "teman" }
                            events["mail:$id"] = "Ada surat dari $from!"
                        }
                    }
                    val req = db.getReference("users/$uid/requests").get().await()
                    for (r in req.children) {
                        val id = r.key ?: continue
                        val name = r.child("name").value?.toString().orEmpty().ifEmpty { "Seseorang" }
                        events["req:$id"] = "$name ingin berteman!"
                    }
                }
            }
        } catch (e: Exception) {
        } finally {
            if (!MainActivity.resumed) db.goOffline()
        }
    }

    companion object {
        private const val CHANNEL = "pet"
        private const val KEY_EVENTS = "events_seen"
        private const val KEY_LAST = "last_alert"
        private const val KEY_TIME = "last_alert_time"

        private fun prefs(ctx: Context) = ctx.getSharedPreferences("telurku_notify", Context.MODE_PRIVATE)

        fun setup(ctx: Context) {
            if (Build.VERSION.SDK_INT >= 26) {
                val ch = NotificationChannel(CHANNEL, "Kabar pet", NotificationManager.IMPORTANCE_DEFAULT)
                ch.description = "Pet butuh sesuatu, panen siap, barang laku, pet pulang"
                ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
            }
            val req = PeriodicWorkRequestBuilder<CareWorker>(30, TimeUnit.MINUTES).build()
            WorkManager.getInstance(ctx)
                .enqueueUniquePeriodicWork("care", ExistingPeriodicWorkPolicy.KEEP, req)
        }

        private fun sendNotification(ctx: Context, text: String, id: Int): Boolean {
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
                .setContentTitle("egg")
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(ctx).notify(id, n)
            return true
        }
    }
}
