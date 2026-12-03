package app.semplicephone

import android.provider.CallLog
import app.semplicephone.data.CallRow
import app.semplicephone.data.MissedCalls
import app.semplicephone.safety.CrashLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Release0210Test {
    private val now = 1_800_000_000_000L
    private val min = 60_000L

    @Test fun journalMissedThenCalledBackDisappears() {
        // Registro proprio (filtro chiamate): persa alle 10:00, richiamata alle 10:05 → niente in elenco.
        val rows = listOf(
            CallRow("+39 333 1234567", CallLog.Calls.MISSED_TYPE, now - 10 * min),
            CallRow("3331234567", CallLog.Calls.OUTGOING_TYPE, now - 5 * min),
        )
        assertTrue(MissedCalls.pending(rows, now).isEmpty())
    }

    @Test fun journalTwoMissedCountedBlockedIgnored() {
        val rows = listOf(
            CallRow("+393331234567", CallLog.Calls.MISSED_TYPE, now - 30 * min),
            CallRow("+393331234567", CallLog.Calls.MISSED_TYPE, now - 20 * min),
            // Respinta dal filtro (sconosciuto): non va richiamata.
            CallRow("+390212345678", CallLog.Calls.BLOCKED_TYPE, now - 10 * min),
        )
        val p = MissedCalls.pending(rows, now)
        assertEquals(1, p.size)
        assertEquals(2, p[0].count)
        assertEquals(now - 20 * min, p[0].at)
    }

    @Test fun journalAnsweredLaterClosesMissed() {
        // Il familiare richiama e la persona risponde: la chiamata persa precedente è sistemata.
        val rows = listOf(
            CallRow("+393331234567", CallLog.Calls.MISSED_TYPE, now - 30 * min),
            CallRow("+393331234567", CallLog.Calls.INCOMING_TYPE, now - 2 * min),
        )
        assertTrue(MissedCalls.pending(rows, now).isEmpty())
    }

    @Test fun crashSummaryPrefersOwnCode() {
        val e = RuntimeException("fuori", IllegalStateException("config rotta"))
        e.cause!!.stackTrace = arrayOf(
            StackTraceElement("androidx.compose.Foo", "bar", "Foo.kt", 10),
            StackTraceElement("app.semplicephone.ui.TileView", "draw", "TileView.kt", 42),
        )
        val (what, where) = CrashLog.summarize(e)
        assertEquals("IllegalStateException: config rotta", what)
        assertTrue(where.startsWith("TileView.draw:42"))
    }
}
