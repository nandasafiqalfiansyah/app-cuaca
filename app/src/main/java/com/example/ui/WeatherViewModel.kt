package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AlertsData
import com.example.data.model.CityItem
import com.example.data.model.SavedCity
import com.example.data.model.WeatherForecastData
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiLoadState<out T> {
    data object Loading : UiLoadState<Nothing>
    data class Success<T>(val data: T) : UiLoadState<T>
    data class Error(val message: String) : UiLoadState<Nothing>
}

data class WeatherUiState(
    val selectedCity: SavedCity = SavedCity.DEFAULT_JAKARTA,
    val savedCities: List<SavedCity> = emptyList(),
    val presetCities: List<CityItem> = emptyList(),
    val forecastState: UiLoadState<WeatherForecastData> = UiLoadState.Loading,
    val alertsState: UiLoadState<AlertsData> = UiLoadState.Loading,
    val searchQuery: String = "",
    val searchResults: List<CityItem> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: String? = null,
    val isRefreshing: Boolean = false,
    val isLocatingGps: Boolean = false,
    val snackbarMessage: String? = null
)

class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var fetchJob: Job? = null

    init {
        observeSavedCities()
        initializeData()
    }

    private fun observeSavedCities() {
        viewModelScope.launch {
            repository.savedCitiesFlow.collect { saved ->
                _uiState.update { it.copy(savedCities = saved) }
            }
        }
    }

    private fun initializeData() {
        viewModelScope.launch {
            val initialCity = repository.selectedCityFlow.first()
            _uiState.update { it.copy(selectedCity = initialCity) }
            loadWeatherAndAlerts(initialCity, isRefresh = false)
            loadPresetCities()
        }
    }

    private fun loadPresetCities() {
        viewModelScope.launch {
            repository.fetchPresetCities().onSuccess { cities ->
                _uiState.update { it.copy(presetCities = cities) }
            }
        }
    }

    fun refresh() {
        val currentCity = _uiState.value.selectedCity
        loadWeatherAndAlerts(currentCity, isRefresh = true)
        if (_uiState.value.presetCities.isEmpty()) {
            loadPresetCities()
        }
    }

    fun selectCity(city: SavedCity) {
        viewModelScope.launch {
            repository.selectCity(city)
            _uiState.update {
                it.copy(
                    selectedCity = city,
                    searchQuery = "",
                    searchResults = emptyList(),
                    searchError = null
                )
            }
            loadWeatherAndAlerts(city, isRefresh = false)
        }
    }

    fun selectGpsLocation(latitude: Double, longitude: Double, label: String) {
        val gpsCity = SavedCity(
            id = "gps_${"%.3f".format(latitude)}_${"%.3f".format(longitude)}",
            slug = null,
            name = label,
            admin1 = "Koordinat GPS",
            country = "Indonesia",
            latitude = latitude,
            longitude = longitude,
            isPreset = false,
            isGps = true
        )
        _uiState.update { it.copy(isLocatingGps = false) }
        selectCity(gpsCity)
    }

    fun setLocatingGps(active: Boolean) {
        _uiState.update { it.copy(isLocatingGps = active) }
    }

    fun toggleSavedCity(city: SavedCity) {
        viewModelScope.launch {
            repository.toggleSavedCity(city)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchError = null) }
        searchJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update {
                it.copy(
                    searchResults = emptyList(),
                    isSearching = false,
                    searchError = null
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, searchError = null) }
            delay(350L)
            val result = repository.searchCities(trimmed)
            result.fold(
                onSuccess = { items ->
                    _uiState.update {
                        it.copy(
                            searchResults = items,
                            isSearching = false,
                            searchError = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            searchResults = emptyList(),
                            isSearching = false,
                            searchError = error.localizedMessage ?: "Gagal mencari kota."
                        )
                    }
                }
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun loadWeatherAndAlerts(city: SavedCity, isRefresh: Boolean) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isRefreshing = isRefresh,
                    forecastState = if (isRefresh && state.forecastState is UiLoadState.Success) {
                        state.forecastState
                    } else {
                        UiLoadState.Loading
                    },
                    alertsState = if (isRefresh && state.alertsState is UiLoadState.Success) {
                        state.alertsState
                    } else {
                        UiLoadState.Loading
                    }
                )
            }

            val forecastDeferred = async { repository.fetchForecast(city) }
            val alertsDeferred = async { repository.fetchAlerts(city) }

            val forecastResult = forecastDeferred.await()
            val alertsResult = alertsDeferred.await()

            _uiState.update { state ->
                val updatedForecast = forecastResult.fold(
                    onSuccess = { UiLoadState.Success(it) },
                    onFailure = { err ->
                        if (isRefresh && state.forecastState is UiLoadState.Success) {
                            state.forecastState
                        } else {
                            UiLoadState.Error(
                                err.localizedMessage ?: "Tidak dapat terhubung ke server cuaca."
                            )
                        }
                    }
                )
                val updatedAlerts = alertsResult.fold(
                    onSuccess = { UiLoadState.Success(it) },
                    onFailure = { err ->
                        if (isRefresh && state.alertsState is UiLoadState.Success) {
                            state.alertsState
                        } else {
                            UiLoadState.Error(
                                err.localizedMessage ?: "Tidak dapat memuat peringatan dini."
                            )
                        }
                    }
                )

                val refreshErrorMsg = if (isRefresh && forecastResult.isFailure) {
                    "Gagal memperbarui cuaca. Periksa koneksi internet."
                } else {
                    state.snackbarMessage
                }

                state.copy(
                    isRefreshing = false,
                    forecastState = updatedForecast,
                    alertsState = updatedAlerts,
                    snackbarMessage = refreshErrorMsg
                )
            }
        }
    }
}

class WeatherViewModelFactory(
    private val repository: WeatherRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
