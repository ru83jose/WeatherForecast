package self.interview.weatherforecast.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.model.dto.GeocodingDto
import self.interview.weatherforecast.core.model.dto.ForecastDto
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherApiService @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    suspend fun searchCities(query: String, limit: Int = 50): List<GeocodingDto> = withContext(Dispatchers.IO) {
        val url = HttpUrl.Builder()
            .scheme("https")
            .host("api.openweathermap.org")
            .addPathSegments("geo/1.0/direct")
            .addQueryParameter("q", query)
            .addQueryParameter("limit", limit.toString())
            .addQueryParameter("appid", BuildConfig.OWM_API_KEY)
            .build()

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        try {
            val response = client.newCall(request).await()
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}: ${response.message}")
            }
            val body = response.body?.string().orEmpty()
            json.decodeFromString<List<GeocodingDto>>(body)
        } catch (e: Exception) {
            throw IOException("Failed to search cities: ${e.message}", e)
        }
    }

    suspend fun getDailyForecast(
        lat: Double,
        lon: Double,
        weatherUnit: WeatherUnit,
        cnt: Int = 1,
        lang: String = "zh_tw"
    ): ForecastDto = withContext(Dispatchers.IO) {
        val url = HttpUrl.Builder()
            .scheme("https")
            .host("api.openweathermap.org")
            .addPathSegments("data/2.5/forecast")
            .addQueryParameter("lat", lat.toString())
            .addQueryParameter("lon", lon.toString())
            .addQueryParameter("cnt", cnt.toString())
            .addQueryParameter("units", if (weatherUnit == WeatherUnit.Metric) "metric" else "imperial")
            .addQueryParameter("lang", lang)
            .addQueryParameter("appid", BuildConfig.OWM_API_KEY)
            .build()

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        try {
            val response = client.newCall(request).await()
            if (!response.isSuccessful) {
                val errorBody = response.body?.string().orEmpty()
                throw IOException("HTTP ${response.code}: ${response.message}. Response: $errorBody")
            }
            val body = response.body?.string().orEmpty()
            json.decodeFromString<ForecastDto>(body)
        } catch (e: Exception) {
            throw IOException("Failed to get weather data: ${e.message}", e)
        }
    }
}

