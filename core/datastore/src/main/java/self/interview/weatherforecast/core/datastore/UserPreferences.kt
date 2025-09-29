package self.interview.weatherforecast.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.model.domain.TimePeriod
import self.interview.weatherforecast.core.model.domain.City
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    private val context: Context
) {
    private val dataStore = context.dataStore

    private object Keys {
        val DEFAULT_CITY_ID = longPreferencesKey("default_city_id")
        val UNITS_IS_METRIC = booleanPreferencesKey("units_is_metric")
        val TIME_PERIOD_IS_TODAY = booleanPreferencesKey("time_period_is_today")
        val SAVED_CITIES = stringPreferencesKey("saved_cities")
    }
    
    private val json = Json { ignoreUnknownKeys = true }

    val defaultCityId: Flow<Long?> = dataStore.data.map { preferences ->
        preferences[Keys.DEFAULT_CITY_ID]
    }

    val weatherUnit: Flow<WeatherUnit> = dataStore.data.map { preferences ->
        val isMetric = preferences[Keys.UNITS_IS_METRIC] ?: true
        if (isMetric) WeatherUnit.Metric else WeatherUnit.Imperial
    }

    val timePeriod: Flow<TimePeriod> = dataStore.data.map { preferences ->
        val isToday = preferences[Keys.TIME_PERIOD_IS_TODAY] ?: true
        if (isToday) TimePeriod.Today else TimePeriod.Week
    }
    
    val savedCities: Flow<List<City>> = dataStore.data.map { preferences ->
        val citiesJson = preferences[Keys.SAVED_CITIES]
        if (citiesJson != null) {
            try {
                json.decodeFromString<List<City>>(citiesJson)
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    suspend fun setDefaultCityId(cityId: Long) {
        dataStore.edit { preferences ->
            preferences[Keys.DEFAULT_CITY_ID] = cityId
        }
    }

    suspend fun setUnits(weatherUnit: WeatherUnit) {
        dataStore.edit { preferences ->
            preferences[Keys.UNITS_IS_METRIC] = weatherUnit == WeatherUnit.Metric
        }
    }

    suspend fun setTimePeriod(timePeriod: TimePeriod) {
        dataStore.edit { preferences ->
            preferences[Keys.TIME_PERIOD_IS_TODAY] = timePeriod == TimePeriod.Today
        }
    }

    suspend fun clearDefaultCity() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.DEFAULT_CITY_ID)
        }
    }
    
    suspend fun saveCities(cities: List<City>) {
        dataStore.edit { preferences ->
            val citiesJson = json.encodeToString(cities)
            preferences[Keys.SAVED_CITIES] = citiesJson
        }
    }
    
    suspend fun clearCities() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.SAVED_CITIES)
        }
    }
}

