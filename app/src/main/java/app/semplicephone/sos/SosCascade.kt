package app.semplicephone.sos

import android.Manifest
import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * SOS a cascata: chiama il primo numero; se la chiamata finisce entro [SHORT_MS] dall'inizio (nessuno ha
 * risposto, occupato, rifiutata, telefono spento…) chiama il successivo, fino all'ultimo, una volta sola.
 *
 * Un'app che non è il «Telefono» di sistema non sa quando l'altro risponde: Android dice solo «in
 * chiamata» e «chiamata finita». Per questo si guarda la durata: una conversazione vera dura di più.
 * Limite noto: se risponde la segreteria la chiamata sembra riuscita e la cascata si ferma (restano gli
 * SMS e l'avviso al portale). Si ferma anche se arriva una chiamata (qualcuno sta richiamando).
 */
object SosCascade {
    /** Chiamata più breve di così = nessuno ha parlato davvero: si passa al numero successivo. */
    const val SHORT_MS = 60_000L
    private const val POLL_MS = 500L
    /** Se la chiamata non parte entro questo tempo (permesso negato, tastierino) la cascata si ferma. */
    private const val START_MS = 15_000L
    private const val PAUSE_MS = 2_000L

    /** Numero in chiamata adesso (indice nella lista), null se la cascata è ferma. */
    private val _current = MutableStateFlow<Int?>(null)
    val current: StateFlow<Int?> = _current

    private val main = Handler(Looper.getMainLooper())
    private var numbers: List<String> = emptyList()
    private var call: (String) -> Unit = {}
    private var run = 0

    fun start(context: Context, list: List<String>, placeCall: (String) -> Unit) {
        numbers = list.filter { it.isNotBlank() }
        call = placeCall
        if (numbers.isEmpty()) return stop()
        dial(context.applicationContext, 0)
    }

    /** «Chiama il prossimo» dalla schermata SOS: salta subito al numero successivo. */
    fun next(context: Context) {
        val i = (_current.value ?: -1) + 1
        if (i < numbers.size) dial(context.applicationContext, i) else stop()
    }

    /** Il prossimo numero da chiamare, se c'è. */
    fun nextNumber(): String? {
        val i = _current.value ?: return null
        return numbers.getOrNull(i + 1)
    }

    fun stop() {
        run++
        unlisten()
        main.removeCallbacksAndMessages(null)
        _current.value = null
    }

    private fun dial(app: Context, index: Int) {
        val id = ++run
        main.removeCallbacksAndMessages(null)
        unlisten()
        _current.value = index
        android.util.Log.i("SosCascade", "chiamo ${index + 1}/${numbers.size}")
        val placed = System.currentTimeMillis()
        // Con il permesso, Android avvisa a ogni cambio di stato: anche una chiamata che fallisce in meno
        // di un secondo (che il controllo periodico non vedrebbe). Senza, resta il controllo ogni mezzo secondo.
        var started = 0L
        var ended = 0L
        var ringing = false
        var last = -1
        listen(app) { state ->
            val now = System.currentTimeMillis()
            when (state) {
                TelephonyManager.CALL_STATE_OFFHOOK -> if (started == 0L) started = now
                TelephonyManager.CALL_STATE_IDLE -> if (started != 0L && ended == 0L) ended = now
                TelephonyManager.CALL_STATE_RINGING -> ringing = true
            }
        }
        call(numbers[index])
        val check = object : Runnable {
            override fun run() {
                if (id != run) return
                val state = state(app)
                val now = System.currentTimeMillis()
                if (state == TelephonyManager.CALL_STATE_OFFHOOK && started == 0L) started = now
                if (state == TelephonyManager.CALL_STATE_IDLE && started != 0L && ended == 0L) ended = now
                if (state != last) android.util.Log.i("SosCascade", "stato $state dopo ${(now - placed) / 1000} s, inizio ${started > 0}, fine ${ended > 0}")
                last = state
                when {
                    // Chiamata in arrivo: qualcuno richiama, la cascata si ferma.
                    ringing || state == TelephonyManager.CALL_STATE_RINGING -> return stop()
                    started == 0L && now - placed > START_MS -> return stop()
                    ended != 0L -> {
                        // Chiamata finita: breve → prossimo numero; lunga → qualcuno ha risposto.
                        val final = index + 1 >= numbers.size
                        unlisten()
                        android.util.Log.i("SosCascade", "chiamata finita dopo ${(ended - started) / 1000} s")
                        if (ended - started < SHORT_MS && !final) {
                            main.postDelayed({ if (id == run) dial(app, index + 1) }, PAUSE_MS)
                        } else stop()
                        return
                    }
                }
                main.postDelayed(this, POLL_MS)
            }
        }
        main.postDelayed(check, POLL_MS)
    }

    private var unlistenFn: (() -> Unit)? = null

    private fun unlisten() { unlistenFn?.invoke(); unlistenFn = null }

    @Suppress("DEPRECATION", "MissingPermission")
    private fun listen(context: Context, onState: (Int) -> Unit) {
        if (!app.semplicephone.launch.Permissions.granted(context, Manifest.permission.READ_PHONE_STATE)) return
        val tm = context.getSystemService(TelephonyManager::class.java) ?: return
        runCatching {
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                val cb = object : android.telephony.TelephonyCallback(), android.telephony.TelephonyCallback.CallStateListener {
                    override fun onCallStateChanged(state: Int) = onState(state)
                }
                tm.registerTelephonyCallback(context.mainExecutor, cb)
                unlistenFn = { runCatching { tm.unregisterTelephonyCallback(cb) } }
            } else {
                val l = object : android.telephony.PhoneStateListener() {
                    override fun onCallStateChanged(state: Int, phoneNumber: String?) = onState(state)
                }
                tm.listen(l, android.telephony.PhoneStateListener.LISTEN_CALL_STATE)
                unlistenFn = { runCatching { tm.listen(l, android.telephony.PhoneStateListener.LISTEN_NONE) } }
            }
        }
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
}
