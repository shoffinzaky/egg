package com.telurku.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** The developer's Instagram account (credit, suggestions). */
const val DEV_IG = "zaaaakyyyy"

/** Key of the latest "Apa yang baru" notes; change it with every update that has notes. */
const val NEWS_KEY = "v22"

/** Short notes shown once after the update. */
val NEWS_LINES = listOf(
    "Baru: dekorasi kamar, dapur, dan halaman lebih cantik.",
    "Perabot kamar kini tertata rapi, tidak bertumpuk.",
    "Baru: tiap pet punya cita-cita. Wujudkan sebelum dia pensiun!",
    "Baru: Buku Harian pet. Ketuk pet untuk membacanya.",
    "Baru: panduan Cara Main di Pengaturan.",
    "Perbaikan: kirim surat, main ke rumah teman, notifikasi, cadangan.",
    "Baca ulang buku: hadiah sekali sehari per buku.",
    "Ketuk ikon kuas di tiap ruangan untuk menata dekorasi.",
    "Kamar mandi kini bisa diberi tema (Dekorasi > Mandi).",
    "Kamar dan dapur bertema punya hiasan atas sesuai tema.",
    "Gembok kecil menandai menu yang belum terbuka.",
    "Lagu awal baru yang lebih tenang.",
    "Tanaman di kebun kini lebih detail, dari tunas sampai panen.",
    "Pengaturan kini di ikon gerigi.",
    "7 masakan daerah baru: Mie Aceh, Gudeg, Ayam Betutu, Soto Banjar, Tinutuan, Papeda, Se'i.",
    "Bahan baru: Gula Merah, Tepung Ketan, Sagu, Nangka Muda.",
    "Klepon, Pempek, Mochi, dan lainnya kini pakai bahan aslinya.",
    "Menu lebih ringkas: Rumah, Halaman, Kota, Tugas.",
    "Fitur terbuka sedikit demi sedikit sesuai level.",
    "Pet punya makanan favorit. Coba cari tahu!",
    "Teka-teki Rasa: tebak masakan dari petunjuk.",
    "Buku Resep, Peta Nusantara, dan Kuis Rasa di Dapur.",
    "Cadangan cloud dan atur notifikasi di Pengaturan.",
)

private fun openUrl(ctx: Context, url: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        Toast.show("Tidak bisa membuka Instagram.")
    }
}

/** Opens a direct message to the developer in Instagram (or the browser). */
fun openSuggestion(ctx: Context) = openUrl(ctx, "https://ig.me/m/$DEV_IG")

/** Opens the developer's Instagram profile. */
fun openProfile(ctx: Context) = openUrl(ctx, "https://instagram.com/$DEV_IG")

private fun versionOf(ctx: Context): String = try {
    @Suppress("DEPRECATION")
    ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: ""
} catch (_: Exception) {
    ""
}

private val EGG = listOf(
    "...oooo...",
    "..oyyyyo..",
    ".oywyyyyo.",
    ".oywyyyyo.",
    "oyyyyyyyyo",
    "oyypyyyyyo",
    "oyyyyypyyo",
    "oyyyyyyyyo",
    ".oyyyyyyo.",
    "..oooooo..",
)

/** "Tentang" card at the bottom of Settings: the game, its version and its maker. */
@Composable
fun AboutCard() {
    val ctx = LocalContext.current
    Column(
        Modifier.fillMaxWidth().pixelPanel(Color(0xFFFFF0B3)).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.clipToBounds().size(40.dp)) {
            val px = size.width / 10f
            drawSprite(EGG, mapOf('o' to Pal.outline, 'y' to Color(0xFFFFF1D6), 'w' to Color.White, 'p' to Pal.pink), 0f, 0f, px)
        }
        Spacer(Modifier.height(4.dp))
        val v = versionOf(ctx)
        PixelText(if (v.isEmpty()) "egg" else "egg  v$v", size = 16, center = true)
        Spacer(Modifier.height(6.dp))
        PixelText("Dibuat dengan ♥ oleh", size = 12, color = Color(0xFF7A6A8A), center = true)
        PixelText("@$DEV_IG", size = 16, color = Pal.ink, center = true)
        Spacer(Modifier.height(8.dp))
        PixelButton("Kirim Saran via DM", Pal.pink, Modifier.fillMaxWidth(), padH = 2.dp) { Sound.play(Sfx.TAP); openSuggestion(ctx) }
    }
}

/** "Apa yang baru" after an update, with a way to send suggestions. */
@Composable
fun WhatsNewDialog(onClose: () -> Unit) {
    val ctx = LocalContext.current
    Dialog(onDismissRequest = onClose) {
        Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).pixelPanel().padding(12.dp)) {
            PixelText("Apa yang baru", size = 18, color = Pal.ink)
            Spacer(Modifier.height(8.dp))
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                for (l in NEWS_LINES) {
                    PixelText("- $l", size = 14, color = Pal.ink)
                    Spacer(Modifier.height(6.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            PixelButton("Ada saran? Kirim ke IG", Pal.pink, Modifier.fillMaxWidth()) { openSuggestion(ctx) }
            Spacer(Modifier.height(6.dp))
            PixelButton("Mengerti", Pal.mint, Modifier.fillMaxWidth()) { onClose() }
        }
    }
}
