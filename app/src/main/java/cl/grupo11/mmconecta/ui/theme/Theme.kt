package cl.grupo11.mmconecta.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta provisional; no representa una identidad corporativa autorizada.
// Se completan más roles de color (tertiary, surface, outline) a mano, en
// vez de dejar que Material 3 use su morado por defecto para lo que no
// especificamos, para que toda la app se vea de un mismo "mundo de color".
private val LightColors = lightColorScheme(
    primary = Color(0xFF6B4E9B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9DDFF),
    onPrimaryContainer = Color(0xFF2B1F44),
    secondary = Color(0xFF7A6A8F),
    tertiary = Color(0xFFB2733B), // acento cálido (caramelo), para destacar sin competir con el morado
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE3C2),
    onTertiaryContainer = Color(0xFF3A2500),
    background = Color(0xFFFAF8FC),
    surface = Color(0xFFFFFDF9),
    surfaceVariant = Color(0xFFF0E9F7),
    outline = Color(0xFFD8CDF0)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFCBB3EA),
    onPrimary = Color(0xFF3A2A55),
    primaryContainer = Color(0xFF4C3A73),
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFFD8C9E8),
    tertiary = Color(0xFFE8B978),
    onTertiary = Color(0xFF3A2500),
    background = Color(0xFF1C1626),
    surface = Color(0xFF241C32),
    surfaceVariant = Color(0xFF342A47),
    outline = Color(0xFF8B7FA0)
)

// Tipografía propia: se mantiene la fuente del sistema (sin depender de
// descargar fuentes externas, para no arriesgar el build a dos semanas de
// la entrega), pero con más peso y algo de letterSpacing en los títulos
// para que se vean más "diseñados" y menos genéricos.
private val MMConectaTypography = Typography().let { base ->
    base.copy(
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold)
    )
}

// Esquinas más redondeadas en toda la app (botones, campos, tarjetas que no
// fijan su propio shape), para la sensación más suave y amigable del mockup.
private val MMConectaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MMConectaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = MMConectaTypography,
        shapes = MMConectaShapes,
        content = content
    )
}
