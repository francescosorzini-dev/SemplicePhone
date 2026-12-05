package app.semplicephone.wizard

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.semplicephone.R
import app.semplicephone.data.Contacts
import app.semplicephone.model.LauncherConfig
import app.semplicephone.ui.BigButton
import app.semplicephone.ui.BigOutlined
import app.semplicephone.ui.FitText
import app.semplicephone.ui.Palette
import app.semplicephone.ui.Symbols
import app.semplicephone.ui.TextSize
import app.semplicephone.ui.Tone
import app.semplicephone.ui.Ui
import app.semplicephone.ui.Voice
import java.util.Locale
import kotlin.math.hypot
import kotlin.random.Random

/** Passi del wizard. Quali compaiono dipende da chi configura (vedi [stepsFor]). */
enum class Step { LANG, WHO, RESTORE, SECTIONS, CARER, NAME, CAPS, READ, TAP, HEAR, USES, LIVES, PEOPLE, ANSWER, EMERGENCY, ALERT, MEDS, PROTECT, REMOTE, SUMMARY }

fun stepsFor(a: WizardAnswers): List<Step> = buildList {
    add(Step.LANG); add(Step.WHO)
    if (a.who == Who.RESTORE) { add(Step.RESTORE); return@buildList }
    if (a.who == Who.CARER) add(Step.CARER)
    add(Step.NAME)
    if (a.who == Who.SELF) { add(Step.READ); add(Step.TAP); add(Step.HEAR) } else add(Step.CAPS)
    add(Step.USES); add(Step.LIVES); add(Step.PEOPLE)
    if (a.who != Who.SELF) add(Step.ANSWER)
    add(Step.EMERGENCY); add(Step.ALERT); add(Step.MEDS)
    if (a.who != Who.SELF) add(Step.PROTECT)
    add(Step.REMOTE); add(Step.SUMMARY)
}

/** Lingue dell'app (le stesse delle traduzioni). */
val WIZARD_LANGS = listOf("it" to "Italiano", "en" to "English", "de" to "Deutsch", "fr" to "Français", "es" to "Español")

/** Contesto nella lingua [lang] ("" = quella attuale): domande del wizard e nomi dei riquadri. */
fun localized(context: Context, lang: String): Context =
    if (lang.isBlank()) context
    else context.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(lang)) })

fun labelsFor(context: Context) = WizardEngine.Labels { key ->
    context.getString(
        when (key) {
            "missed_calls" -> R.string.label_missed_calls
            "messages_unread" -> R.string.label_messages_unread
            "album" -> R.string.label_album
            "camera" -> R.string.label_camera
            "internet" -> R.string.label_internet
            "search" -> R.string.label_search
            "carer" -> R.string.wiz_label_carer
            "med_title" -> R.string.default_reminder_title
            else -> R.string.app_name
        },
    )
}

/**
 * Wizard di primo avvio (e «Rifai il wizard»): una domanda per schermata per la persona stessa, fino
 * a quattro per familiari e badanti. Ogni «Avanti» salva risposte e passo ([onProgress]).
 */
