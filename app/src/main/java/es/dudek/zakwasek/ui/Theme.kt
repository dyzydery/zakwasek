package es.dudek.zakwasek.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val Light = lightColorScheme(primary = Color(0xFFC2571A), secondary = Color(0xFF5D6B3C))
private val Dark = darkColorScheme(primary = Color(0xFFFFB68E), secondary = Color(0xFFC5D49C))

@Composable
fun ZakwasekTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val ctx = LocalContext.current
    // Dynamic color (Android 12+) — z tapety, fallback na własną paletę
    val scheme = runCatching { if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx) }
        .getOrElse { if (dark) Dark else Light }
    MaterialTheme(colorScheme = scheme, content = content)
}
