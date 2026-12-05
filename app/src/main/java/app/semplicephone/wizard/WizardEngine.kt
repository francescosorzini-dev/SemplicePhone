package app.semplicephone.wizard

import app.semplicephone.data.Template
import app.semplicephone.model.IconKind
import app.semplicephone.model.LauncherConfig
import app.semplicephone.model.Reminder
import app.semplicephone.model.Tile
import app.semplicephone.model.TileIcon
import app.semplicephone.model.TileType
import kotlinx.serialization.Serializable

/** Chi sta configurando il telefono: cambia tono e forma delle domande, non la configurazione che ne esce. */
object Who {
    const val FAMILY = "family"
    const val SELF = "self"
    const val CARER = "carer"
    const val RESTORE = "restore"
}

/** Dove vive la persona: decide cadute, inattività e chi avvisare per primo. */
object Lives {
    const val ALONE = "alone"
    const val WITH = "with"
    const val CARE = "care"
}

/** Medicine: nessuna fissa, gestite dalla struttura, oppure promemoria a orari fissi. */
object Meds {
    const val NONE = "none"
    const val FACILITY = "facility"
    const val TIMES = "times"
}

/** Gestione da lontano: QR adesso, più tardi, invito al familiare (persona stessa), mai. */
object Remote {
    const val NOW = "now"
    const val LATER = "later"
    const val INVITE = "invite"
    const val NO = "no"
}

/** Cosa usa già da solo. */
object Uses {
    const val CALLS = "calls"
    const val WHATSAPP = "whatsapp"
    const val PHOTOS = "photos"
    const val INTERNET = "internet"
}

@Serializable
data class Person(val name: String = "", val number: String = "", val lookupKey: String = "")

/**
 * Risposte del wizard di primo avvio. Si salvano a ogni passo (si riprende da dove si era rimasti) e
 * restano dopo la fine: «Rifai il wizard» riparte da qui.
 */
@Serializable
data class WizardAnswers(
    val who: String = Who.FAMILY,
    val name: String = "",
    val sight: Boolean = false,
    val hearing: Boolean = false,
    val tremor: Boolean = false,
    val memory: Boolean = false,
    /** Prova del tocco (persona stessa): qualche tocco mancato → riquadri più alti, senza «tieni premuto». */
    val missedTaps: Boolean = false,
    val uses: Set<String> = setOf(Uses.CALLS),
    val lives: String = Lives.ALONE,
    val people: List<Person> = emptyList(),
    /** Risponde lei con un pulsante grande (false = risposta automatica, in vivavoce, solo contatti). */
    val selfAnswer: Boolean = true,
    val fall: Boolean = false,
    val inactivity: Boolean = false,
    val battery: Boolean = true,
    val heat: Boolean = false,
    /** Numeri da avvisare con l'SOS, in ordine (dopo il vicino, prima della struttura). */
    val alertTo: List<String> = emptyList(),
    val neighbour: Person? = null,
    val facility: Person? = null,
    val call112: Boolean = false,
    val meds: String = Meds.NONE,
    val medTimes: Int = 1,
    /** Orari delle medicine ("HH:mm"), uno per volta al giorno; vuoto = orari proposti ([WizardEngine.defaultMedTimes]). */
    val medAt: List<String> = emptyList(),
    val blockUnknown: Boolean = false,
    val scamGuard: Boolean = true,
    val blockPremium: Boolean = false,
    val nightQuiet: Boolean = false,
    val remote: String = Remote.LATER,
    /** Badante: riquadro con il numero di turno, che la famiglia cambia dal portale. */
    val carer: Person? = null,
    /** Persona stessa: domande lette ad alta voce. */
    val voice: Boolean = true,
)

/** Nota del riepilogo: [key] = nome della stringa (wiz_note_…), così il motore resta senza Android. */
data class Note(val key: String, val args: List<String> = emptyList())