@Composable
fun WizardScreen(
    base: LauncherConfig,
    initial: WizardAnswers,
    startStep: Step,
    rerun: Boolean,
    wizardLang: String,
    phoneLang: String,
    contacts: Contacts,
    hasModel: Boolean,
    onLang: (wizard: String, phone: String) -> Unit,
    onProgress: (WizardAnswers, Step) -> Unit,
    onSkip: () -> Unit,
    onExit: () -> Unit,
    onRestorePortal: () -> Unit,
    onRestoreFile: () -> Unit,
    onUseModel: () -> WizardAnswers?,
    onExternalStart: () -> Unit,
    onFinish: (LauncherConfig, WizardAnswers) -> Unit,
) {
    val outer = LocalContext.current
    val ctx = remember(wizardLang) { localized(outer, wizardLang) }
    CompositionLocalProvider(LocalContext provides ctx, LocalConfiguration provides ctx.resources.configuration) {
        var a by remember { mutableStateOf(initial) }
        var step by rememberSaveable { mutableStateOf(startStep) }
        var single by rememberSaveable { mutableStateOf(false) }
        var fallWarning by remember { mutableStateOf(false) }
        var fallWarned by rememberSaveable { mutableStateOf(false) }
        val self = a.who == Who.SELF
        val steps = stepsFor(a)

        fun go(s: Step) { step = s; onProgress(a, s) }
        fun next() {
            if (step == Step.EMERGENCY && a.lives == Lives.ALONE && !a.fall && !fallWarned) { fallWarning = true; return }
            val i = steps.indexOf(step)
            go(if (single) Step.SUMMARY else steps.getOrElse(i + 1) { Step.SUMMARY })
        }
        fun back() {
            if (single && step != Step.SECTIONS) { single = false; go(Step.SECTIONS); return }
            val i = steps.indexOf(step)
            when {
                step == Step.SECTIONS -> onExit()
                i > 0 -> go(steps[i - 1])
                rerun -> go(Step.SECTIONS)
                else -> Unit
            }
        }
        BackHandler { back() }

        val title = stringResource(titleOf(step))
        LaunchedEffect(step, self) { if (self && a.voice && step != Step.LANG && step != Step.SUMMARY) Voice.speak(ctx, title) }

        if (fallWarning) AlertDialog(
            onDismissRequest = { fallWarning = false },
            title = { Text(stringResource(R.string.wiz_fall_warn_title)) },
            text = { Text(stringResource(R.string.wiz_fall_warn_text), fontSize = TextSize.Body) },
            confirmButton = { TextButton({ a = a.copy(fall = true); fallWarned = true; fallWarning = false; next() }) { Text(stringResource(R.string.wiz_fall_warn_yes)) } },
            dismissButton = { TextButton({ fallWarned = true; fallWarning = false; next() }) { Text(stringResource(R.string.wiz_fall_warn_no)) } },
        )

        Column(Modifier.fillMaxSize().background(Palette.Ground).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 20.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val pos = steps.indexOf(step)
                Text(
                    if (pos >= 0 && step != Step.SECTIONS) stringResource(R.string.wiz_progress, pos + 1, steps.size) else "",
                    fontSize = TextSize.Small, color = Palette.Mute, modifier = Modifier.weight(1f),
                )
                if (!rerun && (step == Step.LANG || step == Step.WHO)) TextButton(onSkip) { Text(stringResource(R.string.wiz_skip), fontSize = TextSize.Body) }
                if (rerun) TextButton(onExit) { Text(stringResource(R.string.action_cancel), fontSize = TextSize.Body) }
            }
            FitText(title, Palette.Ink, if (self) TextSize.Big else TextSize.Title, Modifier.fillMaxWidth().padding(vertical = 8.dp), align = androidx.compose.ui.text.style.TextAlign.Start, maxLines = 4)
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (step) {
                    Step.LANG -> LangStep(wizardLang, phoneLang, onLang)
                    Step.WHO -> {
                        Hint(R.string.wiz_who_hint)
                        Choice(R.string.wiz_who_family, R.string.wiz_who_family_desc, a.who == Who.FAMILY) { a = a.copy(who = Who.FAMILY) }
                        Choice(R.string.wiz_who_self, R.string.wiz_who_self_desc, a.who == Who.SELF) { a = a.copy(who = Who.SELF) }
                        Choice(R.string.wiz_who_carer, R.string.wiz_who_carer_desc, a.who == Who.CARER) { a = a.copy(who = Who.CARER) }
                        Choice(R.string.wiz_who_restore, R.string.wiz_who_restore_desc, a.who == Who.RESTORE) { a = a.copy(who = Who.RESTORE) }
                    }
                    Step.RESTORE -> {
                        Hint(R.string.wiz_restore_hint)
                        BigOutlined(stringResource(R.string.wiz_restore_portal), symbol = "web", onClick = onRestorePortal)
                        Hint(R.string.wiz_restore_portal_desc)
                        BigOutlined(stringResource(R.string.wiz_restore_file), symbol = "folder", onClick = onRestoreFile)
                        if (hasModel) {
                            BigOutlined(stringResource(R.string.wiz_restore_model), symbol = "history") {
                                onUseModel()?.let { m -> a = m.copy(who = Who.CARER); go(Step.CARER) }
                            }
                        }
                    }
                    Step.SECTIONS -> {
                        Hint(R.string.wiz_sections_hint)
                        listOf(
                            R.string.wiz_sec_people to Step.PEOPLE, R.string.wiz_sec_caps to if (self) Step.READ else Step.CAPS,
                            R.string.wiz_sec_emergency to Step.EMERGENCY, R.string.wiz_sec_meds to Step.MEDS,
                            R.string.wiz_sec_protect to Step.PROTECT, R.string.wiz_sec_remote to Step.REMOTE,
                        ).forEach { (label, s) -> BigOutlined(stringResource(label)) { single = true; go(s) } }
                        BigButton(stringResource(R.string.wiz_sec_all), Tone.Accent, height = Ui.HeightRow, textSize = TextSize.Label) { single = false; go(Step.LANG) }
                    }
                    Step.CARER -> {
                        Hint(R.string.wiz_carer_hint)
                        PersonPicker(contacts, a.carer?.let(::listOf).orEmpty(), max = 1, onExternalStart) { a = a.copy(carer = it.firstOrNull()) }
                    }
                    Step.NAME -> {
                        OutlinedTextField(
                            a.name, { a = a.copy(name = it.take(40)) }, Modifier.fillMaxWidth(),
                            label = { Text(stringResource(if (self) R.string.wiz_name_self else R.string.wiz_name_label)) },
                            singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(fontSize = TextSize.Label),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        )
                        Hint(R.string.wiz_name_hint)
                    }
                    Step.CAPS -> {
                        Hint(R.string.wiz_caps_hint)
                        Toggle(R.string.wiz_caps_sight, R.string.wiz_caps_sight_desc, a.sight) { a = a.copy(sight = it) }
                        Toggle(R.string.wiz_caps_hearing, R.string.wiz_caps_hearing_desc, a.hearing) { a = a.copy(hearing = it) }
                        Toggle(R.string.wiz_caps_tremor, R.string.wiz_caps_tremor_desc, a.tremor) { a = a.copy(tremor = it) }
                        Toggle(R.string.wiz_caps_memory, R.string.wiz_caps_memory_desc, a.memory) { a = a.copy(memory = it, blockUnknown = it || a.blockUnknown, nightQuiet = it || a.nightQuiet) }
                    }
                    Step.READ -> {
                        val sample = stringResource(R.string.wiz_read_sample)
                        listOf(16.sp, 24.sp, 36.sp).forEach { Text(sample, fontSize = it, color = Palette.Ink) }
                        Choice(R.string.wiz_read_all, null, !a.sight) { a = a.copy(sight = false) }
                        Choice(R.string.wiz_read_big, null, a.sight) { a = a.copy(sight = true) }
                    }
                    Step.TAP -> TapTest { misses -> a = a.copy(missedTaps = misses in 1..3, tremor = misses > 3); next() }
                    Step.HEAR -> {
                        val sample = stringResource(R.string.wiz_hear_sample)
                        BigButton(stringResource(R.string.wiz_hear_play), Tone.Accent, symbol = "speaker", height = Ui.HeightRow, textSize = TextSize.Label) { Voice.speak(ctx, sample) }
                        Choice(R.string.wiz_hear_ok, null, !a.hearing) { a = a.copy(hearing = false) }
                        Choice(R.string.wiz_hear_louder, null, a.hearing) { a = a.copy(hearing = true) }
                    }
                    Step.USES -> {
                        fun flip(u: String, on: Boolean) { a = a.copy(uses = if (on) a.uses + u else a.uses - u + Uses.CALLS) }
                        Toggle(R.string.wiz_uses_calls, null, true) {}
                        Toggle(R.string.wiz_uses_whatsapp, R.string.wiz_uses_whatsapp_desc, Uses.WHATSAPP in a.uses) { flip(Uses.WHATSAPP, it) }
                        Toggle(R.string.wiz_uses_photos, null, Uses.PHOTOS in a.uses) { flip(Uses.PHOTOS, it) }
                        Toggle(R.string.wiz_uses_internet, R.string.wiz_uses_internet_desc, Uses.INTERNET in a.uses) { flip(Uses.INTERNET, it) }
                    }
                    Step.LIVES -> {
                        Choice(R.string.wiz_lives_alone, R.string.wiz_lives_alone_desc, a.lives == Lives.ALONE) { a = a.copy(lives = Lives.ALONE) }
                        Choice(R.string.wiz_lives_with, null, a.lives == Lives.WITH) { a = a.copy(lives = Lives.WITH) }
                        Choice(R.string.wiz_lives_care, R.string.wiz_lives_care_desc, a.lives == Lives.CARE) { a = a.copy(lives = Lives.CARE, meds = if (a.meds == Meds.NONE) Meds.FACILITY else a.meds) }
                    }
                    Step.PEOPLE -> {
                        Hint(if (self) R.string.wiz_people_hint_self else R.string.wiz_people_hint)
                        PersonPicker(contacts, a.people, max = 6, onExternalStart) { list ->
                            // Le persone nuove sono anche da avvisare con l'SOS, salvo scelta diversa al passo «Chi avvisare».
                            val added = list.map { it.number }.filter { n -> a.people.none { it.number == n } }
                            a = a.copy(people = list, alertTo = (a.alertTo.filter { n -> list.any { it.number == n } || n == a.neighbour?.number } + added).distinct())
                        }
                    }
                    Step.ANSWER -> {
                        Choice(R.string.wiz_answer_self, R.string.wiz_answer_self_desc, a.selfAnswer) { a = a.copy(selfAnswer = true) }
                        Choice(R.string.wiz_answer_auto, R.string.wiz_answer_auto_desc, !a.selfAnswer) { a = a.copy(selfAnswer = false) }
                    }
                    Step.EMERGENCY -> {
                        Hint(R.string.wiz_emergency_hint)
                        Toggle(R.string.wiz_em_fall, R.string.wiz_em_fall_desc, a.fall) { a = a.copy(fall = it) }
                        Toggle(R.string.wiz_em_inactivity, R.string.wiz_em_inactivity_desc, a.inactivity) { a = a.copy(inactivity = it) }
                        Toggle(R.string.wiz_em_battery, R.string.wiz_em_battery_desc, a.battery) { a = a.copy(battery = it) }
                        Toggle(R.string.wiz_em_heat, R.string.wiz_em_heat_desc, a.heat) { a = a.copy(heat = it) }
                    }
                    Step.ALERT -> {
                        Hint(R.string.wiz_alert_hint)
                        a.people.forEach { p ->
                            ToggleText(p.name.ifBlank { p.number }, p.number, p.number in a.alertTo) { on ->
                                a = a.copy(alertTo = if (on) a.alertTo + p.number else a.alertTo - p.number)
                            }
                        }
                        Text(stringResource(R.string.wiz_alert_neighbour), fontSize = TextSize.Body, fontWeight = FontWeight.Bold)
                        PersonPicker(contacts, a.neighbour?.let(::listOf).orEmpty(), max = 1, onExternalStart) { a = a.copy(neighbour = it.firstOrNull()) }
                        if (a.lives == Lives.CARE) {
                            Text(stringResource(R.string.wiz_alert_facility), fontSize = TextSize.Body, fontWeight = FontWeight.Bold)
                            PersonPicker(contacts, a.facility?.let(::listOf).orEmpty(), max = 1, onExternalStart) { a = a.copy(facility = it.firstOrNull()) }
                        }
                        Toggle(R.string.wiz_alert_112, R.string.wiz_alert_112_desc, a.call112) { a = a.copy(call112 = it) }
                    }
                    Step.MEDS -> {
                        Choice(R.string.wiz_meds_none, null, a.meds == Meds.NONE) { a = a.copy(meds = Meds.NONE) }
                        if (a.lives == Lives.CARE) Choice(R.string.wiz_meds_facility, null, a.meds == Meds.FACILITY) { a = a.copy(meds = Meds.FACILITY) }
                        Choice(R.string.wiz_meds_times, R.string.wiz_meds_times_desc, a.meds == Meds.TIMES) { a = a.copy(meds = Meds.TIMES) }
                        if (a.meds == Meds.TIMES) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..4).forEach { n ->
                                BigButton("$n", if (a.medTimes == n) Tone.Accent else Tone.Light, Modifier.weight(1f), height = Ui.HeightRow, textSize = TextSize.Title) { a = a.copy(medTimes = n, medAt = WizardEngine.defaultMedTimes(n)) }
                            }
                        }
                        if (a.meds == Meds.TIMES) {
                            Hint(R.string.wiz_meds_times_hint)
                            val times = a.medAt.takeIf { it.size == a.medTimes } ?: WizardEngine.defaultMedTimes(a.medTimes)
                            times.forEachIndexed { i, t ->
                                app.semplicephone.ui.settings.TimeSetting(stringResource(R.string.wiz_meds_time_n, i + 1), t, { v ->
                                    a = a.copy(medAt = times.toMutableList().also { it[i] = v })
                                })
                            }
                        }
                    }
                    Step.PROTECT -> {
                        Toggle(R.string.wiz_pr_unknown, R.string.wiz_pr_unknown_desc, a.blockUnknown) { a = a.copy(blockUnknown = it) }
                        Toggle(R.string.wiz_pr_scam, R.string.wiz_pr_scam_desc, a.scamGuard) { a = a.copy(scamGuard = it) }
                        Toggle(R.string.wiz_pr_premium, R.string.wiz_pr_premium_desc, a.blockPremium) { a = a.copy(blockPremium = it) }
                        Toggle(R.string.wiz_pr_night, R.string.wiz_pr_night_desc, a.nightQuiet) { a = a.copy(nightQuiet = it) }
                    }
                    Step.REMOTE -> {
                        Hint(if (self) R.string.wiz_remote_hint_self else R.string.wiz_remote_hint)
                        if (self) Choice(R.string.wiz_remote_invite, R.string.wiz_remote_invite_desc, a.remote == Remote.INVITE) { a = a.copy(remote = Remote.INVITE) }
                        else Choice(R.string.wiz_remote_now, R.string.wiz_remote_now_desc, a.remote == Remote.NOW) { a = a.copy(remote = Remote.NOW) }
                        Choice(R.string.wiz_remote_later, null, a.remote == Remote.LATER) { a = a.copy(remote = Remote.LATER) }
                        Choice(R.string.wiz_remote_no, null, a.remote == Remote.NO) { a = a.copy(remote = Remote.NO) }
                    }
                    Step.SUMMARY -> Summary(base, a, phoneLang, rerun)
                }
            }
            if (step != Step.TAP && step != Step.SECTIONS) Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val first = steps.indexOf(step) == 0 && !rerun
                if (!first) BigOutlined(stringResource(R.string.wiz_back), Modifier.weight(1f), height = Ui.HeightRow) { back() }
                if (step == Step.SUMMARY) {
                    val phoneCtx = localized(outer, phoneLang)
                    BigButton(stringResource(R.string.wiz_save), Tone.Ok, Modifier.weight(1.4f), height = Ui.HeightRow, textSize = TextSize.Label) {
                        onFinish(WizardEngine.build(base, a, labelsFor(phoneCtx)).config, a)
                    }
                } else if (step != Step.RESTORE) {
                    BigButton(stringResource(R.string.wiz_next), Tone.Accent, Modifier.weight(1.4f), height = Ui.HeightRow, textSize = TextSize.Label) { next() }
                }
            }
        }
    }
}

