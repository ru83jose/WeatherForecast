package self.interview.weatherforecast.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import self.interview.weatherforecast.data.repository.CityRepositoryImpl
import self.interview.weatherforecast.data.repository.WeatherRepositoryImpl
import self.interview.weatherforecast.domain.repository.CityRepository
import self.interview.weatherforecast.domain.repository.WeatherRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideContext(
        @ApplicationContext context: Context
    ): Context = context

    @Provides
    @Singleton
    fun provideWeatherRepository(
        weatherRepositoryImpl: WeatherRepositoryImpl
    ): WeatherRepository = weatherRepositoryImpl

    @Provides
    @Singleton
    fun provideCityRepository(
        cityRepositoryImpl: CityRepositoryImpl
    ): CityRepository = cityRepositoryImpl
}

