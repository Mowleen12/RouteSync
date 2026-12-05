package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.location.RouteDirectionsRepository
import com.example.model.GeoPoint
import com.example.model.RouteStop
import com.example.model.ShortestPathSummary
import com.example.model.StopState
import com.example.ui.theme.BorderGrey
import com.example.ui.theme.Coral
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.Graphite
import com.example.ui.theme.LightSage
import com.example.ui.theme.OnSurfaceMuted
import com.example.ui.theme.PureWhite
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.module.http.HttpRequestUtil
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

private const val COMPLETED_SOURCE_ID = "routesync-completed-source"
private const val COMPLETED_LAYER_ID = "routesync-completed-layer"
private const val SHORTEST_SOURCE_ID = "routesync-shortest-source"
private const val SHORTEST_CASING_LAYER_ID = "routesync-shortest-casing-layer"
private const val SHORTEST_CORE_LAYER_ID = "routesync-shortest-core-layer"
private const val STOPS_SOURCE_ID = "routesync-stops-source"
private const val STOPS_LAYER_ID = "routesync-stops-layer"
private const val BUS_SOURCE_ID = "routesync-bus-source"
private const val BUS_LAYER_ID = "routesync-bus-layer"
private const val BUS_ICON_ID = "routesync-bus-icon"

private const val LOCAL_URBAN_FALLBACK_STYLE_JSON = """
{
  "version": 8,
  "name": "RouteSync Urban Ivory",
  "sources": {},
  "layers": [
    {
      "id": "background",
      "type": "background",
      "paint": {
        "background-color": "#ECEEE5"
      }
    }
  ]
}
"""

object OlaMapInitializer {
    @Volatile
    private var initialized = false

    @Volatile
    private var available = false

    fun ensureInitialized(context: Context): Boolean {
        if (initialized) return available
        synchronized(this) {
            if (!initialized) {
                val appContext = context.applicationContext
                available = runCatching {
                    MapLibre.getInstance(appContext)
                }.isSuccess
                if (available) {
                    runCatching {
                        HttpRequestUtil.setOkHttpClient(RouteDirectionsRepository.olaHttpClient)
                    }
                }
                initialized = true
            }
        }
        return available
    }
}

