package app.semplicephone.ui

import android.media.AudioManager
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import app.semplicephone.R
import kotlinx.coroutines.delay

/**
 * Comandi a soli simboli dei lettori (album, radio, musica, notizie, video, lente). Regola: simboli dove
 * sono universali (avvia, ferma, avanti, indietro, volume, ingrandisci); le decisioni («Ho letto»,
 * «Preso», «Annulla») restano con le parole. Colori fissi: blu spostarsi, verde avviare, arancio
 * fermare, grigio volume e strumenti. Il nome del comando va a TalkBack.
 */
@Composable
fun ControlButton(
    symbol: String, description: String, tone: Tone, modifier: Modifier = Modifier,
    height: Dp = 84.dp, iconSize: Dp = 44.dp, onClick: () -> Unit,
) {
    Box(
        modifier.heightIn(min = height).clip(Ui.ShapeBig).background(tone.bg)
            .then(if (tone == Tone.Light) Modifier.border(BorderStroke(2.dp, Palette.Ink), Ui.ShapeBig) else Modifier)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description; role = Role.Button },
        contentAlignment = Alignment.Center,
    ) { Icon(Symbols.get(symbol), null, Modifier.size(iconSize), tint = tone.fg) }
}

/** Grigio dei comandi secondari (volume, strumenti): scuro sulle schermate nere, chiaro sulle altre. */
fun toneSecondary(onDark: Boolean) = if (onDark) Tone.Dim else Tone.Soft

/** ✕ per chiudere: un cerchio grande, sempre in alto a destra in tutti gli strumenti. */
@Composable
fun CloseCircle(onClose: () -> Unit, onDark: Boolean = false, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.action_close)
    Box(
        modifier.size(72.dp).clip(CircleShape).background(Color.White).border(3.dp, if (onDark) Color.White else Palette.Ink, CircleShape)
            .clickable(onClick = onClose)
            .semantics { contentDescription = label; role = Role.Button },
        contentAlignment = Alignment.Center,
    ) { Icon(Symbols.get("close"), null, Modifier.size(34.dp), tint = Palette.Ink) }
}

/** Intestazione degli strumenti: simbolo e nome a sinistra, ✕ a destra. */
@Composable
fun ToolHeader(title: String, symbol: String?, onClose: (() -> Unit)?, onDark: Boolean = false) {
    val fg = if (onDark) Color.White else Palette.Ink
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (symbol != null) {
            Icon(Symbols.get(symbol), null, Modifier.size(36.dp), tint = fg)
            Spacer(Modifier.width(10.dp))
        }
        FitText(title, fg, TextSize.Title, Modifier.weight(1f), align = TextAlign.Start)
        if (onClose != null) {
            Spacer(Modifier.width(12.dp))
            CloseCircle(onClose, onDark)
        }
    }
}

/** 🔉− 🔊+: volume della musica e dei video, con la barra di sistema che mostra il livello. */
@Composable
fun VolumeRow(onDark: Boolean = false, modifier: Modifier = Modifier.fillMaxWidth()) {
    val context = LocalContext.current
    val am = remember { context.getSystemService(AudioManager::class.java) }
    fun adjust(dir: Int) = runCatching { am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI) }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ControlButton("voldown", stringResource(R.string.ctl_voldown), toneSecondary(onDark), Modifier.weight(1f)) { adjust(AudioManager.ADJUST_LOWER) }
        ControlButton("volup", stringResource(R.string.ctl_volup), toneSecondary(onDark), Modifier.weight(1f)) { adjust(AudioManager.ADJUST_RAISE) }
    }
}

/** Stato di un video in [VideoSurface]: comandi da fuori (ricomincia, pausa) e avanzamento. */
class VideoControl {
    internal var view: VideoView? = null
    var playing by mutableStateOf(false)
        internal set
    var progress by mutableFloatStateOf(0f)
        internal set
    var failed by mutableStateOf(false)
        internal set

    fun toggle() {
        val v = view ?: return
        if (v.isPlaying) v.pause() else v.start()
        playing = v.isPlaying
    }

    fun restart() {
        val v = view ?: return
        v.seekTo(0); v.start(); playing = true
    }

    fun pause() { view?.pause(); playing = false }
}

/**
 * Video con il grande ▶ / ❚❚ al centro: compare quando è fermo e per un attimo dopo ogni tocco.
 * Un tocco va prima a [onTap] (es. far tornare i comandi della presentazione); se non lo usa,
 * ferma o riprende il video. [onEnd] a fine video.
 */
@Composable
fun VideoSurface(uri: Uri, control: VideoControl, modifier: Modifier = Modifier, turn: Int = 0, onTap: () -> Boolean = { false }, onEnd: () -> Unit = {}) {
    val tap by rememberUpdatedState(onTap)
    val end by rememberUpdatedState(onEnd)
    var flash by remember { mutableStateOf(0) }
    var showSign by remember { mutableStateOf(false) }
    LaunchedEffect(flash) { if (flash > 0) { showSign = true; delay(1500); showSign = false } }
    LaunchedEffect(uri) {
        while (true) {
            control.view?.let { v -> if (v.duration > 0) control.progress = v.currentPosition / v.duration.toFloat() }
            delay(500)
        }
    }
    DisposableEffect(uri) { onDispose { control.view?.stopPlayback(); control.view = null } }
    fun touched() { if (!tap()) { control.toggle(); flash++ } }
    Box(modifier.pointerInput(uri) { detectTapGestures { touched() } }, contentAlignment = Alignment.Center) {
        if (control.failed) EmptyState("video", stringResource(R.string.video_error), color = Color.White)
        // Solo il video si gira: il ▶ / ❚❚ resta diritto.
        else Turned(turn) { AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(uri)
                    setOnPreparedListener { start(); control.playing = true }
                    setOnCompletionListener { control.playing = false; control.progress = 1f; end() }
                    setOnErrorListener { _, _, _ -> control.failed = true; control.playing = false; end(); true }
                    setOnClickListener { touched() }
                    control.view = this
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) }
        if (!control.failed && (showSign || !control.playing)) {
            val label = stringResource(if (control.playing) R.string.ctl_pause else R.string.ctl_play)
            Box(
                Modifier.size(112.dp).clip(CircleShape).background(Color(0x99000000))
                    .clickable { touched() }.semantics { contentDescription = label; role = Role.Button },
                contentAlignment = Alignment.Center,
            ) { Icon(Symbols.get(if (control.playing) "pause" else "play"), null, Modifier.size(56.dp), tint = Color.White) }
        }
    }
}

/** Barra sottile di avanzamento (video, musica). */
@Composable
fun ProgressLine(progress: Float, onDark: Boolean, modifier: Modifier = Modifier) {
    val track = if (onDark) Color(0x55FFFFFF) else Palette.Line
    val fill = if (onDark) Color.White else Palette.Ink
    Box(modifier.height(12.dp).clip(CircleShape).background(track)) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(12.dp).clip(CircleShape).background(fill))
    }
}

/** Contenuto girato di [turn] gradi: a 90 e 270 occupa lo spazio con lati scambiati, così resta intero. */
@Composable
internal fun Turned(turn: Int, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val sideways = turn % 180 != 0
        Box(
            Modifier.requiredSize(if (sideways) maxHeight else maxWidth, if (sideways) maxWidth else maxHeight)
                .graphicsLayer { rotationZ = turn.toFloat() },
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}
