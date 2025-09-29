package self.interview.weatherforecast.feature.forecast.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import self.interview.weatherforecast.core.model.domain.Resource
import self.interview.weatherforecast.core.model.domain.TodayForecast
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.common.*
import self.interview.weatherforecast.feature.forecast.R
import self.interview.weatherforecast.feature.forecast.viewmodel.TodayViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    cityId: Long,
    city: self.interview.weatherforecast.core.model.domain.City?,
    weatherUnit: WeatherUnit,
    onNavigateToCities: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel = hiltViewModel<TodayViewModel>()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(cityId, weatherUnit) {
        viewModel.loadTodayForecast(cityId, weatherUnit)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.today_weather),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (city != null) {
                    Text(
                        text = "${city.name}, ${city.country}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TextButton(onClick = onNavigateToCities) {
                Text(stringResource(R.string.cities_management))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val resource = uiState.forecast) {
            is Resource.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is Resource.Error -> {
                ErrorContent(
                    message = stringResource(R.string.loading_weather_data_failed),
                    onRetry = { viewModel.loadTodayForecast(cityId, weatherUnit) }
                )
            }
            is Resource.Success -> {
                TodayContent(
                    forecast = resource.data,
                    weatherUnit = weatherUnit
                )
            }
        }
    }
}

@Composable
private fun TodayContent(
    forecast: TodayForecast,
    weatherUnit: WeatherUnit
) {
    Column {
        // Main temperature
        Text(
            text = forecast.temp.formatTemperature(weatherUnit),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = stringResource(R.string.feels_like_format, forecast.feelsLike.formatTemperature(weatherUnit)),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = forecast.description,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Weather details
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.detailed_info),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeatherDetailItem(
                        label = stringResource(R.string.humidity),
                        value = forecast.humidity.formatHumidity()
                    )
                    WeatherDetailItem(
                        label = stringResource(R.string.wind_speed),
                        value = forecast.windSpeed.formatWindSpeed(weatherUnit)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeatherDetailItem(
                        label = stringResource(R.string.pressure),
                        value = forecast.pressure.formatPressure()
                    )
                    WeatherDetailItem(
                        label = stringResource(R.string.uv_index),
                        value = forecast.uvi?.formatUvi() ?: stringResource(R.string.not_available)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Hourly timeline
        if (forecast.timeline.isNotEmpty()) {
            Text(
                text = stringResource(R.string.today_timeline),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(forecast.timeline) { point ->
                    HourlyPointCard(point = point, weatherUnit = weatherUnit)
                }
            }
        }
    }
}

@Composable
private fun WeatherDetailItem(
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HourlyPointCard(
    point: self.interview.weatherforecast.core.model.domain.HourlyPoint,
    weatherUnit: WeatherUnit
) {
    Card(
        modifier = Modifier.width(80.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = point.time.formatTime(),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = point.temp.formatTemperature(weatherUnit),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = point.pop.formatPop(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

