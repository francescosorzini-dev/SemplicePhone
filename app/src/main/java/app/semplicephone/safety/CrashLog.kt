package app.semplicephone.safety

import android.content.Context
import android.util.Log
import app.semplicephone.BuildConfig
import app.semplicephone.R
import app.semplicephone.remote.RemoteEvents
import app.semplicephone.remote.Res
import org.json.JSONObject
import java.io.File

/**
 * Errori che chiudono l'app. Sul telefono di una persona anziana nessuno li vedrebbe: si annota
 * l'ultimo errore (tipo, messaggio, primi passaggi del codice) e al riavvio lo si manda al portale
 * della famiglia come avviso. Solo dati tecnici dell'app: niente contenuti dell'utente, nessun
 * servizio esterno (va soltanto al portale del familiare, se la gestione da remoto è attiva).
 */
object CrashLog {
    private const val TAG = "CrashLog"
    private const val FILE = "last-crash.json"

    /** Da chiamare all'avvio di ogni processo, prima di tutto il resto. */
    fun install(context: Context) {
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { save(app, thread.name, error) }
            previous?.uncaughtException(thread, error)
        }
    }

    /** Pura (testabile): riassunto breve dell'errore e i passaggi più utili del codice. */
    fun summarize(error: Throwable): Pair<String, String> {
        val root = generateSequence(error) { it.cause }.last()
        val what = (root.javaClass.simpleName + (root.message?.let { ": $it" } ?: "")).take(160)
        val frames = root.stackTrace
        // Prima i passaggi del codice di SemplicePhone, poi gli altri: dicono dove è successo.
        val ours = frames.filter { it.className.startsWith("app.semplicephone") }
        val where = (ours.ifEmpty { frames.toList() }).take(6)
            .joinToString("\n") { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
        return what to where
    }

    private fun save(context: Context, thread: String, error: Throwable) {
        val (what, where) = summarize(error)
        val o = JSONObject()
            .put("at", System.currentTimeMillis())
            .put("version", BuildConfig.VERSION_NAME)
            .put("edition", BuildConfig.EDITION)
            .put("thread", thread)
            .put("what", what)
            .put("where", where)
        File(context.filesDir, FILE).writeText(o.toString())
    }

    /** Errore della volta prima ancora da segnalare: diventa un avviso per il portale. */
    fun reportPending(context: Context) {
        val f = File(context.filesDir, FILE)
        if (!f.exists()) return
        runCatching {
            val o = JSONObject(f.readText())
            RemoteEvents.enqueue(
                context, "app_error", Res("app_error_event", R.string.app_error_event), o.optString("what"),
                extra = mapOf("detail" to o.optString("where"), "version" to o.optString("version"),
                    "edition" to o.optString("edition"), "crashAt" to o.optLong("at")),
            )
        }.onFailure { Log.w(TAG, "errore precedente non leggibile", it) }
        f.delete()
    }
}
