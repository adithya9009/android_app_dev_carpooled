package com.adithya.carpooled.feature.publish

import androidx.compose.runtime.Composable
import com.adithya.carpooled.core.designsystem.components.PlaceholderScreen
import com.adithya.carpooled.core.designsystem.components.StatusCard

@Composable
fun PublishScreen() {
    PlaceholderScreen(
        title = "Publish",
        description = "Create a shared journey and offer available seats."
    ) {
        StatusCard(
            title = "Publishing workspace",
            description = "The journey form and validation will be added in a later milestone."
        )
    }
}
