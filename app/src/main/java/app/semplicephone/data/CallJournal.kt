package app.semplicephone.data

import android.Manifest
import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.telephony.TelephonyManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Registro chiamate proprio di SemplicePhone, per l'elenco delle chiamate perse senza leggere il
 * registro di sistema (READ_CALL_LOG, che Google Play riserva alle app telefono predefinite).
 *
 * Le chiamate in arrivo le annuncia il filtro chiamate ([app.semplicephone.phone.CallBlocker],
 * ruolo «app per filtrare le chiamate»), con il numero. Da lì si segue lo stato del telefono
 * (stato chiamata se c'è READ_PHONE_STATE, altrimenti la modalità audio): se smette di squillare
 * senza che nessuno abbia risposto, la chiamata è persa. Le chiamate fatte (riquadri, richiamata,
 * reindirizzamento) chiudono le perse dello stesso numero, come nel registro di sistema.
 *
 * Contiene solo numeri e orari degli ultimi giorni, resta sul telefono e non va al portale.
 */
object CallJournal {
    private const val TAG = "CallJournal"
    private const val FILE = "call-journal.json"
    private const val MAX = 200
    private const val POLL_MS = 1_000L
    private const val MAX_RING_MS = 3 * 60_000L

    /** Cambia a ogni scrittura: il riquadro «Chiamate perse» lo osserva per ricaricarsi. */
    private val _version = MutableStateFlow(0)
    val version: StateFlow<Int> = _version

    private val main by lazy { Handler(Looper.getMainLooper()) }

    /** Il filtro chiamate è attivo: le nuove chiamate in arrivo vengono annotate. */
    fun available(context: Context): Boolean = runCatching {
        val roles = context.getSystemService(android.app.role.RoleManager::class.java)
        roles.isRoleAvailable(android.app.role.RoleManager.ROLE_CALL_SCREENING) &&
            roles.isRoleHeld(android.app.role.RoleManager.ROLE_CALL_SCREENING)
    }.getOrDefault(false)

    @Synchronized
    fun rows(context: Context, now: Long = System.currentTimeMillis()): List<CallRow> = read(context)
        .filter { now - it.at <= MissedCalls.WINDOW_MS }

    /** Chiamata fatta: chiude le perse dello stesso numero. */
    fun outgoing(context: Context, number: String) = add(context, number, CallLog.Calls.OUTGOING_TYPE)

    /** Chiamata respinta dal filtro: annotata ma non «persa» (non va richiamata). */
    fun blocked(context: Context, number: String) = add(context, number, CallLog.Calls.BLOCKED_TYPE)

    /**
     * Chiamata in arrivo ammessa dal filtro: si segue finché smette di squillare.
     * Risposta → chiamata ricevuta (chiude le perse); nessuna risposta → persa.
     */
    fun ringing(context: Context, number: String) {
        if (number.isBlank()) return
        val app = context.applicationContext
        val started = System.currentTimeMillis()
        var answered = false
        var sawRinging = false
        val check = object : Runnable {
            override fun run() {
                val state = state(app)
                if (state == TelephonyManager.CALL_STATE_RINGING) sawRinging = true
                if (state == TelephonyManager.CALL_STATE_OFFHOOK) answered = true
                val elapsed = System.currentTimeMillis() - started
                // Fine dello squillo: di nuovo inattivo (dopo almeno un controllo «squilla», o dopo
                // qualche secondo se il telefono non lo mostra), oppure tempo massimo superato.
                val done = state == TelephonyManager.CALL_STATE_IDLE && (sawRinging || answered || elapsed > 4_000)
                if (done || elapsed > MAX_RING_MS) {
                    add(app, number, if (answered) CallLog.Calls.INCOMING_TYPE else CallLog.Calls.MISSED_TYPE, started)
                    return
                }
                main.postDelayed(this, POLL_MS)
            }
        }
        main.postDelayed(check, POLL_MS)
    }

    /** Stato del telefono: dal servizio di telefonia se c'è il permesso, altrimenti dalla modalità audio. */
    private fun state(context: Context): Int {
        if (app.semplicephone.launch.Permissions.granted(context, Manifest.permission.READ_PHONE_STATE)) {
            runCatching {
                @Suppress("DEPRECATION", "MissingPermission")
                return context.getSystemService(TelephonyManager::class.java).callState
            }
        }
        return when (context.getSystemService(AudioManager::class.java)?.mode) {
            AudioManager.MODE_RINGTONE -> TelephonyManager.CALL_STATE_RINGING
            AudioManager.MODE_IN_CALL, AudioManager.MODE_IN_COMMUNICATION -> TelephonyManager.CALL_STATE_OFFHOOK
            else -> TelephonyManager.CALL_STATE_IDLE
        }
    }

    @Synchronized
    fun add(context: Context, number: String, type: Int, at: Long = System.currentTimeMillis()) {
        if (number.isBlank()) return
        val now = System.currentTimeMillis()
        val list = (read(context) + CallRow(number, type, at))
            .filter { now - it.at <= MissedCalls.WINDOW_MS }
            .sortedBy { it.at }
            .takeLast(MAX)
        write(context, list)
        _version.value = _version.value + 1
    }

    private fun file(context: Context) = File(context.filesDir, FILE)

    private fun read(context: Context): List<CallRow> = runCatching {
        val f = file(context)
        if (!f.exists()) return emptyList()
        val a = JSONArray(f.readText())
        (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            CallRow(o.optString("n"), o.optInt("t"), o.optLong("at"))
        }
    }.getOrElse { Log.w(TAG, "registro non leggibile", it); emptyList() }

    private fun write(context: Context, rows: List<CallRow>) {
        val a = JSONArray()
        rows.forEach { a.put(JSONObject().put("n", it.number).put("t", it.type).put("at", it.at)) }
        // Scrittura atomica, come per la configurazione.
        val tmp = File(context.filesDir, "$FILE.tmp")
        runCatching { tmp.writeText(a.toString()); tmp.renameTo(file(context)) }
            .onFailure { Log.w(TAG, "registro non salvato", it) }
    }
}
