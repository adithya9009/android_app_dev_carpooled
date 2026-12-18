package com.adithya.carpooled.feature.discover

import androidx.lifecycle.ViewModelStore
import com.adithya.carpooled.data.mock.DemoFixtures
import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.JourneySearchFilter
import com.adithya.carpooled.domain.model.Place
import com.adithya.carpooled.domain.repository.JourneyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModelTest {
    @Test
    fun repositoryFlowUpdatesAndFiltersAreSharedByMapAndListData() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeJourneyRepository(
            initialJourneys = DemoFixtures.journeys,
            initialPlaces = DemoFixtures.places
        )
        val viewModel = DiscoverViewModel(repository)
        val viewModelStore = ViewModelStore().apply { put("discover", viewModel) }
        try {
            runCurrent()
            assertFalse(viewModel.uiState.value.isLoading)
            assertEquals(DemoFixtures.journeys.size, viewModel.uiState.value.filteredJourneys.size)

            val selected = DemoFixtures.journeys.first()
            viewModel.selectJourney(selected.id)
            viewModel.updateFilter(JourneySearchFilter(vehicleCategory = selected.vehicleCategory))
            runCurrent()

            val filteredJourneys = viewModel.uiState.value.filteredJourneys
            val mapJourneyIds = DiscoverMapData.markersFor(filteredJourneys)
                .map(JourneyMapMarker::journeyId)
                .toSet()
            assertEquals(filteredJourneys.map(Journey::id).toSet(), mapJourneyIds)

            viewModel.updateFilter(
                JourneySearchFilter(
                    departureFrom = Instant.parse("2026-12-20T09:00:00Z"),
                    departureTo = Instant.parse("2026-12-20T10:00:00Z")
                )
            )
            assertEquals(
                listOf("journey-chromepet-velachery"),
                viewModel.uiState.value.filteredJourneys.map(Journey::id)
            )

            val replacement = DemoFixtures.journeys.take(1)
            repository.journeys.value = replacement
            runCurrent()
            assertEquals(replacement, viewModel.uiState.value.journeys)
            assertTrue(viewModel.uiState.value.filteredJourneys.isEmpty())
            viewModel.clearFilters()
            assertEquals(replacement, viewModel.uiState.value.filteredJourneys)

            viewModel.updateFilter(JourneySearchFilter(originId = "missing-place"))
            assertTrue(viewModel.uiState.value.filteredJourneys.isEmpty())
            assertEquals(null, viewModel.uiState.value.selectedJourneyId)
        } finally {
            viewModelStore.clear()
            Dispatchers.resetMain()
        }
    }

    private class FakeJourneyRepository(
        initialJourneys: List<Journey>,
        initialPlaces: List<Place>
    ) : JourneyRepository {
        val journeys = MutableStateFlow(initialJourneys)
        private val places = MutableStateFlow(initialPlaces)

        override fun observePlaces(): StateFlow<List<Place>> = places

        override fun observeJourneys(): StateFlow<List<Journey>> = journeys

        override suspend fun getPlace(id: String): Place? =
            places.value.firstOrNull { it.id == id }

        override suspend fun getJourney(id: String): Journey? =
            journeys.value.firstOrNull { it.id == id }

        override suspend fun publishJourney(journey: Journey): Result<Journey> {
            journeys.value = journeys.value + journey
            return Result.success(journey)
        }
    }
}
