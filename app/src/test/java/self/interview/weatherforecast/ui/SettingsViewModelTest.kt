package self.interview.weatherforecast.ui

import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import self.interview.weatherforecast.core.datastore.UserPreferences
import self.interview.weatherforecast.core.model.domain.TimePeriod
import self.interview.weatherforecast.core.model.domain.WeatherUnit

@ExperimentalCoroutinesApi
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val userPreferences = mockk<UserPreferences>()

    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        // 設置默認的 mock 行為
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs
        viewModel = SettingsViewModel(userPreferences = userPreferences)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }

    @Test
    fun `initial state should have default values`() = runTest {
        // Act
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(WeatherUnit.Metric, viewModel.currentWeatherUnit.value)
        assertEquals(TimePeriod.Today, viewModel.selectedTimePeriod.value)
        
        verify { userPreferences.weatherUnit }
        verify { userPreferences.timePeriod }
    }

    @Test
    fun `setUnits should update currentWeatherUnit and call userPreferences`() = runTest {
        // Arrange
        val newUnit = WeatherUnit.Imperial
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(newUnit) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs

        // Act
        viewModel.setUnits(newUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(newUnit, viewModel.currentWeatherUnit.value)
        coVerify { userPreferences.setUnits(newUnit) }
    }

    @Test
    fun `setUnits should work with Metric units`() = runTest {
        // Arrange
        val metricUnit = WeatherUnit.Metric
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Imperial)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(metricUnit) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs

        // Act
        viewModel.setUnits(metricUnit)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(metricUnit, viewModel.currentWeatherUnit.value)
        coVerify { userPreferences.setUnits(metricUnit) }
    }

    @Test
    fun `setTimePeriod should update selectedTimePeriod and call userPreferences`() = runTest {
        // Arrange
        val newTimePeriod = TimePeriod.Week
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(newTimePeriod) } just Runs

        // Act
        viewModel.setTimePeriod(newTimePeriod)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(newTimePeriod, viewModel.selectedTimePeriod.value)
        coVerify { userPreferences.setTimePeriod(newTimePeriod) }
    }

    @Test
    fun `setTimePeriod should work with Today period`() = runTest {
        // Arrange
        val todayPeriod = TimePeriod.Today
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Week)
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(todayPeriod) } just Runs

        // Act
        viewModel.setTimePeriod(todayPeriod)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(todayPeriod, viewModel.selectedTimePeriod.value)
        coVerify { userPreferences.setTimePeriod(todayPeriod) }
    }

    @Test
    fun `should observe weatherUnit changes from UserPreferences`() = runTest {
        // Arrange
        every { userPreferences.weatherUnit } returns flowOf(
            WeatherUnit.Metric,
            WeatherUnit.Imperial
        )
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs

        // Act
        val testViewModel = SettingsViewModel(userPreferences)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(WeatherUnit.Imperial, testViewModel.currentWeatherUnit.value)
        verify { userPreferences.weatherUnit }
    }

    @Test
    fun `should observe timePeriod changes from UserPreferences`() = runTest {
        // Arrange
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(
            TimePeriod.Today,
            TimePeriod.Week
        )
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs

        // Act
        val testViewModel = SettingsViewModel(userPreferences)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(TimePeriod.Week, testViewModel.selectedTimePeriod.value)
        verify { userPreferences.timePeriod }
    }

    @Test
    fun `should handle multiple setUnits calls`() = runTest {
        // Arrange
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs

        // Act
        viewModel.setUnits(WeatherUnit.Metric)
        viewModel.setUnits(WeatherUnit.Imperial)
        viewModel.setUnits(WeatherUnit.Metric)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(WeatherUnit.Metric, viewModel.currentWeatherUnit.value)
        coVerify(exactly = 3) { userPreferences.setUnits(any()) }
    }

    @Test
    fun `should handle multiple setTimePeriod calls`() = runTest {
        // Arrange
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs

        // Act
        viewModel.setTimePeriod(TimePeriod.Today)
        viewModel.setTimePeriod(TimePeriod.Week)
        viewModel.setTimePeriod(TimePeriod.Today)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(TimePeriod.Today, viewModel.selectedTimePeriod.value)
        coVerify(exactly = 3) { userPreferences.setTimePeriod(any()) }
    }

    @Test
    fun `should maintain state consistency when switching between units`() = runTest {
        // Arrange
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs

        // Act
        viewModel.setUnits(WeatherUnit.Imperial)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val imperialState = viewModel.currentWeatherUnit.value
        
        viewModel.setUnits(WeatherUnit.Metric)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val metricState = viewModel.currentWeatherUnit.value

        // Assert
        assertEquals(WeatherUnit.Imperial, imperialState)
        assertEquals(WeatherUnit.Metric, metricState)
        coVerify { userPreferences.setUnits(WeatherUnit.Imperial) }
        coVerify { userPreferences.setUnits(WeatherUnit.Metric) }
    }

    @Test
    fun `should maintain state consistency when switching between time periods`() = runTest {
        // Arrange
        every { userPreferences.weatherUnit } returns flowOf(WeatherUnit.Metric)
        every { userPreferences.timePeriod } returns flowOf(TimePeriod.Today)
        coEvery { userPreferences.setUnits(any()) } just Runs
        coEvery { userPreferences.setTimePeriod(any()) } just Runs

        // Act
        viewModel.setTimePeriod(TimePeriod.Week)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val weekState = viewModel.selectedTimePeriod.value
        
        viewModel.setTimePeriod(TimePeriod.Today)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val todayState = viewModel.selectedTimePeriod.value

        // Assert
        assertEquals(TimePeriod.Week, weekState)
        assertEquals(TimePeriod.Today, todayState)
        coVerify { userPreferences.setTimePeriod(TimePeriod.Week) }
        coVerify { userPreferences.setTimePeriod(TimePeriod.Today) }
    }
}
