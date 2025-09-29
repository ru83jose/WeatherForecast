package self.interview.weatherforecast.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.model.domain.TimePeriod
import self.interview.weatherforecast.core.datastore.UserPreferences
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {
    private val _currentWeatherUnit = MutableStateFlow(WeatherUnit.Metric)
    val currentWeatherUnit: StateFlow<WeatherUnit> = _currentWeatherUnit.asStateFlow()

    private val _selectedTimePeriod = MutableStateFlow(TimePeriod.Today)
    val selectedTimePeriod: StateFlow<TimePeriod> = _selectedTimePeriod.asStateFlow()

    init {
        // Load saved preferences
        viewModelScope.launch {
            userPreferences.weatherUnit.collect { units ->
                _currentWeatherUnit.value = units
            }
        }
        
        viewModelScope.launch {
            userPreferences.timePeriod.collect { timePeriod ->
                _selectedTimePeriod.value = timePeriod
            }
        }
    }

    fun setUnits(weatherUnit: WeatherUnit) {
        _currentWeatherUnit.value = weatherUnit
        viewModelScope.launch {
            userPreferences.setUnits(weatherUnit)
        }
    }

    fun setTimePeriod(timePeriod: TimePeriod) {
        _selectedTimePeriod.value = timePeriod
        viewModelScope.launch {
            userPreferences.setTimePeriod(timePeriod)
        }
    }
}
