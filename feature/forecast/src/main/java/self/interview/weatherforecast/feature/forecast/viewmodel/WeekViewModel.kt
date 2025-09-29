package self.interview.weatherforecast.feature.forecast.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import self.interview.weatherforecast.core.model.domain.DailyForecast
import self.interview.weatherforecast.core.model.domain.Resource
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.domain.usecase.GetWeeklyForecastUseCase
import javax.inject.Inject

@HiltViewModel
class WeekViewModel @Inject constructor(
    private val getWeeklyForecastUseCase: GetWeeklyForecastUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeekUiState())
    val uiState: StateFlow<WeekUiState> = _uiState.asStateFlow()

    fun loadWeeklyForecast(cityId: Long, weatherUnit: WeatherUnit) {
        viewModelScope.launch {
            getWeeklyForecastUseCase(cityId, weatherUnit).collect { resource ->
                _uiState.value = _uiState.value.copy(forecasts = resource)
            }
        }
    }
    
    suspend fun refreshWeeklyForecast(city: City, weatherUnit: WeatherUnit) {
        getWeeklyForecastUseCase.refresh(city, weatherUnit)
    }
}

data class WeekUiState(
    val forecasts: Resource<List<DailyForecast>> = Resource.Loading
)

