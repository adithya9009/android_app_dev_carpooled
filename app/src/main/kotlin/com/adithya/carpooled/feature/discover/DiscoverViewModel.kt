package com.adithya.carpooled.feature.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.JourneySearchFilter
import com.adithya.carpooled.domain.model.Place
import com.adithya.carpooled.domain.repository.JourneyRepository
import com.adithya.carpooled.domain.usecase.JourneySearch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class DiscoverUiState(
    val isLoading: Boolean = true,
    val places: List<Place> = emptyList(),
    val journeys: List<Journey> = emptyList(),
    val filter: JourneySearchFilter = JourneySearchFilter(),
    val selectedJourneyId: String? = null,
    val error: String? = null
) {
    val filteredJourneys: List<Journey>
        get() = JourneySearch.filter(journeys, filter)
}

class DiscoverViewModel(
    private val journeyRepository: JourneyRepository
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = mutableUiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    journeyRepository.observeJourneys(),
                    journeyRepository.observePlaces()
                ) { journeys, places -> journeys to places }
                    .catch { throwable ->
                        if (throwable is CancellationException) throw throwable
                        mutableUiState.value = mutableUiState.value.copy(
                            isLoading = false,
                            error = throwable.message ?: "Journeys could not be loaded."
                        )
                    }
                    .collect { (journeys, places) ->
                        val current = mutableUiState.value
                        val selectedJourneyId = current.selectedJourneyId?.takeIf { id ->
                            JourneySearch.filter(journeys, current.filter).any { it.id == id }
                        }
                        mutableUiState.value = current.copy(
                            isLoading = false,
                            journeys = journeys,
                            places = places,
                            selectedJourneyId = selectedJourneyId,
                            error = null
                        )
                    }
            } catch (throwable: CancellationException) {
                throw throwable
            } catch (throwable: Exception) {
                mutableUiState.value = mutableUiState.value.copy(
                    isLoading = false,
                    error = throwable.message ?: "Journeys could not be loaded."
                )
            }
        }
    }

    fun updateFilter(filter: JourneySearchFilter) {
        val current = mutableUiState.value
        val selectedJourneyId = current.selectedJourneyId?.takeIf { id ->
            JourneySearch.filter(current.journeys, filter).any { it.id == id }
        }
        mutableUiState.value = current.copy(
            filter = filter,
            selectedJourneyId = selectedJourneyId
        )
    }

    fun clearFilters() {
        mutableUiState.value = mutableUiState.value.copy(filter = JourneySearchFilter())
    }

    fun selectJourney(journeyId: String?) {
        mutableUiState.value = mutableUiState.value.copy(selectedJourneyId = journeyId)
    }
}