data class WizardResult(
    val config: LauncherConfig,
    /** Scelte esplicite che vanno contro il consiglio per la situazione: dette una volta nel riepilogo. */
    val notes: List<Note>,
    /** Avvisi scelti che senza portale non arrivano alla famiglia. */
    val needPortal: List<String>,
)

/**
 * Dalle risposte alla configurazione. Le capacità si combinano (vista + memoria, tremore + udito…);
 * familiari, meteo, album, scheda per i soccorsi e il resto non toccato dal wizard restano come in [base].
 */
object WizardEngine {
    /** Nomi dei riquadri nella lingua del telefono (in prova, testi fissi). */
    fun interface Labels { fun get(key: String): String }

    fun build(base: LauncherConfig, a: WizardAnswers, labels: Labels, now: Long = System.currentTimeMillis()): WizardResult {
        val voice = a.sight || a.memory
        val big = a.sight || a.tremor || a.memory || a.missedTaps || a.people.size <= 2
        val rows = if (big) 4 else 5
        val alone = a.lives == Lives.ALONE

        val phone = base.phone.copy(
            theme = if (a.sight) "contrast" else if (base.phone.theme == "contrast") "normal" else base.phone.theme,
            speakTiles = voice || a.tremor,
            announceCaller = voice,
            voiceConfirm = a.tremor || a.memory,
            holdToOpen = a.tremor,
            speakerCalls = a.sight || a.hearing || a.tremor || a.memory,
            callVolumePercent = if (a.hearing) 100 else base.phone.callVolumePercent,
            ringerLock = a.hearing || base.phone.ringerLock,
            ringVolumePercent = if (a.hearing) 100 else base.phone.ringVolumePercent,
            autoAnswer = !a.selfAnswer,
            blockUnknown = a.blockUnknown,
            scamGuard = a.scamGuard,
            blockPremium = a.blockPremium,
            blockInternational = a.blockPremium,
            nightQuiet = a.nightQuiet,
            chargeReminder = a.memory || base.phone.chargeReminder,
            bedsideClock = a.memory || a.sight || base.phone.bedsideClock,
            homeButton = a.uses.any { it != Uses.CALLS },
            fallDetection = a.fall,
            fallSensitivity = if (alone) "high" else "medium",
            inactivityHours = if (a.inactivity) 4 else 0,
            batteryAlertPercent = if (a.battery) 15 else 0,
            heatAlert = a.heat,
        )

        // Riquadri: persone (con foto grande se la memoria è fragile o la vista ridotta), badante, poi gli extra.
        var n = 0
        fun id(p: String) = "$p${now.toString(36)}${n++}"
        val photoFill = a.memory || a.sight
        fun person(p: Person, color: String) = Tile(
            id("w"), 0, 0, type = TileType.CALL, target = p.number, label = p.name, color = color,
            icon = if (p.lookupKey.isNotBlank()) TileIcon(IconKind.PHOTO, "contact:${p.lookupKey}", fill = photoFill) else TileIcon(),
        )
        val colors = listOf("#1F4FA8", "#1B7A34", "#6A1B9A", "#A84300", "#00695C", "#37474F")
        val old = base.pages.flatMap { it.tiles }
        val items = buildList {
            a.carer?.takeIf { it.number.isNotBlank() }?.let { add(person(it.copy(name = it.name.ifBlank { labels.get("carer") }), "#00695C")) }
            a.people.filter { it.number.isNotBlank() }.forEachIndexed { i, p -> add(person(p, colors[i % colors.size])) }
            old.firstOrNull { it.type == TileType.WEATHER }?.let { add(it.copy(w = 1, h = 1)) }
            add(Tile(id("w"), 0, 0, w = 2, type = TileType.MISSED_CALLS, label = labels.get("missed_calls"), color = "#FFD54F"))
            if (Uses.WHATSAPP in a.uses) {
                add(Tile(id("w"), 0, 0, type = TileType.APP, target = "com.whatsapp", label = "WhatsApp", color = "#1B7A34"))
                add(Tile(id("w"), 0, 0, type = TileType.MESSAGES, label = labels.get("messages_unread"), color = "#1F4FA8"))
            }
            if (Uses.PHOTOS in a.uses || a.memory) {
                add(old.firstOrNull { it.type == TileType.PHOTOS }?.copy(w = 1, h = 1) ?: Tile(id("w"), 0, 0, type = TileType.PHOTOS, label = labels.get("album"), color = "#6A1B9A"))
            }
            if (Uses.PHOTOS in a.uses) add(Tile(id("w"), 0, 0, type = TileType.APP, target = "@camera", label = labels.get("camera"), color = "#6A1B9A"))
            if (Uses.INTERNET in a.uses) {
                add(Tile(id("w"), 0, 0, type = TileType.APP, target = "@browser", label = labels.get("internet"), color = "#1A1A1A"))
                add(Tile(id("w"), 0, 0, w = 2, type = TileType.SEARCH, label = labels.get("search"), color = "#1A1A1A"))
            }
        }
        val sosTile = old.firstOrNull { it.type == TileType.SOS }
        val pages = Template.layout(items, rows, sosTile)

        // SOS: il vicino arriva prima, poi i familiari scelti, la struttura, il 112 solo in fondo.
        val numbers = buildList {
            a.neighbour?.number?.takeIf { it.isNotBlank() }?.let(::add)
            addAll(a.alertTo.filter { it.isNotBlank() })
            a.facility?.number?.takeIf { it.isNotBlank() }?.let(::add)
            if (a.call112) add("112")
        }.distinctBy { it.filter(Char::isDigit).takeLast(9) }

        val reminders = if (a.meds != Meds.TIMES) base.reminders.filterNot { it.id.startsWith("wiz-med") } else {
            val n = a.medTimes.coerceIn(1, 4)
            val times = a.medAt.takeIf { it.size == n && it.all { t -> Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(t) } } ?: defaultMedTimes(n)
            base.reminders.filterNot { it.id.startsWith("wiz-med") } + times.mapIndexed { i, t -> Reminder(id = "wiz-med$i", time = t, title = labels.get("med_title"), icon = "pill") }
        }

        val cfg = base.copy(
            pages = pages,
            phone = phone,
            sos = base.sos.copy(numbers = numbers),
            reminders = reminders,
            emergency = if (a.name.isNotBlank() && base.emergency.name.isBlank()) base.emergency.copy(name = a.name) else base.emergency,
        )

        val notes = buildList {
            if (a.memory && a.selfAnswer) add(Note("wiz_note_answer"))
            if (a.memory && !a.blockUnknown) add(Note("wiz_note_unknown"))
            if (alone && !a.fall) add(Note("wiz_note_fall"))
            if (numbers.isEmpty()) add(Note("wiz_note_no_sos"))
        }
        val needPortal = if (a.remote == Remote.NOW) emptyList() else buildList {
            if (a.inactivity) add("inactivity")
            if (a.battery) add("battery")
            if (a.heat) add("heat")
            if (a.meds == Meds.TIMES) add("meds")
            if (a.fall) add("fall")
        }
        return WizardResult(cfg, notes, needPortal)
    }

