package app.semplicephone.ui.settings

import app.semplicephone.ui.Ui
import app.semplicephone.ui.TextSize
import androidx.compose.foundation.layout.heightIn
import app.semplicephone.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.semplicephone.BuildConfig
import app.semplicephone.model.PhoneConfig
import app.semplicephone.ui.Palette

/** Suoneria protetta, avviso batteria, pallini e comando SMS (si applica con Salva). */
@Composable
fun PhoneEditor(
    initial: PhoneConfig, hasSosNumbers: Boolean, onSave: (PhoneConfig) -> Unit, onCancel: () -> Unit,
    onExternalStart: () -> Unit = {},
    /** Riquadri Meteo con una città (id → nome), per scegliere da dove buongiorno e caldo prendono il tempo. */
    weatherTiles: List<Pair<String, String>> = emptyList(),
) {
    var p by remember { mutableStateOf(initial) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val roles = remember { context.getSystemService(android.app.role.RoleManager::class.java) }
    var screening by remember { mutableStateOf(roles.isRoleHeld(android.app.role.RoleManager.ROLE_CALL_SCREENING)) }
    val askScreening = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
    ) { screening = roles.isRoleHeld(android.app.role.RoleManager.ROLE_CALL_SCREENING) }
    fun requestScreening() {
        if (!screening && roles.isRoleAvailable(android.app.role.RoleManager.ROLE_CALL_SCREENING)) {
            onExternalStart()
            askScreening.launch(roles.createRequestRoleIntent(android.app.role.RoleManager.ROLE_CALL_SCREENING))
        }
    }
    val askRedirect = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
    ) { }
    /** Blocco chiamate e chiamate lunghe: SemplicePhone come app di reindirizzamento chiamate. */
    fun requestRedirect() {
        val r = android.app.role.RoleManager.ROLE_CALL_REDIRECTION
        if (roles.isRoleAvailable(r) && !roles.isRoleHeld(r)) { onExternalStart(); runCatching { askRedirect.launch(roles.createRequestRoleIntent(r)) } }
    }
    fun contactsGranted() = androidx.core.content.ContextCompat.checkSelfPermission(
        context, android.Manifest.permission.READ_CONTACTS,
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    var contacts by remember { mutableStateOf(contactsGranted()) }
    val askContacts = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { contacts = contactsGranted() }
    fun requestContacts() {
        if (!contacts) { onExternalStart(); askContacts.launch(android.Manifest.permission.READ_CONTACTS) }
    }
    var overlay by remember { mutableStateOf(android.provider.Settings.canDrawOverlays(context)) }
    val askOverlay = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
    ) { overlay = android.provider.Settings.canDrawOverlays(context) }
    fun requestOverlay() {
        if (overlay) return
        onExternalStart()
        runCatching {
            askOverlay.launch(
                android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:${context.packageName}")),
            )
        }
    }
    val never = stringResource(R.string.phone_never)
    val keyword = stringResource(R.string.sms_keyword)

    Column(Modifier.fillMaxSize().background(Palette.Soft).windowInsetsPadding(WindowInsets.safeDrawing)) {
        EditorHeader(stringResource(R.string.phone_title), onCancel, stringResource(R.string.action_done)) { onSave(p) }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Toggle(
                stringResource(R.string.phone_ringer_lock),
                stringResource(R.string.phone_ringer_lock_detail),
                p.ringerLock,
            ) { p = p.copy(ringerLock = it) }
            if (p.ringerLock) {
                Stepper(stringResource(R.string.phone_min_volume), p.ringVolumePercent / 10, 3..10, { p = p.copy(ringVolumePercent = it * 10) }, format = { "${it * 10}%" })
            }

            SectionLabel(stringResource(R.string.phone_calls))
            Toggle(stringResource(R.string.phone_block_unknown), stringResource(R.string.phone_block_unknown_detail), p.blockUnknown) {
                p = p.copy(blockUnknown = it)
                if (it) { requestContacts(); requestScreening() }
            }
            if ((p.blockUnknown || p.autoAnswer || p.announceCaller || p.nightQuiet) && !screening) {
                Text(stringResource(R.string.phone_block_needs_role), fontSize = TextSize.Small, color = Palette.Warn)
                androidx.compose.material3.OutlinedButton(onClick = ::requestScreening, modifier = Modifier.fillMaxWidth().heightIn(min = Ui.HeightSettings)) {
                    Text(stringResource(R.string.phone_block_grant))
                }
            }
            if (p.blockUnknown && !contacts) {
                Text(stringResource(R.string.phone_block_needs_contacts), fontSize = TextSize.Small, color = Palette.Warn)
                androidx.compose.material3.OutlinedButton(onClick = ::requestContacts, modifier = Modifier.fillMaxWidth().heightIn(min = Ui.HeightSettings)) {
                    Text(stringResource(R.string.phone_block_contacts_grant))
                }
            }
            Toggle(stringResource(R.string.phone_speaker), stringResource(R.string.phone_speaker_detail), p.speakerCalls) { p = p.copy(speakerCalls = it) }
            Toggle(stringResource(R.string.phone_auto_answer), stringResource(R.string.phone_auto_answer_detail), p.autoAnswer) {
                p = p.copy(autoAnswer = it)
                if (it) requestScreening()
            }
            if (p.autoAnswer) {
                Stepper(stringResource(R.string.phone_auto_answer_after), (p.autoAnswerSeconds / 5).coerceIn(1, 6), 1..6, { p = p.copy(autoAnswerSeconds = it * 5) }, format = { "${it * 5} s" })
                if (!hasSosNumbers) Text(stringResource(R.string.phone_auto_answer_no_sos), fontSize = TextSize.Small, color = Palette.Warn)
            }
            Toggle(stringResource(R.string.phone_night), stringResource(R.string.phone_night_detail), p.nightQuiet) {
                p = p.copy(nightQuiet = it)
                if (it) requestScreening()
            }
            if (p.nightQuiet) {
                TimeSetting(stringResource(R.string.phone_night_from), p.nightFrom, { p = p.copy(nightFrom = it) })
                TimeSetting(stringResource(R.string.phone_night_to), p.nightTo, { p = p.copy(nightTo = it) })
            }
            Toggle(stringResource(R.string.phone_announce), stringResource(R.string.phone_announce_detail), p.announceCaller) {
                p = p.copy(announceCaller = it)
                if (it) { requestContacts(); requestScreening() }
            }

            SectionLabel(stringResource(R.string.phone_voice_screen))
            Toggle(stringResource(R.string.phone_speak_tiles), stringResource(R.string.phone_speak_tiles_detail), p.speakTiles) { p = p.copy(speakTiles = it) }
            Toggle(stringResource(R.string.phone_voice_confirm), stringResource(R.string.phone_voice_confirm_detail), p.voiceConfirm) { p = p.copy(voiceConfirm = it) }
            Toggle(stringResource(R.string.phone_bedside), stringResource(R.string.phone_bedside_detail), p.bedsideClock) { p = p.copy(bedsideClock = it) }
            Toggle(stringResource(R.string.phone_charge), stringResource(R.string.phone_charge_detail), p.chargeReminder) { p = p.copy(chargeReminder = it) }
            if (p.chargeReminder) {
                TimeSetting(stringResource(R.string.phone_charge_time), p.chargeTime, { p = p.copy(chargeTime = it) })
                Stepper(stringResource(R.string.phone_charge_below), p.chargeBelow / 10, 2..8, { p = p.copy(chargeBelow = it * 10) }, format = { "${it * 10}%" })
            }
            Toggle(stringResource(R.string.phone_hold), stringResource(R.string.phone_hold_detail), p.holdToOpen) { p = p.copy(holdToOpen = it) }
            val themes = linkedMapOf(
                "normal" to stringResource(R.string.phone_theme_normal),
                "contrast" to stringResource(R.string.phone_theme_contrast),
                "night" to stringResource(R.string.phone_theme_night),
            )
            OptionPicker(stringResource(R.string.phone_theme), themes.keys.toList(), p.theme, { themes[it].orEmpty() }) { p = p.copy(theme = it) }
            Toggle(stringResource(R.string.phone_app_icons), stringResource(R.string.phone_app_icons_detail), p.appIcons == "mono") {
                p = p.copy(appIcons = if (it) "mono" else "original")
            }
            Toggle(stringResource(R.string.phone_uppercase), stringResource(R.string.phone_uppercase_detail), p.uppercase) { p = p.copy(uppercase = it) }
            Toggle(stringResource(R.string.phone_home_button), stringResource(R.string.phone_home_button_detail), p.homeButton) {
                p = p.copy(homeButton = it)
                if (it) requestOverlay()
            }
            if (p.homeButton && !overlay) {
                Text(stringResource(R.string.phone_home_needs_overlay), fontSize = TextSize.Small, color = Palette.Warn)
                androidx.compose.material3.OutlinedButton(onClick = ::requestOverlay, modifier = Modifier.fillMaxWidth().heightIn(min = Ui.HeightSettings)) {
                    Text(stringResource(R.string.phone_home_grant))
                }
            }
            if (p.homeButton) {
                val sides = linkedMapOf(
                    app.semplicephone.launch.HomeButton.SIDE_RIGHT to stringResource(R.string.phone_home_side_right),
                    app.semplicephone.launch.HomeButton.SIDE_LEFT to stringResource(R.string.phone_home_side_left),
                )
                OptionPicker(stringResource(R.string.phone_home_side), sides.keys.toList(), p.homeButtonSide, { sides[it].orEmpty() }) {
                    p = p.copy(homeButtonSide = it)
                }
                Toggle(stringResource(R.string.phone_home_label), stringResource(R.string.phone_home_label_detail), p.homeButtonLabel) {
                    p = p.copy(homeButtonLabel = it)
                }
                SectionLabel(stringResource(R.string.phone_home_color))
                ColorSwatches(p.homeButtonColor) { p = p.copy(homeButtonColor = it) }
            }

            Toggle(
                stringResource(R.string.phone_fresh_start),
                stringResource(R.string.phone_fresh_start_detail),
                p.freshStart,
            ) { p = p.copy(freshStart = it) }

            SectionLabel(stringResource(R.string.phone_safety))
            Toggle(stringResource(R.string.phone_remote_apps), stringResource(R.string.phone_remote_apps_detail), p.remoteAppAlert) { p = p.copy(remoteAppAlert = it) }
            if (p.remoteAppAlert) RemoteAppsSettings(p.remoteAppAllowed, p.remoteAppWords) { allowed, words -> p = p.copy(remoteAppAllowed = allowed, remoteAppWords = words) }
            Toggle(stringResource(R.string.phone_scam), stringResource(R.string.phone_scam_detail), p.scamGuard) { p = p.copy(scamGuard = it) }
            Toggle(stringResource(R.string.phone_block_premium), stringResource(R.string.phone_block_premium_detail), p.blockPremium) { p = p.copy(blockPremium = it); if (it) requestRedirect() }
            Toggle(stringResource(R.string.phone_block_international), stringResource(R.string.phone_block_international_detail), p.blockInternational) { p = p.copy(blockInternational = it); if (it) requestRedirect() }
            Stepper(stringResource(R.string.phone_long_call), p.longCallMinutes / 5, 0..12, { p = p.copy(longCallMinutes = it * 5); if (it > 0) requestRedirect() }, format = { if (it == 0) never else "${it * 5} min" })
            Toggle(stringResource(R.string.phone_sim), stringResource(R.string.phone_sim_detail), p.simAlert) { p = p.copy(simAlert = it) }
            Stepper(stringResource(R.string.phone_inactive), p.inactivityHours / 2, 0..6, { p = p.copy(inactivityHours = it * 2) }, format = { if (it == 0) never else "${it * 2} h" })
            Toggle(stringResource(R.string.phone_fall), stringResource(R.string.phone_fall_detail), p.fallDetection) { p = p.copy(fallDetection = it) }
            if (p.fallDetection) {
                val levels = mapOf(
                    "low" to stringResource(R.string.phone_fall_low), "medium" to stringResource(R.string.phone_fall_medium),
                    "high" to stringResource(R.string.phone_fall_high),
                )
                OptionPicker(stringResource(R.string.phone_fall_sensitivity), levels.keys.toList(), p.fallSensitivity.takeIf { it in levels } ?: "medium", { levels[it].orEmpty() }) {
                    p = p.copy(fallSensitivity = it)
                }
            }
            Toggle(stringResource(R.string.phone_heat), stringResource(R.string.phone_heat_detail), p.heatAlert) { p = p.copy(heatAlert = it) }
            if (p.heatAlert) Stepper(stringResource(R.string.phone_heat_threshold), p.heatThreshold, 28..38, { p = p.copy(heatThreshold = it) }, format = { "$it°" })
            if (p.heatAlert && !p.morningBrief) WeatherFrom(p.weatherTile, weatherTiles) { p = p.copy(weatherTile = it) }
            if (BuildConfig.FULL) Text(
                if (p.safeZoneRadius > 0) stringResource(R.string.phone_zone_on, p.safeZoneRadius) else stringResource(R.string.phone_zone_off),
                fontSize = TextSize.Small, color = Palette.Mute,
            )

            SectionLabel(stringResource(R.string.phone_comfort))
            Stepper(stringResource(R.string.phone_call_volume), p.callVolumePercent / 10, 0..10, { p = p.copy(callVolumePercent = it * 10) }, format = { if (it == 0) never else "${it * 10}%" })
            val scales = listOf(0f, 1.15f, 1.3f, 1.5f, 1.8f)
            OptionPicker(stringResource(R.string.phone_font_scale), scales, scales.minByOrNull { kotlin.math.abs(it - p.fontScale) } ?: 0f,
                { if (it == 0f) context.getString(R.string.phone_unchanged) else "${(it * 100).toInt()}%" }) { p = p.copy(fontScale = it) }
            val timeouts = listOf(0, 60, 120, 300, 600, 1800)
            OptionPicker(stringResource(R.string.phone_screen_timeout), timeouts, timeouts.minByOrNull { kotlin.math.abs(it - p.screenTimeoutSeconds) } ?: 0,
                { if (it == 0) context.getString(R.string.phone_unchanged) else if (it < 60) "$it s" else "${it / 60} min" }) { p = p.copy(screenTimeoutSeconds = it) }
            Stepper(stringResource(R.string.phone_brightness), p.brightnessPercent / 10, 0..10, { p = p.copy(brightnessPercent = it * 10) },
                format = { if (it == 0) context.getString(R.string.phone_unchanged) else "${it * 10}%" })
            Toggle(stringResource(R.string.phone_conn_banner), stringResource(R.string.phone_conn_banner_detail), p.connectivityBanner) { p = p.copy(connectivityBanner = it) }
            Toggle(stringResource(R.string.phone_perm_banner), stringResource(R.string.phone_perm_banner_detail), p.permissionBanner) { p = p.copy(permissionBanner = it) }
            Toggle(stringResource(R.string.phone_morning), stringResource(R.string.phone_morning_detail), p.morningBrief) { p = p.copy(morningBrief = it) }
            if (p.morningBrief) TimeSetting(stringResource(R.string.phone_morning_time), p.morningTime, { p = p.copy(morningTime = it) })
            if (p.morningBrief) WeatherFrom(p.weatherTile, weatherTiles) { p = p.copy(weatherTile = it) }

            SectionLabel(stringResource(R.string.phone_battery))
            Stepper(
                stringResource(R.string.phone_battery_below), p.batteryAlertPercent / 5, 0..6,
                { p = p.copy(batteryAlertPercent = it * 5) },
                format = { if (it == 0) never else "${it * 5}%" },
            )
            Text(
                when {
                    !BuildConfig.SEND_SMS -> stringResource(R.string.phone_battery_play)
                    hasSosNumbers -> stringResource(R.string.phone_battery_sms)
                    else -> stringResource(R.string.phone_battery_no_numbers)
                },
                fontSize = TextSize.Small, color = Palette.Mute,
            )

            if (BuildConfig.NOTIFICATIONS) Toggle(
                stringResource(R.string.phone_badges),
                stringResource(R.string.phone_badges_detail),
                p.badges,
            ) { p = p.copy(badges = it) }
            if (BuildConfig.FULL) {
                Toggle(
                    stringResource(R.string.phone_sms_command, keyword),
                    stringResource(R.string.phone_sms_command_detail, keyword),
                    p.smsUpdateCommand,
                ) { p = p.copy(smsUpdateCommand = it) }
            } else {
                SectionLabel(stringResource(R.string.phone_full_only))
                Text(
                    stringResource(
                        if (BuildConfig.EDITION == "play") R.string.phone_full_only_play else R.string.phone_full_only_standard,
                        keyword,
                    ),
                    fontSize = TextSize.Small, color = Palette.Mute,
                )
            }
        }
    }
}

