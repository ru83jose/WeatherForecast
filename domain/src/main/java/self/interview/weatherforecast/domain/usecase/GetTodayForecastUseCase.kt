package self.interview.weatherforecast.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import self.interview.weatherforecast.core.model.domain.Resource
import self.interview.weatherforecast.core.model.domain.TodayForecast
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.domain.repository.WeatherRepository
import javax.inject.Inject

class GetTodayForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    operator fun invoke(cityId: Long, weatherUnit: WeatherUnit): Flow<Resource<TodayForecast>> {
        return weatherRepository.observeToday(cityId, weatherUnit).map { forecast ->
            if (forecast != null) {
                Resource.Success(forecast)
            } else {
                Resource.Loading
            }
        }
    }
    
    suspend fun refresh(city: City, weatherUnit: WeatherUnit): self.interview.weatherforecast.core.common.Result<TodayForecast> {
        return weatherRepository.refreshToday(city, weatherUnit)
    }
}
