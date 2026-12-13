package app.semplicephone.ui

import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput
import app.semplicephone.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import app.semplicephone.phone.Badges
import app.semplicephone.phone.PhoneGuard
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.semplicephone.launch.TileLauncher
import app.semplicephone.model.LauncherConfig
import app.semplicephone.model.Page

private val Gap = 12.dp

@Composable
fun HomeScreen(
    config: LauncherConfig,
    launcher: TileLauncher,
    homePressCount: Int,
    showSetHomeBanner: Boolean,
    onSetHome: () -> Unit,
    onOpenSettings: () -> Unit,
    /** Messaggio della famiglia non ancora letto: riquadro in alto finché non si tocca «Ho letto». */
    message: app.semplicephone.remote.FamilyMessage? = null,
    onOpenMessage: () -> Unit = {},
    /** Cosa non funziona per permessi mancanti (vuoto: tutto a posto) e come sistemarlo. */
    permissionProblems: List<String> = emptyList(),
    onFixPermissions: () -> Unit = {},
) {
    val pages = config.pages
    val counts by Badges.counts.collectAsState()
    val badgeCounts = if (config.phone.badges && app.semplicephone.BuildConfig.NOTIFICATIONS) counts else emptyMap()
    val pagerState = rememberPagerState { pages.size.coerceAtLeast(1) }

    // Tasto Home premuto mentre si è già nel launcher → torna alla prima pagina.
    LaunchedEffect(homePressCount) { if (homePressCount > 0) pagerState.animateScrollToPage(0) }

    // Modalità comodino: in carica e senza tocchi per un minuto → orologio grande, schermo acceso.
    val battery by PhoneGuard.battery.collectAsState()
    val bedsideOn = config.phone.bedsideClock && battery?.charging == true
    var lastTouch by remember { androidx.compose.runtime.mutableLongStateOf(android.os.SystemClock.elapsedRealtime()) }
    var bedside by remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(bedsideOn, lastTouch) {
        bedside = false
        if (bedsideOn) { kotlinx.coroutines.delay(60_000); bedside = true }
    }
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(bedsideOn) {
        view.keepScreenOn = bedsideOn
        onDispose { view.keepScreenOn = false }
    }

    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                    lastTouch = android.os.SystemClock.elapsedRealtime()
                }
            }
        },
    ) {
    // Tema: alto contrasto sempre, oppure scuro la sera (dalle 21 alle 7).
    val hour by androidx.compose.runtime.produceState(java.time.LocalTime.now().hour) {
        while (true) { kotlinx.coroutines.delay(60_000); value = java.time.LocalTime.now().hour }
    }
    val look = TileLook(
        contrast = config.phone.theme == "contrast",
        night = config.phone.theme == "night" && (hour >= 21 || hour < 7),
        holdToOpen = config.phone.holdToOpen,
        monoIcons = config.phone.appIcons == "mono",
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalTileLook provides look) {
    // Avvisi fissi: una sola riga in alto con il più importante e «+N»; toccandola si vede l'elenco.
    // La griglia si accorcia una volta sola (quando c'è almeno un avviso), non a ogni avviso in più.
    val context = androidx.compose.ui.platform.LocalContext.current
    val conn = if (config.phone.connectivityBanner) connectivityState() else 0
    val threshold = config.phone.batteryAlertPercent.takeIf { it > 0 } ?: 15
    val lowBattery = battery?.takeIf { !it.charging && it.level in 0..threshold }?.level
    var showAlerts by remember { androidx.compose.runtime.mutableStateOf(false) }
    val alerts = buildList {
        message?.let { m ->
            add(HomeAlert(
                if (m.from.isNotBlank()) stringResource(R.string.message_from, m.from) else stringResource(R.string.message_title),
                "message", Palette.Accent, Color.White, onOpenMessage,
            ) { MessageBanner(m, it) })
        }
        if (config.phone.permissionBanner && permissionProblems.isNotEmpty()) {
            // Nella riga solo il primo (quelli dell'SOS vengono prima), con «…» se ce ne sono altri: l'elenco completo è nella fascia.
            add(HomeAlert(stringResource(R.string.perm_banner, permissionProblems.first() + if (permissionProblems.size > 1) " …" else ""), "alert", Palette.WarnSoft, Palette.Ink, onFixPermissions) { PermissionBanner(permissionProblems, it) })
        }
        lowBattery?.let { lv -> add(HomeAlert(stringResource(R.string.home_battery_low, lv), "battery", Palette.Warn, Color.White, null) { BatteryBanner(lv) }) }
        if (conn != 0) add(HomeAlert(stringResource(if (conn == 1) R.string.conn_airplane else R.string.conn_offline), "web", Palette.WarnSoft, Palette.Ink, { openConnectivity(context, conn) }) { ConnectivityBanner(conn, it) })
        if (showSetHomeBanner) add(HomeAlert(stringResource(R.string.home_set_default), "home", Palette.Ink, Color.White, onSetHome) { SetHomeBanner(it) })
    }
    if (alerts.isEmpty()) showAlerts = false
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .background(if (look.contrast) Color.Black else if (look.night) Color(0xFF121212) else Palette.Ground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(Gap),
    ) {
        if (alerts.isNotEmpty()) AlertRow(alerts) { showAlerts = true }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            beyondViewportPageCount = 1,
        ) { index ->
            pages.getOrNull(index)?.let { PageGrid(it, config, launcher, onOpenSettings, badgeCounts) }
        }

        if (pages.size > 1) PageDots(pages.size, pagerState.currentPage)
    }
    // Avvisi brevi (numero mancante, app non disponibile…): sopra la griglia, che non si sposta.
    Hint.Host(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 16.dp, end = 16.dp, bottom = 56.dp))
    if (showAlerts) AlertList(alerts) { showAlerts = false }
    }
    }
    if (bedside) BedsideClock { bedside = false; lastTouch = android.os.SystemClock.elapsedRealtime() }
    }
}

