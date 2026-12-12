package app.semplicephone.reminders

import java.time.LocalTime

/**
 * Frasi da dire a voce: orari a parole («alle 12 e 30», «um 8 Uhr 30», «at 8:30 p.m.») ed elenchi con
 * la «e» prima dell'ultimo. Le parole arrivano dalle stringhe della lingua del telefono.
 */
object Spoken {
    /**
     * [atHour] e [atHourMinute] con %1$d = ora e %2$d = minuti (es. "alle %1$d", "alle %1$d e %2$d");
     * [am] / [pm] si aggiungono solo con l'orologio a 12 ore.
     */
    data class Words(val atHour: String, val atHourMinute: String, val am: String, val pm: String, val and: String)

    fun time(t: LocalTime, h24: Boolean, w: Words): String {
        val h = if (h24) t.hour else (t.hour % 12).let { if (it == 0) 12 else it }
        val base = if (t.minute == 0) w.atHour.format(h) else w.atHourMinute.format(h, t.minute)
        return if (h24) base else "$base ${if (t.hour < 12) w.am else w.pm}"
    }

    /** «a, b e c». */
    fun list(items: List<String>, and: String): String = when (items.size) {
        0 -> ""
        1 -> items[0]
        else -> items.dropLast(1).joinToString(", ") + and + items.last()
    }
}
