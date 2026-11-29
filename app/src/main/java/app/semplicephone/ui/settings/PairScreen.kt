package app.semplicephone.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.semplicephone.R
import app.semplicephone.remote.PairLink
import app.semplicephone.ui.BigButton
import app.semplicephone.ui.BigOutlined
import app.semplicephone.ui.Palette
import app.semplicephone.ui.TextSize
import app.semplicephone.ui.Tone
import app.semplicephone.ui.Ui

/**
 * Conferma del collegamento arrivato dal QR del portale: mostra il sito (e quello che verrebbe
 * sostituito) e chiede un «sì» esplicito. Si arriva qui solo dopo il PIN.
 */
@Composable
fun PairScreen(target: PairLink.Target, current: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Palette.Ground).windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.pair_title), fontSize = TextSize.Title, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = Palette.Ink)
        Text(target.host, fontSize = TextSize.Label, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = Palette.Accent,
            modifier = Modifier.fillMaxWidth().background(Palette.InfoSoft, Ui.ShapeSmall).padding(14.dp))
        Text(stringResource(R.string.pair_text), fontSize = TextSize.Body, lineHeight = 25.sp, color = Palette.Ink)
        if (current.isNotBlank() && current != target.host) {
            Text(stringResource(R.string.pair_replace, current), fontSize = TextSize.Body, lineHeight = 25.sp, fontWeight = FontWeight.Bold, color = Palette.Warn,
                modifier = Modifier.fillMaxWidth().background(Palette.WarnSoft, Ui.ShapeSmall).padding(14.dp))
        }
        BigButton(stringResource(R.string.pair_confirm), Tone.Ok, height = Ui.HeightRow, textSize = TextSize.Label, onClick = onConfirm)
        BigOutlined(stringResource(R.string.action_cancel), height = Ui.HeightSettings, onClick = onCancel)
    }
}
