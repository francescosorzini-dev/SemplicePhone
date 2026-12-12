package app.semplicephone.reminders

import app.semplicephone.model.Reminder
import java.time.LocalDate

/**
 * Promemoria divisi in sezioni, come li vedono l'anziano (riquadro «Impegni»), le impostazioni e il
 * portale: Tutti i giorni · Ricorrenti (giorni scelti) · Oggi · Domani · Dopodomani · Prossimamente,
 * più «Passati» (solo nelle impostazioni, per toglierli). Dentro ogni sezione in ordine di ora; in
 * «Prossimamente» e «Passati» prima per data.
 */
object Agenda {
    enum class Section(val code: String) {
        DAILY("daily"), RECURRING("recurring"), TODAY("today"), TOMORROW("tomorrow"), AFTER("after"), LATER("later"), PAST("past");

        companion object {
            fun of(code: String): Section? = entries.firstOrNull { it.code == code }
        }
    }

    /** Sezioni che il riquadro «Impegni» può mostrare (i passati mai). */
    val TILE_SECTIONS = listOf(Section.DAILY, Section.RECURRING, Section.TODAY, Section.TOMORROW, Section.AFTER, Section.LATER)

    data class Group(val section: Section, val items: List<Reminder>)

    fun sectionOf(r: Reminder, today: LocalDate): Section {
        if (r.date.isBlank()) {
            val days = r.days.filter { it in 1..7 }.toSet()
            return if (days.isEmpty() || days.size == 7) Section.DAILY else Section.RECURRING
        }
        val d = ReminderTime.parseDate(r.date) ?: return Section.LATER
        return when {
            d.isBefore(today) -> Section.PAST
            d == today -> Section.TODAY
            d == today.plusDays(1) -> Section.TOMORROW
            d == today.plusDays(2) -> Section.AFTER
            else -> Section.LATER
        }
    }

    /** Gruppi non vuoti, nell'ordine delle sezioni, solo quelle in [only] (null = tutte). */
    fun groups(list: List<Reminder>, today: LocalDate, only: Set<Section>? = null): List<Group> {
        val byTime = compareBy<Reminder>({ it.date }, { ReminderTime.parse(it.time) ?: java.time.LocalTime.MAX }, { it.title })
        return list.groupBy { sectionOf(it, today) }
            .filterKeys { only == null || it in only }
            .toSortedMap(compareBy { it.ordinal })
            .map { (s, items) -> Group(s, items.sortedWith(byTime)) }
    }

    /** Sezioni scelte per un riquadro (codici in Tile.sections); vuoto = tutte quelle del riquadro. */
    fun tileSections(codes: List<String>): Set<Section> =
        codes.mapNotNull(Section::of).filter { it in TILE_SECTIONS }.toSet().ifEmpty { TILE_SECTIONS.toSet() }
}