private fun titleOf(s: Step): Int = when (s) {
    Step.LANG -> R.string.wiz_t_lang
    Step.WHO -> R.string.wiz_t_who
    Step.RESTORE -> R.string.wiz_t_restore
    Step.SECTIONS -> R.string.wiz_t_sections
    Step.CARER -> R.string.wiz_t_carer
    Step.NAME -> R.string.wiz_t_name
    Step.CAPS -> R.string.wiz_t_caps
    Step.READ -> R.string.wiz_t_read
    Step.TAP -> R.string.wiz_t_tap
    Step.HEAR -> R.string.wiz_t_hear
    Step.USES -> R.string.wiz_t_uses
    Step.LIVES -> R.string.wiz_t_lives
    Step.PEOPLE -> R.string.wiz_t_people
    Step.ANSWER -> R.string.wiz_t_answer
    Step.EMERGENCY -> R.string.wiz_t_emergency
    Step.ALERT -> R.string.wiz_t_alert
    Step.MEDS -> R.string.wiz_t_meds
    Step.PROTECT -> R.string.wiz_t_protect
    Step.REMOTE -> R.string.wiz_t_remote
    Step.SUMMARY -> R.string.wiz_t_summary
}

@Composable
private fun Hint(id: Int) = Text(stringResource(id), fontSize = TextSize.Body, color = Palette.Mute)

