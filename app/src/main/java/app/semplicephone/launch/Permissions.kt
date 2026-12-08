package app.semplicephone.launch

import app.semplicephone.R
import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import app.semplicephone.BuildConfig
import app.semplicephone.model.IconKind
import app.semplicephone.model.LauncherConfig
import app.semplicephone.model.TileType
import app.semplicephone.phone.Badges

/**
 * Permessi derivati dalla config: si chiedono solo quelli che servono, al salvataggio dell'editor
 * (mai alla persona anziana mentre usa la Home).
 */
object Permissions {

    data class Need(val permission: String, val why: String)

    /** Accessi speciali che non sono permessi runtime: si concedono da una pagina di sistema. */
    data class Special(val key: String, val label: String, val why: String, val settingsAction: String)

    fun required(context: Context, cfg: LauncherConfig): List<Need> {
        fun s(id: Int, vararg a: Any) = context.getString(id, *a)
        val tiles = cfg.pages.flatMap { it.tiles }
        val out = linkedMapOf<String, String>()
        if (tiles.any { it.type == TileType.CALL }) out[Manifest.permission.CALL_PHONE] = s(R.string.perm_call_tiles)
        if (tiles.any { it.type == TileType.WA_VIDEO || it.type == TileType.TG_VIDEO || it.icon.kind == IconKind.PHOTO ||
                ((it.type == TileType.CALL || it.type == TileType.SMS) && it.icon.kind == IconKind.AUTO) }
        ) out[Manifest.permission.READ_CONTACTS] = s(R.string.perm_contacts)
        if (tiles.any { it.type == TileType.MISSED_CALLS }) {
            // Edizione Avanzata: registro di sistema; le altre: filtro chiamate (accesso speciale «screening»).
            if (BuildConfig.CALL_LOG) out[Manifest.permission.READ_CALL_LOG] = s(R.string.perm_missed_calls)
            out.putIfAbsent(Manifest.permission.READ_CONTACTS, s(R.string.perm_missed_contacts))
            out.putIfAbsent(Manifest.permission.CALL_PHONE, s(R.string.perm_call_tiles))
        }
        // Il filtro chiamate riconosce i contatti solo leggendo la rubrica: senza, non blocca nessuno.
        if (cfg.phone.blockUnknown) out.putIfAbsent(Manifest.permission.READ_CONTACTS, s(R.string.perm_block_contacts))
        if (cfg.phone.autoAnswer) {
            out[Manifest.permission.ANSWER_PHONE_CALLS] = s(R.string.perm_auto_answer)
            out[Manifest.permission.READ_PHONE_STATE] = s(R.string.perm_auto_answer)
        }
        if (cfg.phone.announceCaller) out.putIfAbsent(Manifest.permission.READ_CONTACTS, s(R.string.perm_announce_contacts))
        // Anche la caduta fa partire l'SOS: stessi permessi, anche senza il riquadro SOS in Home.
        if (tiles.any { it.type == TileType.SOS } || cfg.phone.fallDetection) {
            out.putIfAbsent(Manifest.permission.CALL_PHONE, s(R.string.perm_sos_call))
            // Per sapere quando la chiamata finisce e passare al numero successivo (SOS a cascata).
            out.putIfAbsent(Manifest.permission.READ_PHONE_STATE, s(R.string.perm_sos_next))
            if (BuildConfig.SEND_SMS) out[Manifest.permission.SEND_SMS] = s(R.string.perm_sos_sms)
            out[Manifest.permission.ACCESS_FINE_LOCATION] = s(R.string.perm_sos_location)
            out[Manifest.permission.ACCESS_COARSE_LOCATION] = s(R.string.perm_sos_location)
        }
        if (BuildConfig.SEND_SMS && cfg.phone.batteryAlertPercent > 0 && cfg.sos.numbers.isNotEmpty()) {
            out.putIfAbsent(Manifest.permission.SEND_SMS, s(R.string.perm_battery_sms))
        }
        if (cfg.phone.smsUpdateCommand && BuildConfig.FULL) out[Manifest.permission.RECEIVE_SMS] = s(R.string.perm_sms_command, s(R.string.sms_keyword))
        val types = tiles.map { it.type }.toSet()
        if (TileType.MAGNIFIER in types) out[Manifest.permission.CAMERA] = s(R.string.perm_magnifier)
        if (TileType.WHERE_AM_I in types) {
            out.putIfAbsent(Manifest.permission.ACCESS_FINE_LOCATION, s(R.string.perm_where))
            out.putIfAbsent(Manifest.permission.ACCESS_COARSE_LOCATION, s(R.string.perm_where))
        }
        if (TileType.CALL_ME in types && BuildConfig.SEND_SMS) out.putIfAbsent(Manifest.permission.SEND_SMS, s(R.string.perm_call_me))
        if (TileType.CALL_ME in types || TileType.TG_VIDEO in types) out.putIfAbsent(Manifest.permission.READ_CONTACTS, s(R.string.perm_contacts))
        if (cfg.phone.simAlert || cfg.phone.longCallMinutes > 0) out.putIfAbsent(Manifest.permission.READ_PHONE_STATE, s(R.string.perm_phone_state))
        if (cfg.phone.longCallMinutes > 0 || cfg.phone.scamGuard) out.putIfAbsent(Manifest.permission.READ_CONTACTS, s(R.string.perm_contacts))
        if (BuildConfig.FULL && cfg.phone.safeZoneRadius > 0) {
            out.putIfAbsent(Manifest.permission.ACCESS_FINE_LOCATION, s(R.string.perm_safe_zone))
            out[Manifest.permission.ACCESS_BACKGROUND_LOCATION] = s(R.string.perm_safe_zone)
        }
        val notices = cfg.phone.heatAlert || cfg.phone.morningBrief || cfg.phone.fallDetection || cfg.phone.remoteAppAlert
        if ((cfg.reminders.isNotEmpty() || notices) && Build.VERSION.SDK_INT >= 33) {
            out[Manifest.permission.POST_NOTIFICATIONS] = s(R.string.perm_reminders)
        }
        return out.map { (p, w) -> Need(p, w) }
    }

