package com.adithya.carpooled.domain.repository

import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.Place
import kotlinx.coroutines.flow.StateFlow

interface JourneyRepository {
    fun observePlaces(): StateFlow<List<Place>>
    fun observeJourneys(): StateFlow<List<Journey>>
    suspend fun getPlace(id: String): Place?
    suspend fun getJourney(id: String): Journey?
    suspend fun publishJourney(journey: Journey): Result<Journey>
}
