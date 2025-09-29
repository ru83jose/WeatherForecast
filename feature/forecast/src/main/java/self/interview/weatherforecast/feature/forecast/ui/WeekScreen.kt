package self.interview.weatherforecast.feature.forecast.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import self.interview.weatherforecast.core.model.domain.DailyForecast
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.common.*
import self.interview.weatherforecast.feature.forecast.R
import self.interview.weatherforecast.feature.forecast.viewmodel.WeekViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekScreen(
    cityId: Long,
    city: self.interview.weatherforecast.core.model.domain.City?,
    weatherUnit: WeatherUnit,
    onNavigateToCities: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WeekViewModel = hiltViewModel<WeekViewModel>()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(cityId, weatherUnit) {
        viewModel.loadWeeklyForecast(cityId, weatherUnit)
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
                    text = stringResource(R.string.weekly_forecast),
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

        when (val resource = uiState.forecasts) {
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
                    message = stringResource(R.string.loading_weekly_forecast_failed),
                    onRetry = { viewModel.loadWeeklyForecast(cityId, weatherUnit) }
                )
            }
            is Resource.Success -> {
                WeekContent(
                    forecasts = resource.data,
                    weatherUnit = weatherUnit
                )
            }
        }
    }
}

@Composable
private fun WeekContent(
    forecasts: List<DailyForecast>,
    weatherUnit: WeatherUnit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(forecasts, key = { forecast -> forecast.date }) { forecast ->
            DailyForecastCard(
                forecast = forecast,
                weatherUnit = weatherUnit
            )
        }
    }
}

@Composable
private fun DailyForecastCard(
    forecast: DailyForecast,
    weatherUnit: WeatherUnit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date and day
            Column {
                Text(
                    text = forecast.date.formatDate(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = forecast.date.formatDayOfWeek(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Weather icon and description
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Weather icon placeholder
                Text(
                    text = "🌤️",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = forecast.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Temperature range
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = stringResource(R.string.high_temp_format, forecast.tempMax.formatTemperature(weatherUnit)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.low_temp_format, forecast.tempMin.formatTemperature(weatherUnit)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Precipitation probability
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = forecast.pop.formatPop(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.precipitation_probability),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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

