package app.semplicephone

import app.semplicephone.model.IconKind
import app.semplicephone.model.LauncherConfig
import app.semplicephone.model.TileType
import app.semplicephone.wizard.Lives
import app.semplicephone.wizard.Meds
import app.semplicephone.wizard.Person
import app.semplicephone.wizard.Remote
import app.semplicephone.wizard.Uses
import app.semplicephone.wizard.Who
import app.semplicephone.wizard.WizardAnswers
import app.semplicephone.wizard.WizardEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** I cinque percorsi simulati il 5/12/2026 (documento «Wizard di primo avvio»). */
class WizardEngineTest {
    private val labels = WizardEngine.Labels { it }
    private val base = LauncherConfig()
    private val anna = Person("Anna", "+393331111111", "k1")
    private val marco = Person("Marco", "+393332222222", "k2")
    private val luca = Person("Luca", "+393333333333", "")
    private fun tiles(c: LauncherConfig) = c.pages.flatMap { it.tiles }

    @Test fun familyMotherInCareHome() {
        val a = WizardAnswers(
            who = Who.FAMILY, sight = true, memory = true, uses = setOf(Uses.CALLS, Uses.PHOTOS), lives = Lives.CARE,
            people = listOf(anna, marco, luca), selfAnswer = true, fall = true, alertTo = listOf(anna.number, marco.number),
            meds = Meds.FACILITY, scamGuard = true, nightQuiet = true, remote = Remote.LATER,
        )
        val r = WizardEngine.build(base, a, labels)
        val p = r.config.phone
        assertEquals(4, r.config.pages[0].rows)
        assertEquals("contrast", p.theme)
        assertTrue(p.announceCaller && p.speakTiles)
        assertFalse(p.autoAnswer)
        assertFalse(p.holdToOpen)
        assertTrue(p.fallDetection)
        assertEquals("medium", p.fallSensitivity)
        assertTrue(r.config.reminders.none { it.id.startsWith("wiz-med") })
        assertTrue(p.nightQuiet && !p.blockUnknown)
        // Foto grandi delle persone, album, niente WhatsApp né internet.
        val people = tiles(r.config).filter { it.type == TileType.CALL }
        assertEquals(3, people.size)
        assertTrue(people.first().icon.kind == IconKind.PHOTO && people.first().icon.fill)
        assertTrue(tiles(r.config).any { it.type == TileType.PHOTOS })
        assertTrue(tiles(r.config).none { it.target == "com.whatsapp" || it.target == "@browser" })
        assertEquals(listOf(anna.number, marco.number), r.config.sos.numbers)
        // Conflitti dichiarati: memoria fragile ma risponde lei, sconosciuti non bloccati.
        assertTrue(r.notes.any { it.key == "wiz_note_answer" } && r.notes.any { it.key == "wiz_note_unknown" })
        assertTrue("fall" in r.needPortal)
    }

    @Test fun autonomousSelf() {
        val a = WizardAnswers(who = Who.SELF, missedTaps = true, uses = setOf(Uses.CALLS), lives = Lives.ALONE, people = listOf(anna, marco, luca), fall = true, alertTo = listOf(anna.number), remote = Remote.INVITE)
        val r = WizardEngine.build(base, a, labels)
        val p = r.config.phone
        assertEquals(4, r.config.pages[0].rows)
        assertEquals("normal", p.theme)
        assertFalse(p.announceCaller || p.holdToOpen)
        assertEquals("high", p.fallSensitivity)
        assertFalse(p.homeButton)
        assertTrue(r.notes.none { it.key == "wiz_note_fall" })
    }

    @Test fun motherLivingAlone() {
        val neighbour = Person("Vicina", "+393334444444", "")
        val a = WizardAnswers(
            tremor = true, memory = true, lives = Lives.ALONE, people = listOf(anna, marco), fall = true, inactivity = true, battery = true, heat = true,
            alertTo = listOf(anna.number, marco.number), neighbour = neighbour, meds = Meds.TIMES, medTimes = 3, remote = Remote.NOW,
        )
        val r = WizardEngine.build(base, a, labels)
        val p = r.config.phone
        assertTrue(p.holdToOpen && p.voiceConfirm)
        assertEquals(4, p.inactivityHours)
        assertTrue(p.heatAlert)
        assertEquals(neighbour.number, r.config.sos.numbers.first())
        assertEquals(listOf("08:00", "13:00", "20:00"), r.config.reminders.filter { it.id.startsWith("wiz-med") }.map { it.time })
        assertTrue(r.needPortal.isEmpty())
    }

    @Test fun livingAloneWithoutFallIsFlagged() {
        val r = WizardEngine.build(base, WizardAnswers(lives = Lives.ALONE, fall = false, people = listOf(anna), alertTo = listOf(anna.number)), labels)
        assertTrue(r.notes.any { it.key == "wiz_note_fall" })
    }

    @Test fun privateCarer() {
        val carer = Person("", "+393335555555", "")
        val a = WizardAnswers(who = Who.CARER, people = listOf(anna), carer = carer, alertTo = listOf(anna.number), lives = Lives.WITH)
        val r = WizardEngine.build(base, a, labels)
        val first = tiles(r.config).filter { it.type == TileType.CALL }.first()
        assertEquals(carer.number, first.target)
        assertEquals("carer", first.label)
    }

    @Test fun duplicateSosNumbersAndEmergencyLast() {
        val a = WizardAnswers(people = listOf(anna), alertTo = listOf(anna.number, "3331111111"), call112 = true, facility = Person("RSA", "+390511234567"))
        val r = WizardEngine.build(base, a, labels)
        assertEquals(listOf(anna.number, "+390511234567", "112"), r.config.sos.numbers)
    }

    @Test fun rerunStartsFromCurrentConfigAndDiffShowsChanges() {
        val first = WizardEngine.build(base, WizardAnswers(sight = true, people = listOf(anna), alertTo = listOf(anna.number), fall = true), labels).config
        val back = WizardEngine.fromConfig(first)
        assertTrue(back.sight && back.fall)
        assertEquals(listOf(anna.number), back.people.map { it.number })
        assertEquals("k1", back.people.first().lookupKey)
        val second = WizardEngine.build(first, back.copy(nightQuiet = true), labels).config
        val diff = WizardEngine.diff(first, second)
        assertEquals(listOf("wiz_diff_night"), diff.map { it.key })
    }

    @Test fun medicineTimesWithMinutes() {
        val r = WizardEngine.build(base, WizardAnswers(meds = Meds.TIMES, medTimes = 2, medAt = listOf("07:45", "19:30")), labels).config
        assertEquals(listOf("07:45", "19:30"), r.reminders.map { it.time })
        assertEquals(listOf("07:45", "19:30"), WizardEngine.fromConfig(r).medAt)
        // Orari non validi o in numero sbagliato: si usano quelli proposti.
        val bad = WizardEngine.build(base, WizardAnswers(meds = Meds.TIMES, medTimes = 2, medAt = listOf("7:5", "25:00")), labels).config
        assertEquals(listOf("08:00", "20:00"), bad.reminders.map { it.time })
    }

    @Test fun medicinesRemovedWhenNoLongerAsked() {
        val withMeds = WizardEngine.build(base, WizardAnswers(meds = Meds.TIMES, medTimes = 2), labels).config
        assertEquals(2, withMeds.reminders.size)
        val without = WizardEngine.build(withMeds, WizardAnswers(meds = Meds.NONE), labels).config
        assertTrue(without.reminders.isEmpty())
    }
}
