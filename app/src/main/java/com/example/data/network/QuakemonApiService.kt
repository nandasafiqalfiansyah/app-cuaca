package com.example.data.network

import com.example.data.model.AlertsResponse
import com.example.data.model.CitiesResponse
import com.example.data.model.EarthquakeSummaryResponse
import com.example.data.model.WeatherForecastResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface QuakemonApiService {

    @GET("api/weather/forecast")
    suspend fun getForecast(
        @Query("city") city: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lon") lon: Double? = null,
        @Query("name") name: String? = null
    ): WeatherForecastResponse

    @GET("api/weather/cities")
    suspend fun getCities(
        @Query("q") query: String? = null
    ): CitiesResponse

    @GET("api/alerts")
    suspend fun getAlerts(
        @Query("city") city: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lon") lon: Double? = null
    ): AlertsResponse

    @GET("api/earthquakes/summary")
    suspend fun getEarthquakeSummary(): EarthquakeSummaryResponse
}
