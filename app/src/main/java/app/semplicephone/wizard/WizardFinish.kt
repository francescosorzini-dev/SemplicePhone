package app.semplicephone.wizard

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.semplicephone.R
import app.semplicephone.launch.Permissions
import app.semplicephone.model.LauncherConfig
import app.semplicephone.ui.BigButton
import app.semplicephone.ui.BigOutlined
import app.semplicephone.ui.FitText
import app.semplicephone.ui.Palette
import app.semplicephone.ui.Symbols
import app.semplicephone.ui.TextSize
import app.semplicephone.ui.Tone
import app.semplicephone.ui.Ui
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ultima schermata del wizard, a configurazione salvata: permessi (solo quelli che servono, uno alla
 * volta col loro perché), PIN, portale o invito, prove (SOS che non manda nulla, chiamata di prova),
 * modello per il prossimo telefono.
 */
@Composable
fun WizardFinish(
    cfg: LauncherConfig,
    answers: WizardAnswers,
    wizardLang: String,
    pinSet: Boolean,
    missingPermissions: List<Permissions.Need>,
    missingSpecial: List<Permissions.Special>,
    names: (String) -> String,
    onPermissions: () -> Unit,
    onSpecial: (Permissions.Special) -> Unit,
    onPin: () -> Unit,
    onPortal: () -> Unit,
    onInvite: () -> Unit,
    onTestCall: (() -> Unit)?,
    onSaveModel: () -> Unit,
    onDone: () -> Unit,
) {
    val outer = LocalContext.current
    val ctx = remember(wizardLang) { localized(outer, wizardLang) }
    CompositionLocalProvider(LocalContext provides ctx, LocalConfiguration provides ctx.resources.configuration) {
        var modelSaved by remember { mutableStateOf(false) }
        Column(Modifier.fillMaxSize().background(Palette.Ground).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 20.dp, vertical = 12.dp)) {
            FitText(stringResource(R.string.wiz_t_finish), Palette.Ink, TextSize.Title, Modifier.fillMaxWidth().padding(vertical = 8.dp), align = androidx.compose.ui.text.style.TextAlign.Start)
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Section(R.string.wiz_fin_perm, missingPermissions.isEmpty() && missingSpecial.isEmpty()) {
                    if (missingPermissions.isNotEmpty()) {
                        missingPermissions.distinctBy { it.why }.forEach { Text("• ${it.why}", fontSize = TextSize.Small, color = Palette.Mute) }
                        BigButton(stringResource(R.string.wiz_fin_perm_ask), Tone.Accent, height = Ui.HeightRow, textSize = TextSize.Label, onClick = onPermissions)
                    }
                    missingSpecial.firstOrNull()?.let { sp ->
                        Text(sp.label, fontSize = TextSize.Body, fontWeight = FontWeight.Bold, color = Palette.Ink)
                        Text(sp.why, fontSize = TextSize.Small, color = Palette.Mute)
                        BigOutlined(stringResource(R.string.wiz_fin_special_open, missingSpecial.size)) { onSpecial(sp) }
                    }
                }
                Section(R.string.wiz_fin_pin, pinSet) {
                    Text(stringResource(R.string.wiz_fin_pin_hint), fontSize = TextSize.Small, color = Palette.Mute)
                    if (!pinSet) BigButton(stringResource(R.string.wiz_fin_pin_set), Tone.Accent, height = Ui.HeightRow, textSize = TextSize.Label, onClick = onPin)
                }
                if (answers.remote == Remote.NOW || answers.remote == Remote.INVITE) Section(R.string.wiz_fin_portal, false) {
                    if (answers.remote == Remote.NOW) {
                        Text(stringResource(R.string.wiz_fin_portal_hint), fontSize = TextSize.Small, color = Palette.Mute)
                        BigOutlined(stringResource(R.string.wiz_fin_portal_open), symbol = "web", onClick = onPortal)
                    } else {
                        Text(stringResource(R.string.wiz_fin_invite_hint), fontSize = TextSize.Small, color = Palette.Mute)
                        BigOutlined(stringResource(R.string.wiz_fin_invite), symbol = "message", onClick = onInvite)
                    }
                }
                Section(R.string.wiz_fin_test, false) {
                    SosTest(cfg, names)
                    if (onTestCall != null) BigOutlined(stringResource(R.string.wiz_fin_test_call), symbol = "phone", onClick = onTestCall)
                }
                if (answers.who == Who.CARER) Section(R.string.wiz_fin_model, modelSaved) {
                    Text(stringResource(R.string.wiz_fin_model_hint), fontSize = TextSize.Small, color = Palette.Mute)
                    if (!modelSaved) BigOutlined(stringResource(R.string.wiz_fin_model_save), symbol = "history") { onSaveModel(); modelSaved = true }
                }
            }
            BigButton(stringResource(R.string.wiz_fin_done), Tone.Ok, Modifier.fillMaxWidth().padding(top = 12.dp), symbol = "check", height = Ui.HeightRow, textSize = TextSize.Label, onClick = onDone)
        }
    }
}

@Composable
private fun Section(title: Int, done: Boolean, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White, Ui.ShapeSmall).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Symbols.get(if (done) "check" else "chevron"), null, Modifier.size(28.dp), tint = if (done) Palette.Ok else Palette.Ink)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(title), fontSize = TextSize.Label, fontWeight = FontWeight.Bold, color = Palette.Ink)
        }
        content()
    }
}

/** SOS di prova: si tiene premuto come quello vero, ma alla fine dice solo chi avrebbe avvisato. */
@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private fun SosTest(cfg: LauncherConfig, names: (String) -> String) {
    val scope = rememberCoroutineScope()
    var progress by remember { mutableFloatStateOf(0f) }
    var done by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    val hold = cfg.sos.holdSeconds.coerceIn(1, 10) * 1000L
    Text(stringResource(R.string.wiz_fin_sos_hint, cfg.sos.holdSeconds), fontSize = TextSize.Small, color = Palette.Mute)
    Box(
        Modifier.fillMaxWidth().heightIn(min = Ui.HeightBig).background(Palette.Sos, Ui.ShapeBig).pointerInput(Unit) {
            detectTapGestures(onPress = {
                done = false
                job = scope.launch {
                    val start = System.currentTimeMillis()
                    while (true) {
                        progress = ((System.currentTimeMillis() - start) / hold.toFloat()).coerceAtMost(1f)
                        if (progress >= 1f) { done = true; break }
                        delay(50)
                    }
                }
                tryAwaitRelease()
                job?.cancel()
                if (!done) progress = 0f
            })
        },
        contentAlignment = Alignment.Center,
    ) { FitText(stringResource(R.string.wiz_fin_sos_button), Color.White, TextSize.Big) }
    if (progress > 0f && !done) LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth().height(8.dp))
    // L'esito compare sotto il pulsante: si fa scorrere la pagina perché si veda (altrimenti resta sotto «Fatto»).
    val bring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    LaunchedEffect(done) { if (done) { delay(100); bring.bringIntoView() } }
    if (done) {
        val who = cfg.sos.numbers.joinToString(", ") { names(it).ifBlank { it } }
        Text(
            if (cfg.sos.numbers.isEmpty()) stringResource(R.string.wiz_fin_sos_none) else stringResource(R.string.wiz_fin_sos_done, who),
            fontSize = TextSize.Body, color = Palette.Ink,
            modifier = Modifier.fillMaxWidth().bringIntoViewRequester(bring).background(Palette.InfoSoft, Ui.ShapeSmall).padding(10.dp),
        )
    }
}
