package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AlertsData
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecastItem
import com.example.data.model.HourlyForecastItem
import com.example.data.model.SavedCity
import com.example.data.model.WeatherAlertItem
import com.example.data.model.WeatherForecastData
import com.example.ui.UiLoadState
import com.example.ui.WeatherUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.WeatherGlyph
import com.example.ui.components.WindCompassDial
import com.example.ui.theme.AccentAlertCoral
import com.example.ui.theme.AccentCyanMist
import com.example.ui.theme.AccentRainBlue
import com.example.ui.theme.AccentSunGold
import com.example.ui.theme.AccentWarmAmber
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceWhite
import com.example.ui.theme.SkyMidnight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryLight
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDashboardScreen(
    uiState: WeatherUiState,
    isWideScreen: Boolean,
    contentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onOpenCities: () -> Unit,
    onRequestGps: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenGempa: () -> Unit,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp)
                    .testTag("weather_dashboard_list"),
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + 8.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "top_header") {
                    WeatherTopBar(
                        city = uiState.selectedCity,
                        isLocatingGps = uiState.isLocatingGps,
                        isRefreshing = uiState.isRefreshing,
                        onOpenCities = onOpenCities,
                        onRequestGps = onRequestGps,
                        onRefresh = onRefresh
                    )
                }

                when (val forecastState = uiState.forecastState) {
                    is UiLoadState.Loading -> {
                        item(key = "loading_state") {
                            WeatherLoadingCard()
                        }
                    }

                    is UiLoadState.Error -> {
                        item(key = "error_state") {
                            WeatherErrorCard(
                                message = forecastState.message,
                                onRetry = onRefresh
                            )
                        }
                    }

                    is UiLoadState.Success -> {
                        val forecast = forecastState.data
                        val alertsData = (uiState.alertsState as? UiLoadState.Success<AlertsData>)?.data
                        val activeAlert = forecast.alert ?: alertsData?.weatherAlert
                        val activeQuakeAlert = alertsData?.earthquakeAlert

                        item(key = "hero_section") {
                            HeroWeatherSection(forecast = forecast)
                        }

                        if (activeAlert != null) {
                            item(key = "weather_alert_banner") {
                                ActiveWeatherAlertBanner(
                                    alert = activeAlert,
                                    onClick = onOpenAlerts
                                )
                            }
                        }

                        if (activeQuakeAlert != null) {
                            item(key = "quake_alert_strip") {
                                ActiveQuakeStripBanner(
                                    magnitude = activeQuakeAlert.magnitude ?: "-",
                                    title = activeQuakeAlert.title ?: "Gempa Terkini BMKG",
                                    body = activeQuakeAlert.body.orEmpty(),
                                    onClick = onOpenGempa
                                )
                            }
                        }

                        if (forecast.hourly.isNotEmpty()) {
                            item(key = "hourly_section") {
                                HourlyForecastSection(hourly = forecast.hourly)
                            }
                        }

                        if (forecast.daily.isNotEmpty()) {
                            item(key = "daily_section") {
                                DailyForecastSection(daily = forecast.daily)
                            }
                        }

                        item(key = "metrics_section") {
                            AtmosphericMetricsSection(
                                current = forecast.current,
                                isWideScreen = isWideScreen
                            )
                        }

                        item(key = "footer_source") {
                            Text(
                                text = stringResource(R.string.alert_source_footer),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedLight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherTopBar(
    city: SavedCity,
    isLocatingGps: Boolean,
    isRefreshing: Boolean,
    onOpenCities: () -> Unit,
    onRequestGps: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onOpenCities,
            shape = RoundedCornerShape(28.dp),
            color = GlassSurfaceWhite,
            border = BorderStroke(1.dp, GlassBorderLight),
            modifier = Modifier
                .weight(1f, fill = false)
                .testTag("city_selector_chip")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = AccentSunGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = city.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimaryLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (city.regionLabel.isNotBlank()) {
                        Text(
                            text = city.regionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.action_search_city),
                    tint = TextSecondaryLight,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onRequestGps,
                enabled = !isLocatingGps,
                modifier = Modifier.testTag("gps_location_button")
            ) {
                if (isLocatingGps) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = AccentCyanMist
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = stringResource(R.string.action_use_gps),
                        tint = TextPrimaryLight,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            IconButton(
                onClick = onOpenCities,
                modifier = Modifier.testTag("open_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.action_search_city),
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onRefresh,
                enabled = !isRefreshing,
                modifier = Modifier.testTag("refresh_weather_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.action_refresh),
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroWeatherSection(forecast: WeatherForecastData) {
    val current = forecast.current
    val today = forecast.daily.firstOrNull()
    val updatedTime = remember(current.time, forecast.timezoneAbbreviation) {
        val hhmm = current.time?.substringAfter("T")?.take(5)
        if (!hhmm.isNullOrBlank()) {
            "$hhmm ${forecast.timezoneAbbreviation.orEmpty()}".trim()
        } else {
            forecast.timezoneAbbreviation.orEmpty()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${current.temperature.roundToInt()}°",
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimaryLight,
                    modifier = Modifier.testTag("hero_temperature")
                )
                Text(
                    text = current.conditionLabel.ifBlank { "Cerah" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimaryLight
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.label_feels_like,
                            current.apparentTemperature.roundToInt()
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryLight
                    )
                    if (today != null) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(TextMutedLight)
                        )
                        Text(
                            text = "${today.tempMax.roundToInt()}° / ${today.tempMin.roundToInt()}°",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimaryLight
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(start = 12.dp)
            ) {
                WeatherGlyph(
                    icon = current.icon,
                    isDay = current.isDay,
                    modifier = Modifier.size(104.dp)
                )
                if (updatedTime.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GlassSurfaceWhite,
                        border = BorderStroke(1.dp, GlassBorderSubtle)
                    ) {
                        Text(
                            text = stringResource(R.string.label_updated, updatedTime),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryLight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveWeatherAlertBanner(
    alert: WeatherAlertItem,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = AccentAlertCoral.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, AccentAlertCoral.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weather_alert_banner")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = AccentAlertCoral.copy(alpha = 0.28f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = AccentSunGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimaryLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = alert.displayBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryLight,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ActiveQuakeStripBanner(
    magnitude: String,
    title: String,
    body: String,
    onClick: () -> Unit
) {
    val magVal = magnitude.replace(",", ".").toDoubleOrNull() ?: 0.0
    val accent = magnitudeAccentColor(magVal)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_quake_alert_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "MAG",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        text = magnitude,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimaryLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimaryLight,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (body.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryLight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastSection(hourly: List<HourlyForecastItem>) {
    var selectedIndex by remember(hourly) { mutableIntStateOf(0) }
    val selectedHour = hourly.getOrNull(selectedIndex) ?: hourly.first()

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hourly_forecast_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.section_hourly),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimaryLight
            )
            Text(
                text = "${selectedHour.hourLabel} · ${selectedHour.conditionLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = AccentCyanMist,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Smooth temperature trend curve across the next 12 hours
        HourlyTemperatureSparkline(
            hourly = hourly,
            selectedIndex = selectedIndex,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(hourly, key = { idx, item -> "${item.time}_$idx" }) { idx, item ->
                val isSelected = idx == selectedIndex
                Surface(
                    onClick = { selectedIndex = idx },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) GlassSurfaceElevated else Color.Transparent,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) AccentCyanMist.copy(alpha = 0.7f) else GlassBorderSubtle
                    ),
                    modifier = Modifier.testTag("hourly_pill_$idx")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .widthIn(min = 66.dp)
                            .padding(horizontal = 10.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = item.hourLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) TextPrimaryLight else TextSecondaryLight,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        WeatherGlyph(
                            icon = item.icon,
                            isDay = item.isDay,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${item.temperature.roundToInt()}°",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimaryLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.WaterDrop,
                                contentDescription = null,
                                tint = AccentRainBlue,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${item.precipitationProbability}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentCyanMist
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyTemperatureSparkline(
    hourly: List<HourlyForecastItem>,
    selectedIndex: Int,
    modifier: Modifier = Modifier
) {
    if (hourly.size < 2) return
    val minTemp = remember(hourly) { hourly.minOf { it.temperature } }
    val maxTemp = remember(hourly) { hourly.maxOf { it.temperature } }
    val span = (maxTemp - minTemp).coerceAtLeast(1.0)

    Canvas(modifier = modifier) {
        val padX = 12.dp.toPx()
        val padY = 8.dp.toPx()
        val usableW = size.width - padX * 2f
        val usableH = size.height - padY * 2f
        val stepX = usableW / (hourly.size - 1).coerceAtLeast(1)

        val points = hourly.mapIndexed { idx, item ->
            val normY = ((item.temperature - minTemp) / span).toFloat()
            Offset(
                x = padX + idx * stepX,
                y = padY + (1f - normY) * usableH
            )
        }

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(AccentCyanMist.copy(alpha = 0.25f), Color.Transparent)
            )
        )

        drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(
                colors = listOf(AccentSunGold, AccentCyanMist)
            ),
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        val highlightPoint = points.getOrNull(selectedIndex) ?: points.first()
        drawCircle(
            color = AccentSunGold.copy(alpha = 0.35f),
            radius = 8.dp.toPx(),
            center = highlightPoint
        )
        drawCircle(
            color = AccentSunGold,
            radius = 4.dp.toPx(),
            center = highlightPoint
        )
    }
}

@Composable
private fun DailyForecastSection(daily: List<DailyForecastItem>) {
    val weekMin = remember(daily) { daily.minOf { it.tempMin } }
    val weekMax = remember(daily) { daily.maxOf { it.tempMax } }
    val weekSpan = (weekMax - weekMin).coerceAtLeast(1.0)
    var expandedDate by remember(daily) { mutableStateOf<String?>(null) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_forecast_card")
    ) {
        Text(
            text = stringResource(R.string.section_daily),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimaryLight
        )
        Spacer(modifier = Modifier.height(12.dp))

        daily.forEachIndexed { idx, item ->
            val isExpanded = expandedDate == item.date
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        expandedDate = if (isExpanded) null else item.date
                    }
                    .padding(vertical = 10.dp, horizontal = 4.dp)
                    .testTag("daily_row_$idx")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(68.dp)) {
                        Text(
                            text = item.dayLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimaryLight,
                            fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = item.dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedLight,
                            maxLines = 1
                        )
                    }

                    WeatherGlyph(
                        icon = item.icon,
                        isDay = true,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.width(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WaterDrop,
                            contentDescription = null,
                            tint = AccentRainBlue,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${item.precipitationProbabilityMax}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentCyanMist
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "${item.tempMin.roundToInt()}°",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondaryLight,
                        modifier = Modifier.width(30.dp)
                    )

                    TemperatureRangeBar(
                        minFraction = ((item.tempMin - weekMin) / weekSpan).toFloat().coerceIn(0f, 1f),
                        maxFraction = ((item.tempMax - weekMin) / weekSpan).toFloat().coerceIn(0f, 1f),
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .padding(horizontal = 6.dp)
                    )

                    Text(
                        text = "${item.tempMax.roundToInt()}°",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimaryLight,
                        modifier = Modifier.width(30.dp)
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.conditionLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimaryLight
                        )
                        Text(
                            text = stringResource(
                                R.string.label_rain_chance,
                                item.precipitationProbabilityMax
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentCyanMist
                        )
                    }
                }
            }

            if (idx < daily.lastIndex) {
                HorizontalDivider(color = GlassBorderSubtle)
            }
        }
    }
}

@Composable
private fun TemperatureRangeBar(
    minFraction: Float,
    maxFraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val corner = size.height / 2f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.14f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
        )
        val startX = size.width * minFraction
        val endX = (size.width * maxFraction).coerceAtLeast(startX + size.height)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(AccentCyanMist, AccentSunGold, AccentWarmAmber),
                startX = 0f,
                endX = size.width
            ),
            topLeft = Offset(startX, 0f),
            size = androidx.compose.ui.geometry.Size(
                width = (endX - startX).coerceAtMost(size.width - startX),
                height = size.height
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
        )
    }
}

@Composable
private fun AtmosphericMetricsSection(
    current: CurrentWeather,
    isWideScreen: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("atmospheric_metrics_grid"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.section_details),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimaryLight,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        val humidityStatus = when {
            current.humidity >= 80 -> "Sangat lembap"
            current.humidity >= 55 -> "Lembap tropis"
            else -> "Udara cukup kering"
        }
        val pressureStatus = when {
            current.pressure < 1005 -> "Tekanan rendah"
            current.pressure > 1018 -> "Tekanan tinggi"
            else -> "Tekanan stabil"
        }
        val cloudStatus = when {
            current.cloudCover >= 75 -> "Langit tertutup awan"
            current.cloudCover >= 35 -> "Berawan sebagian"
            else -> "Langit relatif cerah"
        }
        val rainStatus = when {
            current.precipitation >= 5.0 -> "Hujan cukup deras"
            current.precipitation > 0.0 -> "Ada rintik hujan"
            else -> "Tidak ada curah hujan"
        }
        val apparentStatus = when {
            current.apparentTemperature >= 36 -> "Terasa sangat gerah"
            current.apparentTemperature >= 30 -> "Hangat khas tropis"
            current.apparentTemperature >= 23 -> "Nyaman & sejuk"
            else -> "Udara terasa dingin"
        }

        if (isWideScreen) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WindMetricCard(current = current, modifier = Modifier.weight(1f))
                ProgressMetricCard(
                    title = stringResource(R.string.metric_humidity),
                    value = "${current.humidity.roundToInt()}%",
                    subtitle = humidityStatus,
                    progress = (current.humidity / 100.0).toFloat().coerceIn(0f, 1f),
                    icon = Icons.Outlined.WaterDrop,
                    accent = AccentCyanMist,
                    modifier = Modifier.weight(1f)
                )
                SimpleMetricCard(
                    title = stringResource(R.string.metric_pressure),
                    value = "${current.pressure.roundToInt()} ${stringResource(R.string.unit_hpa)}",
                    subtitle = pressureStatus,
                    icon = Icons.Outlined.Compress,
                    accent = AccentSunGold,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProgressMetricCard(
                    title = stringResource(R.string.metric_cloud_cover),
                    value = "${current.cloudCover.roundToInt()}%",
                    subtitle = cloudStatus,
                    progress = (current.cloudCover / 100.0).toFloat().coerceIn(0f, 1f),
                    icon = Icons.Outlined.Cloud,
                    accent = TextPrimaryLight,
                    modifier = Modifier.weight(1f)
                )
                SimpleMetricCard(
                    title = stringResource(R.string.metric_precipitation),
                    value = "${"%.1f".format(current.precipitation)} ${stringResource(R.string.unit_mm)}",
                    subtitle = rainStatus,
                    icon = Icons.Outlined.Grain,
                    accent = AccentRainBlue,
                    modifier = Modifier.weight(1f)
                )
                SimpleMetricCard(
                    title = stringResource(R.string.metric_apparent),
                    value = "${current.apparentTemperature.roundToInt()}°C",
                    subtitle = apparentStatus,
                    icon = Icons.Outlined.DeviceThermostat,
                    accent = AccentWarmAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WindMetricCard(current = current, modifier = Modifier.weight(1f))
                ProgressMetricCard(
                    title = stringResource(R.string.metric_humidity),
                    value = "${current.humidity.roundToInt()}%",
                    subtitle = humidityStatus,
                    progress = (current.humidity / 100.0).toFloat().coerceIn(0f, 1f),
                    icon = Icons.Outlined.WaterDrop,
                    accent = AccentCyanMist,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SimpleMetricCard(
                    title = stringResource(R.string.metric_pressure),
                    value = "${current.pressure.roundToInt()} ${stringResource(R.string.unit_hpa)}",
                    subtitle = pressureStatus,
                    icon = Icons.Outlined.Compress,
                    accent = AccentSunGold,
                    modifier = Modifier.weight(1f)
                )
                ProgressMetricCard(
                    title = stringResource(R.string.metric_cloud_cover),
                    value = "${current.cloudCover.roundToInt()}%",
                    subtitle = cloudStatus,
                    progress = (current.cloudCover / 100.0).toFloat().coerceIn(0f, 1f),
                    icon = Icons.Outlined.Cloud,
                    accent = TextPrimaryLight,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SimpleMetricCard(
                    title = stringResource(R.string.metric_precipitation),
                    value = "${"%.1f".format(current.precipitation)} ${stringResource(R.string.unit_mm)}",
                    subtitle = rainStatus,
                    icon = Icons.Outlined.Grain,
                    accent = AccentRainBlue,
                    modifier = Modifier.weight(1f)
                )
                SimpleMetricCard(
                    title = stringResource(R.string.metric_apparent),
                    value = "${current.apparentTemperature.roundToInt()}°C",
                    subtitle = apparentStatus,
                    icon = Icons.Outlined.DeviceThermostat,
                    accent = AccentWarmAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WindMetricCard(
    current: CurrentWeather,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.height(142.dp),
        cornerRadius = 22.dp,
        contentPadding = 14.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Air,
                contentDescription = null,
                tint = AccentCyanMist,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.metric_wind),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondaryLight
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${current.windSpeed.roundToInt()}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimaryLight
                )
                Text(
                    text = "${stringResource(R.string.unit_kmh)} · ${current.windCompass.ifBlank { "-" }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            WindCompassDial(
                degrees = current.windDirection.toFloat(),
                modifier = Modifier.size(56.dp)
            )
        }
    }
}

@Composable
private fun ProgressMetricCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.height(142.dp),
        cornerRadius = 22.dp,
        contentPadding = 14.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondaryLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimaryLight
        )
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accent,
            trackColor = Color.White.copy(alpha = 0.16f)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondaryLight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SimpleMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.height(142.dp),
        cornerRadius = 22.dp,
        contentPadding = 14.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondaryLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimaryLight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondaryLight,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeatherLoadingCard() {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        contentPadding = 28.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = AccentCyanMist,
                strokeWidth = 3.dp,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.loading_weather),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimaryLight
            )
        }
    }
}

@Composable
private fun WeatherErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp),
        contentPadding = 24.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = AccentSunGold,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.error_load_title),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimaryLight
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryLight
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyanMist,
                    contentColor = SkyMidnight
                ),
                modifier = Modifier.testTag("retry_weather_button")
            ) {
                Text(
                    text = stringResource(R.string.action_retry),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
