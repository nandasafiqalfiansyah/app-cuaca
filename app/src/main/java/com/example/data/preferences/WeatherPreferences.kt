package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SavedCity
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.weatherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "awancuaca_preferences"
)

class WeatherPreferences(
    private val context: Context,
    moshi: Moshi
) {
    private val selectedCityAdapter = moshi.adapter(SavedCity::class.java)
    private val savedCityListType = Types.newParameterizedType(List::class.java, SavedCity::class.java)
    private val savedCityListAdapter = moshi.adapter<List<SavedCity>>(savedCityListType)

    private object Keys {
        val SELECTED_CITY = stringPreferencesKey("selected_city_json")
        val SAVED_CITIES = stringPreferencesKey("saved_cities_json")
        val ALERTS_NOTIF_ENABLED = booleanPreferencesKey("alerts_notif_enabled")
        val LAST_NOTIFIED_ALERT_KEY = stringPreferencesKey("last_notified_alert_key")
    }

    val selectedCityFlow: Flow<SavedCity> = context.weatherDataStore.data.map { prefs ->
        val raw = prefs[Keys.SELECTED_CITY]
        if (raw.isNullOrBlank()) {
            SavedCity.DEFAULT_JAKARTA
        } else {
            runCatching { selectedCityAdapter.fromJson(raw) }.getOrNull()
                ?: SavedCity.DEFAULT_JAKARTA
        }
    }

    val savedCitiesFlow: Flow<List<SavedCity>> = context.weatherDataStore.data.map { prefs ->
        val raw = prefs[Keys.SAVED_CITIES]
        if (raw.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching { savedCityListAdapter.fromJson(raw) }.getOrNull().orEmpty()
        }
    }

    val alertsNotificationEnabledFlow: Flow<Boolean> = context.weatherDataStore.data.map { prefs ->
        prefs[Keys.ALERTS_NOTIF_ENABLED] ?: false
    }

    val lastNotifiedAlertKeyFlow: Flow<String> = context.weatherDataStore.data.map { prefs ->
        prefs[Keys.LAST_NOTIFIED_ALERT_KEY].orEmpty()
    }

    suspend fun setSelectedCity(city: SavedCity) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CITY] = selectedCityAdapter.toJson(city)
        }
    }

    suspend fun toggleSavedCity(city: SavedCity) {
        context.weatherDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_CITIES]
                ?.let { raw -> runCatching { savedCityListAdapter.fromJson(raw) }.getOrNull() }
                .orEmpty()
                .toMutableList()

            val existingIdx = current.indexOfFirst { it.id == city.id }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
            } else {
                current.add(0, city.copy(isGps = false))
            }
            prefs[Keys.SAVED_CITIES] = savedCityListAdapter.toJson(current)
        }
    }

    suspend fun setAlertsNotificationEnabled(enabled: Boolean) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.ALERTS_NOTIF_ENABLED] = enabled
        }
    }

    suspend fun setLastNotifiedAlertKey(key: String) {
        context.weatherDataStore.edit { prefs ->
            prefs[Keys.LAST_NOTIFIED_ALERT_KEY] = key
        }
    }
}
