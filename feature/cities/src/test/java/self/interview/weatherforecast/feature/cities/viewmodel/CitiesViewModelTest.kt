package self.interview.weatherforecast.feature.cities.viewmodel

import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import self.interview.weatherforecast.core.common.Result
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.core.model.domain.TodayForecast
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.model.dto.GeocodingDto
import self.interview.weatherforecast.core.model.mapper.WeatherMapper
import self.interview.weatherforecast.domain.repository.WeatherRepository
import self.interview.weatherforecast.domain.usecase.*
import self.interview.weatherforecast.feature.cities.data.CityWeatherInfo
import self.interview.weatherforecast.core.network.WeatherApiService

@ExperimentalCoroutinesApi
class CitiesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getSavedCitiesUseCase = mockk<GetSavedCitiesUseCase>()
    private val addCityUseCase = mockk<AddCityUseCase>()
    private val removeCityUseCase = mockk<RemoveCityUseCase>()
    private val setDefaultCityUseCase = mockk<SetDefaultCityUseCase>()
    private val toggleUnitsUseCase = mockk<ToggleUnitsUseCase>()
    private val weatherApiService = mockk<WeatherApiService>()
    private val weatherRepository = mockk<WeatherRepository>()

    private lateinit var viewModel: CitiesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        // Setup default mocks for initialization
        every { getSavedCitiesUseCase() } returns flowOf(emptyList())
        coEvery { weatherRepository.refreshToday(any(), any()) } returns Result.Success(
            TodayForecast(
                temp = 25.0,
                feelsLike = 27.0,
                description = "晴朗",
                icon = "01d",
                humidity = 60,
                windSpeed = 5.0,
                pressure = 1013,
                uvi = null,
                timeline = emptyList(),
                fetchedAt = java.time.Instant.now()
            )
        )
        
        viewModel = CitiesViewModel(
            getSavedCitiesUseCase = getSavedCitiesUseCase,
            addCityUseCase = addCityUseCase,
            removeCityUseCase = removeCityUseCase,
            setDefaultCityUseCase = setDefaultCityUseCase,
            toggleUnitsUseCase = toggleUnitsUseCase,
            weatherApiService = weatherApiService,
            weatherRepository = weatherRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }

    @Test
    fun `loadCities should update uiState with cities when getSavedCitiesUseCase returns cities`() = runTest {
        // Arrange
        val mockCities = listOf(
            City(1L, "台北", "TW", 25.0330, 121.5654, true),
            City(2L, "高雄", "TW", 22.6273, 120.3014, false)
        )
        every { getSavedCitiesUseCase() } returns flowOf(mockCities)
        coEvery { weatherRepository.refreshToday(any(), any()) } returns Result.Success(
            TodayForecast(
                temp = 25.0,
                feelsLike = 27.0,
                description = "晴朗",
                icon = "01d",
                humidity = 60,
                windSpeed = 5.0,
                pressure = 1013,
                uvi = null,
                timeline = emptyList(),
                fetchedAt = java.time.Instant.now()
            )
        )

        // Create a new ViewModel instance for this test
        val testViewModel = CitiesViewModel(
            getSavedCitiesUseCase = getSavedCitiesUseCase,
            addCityUseCase = addCityUseCase,
            removeCityUseCase = removeCityUseCase,
            setDefaultCityUseCase = setDefaultCityUseCase,
            toggleUnitsUseCase = toggleUnitsUseCase,
            weatherApiService = weatherApiService,
            weatherRepository = weatherRepository
        )

        // Act
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = testViewModel.uiState.value
        assertEquals(mockCities, uiState.cities)
        assertEquals(false, uiState.isLoading)
        assertNotNull(uiState.cityWeather)
        assertTrue(uiState.cityWeather.containsKey(1L))
        assertTrue(uiState.cityWeather.containsKey(2L))
        
        verify { getSavedCitiesUseCase() }
        coVerify { weatherRepository.refreshToday(any(), WeatherUnit.Metric) }
    }

    @Test
    fun `searchCities should update searchResults when API call succeeds`() = runTest {
        // Arrange
        val query = "台北"
        val mockGeocodingResults = listOf(
            GeocodingDto("台北", null, 25.0330, 121.5654, "TW"),
            GeocodingDto("台北市", null, 25.0478, 121.5319, "TW")
        )
        coEvery { weatherApiService.searchCities(query) } returns mockGeocodingResults

        // Act
        viewModel.searchCities(query)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val searchResults = viewModel.searchResults.value
        assertEquals(2, searchResults.size)
        assertEquals("台北", searchResults[0].name)
        assertEquals("台北市", searchResults[1].name)
        assertEquals(false, viewModel.isSearching.value)
        
        coVerify { weatherApiService.searchCities(query) }
    }

    @Test
    fun `searchCities should clear searchResults when API call fails`() = runTest {
        // Arrange
        val query = "invalid"
        coEvery { weatherApiService.searchCities(query) } throws Exception("Network error")

        // Act
        viewModel.searchCities(query)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val searchResults = viewModel.searchResults.value
        assertTrue(searchResults.isEmpty())
        assertEquals(false, viewModel.isSearching.value)
        
        coVerify { weatherApiService.searchCities(query) }
    }

    @Test
    fun `addCity should update uiState with success when addCityUseCase succeeds`() = runTest {
        // Arrange
        val city = City(1L, "台北", "TW", 25.0330, 121.5654, false)
        coEvery { addCityUseCase("台北,TW") } returns Result.Success(city)

        // Act
        viewModel.addCity(city)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertNull(uiState.error)
        
        coVerify { addCityUseCase("台北,TW") }
    }

    @Test
    fun `addCity should update uiState with error when addCityUseCase fails`() = runTest {
        // Arrange
        val city = City(1L, "台北", "TW", 25.0330, 121.5654, false)
        val errorMessage = "城市已存在"
        coEvery { addCityUseCase("台北,TW") } returns Result.Error(Exception(errorMessage))

        // Act
        viewModel.addCity(city)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertEquals(errorMessage, uiState.error)
        assertEquals(false, uiState.isLoading)
        
        coVerify { addCityUseCase("台北,TW") }
    }

    @Test
    fun `removeCity should update uiState with success when removeCityUseCase succeeds`() = runTest {
        // Arrange
        val cityId = 1L
        coEvery { removeCityUseCase(cityId) } returns Result.Success(Unit)

        // Act
        viewModel.removeCity(cityId)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertNull(uiState.error)
        
        coVerify { removeCityUseCase(cityId) }
    }

    @Test
    fun `removeCity should update uiState with error when removeCityUseCase fails`() = runTest {
        // Arrange
        val cityId = 1L
        val errorMessage = "移除城市時發生錯誤"
        coEvery { removeCityUseCase(cityId) } returns Result.Error(Exception(errorMessage))

        // Act
        viewModel.removeCity(cityId)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertEquals(errorMessage, uiState.error)
        assertEquals(false, uiState.isLoading)
        
        coVerify { removeCityUseCase(cityId) }
    }

    @Test
    fun `setDefaultCity should reload cities when setDefaultCityUseCase succeeds`() = runTest {
        // Arrange
        val cityId = 1L
        val mockCities = listOf(
            City(1L, "台北", "TW", 25.0330, 121.5654, true),
            City(2L, "高雄", "TW", 22.6273, 120.3014, false)
        )
        coEvery { setDefaultCityUseCase(cityId) } returns Result.Success(Unit)
        every { getSavedCitiesUseCase() } returns flowOf(mockCities)
        coEvery { weatherRepository.refreshToday(any(), any()) } returns Result.Success(
            TodayForecast(
                temp = 25.0,
                feelsLike = 27.0,
                description = "晴朗",
                icon = "01d",
                humidity = 60,
                windSpeed = 5.0,
                pressure = 1013,
                uvi = null,
                timeline = emptyList(),
                fetchedAt = java.time.Instant.now()
            )
        )

        // Act
        viewModel.setDefaultCity(cityId)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertNull(uiState.error)
        
        coVerify { setDefaultCityUseCase(cityId) }
    }

    @Test
    fun `setDefaultCity should update uiState with error when setDefaultCityUseCase fails`() = runTest {
        // Arrange
        val cityId = 1L
        val errorMessage = "設定預設城市時發生錯誤"
        coEvery { setDefaultCityUseCase(cityId) } returns Result.Error(Exception(errorMessage))

        // Act
        viewModel.setDefaultCity(cityId)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertEquals(errorMessage, uiState.error)
        assertEquals(false, uiState.isLoading)
        
        coVerify { setDefaultCityUseCase(cityId) }
    }

    @Test
    fun `setUnits should update uiState with success when toggleUnitsUseCase succeeds`() = runTest {
        // Arrange
        val weatherUnit = WeatherUnit.Imperial
        coEvery { toggleUnitsUseCase(weatherUnit) } returns Result.Success(Unit)

        // Act
        viewModel.setUnits(weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertNull(uiState.error)
        
        coVerify { toggleUnitsUseCase(weatherUnit) }
    }

    @Test
    fun `setUnits should update uiState with error when toggleUnitsUseCase fails`() = runTest {
        // Arrange
        val weatherUnit = WeatherUnit.Imperial
        val errorMessage = "設定單位時發生錯誤"
        coEvery { toggleUnitsUseCase(weatherUnit) } returns Result.Error(Exception(errorMessage))

        // Act
        viewModel.setUnits(weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertEquals(errorMessage, uiState.error)
        assertEquals(false, uiState.isLoading)
        
        coVerify { toggleUnitsUseCase(weatherUnit) }
    }

    @Test
    fun `clearSearchResults should clear search results`() = runTest {
        // Arrange
        val query = "台北"
        val mockGeocodingResults = listOf(
            GeocodingDto("台北", null, 25.0330, 121.5654, "TW")
        )
        coEvery { weatherApiService.searchCities(query) } returns mockGeocodingResults

        // Act
        viewModel.searchCities(query)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Verify search results exist
        assertFalse(viewModel.searchResults.value.isEmpty())
        
        // Clear search results
        viewModel.clearSearchResults()

        // Assert
        assertTrue(viewModel.searchResults.value.isEmpty())
    }

    @Test
    fun `clearError should clear error from uiState`() = runTest {
        // Arrange
        val city = City(1L, "台北", "TW", 25.0330, 121.5654, false)
        val errorMessage = "城市已存在"
        coEvery { addCityUseCase("台北,TW") } returns Result.Error(Exception(errorMessage))

        // Act
        viewModel.addCity(city)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Verify error exists
        assertEquals(errorMessage, viewModel.uiState.value.error)
        
        // Clear error
        viewModel.clearError()

        // Assert
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `loadWeatherForCities should handle weather repository errors gracefully`() = runTest {
        // Arrange
        val mockCities = listOf(
            City(1L, "台北", "TW", 25.0330, 121.5654, true),
            City(2L, "高雄", "TW", 22.6273, 120.3014, false)
        )
        every { getSavedCitiesUseCase() } returns flowOf(mockCities)
        coEvery { weatherRepository.refreshToday(any(), any()) } throws Exception("Weather API error")

        // Create a new ViewModel instance for this test
        val testViewModel = CitiesViewModel(
            getSavedCitiesUseCase = getSavedCitiesUseCase,
            addCityUseCase = addCityUseCase,
            removeCityUseCase = removeCityUseCase,
            setDefaultCityUseCase = setDefaultCityUseCase,
            toggleUnitsUseCase = toggleUnitsUseCase,
            weatherApiService = weatherApiService,
            weatherRepository = weatherRepository
        )

        // Act
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = testViewModel.uiState.value
        assertEquals(mockCities, uiState.cities)
        assertEquals(false, uiState.isLoading)
        // Weather map should be empty due to errors
        assertTrue(uiState.cityWeather.isEmpty())
        
        verify { getSavedCitiesUseCase() }
        coVerify { weatherRepository.refreshToday(any(), WeatherUnit.Metric) }
    }
}
