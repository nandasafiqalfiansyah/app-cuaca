package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Core Brand & Atmospheric Tokens
val SkyMidnight = Color(0xFF071526)
val SkyDeepNavy = Color(0xFF0F294A)
val SkyCerulean = Color(0xFF1A5699)
val SkyAzure = Color(0xFF2B7FD4)
val SkyHorizon = Color(0xFF56A8E8)

val AccentSunGold = Color(0xFFFFC845)
val AccentWarmAmber = Color(0xFFFF9E2C)
val AccentCyanMist = Color(0xFF5AE4FF)
val AccentRainBlue = Color(0xFF3CC5FF)
val AccentStormViolet = Color(0xFF8B7BFF)
val AccentAlertCoral = Color(0xFFFF6B6B)
val AccentSafeMint = Color(0xFF3EE0A0)

val GlassSurfaceWhite = Color(0x1EFFFFFF)
val GlassSurfaceElevated = Color(0x2BFFFFFF)
val GlassBorderLight = Color(0x36FFFFFF)
val GlassBorderSubtle = Color(0x1EFFFFFF)

val TextPrimaryLight = Color(0xFFF7FAFF)
val TextSecondaryLight = Color(0xCCF0F6FF)
val TextMutedLight = Color(0x99D6E6FA)

@Immutable
data class SkyAtmosphere(
    val topColor: Color,
    val midColor: Color,
    val bottomColor: Color,
    val glowColor: Color,
    val accentColor: Color,
    val isNight: Boolean,
    val hasRain: Boolean,
    val hasStorm: Boolean,
    val hasClouds: Boolean
)

fun resolveSkyAtmosphere(icon: String?, isDay: Boolean): SkyAtmosphere {
    val normalized = icon?.lowercase()?.trim().orEmpty()
    return when {
        normalized.contains("thunder") || normalized.contains("storm") -> SkyAtmosphere(
            topColor = Color(0xFF0E1226),
            midColor = Color(0xFF1E2247),
            bottomColor = Color(0xFF141830),
            glowColor = Color(0x558B7BFF),
            accentColor = AccentSunGold,
            isNight = true,
            hasRain = true,
            hasStorm = true,
            hasClouds = true
        )
        normalized.contains("rain") || normalized.contains("drizzle") -> if (isDay) {
            SkyAtmosphere(
                topColor = Color(0xFF132E47),
                midColor = Color(0xFF1F4B6E),
                bottomColor = Color(0xFF0E2338),
                glowColor = Color(0x443CC5FF),
                accentColor = AccentCyanMist,
                isNight = false,
                hasRain = true,
                hasStorm = false,
                hasClouds = true
            )
        } else {
            SkyAtmosphere(
                topColor = Color(0xFF091726),
                midColor = Color(0xFF132C45),
                bottomColor = Color(0xFF081421),
                glowColor = Color(0x383CC5FF),
                accentColor = AccentCyanMist,
                isNight = true,
                hasRain = true,
                hasStorm = false,
                hasClouds = true
            )
        }
        normalized.contains("fog") || normalized.contains("mist") -> SkyAtmosphere(
            topColor = if (isDay) Color(0xFF2B4359) else Color(0xFF13202E),
            midColor = if (isDay) Color(0xFF425E75) else Color(0xFF1F3245),
            bottomColor = if (isDay) Color(0xFF1E3245) else Color(0xFF0D1721),
            glowColor = Color(0x33B8D8EE),
            accentColor = AccentCyanMist,
            isNight = !isDay,
            hasRain = false,
            hasStorm = false,
            hasClouds = true
        )
        normalized.contains("cloud") && !normalized.contains("partly") -> SkyAtmosphere(
            topColor = if (isDay) Color(0xFF1D3F66) else Color(0xFF0D1D33),
            midColor = if (isDay) Color(0xFF325E8A) else Color(0xFF193252),
            bottomColor = if (isDay) Color(0xFF183454) else Color(0xFF0A1626),
            glowColor = Color(0x3890C5F0),
            accentColor = AccentCyanMist,
            isNight = !isDay,
            hasRain = false,
            hasStorm = false,
            hasClouds = true
        )
        normalized.contains("partly") -> if (isDay) {
            SkyAtmosphere(
                topColor = Color(0xFF0E4587),
                midColor = Color(0xFF1E6FB8),
                bottomColor = Color(0xFF10386B),
                glowColor = Color(0x55FFC845),
                accentColor = AccentSunGold,
                isNight = false,
                hasRain = false,
                hasStorm = false,
                hasClouds = true
            )
        } else {
            SkyAtmosphere(
                topColor = Color(0xFF09162E),
                midColor = Color(0xFF152C57),
                bottomColor = Color(0xFF0B1933),
                glowColor = Color(0x40A7C7FF),
                accentColor = AccentCyanMist,
                isNight = true,
                hasRain = false,
                hasStorm = false,
                hasClouds = true
            )
        }
        else -> if (isDay) {
            // Clear radiant tropical sky
            SkyAtmosphere(
                topColor = Color(0xFF0A4DA1),
                midColor = Color(0xFF1C7FD6),
                bottomColor = Color(0xFF104A8E),
                glowColor = Color(0x66FFD25A),
                accentColor = AccentSunGold,
                isNight = false,
                hasRain = false,
                hasStorm = false,
                hasClouds = false
            )
        } else {
            // Clear deep starlit night
            SkyAtmosphere(
                topColor = Color(0xFF061124),
                midColor = Color(0xFF11264D),
                bottomColor = Color(0xFF08142B),
                glowColor = Color(0x458CC0FF),
                accentColor = AccentCyanMist,
                isNight = true,
                hasRain = false,
                hasStorm = false,
                hasClouds = false
            )
        }
    }
}