    fun missing(context: Context, cfg: LauncherConfig): List<Need> =
        required(context, cfg).filter { !granted(context, it.permission) }

    fun requiredSpecial(context: Context, cfg: LauncherConfig): List<Special> = buildList {
        val messagesTile = cfg.pages.any { p -> p.tiles.any { it.type == TileType.MESSAGES } }
        if ((cfg.phone.badges || messagesTile) && BuildConfig.NOTIFICATIONS) add(
            Special("badges", context.getString(R.string.special_badges),
                context.getString(R.string.special_badges_why) + (if (restricted()) " " + context.getString(R.string.special_badges_restricted) else ""),
                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
        )
        if (cfg.phone.homeButton) add(
            Special("overlay", context.getString(R.string.special_overlay), context.getString(R.string.special_overlay_why),
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION),
        )
        if (cfg.phone.fontScale > 0f || cfg.phone.screenTimeoutSeconds > 0 || cfg.phone.brightnessPercent > 0) add(
            Special("write_settings", context.getString(R.string.special_write_settings), context.getString(R.string.special_write_settings_why),
                Settings.ACTION_MANAGE_WRITE_SETTINGS),
        )
        if (cfg.pages.any { p -> p.tiles.any { it.type == TileType.MISSED_CALLS } } && !BuildConfig.CALL_LOG) add(
            Special("screening", context.getString(R.string.special_screening), context.getString(R.string.special_screening_why), ""),
        )
        if (cfg.phone.blockPremium || cfg.phone.blockInternational || cfg.phone.longCallMinutes > 0) add(
            Special("redirect", context.getString(R.string.special_redirect), context.getString(R.string.special_redirect_why), ""),
        )
        if (needsBattery(context, cfg)) add(
            Special("battery", context.getString(R.string.special_battery), context.getString(R.string.special_battery_why),
                Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
        )
        if (cfg.phone.ringerLock) add(
            Special("dnd", context.getString(R.string.special_dnd), context.getString(R.string.special_dnd_why),
                Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS),
        )
        // Da Android 14 Play non concede più da solo lo schermo intero: senza, «Stai bene?» dopo una caduta
        // e l'allarme dei promemoria restano una notifica (e l'SOS automatico della caduta non parte).
        if (android.os.Build.VERSION.SDK_INT >= 34 && (cfg.reminders.isNotEmpty() || cfg.phone.fallDetection)) add(
            Special("fullscreen", context.getString(R.string.special_fullscreen), context.getString(R.string.special_fullscreen_why),
                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT),
        )
        // Sveglie esatte (edizione Play da Android 14, tutte su Android 12): senza, i promemoria possono slittare.
        if (android.os.Build.VERSION.SDK_INT >= 31 && cfg.reminders.isNotEmpty()) add(
            Special("alarms", context.getString(R.string.special_alarms), context.getString(R.string.special_alarms_why),
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM),
        )
    }

    fun missingSpecial(context: Context, cfg: LauncherConfig): List<Special> = requiredSpecial(context, cfg).filter {
        when (it.key) {
            "badges" -> !Badges.isEnabled(context)
            "dnd" -> !context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted
            "overlay" -> !Settings.canDrawOverlays(context)
            "write_settings" -> !Settings.System.canWrite(context)
            "battery" -> !batteryUnrestricted(context)
            "fullscreen" -> android.os.Build.VERSION.SDK_INT >= 34 && !context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()
            "alarms" -> android.os.Build.VERSION.SDK_INT >= 31 && !context.getSystemService(android.app.AlarmManager::class.java).canScheduleExactAlarms()
            "redirect", "screening" -> {
                val role = roleOf(it.key)
                context.getSystemService(android.app.role.RoleManager::class.java).let { rm -> rm.isRoleAvailable(role) && !rm.isRoleHeld(role) }
            }
            else -> false
        }
    }

    /**
     * Apre una pagina di sistema; se Android non la offre (o la rifiuta) apre almeno le
     * «Informazioni app» di SemplicePhone, così il pulsante non resta mai senza effetto.
     */
    fun openSystemPage(context: Context, intent: Intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val ok = runCatching { context.startActivity(intent) }.isSuccess
        if (!ok) runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    /** Intent per chiedere il ruolo (va lanciato con startActivityForResult: con startActivity Android lo chiude subito). */
    fun roleIntent(context: Context, s: Special): Intent? =
        if (s.key != "redirect" && s.key != "screening") null
        else context.getSystemService(android.app.role.RoleManager::class.java)
            .takeIf { it.isRoleAvailable(roleOf(s.key)) }
            ?.createRequestRoleIntent(roleOf(s.key))

    private fun roleOf(key: String): String =
        if (key == "screening") android.app.role.RoleManager.ROLE_CALL_SCREENING else android.app.role.RoleManager.ROLE_CALL_REDIRECTION

    fun openSpecial(context: Context, s: Special) {
        if (s.key == "redirect" || s.key == "screening") return // vedi roleIntent: lo lancia l'Activity con un launcher
        val intent = Intent(s.settingsAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // La pagina della sovrapposizione va aperta direttamente sull'app, non sull'elenco.
        if (s.key == "overlay" || s.key == "write_settings" || s.key == "fullscreen" || s.key == "alarms") intent.data = android.net.Uri.parse("package:${context.packageName}")
        // Accesso alle notifiche: direttamente sulla pagina di SemplicePhone; se Android lo tiene
        // bloccato (app scaricata dal browser) toccando l'interruttore spiega come sbloccarlo.
        if (s.key == "badges") {
            intent.setAction(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
                .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                    android.content.ComponentName(context, "app.semplicephone.phone.BadgeListener").flattenToString())
        }
        val ok = runCatching { context.startActivity(intent) }.isSuccess
        if (!ok) openSystemPage(context, Intent(s.settingsAction))
    }

    /** Android 13+ blocca l'accesso alle notifiche delle app installate dal browser finché non lo si sblocca. */
    private fun restricted(): Boolean = android.os.Build.VERSION.SDK_INT >= 33 && BuildConfig.EDITION == "standard"

    /**
     * Esclusione dal risparmio batteria: serve se qualcosa deve funzionare anche a telefono fermo
     * (promemoria, rilevamento cadute, gestione da remoto). Alcuni produttori (Xiaomi, Samsung,
     * Huawei…) addormentano le app e ritardano allarmi e aggiornamenti.
     */
    fun needsBattery(context: Context, cfg: LauncherConfig): Boolean =
        cfg.reminders.isNotEmpty() || cfg.phone.fallDetection || app.semplicephone.remote.RemoteSettings(context).enabled

    fun batteryUnrestricted(context: Context): Boolean = runCatching {
        context.getSystemService(android.os.PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
    }.getOrDefault(true)

    /**
     * Cosa non funziona per un permesso mancante, in parole semplici (Home e portale): prima la chiamata
     * SOS, poi il resto; per gli accessi speciali il loro nome.
     */
    fun problems(context: Context, cfg: LauncherConfig, homeOnly: Boolean = false): List<String> {
        val runtime = missing(context, cfg).filter { !homeOnly || it.permission in SAFETY }
        val sos = cfg.pages.any { p -> p.tiles.any { it.type == TileType.SOS } } || cfg.phone.fallDetection
        return buildList {
            if (sos && runtime.any { it.permission == Manifest.permission.CALL_PHONE }) add(context.getString(R.string.perm_sos_call))
            runtime.forEach { add(it.why) }
            missingSpecial(context, cfg).filter { !homeOnly || it.key in SAFETY_SPECIAL }.forEach { add(shortWhy(context, it.key) ?: it.label) }
        }.distinct()
    }

    /** Cosa fa un accesso speciale, in poche parole (il suo nome di sistema non dice niente a chi usa la Home). */
    private fun shortWhy(context: Context, key: String): String? = when (key) {
        "badges" -> R.string.special_badges_short
        "overlay" -> R.string.special_overlay_short
        "write_settings" -> R.string.special_write_settings_short
        "screening" -> R.string.special_screening_short
        "redirect" -> R.string.special_redirect_short
        "battery" -> R.string.special_battery_short
        "dnd" -> R.string.special_dnd_short
        "fullscreen" -> R.string.special_fullscreen_short
        "alarms" -> R.string.special_alarms_short
        else -> null
    }?.let { context.getString(it) }

    /**
     * In Home si segnala solo ciò che riguarda la sicurezza (SOS, cadute, promemoria, avvisi): il resto
     * (pallini, testo grande…) solo nelle impostazioni e al portale, per non lasciare un riquadro fisso
     * che porta la persona nelle pagine di Android.
     */
    private val SAFETY = setOf(
        // READ_PHONE_STATE no: senza, la cascata SOS usa la modalità audio (e va insieme a CALL_PHONE).
        Manifest.permission.CALL_PHONE, Manifest.permission.SEND_SMS,
        Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.POST_NOTIFICATIONS,
    )
    private val SAFETY_SPECIAL = setOf("fullscreen", "alarms", "battery")

    /** Primo accesso speciale di sicurezza che manca (dopo i permessi normali). */
    fun firstMissingSpecial(context: Context, cfg: LauncherConfig): Special? =
        missingSpecial(context, cfg).firstOrNull { it.key in SAFETY_SPECIAL }

    /** Il permesso da sistemare per primo (quello della chiamata SOS, se manca), o null. */
    fun firstMissing(context: Context, cfg: LauncherConfig): String? {
        val m = missing(context, cfg).map { it.permission }.filter { it in SAFETY }
        return m.firstOrNull { it == Manifest.permission.CALL_PHONE } ?: m.firstOrNull()
    }

    fun granted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
