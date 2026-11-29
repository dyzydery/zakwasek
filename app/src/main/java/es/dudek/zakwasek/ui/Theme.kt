package es.dudek.zakwasek.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta "zakwas": palony pomarańcz, butelkowa zieleń, musztarda na ciepłym tle.
object Brand {
    val Orange = Color(0xFFE2622A)
    val OrangeDeep = Color(0xFFB8441A)
    val Teal = Color(0xFF1F6F6B)
    val Mustard = Color(0xFFE0A526)
    val Cream = Color(0xFFFBF6EF)
    val Ink = Color(0xFF241A14)
    val Night = Color(0xFF15110E)
    val NightSurface = Color(0xFF221B16)
}

private val Light = lightColorScheme(
    primary = Brand.Orange, onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCB), onPrimaryContainer = Color(0xFF3A1100),
    secondary = Brand.Teal, onSecondary = Color.White,
    secondaryContainer = Color(0xFFC4EBE6), onSecondaryContainer = Color(0xFF00201E),
    tertiary = Brand.Mustard, onTertiary = Color(0xFF261A00),
    tertiaryContainer = Color(0xFFFFE6B0), onTertiaryContainer = Color(0xFF261A00),
    background = Brand.Cream, onBackground = Brand.Ink,
    surface = Brand.Cream, onSurface = Brand.Ink,
    surfaceVariant = Color(0xFFF1E6DB), onSurfaceVariant = Color(0xFF6B5B4F),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFBF7),
    surfaceContainer = Color(0xFFF7EEE5),
    surfaceContainerHigh = Color(0xFFF1E6DB),
    outline = Color(0xFFB3A194), outlineVariant = Color(0xFFE5D7CA),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFFF9A6B), onPrimary = Color(0xFF4A1700),
    primaryContainer = Color(0xFF7A2E0C), onPrimaryContainer = Color(0xFFFFDBCB),
    secondary = Color(0xFF8AD3CB), onSecondary = Color(0xFF003734),
    secondaryContainer = Color(0xFF16504C), onSecondaryContainer = Color(0xFFC4EBE6),
    tertiary = Color(0xFFF2C25B), onTertiary = Color(0xFF3F2E00),
    tertiaryContainer = Color(0xFF5B4300), onTertiaryContainer = Color(0xFFFFE6B0),
    background = Brand.Night, onBackground = Color(0xFFF2E6DC),
    surface = Brand.Night, onSurface = Color(0xFFF2E6DC),
    surfaceVariant = Color(0xFF3A2F27), onSurfaceVariant = Color(0xFFD5C3B6),
    surfaceContainerLowest = Color(0xFF0F0C0A),
    surfaceContainerLow = Color(0xFF1C1612),
    surfaceContainer = Brand.NightSurface,
    surfaceContainerHigh = Color(0xFF2C241E),
    outline = Color(0xFF9D8C80), outlineVariant = Color(0xFF4A3D34),
)

private val base = Typography()
private val AppTypography = Typography(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Black, letterSpacing = (-1).sp),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelSmall = base.labelSmall.copy(letterSpacing = 0.3.sp),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
)

@Composable
fun ZakwasekTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

/** Kolor akcentu dla wzorca ruchu — spójny w całej aplikacji. */
object PatternColors {
    private val map = mapOf(
        "squat" to Color(0xFFE2622A),
        "hinge" to Color(0xFFC9452F),
        "lunge" to Color(0xFFE08A1E),
        "push_horizontal" to Color(0xFF2E7DBA),
        "push_vertical" to Color(0xFF4F63C9),
        "pull_horizontal" to Color(0xFF1F8A70),
        "pull_vertical" to Color(0xFF2F9E9A),
        "core" to Color(0xFF8E4FB8),
        "carry" to Color(0xFF7A6A2E),
        "conditioning" to Color(0xFFD23C6B),
        "mobility" to Color(0xFF5E9B3C),
    )

    @Composable @ReadOnlyComposable
    fun of(pattern: String): Color {
        val c = map[pattern] ?: MaterialTheme.colorScheme.primary
        return if (isSystemInDarkTheme()) lerpToWhite(c, 0.35f) else c
    }

    private fun lerpToWhite(c: Color, t: Float) =
        Color(c.red + (1 - c.red) * t, c.green + (1 - c.green) * t, c.blue + (1 - c.blue) * t, c.alpha)
}

val MonoNumbers = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold)
