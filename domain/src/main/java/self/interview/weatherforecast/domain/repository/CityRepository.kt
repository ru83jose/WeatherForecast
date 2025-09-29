package self.interview.weatherforecast.domain.repository

import kotlinx.coroutines.flow.Flow
import self.interview.weatherforecast.core.common.Result
import self.interview.weatherforecast.core.model.domain.City

interface CityRepository {
    fun getSavedCities(): Flow<List<City>>
    suspend fun addCity(query: String): Result<City>
    suspend fun removeCity(cityId: Long): Result<Unit>
    suspend fun setDefaultCity(cityId: Long): Result<Unit>
    fun getDefaultCity(): Flow<City?>
}

