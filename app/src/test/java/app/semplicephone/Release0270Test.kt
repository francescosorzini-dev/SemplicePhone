package app.semplicephone

import app.semplicephone.model.Reminder
import app.semplicephone.reminders.Agenda
import app.semplicephone.reminders.Agenda.Section
import app.semplicephone.reminders.Spoken
import app.semplicephone.safety.RemoteApps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class Release0270Test {
    private val today = LocalDate.of(2026, 12, 12)
    private fun r(id: String, time: String, date: String = "", days: List<Int> = emptyList()) =
        Reminder(id = id, time = time, title = id, date = date, days = days)

    @Test fun sectionsInOrderAndSorted() {
        val list = listOf(
            r("later2", "09:00", "2026-12-20"), r("later1", "18:00", "2026-12-16"),
            r("after", "10:00", "2026-12-14"), r("tomorrow", "08:00", "2026-12-13"),
            r("todayLate", "20:00", "2026-12-12"), r("todayEarly", "07:30", "2026-12-12"),
            r("past", "08:00", "2026-12-01"),
            r("monThu", "09:00", days = listOf(1, 4)), r("allWeek", "06:00", days = (1..7).toList()),
            r("evening", "21:00"), r("morning", "08:00"),
        )
        val g = Agenda.groups(list, today)
        assertEquals(
            listOf(Section.DAILY, Section.RECURRING, Section.TODAY, Section.TOMORROW, Section.AFTER, Section.LATER, Section.PAST),
            g.map { it.section },
        )
        assertEquals(listOf("allWeek", "morning", "evening"), g[0].items.map { it.id })
        assertEquals(listOf("todayEarly", "todayLate"), g[2].items.map { it.id })
        assertEquals(listOf("later1", "later2"), g[5].items.map { it.id })
    }

    @Test fun tileSectionsNeverShowPast() {
        assertEquals(Agenda.TILE_SECTIONS.toSet(), Agenda.tileSections(emptyList()))
        assertEquals(setOf(Section.TODAY, Section.TOMORROW), Agenda.tileSections(listOf("today", "tomorrow", "past", "nonsense")))
        val g = Agenda.groups(listOf(r("past", "08:00", "2026-12-01"), r("t", "09:00", "2026-12-12")), today, Agenda.tileSections(emptyList()))
        assertEquals(listOf(Section.TODAY), g.map { it.section })
    }

    @Test fun spokenTimes() {
        val it = Spoken.Words("alle %1\$d", "alle %1\$d e %2\$d", "di mattina", "di pomeriggio", " e ")
        assertEquals("alle 8", Spoken.time(LocalTime.of(8, 0), true, it))
        assertEquals("alle 12 e 30", Spoken.time(LocalTime.of(12, 30), true, it))
        assertEquals("alle 20 e 5", Spoken.time(LocalTime.of(20, 5), true, it))
        val en = Spoken.Words("at %1\$d", "at %1\$d:%2\$02d", "a.m.", "p.m.", " and ")
        assertEquals("at 8:05 p.m.", Spoken.time(LocalTime.of(20, 5), false, en))
        assertEquals("at 12 p.m.", Spoken.time(LocalTime.of(12, 0), false, en))
        assertEquals("at 12 a.m.", Spoken.time(LocalTime.of(0, 0), false, en))
        assertEquals("a, b e c", Spoken.list(listOf("a", "b", "c"), " e "))
        assertEquals("a", Spoken.list(listOf("a"), " e "))
    }

    @Test fun remoteAppsAllowedAndExtraWords() {
        val installed = mapOf(
            "com.teamviewer.quicksupport.market" to "TeamViewer QuickSupport",
            "com.anydesk.anydeskandroid" to "AnyDesk",
            "org.pippolo.desk" to "PippoloDesk",
            "com.whatsapp" to "WhatsApp",
        )
        val watched = RemoteApps.watched(installed, allowed = listOf("com.teamviewer.quicksupport.market"), words = listOf("pippolodesk", "  ", "ab"))
        assertEquals(setOf("com.anydesk.anydeskandroid", "org.pippolo.desk"), watched.keys)
        assertTrue(RemoteApps.watched(installed, emptyList(), listOf("desk")).containsKey("org.pippolo.desk"))
        // Parole troppo corte non contano (troppi falsi allarmi).
        assertEquals(setOf("com.anydesk.anydeskandroid", "com.teamviewer.quicksupport.market"), RemoteApps.watched(installed, emptyList(), listOf("de")).keys)
    }
}
