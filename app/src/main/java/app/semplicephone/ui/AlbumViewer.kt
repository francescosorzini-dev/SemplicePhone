package app.semplicephone.ui

import android.app.Activity
import android.net.Uri
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import app.semplicephone.R
import app.semplicephone.data.Album
import app.semplicephone.data.AlbumItem
import app.semplicephone.model.Tile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.abs

/** Secondi per foto nella presentazione; minuti senza tocchi dopo cui si torna alla Home (fuori dalla presentazione). */
private const val SLIDE_MS = 8_000L
private const val IDLE_MS = 5 * 60_000L

/**
 * Album a tutto schermo, comandi a soli simboli: «46 / 300» e ✕ in alto; in basso ‹ ▶ ⟳ ›
 * (precedente, presentazione, gira, successiva). Si scorre anche col dito. Girando il telefono la
 * foto si gira da sola (se la rotazione automatica è attiva) e i comandi vanno ai lati; ⟳ gira la
 * foto o il video di un quarto per tocco. Nella presentazione non c'è nessun pulsante, solo una
 * riga sottile che avanza: un tocco la ferma e fa tornare i comandi. I video hanno il grande
 * ▶ / ❚❚ al centro, ⏮ con la barra di avanzamento e il volume; nella presentazione a fine video si
 * passa al successivo. Zoom con due dita solo se il riquadro lo permette ([Tile.zoom]).
 */
