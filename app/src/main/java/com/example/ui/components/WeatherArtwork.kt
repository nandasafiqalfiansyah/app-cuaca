package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentCyanMist
import com.example.ui.theme.AccentRainBlue
import com.example.ui.theme.AccentSunGold
import com.example.ui.theme.AccentWarmAmber
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassSurfaceWhite
import com.example.ui.theme.LocalSkyAtmosphere
import com.example.ui.theme.SkyAtmosphere
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DynamicSkyBackground(
    modifier: Modifier = Modifier,
    atmosphere: SkyAtmosphere = LocalSkyAtmosphere.current
) {
    val topColor by animateColorAsState(
        targetValue = atmosphere.topColor,
        animationSpec = tween(durationMillis = 850),
        label = "sky_top"
    )
    val midColor by animateColorAsState(
        targetValue = atmosphere.midColor,
        animationSpec = tween(durationMillis = 850),
        label = "sky_mid"
    )
    val bottomColor by animateColorAsState(
        targetValue = atmosphere.bottomColor,
        animationSpec = tween(durationMillis = 850),
        label = "sky_bottom"
    )
    val glowColor by animateColorAsState(
        targetValue = atmosphere.glowColor,
        animationSpec = tween(durationMillis = 850),
        label = "sky_glow"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "sky_motion")
    val rainPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain_phase"
    )
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Primary multi-stop vertical sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to topColor,
                    0.48f to midColor,
                    1.0f to bottomColor
                )
            )
        )

        // Radiant solar / lunar atmospheric halo in upper right
        val haloCenter = Offset(
            x = size.width * (0.80f + (driftPhase - 0.5f) * 0.04f),
            y = size.height * 0.14f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor, Color.Transparent),
                center = haloCenter,
                radius = size.width * 0.72f
            ),
            radius = size.width * 0.72f,
            center = haloCenter
        )

        // Starlight dots on clear/partly-cloudy night skies
        if (atmosphere.isNight && !atmosphere.hasRain) {
            val starCoords = listOf(
                0.12f to 0.08f, 0.27f to 0.14f, 0.44f to 0.06f, 0.62f to 0.11f,
                0.85f to 0.09f, 0.18f to 0.24f, 0.52f to 0.21f, 0.74f to 0.27f,
                0.91f to 0.19f, 0.34f to 0.30f, 0.09f to 0.34f, 0.68f to 0.16f
            )
            starCoords.forEachIndexed { idx, (rx, ry) ->
                val twinkle = 0.25f + 0.55f * ((sin((driftPhase * 2f * PI) + idx * 1.1).toFloat() + 1f) * 0.5f)
                drawCircle(
                    color = Color.White.copy(alpha = twinkle),
                    radius = if (idx % 3 == 0) 2.2.dp.toPx() else 1.3.dp.toPx(),
                    center = Offset(size.width * rx, size.height * ry)
                )
            }
        }

        // Translucent drifting cloud mist bands
        if (atmosphere.hasClouds) {
            val offsetShift = (driftPhase - 0.5f) * size.width * 0.12f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.11f), Color.Transparent),
                    center = Offset(size.width * 0.18f + offsetShift, size.height * 0.22f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.18f + offsetShift, size.height * 0.22f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.85f - offsetShift, size.height * 0.36f),
                    radius = size.width * 0.50f
                ),
                radius = size.width * 0.50f,
                center = Offset(size.width * 0.85f - offsetShift, size.height * 0.36f)
            )
        }

        // Subtle animated diagonal rain streaks
        if (atmosphere.hasRain) {
            val streakCount = if (atmosphere.hasStorm) 24 else 16
            for (i in 0 until streakCount) {
                val colFraction = ((i * 37) % 100) / 100f
                val rowOffset = ((i * 53) % 100) / 100f
                val yNorm = (rowOffset + rainPhase) % 1f
                val startX = size.width * colFraction
                val startY = size.height * (yNorm * 0.72f)
                val streakLen = if (atmosphere.hasStorm) 26.dp.toPx() else 18.dp.toPx()
                val alpha = (1f - yNorm) * if (atmosphere.hasStorm) 0.26f else 0.18f
                drawLine(
                    color = AccentCyanMist.copy(alpha = alpha.coerceIn(0.03f, 0.28f)),
                    start = Offset(startX, startY),
                    end = Offset(startX - streakLen * 0.22f, startY + streakLen),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    containerColor: Color = GlassSurfaceWhite,
    borderColor: Color = GlassBorderLight,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun WeatherGlyph(
    icon: String?,
    isDay: Boolean,
    modifier: Modifier = Modifier
) {
    val key = icon?.lowercase()?.trim().orEmpty()
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when {
            key.contains("thunder") || key.contains("storm") -> {
                drawCloudShape(
                    topOffset = h * 0.14f,
                    scale = 0.88f,
                    tintTop = Color(0xFFD5E1F2),
                    tintBottom = Color(0xFF7B93B8)
                )
                drawLightningBolt(w, h)
                drawRainDrops(w, h, count = 2, yStart = h * 0.73f, xOffsets = listOf(0.28f, 0.72f))
            }
            key.contains("rain") -> {
                drawCloudShape(
                    topOffset = h * 0.14f,
                    scale = 0.88f,
                    tintTop = Color(0xFFEAF3FF),
                    tintBottom = Color(0xFF9AB7DB)
                )
                drawRainDrops(w, h, count = 3, yStart = h * 0.71f, xOffsets = listOf(0.30f, 0.50f, 0.70f))
            }
            key.contains("drizzle") -> {
                if (isDay) {
                    drawSunDisc(center = Offset(w * 0.66f, h * 0.30f), radius = w * 0.19f)
                } else {
                    drawCrescentMoon(center = Offset(w * 0.68f, h * 0.28f), radius = w * 0.17f)
                }
                drawCloudShape(
                    topOffset = h * 0.22f,
                    scale = 0.84f,
                    tintTop = Color(0xFFF5F9FF),
                    tintBottom = Color(0xFFB5CBE6)
                )
                drawRainDrops(w, h, count = 2, yStart = h * 0.75f, xOffsets = listOf(0.38f, 0.60f))
            }
            key.contains("fog") || key.contains("mist") -> {
                drawCloudShape(
                    topOffset = h * 0.16f,
                    scale = 0.84f,
                    tintTop = Color(0xFFE6EEF8),
                    tintBottom = Color(0xFFB0C4DA)
                )
                val lineY = listOf(h * 0.74f, h * 0.85f)
                lineY.forEachIndexed { idx, y ->
                    drawLine(
                        color = Color.White.copy(alpha = if (idx == 0) 0.75f else 0.48f),
                        start = Offset(w * (0.20f + idx * 0.08f), y),
                        end = Offset(w * (0.80f - idx * 0.06f), y),
                        strokeWidth = h * 0.065f,
                        cap = StrokeCap.Round
                    )
                }
            }
            key.contains("partly") -> {
                if (isDay) {
                    drawSunDisc(center = Offset(w * 0.64f, h * 0.34f), radius = w * 0.22f)
                } else {
                    drawCrescentMoon(center = Offset(w * 0.66f, h * 0.32f), radius = w * 0.19f)
                }
                drawCloudShape(
                    topOffset = h * 0.32f,
                    scale = 0.84f,
                    tintTop = Color(0xFFFFFFFF),
                    tintBottom = Color(0xFFD0E3FA)
                )
            }
            key.contains("cloud") -> {
                drawCloudShape(
                    topOffset = h * 0.22f,
                    scale = 0.92f,
                    tintTop = Color(0xFFF2F7FF),
                    tintBottom = Color(0xFFB5CCE6)
                )
            }
            else -> {
                if (isDay) {
                    drawSunDisc(center = Offset(w * 0.50f, h * 0.50f), radius = w * 0.28f, withRays = true)
                } else {
                    drawCrescentMoon(center = Offset(w * 0.50f, h * 0.50f), radius = w * 0.28f)
                }
            }
        }
    }
}

private fun DrawScope.drawSunDisc(center: Offset, radius: Float, withRays: Boolean = false) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AccentSunGold.copy(alpha = 0.55f), Color.Transparent),
            center = center,
            radius = radius * 1.75f
        ),
        radius = radius * 1.75f,
        center = center
    )
    if (withRays) {
        val rayCount = 8
        for (i in 0 until rayCount) {
            val angleRad = (i * 45.0) * PI / 180.0
            val start = Offset(
                center.x + (radius * 1.25f) * cos(angleRad).toFloat(),
                center.y + (radius * 1.25f) * sin(angleRad).toFloat()
            )
            val end = Offset(
                center.x + (radius * 1.56f) * cos(angleRad).toFloat(),
                center.y + (radius * 1.56f) * sin(angleRad).toFloat()
            )
            drawLine(
                color = AccentSunGold,
                start = start,
                end = end,
                strokeWidth = radius * 0.18f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFE57F), AccentWarmAmber),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawCrescentMoon(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x55B8DAFF), Color.Transparent),
            center = center,
            radius = radius * 1.8f
        ),
        radius = radius * 1.8f,
        center = center
    )
    val moonPath = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - radius,
                top = center.y - radius,
                right = center.x + radius,
                bottom = center.y + radius
            )
        )
    }
    val cutPath = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - radius * 0.45f,
                top = center.y - radius * 1.15f,
                right = center.x + radius * 1.35f,
                bottom = center.y + radius * 0.65f
            )
        )
    }
    val crescent = Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, moonPath, cutPath)
    drawPath(
        path = crescent,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF5FAFF), Color(0xFFB3D4FF)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        )
    )
}

