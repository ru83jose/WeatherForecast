package self.interview.weatherforecast.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import self.interview.weatherforecast.core.model.domain.DailyForecast
import self.interview.weatherforecast.core.model.domain.Resource
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.domain.repository.WeatherRepository
import javax.inject.Inject

class GetWeeklyForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    operator fun invoke(cityId: Long, weatherUnit: WeatherUnit): Flow<Resource<List<DailyForecast>>> {
        return weatherRepository.observeWeek(cityId, weatherUnit).map { forecasts ->
            if (forecasts != null) {
                Resource.Success(forecasts)
            } else {
                Resource.Loading
            }
        }
    }
    
    suspend fun refresh(city: City, weatherUnit: WeatherUnit): self.interview.weatherforecast.core.common.Result<List<DailyForecast>> {
        return weatherRepository.refreshWeek(city, weatherUnit)
    }
}

