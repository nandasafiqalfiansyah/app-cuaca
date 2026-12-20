package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AlertsData
import com.example.data.model.EarthquakeAlertItem
import com.example.data.model.WeatherAlertItem
import com.example.ui.UiLoadState
import com.example.ui.WeatherUiState
import com.example.ui.components.BmkgSourceBadge
import com.example.ui.components.DataSourceAttributionCard
import com.example.ui.components.GlassCard
import com.example.ui.theme.AccentAlertCoral
import com.example.ui.theme.AccentCyanMist
import com.example.ui.theme.AccentSafeMint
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    uiState: WeatherUiState,
    contentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSendSummaryNotification: () -> Unit,
    onOpenGempaTab: () -> Unit,
    onOpenSources: () -> Unit,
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
                    .testTag("alerts_list"),
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + 12.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "alerts_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.alerts_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimaryLight
                            )
                            Text(
                                text = stringResource(R.string.alerts_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            BmkgSourceBadge(onClick = onOpenSources)
                        }
                        IconButton(
                            onClick = onRefresh,
                            enabled = !uiState.isRefreshing,
                            modifier = Modifier.testTag("refresh_alerts_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = TextPrimaryLight
                            )
                        }
                    }
                }

                item(key = "notification_control") {
                    AlertNotificationControlCard(
                        enabled = uiState.alertsNotificationEnabled,
                        onToggle = onToggleNotifications,
                        onSendSummaryNow = onSendSummaryNotification
                    )
                }

                when (val alertsState = uiState.alertsState) {
                    is UiLoadState.Loading -> {
                        item(key = "alerts_loading") {
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 28.dp) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = AccentCyanMist,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Mengevaluasi peringatan dini…",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextSecondaryLight
                                    )
                                }
                            }
                        }
                    }

                    is UiLoadState.Error -> {
                        item(key = "alerts_error") {
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 24.dp) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = AccentSunGold,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = alertsState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryLight
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = onRefresh,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AccentCyanMist,
                                            contentColor = SkyMidnight
                                        ),
                                        modifier = Modifier.testTag("retry_alerts_button")
                                    ) {
                                        Text(stringResource(R.string.action_retry))
                                    }
                                }
                            }
                        }
                    }

                    is UiLoadState.Success -> {
                        val data: AlertsData = alertsState.data
                        val cityLabel = data.weatherLocation?.name ?: uiState.selectedCity.name
                        val latestQuake = (uiState.earthquakeState as? UiLoadState.Success)?.data?.latest
                        val latestDistanceKm = latestQuake?.distanceKmFrom(
                            uiState.selectedCity.latitude,
                            uiState.selectedCity.longitude
                        )

                        item(key = "status_radar_strip") {
                            AlertStatusRadarBanner(
                                hasWeatherAlert = data.weatherAlert != null,
                                hasQuakeAlert = data.earthquakeAlert != null,
                                quakeMagnitude = data.earthquakeAlert?.magnitude?.toDoubleOrNull() ?: 0.0,
                                tsunamiWarning = latestQuake?.tsunamiWarning == true,
                                cityName = cityLabel
                            )
                        }

                        item(key = "weather_alert_section") {
                            WeatherAlertEvaluationCard(
                                cityName = cityLabel,
                                weatherAlert = data.weatherAlert
                            )
                        }

                        item(key = "earthquake_alert_section") {
                            EarthquakeAlertCard(
                                earthquakeAlert = data.earthquakeAlert,
                                distanceKm = latestDistanceKm,
                                cityName = cityLabel,
                                onOpenGempaTab = onOpenGempaTab
                            )
                        }

                        item(key = "safety_guide_section") {
                            QuickSafetyChecklistCard()
                        }

                        item(key = "alerts_footer") {
                            DataSourceAttributionCard(
                                onOpenDetails = onOpenSources,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertStatusRadarBanner(
    hasWeatherAlert: Boolean,
    hasQuakeAlert: Boolean,
    quakeMagnitude: Double,
    tsunamiWarning: Boolean,
    cityName: String
) {
    val (statusLabel, statusDesc, accentColor) = when {
        tsunamiWarning || (hasWeatherAlert && quakeMagnitude >= 5.5) -> Triple(
            "STATUS SIAGA",
            "Terdapat peringatan aktif penting untuk $cityName & wilayah BMKG.",
            AccentAlertCoral
        )
        hasWeatherAlert || hasQuakeAlert -> Triple(
            "STATUS WASPADA",
            if (hasWeatherAlert && hasQuakeAlert) {
                "Terdeteksi peringatan cuaca ekstrem di $cityName dan aktivitas gempa terbaru."
            } else if (hasWeatherAlert) {
                "Terdeteksi potensi cuaca ekstrem di wilayah $cityName."
            } else {
                "Cuaca $cityName aman, namun terdapat peringatan gempa BMKG terkini."
            },
            AccentWarmAmber
        )
        else -> Triple(
            "STATUS AMAN",
            "Tidak ada peringatan cuaca ekstrem maupun gempa signifikan aktif saat ini.",
            AccentSafeMint
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = accentColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alert_status_radar_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.28f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = statusDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimaryLight
                )
            }
        }
    }
}

@Composable
private fun AlertNotificationControlCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onSendSummaryNow: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alert_notification_control_card"),
        containerColor = GlassSurfaceElevated,
        borderColor = if (enabled) AccentCyanMist.copy(alpha = 0.65f) else GlassBorderLight,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = AccentCyanMist.copy(alpha = 0.2f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = AccentCyanMist,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.alert_notif_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimaryLight
                )
                Text(
                    text = stringResource(R.string.alert_notif_desc),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryLight
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = SkyMidnight,
                    checkedTrackColor = AccentCyanMist,
                    uncheckedThumbColor = TextSecondaryLight,
                    uncheckedTrackColor = GlassSurfaceWhite
                ),
                modifier = Modifier.testTag("alert_notifications_switch")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onSendSummaryNow,
            border = BorderStroke(1.dp, AccentCyanMist.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimaryLight),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("send_alert_summary_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Send,
                contentDescription = null,
                tint = AccentCyanMist,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.alert_notif_test_action),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun WeatherAlertEvaluationCard(
    cityName: String,
    weatherAlert: WeatherAlertItem?
) {
    if (weatherAlert != null) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = AccentAlertCoral.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, AccentAlertCoral.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("active_weather_alert_card")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = AccentAlertCoral.copy(alpha = 0.3f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Thunderstorm,
                                contentDescription = null,
                                tint = AccentSunGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.alert_weather_active),
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentSunGold
                        )
                        Text(
                            text = weatherAlert.displayTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimaryLight
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = weatherAlert.displayBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondaryLight
                )
            }
        }
    } else {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("safe_weather_alert_card"),
            containerColor = AccentSafeMint.copy(alpha = 0.14f),
            borderColor = AccentSafeMint.copy(alpha = 0.45f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = AccentSafeMint.copy(alpha = 0.24f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = AccentSafeMint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentSafeMint
                    )
                    Text(
                        text = stringResource(R.string.alert_weather_safe_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimaryLight
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.alert_weather_safe_body, cityName),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryLight
            )
        }
    }
}

