package com.example.data.repository

import com.example.data.model.AlertsData
import com.example.data.model.CityItem
import com.example.data.model.EarthquakeSummaryData
import com.example.data.model.SavedCity
import com.example.data.model.WeatherForecastData
import com.example.data.network.QuakemonApiService
import com.example.data.preferences.WeatherPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class WeatherRepository(
    private val apiService: QuakemonApiService,
    private val preferences: WeatherPreferences
) {
    val selectedCityFlow: Flow<SavedCity> = preferences.selectedCityFlow
    val savedCitiesFlow: Flow<List<SavedCity>> = preferences.savedCitiesFlow
    val alertsNotificationEnabledFlow: Flow<Boolean> = preferences.alertsNotificationEnabledFlow
    val lastNotifiedAlertKeyFlow: Flow<String> = preferences.lastNotifiedAlertKeyFlow

    suspend fun selectCity(city: SavedCity) {
        preferences.setSelectedCity(city)
    }

    suspend fun toggleSavedCity(city: SavedCity) {
        preferences.toggleSavedCity(city)
    }

    suspend fun setAlertsNotificationEnabled(enabled: Boolean) {
        preferences.setAlertsNotificationEnabled(enabled)
    }

    suspend fun setLastNotifiedAlertKey(key: String) {
        preferences.setLastNotifiedAlertKey(key)
    }

    suspend fun fetchForecast(city: SavedCity): Result<WeatherForecastData> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = if (city.isPreset && !city.slug.isNullOrBlank()) {
                    apiService.getForecast(city = city.slug)
                } else {
                    apiService.getForecast(
                        lat = city.latitude,
                        lon = city.longitude,
                        name = city.name
                    )
                }
                if (response.ok && response.data != null) {
                    response.data
                } else {
                    error("Data prakiraan cuaca tidak tersedia dari server.")
                }
            }
        }

    suspend fun fetchPresetCities(): Result<List<CityItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = apiService.getCities(query = null)
                if (response.ok && response.data != null) {
                    response.data.cities
                } else {
                    error("Daftar kota utama tidak tersedia.")
                }
            }
        }

    suspend fun searchCities(query: String): Result<List<CityItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = query.trim()
                if (trimmed.length < 2) return@runCatching emptyList()
                val response = apiService.getCities(query = trimmed)
                if (response.ok && response.data != null) {
                    response.data.cities
                } else {
                    emptyList()
                }
            }
        }

    suspend fun fetchAlerts(city: SavedCity): Result<AlertsData> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = if (city.isPreset && !city.slug.isNullOrBlank()) {
                    apiService.getAlerts(city = city.slug)
                } else {
                    apiService.getAlerts(
                        lat = city.latitude,
                        lon = city.longitude
                    )
                }
                if (response.ok && response.data != null) {
                    response.data
                } else {
                    error("Evaluasi peringatan dini tidak tersedia.")
                }
            }
        }

    suspend fun fetchEarthquakeSummary(): Result<EarthquakeSummaryData> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = apiService.getEarthquakeSummary()
                if (response.ok && response.data != null) {
                    response.data
                } else {
                    error("Data gempa BMKG tidak tersedia saat ini.")
                }
            }
        }
}
