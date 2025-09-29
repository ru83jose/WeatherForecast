package self.interview.weatherforecast.feature.forecast.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import self.interview.weatherforecast.core.model.domain.Resource
import self.interview.weatherforecast.core.model.domain.TodayForecast
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.domain.usecase.GetTodayForecastUseCase
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val getTodayForecastUseCase: GetTodayForecastUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayUiState())
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    fun loadTodayForecast(cityId: Long, weatherUnit: WeatherUnit) {
        viewModelScope.launch {
            getTodayForecastUseCase(cityId, weatherUnit).collect { resource ->
                _uiState.value = _uiState.value.copy(forecast = resource)
            }
        }
    }
    
    suspend fun refreshTodayForecast(city: City, weatherUnit: WeatherUnit) {
        getTodayForecastUseCase.refresh(city, weatherUnit)
    }
}

data class TodayUiState(
    val forecast: Resource<TodayForecast> = Resource.Loading
)

