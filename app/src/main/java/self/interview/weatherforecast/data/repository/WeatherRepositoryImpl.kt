package self.interview.weatherforecast.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import self.interview.weatherforecast.core.common.Result
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.core.model.domain.DailyForecast
import self.interview.weatherforecast.core.model.domain.TodayForecast
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.network.WeatherApiService
import self.interview.weatherforecast.core.model.mapper.WeatherMapper
import self.interview.weatherforecast.core.datastore.UserPreferences
import self.interview.weatherforecast.domain.repository.WeatherRepository
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val weatherApiService: WeatherApiService,
    private val userPreferences: UserPreferences
) : WeatherRepository {

    // In-memory cache
    private val todayCache = ConcurrentHashMap<String, TodayForecast>()
    private val weekCache = ConcurrentHashMap<String, List<DailyForecast>>()

    // Per-city flows to avoid cross-contamination
    private val todayFlows = ConcurrentHashMap<String, MutableStateFlow<TodayForecast?>>()
    private val weekFlows = ConcurrentHashMap<String, MutableStateFlow<List<DailyForecast>?>>()

    override suspend fun refreshToday(city: City, weatherUnit: WeatherUnit): Result<TodayForecast> {
        return try {
            val cacheKey = "${city.id}_${weatherUnit.name}"
            val cached = todayCache[cacheKey]

            // Check if cache is still valid (5 minutes TTL)
            if (cached != null && !isCacheExpired(cached.fetchedAt)) {
                val updatedForecast = cached.copy(isFromCache = true)
                getTodayFlow(cacheKey).value = updatedForecast
                return Result.Success(updatedForecast)
            }

            // Fetch from API
            val forecastDto = weatherApiService.getDailyForecast(city.lat, city.lon, weatherUnit)
            val todayForecast = WeatherMapper.mapForecastToTodayForecast(forecastDto)

            // Update cache
            todayCache[cacheKey] = todayForecast
            getTodayFlow(cacheKey).value = todayForecast

            Result.Success(todayForecast)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun refreshWeek(
        city: City,
        weatherUnit: WeatherUnit
    ): Result<List<DailyForecast>> {
        return try {
            val cacheKey = "${city.id}_${weatherUnit.name}"
            val cached = weekCache[cacheKey]

            // Check if cache is still valid (5 minutes TTL)
            if (cached != null && !isCacheExpired(Instant.now())) {
                getWeekFlow(cacheKey).value = cached
                return Result.Success(cached)
            }

            // Fetch from API - get 7 days of data for weekly forecast
            val forecastDto = weatherApiService.getDailyForecast(
                city.lat,
                city.lon,
                weatherUnit,
                cnt = 40
            ) // 40 items = ~5 days of 3-hour intervals
            val dailyForecasts = WeatherMapper.mapForecastToDailyForecasts(forecastDto)

            // Update cache
            weekCache[cacheKey] = dailyForecasts
            getWeekFlow(cacheKey).value = dailyForecasts

            Result.Success(dailyForecasts)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun observeToday(cityId: Long, weatherUnit: WeatherUnit): Flow<TodayForecast?> {
        val cacheKey = "${cityId}_${weatherUnit.name}"
        return getTodayFlow(cacheKey).asStateFlow()
    }

    override fun observeWeek(cityId: Long, weatherUnit: WeatherUnit): Flow<List<DailyForecast>?> {
        val cacheKey = "${cityId}_${weatherUnit.name}"
        return getWeekFlow(cacheKey).asStateFlow()
    }

    override suspend fun setUnits(weatherUnit: WeatherUnit): Result<Unit> {
        return try {
            userPreferences.setUnits(weatherUnit)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    private fun isCacheExpired(fetchedAt: Instant): Boolean {
        return Instant.now().isAfter(fetchedAt.plusSeconds(300)) // 5 minutes
    }

    private fun getTodayFlow(cacheKey: String): MutableStateFlow<TodayForecast?> {
        return todayFlows.getOrPut(cacheKey) { MutableStateFlow(null) }
    }

    private fun getWeekFlow(cacheKey: String): MutableStateFlow<List<DailyForecast>?> {
        return weekFlows.getOrPut(cacheKey) { MutableStateFlow(null) }
    }
}