@Composable
private fun Choice(title: Int, desc: Int?, selected: Boolean, onClick: () -> Unit) =
    ChoiceText(stringResource(title), desc?.let { stringResource(it) }, selected, onClick)

@Composable
private fun ChoiceText(title: String, desc: String?, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = Ui.HeightRow)
            .border(BorderStroke(if (selected) 3.dp else 1.dp, if (selected) Palette.Accent else Palette.Line), Ui.ShapeSmall)
            .background(if (selected) Palette.InfoSoft else Color.White, Ui.ShapeSmall)
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected, onClick)
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = TextSize.Label, fontWeight = FontWeight.Bold, color = Palette.Ink)
            if (desc != null) Text(desc, fontSize = TextSize.Small, color = Palette.Mute)
        }
    }
}

@Composable
private fun Toggle(title: Int, desc: Int?, checked: Boolean, onChange: (Boolean) -> Unit) =
    ToggleText(stringResource(title), desc?.let { stringResource(it) }, checked, onChange)

@Composable
private fun ToggleText(title: String, desc: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = Ui.HeightRow)
            .border(BorderStroke(if (checked) 3.dp else 1.dp, if (checked) Palette.Ok else Palette.Line), Ui.ShapeSmall)
            .background(Color.White, Ui.ShapeSmall)
            .clickable { onChange(!checked) }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked, onChange)
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = TextSize.Label, fontWeight = FontWeight.Bold, color = Palette.Ink)
            if (desc != null) Text(desc, fontSize = TextSize.Small, color = Palette.Mute)
        }
    }
}

