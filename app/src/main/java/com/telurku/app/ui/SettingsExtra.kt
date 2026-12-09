package com.telurku.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.telurku.app.game.Game
import com.telurku.app.game.NotifyKind
import com.telurku.app.net.Backup
import kotlinx.coroutines.launch

/** v14: one on/off switch per kind of notification (Pengaturan). */
@Composable
fun NotifySettings(g: Game, onChange: () -> Unit) {
    // local counter so the buttons redraw even if the screen above does not
    var tick by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxWidth()) {
        PixelText("NOTIFIKASI", size = 17, color = Pal.yellow)
        Spacer(Modifier.height(6.dp))
        for (k in NotifyKind.entries) {
            val on = tick >= 0 && k !in g.notifyOff
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .pixelPanel()
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelText(k.label, size = 15, modifier = Modifier.weight(1f))
                PixelButton(if (on) "NYALA" else "MATI", if (on) Pal.mint else Pal.grey) {
                    if (on) g.notifyOff.add(k) else g.notifyOff.remove(k)
                    Sound.play(Sfx.TAP)
                    tick++
                    onChange()
                }
            }
        }
    }
}

/** v14: cloud backup with a recovery code, and restore from a code (new phone). */
@Composable
fun BackupSettings(g: Game, onChange: () -> Unit, onRestore: (Game) -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var code by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf<Game?>(null) }

    LaunchedEffect(g) {
        if (g.backupKey.isEmpty()) {
            Backup.ensureKey(g)
            tick++
            onChange()
        }
    }

    Column(Modifier.fillMaxWidth()) {
        PixelText("CADANGAN CLOUD", size = 17, color = Pal.yellow)
        PixelText("Simpan kode ini. Dipakai kalau pindah HP.", size = 12, color = Pal.grey)
        Spacer(Modifier.height(6.dp))

        val key = if (tick >= 0) g.backupKey else ""
        val at = g.backupAt
        Column(Modifier.fillMaxWidth().pixelPanel().padding(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelText("Kode pulih: ${Backup.pretty(key)}", size = 15, modifier = Modifier.weight(1f))
                PixelButton("Salin", Pal.blue, enabled = key.isNotEmpty()) {
                    clipboard.setText(AnnotatedString(Backup.pretty(key)))
                    Toast.show("Kode disalin.")
                }
            }
            Spacer(Modifier.height(4.dp))
            PixelText(if (at > 0L) "Terakhir: ${Backup.timeText(at)}" else "Belum pernah", size = 13)
        }
        Spacer(Modifier.height(6.dp))
        PixelButton(
            if (Backup.busy) "Menyimpan..." else "Cadangkan sekarang",
            Pal.mint,
            Modifier.fillMaxWidth(),
            enabled = !Backup.busy,
        ) {
            Backup.uploadNow(context, g) { ok ->
                if (ok) {
                    Sound.play(Sfx.COIN)
                    Toast.show("Cadangan tersimpan!")
                } else {
                    Sound.play(Sfx.WRONG)
                    Toast.show("Gagal. Cek internet.")
                }
                tick++
                onChange()
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .weight(1f)
                    .border(4.dp, Pal.outline)
                    .background(Pal.panel)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                BasicTextField(
                    value = code,
                    onValueChange = { code = it.uppercase().take(14) },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = Pal.ink),
                    singleLine = true,
                    decorationBox = { field ->
                        Box {
                            if (code.isEmpty()) PixelText("Kode pulih", size = 15, color = Color(0xFFA99FB6))
                            field()
                        }
                    },
                )
            }
            Spacer(Modifier.width(8.dp))
            PixelButton(
                if (loading) "..." else "Pulihkan",
                Pal.orange,
                enabled = !loading && Backup.normalize(code).length == Backup.KEY_LEN,
            ) {
                loading = true
                scope.launch {
                    val game = Backup.restore(code)
                    loading = false
                    if (game == null) {
                        Sound.play(Sfx.WRONG)
                        Toast.show("Gagal. Cek kode & internet.")
                    } else {
                        found = game
                    }
                }
            }
        }
    }

    found?.let { game ->
        Dialog(onDismissRequest = { found = null }) {
            Column(Modifier.fillMaxWidth().pixelPanel().padding(12.dp)) {
                PixelText(game.name, size = 18)
                Spacer(Modifier.height(6.dp))
                PixelText("Ganti data di HP ini dengan cadangan? Data sekarang hilang.", size = 14)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelButton("Batal", Pal.grey, Modifier.weight(1f)) { found = null }
                    PixelButton("Ganti", Pal.pink, Modifier.weight(1f)) {
                        found = null
                        code = ""
                        Sound.play(Sfx.COIN)
                        Toast.show(if (game.backupKey.isEmpty()) "Data pulih! Catat kode baru." else "Data pulih!")
                        onRestore(game)
                    }
                }
            }
        }
    }
}
