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
import self.interview.weatherforecast.core.model.domain.DailyForecast
import self.interview.weatherforecast.core.model.domain.Resource
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.domain.usecase.GetWeeklyForecastUseCase
import java.time.LocalDate

@ExperimentalCoroutinesApi
class WeekViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getWeeklyForecastUseCase = mockk<GetWeeklyForecastUseCase>()

    private lateinit var viewModel: WeekViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = WeekViewModel(getWeeklyForecastUseCase = getWeeklyForecastUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }

    @Test
    fun `loadWeeklyForecast should update uiState with Loading initially`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        every { getWeeklyForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Loading)

        // Act
        viewModel.loadWeeklyForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecasts is Resource.Loading)
        
        verify { getWeeklyForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `loadWeeklyForecast should update uiState with Success when forecast data is available`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        val mockForecasts = listOf(
            DailyForecast(
                date = LocalDate.now(),
                tempMax = 28.0,
                tempMin = 20.0,
                description = "晴朗",
                icon = "01d",
                pop = 0.1
            ),
            DailyForecast(
                date = LocalDate.now().plusDays(1),
                tempMax = 26.0,
                tempMin = 18.0,
                description = "多雲",
                icon = "02d",
                pop = 0.3
            ),
            DailyForecast(
                date = LocalDate.now().plusDays(2),
                tempMax = 24.0,
                tempMin = 16.0,
                description = "小雨",
                icon = "10d",
                pop = 0.8
            )
        )
        every { getWeeklyForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Success(mockForecasts))

        // Act
        viewModel.loadWeeklyForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecasts is Resource.Success)
        val successForecasts = (uiState.forecasts as Resource.Success).data
        assertEquals(3, successForecasts.size)
        assertEquals(28.0, successForecasts[0].tempMax, 0.01)
        assertEquals(20.0, successForecasts[0].tempMin, 0.01)
        assertEquals("晴朗", successForecasts[0].description)
        assertEquals("01d", successForecasts[0].icon)
        
        verify { getWeeklyForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `loadWeeklyForecast should update uiState with Error when forecast fails`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        val errorMessage = "網路連線失敗"
        val exception = Exception(errorMessage)
        every { getWeeklyForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Error(exception))

        // Act
        viewModel.loadWeeklyForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecasts is Resource.Error)
        val errorForecasts = (uiState.forecasts as Resource.Error)
        assertEquals(errorMessage, errorForecasts.exception.message)
        
        verify { getWeeklyForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `loadWeeklyForecast should handle multiple state changes`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        val mockForecasts = listOf(
            DailyForecast(
                date = LocalDate.now(),
                tempMax = 28.0,
                tempMin = 20.0,
                description = "晴朗",
                icon = "01d",
                pop = 0.1
            ),
            DailyForecast(
                date = LocalDate.now().plusDays(1),
                tempMax = 26.0,
                tempMin = 18.0,
                description = "多雲",
                icon = "02d",
                pop = 0.3
            )
        )
        every { getWeeklyForecastUseCase(cityId, weatherUnit) } returns flowOf(
            Resource.Loading,
            Resource.Success(mockForecasts)
        )

        // Act
        viewModel.loadWeeklyForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecasts is Resource.Success)
        val successForecasts = (uiState.forecasts as Resource.Success).data
        assertEquals(2, successForecasts.size)
        
        verify { getWeeklyForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `refreshWeeklyForecast should call useCase refresh method`() = runTest {
        // Arrange
        val city = City(1L, "台北", "TW", 25.0330, 121.5654, true)
        val weatherUnit = WeatherUnit.Metric
        val mockForecasts = listOf(
            DailyForecast(
                date = LocalDate.now(),
                tempMax = 28.0,
                tempMin = 20.0,
                description = "晴朗",
                icon = "01d",
                pop = 0.1
            ),
            DailyForecast(
                date = LocalDate.now().plusDays(1),
                tempMax = 26.0,
                tempMin = 18.0,
                description = "多雲",
                icon = "02d",
                pop = 0.3
            )
        )
        coEvery { getWeeklyForecastUseCase.refresh(city, weatherUnit) } returns Result.Success(mockForecasts)

        // Act
        viewModel.refreshWeeklyForecast(city, weatherUnit)

        // Assert
        coVerify { getWeeklyForecastUseCase.refresh(city, weatherUnit) }
    }

    @Test
    fun `refreshWeeklyForecast should handle refresh failure`() = runTest {
        // Arrange
        val city = City(1L, "台北", "TW", 25.0330, 121.5654, true)
        val weatherUnit = WeatherUnit.Metric
        val errorMessage = "重新整理失敗"
        val exception = Exception(errorMessage)
        coEvery { getWeeklyForecastUseCase.refresh(city, weatherUnit) } returns Result.Error(exception)

        // Act
        viewModel.refreshWeeklyForecast(city, weatherUnit)

        // Assert
        coVerify { getWeeklyForecastUseCase.refresh(city, weatherUnit) }
    }

    @Test
    fun `loadWeeklyForecast should work with Imperial units`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Imperial
        val mockForecasts = listOf(
            DailyForecast(
                date = LocalDate.now(),
                tempMax = 82.4, // 28°C in Fahrenheit
                tempMin = 68.0, // 20°C in Fahrenheit
                description = "Sunny",
                icon = "01d",
                pop = 0.1
            ),
            DailyForecast(
                date = LocalDate.now().plusDays(1),
                tempMax = 78.8, // 26°C in Fahrenheit
                tempMin = 64.4, // 18°C in Fahrenheit
                description = "Partly Cloudy",
                icon = "02d",
                pop = 0.3
            )
        )
        every { getWeeklyForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Success(mockForecasts))

        // Act
        viewModel.loadWeeklyForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecasts is Resource.Success)
        val successForecasts = (uiState.forecasts as Resource.Success).data
        assertEquals(2, successForecasts.size)
        assertEquals(82.4, successForecasts[0].tempMax, 0.01)
        assertEquals(68.0, successForecasts[0].tempMin, 0.01)
        
        verify { getWeeklyForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `loadWeeklyForecast should handle empty forecast list`() = runTest {
        // Arrange
        val cityId = 1L
        val weatherUnit = WeatherUnit.Metric
        val emptyForecasts = emptyList<DailyForecast>()
        every { getWeeklyForecastUseCase(cityId, weatherUnit) } returns flowOf(Resource.Success(emptyForecasts))

        // Act
        viewModel.loadWeeklyForecast(cityId, weatherUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecasts is Resource.Success)
        val successForecasts = (uiState.forecasts as Resource.Success).data
        assertTrue(successForecasts.isEmpty())
        
        verify { getWeeklyForecastUseCase(cityId, weatherUnit) }
    }

    @Test
    fun `initial uiState should have Loading resource`() {
        // Assert
        val uiState = viewModel.uiState.value
        assertTrue(uiState.forecasts is Resource.Loading)
    }
}
