package com.adithya.carpooled.domain.model

data class UserProfile(
    val id: String,
    val displayName: String,
    val avatarReference: String? = null,
    val demoVerificationStatus: DemoVerificationStatus
)
