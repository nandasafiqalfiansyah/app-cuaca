package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WeatherForecastResponse(
    val ok: Boolean = false,
    val source: String? = null,
    val fetchedAt: String? = null,
    val data: WeatherForecastData? = null
)

@JsonClass(generateAdapter = true)
data class WeatherForecastData(
    val location: WeatherLocation,
    val timezoneAbbreviation: String? = "WIB",
    val current: CurrentWeather,
    val hourly: List<HourlyForecastItem> = emptyList(),
    val daily: List<DailyForecastItem> = emptyList(),
    val alert: WeatherAlertItem? = null,
    val fetchedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class WeatherLocation(
    val slug: String? = null,
    val name: String,
    val admin1: String? = null,
    val country: String? = null,
    val latitude: Double,
    val longitude: Double
)

@JsonClass(generateAdapter = true)
data class CurrentWeather(
    val time: String? = null,
    val temperature: Double,
    val apparentTemperature: Double,
    val humidity: Double,
    val precipitation: Double = 0.0,
    val weatherCode: Int = 0,
    val cloudCover: Double = 0.0,
    val pressure: Double = 1013.0,
    val windSpeed: Double = 0.0,
    val windDirection: Double = 0.0,
    val isDay: Boolean = true,
    val conditionLabel: String = "",
    val icon: String = "partly-cloudy",
    val windCompass: String = ""
)

@JsonClass(generateAdapter = true)
data class HourlyForecastItem(
    val time: String,
    val hourLabel: String,
    val temperature: Double,
    val precipitationProbability: Int = 0,
    val weatherCode: Int = 0,
    val isDay: Boolean = true,
    val conditionLabel: String = "",
    val icon: String = "partly-cloudy"
)

@JsonClass(generateAdapter = true)
data class DailyForecastItem(
    val date: String,
    val dayLabel: String,
    val dateLabel: String,
    val weatherCode: Int = 0,
    val tempMax: Double,
    val tempMin: Double,
    val precipitationProbabilityMax: Int = 0,
    val conditionLabel: String = "",
    val icon: String = "partly-cloudy"
)

@JsonClass(generateAdapter = true)
data class WeatherAlertItem(
    val type: String? = null,
    val severity: String? = null,
    val level: String? = null,
    val title: String? = null,
    val body: String? = null,
    val message: String? = null,
    val description: String? = null,
    val hourLabel: String? = null,
    val dateTime: String? = null
) {
    val displayTitle: String
        get() = title?.takeIf { it.isNotBlank() } ?: "Peringatan Cuaca Ekstrem"

    val displayBody: String
        get() = listOfNotNull(body, message, description)
            .firstOrNull { it.isNotBlank() }
            ?: "Terdeteksi potensi cuaca ekstrem di wilayah ini. Harap berhati-hati saat beraktivitas di luar ruangan."
}

@JsonClass(generateAdapter = true)
data class CitiesResponse(
    val ok: Boolean = false,
    val source: String? = null,
    val fetchedAt: String? = null,
    val data: CitiesData? = null
)

@JsonClass(generateAdapter = true)
data class CitiesData(
    val mode: String? = null,
    val count: Int = 0,
    val cities: List<CityItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CityItem(
    val slug: String? = null,
    val name: String,
    val admin1: String? = null,
    val country: String? = null,
    val latitude: Double,
    val longitude: Double
) {
    val stableId: String
        get() = slug?.takeIf { it.isNotBlank() }
            ?: "${name.lowercase()}_${"%.3f".format(latitude)}_${"%.3f".format(longitude)}"

    val subtitle: String
        get() = listOfNotNull(
            admin1?.takeIf { it.isNotBlank() && !it.equals(name, ignoreCase = true) },
            country?.takeIf { it.isNotBlank() }
        ).joinToString(", ")

    fun toSavedCity(isPreset: Boolean = false): SavedCity = SavedCity(
        id = stableId,
        slug = slug,
        name = name,
        admin1 = admin1,
        country = country,
        latitude = latitude,
        longitude = longitude,
        isPreset = isPreset,
        isGps = false
    )
}

@JsonClass(generateAdapter = true)
data class AlertsResponse(
    val ok: Boolean = false,
    val source: String? = null,
    val fetchedAt: String? = null,
    val data: AlertsData? = null
)

@JsonClass(generateAdapter = true)
data class AlertsData(
    val weatherLocation: WeatherLocation? = null,
    val earthquakeAlert: EarthquakeAlertItem? = null,
    val weatherAlert: WeatherAlertItem? = null
)

@JsonClass(generateAdapter = true)
data class EarthquakeAlertItem(
    val type: String? = null,
    val magnitude: String? = null,
    val title: String? = null,
    val body: String? = null,
    val dateTime: String? = null
)

@JsonClass(generateAdapter = true)
data class SavedCity(
    val id: String,
    val slug: String? = null,
    val name: String,
    val admin1: String? = null,
    val country: String? = "Indonesia",
    val latitude: Double,
    val longitude: Double,
    val isPreset: Boolean = false,
    val isGps: Boolean = false
) {
    val regionLabel: String
        get() = listOfNotNull(
            admin1?.takeIf { it.isNotBlank() && !it.equals(name, ignoreCase = true) },
            country?.takeIf { it.isNotBlank() }
        ).joinToString(", ")

    companion object {
        val DEFAULT_JAKARTA = SavedCity(
            id = "jakarta",
            slug = "jakarta",
            name = "Jakarta",
            admin1 = "DKI Jakarta",
            country = "Indonesia",
            latitude = -6.2088,
            longitude = 106.8456,
            isPreset = true,
            isGps = false
        )
    }
}
