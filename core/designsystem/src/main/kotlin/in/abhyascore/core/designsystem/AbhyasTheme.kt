package `in`.abhyascore.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Original visual identity for AbhyasCore (calm, high-contrast academic teal/amber/sand palette).
 */
val AbhyasPrimary = Color(0xFF0E5E6F)
val AbhyasOnPrimary = Color(0xFFFFFFFF)
val AbhyasPrimaryContainer = Color(0xFFCCEBF0)
val AbhyasOnPrimaryContainer = Color(0xFF052B33)

val AbhyasSecondary = Color(0xFF3A8891)
val AbhyasTertiary = Color(0xFFB45309)
val AbhyasWarningBg = Color(0xFFFFF4E5)
val AbhyasWarningBorder = Color(0xFFD97706)
val AbhyasWarningText = Color(0xFF7C2D12)
val AbhyasSuccess = Color(0xFF15803D)
val AbhyasSuccessBg = Color(0xFFDCFCE7)
val AbhyasError = Color(0xFFB91C1C)
val AbhyasErrorBg = Color(0xFFFEE2E2)

private val LightColors = lightColorScheme(
    primary = AbhyasPrimary,
    onPrimary = AbhyasOnPrimary,
    primaryContainer = AbhyasPrimaryContainer,
    onPrimaryContainer = AbhyasOnPrimaryContainer,
    secondary = AbhyasSecondary,
    onSecondary = Color.White,
    tertiary = AbhyasTertiary,
    onTertiary = Color.White,
    background = Color(0xFFF6F8F9),
    onBackground = Color(0xFF111C21),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111C21),
    surfaceVariant = Color(0xFFEAF0F2),
    onSurfaceVariant = Color(0xFF3D525A),
    error = AbhyasError
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7AD1DE),
    onPrimary = Color(0xFF003640),
    primaryContainer = Color(0xFF0B4B59),
    onPrimaryContainer = Color(0xFFCCEBF0),
    secondary = Color(0xFF8CCCD4),
    onSecondary = Color(0xFF08353B),
    tertiary = Color(0xFFF5B06B),
    onTertiary = Color(0xFF472000),
    background = Color(0xFF0E1518),
    onBackground = Color(0xFFE3ECEF),
    surface = Color(0xFF141E22),
    onSurface = Color(0xFFE3ECEF),
    surfaceVariant = Color(0xFF1F2D33),
    onSurfaceVariant = Color(0xFFB4C8D0),
    error = Color(0xFFF87171)
)

private val AbhyasTypography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun AbhyasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AbhyasTypography,
        content = content
    )
}