@Composable
private fun LangStep(wizardLang: String, phoneLang: String, onLang: (String, String) -> Unit) {
    val current = LocalConfiguration.current.locales[0].language
    val wiz = wizardLang.ifBlank { current }
    val phone = phoneLang.ifBlank { current }
    Text(stringResource(R.string.wiz_lang_wizard), fontSize = TextSize.Body, fontWeight = FontWeight.Bold)
    WIZARD_LANGS.forEach { (tag, name) -> ChoiceText(name, null, wiz == tag) { onLang(tag, phoneLang) } }
    Spacer(Modifier.height(8.dp))
    Text(stringResource(R.string.wiz_lang_phone), fontSize = TextSize.Body, fontWeight = FontWeight.Bold)
    Hint(R.string.wiz_lang_phone_hint)
    WIZARD_LANGS.forEach { (tag, name) -> ChoiceText(name, null, phone == tag) { onLang(wizardLang, tag) } }
}

/** Persone dalla rubrica (selettore di sistema: non serve il permesso Contatti). */
@Composable
private fun PersonPicker(contacts: Contacts, people: List<Person>, max: Int, onExternalStart: () -> Unit, onChange: (List<Person>) -> Unit) {
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val p = res.data?.data?.let { contacts.readPicked(it) } ?: return@rememberLauncherForActivityResult
        val person = Person(p.name, p.number, p.lookupKey.orEmpty())
        if (people.none { it.number == person.number }) onChange((people + person).takeLast(max))
    }
    people.forEach { p ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = Ui.HeightSettings).background(Color.White, Ui.ShapeSmall).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Symbols.get("person"), null, Modifier.size(28.dp), tint = Palette.Ink)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(p.name.ifBlank { p.number }, fontSize = TextSize.Label, color = Palette.Ink)
                if (p.name.isNotBlank()) Text(p.number, fontSize = TextSize.Small, color = Palette.Mute)
            }
            TextButton({ onChange(people - p) }) { Text(stringResource(R.string.action_remove)) }
        }
    }
    if (people.size < max || max == 1) BigOutlined(stringResource(if (max == 1 && people.isNotEmpty()) R.string.wiz_pick_change else R.string.wiz_pick_add), symbol = "person") {
        onExternalStart()
        runCatching { pick.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) }
    }
}

