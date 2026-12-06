package com.adithya.carpooled.domain.model

data class Place(
    val id: String,
    val name: String,
    val locality: String,
    val latitude: Double,
    val longitude: Double
)
