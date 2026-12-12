package app.semplicephone

import app.semplicephone.ui.Ui
import app.semplicephone.ui.TextSize
import app.semplicephone.ui.Palette
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import app.semplicephone.data.AppCatalog
import app.semplicephone.data.AppEntry
import app.semplicephone.data.ConfigRepository
import app.semplicephone.data.Contacts
import app.semplicephone.launch.Permissions
import app.semplicephone.launch.TileLauncher
import app.semplicephone.model.LauncherConfig
import app.semplicephone.model.Tile
import app.semplicephone.model.TileIcon
import app.semplicephone.model.IconKind
import app.semplicephone.model.TileType
import app.semplicephone.security.PinStore
import app.semplicephone.sos.SosScreen
import app.semplicephone.reminders.ReminderScheduler
import app.semplicephone.ui.settings.RemindersEditor
import app.semplicephone.ui.settings.RemoteScreen
import app.semplicephone.remote.RemoteClient
import app.semplicephone.ui.settings.ProtectionScreen
import app.semplicephone.admin.Protection as DeviceProtection
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.semplicephone.ui.AppSearchScreen
import app.semplicephone.ui.HomeScreen
import app.semplicephone.ui.SempliceTheme
import app.semplicephone.ui.settings.LayoutEditor
import app.semplicephone.ui.settings.PinMode
import app.semplicephone.ui.settings.PinScreen
import app.semplicephone.ui.settings.SosEditor
import app.semplicephone.ui.settings.TileEditor
import app.semplicephone.ui.settings.PhoneEditor
import app.semplicephone.launch.ShortcutPins
import app.semplicephone.phone.PhoneGuard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Navigazione minima a stati: niente back stack di sistema, ogni schermata sa dove torna. */
sealed interface Screen {
    data object Home : Screen
    data class Pin(val mode: PinMode, val then: Screen) : Screen
    data object Layout : Screen
    data class EditTile(val pageIndex: Int, val tile: Tile, val isNew: Boolean) : Screen
    data object Sos : Screen
    data object Protection : Screen
    data object SosCountdown : Screen
    data object Reminders : Screen
    data object Remote : Screen
    data object Phone : Screen
    /** Copie della configurazione (senza portale). */
    data object Backup : Screen
    /** Ricerca delle app (riquadro «Cerca app»): non serve il PIN. */
    data object Search : Screen
    /** Radio del riquadro [tile]. */
    data class Radio(val tile: Tile) : Screen
    data class Video(val uri: String) : Screen
    data class Album(val tile: app.semplicephone.model.Tile, val index: Int) : Screen
    /** Lente, «dove sono», «mi chiami?», musica, notizie. */
    data class Tool(val tile: Tile) : Screen
    /** Scheda per i soccorritori (dalla schermata SOS). */
    data object Emergency : Screen
    /** Modelli pronti; [firstTime] alla prima apertura delle impostazioni. */
    data class Templates(val firstTime: Boolean) : Screen
    /** Conferma del collegamento a un portale arrivato dal QR (dopo il PIN). */
    data class Pair(val target: app.semplicephone.remote.PairLink.Target) : Screen
    /** Wizard di primo avvio; [rerun] = «Rifai il wizard» dalle impostazioni (dietro al PIN). */
    data class Wizard(val rerun: Boolean) : Screen
    /** Ultima schermata del wizard: permessi, PIN, portale, prove. */
    data object WizardFinish : Screen
}

class MainActivity : ComponentActivity() {
    companion object {
        /** Avvia subito la schermata SOS (dopo una caduta senza risposta). */
        const val EXTRA_SOS = "sos"
    }


    private lateinit var repo: ConfigRepository
    private lateinit var launcher: TileLauncher
    private lateinit var pins: PinStore
    private lateinit var catalog: AppCatalog
    private lateinit var contacts: Contacts
    private lateinit var protection: DeviceProtection
    private lateinit var scheduler: ReminderScheduler
    private lateinit var wizard: app.semplicephone.wizard.WizardStore
    private var wizLang by mutableStateOf("")
    private var phoneLang by mutableStateOf("")
    /** Dove torna «Gestione da remoto»: l'editor o la fine del wizard. */
    private var remoteBack by mutableStateOf<Screen>(Screen.Layout)