/** Orologio da comodino: grande, grigio su nero, luminosità bassa. Un tocco torna alla Home. */
@Composable
private fun BedsideClock(onDismiss: () -> Unit) {
    var now by remember { androidx.compose.runtime.mutableStateOf(java.time.LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000L - System.currentTimeMillis() % 60_000L)
            now = java.time.LocalDateTime.now()
        }
    }
    val activity = androidx.compose.ui.platform.LocalContext.current as? android.app.Activity
    androidx.compose.runtime.DisposableEffect(Unit) {
        val w = activity?.window
        val before = w?.attributes?.screenBrightness
        w?.attributes = w?.attributes?.apply { screenBrightness = 0.08f }
        onDispose { w?.attributes = w?.attributes?.apply { screenBrightness = before ?: -1f } }
    }
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val date = now.format(java.time.format.DateTimeFormatter.ofPattern(android.text.format.DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), locale))
        .replaceFirstChar { it.titlecase(locale) }
    Box(
        Modifier.fillMaxSize().background(Color.Black).clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(app.semplicephone.reminders.ReminderTime.show(androidx.compose.ui.platform.LocalContext.current, now.toLocalTime()), color = Color(0xFFB8B8B8), fontSize = 120.sp, fontWeight = FontWeight.Bold)
            Text(date, color = Palette.Mute, fontSize = TextSize.Big, fontWeight = FontWeight.Bold)
        }
    }
}

/** Posizionamento assoluto per cella: supporta span w×h arbitrari validati dal repository. */
@Composable
private fun PageGrid(
    page: Page,
    config: LauncherConfig,
    launcher: TileLauncher,
    onOpenSettings: () -> Unit,
    badgeCounts: Map<String, Int>,
) {
    val packages = remember(page.tiles) { page.tiles.associate { it.id to launcher.badgePackages(it) } }
    val taps = remember { ArrayDeque<Long>() }
    val open by rememberUpdatedState(onOpenSettings)
    BoxWithConstraints(Modifier.fillMaxSize().secretTaps(taps) { open() }) {
        val cellW = (maxWidth - Gap * (page.cols - 1)) / page.cols
        val cellH = (maxHeight - Gap * (page.rows - 1)) / page.rows
        page.tiles.forEach { t ->
            TileView(
                tile = t,
                sos = config.sos,
                launcher = launcher,
                modifier0 = Modifier
                    .offset(x = (cellW + Gap) * t.col, y = (cellH + Gap) * t.row)
                    .size(width = cellW * t.w + Gap * (t.w - 1), height = cellH * t.h + Gap * (t.h - 1)),
                onSecretTap = onOpenSettings,
                badge = packages[t.id].orEmpty().sumOf { badgeCounts[it] ?: 0 },
            )
        }
    }
}

