package self.interview.weatherforecast.core.model.domain

import java.time.Instant
import java.time.LocalDate

data class TodayForecast(
    val temp: Double,
    val feelsLike: Double,
    val description: String,
    val icon: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Int,
    val uvi: Double?,
    val timeline: List<HourlyPoint>,
    val fetchedAt: Instant,
    val isFromCache: Boolean = false
)

data class HourlyPoint(
    val time: Instant,
    val temp: Double,
    val pop: Double,
    val icon: String
)

data class DailyForecast(
    val date: LocalDate,
    val tempMax: Double,
    val tempMin: Double,
    val description: String,
    val icon: String,
    val pop: Double
)

enum class WeatherUnit {
    Metric,
    Imperial
}