/** Prova del tocco: un cerchio che cambia posto tre volte; si contano i tocchi fuori. */
@Composable
private fun TapTest(onDone: (misses: Int) -> Unit) {
    var hits by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    var pos by remember { mutableStateOf(0.5f to 0.5f) }
    Hint(R.string.wiz_tap_hint)
    Text(stringResource(R.string.wiz_tap_count, hits, 3), fontSize = TextSize.Label, color = Palette.Ink)
    BoxWithConstraints(Modifier.fillMaxWidth().height(340.dp).background(Color.White, Ui.ShapeBig).border(2.dp, Palette.Line, Ui.ShapeBig)) {
        val density = LocalDensity.current
        val r = with(density) { 36.dp.toPx() }
        val w = with(density) { maxWidth.toPx() }; val h = with(density) { maxHeight.toPx() }
        val cx = r + (w - 2 * r) * pos.first; val cy = r + (h - 2 * r) * pos.second
        Box(
            Modifier.fillMaxSize().pointerInput(hits) {
                detectTapGestures { o ->
                    if (hypot(o.x - cx, o.y - cy) <= r * 1.15f) {
                        hits++
                        pos = Random.nextFloat() to Random.nextFloat()
                        if (hits >= 3) onDone(misses)
                    } else misses++
                }
            },
        ) {
            Box(Modifier.offset { IntOffset((cx - r).toInt(), (cy - r).toInt()) }.size(72.dp).background(Palette.Accent, CircleShape))
        }
    }
}

