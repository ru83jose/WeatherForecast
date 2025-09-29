package self.interview.weatherforecast.domain.usecase

import self.interview.weatherforecast.core.common.Result
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.domain.repository.WeatherRepository
import javax.inject.Inject

class ToggleUnitsUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(weatherUnit: WeatherUnit): Result<Unit> {
        return weatherRepository.setUnits(weatherUnit)
    }
}