@Composable
internal fun Toggle(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontSize = TextSize.Body, color = Palette.Ink)
            Text(detail, fontSize = TextSize.Small, color = Palette.Mute)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/**
 * App di controllo remoto: per ognuna dell'elenco «Sorvegliata» o «Consentita» (installate per prime),
 * più un campo per i nomi di altre app da sorvegliare.
 */
@Composable
private fun RemoteAppsSettings(allowed: List<String>, words: List<String>, onChange: (List<String>, List<String>) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val installed = androidx.compose.runtime.remember {
        val pm = context.packageManager
        app.semplicephone.safety.RemoteApps.KNOWN.keys.filter { runCatching { pm.getPackageInfo(it, 0) }.isSuccess }.toSet()
    }
    var showAll by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    // Stesso nome con più pacchetti (RustDesk): una sola riga per tutti.
    val known = app.semplicephone.safety.RemoteApps.KNOWN.entries.groupBy({ it.value }, { it.key }).entries
        .sortedByDescending { e -> e.value.any { it in installed } }
    val shown = if (showAll) known else known.filter { e -> e.value.any { it in installed || it in allowed } }
    Column(
        Modifier.fillMaxWidth().clip(Ui.ShapeSmall).background(androidx.compose.ui.graphics.Color.White).padding(12.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.remote_apps_list), fontSize = TextSize.Small, color = Palette.Mute)
        if (shown.isEmpty()) Text(stringResource(R.string.remote_apps_none_installed), fontSize = TextSize.Small, color = Palette.Ink)
        shown.forEach { (name, pkgs) ->
            val ok = pkgs.all { it in allowed }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(name, fontSize = TextSize.Body, color = Palette.Ink)
                    Text(
                        listOfNotNull(
                            stringResource(R.string.remote_apps_installed).takeIf { pkgs.any { it in installed } },
                            stringResource(if (ok) R.string.remote_apps_allowed else R.string.remote_apps_watched),
                        ).joinToString(" · "),
                        fontSize = TextSize.Small, color = if (ok) Palette.Mute else Palette.Warn,
                    )
                }
                Switch(checked = ok, onCheckedChange = { on -> onChange(if (on) (allowed + pkgs).distinct() else allowed - pkgs.toSet(), words) })
            }
        }
        androidx.compose.material3.TextButton(onClick = { showAll = !showAll }) {
            Text(stringResource(if (showAll) R.string.remote_apps_show_less else R.string.remote_apps_show_all, known.size), color = Palette.Ink)
        }
        var text by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(words.joinToString(", ")) }
        androidx.compose.material3.OutlinedTextField(
            value = text,
            onValueChange = { v -> text = v; onChange(allowed, v.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }) },
            label = { Text(stringResource(R.string.remote_apps_words)) },
            supportingText = { Text(stringResource(R.string.remote_apps_words_hint)) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** «Meteo da»: quale riquadro Meteo usano buongiorno e avviso di caldo (scelta esplicita, vale per entrambi). */
@Composable
private fun WeatherFrom(selected: String, tiles: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    if (tiles.isEmpty()) { Text(stringResource(R.string.phone_weather_none), fontSize = TextSize.Small, color = Palette.Warn); return }
    val names = tiles.toMap()
    val current = selected.takeIf { it in names } ?: tiles.first().first
    OptionPicker(stringResource(R.string.phone_weather_from), tiles.map { it.first }, current, { names[it].orEmpty() }) { onSelect(it) }
    Text(stringResource(R.string.phone_weather_from_hint), fontSize = TextSize.Small, color = Palette.Mute)
}

