package com.adithya.carpooled.feature.discover

import android.app.TimePickerDialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adithya.carpooled.BuildConfig
import com.adithya.carpooled.data.mock.AppRepositories
import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.JourneySearchFilter
import com.adithya.carpooled.domain.model.Place
import com.adithya.carpooled.domain.model.VehicleCategory
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val discoverViewModelFactory = viewModelFactory {
    initializer {
        DiscoverViewModel(AppRepositories.journeyRepository)
    }
}

private enum class DiscoverViewMode(val label: String) {
    MAP("Map"),
    LIST("List")
}

@Composable
fun DiscoverScreen(
    viewModel: DiscoverViewModel = viewModel(factory = discoverViewModelFactory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var viewMode by rememberSaveable { mutableStateOf(DiscoverViewMode.MAP) }
    var mapError by remember { mutableStateOf<String?>(null) }
    val mapStyleUrl = MapTilerConfiguration.styleUrl(BuildConfig.MAPTILER_API_KEY)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text("Discover", style = MaterialTheme.typography.headlineSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "Find a shared journey around Chennai",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = viewMode == DiscoverViewMode.MAP,
                onClick = { viewMode = DiscoverViewMode.MAP },
                label = { Text("Map") }
            )
            FilterChip(
                selected = viewMode == DiscoverViewMode.LIST,
                onClick = { viewMode = DiscoverViewMode.LIST },
                label = { Text("List") }
            )
        }

        Spacer(Modifier.height(12.dp))
        DiscoverFilters(
            places = state.places,
            filter = state.filter,
            onFilterChange = viewModel::updateFilter,
            onClear = viewModel::clearFilters
        )
        Spacer(Modifier.height(12.dp))

        when {
            state.isLoading -> LoadingState(Modifier.weight(1f))
            state.error != null -> MessageCard(
                title = "Journeys unavailable",
                message = state.error ?: "Journeys could not be loaded.",
                modifier = Modifier.weight(1f)
            )
            else -> {
                val selectedJourney = state.filteredJourneys.firstOrNull {
                    it.id == state.selectedJourneyId
                }
                Column(Modifier.weight(1f)) {
                    if (selectedJourney != null &&
                        (viewMode == DiscoverViewMode.LIST || mapStyleUrl != null)
                    ) {
                        JourneySummary(selectedJourney)
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        if (mapStyleUrl != null) {
                            MapLibreMapView(
                                journeys = state.filteredJourneys,
                                selectedJourneyId = state.selectedJourneyId,
                                visible = viewMode == DiscoverViewMode.MAP,
                                onJourneySelected = viewModel::selectJourney,
                                onMapError = { mapError = it },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (viewMode == DiscoverViewMode.MAP) {
                            if (mapStyleUrl == null) {
                                MapUnavailableState(
                                    message = "MapTiler tiles need a local API key. Select List above to see your filtered journeys."
                                )
                            } else {
                                mapError?.let { error ->
                                    MapErrorState(
                                        message = error,
                                        onShowList = { viewMode = DiscoverViewMode.LIST }
                                    )
                                }
                                MapLegend()
                                MapAttribution()
                            }
                            if (state.filteredJourneys.isEmpty()) {
                                MessageCard(
                                    title = "No journeys match",
                                    message = "Try adjusting or clearing your filters.",
                                    modifier = Modifier.align(Alignment.TopCenter)
                                )
                            }
                        } else if (state.filteredJourneys.isEmpty()) {
                            MessageCard(
                                title = "No journeys match",
                                message = "Try adjusting or clearing your filters."
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(state.filteredJourneys, key = Journey::id) { journey ->
                                    JourneyCard(
                                        journey = journey,
                                        selected = journey.id == state.selectedJourneyId,
                                        onClick = { viewModel.selectJourney(journey.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverFilters(
    places: List<Place>,
    filter: JourneySearchFilter,
    onFilterChange: (JourneySearchFilter) -> Unit,
    onClear: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlacePicker(
                    label = "From",
                    places = places,
                    selectedPlaceId = filter.originId,
                    modifier = Modifier.weight(1f),
                    onSelected = { onFilterChange(filter.copy(originId = it)) }
                )
                PlacePicker(
                    label = "To",
                    places = places,
                    selectedPlaceId = filter.destinationId,
                    modifier = Modifier.weight(1f),
                    onSelected = { onFilterChange(filter.copy(destinationId = it)) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = filter.vehicleCategory == null,
                    onClick = { onFilterChange(filter.copy(vehicleCategory = null)) },
                    label = { Text("Any vehicle") }
                )
                VehicleCategory.entries.forEach { category ->
                    FilterChip(
                        selected = filter.vehicleCategory == category,
                        onClick = {
                            onFilterChange(
                                filter.copy(
                                    vehicleCategory = category.takeUnless {
                                        filter.vehicleCategory == category
                                    }
                                )
                            )
                        },
                        label = { Text(category.displayLabel()) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("At least ${filter.minimumSeats} seat${if (filter.minimumSeats == 1) "" else "s"}")
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = {
                            onFilterChange(filter.copy(minimumSeats = (filter.minimumSeats - 1).coerceAtLeast(0)))
                        },
                        enabled = filter.minimumSeats > 0
                    ) { Text("−") }
                    Spacer(Modifier.width(4.dp))
                    OutlinedButton(
                        onClick = { onFilterChange(filter.copy(minimumSeats = filter.minimumSeats + 1)) }
                    ) { Text("+") }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TimeFilterButton(
                    filter = filter,
                    isStart = true,
                    onFilterChange = onFilterChange
                )
                TimeFilterButton(
                    filter = filter,
                    isStart = false,
                    onFilterChange = onFilterChange
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DateFilterButton(filter, onFilterChange)
                TextButton(onClick = onClear, enabled = filter != JourneySearchFilter()) {
                    Text("Clear")
                }
            }
        }
    }
}

@Composable
private fun TimeFilterButton(
    filter: JourneySearchFilter,
    isStart: Boolean,
    onFilterChange: (JourneySearchFilter) -> Unit
) {
    val context = LocalContext.current
    val zone = ZoneId.systemDefault()
    val selectedInstant = if (isStart) filter.departureFrom else filter.departureTo
    val selectedDate = filter.departureFrom?.atZone(zone)?.toLocalDate()
        ?: filter.departureTo?.atZone(zone)?.toLocalDate()
        ?: LocalDate.now(zone)
    val defaultTime = if (isStart) LocalTime.MIDNIGHT else LocalTime.of(23, 59)
    val selectedTime = selectedInstant?.atZone(zone)?.toLocalTime() ?: defaultTime
    val isUnbounded = selectedInstant == null ||
        (isStart && selectedTime == LocalTime.MIDNIGHT) ||
        (!isStart && selectedTime.hour == 23 && selectedTime.minute == 59)
    val label = when {
        isUnbounded && isStart -> "Any start time"
        isUnbounded -> "Any end time"
        isStart -> "After ${selectedTime.format(TIME_FORMAT)}"
        else -> "Before ${selectedTime.format(TIME_FORMAT)}"
    }

    OutlinedButton(
        onClick = {
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    val chosen = LocalDateTime.of(selectedDate, LocalTime.of(hour, minute))
                        .atZone(zone)
                        .toInstant()
                    val dayStart = selectedDate.atStartOfDay(zone).toInstant()
                    val dayEnd = selectedDate.plusDays(1)
                        .atStartOfDay(zone)
                        .toInstant()
                        .minusNanos(1)
                    val currentStart = filter.departureFrom ?: dayStart
                    val currentEnd = filter.departureTo ?: dayEnd
                    val nextStart = if (isStart) chosen else minOf(currentStart, chosen)
                    val nextEnd = if (isStart) maxOf(currentEnd, chosen) else chosen
                    onFilterChange(
                        filter.copy(
                            departureFrom = nextStart,
                            departureTo = nextEnd
                        )
                    )
                },
                selectedTime.hour,
                selectedTime.minute,
                false
            ).show()
        }
    ) {
        Text(label)
    }
}

@Composable
private fun PlacePicker(
    label: String,
    places: List<Place>,
    selectedPlaceId: String?,
    modifier: Modifier = Modifier,
    onSelected: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedPlace = places.firstOrNull { it.id == selectedPlaceId }
    Box(modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = selectedPlace?.name ?: "Any $label",
                maxLines = 1
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Any $label") },
                onClick = {
                    onSelected(null)
                    expanded = false
                }
            )
            places.forEach { place ->
                DropdownMenuItem(
                    text = { Text(place.name) },
                    onClick = {
                        onSelected(place.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DateFilterButton(
    filter: JourneySearchFilter,
    onFilterChange: (JourneySearchFilter) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val selectedDate = filter.departureFrom?.atZone(ZoneId.systemDefault())?.toLocalDate()
    OutlinedButton(onClick = { showPicker = true }) {
        Text(selectedDate?.format(DateTimeFormatter.ofPattern("MMM d")) ?: "Any date")
    }
    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                ?.atStartOfDay(ZoneOffset.UTC)
                ?.toInstant()
                ?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = pickerState.selectedDateMillis
                        if (millis != null) {
                            val day = LocalDate.ofEpochDay(millis / MILLIS_PER_DAY)
                            val start = day.atStartOfDay(ZoneId.systemDefault()).toInstant()
                            val end = day.plusDays(1)
                                .atStartOfDay(ZoneId.systemDefault())
                                .toInstant()
                                .minusNanos(1)
                            onFilterChange(filter.copy(departureFrom = start, departureTo = end))
                        }
                        showPicker = false
                    }
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun JourneyCard(
    journey: Journey,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        )
    ) {
        JourneyDetails(journey, Modifier.padding(14.dp))
    }
}

@Composable
private fun JourneySummary(journey: Journey) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        JourneyDetails(journey, Modifier.fillMaxWidth().padding(12.dp))
    }
}

@Composable
private fun JourneyDetails(journey: Journey, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            "${journey.origin.name} → ${journey.destination.name}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "${journey.departureAt.atZone(ZoneId.systemDefault()).format(JOURNEY_TIME_FORMAT)} · " +
                "${journey.availableSeats} seats · ${journey.vehicleCategory.displayLabel()}",
            style = MaterialTheme.typography.bodyMedium
        )
        journey.farePerSeat?.let {
            Text("₹$it per seat", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.size(36.dp))
    }
}

@Composable
private fun MessageCard(
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MapUnavailableState(
    message: String
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.padding(20.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Map unavailable", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MapErrorState(
    message: String,
    onShowList: () -> Unit
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(Modifier.padding(20.dp)) {
            Column(
                Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Map tiles unavailable", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "$message Journeys remain available in the list.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onShowList) { Text("View journeys as a list") }
            }
        }
    }
}

@Composable
private fun BoxScope.MapAttribution() {
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        )
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(
                onClick = { uriHandler.openUri(MapTilerConfiguration.MAPTILER_ATTRIBUTION_URL) }
            ) { Text(MapTilerConfiguration.ATTRIBUTION_MAPTILER) }
            TextButton(
                onClick = { uriHandler.openUri(MapTilerConfiguration.OPENSTREETMAP_ATTRIBUTION_URL) }
            ) { Text(MapTilerConfiguration.ATTRIBUTION_OPENSTREETMAP) }
        }
    }
}

@Composable
private fun BoxScope.MapLegend() {
    Card(
        modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LegendItem("Start", DiscoverMapColors.origin)
            LegendItem("Destination", DiscoverMapColors.destination)
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Canvas(
            Modifier
                .padding(end = 4.dp)
                .size(10.dp)
        ) {
            drawCircle(Color(color))
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

private const val MILLIS_PER_DAY = 86_400_000L
private val JOURNEY_TIME_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM d · h:mm a")
private val TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a")

private fun VehicleCategory.displayLabel(): String = when (this) {
    VehicleCategory.CAR -> "Car"
    VehicleCategory.BUS -> "Bus"
    VehicleCategory.VAN -> "Van"
    VehicleCategory.PROFESSIONAL_TAXI -> "Taxi"
}
