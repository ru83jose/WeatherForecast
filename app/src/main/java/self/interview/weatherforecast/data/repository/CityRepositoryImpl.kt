package self.interview.weatherforecast.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import self.interview.weatherforecast.core.common.Result
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.core.network.WeatherApiService
import self.interview.weatherforecast.core.model.mapper.WeatherMapper
import self.interview.weatherforecast.core.datastore.UserPreferences
import self.interview.weatherforecast.domain.repository.CityRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CityRepositoryImpl @Inject constructor(
    private val weatherApiService: WeatherApiService,
    private val userPreferences: UserPreferences
) : CityRepository {

    private val defaultCityFlow = MutableStateFlow<City?>(null)
    private val _citiesFlow = MutableStateFlow<List<City>>(emptyList())
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun getSavedCities(): Flow<List<City>> {
        return _citiesFlow.asStateFlow()
    }
    
    init {
        // Load cities from DataStore on initialization
        loadInitialCities()
        // Start observing DataStore changes
        observeDataStoreChanges()
    }
    
    private fun loadInitialCities() {
        repositoryScope.launch {
            try {
                val cities = userPreferences.savedCities.first()
                val distinctCities = cities.distinctBy { it.id }
                
                // 載入預設城市
                if (distinctCities.isEmpty()) {
                    loadDefaultCities()
                } else {
                    _citiesFlow.value = distinctCities
                }
            } catch (e: Exception) {
                _citiesFlow.value = emptyList()
            }
        }
    }
    
    private fun loadDefaultCities() {
        repositoryScope.launch {
            try {
                // 預設城市列表
                val popularCities = listOf(
                    "Taipei", "Taichung", "Kaohsiung", "Shanghai", "Tokyo", "Seoul"
                )

                val allCitiesList = mutableListOf<City>()

                // 載入城市，使用批次處理避免 API 限制
                popularCities.chunked(10).forEach { batch ->
                    batch.forEach { cityName ->
                        try {
                            val geocodingResults = weatherApiService.searchCities(cityName, 1)
                            if (geocodingResults.isNotEmpty()) {
                                val city = WeatherMapper.mapGeocodingToCity(geocodingResults.first())
                                allCitiesList.add(city)
                            }
                        } catch (e: Exception) {
                        }
                    }

                    delay(100)
                }
                
                val distinctCities = allCitiesList.distinctBy { it.id }
                
                // 將預設城市保存到 DataStore
                if (distinctCities.isNotEmpty()) {
                    // 設定第一個城市為預設城市
                    val citiesWithDefault = distinctCities.mapIndexed { index, city ->
                        city.copy(isDefault = index == 0)
                    }
                    
                    // 保存到 DataStore
                    userPreferences.saveCities(citiesWithDefault)
                    
                    // 設定預設城市 ID
                    if (citiesWithDefault.isNotEmpty()) {
                        userPreferences.setDefaultCityId(citiesWithDefault.first().id)
                    }
                }
                
                // 更新 Flow（會自動觸發 observeDataStoreChanges）
                _citiesFlow.value = distinctCities
            } catch (e: Exception) {
                _citiesFlow.value = emptyList()
            }
        }
    }

    private fun observeDataStoreChanges() {
        repositoryScope.launch {
            userPreferences.savedCities.collect { cities ->
                val distinctCities = cities.distinctBy { it.id }
                _citiesFlow.value = distinctCities
            }
        }
    }

    override suspend fun addCity(query: String): Result<City> {
        return try {
            val geocodingResults = weatherApiService.searchCities(query, 1)
            if (geocodingResults.isEmpty()) {
                return Result.Error(Exception("找不到城市"))
            }
            
            val cityDto = geocodingResults.first()
            val city = WeatherMapper.mapGeocodingToCity(cityDto)
            
            // Get current cities and check for duplicates
            val currentCities = _citiesFlow.value
            
            // Check if city already exists (by ID or by name and country)
            val existingCity = currentCities.find { existingCity ->
                existingCity.id == city.id || 
                (existingCity.name == city.name && existingCity.country == city.country)
            }
            
            if (existingCity != null) {
                return Result.Error(Exception("城市「${city.name}, ${city.country}」已經存在"))
            }
            
            val updatedCities = currentCities.toMutableList()
            updatedCities.add(city)
            userPreferences.saveCities(updatedCities)

            // If this is the first city, set it as default
            if (updatedCities.size == 1) {
                setDefaultCity(city.id)
            }
            
            Result.Success(city)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun removeCity(cityId: Long): Result<Unit> {
        return try {
            val currentCities = _citiesFlow.value
            val cityToRemove = currentCities.find { it.id == cityId }
            
            if (cityToRemove != null) {
                val updatedCities = currentCities.toMutableList()
                updatedCities.remove(cityToRemove)
                
                // Save to DataStore
                userPreferences.saveCities(updatedCities)
                                
                // If we removed the default city, set a new default or clear it
                if (cityToRemove.isDefault) {
                    if (updatedCities.isNotEmpty()) {
                        setDefaultCity(updatedCities.first().id)
                    } else {
                        userPreferences.clearDefaultCity()
                    }
                }
            }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun setDefaultCity(cityId: Long): Result<Unit> {
        return try {
            // Update DataStore
            userPreferences.setDefaultCityId(cityId)
            
            // Update cities in DataStore
            val currentCities = _citiesFlow.value
            val updatedCities = currentCities.map { city ->
                city.copy(isDefault = city.id == cityId)
            }
            userPreferences.saveCities(updatedCities)

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun getDefaultCity(): Flow<City?> {
        return defaultCityFlow.asStateFlow()
    }
}

