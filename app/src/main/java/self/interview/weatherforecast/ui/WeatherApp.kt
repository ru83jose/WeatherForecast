package self.interview.weatherforecast.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import self.interview.weatherforecast.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import self.interview.weatherforecast.feature.forecast.viewmodel.TodayViewModel
import self.interview.weatherforecast.feature.forecast.viewmodel.WeekViewModel
import self.interview.weatherforecast.core.model.domain.City
import self.interview.weatherforecast.core.model.domain.WeatherUnit
import self.interview.weatherforecast.core.model.domain.TimePeriod
import self.interview.weatherforecast.feature.cities.viewmodel.CitiesViewModel
import self.interview.weatherforecast.core.common.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherApp() {
    var showDrawer by remember { mutableStateOf(false) }
    var showCityManagement by remember { mutableStateOf(false) }
    val citiesViewModel: CitiesViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val allCities by citiesViewModel.allCities.collectAsState()
    val currentUnits by settingsViewModel.currentWeatherUnit.collectAsState()
    val selectedTimePeriod by settingsViewModel.selectedTimePeriod.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                },
                actions = {
                    IconButton(onClick = { showDrawer = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.settings_menu),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (allCities.isNotEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(allCities, key = { city -> city.id }) { city ->
                        WeatherCard(
                            city = city,
                            weatherUnit = currentUnits,
                            timePeriod = selectedTimePeriod
                        )
                    }
                }
            } else {
                // Show loading state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.current_no_city),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    // Settings Drawer
    if (showDrawer) {
        SettingsDrawer(
            currentWeatherUnit = currentUnits,
            selectedTimePeriod = selectedTimePeriod,
            onUnitsChange = { newUnits ->
                settingsViewModel.setUnits(newUnits)
            },
            onTimePeriodChange = { newTimePeriod ->
                settingsViewModel.setTimePeriod(newTimePeriod)
            },
            onManageCities = {
                showDrawer = false
                showCityManagement = true
            },
            onDismiss = { showDrawer = false }
        )
    }

    // City Management Dialog
    if (showCityManagement) {
        CityManagementDialog(
            citiesViewModel = citiesViewModel,
            onDismiss = { showCityManagement = false }
        )
    }
}

@Composable
private fun WeatherCard(
    city: City,
    weatherUnit: WeatherUnit,
    timePeriod: TimePeriod
) {
    // Create unique ViewModel instances for each city using city.id as key
    val todayViewModel: TodayViewModel = hiltViewModel(key = "today_${city.id}")
    val weekViewModel: WeekViewModel = hiltViewModel(key = "week_${city.id}")

    val todayState by todayViewModel.uiState.collectAsState()
    val weekState by weekViewModel.uiState.collectAsState()

    LaunchedEffect(city.id, weatherUnit, timePeriod) {
        when (timePeriod) {
            TimePeriod.Today -> {
                todayViewModel.loadTodayForecast(city.id, weatherUnit)
                // Trigger refresh to get new data with correct units
                todayViewModel.refreshTodayForecast(city, weatherUnit)
            }

            TimePeriod.Week -> {
                weekViewModel.loadWeeklyForecast(city.id, weatherUnit)
                // Trigger refresh to get new data with correct units
                weekViewModel.refreshWeeklyForecast(city, weatherUnit)
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // City header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = city.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = city.country,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = when (timePeriod) {
                        TimePeriod.Today -> stringResource(R.string.today_weather)
                        TimePeriod.Week -> stringResource(R.string.week_weather)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weather content
            when (timePeriod) {
                TimePeriod.Today -> {
                    when (val resource = todayState.forecast) {
                        is self.interview.weatherforecast.core.model.domain.Resource.Loading -> {
                            WeatherLoadingContent()
                        }

                        is self.interview.weatherforecast.core.model.domain.Resource.Error -> {
                            WeatherErrorContent()
                        }

                        is self.interview.weatherforecast.core.model.domain.Resource.Success -> {
                            TodayWeatherContent(
                                forecast = resource.data,
                                weatherUnit = weatherUnit
                            )
                        }
                    }
                }

                TimePeriod.Week -> {
                    when (val resource = weekState.forecasts) {
                        is self.interview.weatherforecast.core.model.domain.Resource.Loading -> {
                            WeatherLoadingContent()
                        }

                        is self.interview.weatherforecast.core.model.domain.Resource.Error -> {
                            WeatherErrorContent()
                        }

                        is self.interview.weatherforecast.core.model.domain.Resource.Success -> {
                            WeekWeatherContent(
                                forecasts = resource.data,
                                weatherUnit = weatherUnit
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherLoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.loading_weather),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun WeatherErrorContent() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.loading_fail),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun TodayWeatherContent(
    forecast: self.interview.weatherforecast.core.model.domain.TodayForecast,
    weatherUnit: WeatherUnit
) {
    Column {
        // Main temperature and description
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = forecast.temp.formatTemperature(weatherUnit),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${stringResource(R.string.feels_like)} ${
                        forecast.feelsLike.formatTemperature(
                            weatherUnit
                        )
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = forecast.description,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Weather details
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
            WeatherDetailItem(
                label = stringResource(R.string.pressure),
                value = forecast.pressure.formatPressure()
            )
        }
    }
}

@Composable
private fun WeekWeatherContent(
    forecasts: List<self.interview.weatherforecast.core.model.domain.DailyForecast>,
    weatherUnit: WeatherUnit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(forecasts.take(7), key = { forecast -> forecast.date }) { forecast ->
            DailyForecastCard(
                forecast = forecast,
                weatherUnit = weatherUnit
            )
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
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DailyForecastCard(
    forecast: self.interview.weatherforecast.core.model.domain.DailyForecast,
    weatherUnit: WeatherUnit
) {
    Card(
        modifier = Modifier
            .width(80.dp)
            .clip(RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = forecast.date.dayOfWeek.name.take(3),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = forecast.tempMax.formatTemperature(weatherUnit),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = forecast.tempMin.formatTemperature(weatherUnit),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = forecast.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsDrawer(
    currentWeatherUnit: WeatherUnit,
    selectedTimePeriod: TimePeriod,
    onUnitsChange: (WeatherUnit) -> Unit,
    onTimePeriodChange: (TimePeriod) -> Unit,
    onManageCities: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Manage Cities Option
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                onClick = onManageCities
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.manage_cities),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Time period selector
            Text(
                text = stringResource(R.string.time_period),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = {
                        onTimePeriodChange(TimePeriod.Today)
                    },
                    label = { Text(stringResource(R.string.today)) },
                    selected = selectedTimePeriod == TimePeriod.Today
                )
                FilterChip(
                    onClick = {
                        onTimePeriodChange(TimePeriod.Week)
                    },
                    label = { Text(stringResource(R.string.week)) },
                    selected = selectedTimePeriod == TimePeriod.Week
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Units selector
            Text(
                text = stringResource(R.string.temperature_units),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = {
                        onUnitsChange(WeatherUnit.Metric)
                    },
                    label = { Text(stringResource(R.string.celsius)) },
                    selected = currentWeatherUnit == WeatherUnit.Metric
                )
                FilterChip(
                    onClick = {
                        onUnitsChange(WeatherUnit.Imperial)
                    },
                    label = { Text(stringResource(R.string.fahrenheit)) },
                    selected = currentWeatherUnit == WeatherUnit.Imperial
                )
            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityManagementDialog(
    citiesViewModel: CitiesViewModel,
    onDismiss: () -> Unit
) {
    var showAddCityDialog by remember { mutableStateOf(false) }
    var showRemoveConfirmDialog by remember { mutableStateOf<City?>(null) }

    val allCities by citiesViewModel.allCities.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.city_management),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.close)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add City Button
            Button(
                onClick = { showAddCityDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.add_new_city))
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (allCities.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.current_no_city),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allCities, key = { city -> city.id }) { city ->
                        CityItem(
                            city = city,
                            onRemove = { showRemoveConfirmDialog = city }
                        )
                    }
                }
            }
        }
    }

    // Add City Dialog
    if (showAddCityDialog) {
        AddCityDialog(
            citiesViewModel = citiesViewModel,
            onDismiss = { showAddCityDialog = false }
        )
    }

    // Remove Confirmation Dialog
    showRemoveConfirmDialog?.let { city ->
        AlertDialog(
            onDismissRequest = { showRemoveConfirmDialog = null },
            title = { Text(stringResource(R.string.confirm_remove_city)) },
            text = { Text("確定要移除 ${city.name} 嗎？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        citiesViewModel.removeCity(city.id)
                        showRemoveConfirmDialog = null
                    }
                ) {
                    Text(stringResource(R.string.yes))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRemoveConfirmDialog = null }
                ) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }
}

@Composable
private fun CityItem(
    city: City,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = city.country,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onRemove
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.remove_city),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCityDialog(
    citiesViewModel: CitiesViewModel,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val searchResults by citiesViewModel.searchResults.collectAsState()
    val isSearching by citiesViewModel.isSearching.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_new_city)) },
        text = {
            Column {
                // Search Bar with Search Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(stringResource(R.string.search_city)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (searchQuery.isNotEmpty()) {
                                citiesViewModel.searchCities(searchQuery)
                            }
                        },
                        enabled = searchQuery.isNotEmpty() && !isSearching
                    ) {
                        Text(stringResource(R.string.search))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isSearching) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.searching_city),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                } else if (searchResults.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.height(200.dp)
                    ) {
                        items(searchResults.take(5), key = { city -> city.id }) { city ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = {
                                    citiesViewModel.addCity(city)
                                    citiesViewModel.clearSearchResults()
                                    onDismiss()
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = city.country,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    )
}