fun launchOlaMapsShortestRouteNavigation(
    context: Context,
    busLocation: GeoPoint,
    stops: List<RouteStop>,
) {
    val destination = stops.lastOrNull { it.state == StopState.DESTINATION }
        ?: stops.lastOrNull()
        ?: return
    val waypoints = stops.filter {
        it.id != destination.id &&
            it.state != StopState.COMPLETED &&
            it.state != StopState.SKIPPED
    }

    val olaWebUrl = Uri.parse("https://maps.olakrutrim.com/directions").buildUpon()
        .appendQueryParameter("origin", "${busLocation.latitude},${busLocation.longitude}")
        .appendQueryParameter("destination", "${destination.latitude},${destination.longitude}")
        .apply {
            if (waypoints.isNotEmpty()) {
                appendQueryParameter(
                    "waypoints",
                    waypoints.joinToString("|") { "${it.latitude},${it.longitude}" },
                )
            }
        }
        .build()

    val olaAppIntent = Intent(Intent.ACTION_VIEW, olaWebUrl).apply {
        setPackage("com.ola.maps")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val geoFallbackUri = Uri.parse(
        "geo:${destination.latitude},${destination.longitude}?q=${destination.latitude},${destination.longitude}(${Uri.encode(destination.name)})",
    )
    val geoFallbackIntent = Intent(Intent.ACTION_VIEW, geoFallbackUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val browserFallbackIntent = Intent(Intent.ACTION_VIEW, olaWebUrl).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    runCatching { context.startActivity(olaAppIntent) }
        .onFailure {
            runCatching { context.startActivity(geoFallbackIntent) }
                .onFailure { runCatching { context.startActivity(browserFallbackIntent) } }
        }
}

@Composable
fun RouteSyncOlaMap(
    busLocation: GeoPoint,
    stops: List<RouteStop>,
    shortestPath: ShortestPathSummary,
    vehicleNumber: String,
    driverName: String,
    locationGranted: Boolean,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    showTraffic: Boolean = false,
    isCompactPreview: Boolean = false,
    recenterTrigger: Int = 0,
    onStopClick: ((RouteStop) -> Unit)? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hasValidKey = remember { RouteDirectionsRepository.hasValidOlaMapsApiKey() }
    var useOfflineVectorView by remember { mutableStateOf(false) }
    var olaTileLoadFailed by remember { mutableStateOf(false) }
    var selectedStop by remember { mutableStateOf<RouteStop?>(null) }

    // Ensure MapLibre context is initialized BEFORE configuring HttpRequestUtil
    val isMapLibreAvailable = remember(context) {
        OlaMapInitializer.ensureInitialized(context)
    }

    if (!isMapLibreAvailable || useOfflineVectorView) {
        Box(modifier = modifier.fillMaxSize()) {
            RouteSyncUrbanMapCanvas(
                isFullMap = !isCompactPreview,
                busProgressFraction = 0.65f,
            )
            if (!isCompactPreview && isMapLibreAvailable) {
                Surface(
                    onClick = { useOfflineVectorView = false },
                    shape = RoundedCornerShape(9999.dp),
                    color = PureWhite.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 74.dp, start = 16.dp, end = 16.dp),
                ) {
                    Text(
                        text = "Vector Route View • Tap to switch to Ola Maps",
                        style = MaterialTheme.typography.labelSmall,
                        color = Graphite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
        return
    }

    val latestStops by rememberUpdatedState(stops)
    val latestBusLocation by rememberUpdatedState(busLocation)
    val latestShortestPath by rememberUpdatedState(shortestPath)
    val latestOnStopClick by rememberUpdatedState(onStopClick)

    val mapView = remember(context) {
        MapView(context).apply {
            onCreate(null)
        }
    }

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var loadedStyle by remember { mutableStateOf<Style?>(null) }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching {
                mapView.onPause()
                mapView.onStop()
                mapView.onDestroy()
            }
        }
    }

    DisposableEffect(mapView) {
        val failListener = MapView.OnDidFailLoadingMapListener {
            olaTileLoadFailed = true
            mapLibreMap?.setStyle(Style.Builder().fromJson(LOCAL_URBAN_FALLBACK_STYLE_JSON)) { style ->
                loadedStyle = style
            }
        }
        mapView.addOnDidFailLoadingMapListener(failListener)
        onDispose {
            mapView.removeOnDidFailLoadingMapListener(failListener)
        }
    }

    val useRemoteOlaStyle = hasValidKey && !shortestPath.isMapsAuthDenied && !olaTileLoadFailed

    LaunchedEffect(mapLibreMap, useRemoteOlaStyle) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val styleBuilder = if (useRemoteOlaStyle) {
            Style.Builder().fromUri(RouteDirectionsRepository.olaStyleUrl())
        } else {
            Style.Builder().fromJson(LOCAL_URBAN_FALLBACK_STYLE_JSON)
        }
        map.setStyle(styleBuilder) { style ->
            loadedStyle = style
        }
    }

    // Update map gestures whenever interactive flag changes
    LaunchedEffect(mapLibreMap, interactive) {
        val map = mapLibreMap ?: return@LaunchedEffect
        map.uiSettings.apply {
            isScrollGesturesEnabled = interactive
            isZoomGesturesEnabled = interactive
            isRotateGesturesEnabled = interactive
            isTiltGesturesEnabled = false
            isDoubleTapGesturesEnabled = interactive
            isCompassEnabled = false
            isLogoEnabled = false
            isAttributionEnabled = false
        }
    }

    // Update Ola Maps GeoJSON route polylines, stop pins, and live bus marker
    LaunchedEffect(
        loadedStyle,
        stops,
        busLocation,
        shortestPath,
        isCompactPreview,
    ) {
        val style = loadedStyle ?: return@LaunchedEffect
        updateOlaMapOverlays(
            context = context,
            style = style,
            stops = stops,
            busLocation = busLocation,
            shortestPath = shortestPath,
            vehicleNumber = vehicleNumber,
            driverName = driverName,
            isCompactPreview = isCompactPreview,
        )
    }

    // Fit camera to bus and all stops along the shortest route
    LaunchedEffect(mapLibreMap, loadedStyle, stops, busLocation, recenterTrigger) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val allPoints = buildList {
            add(LatLng(busLocation.latitude, busLocation.longitude))
            stops.forEach { add(LatLng(it.latitude, it.longitude)) }
        }
        if (allPoints.size >= 2) {
            val boundsBuilder = LatLngBounds.Builder()
            allPoints.forEach { boundsBuilder.include(it) }
            val bounds = boundsBuilder.build()
            val paddingPx = if (isCompactPreview) 56 else 136
            mapView.post {
                if (mapView.width > 0 && mapView.height > 0) {
                    runCatching {
                        map.animateCamera(
                            CameraUpdateFactory.newLatLngBounds(bounds, paddingPx),
                            650,
                        )
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = {
                mapView.getMapAsync { map ->
                    mapLibreMap = map
                    map.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(latestBusLocation.latitude, latestBusLocation.longitude))
                        .zoom(if (isCompactPreview) 11.4 else 11.8)
                        .build()

                    map.uiSettings.apply {
                        isScrollGesturesEnabled = interactive
                        isZoomGesturesEnabled = interactive
                        isRotateGesturesEnabled = interactive
                        isTiltGesturesEnabled = false
                        isDoubleTapGesturesEnabled = interactive
                        isCompassEnabled = false
                        isLogoEnabled = false
                        isAttributionEnabled = false
                    }

                    map.addOnMapClickListener { latLng ->
                        if (!interactive) return@addOnMapClickListener false
                        val screenPoint = map.projection.toScreenLocation(latLng)
                        val features = map.queryRenderedFeatures(screenPoint, STOPS_LAYER_ID)
                        val tappedId = features.firstOrNull()?.getStringProperty("stop_id")
                        val stop = latestStops.firstOrNull { it.id == tappedId }
                        if (stop != null) {
                            selectedStop = stop
                            latestOnStopClick?.invoke(stop)
                            true
                        } else {
                            selectedStop = null
                            false
                        }
                    }
                }
                mapView
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (selectedStop != null && !isCompactPreview) {
            val stop = selectedStop!!
            val stateText = when (stop.state) {
                StopState.COMPLETED -> "Completed"
                StopState.NEXT -> "Next Stop • ${stop.etaMinutes} min"
                StopState.UPCOMING -> "Upcoming • ${stop.passengerCount} waiting"
                StopState.DESTINATION -> "Final Destination"
                StopState.SKIPPED -> "Skipped"
            }
            Surface(
                onClick = { selectedStop = null },
                shape = RoundedCornerShape(12.dp),
                color = Graphite.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, ElectricLime),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp, start = 20.dp, end = 20.dp),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text(
                        text = "${stop.index}. ${stop.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricLime,
                    )
                    Text(
                        text = "${stop.scheduledTime} • $stateText",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite,
                    )
                }
            }
        } else if ((!hasValidKey || shortestPath.isMapsAuthDenied || olaTileLoadFailed) && !isCompactPreview) {
            Surface(
                onClick = { useOfflineVectorView = true },
                shape = RoundedCornerShape(9999.dp),
                color = PureWhite.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, BorderGrey),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp, start = 16.dp, end = 16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (shortestPath.isMapsAuthDenied || olaTileLoadFailed) {
                            "Check OLA_MAPS_API_KEY in Secrets • Tap for Vector View"
                        } else {
                            "Add OLA_MAPS_API_KEY in Secrets • Tap for Vector View"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Graphite,
                    )
                }
            }
        }
    }
}

