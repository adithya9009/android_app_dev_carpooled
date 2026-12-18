package com.adithya.carpooled.domain.model

enum class VehicleCategory {
    CAR,
    BUS,
    VAN,
    PROFESSIONAL_TAXI
}

enum class JourneyStatus {
    PUBLISHED,
    CANCELLED,
    COMPLETED
}

enum class BookingRequestStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    CANCELLED
}

enum class DemoVerificationStatus {
    NOT_VERIFIED,
    DEMO_VERIFIED
}
