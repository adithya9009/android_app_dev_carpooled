package com.adithya.carpooled.feature.discover

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSavedStateRegistryOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.adithya.carpooled.data.mock.DemoFixtures
import com.adithya.carpooled.domain.model.Journey
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Icon
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.util.IdentityHashMap

@Composable
fun MapLibreMapView(
    journeys: List<Journey>,
    selectedJourneyId: String?,
    visible: Boolean,
    onJourneySelected: (String) -> Unit,
    onMapError: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val savedStateRegistry = LocalSavedStateRegistryOwner.current.savedStateRegistry
    val restoredState = remember(savedStateRegistry) {
        savedStateRegistry.consumeRestoredStateForKey(MAP_VIEW_STATE_KEY)
    }
    val latestJourneys by rememberUpdatedState(journeys)
    val latestSelectedJourneyId by rememberUpdatedState(selectedJourneyId)
    val latestOnJourneySelected by rememberUpdatedState(onJourneySelected)
    val latestOnMapError by rememberUpdatedState(onMapError)
    val mapView = remember(context) {
        MapLibre.getInstance(context.applicationContext)
        MapView(context).apply {
            onCreate(restoredState)
        }
    }
    var mapLibreMap by remember(mapView) { mutableStateOf<MapLibreMap?>(null) }
    var styleIsLoaded by remember(mapView) { mutableStateOf(false) }
    var disposed by remember(mapView) { mutableStateOf(false) }
    var lastCameraSelection by remember(mapView) { mutableStateOf<String?>(null) }
    val markerIcons = remember(context) {
        MarkerIcons(
            origin = markerIcon(context, DiscoverMapColors.origin),
            destination = markerIcon(context, DiscoverMapColors.destination)
        )
    }
    val markerByAnnotation = remember(mapView) { IdentityHashMap<Marker, JourneyMapMarker>() }
    val markerAnnotations = remember(mapView) { mutableListOf<Marker>() }
    val lifecycleController = remember(mapView) {
        MapViewLifecycleController(mapView, lifecycleOwner.lifecycle.currentState)
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier.fillMaxSize(),
        update = { it.visibility = if (visible) View.VISIBLE else View.INVISIBLE }
    )

    DisposableEffect(mapView, lifecycleOwner, savedStateRegistry, markerIcons) {
        val provider = androidx.savedstate.SavedStateRegistry.SavedStateProvider {
            Bundle().also(mapView::onSaveInstanceState)
        }
        savedStateRegistry.registerSavedStateProvider(MAP_VIEW_STATE_KEY, provider)
        val lifecycleObserver = LifecycleEventObserver { source, _ ->
            lifecycleController.updateHostState(source.lifecycle.currentState)
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        lifecycleController.setVisible(visible)

        val lowMemoryCallback = object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) = Unit
            override fun onLowMemory() = mapView.onLowMemory()
            override fun onTrimMemory(level: Int) = Unit
        }
        context.applicationContext.registerComponentCallbacks(lowMemoryCallback)

        mapView.addOnDidFailLoadingMapListener { message ->
            if (!disposed) {
                val error = message.ifBlank { "Map tiles could not be loaded." }
                latestOnMapError(error)
            }
        }
        mapView.getMapAsync { map ->
            if (disposed) return@getMapAsync
            mapLibreMap = map
            map.setPrefetchZoomDelta(0)
            map.cameraPosition = CameraPosition.Builder()
                .target(chennaiCenter())
                .zoom(11.0)
                .build()
            map.setOnMarkerClickListener { marker ->
                markerByAnnotation[marker]?.let { latestOnJourneySelected(it.journeyId) }
                true
            }
            val styleUrl = MapTilerConfiguration.styleUrl(
                com.adithya.carpooled.BuildConfig.MAPTILER_API_KEY
            )
            if (styleUrl == null) {
                val error = "Add a MapTiler API key to enable map tiles."
                latestOnMapError(error)
            } else {
                map.setStyle(styleUrl, Style.OnStyleLoaded {
                    if (disposed) return@OnStyleLoaded
                    styleIsLoaded = true
                    latestOnMapError(null)
                })
            }
        }

        onDispose {
            disposed = true
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            savedStateRegistry.unregisterSavedStateProvider(MAP_VIEW_STATE_KEY)
            context.applicationContext.unregisterComponentCallbacks(lowMemoryCallback)
            lifecycleController.destroy()
        }
    }

    SideEffect {
        lifecycleController.setVisible(visible)
        val map = mapLibreMap
        if (styleIsLoaded && map != null) {
            updateMapMarkers(
                map = map,
                journeys = latestJourneys,
                markerIcons = markerIcons,
                markerAnnotations = markerAnnotations,
                markerByAnnotation = markerByAnnotation
            )
            if (visible && latestSelectedJourneyId != lastCameraSelection) {
                val selected = latestJourneys.firstOrNull { it.id == latestSelectedJourneyId }
                val origin = selected?.let { journey ->
                    DiscoverMapData.markersFor(listOf(journey))
                        .firstOrNull { it.endpoint == JourneyEndpoint.ORIGIN }
                }
                if (origin != null) {
                    map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(origin.latitude, origin.longitude),
                            12.0
                        )
                    )
                }
                lastCameraSelection = latestSelectedJourneyId
            }
        }
    }
}