@Composable
private fun PageDots(count: Int, current: Int) {
    val desc = stringResource(R.string.home_page_of, current + 1, count)
    Row(
        Modifier.fillMaxWidth().semantics { contentDescription = desc },
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    ) {
        repeat(count) { i ->
            Box(
                Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .then(
                        if (i == current) Modifier.background(Palette.Ink)
                        else Modifier.border(2.dp, Palette.Ink, CircleShape),
                    ),
            )
        }
    }
}

@Composable
private fun BatteryBanner(level: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(Ui.ShapeSmall)
            .background(Palette.Warn)
            .padding(16.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(Symbols.get("battery"), null, Modifier.size(32.dp).padding(end = 8.dp), tint = Color.White)
            Text(
                stringResource(R.string.home_battery_low, level),
                color = Color.White,
                fontSize = TextSize.Label,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun MessageBanner(m: app.semplicephone.remote.FamilyMessage, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(Ui.ShapeSmall)
            .background(Palette.Accent)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.Icon(Symbols.get("message"), null, Modifier.size(32.dp).padding(end = 8.dp), tint = Color.White)
        Text(
            shown((if (m.from.isNotBlank()) stringResource(R.string.message_from, m.from) else stringResource(R.string.message_title)) +
                ": " + m.text.take(60) + (if (m.text.length > 60) "…" else "") + "\n" + stringResource(R.string.message_tap)),
            color = Color.White,
            fontSize = TextSize.Label,
            fontWeight = FontWeight.Bold,
            maxLines = 3,
        )
        }
    }
}

@Composable
private fun SetHomeBanner(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(Ui.ShapeSmall)
            .background(Palette.Ink)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Text(
            stringResource(R.string.home_set_default),
            color = Color.White,
            fontSize = TextSize.Body,
            fontWeight = FontWeight.Bold,
        )
    }
}

/**
 * Modalità aereo accesa o internet spento per errore: si vede in Home, si sente una volta,
 * e un pulsante grande apre la pagina giusta per sistemare.
 */
/**
 * Manca un permesso: «SemplicePhone non può: chiamata SOS, …». Un tocco chiede il permesso (o apre la
 * pagina di sistema giusta se Android non lo chiede più). Senza voce: chi sistema è di solito un familiare.
 */
@Composable
private fun PermissionBanner(problems: List<String>, onFix: () -> Unit) {
    val text = androidx.compose.ui.res.stringResource(R.string.perm_banner, problems.joinToString(", "))
    Row(
        Modifier.fillMaxWidth().clip(Ui.ShapeSmall).background(Palette.WarnSoft)
            .border(2.dp, Palette.Warn, Ui.ShapeSmall)
            .clickable(onClick = onFix)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Icon(Symbols.get("alert"), null, Modifier.size(24.dp).padding(end = 6.dp), tint = Palette.Warn)
        // Mai troncato e su tutta la larghezza (una colonna stretta spezzerebbe le parole): «Sistema ›» in coda.
        val fix = shown(androidx.compose.ui.res.stringResource(R.string.conn_fix))
        Text(
            androidx.compose.ui.text.buildAnnotatedString {
                append(shown(text))
                append("  ")
                pushStyle(androidx.compose.ui.text.SpanStyle(color = Palette.Warn))
                append(fix.replace(' ', '\u00A0'))
                pop()
            },
            color = Palette.Ink, fontSize = TextSize.Small, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f),
        )
    }
}

/** 0 = rete a posto, 1 = modalità aereo, 2 = internet spento. Detto a voce una volta per ogni volta che succede. */
@Composable
private fun connectivityState(): Int {
    val context = androidx.compose.ui.platform.LocalContext.current
    val state by androidx.compose.runtime.produceState(0) {
        while (true) {
            val airplane = android.provider.Settings.Global.getInt(context.contentResolver, android.provider.Settings.Global.AIRPLANE_MODE_ON, 0) == 1
            val cm = context.getSystemService(android.net.ConnectivityManager::class.java)
            val online = cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            value = when { airplane -> 1; !online -> 2; else -> 0 }
            kotlinx.coroutines.delay(10_000)
        }
    }
    if (state != 0) {
        val text = androidx.compose.ui.res.stringResource(if (state == 1) R.string.conn_airplane else R.string.conn_offline)
        // Dopo 15 s, per non confondere un attimo senza rete.
        androidx.compose.runtime.LaunchedEffect(state) { kotlinx.coroutines.delay(15_000); app.semplicephone.ui.Voice.speak(context, text) }
    }
    return state
}

