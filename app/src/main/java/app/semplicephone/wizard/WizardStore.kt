package app.semplicephone.wizard

import android.content.Context
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Stato del wizard: risposte e passo salvati a ogni «Avanti» (si riprende dopo uno schermo spento o
 * un riavvio), lingua del wizard e del telefono, fatto/saltato, modello salvato da badante o tecnico.
 */
class WizardStore(context: Context) {
    private val prefs = context.getSharedPreferences("wizard", Context.MODE_PRIVATE)
    private val modelFile = File(context.filesDir, "wizard-model.json")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    var answers: WizardAnswers?
        get() = prefs.getString("answers", null)?.let { runCatching { json.decodeFromString(WizardAnswers.serializer(), it) }.getOrNull() }
        set(v) { prefs.edit().putString("answers", v?.let { json.encodeToString(WizardAnswers.serializer(), it) }).apply() }

    var step: String?
        get() = prefs.getString("step", null)
        set(v) { prefs.edit().putString("step", v).apply() }

    /** Lingua delle domande (di chi configura) e lingua del telefono (della persona), tag BCP-47; "" = quella attuale. */
    var wizardLang: String
        get() = prefs.getString("wizardLang", "") ?: ""
        set(v) { prefs.edit().putString("wizardLang", v).apply() }
    var phoneLang: String
        get() = prefs.getString("phoneLang", "") ?: ""
        set(v) { prefs.edit().putString("phoneLang", v).apply() }

    var done: Boolean
        get() = prefs.getBoolean("done", false)
        set(v) { prefs.edit().putBoolean("done", v).apply() }

    /** Saltato al primo avvio: nelle impostazioni resta l'invito a completarlo, mai sulla Home. */
    var skipped: Boolean
        get() = prefs.getBoolean("skipped", false)
        set(v) { prefs.edit().putBoolean("skipped", v).apply() }

    fun hasModel(): Boolean = modelFile.isFile

    fun model(): WizardAnswers? = runCatching { json.decodeFromString(WizardAnswers.serializer(), modelFile.readText()) }.getOrNull()

    /** Modello per il prossimo telefono: le scelte, senza persone, numeri e nome di questo. */
    fun saveModel(a: WizardAnswers) {
        val m = a.copy(name = "", people = emptyList(), alertTo = emptyList(), neighbour = null, facility = null)
        modelFile.writeText(json.encodeToString(WizardAnswers.serializer(), m))
    }
}
