package app.semplicephone.tools

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.semplicephone.R
import app.semplicephone.model.Reminder
import app.semplicephone.model.Tile
import app.semplicephone.reminders.Agenda
import app.semplicephone.reminders.ReminderTime
import app.semplicephone.safety.Safety
import app.semplicephone.ui.BigScreen
import app.semplicephone.ui.EmptyState
import app.semplicephone.ui.FitText
import app.semplicephone.ui.Palette
import app.semplicephone.ui.Symbols
import app.semplicephone.ui.TextSize
import app.semplicephone.ui.Ui
import app.semplicephone.ui.Voice
import app.semplicephone.ui.settings.longDate
import app.semplicephone.ui.settings.sectionLabel
import java.time.LocalDate

/**
 * Riquadro «Impegni»: i promemoria in sola lettura, divisi nelle sezioni scelte dalla famiglia
 * (Tutti i giorni, Ricorrenti, Oggi, Domani, Dopodomani, Prossimamente). Niente da modificare: un
 * tocco lungo su una riga la legge a voce, la ✕ in alto chiude.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AgendaScreen(tile: Tile, reminders: List<Reminder>, onClose: () -> Unit) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { LocalDate.now() }
    val groups = remember(reminders, tile.sections) {
        Agenda.groups(reminders.filter { it.enabled }, today, Agenda.tileSections(tile.sections))
    }
    BigScreen(tile.label.ifBlank { stringResource(R.string.label_agenda) }, "calendar", onClose) {
        if (groups.isEmpty()) EmptyState("calendar", stringResource(R.string.agenda_none))
        else Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            groups.forEach { g ->
                FitText(stringResource(sectionLabel(g.section)), Palette.Ink, TextSize.Title, Modifier.fillMaxWidth().padding(top = 8.dp), align = TextAlign.Start, maxLines = 1)
                g.items.forEach { r ->
                    val days = when (g.section) {
                        Agenda.Section.RECURRING -> ReminderTime.daysSummary(r.days, stringResource(R.string.days_every), stringResource(R.string.days_weekdays), locale)
                        Agenda.Section.LATER -> ReminderTime.parseDate(r.date)?.let { longDate(it, locale) }
                        else -> null
                    }
                    Row(
                        Modifier.fillMaxWidth().clip(Ui.ShapeSmall).background(Color.White)
                            .combinedClickable(role = Role.Button, onClick = {}, onLongClick = {
                                Voice.speak(context, listOfNotNull(days, Safety.spokenItem(context, r), r.detail.takeIf { it.isNotBlank() }).joinToString(". "))
                            })
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Symbols.get(r.icon.takeIf { it in Symbols.names } ?: "pill"), null, Modifier.size(36.dp), tint = Palette.Ink)
                        Text(
                            ReminderTime.show(context, r.time), fontSize = TextSize.Title, fontWeight = FontWeight.Bold, color = Palette.Ink,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                            Text(r.title, fontSize = TextSize.Body, fontWeight = FontWeight.Bold, color = Palette.Ink)
                            listOfNotNull(days, r.detail.takeIf { it.isNotBlank() }).forEach {
                                Text(it, fontSize = TextSize.Small, color = Palette.Mute)
                            }
                        }
                    }
                }
            }
        }
    }
}
