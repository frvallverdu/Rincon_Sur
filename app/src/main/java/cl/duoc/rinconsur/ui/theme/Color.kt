package cl.duoc.rinconsur.ui.theme
// Aquí se definen los colores base de la aplicación. El tema los reutiliza para mantener una apariencia consistente en todas las pantallas.

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Azul = Color(0xFF2457C5)
private val AzulOscuro = Color(0xFF173778)
private val AzulSuave = Color(0xFFDCE7FF)
private val Turquesa = Color(0xFF087E8B)
private val TurquesaSuave = Color(0xFFCDEFF0)
private val Ambar = Color(0xFF986000)
private val AmbarSuave = Color(0xFFFFE9B8)
private val FondoClaro = Color(0xFFF7F9FE)
private val TextoOscuro = Color(0xFF202938)
private val GrisAzulado = Color(0xFFE7ECF5)

val ColoresRinconSur = lightColorScheme(
    primary = Azul,
    onPrimary = Color.White,
    primaryContainer = AzulSuave,
    onPrimaryContainer = AzulOscuro,
    secondary = Turquesa,
    onSecondary = Color.White,
    secondaryContainer = TurquesaSuave,
    onSecondaryContainer = Color(0xFF073F45),
    tertiary = Ambar,
    onTertiary = Color.White,
    tertiaryContainer = AmbarSuave,
    onTertiaryContainer = Color(0xFF3F2E00),
    background = FondoClaro,
    onBackground = TextoOscuro,
    surface = Color.White,
    onSurface = TextoOscuro,
    surfaceVariant = GrisAzulado,
    onSurfaceVariant = Color(0xFF465265),
    outline = Color(0xFF707D91),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)
