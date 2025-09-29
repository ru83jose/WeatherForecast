package self.interview.weatherforecast.core.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class ForecastDto(
    val cod: String,
    val message: Int,
    val cnt: Int,
    val list: List<ForecastItemDto>,
    val city: CityInfoDto
)

@Serializable
data class ForecastItemDto(
    val dt: Long,
    val main: MainDto,
    val weather: List<WeatherInfoDto>,
    val clouds: CloudsDto,
    val wind: WindDto,
    val visibility: Int,
    val pop: Double,
    val sys: SysDto,
    val dt_txt: String
)

@Serializable
data class MainDto(
    val temp: Double,
    val feels_like: Double,
    val temp_min: Double,
    val temp_max: Double,
    val pressure: Int,
    val sea_level: Int,
    val grnd_level: Int,
    val humidity: Int,
    val temp_kf: Double
)

@Serializable
data class CloudsDto(
    val all: Int
)

@Serializable
data class WindDto(
    val speed: Double,
    val deg: Int,
    val gust: Double
)

@Serializable
data class SysDto(
    val pod: String
)

@Serializable
data class CityInfoDto(
    val id: Int,
    val name: String,
    val coord: CoordDto,
    val country: String,
    val population: Int,
    val timezone: Int,
    val sunrise: Long,
    val sunset: Long
)

@Serializable
data class CoordDto(
    val lat: Double,
    val lon: Double
)