private fun DrawScope.drawCloudShape(
    topOffset: Float,
    scale: Float,
    tintTop: Color,
    tintBottom: Color
) {
    val w = size.width * scale
    val h = size.height * scale * 0.54f
    val left = (size.width - w) / 2f
    val brush = Brush.verticalGradient(
        colors = listOf(tintTop, tintBottom),
        startY = topOffset,
        endY = topOffset + h
    )
    // Base rounded pill
    drawRoundRect(
        brush = brush,
        topLeft = Offset(left + w * 0.08f, topOffset + h * 0.42f),
        size = Size(w * 0.84f, h * 0.56f),
        cornerRadius = CornerRadius(h * 0.30f, h * 0.30f)
    )
    // Left puff
    drawCircle(
        brush = brush,
        radius = h * 0.35f,
        center = Offset(left + w * 0.34f, topOffset + h * 0.46f)
    )
    // Main tall center-right puff
    drawCircle(
        brush = brush,
        radius = h * 0.44f,
        center = Offset(left + w * 0.57f, topOffset + h * 0.38f)
    )
}

private fun DrawScope.drawRainDrops(
    w: Float,
    h: Float,
    count: Int,
    yStart: Float,
    xOffsets: List<Float>
) {
    val len = h * 0.16f
    xOffsets.take(count).forEach { xFrac ->
        val x = w * xFrac
        drawLine(
            color = AccentRainBlue,
            start = Offset(x, yStart),
            end = Offset(x - len * 0.25f, yStart + len),
            strokeWidth = (w * 0.065f).coerceAtLeast(2.dp.toPx()),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawLightningBolt(w: Float, h: Float) {
    val path = Path().apply {
        moveTo(w * 0.54f, h * 0.58f)
        lineTo(w * 0.43f, h * 0.77f)
        lineTo(w * 0.52f, h * 0.77f)
        lineTo(w * 0.46f, h * 0.94f)
        lineTo(w * 0.62f, h * 0.71f)
        lineTo(w * 0.53f, h * 0.71f)
        close()
    }
    drawPath(path = path, color = AccentSunGold)
}

@Composable
fun WindCompassDial(
    degrees: Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = (size.minDimension / 2f) - 4.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer ring
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Cardinal tick marks (N, E, S, W)
            for (angle in listOf(0f, 90f, 180f, 270f)) {
                val rad = (angle - 90f) * PI / 180.0
                val inner = radius - 6.dp.toPx()
                drawLine(
                    color = if (angle == 0f) AccentSunGold else Color.White.copy(alpha = 0.55f),
                    start = Offset(
                        center.x + inner * cos(rad).toFloat(),
                        center.y + inner * sin(rad).toFloat()
                    ),
                    end = Offset(
                        center.x + radius * cos(rad).toFloat(),
                        center.y + radius * sin(rad).toFloat()
                    ),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Direction needle
            rotate(degrees = degrees, pivot = center) {
                val tipY = center.y - radius * 0.62f
                val tailY = center.y + radius * 0.52f
                drawLine(
                    color = AccentCyanMist,
                    start = Offset(center.x, tailY),
                    end = Offset(center.x, tipY),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                val arrowHead = Path().apply {
                    moveTo(center.x, tipY - 3.dp.toPx())
                    lineTo(center.x - 5.dp.toPx(), tipY + 7.dp.toPx())
                    lineTo(center.x + 5.dp.toPx(), tipY + 7.dp.toPx())
                    close()
                }
                drawPath(path = arrowHead, color = AccentCyanMist)
            }

            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = center
            )
        }
    }
}
