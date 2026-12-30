package `in`.abhyascore.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * AbhyasCore v2 Design System — "Calm Academic Studio".
 * Restrained palette, generous reading rhythm, accessible light & dark modes.
 */
object AbhyasSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object AbhyasRadius {
    val small = 12.dp
    val card = 16.dp
    val hero = 20.dp
    val chip = 20.dp
    val sheet = 24.dp
}

val AbhyasPrimary = Color(0xFF0F5C6E)
val AbhyasOnPrimary = Color(0xFFFFFFFF)
val AbhyasPrimaryContainer = Color(0xFFE3F1F4)
val AbhyasOnPrimaryContainer = Color(0xFF093640)

val AbhyasSecondary = Color(0xFF3E7C88)
val AbhyasTertiary = Color(0xFF9A5B00)

val AbhyasSuccess = Color(0xFF1B7A43)
val AbhyasSuccessBg = Color(0xFFE6F5EC)
val AbhyasWarningBg = Color(0xFFFFF6E6)
val AbhyasWarningBorder = Color(0xFFD99326)
val AbhyasWarningText = Color(0xFF7A4800)
val AbhyasError = Color(0xFFB42318)
val AbhyasErrorBg = Color(0xFFFDECEC)

// Restrained subject accents
val SubjectQuantAccent = Color(0xFF0F5C6E)
val SubjectQuantBg = Color(0xFFE3F1F4)
val SubjectPolityAccent = Color(0xFF5B4B8A)
val SubjectPolityBg = Color(0xFFEEEBF7)
val SubjectGeneralAccent = Color(0xFF2E7D5B)
val SubjectGeneralBg = Color(0xFFE6F3EC)

private val LightColors = lightColorScheme(
    primary = AbhyasPrimary,
    onPrimary = AbhyasOnPrimary,
    primaryContainer = AbhyasPrimaryContainer,
    onPrimaryContainer = AbhyasOnPrimaryContainer,
    secondary = AbhyasSecondary,
    onSecondary = Color.White,
    tertiary = AbhyasTertiary,
    onTertiary = Color.White,
    background = Color(0xFFF7F9FA),
    onBackground = Color(0xFF132026),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF132026),
    surfaceVariant = Color(0xFFEFF3F5),
    onSurfaceVariant = Color(0xFF52646D),
    outlineVariant = Color(0xFFD4DEE2),
    error = AbhyasError,
    errorContainer = AbhyasErrorBg
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF74C9DA),
    onPrimary = Color(0xFF042B34),
    primaryContainer = Color(0xFF123C47),
    onPrimaryContainer = Color(0xFFD7EEF2),
    secondary = Color(0xFF8CC8D4),
    onSecondary = Color(0xFF08323B),
    tertiary = Color(0xFFF5BE6B),
    onTertiary = Color(0xFF422600),
    background = Color(0xFF0F1417),
    onBackground = Color(0xFFE8F0F2),
    surface = Color(0xFF171F24),
    onSurface = Color(0xFFE8F0F2),
    surfaceVariant = Color(0xFF202B31),
    onSurfaceVariant = Color(0xFFA2B4BC),
    outlineVariant = Color(0xFF2E3D45),
    error = Color(0xFFF58C84),
    errorContainer = Color(0xFF3C1A18)
)

// Tuned for comfortable Latin + Devanagari reading
private val AbhyasTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 20.sp, lineHeight = 27.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.5.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.5.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
)

@Immutable
data class AbhyasSemanticColors(
    val success: Color,
    val successBg: Color,
    val warningBg: Color,
    val warningBorder: Color,
    val warningText: Color,
    val error: Color,
    val errorBg: Color
)

private val LightSemanticColors = AbhyasSemanticColors(
    success = AbhyasSuccess,
    successBg = AbhyasSuccessBg,
    warningBg = AbhyasWarningBg,
    warningBorder = AbhyasWarningBorder,
    warningText = AbhyasWarningText,
    error = AbhyasError,
    errorBg = AbhyasErrorBg
)

private val DarkSemanticColors = AbhyasSemanticColors(
    success = Color(0xFF6EE7A0),
    successBg = Color(0xFF143322),
    warningBg = Color(0xFF332510),
    warningBorder = Color(0xFFE0A64A),
    warningText = Color(0xFFF5C77E),
    error = Color(0xFFF58C84),
    errorBg = Color(0xFF3C1A18)
)

private val LocalAbhyasSemanticColors = staticCompositionLocalOf { LightSemanticColors }

object AbhyasTheme {
    val colors: AbhyasSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAbhyasSemanticColors.current
}

@Composable
fun AbhyasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalAbhyasSemanticColors provides if (darkTheme) DarkSemanticColors else LightSemanticColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AbhyasTypography,
            content = content
        )
    }
}