    /** Orari proposti per [n] medicine al giorno (si cambiano ora e minuti nel wizard). */
    fun defaultMedTimes(n: Int): List<String> = when (n.coerceIn(1, 4)) {
        1 -> listOf("08:00"); 2 -> listOf("08:00", "20:00"); 3 -> listOf("08:00", "13:00", "20:00"); else -> listOf("08:00", "12:00", "16:00", "20:00")
    }

    /**
     * Risposte di partenza per «Rifai il wizard» quando non ce ne sono di salvate: quello che si può
     * leggere dalla configurazione attuale (persone dei riquadri, opzioni accese).
     */
    fun fromConfig(cfg: LauncherConfig): WizardAnswers {
        val p = cfg.phone
        val tiles = cfg.pages.flatMap { it.tiles }
        val uses = buildSet {
            add(Uses.CALLS)
            if (tiles.any { it.target == "com.whatsapp" }) add(Uses.WHATSAPP)
            if (tiles.any { it.target == "@camera" }) add(Uses.PHOTOS)
            if (tiles.any { it.target == "@browser" || it.type == TileType.SEARCH }) add(Uses.INTERNET)
        }
        return WizardAnswers(
            name = cfg.emergency.name,
            sight = p.theme == "contrast",
            tremor = p.holdToOpen,
            hearing = p.callVolumePercent >= 100,
            memory = p.chargeReminder && p.voiceConfirm && !p.holdToOpen,
            uses = uses,
            lives = if (p.fallSensitivity == "high") Lives.ALONE else Lives.WITH,
            people = tiles.filter { it.type == TileType.CALL }.map { t ->
                Person(t.label, t.target, if (t.icon.kind == IconKind.PHOTO) t.icon.ref.removePrefix("contact:") else "")
            },
            selfAnswer = !p.autoAnswer,
            fall = p.fallDetection,
            inactivity = p.inactivityHours > 0,
            battery = p.batteryAlertPercent > 0,
            heat = p.heatAlert,
            alertTo = cfg.sos.numbers.filter { it != "112" },
            call112 = "112" in cfg.sos.numbers,
            meds = if (cfg.reminders.any { it.icon == "pill" }) Meds.TIMES else Meds.NONE,
            medTimes = cfg.reminders.count { it.icon == "pill" }.coerceIn(1, 4),
            medAt = cfg.reminders.filter { it.id.startsWith("wiz-med") }.map { it.time },
            blockUnknown = p.blockUnknown,
            scamGuard = p.scamGuard,
            blockPremium = p.blockPremium,
            nightQuiet = p.nightQuiet,
        )
    }

