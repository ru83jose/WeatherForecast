package self.interview.weatherforecast.core.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class WeatherInfoDto(
    val description: String,
    val icon: String
)