/** Riepilogo: cosa verrà impostato, i conflitti con il consiglio, cosa serve il portale e (rifacendolo) cosa cambia. */
@Composable
private fun ColumnScope.Summary(base: LauncherConfig, a: WizardAnswers, phoneLang: String, rerun: Boolean) {
    val outer = LocalContext.current
    val r = remember(a, phoneLang) { WizardEngine.build(base, a, labelsFor(localized(outer.applicationContext, phoneLang))) }
    val c = r.config
    val p = c.phone
    val tiles = c.pages.flatMap { it.tiles }
    val res = LocalContext.current.resources
    fun s(id: Int, vararg args: Any) = res.getString(id, *args)
    val lines = buildList {
        add(s(R.string.wiz_sum_layout, c.pages.first().rows, tiles.size))
        val names = tiles.filter { it.type == app.semplicephone.model.TileType.CALL }.map { it.label }
        if (names.isNotEmpty()) add(s(R.string.wiz_sum_people, names.joinToString(", ")))
        if (p.theme == "contrast") add(s(R.string.wiz_sum_contrast))
        if (p.announceCaller) add(s(R.string.wiz_sum_voice))
        if (p.holdToOpen) add(s(R.string.wiz_sum_hold))
        add(s(if (p.autoAnswer) R.string.wiz_sum_autoanswer else R.string.wiz_sum_selfanswer))
        add(if (c.sos.numbers.isEmpty()) s(R.string.wiz_sum_sos_none) else s(R.string.wiz_sum_sos, c.sos.numbers.size))
        if (p.fallDetection) add(s(R.string.wiz_sum_fall, s(if (p.fallSensitivity == "high") R.string.wiz_sens_high else R.string.wiz_sens_medium)))
        if (p.inactivityHours > 0) add(s(R.string.wiz_sum_inactivity, p.inactivityHours))
        val meds = c.reminders.filter { it.id.startsWith("wiz-med") }
        if (meds.isNotEmpty()) add(s(R.string.wiz_sum_meds, meds.joinToString(", ") { it.time }))
        if (p.blockUnknown) add(s(R.string.wiz_sum_unknown))
        if (p.nightQuiet) add(s(R.string.wiz_sum_night, p.nightFrom, p.nightTo))
        if (p.blockPremium) add(s(R.string.wiz_sum_premium))
    }
    lines.forEach { Text("• $it", fontSize = TextSize.Body, color = Palette.Ink) }
    r.notes.forEach { n ->
        val id = noteRes(n.key)
        if (id != 0) Text(res.getString(id), fontSize = TextSize.Body, color = Palette.Warn, modifier = Modifier.fillMaxWidth().background(Palette.WarnSoft, Ui.ShapeSmall).padding(10.dp))
    }
    if (r.needPortal.isNotEmpty()) Text(s(R.string.wiz_sum_need_portal), fontSize = TextSize.Body, color = Palette.Ink, modifier = Modifier.fillMaxWidth().background(Palette.InfoSoft, Ui.ShapeSmall).padding(10.dp))
    if (rerun) {
        val d = WizardEngine.diff(base, c)
        Text(stringResource(R.string.wiz_sum_changes), fontSize = TextSize.Label, fontWeight = FontWeight.Bold, color = Palette.Ink)
        if (d.isEmpty()) Hint(R.string.wiz_sum_no_changes)
        d.forEach { n ->
            val id = noteRes(n.key)
            val args = n.args.map { v -> if (n.key in FLAG_DIFFS) res.getString(if (v == "1") R.string.wiz_on else R.string.wiz_off) else v }
            if (id != 0) Text("• " + res.getString(id, *args.toTypedArray()), fontSize = TextSize.Body, color = Palette.Ink)
        }
    }
}