@Composable
fun AlbumViewer(tile: Tile, start: Int, onClose: () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val items by produceState<List<AlbumItem>?>(null, tile.photos, tile.folders) {
        value = withContext(Dispatchers.IO) { Album.items(context, tile) }
    }
    val list = items
    var index by remember { mutableIntStateOf(start) }
    var slideshow by remember { mutableStateOf(false) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var turn by remember { mutableIntStateOf(0) }
    var videoEnded by remember { mutableIntStateOf(0) }
    var slideProgress by remember { mutableFloatStateOf(0f) }

    fun go(delta: Int) {
        val n = list?.size ?: return
        if (n == 0) return
        index = ((index + delta) % n + n) % n
        scale = 1f; offset = Offset.Zero; turn = 0
    }

    BackHandler { if (slideshow) slideshow = false else onClose() }

    // Schermo acceso mentre guarda; il telefono girato gira l'album (solo qui: il resto resta verticale).
    DisposableEffect(Unit) {
        val activity = view.context as? Activity
        view.keepScreenOn = true
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_USER
        onDispose {
            view.keepScreenOn = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            activity?.window?.let { w -> WindowCompat.getInsetsController(w, view).show(WindowInsetsCompat.Type.systemBars()) }
        }
    }
    // Barre di sistema nascoste durante la presentazione.
    LaunchedEffect(slideshow) {
        (view.context as? Activity)?.window?.let { w ->
            val c = WindowCompat.getInsetsController(w, view)
            if (!slideshow) c.show(WindowInsetsCompat.Type.systemBars())
            else {
                c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                c.hide(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    val current = list?.getOrNull(index)
    // Presentazione: una foto ogni 8 secondi, con la riga che avanza.
    LaunchedEffect(slideshow, index, current?.video) {
        slideProgress = 0f
        if (slideshow && current != null && !current.video) {
            val t0 = System.currentTimeMillis()
            while (true) {
                val p = (System.currentTimeMillis() - t0) / SLIDE_MS.toFloat()
                slideProgress = p.coerceAtMost(1f)
                if (p >= 1f) break
                delay(100)
            }
            go(+1)
        }
    }
    LaunchedEffect(videoEnded) { if (videoEnded > 0 && slideshow) go(+1) }
    // Fuori dalla presentazione, dopo 5 minuti senza tocchi si torna alla Home.
    LaunchedEffect(lastTouch, slideshow) {
        if (!slideshow) { delay(IDLE_MS); onClose() }
    }
    LaunchedEffect(list) { if (list != null && list.isEmpty()) onClose() }

    val n = list?.size ?: 0
    val stopSlideshow = { slideshow = false }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black)
            // Ogni tocco, anche quelli gestiti più in basso, conta come attività.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial)
                        lastTouch = System.currentTimeMillis()
                    }
                }
            },
    ) {
        val landscape = maxWidth > maxHeight
        val video = remember(current?.ref) { VideoControl() }
        val controls = !slideshow && current != null
        Box(
            Modifier.fillMaxSize()
                .then(if (controls) Modifier.windowInsetsPadding(WindowInsets.safeDrawing) else Modifier)
                .then(if (controls && landscape) Modifier.padding(horizontal = SIDE + 24.dp) else Modifier),
        ) {
            if (current != null) {
                if (current.video) {
                    androidx.compose.runtime.key(current.ref) {
                        Turned(turn) {
                            VideoSurface(
                                Uri.parse(current.ref), video, Modifier.fillMaxSize(),
                                // Durante la presentazione un tocco la ferma (e fa tornare i comandi).
                                onTap = { if (slideshow) { stopSlideshow(); true } else false },
                            ) { videoEnded++ }
                        }
                    }
                } else {
                    AlbumPhoto(
                        current, scale, offset, turn,
                        zoomable = tile.zoom,
                        onTransform = { s, o -> scale = s; offset = o },
                        onSwipe = { go(it) },
                        onTap = stopSlideshow,
                    )
                }
            }
        }
        if (slideshow) {
            ProgressLine(
                if (current?.video == true) video.progress else slideProgress, onDark = true,
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        if (controls && current != null) {
            val prev = stringResource(R.string.ctl_prev)
            val next = stringResource(R.string.ctl_next)
            val show = stringResource(R.string.ctl_slideshow)
            val rotate = stringResource(R.string.ctl_rotate)
            val startShow = {
                slideshow = true; scale = 1f; offset = Offset.Zero
                if (current.video && !video.playing) video.toggle()
            }
            val counter = @Composable { m: Modifier ->
                Box(m.clip(Ui.ShapeSmall).background(Color(0x33FFFFFF)).padding(horizontal = 12.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                    FitText("${index + 1} / $n", Color.White, TextSize.Label, maxLines = 1, fill = false)
                }
            }
            if (!landscape) {
                Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        if (n > 1) counter(Modifier)
                        Box(Modifier.weight(1f))
                        CloseCircle(onClose, onDark = true)
                    }
                    Box(Modifier.weight(1f))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (current.video) {
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                ControlButton("restart", stringResource(R.string.ctl_restart), Tone.Dim, Modifier.width(72.dp), height = 72.dp, iconSize = 36.dp) { video.restart() }
                                ProgressLine(video.progress, onDark = true, Modifier.weight(1f))
                            }
                            VolumeRow(onDark = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (n > 1) {
                                ControlButton("prev", prev, Tone.Accent, Modifier.weight(1f)) { go(-1) }
                                ControlButton("slideshow", show, Tone.Ok, Modifier.weight(1f), onClick = startShow)
                            }
                            ControlButton("rotate", rotate, Tone.Dim, Modifier.weight(1f)) { turn = (turn + 90) % 360 }
                            if (n > 1) ControlButton("next", next, Tone.Accent, Modifier.weight(1f)) { go(+1) }
                        }
                    }
                }
            } else {
                // Telefono girato: comandi ai due lati, la foto in mezzo a tutta altezza.
                Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
                    Column(Modifier.width(SIDE).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (n > 1) {
                            counter(Modifier.fillMaxWidth())
                            ControlButton("prev", prev, Tone.Accent, Modifier.fillMaxWidth().weight(1f), height = 64.dp) { go(-1) }
                        } else Box(Modifier.weight(1f))
                        if (current.video) {
                            ControlButton("restart", stringResource(R.string.ctl_restart), Tone.Dim, Modifier.fillMaxWidth(), height = SIDE_BTN, iconSize = 34.dp) { video.restart() }
                            ControlButton("voldown", stringResource(R.string.ctl_voldown), Tone.Dim, Modifier.fillMaxWidth(), height = SIDE_BTN, iconSize = 34.dp) { volume(context, false) }
                        } else if (n > 1) ControlButton("slideshow", show, Tone.Ok, Modifier.fillMaxWidth(), height = SIDE_BTN, iconSize = 38.dp, onClick = startShow)
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        if (current.video) ProgressLine(video.progress, onDark = true, Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 16.dp))
                    }
                    Column(Modifier.width(SIDE).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        CloseCircle(onClose, onDark = true)
                        if (n > 1) ControlButton("next", next, Tone.Accent, Modifier.fillMaxWidth().weight(1f), height = 64.dp) { go(+1) }
                        else Box(Modifier.weight(1f))
                        ControlButton("rotate", rotate, Tone.Dim, Modifier.fillMaxWidth(), height = SIDE_BTN, iconSize = 34.dp) { turn = (turn + 90) % 360 }
                        if (current.video) ControlButton("volup", stringResource(R.string.ctl_volup), Tone.Dim, Modifier.fillMaxWidth(), height = SIDE_BTN, iconSize = 34.dp) { volume(context, true) }
                    }
                }
            }
        }
    }
}

