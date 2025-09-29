package self.interview.weatherforecast.feature.forecast.viewmodel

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
import self.interview.weatherforecast.core.model.domain.Resource
import self.interview.weatherforecast.core.model.domain.TodayForecast
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.domain.usecase.GetTodayForecastUseCase
import java.time.Instant
import java.time.LocalDate

@ExperimentalCoroutinesApi
class TodayViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getTodayForecastUseCase = mockk<GetTodayForecastUseCase>()

    private lateinit var viewModel: TodayViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = TodayViewModel(getTodayForecastUseCase = getTodayForecastUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }

    @Test
    fun `loadTodayForecast should update uiState with Loading initially`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        every { getTodayForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Loading)

        // Act
        viewModel.loadTodayForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecast is Resource.Loading)
        
        verify { getTodayForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `loadTodayForecast should update uiState with Success when forecast data is available`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        val mockForecast = TodayForecast(
            temp = 25.0,
            feelsLike = 27.0,
            description = "晴朗",
            icon = "01d",
            humidity = 60,
            windSpeed = 5.0,
            pressure = 1013,
            uvi = 8.5,
            timeline = emptyList(),
            fetchedAt = Instant.now()
        )
        every { getTodayForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Success(mockForecast))

        // Act
        viewModel.loadTodayForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecast is Resource.Success)
        val successForecast = (uiState.forecast as Resource.Success).data
        assertEquals(25.0, successForecast.temp, 0.01)
        assertEquals("晴朗", successForecast.description)
        assertEquals("01d", successForecast.icon)
        
        verify { getTodayForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `loadTodayForecast should update uiState with Error when forecast fails`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        val errorMessage = "網路連線失敗"
        val exception = Exception(errorMessage)
        every { getTodayForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Error(exception))

        // Act
        viewModel.loadTodayForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecast is Resource.Error)
        val errorForecast = (uiState.forecast as Resource.Error)
        assertEquals(errorMessage, errorForecast.exception.message)
        
        verify { getTodayForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `loadTodayForecast should handle multiple state changes`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        val mockForecast = TodayForecast(
            temp = 25.0,
            feelsLike = 27.0,
            description = "晴朗",
            icon = "01d",
            humidity = 60,
            windSpeed = 5.0,
            pressure = 1013,
            uvi = 8.5,
            timeline = emptyList(),
            fetchedAt = Instant.now()
        )
        every { getTodayForecastUseCase(cityId, weatherUnit) } returns flowOf(
            Resource.Loading,
            Resource.Success(mockForecast)
        )

        // Act
        viewModel.loadTodayForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecast is Resource.Success)
        val successForecast = (uiState.forecast as Resource.Success).data
        assertEquals(25.0, successForecast.temp, 0.01)
        
        verify { getTodayForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `refreshTodayForecast should call useCase refresh method`() = runTest {
        // Arrange
        val city = City(1L, "台北", "TW", 25.0330, 121.5654, true)
        val weatherUnit = WeatherUnit.Metric
        val mockForecast = TodayForecast(
            temp = 25.0,
            feelsLike = 27.0,
            description = "晴朗",
            icon = "01d",
            humidity = 60,
            windSpeed = 5.0,
            pressure = 1013,
            uvi = 8.5,
            timeline = emptyList(),
            fetchedAt = Instant.now()
        )
        coEvery { getTodayForecastUseCase.refresh(city, weatherUnit) } returns Result.Success(mockForecast)

        // Act
        viewModel.refreshTodayForecast(city, weatherUnit)

        // Assert
        coVerify { getTodayForecastUseCase.refresh(city, weatherUnit) }
    }

    @Test
    fun `refreshTodayForecast should handle refresh failure`() = runTest {
        // Arrange
        val city = City(1L, "台北", "TW", 25.0330, 121.5654, true)
        val weatherUnit = WeatherUnit.Metric
        val errorMessage = "重新整理失敗"
        val exception = Exception(errorMessage)
        coEvery { getTodayForecastUseCase.refresh(city, weatherUnit) } returns Result.Error(exception)

        // Act
        viewModel.refreshTodayForecast(city, weatherUnit)

        // Assert
        coVerify { getTodayForecastUseCase.refresh(city, weatherUnit) }
    }

    @Test
    fun `loadTodayForecast should work with Imperial units`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Imperial
        val mockForecast = TodayForecast(
            temp = 77.0, // 25°C in Fahrenheit
            feelsLike = 80.6,
            description = "Sunny",
            icon = "01d",
            humidity = 60,
            windSpeed = 11.2, // 5 m/s in mph
            pressure = 1013,
            uvi = 8.5,
            timeline = emptyList(),
            fetchedAt = Instant.now()
        )
        every { getTodayForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Success(mockForecast))

        // Act
        viewModel.loadTodayForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecast is Resource.Success)
        val successForecast = (uiState.forecast as Resource.Success).data
        assertEquals(77.0, successForecast.temp, 0.01)
        
        verify { getTodayForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `initial uiState should have Loading resource`() {
        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecast is Resource.Loading)
    }
}