@Composable
private fun EarthquakeAlertCard(
    earthquakeAlert: EarthquakeAlertItem?,
    distanceKm: Int?,
    cityName: String,
    onOpenGempaTab: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.alert_quake_section),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimaryLight,
            modifier = Modifier.padding(start = 4.dp)
        )

        if (earthquakeAlert != null) {
            val magVal = earthquakeAlert.magnitude?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
            val accent = magnitudeAccentColor(magVal)

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("earthquake_alert_card"),
                containerColor = accent.copy(alpha = 0.14f),
                borderColor = accent.copy(alpha = 0.62f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PulsingMagnitudeBadge(
                        magnitudeText = earthquakeAlert.magnitude ?: "-",
                        accentColor = accent,
                        modifier = Modifier.size(78.dp)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = earthquakeAlert.title ?: "Gempa Terkini BMKG",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimaryLight
                        )
                        val formattedTime = earthquakeAlert.dateTime
                            ?.replace("T", " · ")
                            ?.substringBefore("+")
                            ?.substringBefore("Z")
                            .orEmpty()
                        if (formattedTime.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "$formattedTime UTC",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentCyanMist
                            )
                        }
                        if (distanceKm != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.quake_distance_from, distanceKm, cityName),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryLight
                            )
                        }
                    }
                }

                if (!earthquakeAlert.body.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = earthquakeAlert.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimaryLight
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onOpenGempaTab,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = SkyMidnight
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_gempa_from_alerts_button")
                ) {
                    Text(
                        text = stringResource(R.string.alert_open_quake_tab),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GlassBorderSubtle
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = AccentCyanMist,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.alert_quake_safe_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimaryLight
                        )
                        Text(
                            text = stringResource(R.string.alert_quake_safe_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryLight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSafetyChecklistCard() {
    var expanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quick_safety_guide_card"),
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = AccentSunGold,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.alert_safety_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimaryLight
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = TextSecondaryLight
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = GlassBorderSubtle)
                SafetyTipItem(
                    title = "Saat Terjadi Gempa Bumi",
                    body = "Lindungi kepala (Drop, Cover, Hold On), jauhi jendela kaca & lemari tinggi. Setelah guncangan reda, keluar menuju area terbuka dan pantau informasi resmi BMKG."
                )
                SafetyTipItem(
                    title = "Potensi Tsunami di Pesisir",
                    body = "Jika guncangan terasa kuat/lama di daerah pantai atau muncul peringatan tsunami, segera evakuasi ke tempat yang lebih tinggi tanpa menunggu air surut."
                )
                SafetyTipItem(
                    title = "Saat Badai Petir & Hujan Lebat",
                    body = "Hindari berteduh di bawah pohon besar, papan reklame, atau tiang listrik. Waspadai genangan cepat dan kurangi kecepatan berkendara."
                )
            }
        }
    }
}

@Composable
private fun SafetyTipItem(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = AccentCyanMist,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryLight
        )
    }
}
