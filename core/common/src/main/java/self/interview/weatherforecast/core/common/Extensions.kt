package self.interview.weatherforecast.core.common

import self.interview.weatherforecast.core.model.domain.WeatherUnit
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Double.formatTemperature(weatherUnit: WeatherUnit): String {
    val symbol = when (weatherUnit) {
        WeatherUnit.Metric -> "°C"
        WeatherUnit.Imperial -> "°F"
        else -> "°C"
    }
    return "${this.toInt()}$symbol"
}

fun Int.formatHumidity(): String {
    return "${this}%"
}

fun Double.formatWindSpeed(weatherUnit: WeatherUnit): String {
    val unit = when (weatherUnit) {
        WeatherUnit.Metric -> "m/s"
        WeatherUnit.Imperial -> "mph"
        else -> "m/s"
    }
    return "${String.format("%.1f", this)} $unit"
}

fun Int.formatPressure(): String {
    return "$this hPa"
}

fun Double.formatUvi(): String {
    return String.format("%.1f", this)
}

fun Double.formatPop(): String {
    return "${(this * 100).toInt()}%"
}

fun Instant.formatTime(): String {
    val localTime = LocalTime.from(this.atZone(ZoneId.systemDefault()))
    return localTime.format(DateTimeFormatter.ofPattern("HH:mm"))
}

fun LocalDate.formatDate(): String {
    return this.format(DateTimeFormatter.ofPattern("MM/dd"))
}

fun LocalDate.formatDayOfWeek(): String {
    return this.format(DateTimeFormatter.ofPattern("EEEE"))
}