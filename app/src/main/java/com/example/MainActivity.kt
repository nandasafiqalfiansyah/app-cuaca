package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.network.NetworkModule
import com.example.data.preferences.WeatherPreferences
import com.example.data.repository.WeatherRepository
import com.example.ui.UiLoadState
import com.example.ui.WeatherUiState
import com.example.ui.WeatherViewModel
import com.example.ui.WeatherViewModelFactory
import com.example.ui.components.AboutDataSourcesSheet
import com.example.ui.components.DynamicSkyBackground
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.CitiesScreen
import com.example.ui.screens.GempaScreen
import com.example.ui.screens.WeatherDashboardScreen
import com.example.ui.theme.AccentAlertCoral
import com.example.ui.theme.AccentCyanMist
import com.example.ui.theme.AwanCuacaTheme
import com.example.ui.theme.SkyMidnight
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.resolveSkyAtmosphere
import com.example.util.AlertNotificationHelper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

private enum class AwanTab(
    val routeId: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    WEATHER("weather", R.string.nav_weather, Icons.Rounded.WbSunny, Icons.Outlined.WbSunny),
    GEMPA("gempa", R.string.nav_quake, Icons.Rounded.Sensors, Icons.Outlined.Sensors),
    ALERTS(
        "alerts",
        R.string.nav_alerts,
        Icons.Rounded.NotificationsActive,
        Icons.Outlined.NotificationsActive
    ),
    CITIES("cities", R.string.nav_cities, Icons.Rounded.LocationCity, Icons.Outlined.LocationCity)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        AlertNotificationHelper.ensureChannel(applicationContext)

        val preferences = WeatherPreferences(applicationContext, NetworkModule.moshi)
        val repository = WeatherRepository(NetworkModule.apiService, preferences)
        val factory = WeatherViewModelFactory(repository)

        setContent {
            val viewModel: WeatherViewModel = viewModel(factory = factory)
            AwanCuacaApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun AwanCuacaApp(viewModel: WeatherViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var activeTab by rememberSaveable { mutableStateOf(AwanTab.WEATHER) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingManualSummaryNotif by remember { mutableStateOf(false) }
    var showSourcesSheet by rememberSaveable { mutableStateOf(false) }

    val forecastData = (uiState.forecastState as? UiLoadState.Success)?.data
    val atmosphere = remember(forecastData?.current?.icon, forecastData?.current?.isDay) {
        resolveSkyAtmosphere(
            icon = forecastData?.current?.icon,
            isDay = forecastData?.current?.isDay ?: true
        )
    }

    val hasActiveAlert = remember(uiState.forecastState, uiState.alertsState) {
        val fromForecast = (uiState.forecastState as? UiLoadState.Success)?.data?.alert != null
        val alertsData = (uiState.alertsState as? UiLoadState.Success)?.data
        fromForecast || alertsData?.weatherAlert != null || alertsData?.earthquakeAlert != null
    }

    val myLocationLabel = stringResource(R.string.label_my_location)
    val gpsDeniedMsg = stringResource(R.string.gps_permission_denied)
    val gpsUnavailableMsg = stringResource(R.string.gps_unavailable)
    val notifSentMsg = stringResource(R.string.alert_notif_sent)
    val notifDeniedMsg = stringResource(R.string.alert_notif_denied)

    val dispatchSummaryNotification: () -> Unit = remember(context, uiState, notifSentMsg, notifDeniedMsg) {
        {
            val alertsData = (uiState.alertsState as? UiLoadState.Success)?.data
            val weatherAlert = alertsData?.weatherAlert
            val quakeAlert = alertsData?.earthquakeAlert
            val posted = when {
                weatherAlert != null -> AlertNotificationHelper.postWeatherAlert(
                    context = context,
                    title = weatherAlert.displayTitle,
                    body = weatherAlert.displayBody
                )
                quakeAlert != null -> AlertNotificationHelper.postEarthquakeAlert(
                    context = context,
                    title = quakeAlert.title ?: "Gempa Terkini BMKG",
                    body = quakeAlert.body ?: "Pantau detail episentrum dan peta guncangan di AwanCuaca."
                )
                else -> AlertNotificationHelper.postWeatherAlert(
                    context = context,
                    title = "Status Aman · ${uiState.selectedCity.name}",
                    body = "Tidak ada peringatan cuaca ekstrem atau gempa signifikan aktif saat ini."
                )
            }
            viewModel.showMessage(if (posted) notifSentMsg else notifDeniedMsg)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setAlertsNotificationEnabled(true)
            if (pendingManualSummaryNotif) {
                pendingManualSummaryNotif = false
                dispatchSummaryNotification()
            }
        } else {
            pendingManualSummaryNotif = false
            viewModel.setAlertsNotificationEnabled(false)
            viewModel.showMessage(notifDeniedMsg)
        }
    }

    val handleToggleNotifications: (Boolean) -> Unit = { wantEnabled ->
        if (!wantEnabled) {
            viewModel.setAlertsNotificationEnabled(false)
        } else if (AlertNotificationHelper.hasNotificationPermission(context)) {
            viewModel.setAlertsNotificationEnabled(true)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setAlertsNotificationEnabled(true)
        }
    }

    val handleSendSummaryNotification: () -> Unit = {
        if (AlertNotificationHelper.hasNotificationPermission(context)) {
            dispatchSummaryNotification()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingManualSummaryNotif = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            dispatchSummaryNotification()
        }
    }

    // Automatically post high-priority notification when a new unseen alert arrives
    LaunchedEffect(uiState.pendingNotification) {
        val pending = uiState.pendingNotification ?: return@LaunchedEffect
        if (AlertNotificationHelper.hasNotificationPermission(context)) {
            val posted = if (pending.isEarthquake) {
                AlertNotificationHelper.postEarthquakeAlert(context, pending.title, pending.body)
            } else {
                AlertNotificationHelper.postWeatherAlert(context, pending.title, pending.body)
            }
            viewModel.consumePendingNotification(markPersisted = posted)
        } else {
            viewModel.consumePendingNotification(markPersisted = false)
        }
    }

    val fetchCurrentLocation: () -> Unit = remember(context, viewModel, myLocationLabel, gpsUnavailableMsg) {
        {
            viewModel.setLocatingGps(true)
            fetchCoarseLocation(
                context = context,
                onSuccess = { lat, lon ->
                    viewModel.selectGpsLocation(lat, lon, myLocationLabel)
                    activeTab = AwanTab.WEATHER
                },
                onUnavailable = {
                    viewModel.setLocatingGps(false)
                    viewModel.showMessage(gpsUnavailableMsg)
                }
            )
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchCurrentLocation()
        } else {
            viewModel.setLocatingGps(false)
            viewModel.showMessage(gpsDeniedMsg)
        }
    }

    val requestGpsWeather: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            fetchCurrentLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    BackHandler(enabled = activeTab != AwanTab.WEATHER) {
        activeTab = AwanTab.WEATHER
    }

    AwanCuacaTheme(atmosphere = atmosphere) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 600.dp

            Box(modifier = Modifier.fillMaxSize()) {
                DynamicSkyBackground(atmosphere = atmosphere)

                if (isWideScreen) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = SkyMidnight.copy(alpha = 0.58f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            AwanTab.entries.forEach { tab ->
                                val selected = tab == activeTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        TabIcon(
                                            tab = tab,
                                            selected = selected,
                                            showBadge = tab == AwanTab.ALERTS && hasActiveAlert
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = SkyMidnight,
                                        selectedTextColor = TextPrimaryLight,
                                        indicatorColor = AccentCyanMist,
                                        unselectedIconColor = TextMutedLight,
                                        unselectedTextColor = TextMutedLight
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.routeId}")
                                )
                            }
                        }

                        Scaffold(
                            containerColor = Color.Transparent,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            contentWindowInsets = WindowInsets.statusBars
                        ) { innerPadding ->
                            ActiveTabContent(
                                activeTab = activeTab,
                                uiState = uiState,
                                isWideScreen = true,
                                contentPadding = innerPadding,
                                viewModel = viewModel,
                                onNavigateTab = { activeTab = it },
                                onRequestGps = requestGpsWeather,
                                onToggleNotifications = handleToggleNotifications,
                                onSendSummaryNotification = handleSendSummaryNotification,
                                onOpenSources = { showSourcesSheet = true }
                            )
                        }
                    }
                } else {
                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                containerColor = SkyMidnight.copy(alpha = 0.76f),
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                AwanTab.entries.forEach { tab ->
                                    val selected = tab == activeTab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            TabIcon(
                                                tab = tab,
                                                selected = selected,
                                                showBadge = tab == AwanTab.ALERTS && hasActiveAlert
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SkyMidnight,
                                            selectedTextColor = TextPrimaryLight,
                                            indicatorColor = AccentCyanMist,
                                            unselectedIconColor = TextMutedLight,
                                            unselectedTextColor = TextMutedLight
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.routeId}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        ActiveTabContent(
                            activeTab = activeTab,
                            uiState = uiState,
                            isWideScreen = false,
                            contentPadding = innerPadding,
                            viewModel = viewModel,
                            onNavigateTab = { activeTab = it },
                            onRequestGps = requestGpsWeather,
                            onToggleNotifications = handleToggleNotifications,
                            onSendSummaryNotification = handleSendSummaryNotification,
                            onOpenSources = { showSourcesSheet = true }
                        )
                    }
                }

                if (showSourcesSheet) {
                    AboutDataSourcesSheet(onDismiss = { showSourcesSheet = false })
                }
            }
        }
    }
}

