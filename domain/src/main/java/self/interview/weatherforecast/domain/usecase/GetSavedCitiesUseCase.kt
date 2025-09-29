package self.interview.weatherforecast.domain.usecase

import kotlinx.coroutines.flow.Flow
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.domain.repository.CityRepository
import javax.inject.Inject

class GetSavedCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    operator fun invoke(): Flow<List<City>> {
        return cityRepository.getSavedCities()
    }
}

