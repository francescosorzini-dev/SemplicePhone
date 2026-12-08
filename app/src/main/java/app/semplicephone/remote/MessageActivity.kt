package app.semplicephone.remote

import app.semplicephone.ui.Ui
import app.semplicephone.ui.TextSize
import app.semplicephone.ui.Tone
import app.semplicephone.ui.BigButton
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.semplicephone.R
import app.semplicephone.ui.Palette
import app.semplicephone.ui.SempliceTheme
import app.semplicephone.ui.Symbols
import app.semplicephone.ui.Voice

/**
 * Messaggio della famiglia a tutto schermo, anche a telefono bloccato, letto ad alta voce.
 * Gira nel processo «:alarm» come l'allarme dei promemoria; «Ho letto» avvisa il processo principale.
 */
class MessageActivity : ComponentActivity() {

    override fun onStart() {
        super.onStart()
        app.semplicephone.launch.HomeButton.notifyAlarm(this, true)
    }

    override fun onStop() {
        app.semplicephone.launch.HomeButton.notifyAlarm(this, false)
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Avviso del telefono (es. «Metti in carica») o messaggio della famiglia.
        val notice = if (intent.getBooleanExtra(Notice.EXTRA, false)) Notice.read(this) else null
        val m = if (notice == null) FamilyMessages.unread(this) ?: return finish() else null
        val title = notice?.title ?: if (m!!.from.isNotBlank()) getString(R.string.message_from, m.from) else getString(R.string.message_title)
        val body = notice?.text ?: m!!.text
        val symbol = notice?.symbol ?: "message"
        val spoken = "$title. $body"
        val video = m?.let { FamilyMessages.videoFile(this, it) }?.takeIf { it.exists() }
        val caps = runCatching { app.semplicephone.data.ConfigRepository.readCurrent(this).phone.uppercase }.getOrDefault(false)

        if (video != null) {
            // Videomessaggio: il video parte da solo (senza voce sopra); la ✕ in alto vale «ho visto».
            setContent {
                SempliceTheme(caps = caps) {
                    app.semplicephone.ui.VideoPlayer(
                        android.net.Uri.fromFile(video), getString(R.string.message_seen),
                        onClose = {
                            sendBroadcast(Intent(this@MessageActivity, FamilyReceiver::class.java).setAction(FamilyMessages.ACTION_READ))
                            finishAndRemoveTask()
                        },
                        title = title, extra = body,
                        footer = { VoiceReplyButton(m!!.id) },
                    )
                }
            }
            return
        }

        setContent {
            LaunchedEffect(spoken) { Voice.speak(this@MessageActivity, spoken) }
            SempliceTheme(caps = caps) {
                Column(
                    Modifier.fillMaxSize().background(Palette.InfoSoft).windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Spacer(Modifier.heightIn(min = 12.dp))
                    Icon(Symbols.get(symbol), null, Modifier.size(96.dp), tint = Palette.Ink)
                    Text(app.semplicephone.ui.shown(title), fontSize = TextSize.Title, fontWeight = FontWeight.Bold, color = Palette.Ink, textAlign = TextAlign.Center)
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(body, fontSize = TextSize.Big, lineHeight = 44.sp, color = Palette.Ink, textAlign = TextAlign.Center)
                    }
                    // ⏮ leggi di nuovo e volume: solo simboli; «Ho letto» e la risposta restano con le parole.
                    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        app.semplicephone.ui.ControlButton("restart", stringResource(R.string.message_read_again), app.semplicephone.ui.Tone.Soft, Modifier.weight(1f)) {
                            Voice.speak(this@MessageActivity, spoken)
                        }
                        app.semplicephone.ui.VolumeRow(modifier = Modifier.weight(2f))
                    }
                    // Risposta a voce alla famiglia (solo per i messaggi, non per gli avvisi del telefono).
                    if (m != null) VoiceReplyButton(m.id)
                    BigButton(
                        stringResource(if (notice != null) R.string.notice_ok else R.string.message_ok), Tone.Ok,
                        symbol = "check", height = Ui.HeightHuge, textSize = TextSize.Huge,
                    ) {
                        if (notice != null) Notice.dismiss(this@MessageActivity)
                        else sendBroadcast(Intent(this@MessageActivity, FamilyReceiver::class.java).setAction(FamilyMessages.ACTION_READ))
                        finishAndRemoveTask()
                    }
                }
            }
        }
    }
}