    /** Differenze tra la configurazione attuale e quella del wizard, per il riepilogo (chiave stringa + argomenti). */
    fun diff(old: LauncherConfig, new: LauncherConfig): List<Note> = buildList {
        val o = old.phone; val n = new.phone
        fun flag(key: String, a: Boolean, b: Boolean) { if (a != b) add(Note(key, listOf(if (b) "1" else "0"))) }
        val ot = old.pages.flatMap { it.tiles }; val nt = new.pages.flatMap { it.tiles }
        if (ot.size != nt.size || old.pages.firstOrNull()?.rows != new.pages.firstOrNull()?.rows) add(Note("wiz_diff_tiles", listOf(ot.size.toString(), nt.size.toString())))
        flag("wiz_diff_contrast", o.theme == "contrast", n.theme == "contrast")
        flag("wiz_diff_voice", o.announceCaller, n.announceCaller)
        flag("wiz_diff_hold", o.holdToOpen, n.holdToOpen)
        flag("wiz_diff_autoanswer", o.autoAnswer, n.autoAnswer)
        flag("wiz_diff_fall", o.fallDetection, n.fallDetection)
        flag("wiz_diff_unknown", o.blockUnknown, n.blockUnknown)
        flag("wiz_diff_night", o.nightQuiet, n.nightQuiet)
        flag("wiz_diff_premium", o.blockPremium, n.blockPremium)
        flag("wiz_diff_inactivity", o.inactivityHours > 0, n.inactivityHours > 0)
        flag("wiz_diff_heat", o.heatAlert, n.heatAlert)
        if (old.sos.numbers != new.sos.numbers) add(Note("wiz_diff_sos", listOf(new.sos.numbers.size.toString())))
        val om = old.reminders.count { it.id.startsWith("wiz-med") }; val nm = new.reminders.count { it.id.startsWith("wiz-med") }
        if (om != nm) add(Note("wiz_diff_meds", listOf(nm.toString())))
    }
}
