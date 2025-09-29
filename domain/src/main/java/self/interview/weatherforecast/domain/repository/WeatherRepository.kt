package self.interview.weatherforecast.domain.repository

import kotlinx.coroutines.flow.Flow
import self.interview.weatherforecast.core.common.Result
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.core.model.domain.DailyForecast
import self.interview.weatherforecast.core.model.domain.TodayForecast
import self.interview.weatherforecast.core.model.domain.WeatherUnit

interface WeatherRepository {
    suspend fun refreshToday(city: City, weatherUnit: WeatherUnit): Result<TodayForecast>
    suspend fun refreshWeek(city: City, weatherUnit: WeatherUnit): Result<List<DailyForecast>>
    fun observeToday(cityId: Long, weatherUnit: WeatherUnit): Flow<TodayForecast?>
    fun observeWeek(cityId: Long, weatherUnit: WeatherUnit): Flow<List<DailyForecast>?>
    suspend fun setUnits(weatherUnit: WeatherUnit): Result<Unit>
}
