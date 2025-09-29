package self.interview.weatherforecast.core.model.domain

import kotlinx.serialization.Serializable

@Serializable
data class City(
    val id: Long,
    val name: String,
    val country: String,
    val lat: Double,
    val lon: Double,
    val isDefault: Boolean = false
)

