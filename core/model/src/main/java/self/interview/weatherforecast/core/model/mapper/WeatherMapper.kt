package self.interview.weatherforecast.core.model.mapper

import self.interview.weatherforecast.core.model.domain.*
import self.interview.weatherforecast.core.model.dto.*
import java.time.Instant
import java.time.ZoneOffset

object WeatherMapper {
    fun mapGeocodingToCity(dto: GeocodingDto, isDefault: Boolean = false): City {
        return City(
            id = generateCityId(dto.lat, dto.lon),
            name = dto.name,
            country = dto.country,
            lat = dto.lat,
            lon = dto.lon,
            isDefault = isDefault
        )
    }

    fun mapForecastToTodayForecast(dto: ForecastDto): TodayForecast {
        val firstItem = dto.list.firstOrNull() ?: throw IllegalArgumentException("No forecast data available")
        val weather = firstItem.weather.firstOrNull() ?: WeatherInfoDto("", "")
        
        return TodayForecast(
            temp = firstItem.main.temp,
            feelsLike = firstItem.main.feels_like,
            description = weather.description,
            icon = weather.icon,
            humidity = firstItem.main.humidity,
            windSpeed = firstItem.wind.speed,
            pressure = firstItem.main.pressure,
            uvi = null, // Not available in forecast API
            timeline = dto.list.take(8).map { mapForecastItemToHourlyPoint(it) },
            fetchedAt = Instant.now(),
            isFromCache = false
        )
    }

    fun mapForecastToDailyForecasts(dto: ForecastDto): List<DailyForecast> {
        // Group forecast items by date and take the first item of each day
        val dailyItems = dto.list.groupBy { 
            Instant.ofEpochSecond(it.dt).atZone(ZoneOffset.UTC).toLocalDate() 
        }.values.map { it.first() }
        
        return dailyItems.take(7).map { mapForecastItemToDailyForecast(it) }
    }

    private fun mapForecastItemToHourlyPoint(dto: ForecastItemDto): HourlyPoint {
        val weather = dto.weather.firstOrNull() ?: WeatherInfoDto("", "")
        return HourlyPoint(
            time = Instant.ofEpochSecond(dto.dt),
            temp = dto.main.temp,
            pop = dto.pop,
            icon = weather.icon
        )
    }

    private fun mapForecastItemToDailyForecast(dto: ForecastItemDto): DailyForecast {
        val weather = dto.weather.firstOrNull() ?: WeatherInfoDto("", "")
        return DailyForecast(
            date = Instant.ofEpochSecond(dto.dt).atZone(ZoneOffset.UTC).toLocalDate(),
            tempMax = dto.main.temp_max,
            tempMin = dto.main.temp_min,
            description = weather.description,
            icon = weather.icon,
            pop = dto.pop
        )
    }

    private fun generateCityId(lat: Double, lon: Double): Long {
        // Use a more robust ID generation to avoid collisions
        val latInt = (lat * 1000000).toInt()
        val lonInt = (lon * 1000000).toInt()
        return (latInt.toLong() shl 32) or (lonInt.toLong() and 0xFFFFFFFFL)
    }
}