private fun openConnectivity(context: android.content.Context, state: Int) {
    val action = if (state == 1) android.provider.Settings.ACTION_AIRPLANE_MODE_SETTINGS else android.provider.Settings.Panel.ACTION_INTERNET_CONNECTIVITY
    runCatching { context.startActivity(android.content.Intent(action).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

/** Un avviso fisso della Home: testo breve per la riga, azione al tocco, fascia completa per l'elenco. */
private class HomeAlert(
    val short: String, val symbol: String, val bg: Color, val fg: Color, val onClick: (() -> Unit)?,
    val full: @Composable (onClick: () -> Unit) -> Unit,
)

/** La riga in alto: l'avviso più importante e, se ce ne sono altri, «+N ›». */
@Composable
private fun AlertRow(alerts: List<HomeAlert>, onOpenList: () -> Unit) {
    val a = alerts.first()
    val more = alerts.size - 1
    Row(
        Modifier.fillMaxWidth().clip(Ui.ShapeSmall).background(a.bg)
            .then(if (a.bg == Palette.WarnSoft) Modifier.border(2.dp, Palette.Warn, Ui.ShapeSmall) else Modifier)
            .clickable { if (more > 0) onOpenList() else a.onClick?.invoke() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Icon(Symbols.get(a.symbol), null, Modifier.size(28.dp), tint = if (a.bg == Palette.WarnSoft) Palette.Warn else a.fg)
        FitText(shown(a.short), a.fg, TextSize.Label, Modifier.weight(1f).padding(horizontal = 10.dp), align = androidx.compose.ui.text.style.TextAlign.Start, maxLines = 4) // parole lunghe in tedesco maiuscolo
        if (more > 0) {
            Box(Modifier.clip(Ui.ShapeSmall).background(if (a.fg == Color.White) Color.White else Palette.Ink).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text("+$more ›", color = if (a.fg == Color.White) a.bg else Color.White, fontSize = TextSize.Body, fontWeight = FontWeight.Bold)
            }
        } else if (a.onClick != null) Text("›", color = a.fg, fontSize = TextSize.Title, fontWeight = FontWeight.Bold)
    }
}

/** Tutti gli avvisi, ognuno con la sua azione; la ✕ (o un tocco fuori) chiude. */
@Composable
private fun AlertList(alerts: List<HomeAlert>, onClose: () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onClose)
    Box(Modifier.fillMaxSize().background(Color(0x99000000)).clickable(onClick = onClose)) {
        Column(
            Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp).fillMaxWidth()
                .clip(Ui.ShapeBig).background(Color.White)
                .pointerInput(Unit) { detectTapGestures { } } // i tocchi sul riquadro non chiudono
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ToolHeader(stringResource(R.string.home_alerts_title), "alert", onClose)
            alerts.forEach { a -> a.full { onClose(); a.onClick?.invoke() } }
        }
    }
}

@Composable
private fun ConnectivityBanner(state: Int, onClick: () -> Unit) {
    val text = androidx.compose.ui.res.stringResource(if (state == 1) R.string.conn_airplane else R.string.conn_offline)
    Row(
        Modifier.fillMaxWidth().clip(Ui.ShapeSmall).background(Palette.WarnSoft)
            .border(3.dp, Palette.Warn, Ui.ShapeSmall)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Icon(Symbols.get("web"), null, Modifier.size(32.dp).padding(end = 8.dp), tint = Palette.Warn)
        // «SISTEMA ›» sotto il testo, non accanto: con il testo grande la frase finiva in una colonna stretta.
        Column(Modifier.weight(1f)) {
            Text(text, color = Palette.Ink, fontSize = TextSize.Label, fontWeight = FontWeight.Bold)
            Text(shown(androidx.compose.ui.res.stringResource(R.string.conn_fix)), color = Palette.Warn, fontSize = TextSize.Label, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.End))
        }
    }
}