    /** Picker contatti o dialog permessi aperti dall'editor: non richiudere le impostazioni in onStop. */
    /**
     * Pagina di sistema o altra app aperta da qui (permessi, ruoli, selettori, browser): le
     * impostazioni restano aperte. Si azzera solo al primo tocco sull'app dopo il ritorno, così più
     * richieste in fila (es. Contatti + filtro chiamate) non fanno perdere la bozza.
     */
    private var externalActivity = false
    /** Momento in cui si è lasciata l'app con le impostazioni aperte (0 = no). */
    private var leftAt = 0L
    private val screenOff = object : android.content.BroadcastReceiver() {
        override fun onReceive(c: android.content.Context, i: Intent) { if (screen != Screen.Home && screen != Screen.SosCountdown) closeSettings() }
    }
    private var permissionsTick by mutableIntStateOf(0)

    private val homePressCount = mutableIntStateOf(0)
    private val needsHomeRole = mutableStateOf(false)

    private var screen by mutableStateOf<Screen>(Screen.Home)
    private var draft by mutableStateOf<LauncherConfig?>(null)
    private var editPage by mutableIntStateOf(0)
    private var saveError by mutableStateOf<String?>(null)
    private var apps by mutableStateOf<List<AppEntry>>(emptyList())

    private val requestRole =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { permissionsTick++ }
    private val requestHomeRole =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { refreshHomeRole() }

