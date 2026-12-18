package com.adithya.carpooled.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Discover(
        route = "discover",
        label = "Discover",
        icon = Icons.Filled.Home
    ),
    Publish(
        route = "publish",
        label = "Publish",
        icon = Icons.Filled.Add
    ),
    MyJourneys(
        route = "my_journeys",
        label = "My Journeys",
        icon = Icons.Filled.Star
    ),
    Profile(
        route = "profile",
        label = "Profile",
        icon = Icons.Filled.Person
    )
}
