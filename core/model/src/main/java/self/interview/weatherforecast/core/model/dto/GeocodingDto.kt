package self.interview.weatherforecast.core.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class GeocodingDto(
    val name: String,
    val local_names: Map<String, String>? = null,
    val lat: Double,
    val lon: Double,
    val country: String,
    val state: String? = null
)

