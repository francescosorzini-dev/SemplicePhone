package app.semplicephone.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import app.semplicephone.R
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.luminance

/**
 * Colori dell'interfaccia (gli stessi del portale: --bg, --ink, --mute, --line, --ok, --warn, --bad, --accent).
 * Ogni colore ha un significato: rosso solo per SOS ed emergenze, verde per le azioni «sì» (fatto, chiama,
 * avvia), arancio per fermare o fare attenzione, blu per le azioni neutre, nero per chiudere.
 * I colori dei riquadri scelti dall'utente sono un'altra cosa (tavolozza dei riquadri).
 */
object Palette {
    val Ground = Color(0xFFF7F5F0)
    val Ink = Color(0xFF1A1A1A)
    val Mute = Color(0xFF4F4B45)
    val Line = Color(0xFFD9D3C7)
    val Soft = Color(0xFFECE9E2)
    val Ok = Color(0xFF1B6E34)
    val Warn = Color(0xFFA84300)
    val Sos = Color(0xFFB71C1C)
    val Accent = Color(0xFF1F4FA8)
    val Amber = Color(0xFFFFA726)
    /** Sfondi tenui: avviso (arancio), nota (giallo), informazione (azzurro). */
    val WarnSoft = Color(0xFFFFE0B2)
    val NoteSoft = Color(0xFFFFF8E1)
    val InfoSoft = Color(0xFFE8F1FB)
}

/** Sei grandezze di testo per tutta l'app (i riquadri della Home hanno le loro, legate alla misura). */
object TextSize {
    val Small = 15.sp
    val Body = 18.sp
    val Label = 22.sp
    val Title = 28.sp
    val Big = 36.sp
    val Huge = 44.sp
}

/** Due raggi e quattro altezze di pulsante. */
object Ui {
    val ShapeBig = RoundedCornerShape(24.dp)
    val ShapeSmall = RoundedCornerShape(12.dp)
    /** Impostazioni e righe semplici. */
    val HeightSettings = 52.dp
    /** Righe grandi, pulsanti secondari nelle schermate grandi. */
    val HeightRow = 72.dp
    /** Pulsanti principali delle schermate grandi. */
    val HeightBig = 96.dp
    /** Pulsanti enormi (SOS, «STO BENE»). */
    val HeightHuge = 140.dp
}

/** "#RRGGBB" → Color; valore non valido → blu di default. */
fun parseColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: IllegalArgumentException) {
    Palette.Accent
}

/** Testo nero su sfondi chiari, bianco su scuri: la palette resta ad alto contrasto. */
fun contentColorFor(bg: Color): Color = if (bg.luminance() > 0.45f) Palette.Ink else Color.White

/** Atkinson Hyperlegible (Braille Institute, OFL): progettato per chi vede poco. */
val Atkinson = FontFamily(
    Font(R.font.atkinson_regular, FontWeight.Normal),
    Font(R.font.atkinson_bold, FontWeight.Bold),
)

/**
 * Atkinson ovunque e interlinea libera: con l'interlinea fissa di Material (24 sp) un testo ingrandito
 * su due righe si sovrapponeva (es. il titolo di un promemoria lungo in francese).
 */
private fun Typography.withFamily(f: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified), displayMedium = displayMedium.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
    displaySmall = displaySmall.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified), headlineLarge = headlineLarge.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
    headlineMedium = headlineMedium.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified), headlineSmall = headlineSmall.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
    titleLarge = titleLarge.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified), titleMedium = titleMedium.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
    titleSmall = titleSmall.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified), bodyLarge = bodyLarge.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
    bodyMedium = bodyMedium.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified), bodySmall = bodySmall.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
    labelLarge = labelLarge.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified), labelMedium = labelMedium.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
    labelSmall = labelSmall.copy(fontFamily = f, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
)

/** Scritte tutte maiuscole (opzione «phone.uppercase»), solo nelle schermate per chi usa il telefono. */
val LocalCaps = androidx.compose.runtime.staticCompositionLocalOf { false }

/** Il testo come va mostrato: in maiuscolo se l'opzione è attiva, con le regole della lingua (ß → SS). */
@Composable
fun shown(text: String): String =
    if (LocalCaps.current) text.uppercase(androidx.compose.ui.platform.LocalConfiguration.current.locales[0]) else text

@Composable
fun SempliceTheme(caps: Boolean = false, content: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(LocalCaps provides caps) { SempliceThemeInner(content) }
}

@Composable
private fun SempliceThemeInner(content: @Composable () -> Unit) {
    MaterialTheme(
        // Nero dello stile al posto del viola predefinito di Material (pulsanti, interruttori, campi, + e −).
        colorScheme = lightColorScheme(
            primary = Palette.Ink,
            onPrimary = Color.White,
            primaryContainer = Palette.Soft,
            onPrimaryContainer = Palette.Ink,
            secondary = Palette.Accent,
            onSecondary = Color.White,
            secondaryContainer = Palette.Soft,
            onSecondaryContainer = Palette.Ink,
            tertiary = Palette.Accent,
            surfaceVariant = Palette.Soft,
            onSurfaceVariant = Palette.Mute,
            outline = Palette.Mute,
            outlineVariant = Palette.Line,
            background = Palette.Ground,
            surface = Palette.Ground,
            onBackground = Palette.Ink,
            onSurface = Palette.Ink,
        ),
        typography = Typography().withFamily(Atkinson),
        content = content,
    )
}
