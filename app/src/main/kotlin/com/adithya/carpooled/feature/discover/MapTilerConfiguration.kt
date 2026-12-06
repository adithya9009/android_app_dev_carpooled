package com.adithya.carpooled.feature.discover

import android.net.Uri

object MapTilerConfiguration {
    const val ATTRIBUTION_MAPTILER = "© MapTiler"
    const val ATTRIBUTION_OPENSTREETMAP = "© OpenStreetMap contributors"
    const val MAPTILER_ATTRIBUTION_URL = "https://www.maptiler.com/copyright/"
    const val OPENSTREETMAP_ATTRIBUTION_URL = "https://www.openstreetmap.org/copyright"

    fun styleUrl(apiKey: String): String? {
        val key = apiKey.trim()
        if (key.isEmpty()) return null
        return Uri.parse("https://api.maptiler.com/maps/streets-v4/style.json")
            .buildUpon()
            .appendQueryParameter("key", key)
            .build()
            .toString()
    }
}