private val FLAG_DIFFS = setOf(
    "wiz_diff_contrast", "wiz_diff_voice", "wiz_diff_hold", "wiz_diff_autoanswer", "wiz_diff_fall", "wiz_diff_unknown",
    "wiz_diff_night", "wiz_diff_premium", "wiz_diff_inactivity", "wiz_diff_heat",
)

private fun noteRes(key: String): Int = when (key) {
    "wiz_note_answer" -> R.string.wiz_note_answer
    "wiz_note_unknown" -> R.string.wiz_note_unknown
    "wiz_note_fall" -> R.string.wiz_note_fall
    "wiz_note_no_sos" -> R.string.wiz_note_no_sos
    "wiz_diff_tiles" -> R.string.wiz_diff_tiles
    "wiz_diff_contrast" -> R.string.wiz_diff_contrast
    "wiz_diff_voice" -> R.string.wiz_diff_voice
    "wiz_diff_hold" -> R.string.wiz_diff_hold
    "wiz_diff_autoanswer" -> R.string.wiz_diff_autoanswer
    "wiz_diff_fall" -> R.string.wiz_diff_fall
    "wiz_diff_unknown" -> R.string.wiz_diff_unknown
    "wiz_diff_night" -> R.string.wiz_diff_night
    "wiz_diff_premium" -> R.string.wiz_diff_premium
    "wiz_diff_inactivity" -> R.string.wiz_diff_inactivity
    "wiz_diff_heat" -> R.string.wiz_diff_heat
    "wiz_diff_sos" -> R.string.wiz_diff_sos
    "wiz_diff_meds" -> R.string.wiz_diff_meds
    else -> 0
}
