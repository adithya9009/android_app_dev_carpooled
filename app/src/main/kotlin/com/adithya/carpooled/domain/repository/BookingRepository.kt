package com.adithya.carpooled.domain.repository

import com.adithya.carpooled.domain.model.BookingRequest
import com.adithya.carpooled.domain.model.BookingRequestStatus
import kotlinx.coroutines.flow.StateFlow
import java.time.Instant

interface BookingRepository {
    fun observeRequests(): StateFlow<List<BookingRequest>>
    suspend fun getRequest(id: String): BookingRequest?
    suspend fun createRequest(
        journeyId: String,
        riderId: String,
        requestedAt: Instant,
        requestId: String? = null
    ): Result<BookingRequest>
    suspend fun cancelRequest(requestId: String, riderId: String): Result<BookingRequest>
    suspend fun respondToRequest(
        requestId: String,
        publisherId: String,
        status: BookingRequestStatus
    ): Result<BookingRequest>
}
