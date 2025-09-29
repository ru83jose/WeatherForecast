package self.interview.weatherforecast.domain.usecase

import self.interview.weatherforecast.core.common.Result
import self.interview.weatherforecast.domain.repository.CityRepository
import javax.inject.Inject

class SetDefaultCityUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    suspend operator fun invoke(cityId: Long): Result<Unit> {
        return cityRepository.setDefaultCity(cityId)
    }
}

