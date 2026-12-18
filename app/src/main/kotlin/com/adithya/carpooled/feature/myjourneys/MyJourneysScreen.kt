package com.adithya.carpooled.feature.myjourneys

import androidx.compose.runtime.Composable
import com.adithya.carpooled.core.designsystem.components.PlaceholderScreen
import com.adithya.carpooled.core.designsystem.components.StatusCard

@Composable
fun MyJourneysScreen() {
    PlaceholderScreen(
        title = "My Journeys",
        description = "Review journeys you publish or join."
    ) {
        StatusCard(
            title = "No journeys",
            description = "Published journeys and join requests will appear here."
        )
    }
}
