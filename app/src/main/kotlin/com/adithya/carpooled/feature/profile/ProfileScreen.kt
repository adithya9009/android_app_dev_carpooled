package com.adithya.carpooled.feature.profile

import androidx.compose.runtime.Composable
import com.adithya.carpooled.core.designsystem.components.PlaceholderScreen
import com.adithya.carpooled.core.designsystem.components.StatusCard

@Composable
fun ProfileScreen() {
    PlaceholderScreen(
        title = "Profile",
        description = "Manage your demo profile and app preferences."
    ) {
        StatusCard(
            title = "Demo profile",
            description = "Demo accounts and preferences will be added in a later milestone."
        )
    }
}
