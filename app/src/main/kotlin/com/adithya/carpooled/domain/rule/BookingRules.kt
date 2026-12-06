package com.adithya.carpooled.domain.rule

import com.adithya.carpooled.domain.model.BookingRequest
import com.adithya.carpooled.domain.model.BookingRequestStatus
import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.JourneyStatus

object BookingRules {
    fun canCreateRequest(
        journey: Journey,
        riderId: String,
        existingRequests: List<BookingRequest>
    ): String? {
        if (journey.status != JourneyStatus.PUBLISHED) {
            return "Journey is not published"
        }
        if (journey.publisherId == riderId) {
            return "Publisher cannot request their own journey"
        }
        if (journey.availableSeats <= 0) {
            return "Journey has no available seats"
        }
        val duplicate = existingRequests.any {
            it.journeyId == journey.id &&
                it.riderId == riderId &&
                (
                    it.status == BookingRequestStatus.PENDING ||
                        it.status == BookingRequestStatus.ACCEPTED
                    )
        }
        if (duplicate) {
            return "An active request already exists"
        }
        val acceptedCount = existingRequests.count {
            it.journeyId == journey.id && it.status == BookingRequestStatus.ACCEPTED
        }
        if (acceptedCount >= journey.seatCapacity) {
            return "Journey seat capacity is full"
        }
        return null
    }

    fun canCancel(request: BookingRequest, riderId: String): String? {
        if (request.riderId != riderId) {
            return "Only the requesting rider can cancel this request"
        }
        if (request.status != BookingRequestStatus.PENDING) {
            return "Only pending requests can be cancelled"
        }
        return null
    }

    fun canRespond(
        request: BookingRequest,
        journey: Journey,
        publisherId: String,
        status: BookingRequestStatus,
        existingRequests: List<BookingRequest>
    ): String? {
        if (journey.publisherId != publisherId) {
            return "Only the publisher can respond"
        }
        if (request.status != BookingRequestStatus.PENDING) {
            return "Only pending requests can receive a response"
        }
        if (status != BookingRequestStatus.ACCEPTED &&
            status != BookingRequestStatus.DECLINED
        ) {
            return "Response must be accepted or declined"
        }
        if (status == BookingRequestStatus.ACCEPTED) {
            val acceptedCount = existingRequests.count {
                it.journeyId == journey.id &&
                    it.status == BookingRequestStatus.ACCEPTED
            }
            if (acceptedCount >= journey.seatCapacity) {
                return "Journey seat capacity is full"
            }
            if (journey.availableSeats <= 0) {
                return "Journey has no available seats"
            }
        }
        return null
    }
}
