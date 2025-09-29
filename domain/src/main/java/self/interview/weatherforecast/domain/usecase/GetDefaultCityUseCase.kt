package self.interview.weatherforecast.domain.usecase

import kotlinx.coroutines.flow.Flow
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.domain.repository.CityRepository
import javax.inject.Inject

class GetDefaultCityUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    operator fun invoke(): Flow<City?> {
        return cityRepository.getDefaultCity()
    }
}

