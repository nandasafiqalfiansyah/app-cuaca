package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AlertsData
import com.example.data.model.EarthquakeAlertItem
import com.example.data.model.WeatherAlertItem
import com.example.ui.UiLoadState
import com.example.ui.WeatherUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.AccentAlertCoral
import com.example.ui.theme.AccentCyanMist
import com.example.ui.theme.AccentSafeMint
import com.example.ui.theme.AccentSunGold
import com.example.ui.theme.AccentWarmAmber
import com.example.ui.theme.GlassBorderSubtle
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

                        item(key = "weather_alert_section") {
                            WeatherAlertEvaluationCard(
                                cityName = cityLabel,
                                weatherAlert = data.weatherAlert
                            )
                        }

                        item(key = "earthquake_alert_section") {
                            EarthquakeAlertCard(earthquakeAlert = data.earthquakeAlert)
                        }

                        item(key = "alerts_footer") {
                            Text(
                                text = stringResource(R.string.alert_source_footer),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedLight,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                            )
                        }
                    }
                }
            }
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
private fun EarthquakeAlertCard(earthquakeAlert: EarthquakeAlertItem?) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.alert_quake_section),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimaryLight,
            modifier = Modifier.padding(start = 4.dp)
        )

        if (earthquakeAlert != null) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("earthquake_alert_card"),
                containerColor = GlassSurfaceWhite,
                borderColor = AccentWarmAmber.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AccentWarmAmber.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, AccentWarmAmber.copy(alpha = 0.65f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "MAG",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentSunGold
                            )
                            Text(
                                text = earthquakeAlert.magnitude ?: "-",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimaryLight
                            )
                        }
                    }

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
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentCyanMist
                            )
                        }
                    }
                }

                if (!earthquakeAlert.body.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = earthquakeAlert.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryLight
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
