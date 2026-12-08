package app.semplicephone.ui

import android.media.AudioManager
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import app.semplicephone.R

/**
 * Video a tutto schermo per chi fatica con i comandi: parte da solo, volume alzato almeno ai tre
 * quarti (rimesso com'era all'uscita), un tocco sul video lo ferma o lo riprende (grande ▶ / ❚❚ al
 * centro); sotto ⏮ ricomincia e il volume, ✕ in alto. [extra] può aggiungere un testo sopra i comandi.
 */
@Composable
fun VideoPlayer(uri: Uri, closeLabel: String, onClose: () -> Unit, title: String = "", extra: String = "", footer: (@Composable () -> Unit)? = null) {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val am = context.getSystemService(AudioManager::class.java)
        val before = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val loud = (am.getStreamMaxVolume(AudioManager.STREAM_MUSIC) * 3 + 3) / 4
        if (before < loud) runCatching { am.setStreamVolume(AudioManager.STREAM_MUSIC, loud, 0) }
        onDispose {
            if (before < loud) runCatching { am.setStreamVolume(AudioManager.STREAM_MUSIC, before, 0) }
        }
    }
    val control = remember { VideoControl() }
    Column(
        Modifier.fillMaxSize().background(Color.Black).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Simbolo, titolo e ✕ in alto (chiudere = «ho visto» per i videomessaggi).
        ToolHeader(title, "video", onClose, onDark = true)
        VideoSurface(uri, control, Modifier.weight(1f).fillMaxWidth())
        if (!control.failed) ProgressLine(control.progress, onDark = true, modifier = Modifier.fillMaxWidth())
        if (extra.isNotBlank()) Text(extra, fontSize = TextSize.Label, lineHeight = 30.sp, color = Color.White, textAlign = TextAlign.Center)
        // ⏮ ricomincia e volume: solo simboli.
        if (!control.failed) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlButton("restart", stringResource(R.string.ctl_restart), Tone.Dim, Modifier.weight(1f)) { control.restart() }
            VolumeRow(onDark = true, modifier = Modifier.weight(2f))
        }
        footer?.invoke()
    }
}