private fun updateOlaMapOverlays(
    context: Context,
    style: Style,
    stops: List<RouteStop>,
    busLocation: GeoPoint,
    shortestPath: ShortestPathSummary,
    vehicleNumber: String,
    driverName: String,
    isCompactPreview: Boolean,
) {
    // 1. Completed leg path
    val completedPoints = shortestPath.completedPathPoints.map {
        Point.fromLngLat(it.longitude, it.latitude)
    }
    val completedCollection = if (completedPoints.size >= 2) {
        FeatureCollection.fromFeature(Feature.fromGeometry(LineString.fromLngLats(completedPoints)))
    } else {
        FeatureCollection.fromFeatures(emptyArray())
    }
    val existingCompletedSource = style.getSourceAs<GeoJsonSource>(COMPLETED_SOURCE_ID)
    if (existingCompletedSource != null) {
        existingCompletedSource.setGeoJson(completedCollection)
    } else {
        style.addSource(GeoJsonSource(COMPLETED_SOURCE_ID, completedCollection))
        style.addLayer(
            LineLayer(COMPLETED_LAYER_ID, COMPLETED_SOURCE_ID).withProperties(
                PropertyFactory.lineColor(Color(0xFF7B847E).toArgb()),
                PropertyFactory.lineWidth(if (isCompactPreview) 4f else 5f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
            ),
        )
    }

    // 2. Shortest path to destination (Graphite outer casing + Electric Lime core)
    val shortestPoints = shortestPath.polylinePoints.map {
        Point.fromLngLat(it.longitude, it.latitude)
    }
    val shortestCollection = if (shortestPoints.size >= 2) {
        FeatureCollection.fromFeature(Feature.fromGeometry(LineString.fromLngLats(shortestPoints)))
    } else {
        FeatureCollection.fromFeatures(emptyArray())
    }
    val existingShortestSource = style.getSourceAs<GeoJsonSource>(SHORTEST_SOURCE_ID)
    if (existingShortestSource != null) {
        existingShortestSource.setGeoJson(shortestCollection)
    } else {
        style.addSource(GeoJsonSource(SHORTEST_SOURCE_ID, shortestCollection))
        style.addLayer(
            LineLayer(SHORTEST_CASING_LAYER_ID, SHORTEST_SOURCE_ID).withProperties(
                PropertyFactory.lineColor(Graphite.toArgb()),
                PropertyFactory.lineWidth(if (isCompactPreview) 7f else 9f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
            ),
        )
        style.addLayer(
            LineLayer(SHORTEST_CORE_LAYER_ID, SHORTEST_SOURCE_ID).withProperties(
                PropertyFactory.lineColor(ElectricLime.toArgb()),
                PropertyFactory.lineWidth(if (isCompactPreview) 4f else 5.5f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
            ),
        )
    }

    // 3. Stop pins along the route
    val stopFeatures = stops.map { stop ->
        val iconId = "stop_pin_${stop.id}_${stop.index}_${stop.state.name}"
        if (style.getImage(iconId) == null) {
            style.addImage(iconId, createStopPinBitmap(context, stop.index, stop.state))
        }
        Feature.fromGeometry(Point.fromLngLat(stop.longitude, stop.latitude)).apply {
            addStringProperty("stop_id", stop.id)
            addStringProperty("icon_id", iconId)
            addStringProperty("stop_name", stop.name)
        }
    }
    val stopsCollection = FeatureCollection.fromFeatures(stopFeatures)
    val existingStopsSource = style.getSourceAs<GeoJsonSource>(STOPS_SOURCE_ID)
    if (existingStopsSource != null) {
        existingStopsSource.setGeoJson(stopsCollection)
    } else {
        style.addSource(GeoJsonSource(STOPS_SOURCE_ID, stopsCollection))
        style.addLayer(
            SymbolLayer(STOPS_LAYER_ID, STOPS_SOURCE_ID).withProperties(
                PropertyFactory.iconImage(Expression.get("icon_id")),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_CENTER),
            ),
        )
    }

    // 4. Live Bus Marker
    if (style.getImage(BUS_ICON_ID) == null) {
        style.addImage(BUS_ICON_ID, createBusPinBitmap(context))
    }
    val busFeature = Feature.fromGeometry(
        Point.fromLngLat(busLocation.longitude, busLocation.latitude),
    ).apply {
        addStringProperty("vehicle", vehicleNumber)
        addStringProperty("driver", driverName)
    }
    val busCollection = FeatureCollection.fromFeature(busFeature)
    val existingBusSource = style.getSourceAs<GeoJsonSource>(BUS_SOURCE_ID)
    if (existingBusSource != null) {
        existingBusSource.setGeoJson(busCollection)
    } else {
        style.addSource(GeoJsonSource(BUS_SOURCE_ID, busCollection))
        style.addLayer(
            SymbolLayer(BUS_LAYER_ID, BUS_SOURCE_ID).withProperties(
                PropertyFactory.iconImage(BUS_ICON_ID),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_CENTER),
            ),
        )
    }
}

private fun createStopPinBitmap(
    context: Context,
    stopIndex: Int,
    state: StopState,
): Bitmap {
    val density = context.resources.displayMetrics.density
    val sizePx = (34f * density).toInt().coerceAtLeast(44)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val center = sizePx / 2f
    val radius = (sizePx / 2f) - (2.5f * density)

    val fillColor = when (state) {
        StopState.NEXT -> ElectricLime.toArgb()
        StopState.DESTINATION -> Coral.toArgb()
        StopState.COMPLETED -> LightSage.toArgb()
        StopState.SKIPPED -> Color(0xFFDCDFD9).toArgb()
        StopState.UPCOMING -> PureWhite.toArgb()
    }
    val strokeColor = when (state) {
        StopState.SKIPPED -> OnSurfaceMuted.toArgb()
        else -> Graphite.toArgb()
    }
    val textColor = when (state) {
        StopState.SKIPPED -> OnSurfaceMuted.toArgb()
        else -> Graphite.toArgb()
    }

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = strokeColor
        style = Paint.Style.STROKE
        strokeWidth = 2.4f * density
    }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textColor
        textSize = 13f * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    canvas.drawCircle(center, center, radius, fillPaint)
    canvas.drawCircle(center, center, radius, strokePaint)

    val label = when (state) {
        StopState.COMPLETED -> "✓"
        StopState.DESTINATION -> "E"
        else -> stopIndex.toString()
    }
    val textY = center - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(label, center, textY, textPaint)

    return bitmap
}

private fun createBusPinBitmap(context: Context): Bitmap {
    val density = context.resources.displayMetrics.density
    val widthPx = (44f * density).toInt().coerceAtLeast(56)
    val heightPx = (44f * density).toInt().coerceAtLeast(56)
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = widthPx / 2f
    val cy = heightPx / 2f

    // Outer Electric Lime halo
    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ElectricLime.copy(alpha = 0.40f).toArgb()
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, cx - 1f * density, haloPaint)

    // Graphite badge
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Graphite.toArgb()
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ElectricLime.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
    }
    val innerRadius = 15f * density
    canvas.drawCircle(cx, cy, innerRadius, bgPaint)
    canvas.drawCircle(cx, cy, innerRadius, borderPaint)

    // Bus glyph label
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ElectricLime.toArgb()
        textSize = 10f * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val textY = cy - (labelPaint.descent() + labelPaint.ascent()) / 2f
    canvas.drawText("BUS", cx, textY, labelPaint)

    return bitmap
}
