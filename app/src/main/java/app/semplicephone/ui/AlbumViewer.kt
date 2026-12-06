package app.semplicephone.ui

import android.app.Activity
import android.net.Uri
import android.widget.VideoView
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
import androidx.compose.ui.viewinterop.AndroidView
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
 * Album a tutto schermo: foto intera su nero, «3 di 12» in alto, in basso «‹ Indietro | Avanti ›» e
 * «Presentazione | Chiudi». Si scorre anche col dito. Durante la presentazione, se nessuno tocca, pulsanti
 * e barre di sistema spariscono e la foto prende tutto lo schermo; un tocco li fa tornare e ferma lo
 * scorrimento. I video si guardano qui (nella presentazione, a fine video si passa al successivo).
 * Zoom con due dita solo se il riquadro lo permette ([Tile.zoom]); doppio tocco per tornare normale.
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
    var controls by remember { mutableStateOf(true) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var videoEnded by remember { mutableIntStateOf(0) }

    fun go(delta: Int) {
        val n = list?.size ?: return
        if (n == 0) return
        index = ((index + delta) % n + n) % n
        scale = 1f; offset = Offset.Zero
    }

    BackHandler { onClose() }

    // Schermo acceso mentre guarda; barre di sistema nascoste quando i pulsanti non ci sono.
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = false
            (view.context as? Activity)?.window?.let { w ->
                WindowCompat.getInsetsController(w, view).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    LaunchedEffect(controls) {
        (view.context as? Activity)?.window?.let { w ->
            val c = WindowCompat.getInsetsController(w, view)
            if (controls) c.show(WindowInsetsCompat.Type.systemBars())
            else {
                c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                c.hide(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    // Presentazione: dopo 3 secondi senza tocchi i pulsanti spariscono; una foto ogni 8 secondi.
    LaunchedEffect(slideshow, lastTouch) {
        if (!slideshow) { controls = true; return@LaunchedEffect }
        delay(3_000)
        controls = false
    }
    val current = list?.getOrNull(index)
    LaunchedEffect(slideshow, index, current?.video) {
        if (slideshow && current != null && !current.video) { delay(SLIDE_MS); go(+1) }
    }
    LaunchedEffect(videoEnded) { if (videoEnded > 0 && slideshow) go(+1) }
    // Fuori dalla presentazione, dopo 5 minuti senza tocchi si torna alla Home.
    LaunchedEffect(lastTouch, slideshow) {
        if (!slideshow) { delay(IDLE_MS); onClose() }
    }
    LaunchedEffect(list) { if (list != null && list.isEmpty()) onClose() }

    Box(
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
        if (current != null) {
            if (current.video) {
                androidx.compose.runtime.key(current.ref) {
                    AlbumVideo(
                        Uri.parse(current.ref), Modifier.fillMaxSize(),
                        // Durante la presentazione o a pulsanti nascosti un tocco li fa tornare (e ferma lo
                        // scorrimento); altrimenti mette in pausa o riprende il video.
                        onTap = { if (slideshow || !controls) { slideshow = false; controls = true; true } else false },
                    ) { videoEnded++ }
                }
            } else {
                AlbumPhoto(
                    current, scale, offset,
                    zoomable = tile.zoom,
                    onTransform = { s, o -> scale = s; offset = o },
                    onSwipe = { go(it) },
                    onTap = { slideshow = false; controls = true },
                )
            }
        }
        if (controls && list != null && list.isNotEmpty()) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp)) {
                FitText(
                    stringResource(R.string.album_position, index + 1, list.size), Color.White, TextSize.Title,
                    Modifier.fillMaxWidth().background(Color(0x99000000), Ui.ShapeSmall).padding(8.dp), maxLines = 1,
                )
                Box(Modifier.weight(1f))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (list.size > 1) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigButton(stringResource(R.string.album_previous), Tone.Accent, Modifier.weight(1f), height = Ui.HeightRow, textSize = TextSize.Title) { go(-1) }
                        BigButton(stringResource(R.string.album_next), Tone.Accent, Modifier.weight(1f), height = Ui.HeightRow, textSize = TextSize.Title) { go(+1) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (list.size > 1) BigButton(
                            stringResource(if (slideshow) R.string.album_slideshow_stop else R.string.album_slideshow),
                            Tone.Ok, Modifier.weight(1f), symbol = "play", height = Ui.HeightRow, textSize = TextSize.Label,
                        ) { slideshow = !slideshow; scale = 1f; offset = Offset.Zero }
                        CloseButton(onClose, Modifier.weight(1.2f), onDark = true)
                    }
                }
            }
        }
    }
}

/** Foto intera (senza tagli), con zoom facoltativo e scorrimento col dito quando non è ingrandita. */
@Composable
private fun AlbumPhoto(
    item: AlbumItem, scale: Float, offset: Offset, zoomable: Boolean,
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
        bmp?.let {
            Image(
                it, null, contentScale = ContentScale.Fit,
                modifier = gesture.graphicsLayer { scaleX = scale; scaleY = scale; translationX = offset.x; translationY = offset.y },
            )
        } ?: Box(gesture)
    }
}

/** Video dell'album: parte da solo; un tocco va prima a [onTap], se non lo usa ferma o riprende il video; [onEnd] a fine video. */
@Composable
private fun AlbumVideo(uri: Uri, modifier: Modifier, onTap: () -> Boolean, onEnd: () -> Unit) {
    val tap by androidx.compose.runtime.rememberUpdatedState(onTap)
    var player by remember { mutableStateOf<VideoView?>(null) }
    DisposableEffect(uri) { onDispose { player?.stopPlayback() } }
    Box(modifier.pointerInput(Unit) { detectTapGestures { tap() } }, contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(uri)
                    setOnPreparedListener { start() }
                    setOnCompletionListener { onEnd() }
                    setOnErrorListener { _, _, _ -> onEnd(); true }
                    setOnClickListener { if (!tap()) { if (isPlaying) pause() else start() } }
                    player = this
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
