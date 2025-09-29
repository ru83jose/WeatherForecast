package self.interview.weatherforecast.feature.cities.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.common.Result
import self.interview.weatherforecast.domain.usecase.*
import self.interview.weatherforecast.core.network.WeatherApiService
import self.interview.weatherforecast.core.model.mapper.WeatherMapper
import self.interview.weatherforecast.domain.repository.WeatherRepository
import self.interview.weatherforecast.feature.cities.data.CitiesUiState
import self.interview.weatherforecast.feature.cities.data.CityWeatherInfo
import javax.inject.Inject

@HiltViewModel
class CitiesViewModel @Inject constructor(
    private val getSavedCitiesUseCase: GetSavedCitiesUseCase,
    private val addCityUseCase: AddCityUseCase,
    private val removeCityUseCase: RemoveCityUseCase,
    private val setDefaultCityUseCase: SetDefaultCityUseCase,
    private val toggleUnitsUseCase: ToggleUnitsUseCase,
    private val weatherApiService: WeatherApiService,
    private val weatherRepository: WeatherRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CitiesUiState())
    val uiState: StateFlow<CitiesUiState> = _uiState.asStateFlow()

    private val _allCities = MutableStateFlow<List<City>>(emptyList())
    val allCities: StateFlow<List<City>> = _allCities.asStateFlow()

    private val _searchResults = MutableStateFlow<List<City>>(emptyList())
    val searchResults: StateFlow<List<City>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    init {
        loadCities()
    }

    private fun loadCities() {
        viewModelScope.launch {
            getSavedCitiesUseCase().collect { cities ->
                _uiState.value = _uiState.value.copy(
                    cities = cities,
                    isLoading = false
                )
                // Update allCities with saved cities
                _allCities.value = cities
                // Load weather data for each city
                loadWeatherForCities(cities)
            }
        }
    }

    private fun loadWeatherForCities(cities: List<City>) {
        viewModelScope.launch {
            val currentWeatherUnit = _uiState.value.cities.firstOrNull()?.let {
                // Get units from user preferences or default to Metric
                WeatherUnit.Metric
            } ?: WeatherUnit.Metric

            val weatherMap = mutableMapOf<Long, CityWeatherInfo>()
            cities.forEach { city ->
                try {
                    val result = weatherRepository.refreshToday(city, currentWeatherUnit)
                    if (result is Result.Success) {
                        val todayForecast = result.data
                        weatherMap[city.id] = CityWeatherInfo(
                            temp = todayForecast.temp,
                            description = todayForecast.description,
                            icon = todayForecast.icon
                        )
                    }
                } catch (e: Exception) {
                    // Handle error silently for now
                }
            }

            _uiState.value = _uiState.value.copy(
                cityWeather = weatherMap
            )
        }
    }

    fun searchCities(query: String) {
        viewModelScope.launch {
            _isSearching.value = true
            try {
                // Call real API to search cities
                val geocodingResults = weatherApiService.searchCities(query)
                val cities = geocodingResults.map { geocoding ->
                    WeatherMapper.mapGeocodingToCity(geocoding)
                }

                _searchResults.value = cities
            } catch (e: Exception) {
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun addCity(city: City) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(error = null)

            val result = addCityUseCase("${city.name},${city.country}")
            when (result) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        error = null
                    )
                }

                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.exception.message ?: "添加城市時發生錯誤",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun removeCity(cityId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(error = null)

            val result = removeCityUseCase(cityId)
            when (result) {
                is Result.Success -> {
                    // Cities will be automatically updated via getSavedCitiesUseCase() flow
                    _uiState.value = _uiState.value.copy(
                        error = null
                    )
                }

                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.exception.message ?: "移除城市時發生錯誤",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setDefaultCity(cityId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(error = null)

            val result = setDefaultCityUseCase(cityId)
            when (result) {
                is Result.Success -> {
                    loadCities() // Reload cities after setting default
                }

                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.exception.message ?: "設定預設城市時發生錯誤",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setUnits(weatherUnit: WeatherUnit) {
        viewModelScope.launch {
            // Clear any previous error
            _uiState.value = _uiState.value.copy(error = null)

            val result = toggleUnitsUseCase(weatherUnit)
            when (result) {
                is Result.Success -> {
                }

                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.exception.message ?: "設定單位時發生錯誤",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun clearSearchResults() {
        _searchResults.value = emptyList()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}