private const val MAP_VIEW_STATE_KEY = "carpooled.discover.map_view"

private data class MarkerIcons(
    val origin: Icon,
    val destination: Icon
)

private fun markerIcon(context: Context, color: Int): Icon {
    val density = context.resources.displayMetrics.density
    val size = (28 * density).toInt().coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    Canvas(bitmap).apply {
        paint.color = android.graphics.Color.WHITE
        drawCircle(size / 2f, size / 2f, size / 2f, paint)
        paint.color = color
        drawCircle(size / 2f, size / 2f, size / 2f - 2 * density, paint)
    }
    return IconFactory.getInstance(context).fromBitmap(bitmap)
}

private fun updateMapMarkers(
    map: MapLibreMap,
    journeys: List<Journey>,
    markerIcons: MarkerIcons,
    markerAnnotations: MutableList<Marker>,
    markerByAnnotation: IdentityHashMap<Marker, JourneyMapMarker>
) {
    val mappedMarkers = DiscoverMapData.markersFor(journeys)
    val currentMarkers = markerByAnnotation.values.toList()
    if (mappedMarkers != currentMarkers) {
        markerAnnotations.forEach(map::removeMarker)
        markerAnnotations.clear()
        markerByAnnotation.clear()
        mappedMarkers.forEach { markerData ->
            val icon = when (markerData.endpoint) {
                JourneyEndpoint.ORIGIN -> markerIcons.origin
                JourneyEndpoint.DESTINATION -> markerIcons.destination
            }
            val marker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(markerData.latitude, markerData.longitude))
                    .title(markerData.journeyId)
                    .snippet("${markerData.endpoint.name.lowercase().replaceFirstChar(Char::uppercase)}: ${markerData.placeName}")
                    .icon(icon)
            )
            markerAnnotations += marker
            markerByAnnotation[marker] = markerData
        }
    }

}

private fun chennaiCenter(): LatLng {
    val places = DemoFixtures.places
    return LatLng(
        places.map { it.latitude }.average(),
        places.map { it.longitude }.average()
    )
}

private class MapViewLifecycleController(
    private val mapView: MapView,
    initialHostState: Lifecycle.State
) {
    private var hostStarted = initialHostState.isAtLeast(Lifecycle.State.STARTED)
    private var hostResumed = initialHostState.isAtLeast(Lifecycle.State.RESUMED)
    private var visible = true
    private var started = false
    private var resumed = false
    private var destroyed = false

    fun updateHostState(state: Lifecycle.State) {
        hostStarted = state.isAtLeast(Lifecycle.State.STARTED)
        hostResumed = state.isAtLeast(Lifecycle.State.RESUMED)
        synchronize()
    }

    fun setVisible(visible: Boolean) {
        this.visible = visible
        synchronize()
    }

    fun destroy() {
        if (destroyed) return
        visible = false
        hostStarted = false
        hostResumed = false
        synchronize()
        mapView.onDestroy()
        destroyed = true
    }

    private fun synchronize() {
        if (destroyed) return
        val shouldStart = hostStarted && visible
        val shouldResume = hostResumed && visible
        if (resumed && !shouldResume) {
            mapView.onPause()
            resumed = false
        }
        if (started && !shouldStart) {
            mapView.onStop()
            started = false
        }
        if (!started && shouldStart) {
            mapView.onStart()
            started = true
        }
        if (!resumed && shouldResume && started) {
            mapView.onResume()
            resumed = true
        }
    }
}