@Composable
private fun TabIcon(
    tab: AwanTab,
    selected: Boolean,
    showBadge: Boolean
) {
    BadgedBox(
        badge = {
            if (showBadge) {
                Badge(containerColor = AccentAlertCoral)
            }
        }
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = stringResource(tab.labelRes)
        )
    }
}

@Composable
private fun ActiveTabContent(
    activeTab: AwanTab,
    uiState: WeatherUiState,
    isWideScreen: Boolean,
    contentPadding: PaddingValues,
    viewModel: WeatherViewModel,
    onNavigateTab: (AwanTab) -> Unit,
    onRequestGps: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSendSummaryNotification: () -> Unit,
    onOpenSources: () -> Unit
) {
    when (activeTab) {
        AwanTab.WEATHER -> WeatherDashboardScreen(
            uiState = uiState,
            isWideScreen = isWideScreen,
            contentPadding = contentPadding,
            onRefresh = { viewModel.refresh() },
            onOpenCities = { onNavigateTab(AwanTab.CITIES) },
            onRequestGps = onRequestGps,
            onOpenAlerts = { onNavigateTab(AwanTab.ALERTS) },
            onOpenGempa = { onNavigateTab(AwanTab.GEMPA) },
            onOpenSources = onOpenSources
        )

        AwanTab.GEMPA -> GempaScreen(
            uiState = uiState,
            contentPadding = contentPadding,
            onRefresh = { viewModel.refreshEarthquakes() },
            onOpenSources = onOpenSources
        )

        AwanTab.ALERTS -> AlertsScreen(
            uiState = uiState,
            contentPadding = contentPadding,
            onRefresh = { viewModel.refresh() },
            onToggleNotifications = onToggleNotifications,
            onSendSummaryNotification = onSendSummaryNotification,
            onOpenGempaTab = { onNavigateTab(AwanTab.GEMPA) },
            onOpenSources = onOpenSources
        )

        AwanTab.CITIES -> CitiesScreen(
            uiState = uiState,
            contentPadding = contentPadding,
            onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
            onSelectCity = { city ->
                viewModel.selectCity(city)
                onNavigateTab(AwanTab.WEATHER)
            },
            onToggleSaveCity = { viewModel.toggleSavedCity(it) },
            onRequestGps = onRequestGps
        )
    }
}

@SuppressLint("MissingPermission")
private fun fetchCoarseLocation(
    context: Context,
    onSuccess: (Double, Double) -> Unit,
    onUnavailable: () -> Unit
) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    val cancellationToken = CancellationTokenSource()
    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellationToken.token)
        .addOnSuccessListener { location ->
            if (location != null) {
                onSuccess(location.latitude, location.longitude)
            } else {
                client.lastLocation
                    .addOnSuccessListener { last ->
                        if (last != null) {
                            onSuccess(last.latitude, last.longitude)
                        } else {
                            onUnavailable()
                        }
                    }
                    .addOnFailureListener { onUnavailable() }
            }
        }
        .addOnFailureListener {
            client.lastLocation
                .addOnSuccessListener { last ->
                    if (last != null) {
                        onSuccess(last.latitude, last.longitude)
                    } else {
                        onUnavailable()
                    }
                }
                .addOnFailureListener { onUnavailable() }
        }
}
