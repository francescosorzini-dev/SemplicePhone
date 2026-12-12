package app.semplicephone.safety

/**
 * App di controllo remoto: quelle conosciute (il trucco dei finti tecnici e delle finte banche) meno
 * quelle che la famiglia consente, più quelle con un nome scritto dalla famiglia (un «PippoloDesk»
 * uscito domani). Calcolo puro, provato nei test.
 */
object RemoteApps {
    /** Pacchetto → nome. Lo stesso elenco è nel portale (REMOTE_APPS in index.php). */
    val KNOWN = linkedMapOf(
        "com.anydesk.anydeskandroid" to "AnyDesk",
        "com.teamviewer.quicksupport.market" to "TeamViewer QuickSupport",
        "com.teamviewer.teamviewer.market.mobile" to "TeamViewer",
        "com.teamviewer.host.market" to "TeamViewer Host",
        "com.carriez.flutter_hbb" to "RustDesk",
        "com.rustdesk.rustdesk" to "RustDesk",
        "com.sand.airdroid" to "AirDroid",
        "com.sand.airdroidbiz" to "AirDroid Business",
        "com.sand.airmirror" to "AirMirror",
        "com.splashtop.remote.pad.v2" to "Splashtop",
        "com.splashtop.sos" to "Splashtop SOS",
        "com.logmein.rescuemobile" to "LogMeIn Rescue",
        "com.zoho.assist.agent" to "Zoho Assist",
        "com.supremocontrol.supremo" to "Supremo",
        "com.realvnc.viewer.android" to "VNC Viewer",
        "com.microsoft.rdc.androidx" to "Remote Desktop",
        "com.google.chromeremotedesktop" to "Chrome Remote Desktop",
        "com.iiordanov.freebVNC" to "bVNC",
        "com.ammyy.admin" to "Ammyy Admin",
        "net.ultraviewer.android" to "UltraViewer",
    )

    /** Parole più corte di così non contano: «de» o «ab» darebbero falsi allarmi su mezze app. */
    const val MIN_WORD = 3

    private fun norm(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    /** Parole valide scritte dalla famiglia (separate da virgole o a capo nel campo). */
    fun words(raw: List<String>): List<String> = raw.map(::norm).filter { it.length >= MIN_WORD }.distinct()

    /**
     * Fra le app [installed] (pacchetto → nome visibile), quelle da sorvegliare: le conosciute non
     * consentite e quelle il cui nome o pacchetto contiene una delle [words].
     */
    fun watched(installed: Map<String, String>, allowed: List<String>, words: List<String>): Map<String, String> {
        val ws = words(words)
        return installed.filter { (pkg, label) ->
            if (pkg in allowed) return@filter false
            pkg in KNOWN || ws.any { w -> norm(label).contains(w) || norm(pkg).contains(w) }
        }.mapValues { (pkg, label) -> label.ifBlank { KNOWN[pkg] ?: pkg } }
    }
}
