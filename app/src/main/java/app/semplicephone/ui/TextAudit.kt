package app.semplicephone.ui

import android.content.Context
import android.util.Log
import androidx.compose.ui.text.TextLayoutResult
import java.io.File

/**
 * Controllo delle scritte per le prove automatiche (tools/screenshots/text.sh): se nella cartella
 * dell'app c'è il file «text-audit», ogni scritta adattata ([FitText]) che va a capo a metà parola o
 * viene troncata finisce nel registro di sistema con l'etichetta «TextAudit». Spento negli usi normali.
 */
object TextAudit {
    @Volatile var on = false
        private set

    fun init(context: Context) { on = File(context.filesDir, "text-audit").exists() }

    /** Vero se il testo va a capo a metà parola o è troncato. */
    fun brokenOrCut(layout: TextLayoutResult): Boolean {
        val t = layout.layoutInput.text.text
        for (i in 0 until layout.lineCount) {
            if (layout.isLineEllipsized(i)) return true
            if (i == layout.lineCount - 1) break
            val end = layout.getLineEnd(i)
            if (end in 1 until t.length && t[end - 1].isLetterOrDigit() && t[end].isLetterOrDigit()) return true
        }
        return layout.hasVisualOverflow
    }

    /** Correzione fatta dopo il disegno: annotata per capire perché la misura non bastava. */
    fun note(text: String, size: androidx.compose.ui.unit.TextUnit, boxWidth: Int, layout: TextLayoutResult) {
        Log.i("TextAudit", "RETRY|$text|${size.value}sp|box=$boxWidth|layout=${layout.layoutInput.constraints.maxWidth}|size=${layout.size.width}")
    }

    fun check(text: String, layout: TextLayoutResult) {
        val t = layout.layoutInput.text.text
        for (i in 0 until layout.lineCount) {
            if (layout.isLineEllipsized(i)) { Log.w("TextAudit", "CUT|$text"); return }
            if (i == layout.lineCount - 1) break
            val end = layout.getLineEnd(i)
            if (end in 1 until t.length && t[end - 1].isLetterOrDigit() && t[end].isLetterOrDigit()) {
                Log.w("TextAudit", "BROKEN|$text"); return
            }
        }
        if (layout.hasVisualOverflow) Log.w("TextAudit", "CUT|$text")
    }
}
