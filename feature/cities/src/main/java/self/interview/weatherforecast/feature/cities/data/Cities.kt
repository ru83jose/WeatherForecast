package self.interview.weatherforecast.feature.cities.data

import self.interview.weatherforecast.core.model.domain.City

data class CitiesUiState(
    val cities: List<City> = emptyList(),
    val isLoading: Boolean = true,
    val cityWeather: Map<Long, CityWeatherInfo> = emptyMap(),
    val error: String? = null
)

data class CityWeatherInfo(
    val temp: Double,
    val description: String,
    val icon: String
)