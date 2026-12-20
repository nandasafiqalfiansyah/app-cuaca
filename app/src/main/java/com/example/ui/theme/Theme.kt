package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalSkyAtmosphere = staticCompositionLocalOf {
    resolveSkyAtmosphere(icon = "partly-cloudy", isDay = true)
}

private val AtmosphericColorScheme = darkColorScheme(
    primary = AccentCyanMist,
    onPrimary = SkyMidnight,
    primaryContainer = Color(0xFF164A7A),
    onPrimaryContainer = TextPrimaryLight,
    secondary = AccentSunGold,
    onSecondary = SkyMidnight,
    secondaryContainer = Color(0xFF3E351B),
    onSecondaryContainer = Color(0xFFFFE59E),
    tertiary = AccentSafeMint,
    onTertiary = SkyMidnight,
    background = SkyMidnight,
    onBackground = TextPrimaryLight,
    surface = SkyDeepNavy,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFF173557),
    onSurfaceVariant = TextSecondaryLight,
    outline = GlassBorderLight,
    error = AccentAlertCoral,
    onError = SkyMidnight
)

@Composable
fun AwanCuacaTheme(
    atmosphere: SkyAtmosphere = resolveSkyAtmosphere(icon = "partly-cloudy", isDay = true),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalSkyAtmosphere provides atmosphere) {
        MaterialTheme(
            colorScheme = AtmosphericColorScheme.copy(
                primary = atmosphere.accentColor,
                background = atmosphere.bottomColor
            ),
            typography = AppTypography,
            content = content
        )
    }
}