    private val requestPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissionsTick++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        repo = ConfigRepository.get(applicationContext)
        // Schermo spento con le impostazioni aperte (anche mentre si è in una pagina di sistema): si richiudono.
        androidx.core.content.ContextCompat.registerReceiver(this, screenOff, android.content.IntentFilter(Intent.ACTION_SCREEN_OFF), androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
        if (intent?.getBooleanExtra(EXTRA_SOS, false) == true) screen = Screen.SosCountdown
        contacts = Contacts(applicationContext)
        protection = DeviceProtection(applicationContext)
        scheduler = ReminderScheduler(applicationContext)
        wizard = app.semplicephone.wizard.WizardStore(applicationContext)
        wizLang = wizard.wizardLang
        phoneLang = wizard.phoneLang
        launcher = TileLauncher(this, contacts, onSos = ::onSosRequested, onSearch = ::openSearch, onRadio = { screen = Screen.Radio(it) }, onVideo = { screen = Screen.Video(it) }, onAlbum = { t, i -> screen = Screen.Album(t, i) }, onTool = { screen = Screen.Tool(it) })
        pins = PinStore(applicationContext)
        catalog = AppCatalog(applicationContext)
        apps = catalog.roles()
        if (savedInstanceState == null) handlePairLink(intent)
        lifecycleScope.launch {
            repo.load()
            maybeStartWizard()
            // Riallinea gli allarmi a ogni avvio (es. dopo un aggiornamento o un restore).
            scheduler.scheduleAll(repo.config.value)
            RemoteClient.schedule(applicationContext)
        }

        onBackPressedDispatcher.addCallback(this) { goBack() }

        setContent {
            val stored by repo.config.collectAsStateWithLifecycle()
            val familyMessage by app.semplicephone.remote.FamilyMessages.current.collectAsStateWithLifecycle()
            // Nomi e testi predefiniti nella lingua attuale (anche se creati in un'altra lingua).
            val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
            val config = androidx.compose.runtime.remember(stored, locale) {
                app.semplicephone.data.LocalizedDefaults.apply(this@MainActivity, stored)
            }
            // Maiuscole solo dove arriva chi usa il telefono, non nelle impostazioni della famiglia.
            val senior = screen.let { it is Screen.Home || it is Screen.SosCountdown || it is Screen.Search || it is Screen.Radio || it is Screen.Video || it is Screen.Album || it is Screen.Tool || it is Screen.Emergency }
            SempliceTheme(caps = config.phone.uppercase && senior) {
                when (val s = screen) {
                    Screen.Home -> HomeScreen(
                        config = config,
                        launcher = launcher,
                        homePressCount = homePressCount.intValue,
                        showSetHomeBanner = needsHomeRole.value,
                        onSetHome = ::askHomeRole,
                        onOpenSettings = ::openSettings,
                        message = familyMessage,
                        permissionProblems = remember(config, permissionsTick) {
                            if (config.phone.permissionBanner) Permissions.problems(this@MainActivity, config, homeOnly = true) else emptyList()
                        },
                        onFixPermissions = { fixPermissions(config) },
                        onOpenMessage = {
                            runCatching { startActivity(Intent(this@MainActivity, app.semplicephone.remote.MessageActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        },
                    )
                    is Screen.Pin -> PinScreen(
                        store = pins,
                        mode = s.mode,
                        onSuccess = { navigate(s.then) },
                        // draft esiste solo dopo un PIN corretto: annullare un cambio PIN torna all'editor.
                        onCancel = { if (s.then == Screen.WizardFinish) screen = Screen.WizardFinish else if (draft != null) screen = Screen.Layout else closeSettings() },
                    )
                    Screen.Layout -> draft?.let { d ->
                        LayoutEditor(
                            draft = d,
                            pageIndex = editPage.coerceIn(0, d.pages.lastIndex),
                            error = saveError,
                            onPageIndex = { editPage = it },
                            onDraftChange = { draft = it },
                            onEditTile = { p, t -> screen = Screen.EditTile(p, t, isNew = false) },
                            onAddTile = { p, c, r -> screen = Screen.EditTile(p, newTile(c, r), isNew = true) },
                            onSave = ::saveDraft,
                            onExit = ::closeSettings,
                            missingPermissions = remember(d, permissionsTick) { Permissions.missing(this@MainActivity, d) },
                            onRequestPermissions = { askPermissions(d) },
                            missingSpecial = remember(d, permissionsTick) { Permissions.missingSpecial(this@MainActivity, d) },
                            onOpenSpecial = { sp ->
                                val role = Permissions.roleIntent(this@MainActivity, sp)
                                if (role != null) runCatching { requestRole.launch(role) } else Permissions.openSpecial(this@MainActivity, sp)
                            },
                            onExternalStart = { externalActivity = true },
                            restrictionHelp = remember(d, permissionsTick) {
                                app.semplicephone.launch.Restrictions.likelyRestricted(this@MainActivity) && (
                                    Permissions.missing(this@MainActivity, d).any { app.semplicephone.launch.Restrictions.isRestrictedPermission(it.permission) } ||
                                        Permissions.missingSpecial(this@MainActivity, d).any { it.key == "badges" })
                            },
                            extraSections = {
                                val row = Modifier.fillMaxWidth().heightIn(min = Ui.HeightSettings)
                                @Composable fun Item(label: String, onClick: () -> Unit) = OutlinedButton(onClick = onClick, modifier = row) { Text(label) }
                                @Composable fun Group(title: Int) = Text(stringResource(title), fontSize = TextSize.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Palette.Ink, modifier = Modifier.padding(top = 8.dp))
                                if (wizard.skipped && !wizard.done) app.semplicephone.ui.BigButton(
                                    stringResource(R.string.wiz_complete), app.semplicephone.ui.Tone.Accent, height = Ui.HeightRow, textSize = TextSize.Label,
                                ) { screen = Screen.Wizard(rerun = false) }
                                Group(R.string.group_people)
                                Item(stringResource(R.string.layout_sos_numbers)) { screen = Screen.Sos }
                                Item(stringResource(R.string.layout_reminders, d.reminders.size)) { screen = Screen.Reminders }
                                Group(R.string.group_phone)
                                Item(stringResource(R.string.layout_phone_settings)) { screen = Screen.Phone }
                                if (android.os.Build.VERSION.SDK_INT >= 33) {
                                    // Lingua solo per SemplicePhone (pagina di sistema «Lingua dell'app»).
                                    Item(stringResource(R.string.layout_language)) {
                                        externalActivity = true
                                        runCatching {
                                            startActivity(
                                                android.content.Intent(android.provider.Settings.ACTION_APP_LOCALE_SETTINGS, android.net.Uri.parse("package:$packageName")),
                                            )
                                        }
                                    }
                                    Text(stringResource(R.string.language_hint), fontSize = TextSize.Small, color = Palette.Mute)
                                }
                                Group(R.string.group_family)
                                Item(stringResource(R.string.layout_remote)) { screen = Screen.Remote }
                                Group(R.string.group_restart)
                                Item(stringResource(R.string.wiz_rerun)) { wizard.step = null; screen = Screen.Wizard(rerun = true) }
                                Item(stringResource(R.string.tpl_title)) { screen = Screen.Templates(false) }
                                Group(R.string.group_security)
                                Item(stringResource(R.string.layout_change_pin)) { screen = Screen.Pin(PinMode.CREATE, then = Screen.Layout) }
                                Item(stringResource(R.string.layout_protection)) { screen = Screen.Protection }
                                Group(R.string.group_copies)
                                Item(stringResource(R.string.backup_title)) { screen = Screen.Backup }
                            },
                        )
                    }
                    is Screen.EditTile -> draft?.let { d ->
                        val page = d.pages[s.pageIndex]
                        TileEditor(
                            initial = s.tile,
                            page = page,
                            isNew = s.isNew,
                            sos = d.sos,
                            sosCountElsewhere = d.pages.sumOf { p -> p.tiles.count { it.type == TileType.SOS && it.id != s.tile.id } },
                            apps = apps,
                            launcher = launcher,
                            onSave = { t -> draft = d.withTile(s.pageIndex, t); screen = Screen.Layout },
                            onDelete = { draft = d.withoutTile(s.pageIndex, s.tile.id); screen = Screen.Layout },
                            onCancel = { screen = Screen.Layout },
                            onExternalStart = { externalActivity = true },
                            pageCount = d.pages.size,
                            pageIndex = s.pageIndex,
                            onMove = { t, n ->
                                val moved = ConfigRepository.placeOnPage(d.pages[n], t)
                                if (moved != null) { draft = d.withoutTile(s.pageIndex, t.id).withTile(n, moved); screen = Screen.Layout }
                                moved != null
                            },
                        )
                    }
                    Screen.Reminders -> draft?.let { d ->
                        RemindersEditor(
                            initial = d.reminders,
                            scheduler = scheduler,
                            onSave = { draft = d.copy(reminders = it); screen = Screen.Layout },
                            onCancel = { screen = Screen.Layout },
                            onExternalStart = { externalActivity = true },
                        )
                    }
                    Screen.Remote -> RemoteScreen(onBack = { screen = remoteBack; remoteBack = Screen.Layout })
                    is Screen.Wizard -> draft?.let { d ->
                        val stored = wizard.answers
                        app.semplicephone.wizard.WizardScreen(
                            base = d,
                            initial = stored ?: if (s.rerun) app.semplicephone.wizard.WizardEngine.fromConfig(d) else app.semplicephone.wizard.WizardAnswers(),
                            startStep = if (s.rerun) app.semplicephone.wizard.Step.SECTIONS
                                else wizard.step?.let { st -> runCatching { app.semplicephone.wizard.Step.valueOf(st) }.getOrNull() } ?: app.semplicephone.wizard.Step.LANG,
                            rerun = s.rerun,
                            wizardLang = wizLang,
                            phoneLang = phoneLang,
                            contacts = contacts,
                            hasModel = wizard.hasModel(),
                            onLang = { w, p -> wizard.wizardLang = w; wizard.phoneLang = p; wizLang = w; phoneLang = p },
                            onProgress = { a, st -> wizard.answers = a; wizard.step = st.name },
                            onSkip = { wizard.skipped = true; closeSettings() },
                            onExit = { if (s.rerun) screen = Screen.Layout else closeSettings() },
                            onRestorePortal = { wizard.done = true; remoteBack = Screen.Layout; screen = Screen.Remote },
                            onRestoreFile = { wizard.done = true; screen = Screen.Backup },
                            onUseModel = { wizard.model() },
                            onExternalStart = { externalActivity = true },
                            onFinish = { cfg, a -> wizard.answers = a; saveWizard(cfg) },
                        )
                    }
                    Screen.WizardFinish -> draft?.let { d ->
                        val a = wizard.answers ?: app.semplicephone.wizard.WizardAnswers()
                        app.semplicephone.wizard.WizardFinish(
                            cfg = d,
                            answers = a,
                            wizardLang = wizLang,
                            pinSet = pins.isSet(),
                            missingPermissions = remember(d, permissionsTick) { Permissions.missing(this@MainActivity, d) },
                            missingSpecial = remember(d, permissionsTick) { Permissions.missingSpecial(this@MainActivity, d) },
                            names = { contacts.displayName(it) },
                            onPermissions = { askPermissions(d) },
                            onSpecial = { sp ->
                                externalActivity = true
                                val role = Permissions.roleIntent(this@MainActivity, sp)
                                if (role != null) runCatching { requestRole.launch(role) } else Permissions.openSpecial(this@MainActivity, sp)
                            },
                            onPin = { screen = Screen.Pin(PinMode.CREATE, then = Screen.WizardFinish) },
                            onPortal = { remoteBack = Screen.WizardFinish; screen = Screen.Remote },
                            onInvite = {
                                externalActivity = true
                                val text = app.semplicephone.wizard.localized(this@MainActivity, wizLang).getString(R.string.wiz_invite_text, a.name.ifBlank { "" }, getString(R.string.wiz_invite_url))
                                runCatching { startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null)) }
                            },
                            onTestCall = d.pages.flatMap { it.tiles }.firstOrNull { it.type == TileType.CALL }?.let { t ->
                                { externalActivity = true; launcher.launch(t, d.sos) }
                            },
                            onSaveModel = { wizard.saveModel(a) },
                            onDone = ::finishWizard,
                        )
                    }
                    is Screen.Templates -> draft?.let { d ->
                        app.semplicephone.ui.settings.TemplatesScreen(
                            firstTime = s.firstTime,
                            onPick = { t ->
                                draft = app.semplicephone.data.Template.apply(this@MainActivity, t, d) { key ->
                                    !key.contains('.') || runCatching { packageManager.getPackageInfo(key, 0) }.isSuccess
                                }
                                editPage = 0
                                screen = Screen.Layout
                            },
                            onSkip = { screen = Screen.Layout },
                        )
                    }
                    Screen.Backup -> draft?.let { d ->
                        app.semplicephone.ui.settings.BackupScreen(
                            current = d,
                            onLoad = { draft = it; screen = Screen.Layout },
                            onReset = { lifecycleScope.launch { draft = repo.defaultConfig(); editPage = 0; screen = Screen.Layout } },
                            onBack = { screen = Screen.Layout },
                            onExternalStart = { externalActivity = true },
                        )
                    }
                    Screen.Phone -> draft?.let { d ->
                        PhoneEditor(
                            initial = d.phone,
                            hasSosNumbers = d.sos.numbers.isNotEmpty(),
                            onSave = { draft = d.copy(phone = it); screen = Screen.Layout },
                            onCancel = { screen = Screen.Layout },
                            onExternalStart = { externalActivity = true },
                            weatherTiles = d.pages.flatMapIndexed { i, pg ->
                                pg.tiles.filter { it.type == app.semplicephone.model.TileType.WEATHER && it.target.isNotBlank() }
                                    .map { it.id to getString(R.string.phone_weather_tile_name, it.label.ifBlank { getString(R.string.type_weather) }, i + 1) }
                            },
                        )
                    }
                    Screen.Protection -> ProtectionScreen(protection, onBack = { screen = Screen.Layout })
                    is Screen.Radio -> app.semplicephone.radio.RadioScreen(s.tile, onClose = { screen = Screen.Home })
                    is Screen.Album -> app.semplicephone.ui.AlbumViewer(s.tile, s.index, onClose = { screen = Screen.Home })
                    is Screen.Video -> app.semplicephone.ui.VideoPlayer(android.net.Uri.parse(s.uri), stringResource(R.string.video_close), onClose = { screen = Screen.Home })
                    is Screen.Tool -> when (s.tile.type) {
                        TileType.MAGNIFIER -> app.semplicephone.tools.MagnifierScreen(onClose = { screen = Screen.Home })
                        TileType.AGENDA -> app.semplicephone.tools.AgendaScreen(s.tile, config.reminders, onClose = { screen = Screen.Home })
                        TileType.WHERE_AM_I -> app.semplicephone.tools.WhereAmIScreen(
                            sosNumbers = config.sos.numbers, nameOf = { contacts.displayName(it) },
                            onCall = { n -> launcher.launch(Tile("where-call", 0, 0, type = TileType.CALL, target = n), config.sos) },
                            onClose = { screen = Screen.Home },
                        )
                        TileType.CALL_ME -> app.semplicephone.tools.CallMeScreen(
                            s.tile,
                            onSmsComposer = { n, text ->
                                externalActivity = true
                                runCatching { startActivity(Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:$n")).putExtra("sms_body", text)) }
                            },
                            onClose = { screen = Screen.Home },
                        )
                        TileType.NEWS -> app.semplicephone.tools.NewsScreen(
                            s.tile,
                            onOpen = { url ->
                                externalActivity = true
                                app.semplicephone.launch.HomeButton.forNextApp(true)
                                runCatching { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
                            },
                            onClose = { screen = Screen.Home },
                        )
                        TileType.MUSIC -> {
                            val songs by androidx.compose.runtime.produceState<List<app.semplicephone.model.Station>?>(null, s.tile) {
                                value = withContext(Dispatchers.IO) {
                                    app.semplicephone.data.Album.songs(this@MainActivity, s.tile).map { app.semplicephone.model.Station(it.name.substringBeforeLast('.'), it.ref) }
                                }
                            }
                            app.semplicephone.radio.RadioScreen(s.tile, onClose = { screen = Screen.Home }, songs = songs ?: emptyList())
                        }
                        else -> androidx.compose.runtime.LaunchedEffect(Unit) { screen = Screen.Home }
                    }
                    Screen.Emergency -> app.semplicephone.sos.EmergencyScreen(config.emergency, onClose = { screen = Screen.Home })
                    is Screen.Pair -> app.semplicephone.ui.settings.PairScreen(
                        target = s.target,
                        current = app.semplicephone.remote.RemoteSettings(this@MainActivity).let { r ->
                            if (r.enabled && r.url.isNotBlank()) app.semplicephone.remote.PairLink.Target(r.url, r.publicKey).host else ""
                        },
                        onConfirm = {
                            app.semplicephone.remote.RemoteSettings(this@MainActivity).connect(s.target.url, s.target.key)
                            app.semplicephone.remote.RemoteClient.schedule(applicationContext)
                            // Si apre «Gestione da remoto» per vedere l'esito del primo collegamento.
                            navigate(Screen.Layout)
                            screen = Screen.Remote
                        },
                        onCancel = { closeSettings() },
                    )
                    Screen.Search -> AppSearchScreen(
                        apps = searchApps,
                        launcher = launcher,
                        sos = config.sos,
                        onClose = { screen = Screen.Home },
                        onExternalStart = { externalActivity = true },
                    )
                    Screen.SosCountdown -> SosScreen(
                        cfg = config.sos,
                        launcher = launcher,
                        contactNames = { contacts.displayName(it) },
                        onDone = { screen = Screen.Home },
                        emergency = config.emergency,
                        onEmergency = { screen = Screen.Emergency },
                    )
                    Screen.Sos -> draft?.let { d ->
                        SosEditor(
                            initial = d.sos,
                            emergency = d.emergency,
                            onSave = { sos, em -> draft = d.copy(sos = sos, emergency = em); screen = Screen.Layout },
                            onCancel = { screen = Screen.Layout },
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        app.semplicephone.safety.Safety.markUsed(this)
        app.semplicephone.remote.FamilyMessages.refresh(this)
        // Tornati dopo più di 2 minuti in un'altra app (non aperta da qui): serve di nuovo il PIN.
        if (leftAt > 0 && System.currentTimeMillis() - leftAt > 2 * 60_000L && screen != Screen.SosCountdown) closeSettings()
        leftAt = 0
        permissionsTick++
        refreshHomeRole()
        if (::wizard.isInitialized) maybeStartWizard()
        lifecycleScope.launch(Dispatchers.IO) { runCatching { PhoneGuard.checkAll(applicationContext) } }
    }

    /** Uscendo dall'app (schermo spento, altra app) le impostazioni si richiudono: serve di nuovo il PIN. */
    override fun onStop() {
        super.onStop()
        // L'SOS in corso non si interrompe se lo schermo si spegne o parte la chiamata.
        if (screen == Screen.Home || screen == Screen.SosCountdown) return
        val interactive = getSystemService(android.os.PowerManager::class.java).isInteractive
        if (!interactive) closeSettings() else if (!externalActivity) leftAt = System.currentTimeMillis()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        externalActivity = false
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenOff) }
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(EXTRA_SOS, false)) { screen = Screen.SosCountdown; return }
        if (handlePairLink(intent)) return
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            if (screen != Screen.Home) closeSettings() else homePressCount.intValue++
        }
    }

    /**
     * Link semplicephone://pair dalla pagina del portale: prima il PIN delle impostazioni, poi la
     * conferma col nome del sito. Senza PIN chiunque potrebbe mandare un link e prendersi il telefono.
     */
    private fun handlePairLink(intent: Intent?): Boolean {
        if (intent?.action != Intent.ACTION_VIEW || intent.scheme != "semplicephone") return false
        val target = app.semplicephone.remote.PairLink.parse(intent.dataString)
        if (target == null) {
            app.semplicephone.ui.Hint.show(this, getString(R.string.pair_invalid))
            return true
        }
        screen = Screen.Pin(if (pins.isSet()) PinMode.ENTER else PinMode.CREATE, then = Screen.Pair(target))
        return true
    }

    /** Primo avvio (niente PIN, niente configurazione salvata, wizard mai finito né saltato): parte il wizard. */
    private fun maybeStartWizard() {
        val first = !wizard.done && !wizard.skipped && !pins.isSet() && !java.io.File(filesDir, "config.json").exists()
        if (first && screen == Screen.Home) navigate(Screen.Wizard(rerun = false))
    }

    /** Salva la configurazione del wizard (come «Salva» nell'editor) e passa alla schermata finale. */
    private fun saveWizard(cfg: LauncherConfig) {
        draft = cfg
        lifecycleScope.launch {
            runCatching { repo.save(cfg) }
                .onSuccess {
                    scheduler.scheduleAll(cfg)
                    withContext(Dispatchers.IO) {
                        ShortcutPins.sync(applicationContext, cfg)
                        PhoneGuard.checkAll(applicationContext)
                    }
                    val remote = app.semplicephone.remote.RemoteSettings(applicationContext)
                    remote.configLocalAt = System.currentTimeMillis()
                    if (remote.enabled) app.semplicephone.remote.RemoteClient.syncNow(applicationContext)
                    wizard.done = true
                    wizard.skipped = false
                    wizard.step = null
                    screen = Screen.WizardFinish
                }
                .onFailure { app.semplicephone.ui.Hint.show(this@MainActivity, it.message ?: it.javaClass.simpleName) }
        }
    }

    /** Fine del wizard: la lingua scelta per il telefono si applica adesso (Android ricrea la schermata). */
    private fun finishWizard() {
        closeSettings()
        val tag = phoneLang
        if (tag.isNotBlank() && android.os.Build.VERSION.SDK_INT >= 33) {
            val lm = getSystemService(android.app.LocaleManager::class.java)
            if (lm.applicationLocales.toLanguageTags() != tag && resources.configuration.locales[0].language != tag) {
                lm.applicationLocales = android.os.LocaleList.forLanguageTags(tag)
            }
        }
    }

    private fun openSettings() {
        // Prima volta (nessun PIN, nessuna configurazione salvata): si parte dai modelli pronti.
        val first = !pins.isSet() && !java.io.File(filesDir, "config.json").exists()
        screen = Screen.Pin(if (pins.isSet()) PinMode.ENTER else PinMode.CREATE, then = if (first) Screen.Templates(true) else Screen.Layout)
    }

    private fun navigate(target: Screen) {
        if ((target == Screen.Layout || target is Screen.Templates || target is Screen.Wizard || target == Screen.WizardFinish) && draft == null) {
            draft = app.semplicephone.ui.settings.migrateColors(app.semplicephone.data.LocalizedDefaults.apply(this, repo.config.value))
            editPage = 0
            saveError = null
            lifecycleScope.launch { apps = withContext(Dispatchers.IO) { catalog.load() } }
        }
        screen = target
    }

    private fun closeSettings() {
        draft = null
        saveError = null
        screen = Screen.Home
    }

    private fun goBack() {
        screen = when (screen) {
            Screen.Home -> Screen.Home
            is Screen.Pin -> if (draft != null) Screen.Layout else { closeSettings(); Screen.Home }
            Screen.Layout -> { closeSettings(); Screen.Home }
            is Screen.EditTile, Screen.Sos, Screen.Protection, Screen.Reminders, Screen.Remote, Screen.Phone, Screen.Backup, is Screen.Templates -> Screen.Layout
            is Screen.Pair -> { closeSettings(); Screen.Home }
            is Screen.Wizard -> if ((screen as Screen.Wizard).rerun) Screen.Layout else { closeSettings(); Screen.Home }
            Screen.WizardFinish -> { closeSettings(); Screen.Home }
            Screen.SosCountdown, Screen.Search, is Screen.Radio, is Screen.Video, is Screen.Album, is Screen.Tool, Screen.Emergency -> Screen.Home
        }
    }

    private fun saveDraft() {
        val d = draft ?: return
        lifecycleScope.launch {
            runCatching { repo.save(d) }
                .onSuccess {
                    scheduler.scheduleAll(d)
                    withContext(Dispatchers.IO) {
                        ShortcutPins.sync(applicationContext, d)
                        PhoneGuard.checkAll(applicationContext)
                        app.semplicephone.data.Media.cleanup(applicationContext, d)
                    }
                    // Modifica fatta sul telefono: si manda subito al portale, che la mostra nell'editor web.
                    val remote = app.semplicephone.remote.RemoteSettings(applicationContext)
                    remote.configLocalAt = System.currentTimeMillis()
                    if (remote.enabled) app.semplicephone.remote.RemoteClient.syncNow(applicationContext)
                    askPermissions(d)
                    closeSettings()
                }
                .onFailure { saveError = it.message ?: it.javaClass.simpleName }
        }
    }

    /**
     * Dal riquadro in Home: chiede il primo permesso che manca (la chiamata SOS per prima). Se Android
     * non mostra più la richiesta (rifiutato due volte), apre le «Informazioni app» di SemplicePhone,
     * dove si va su Autorizzazioni. Se mancano solo accessi speciali, apre la loro pagina.
     */
    private fun fixPermissions(cfg: LauncherConfig) {
        val perm = Permissions.firstMissing(this, cfg)
        if (perm != null) {
            val asked = getSharedPreferences("permissions", MODE_PRIVATE)
            val askedBefore = asked.getBoolean(perm, false)
            if (askedBefore && !shouldShowRequestPermissionRationale(perm)) {
                Permissions.openSystemPage(this, Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:$packageName")))
            } else {
                asked.edit().putBoolean(perm, true).apply()
                // Con la richiesta si chiedono insieme anche gli altri che mancano.
                val all = (listOf(perm) + Permissions.missing(this, cfg).map { it.permission }).distinct()
                runCatching { requestPermissions.launch(all.toTypedArray()) }
            }
            return
        }
        val sp = Permissions.firstMissingSpecial(this, cfg) ?: return
        val role = Permissions.roleIntent(this, sp)
        if (role != null) runCatching { requestRole.launch(role) } else Permissions.openSpecial(this, sp)
    }

    private fun askPermissions(cfg: LauncherConfig) {
        protection.grantRuntimePermissions(Permissions.required(this, cfg).map { it.permission })
        val missing = Permissions.missing(this, cfg).map { it.permission }.distinct()
        if (missing.isNotEmpty()) {
            externalActivity = true
            getSharedPreferences("permissions", MODE_PRIVATE).edit().apply { missing.forEach { putBoolean(it, true) } }.apply()
            requestPermissions.launch(missing.toTypedArray())
        }
    }

    /** App per la ricerca: elenco aggiornato a ogni apertura (app installate o tolte nel frattempo). */
    private var searchApps by mutableStateOf<List<app.semplicephone.data.AppEntry>?>(null)

    private fun openSearch() {
        searchApps = null
        screen = Screen.Search
        lifecycleScope.launch {
            searchApps = withContext(Dispatchers.IO) { catalog.load().filterNot { it.target.startsWith("@") } }
        }
    }

    private fun onSosRequested() {
        if (repo.config.value.sos.numbers.isNotEmpty()) screen = Screen.SosCountdown
    }

    private fun newTile(col: Int, row: Int) = Tile(
        id = "t" + System.currentTimeMillis().toString(36),
        col = col,
        row = row,
        type = TileType.APP,
        target = "@dialer",
        label = getString(R.string.label_phone),
        icon = TileIcon(IconKind.AUTO),
        color = "#1F4FA8",
    )

    private fun roleManager(): RoleManager = getSystemService(RoleManager::class.java)

    private fun refreshHomeRole() {
        val rm = roleManager()
        needsHomeRole.value = rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)
    }

    private fun askHomeRole() {
        val rm = roleManager()
        if (rm.isRoleAvailable(RoleManager.ROLE_HOME)) {
            requestHomeRole.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
        }
    }
}

private fun LauncherConfig.withTile(pageIndex: Int, tile: Tile): LauncherConfig = copy(
    pages = pages.mapIndexed { i, p ->
        if (i != pageIndex) p
        else p.copy(tiles = if (p.tiles.any { it.id == tile.id }) p.tiles.map { if (it.id == tile.id) tile else it } else p.tiles + tile)
    },
)

private fun LauncherConfig.withoutTile(pageIndex: Int, id: String): LauncherConfig = copy(
    pages = pages.mapIndexed { i, p -> if (i != pageIndex) p else p.copy(tiles = p.tiles.filterNot { it.id == id }) },
)