private val SIDE = 100.dp
private val SIDE_BTN = 64.dp

private fun volume(context: android.content.Context, up: Boolean) = runCatching {
    context.getSystemService(android.media.AudioManager::class.java).adjustStreamVolume(
        android.media.AudioManager.STREAM_MUSIC,
        if (up) android.media.AudioManager.ADJUST_RAISE else android.media.AudioManager.ADJUST_LOWER,
        android.media.AudioManager.FLAG_SHOW_UI,
    )
}

/** Contenuto girato di [turn] gradi: a 90 e 270 occupa lo spazio con lati scambiati, così resta intero. */
@Composable
private fun Turned(turn: Int, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val sideways = turn % 180 != 0
        Box(
            Modifier.requiredSize(if (sideways) maxHeight else maxWidth, if (sideways) maxWidth else maxHeight)
                .graphicsLayer { rotationZ = turn.toFloat() },
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

/** Foto intera (senza tagli), con zoom facoltativo e scorrimento col dito quando non è ingrandita. */
@Composable
private fun AlbumPhoto(
    item: AlbumItem, scale: Float, offset: Offset, turn: Int, zoomable: Boolean,
    onTransform: (Float, Offset) -> Unit, onSwipe: (Int) -> Unit, onTap: () -> Unit,
) {
    val context = LocalContext.current
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val px = with(LocalDensity.current) { maxOf(maxWidth, maxHeight).roundToPx() }
        val swipe = with(LocalDensity.current) { 80.dp.toPx() }
        val bmp by produceState<ImageBitmap?>(null, item.ref, px) {
            value = withContext(Dispatchers.IO) { Album.bitmap(context, item, px)?.asImageBitmap() }
        }
        var drag by remember(item.ref) { mutableFloatStateOf(0f) }
        var gesture = Modifier
            .fillMaxSize()
            .pointerInput(item.ref, zoomable) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { if (zoomable) onTransform(1f, Offset.Zero) },
                )
            }
        gesture = if (zoomable) gesture.pointerInput(item.ref) {
            detectTransformGestures { _, pan, zoom, _ ->
                val s = (scale * zoom).coerceIn(1f, 5f)
                if (s > 1.01f || zoom != 1f) onTransform(s, if (s <= 1.01f) Offset.Zero else offset + pan)
                else {
                    // Non ingrandita: il trascinamento orizzontale cambia foto.
                    drag += pan.x
                    if (abs(drag) > swipe) { onSwipe(if (drag < 0) +1 else -1); drag = 0f }
                }
            }
        } else gesture.pointerInput(item.ref) {
            detectHorizontalDragGestures(onDragEnd = { drag = 0f }) { _, dx ->
                drag += dx
                if (abs(drag) > swipe) { onSwipe(if (drag < 0) +1 else -1); drag = 0f }
            }
        }
        val sideways = turn % 180 != 0
        val w = if (sideways) maxHeight else maxWidth
        val h = if (sideways) maxWidth else maxHeight
        Box(gesture, contentAlignment = Alignment.Center) {
            bmp?.let {
                Image(
                    it, null, contentScale = ContentScale.Fit,
                    modifier = Modifier.requiredSize(w, h)
                        .graphicsLayer { scaleX = scale; scaleY = scale; translationX = offset.x; translationY = offset.y; rotationZ = turn.toFloat() },
                )
            }
        }
    }
}
