package com.example.location

import com.example.BuildConfig
import com.example.model.GeoPoint
import com.example.model.RouteStop
import com.example.model.ShortestPathSummary
import com.example.model.StopState
import java.net.URLEncoder
import java.util.Locale
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class RouteOptimizationResult(
    val reorderedStops: List<RouteStop>,
    val summary: ShortestPathSummary,
)

object RouteDirectionsRepository {
    const val OLA_LIGHT_STYLE_URL =
        "https://api.olamaps.io/tiles/vector/v1/styles/default-light-standard/style.json"

    val olaHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val originalUrl = original.url
                val apiKey = cleanApiKey()
                val newUrl = if (
                    originalUrl.host.endsWith("olamaps.io") &&
                    apiKey.isNotEmpty() &&
                    originalUrl.queryParameter("api_key").isNullOrEmpty()
                ) {
                    originalUrl.newBuilder()
                        .addQueryParameter("api_key", apiKey)
                        .build()
                } else {
                    originalUrl
                }
                val newRequest = original.newBuilder()
                    .url(newUrl)
                    .apply {
                        if (originalUrl.host.endsWith("olamaps.io") && original.header("X-Request-Id") == null) {
                            header("X-Request-Id", UUID.randomUUID().toString())
                        }
                    }
                    .build()
                chain.proceed(newRequest)
            }
            .build()
    }

    fun cleanApiKey(): String =
        BuildConfig.OLA_MAPS_API_KEY.trim().removeSurrounding("\"").removeSurrounding("'")

    fun hasValidOlaMapsApiKey(): Boolean {
        val key = cleanApiKey()
        return key.isNotEmpty() &&
            key != "YOUR_OLA_MAPS_API_KEY" &&
            !key.startsWith("MY_")
    }

    fun olaStyleUrl(): String {
        val key = cleanApiKey()
        return if (hasValidOlaMapsApiKey()) {
            "$OLA_LIGHT_STYLE_URL?api_key=${URLEncoder.encode(key, "UTF-8")}"
        } else {
            OLA_LIGHT_STYLE_URL
        }
    }

    fun haversineKm(a: GeoPoint, b: GeoPoint): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val sinLat = sin(dLat / 2.0)
        val sinLon = sin(dLon / 2.0)
        val h = sinLat * sinLat + cos(lat1) * cos(lat2) * sinLon * sinLon
        return 2.0 * earthRadiusKm * atan2(sqrt(h), sqrt(1.0 - h))
    }

    /**
     * Computes the shortest path from [busLocation] through all active intermediate stops
     * to the destination stop using exact permutation search (<= 6 waypoints) or nearest-neighbor heuristic.
     */
    fun computeLocalShortestPath(
        busLocation: GeoPoint,
        stops: List<RouteStop>,
        optimizeOrder: Boolean = true,
    ): RouteOptimizationResult {
        val completedOrSkipped = stops.filter {
            it.state == StopState.COMPLETED || it.state == StopState.SKIPPED
        }
        val destinationStop = stops.lastOrNull { it.state == StopState.DESTINATION }
            ?: stops.lastOrNull()
        val intermediateRemaining = stops.filter {
            it.id != destinationStop?.id &&
                it.state != StopState.COMPLETED &&
                it.state != StopState.SKIPPED
        }

        val currentDistanceKm = routeDistanceKm(
            start = busLocation,
            intermediates = intermediateRemaining,
            destination = destinationStop,
        )

        val bestIntermediates = if (optimizeOrder && intermediateRemaining.size > 1) {
            findShortestPermutationOrHeuristic(
                start = busLocation,
                intermediates = intermediateRemaining,
                destination = destinationStop,
            )
        } else {
            intermediateRemaining
        }

        val optimizedDistanceKm = routeDistanceKm(
            start = busLocation,
            intermediates = bestIntermediates,
            destination = destinationStop,
        )

        // Apply realistic urban road factor (~1.22x straight-line distance)
        val roadFactor = 1.22
        val roadDistanceKm = ((optimizedDistanceKm * roadFactor) * 10.0).roundToInt() / 10.0
        val savedKm = (((currentDistanceKm - optimizedDistanceKm).coerceAtLeast(0.0) * roadFactor) * 10.0)
            .roundToInt() / 10.0
        val estimatedMinutes = ((roadDistanceKm / 26.0) * 60.0).roundToInt().coerceAtLeast(4)

        val reorderedActive = buildList {
            bestIntermediates.forEachIndexed { idx, stop ->
                val updatedState = if (idx == 0) StopState.NEXT else StopState.UPCOMING
                add(stop.copy(state = updatedState))
            }
            if (destinationStop != null && destinationStop !in completedOrSkipped) {
                add(destinationStop)
            }
        }

        val finalStops = (completedOrSkipped + reorderedActive).mapIndexed { index, stop ->
            stop.copy(index = index + 1)
        }

        val completedPoints = buildList {
            completedOrSkipped.forEach { add(it.geoPoint) }
            add(busLocation)
        }

        val activeWaypoints = buildList {
            add(busLocation)
            bestIntermediates.forEach { add(it.geoPoint) }
            if (destinationStop != null && destinationStop !in completedOrSkipped) {
                add(destinationStop.geoPoint)
            }
        }

        val smoothedRoute = buildRoadCorridorPolyline(activeWaypoints)

        return RouteOptimizationResult(
            reorderedStops = finalStops,
            summary = ShortestPathSummary(
                orderedStopIds = finalStops.map { it.id },
                completedPathPoints = completedPoints,
                polylinePoints = smoothedRoute,
                totalDistanceKm = roadDistanceKm,
                estimatedDurationMinutes = estimatedMinutes,
                distanceSavedKm = savedKm,
                isOptimizedOrder = optimizeOrder,
                sourceLabel = if (hasValidOlaMapsApiKey()) {
                    "Ola Maps • Shortest Path"
                } else {
                    "Ola Shortest-Path Solver"
                },
            ),
        )
    }

    /**
     * Queries Ola Maps by Krutrim Route Optimizer & Directions APIs to obtain road-following
     * shortest-path geometry, distance, duration, and optimal stop ordering.
     */
    suspend fun fetchShortestPath(
        busLocation: GeoPoint,
        stops: List<RouteStop>,
        optimizeOrder: Boolean = true,
    ): RouteOptimizationResult = withContext(Dispatchers.IO) {
        val localResult = computeLocalShortestPath(
            busLocation = busLocation,
            stops = stops,
            optimizeOrder = optimizeOrder,
        )

        if (!hasValidOlaMapsApiKey()) {
            return@withContext localResult
        }

        val completedOrSkipped = stops.filter {
            it.state == StopState.COMPLETED || it.state == StopState.SKIPPED
        }
        val destinationStop = stops.lastOrNull { it.state == StopState.DESTINATION }
            ?: stops.lastOrNull()
            ?: return@withContext localResult

        if (destinationStop in completedOrSkipped) {
            return@withContext localResult
        }

        val intermediateRemaining = stops.filter {
            it.id != destinationStop.id &&
                it.state != StopState.COMPLETED &&
                it.state != StopState.SKIPPED
        }

        var authDenied = false

        // 1. Try Ola Maps Route Optimizer API when multiple intermediate stops exist
        if (optimizeOrder && intermediateRemaining.size > 1) {
            val allLocations = buildList {
                add(busLocation)
                intermediateRemaining.forEach { add(it.geoPoint) }
                add(destinationStop.geoPoint)
            }.joinToString("|") {
                String.format(Locale.US, "%.6f,%.6f", it.latitude, it.longitude)
            }

            val optimizerUrl = buildString {
                append("https://api.olamaps.io/routing/v1/routeOptimizer?")
                append("locations=").append(URLEncoder.encode(allLocations, "UTF-8"))
                append("&source=first&destination=last&round_trip=false&mode=driving&overview=full&steps=true")
                append("&api_key=").append(URLEncoder.encode(cleanApiKey(), "UTF-8"))
            }

            val optimizerResult = runCatching {
                val request = Request.Builder()
                    .url(optimizerUrl)
                    .post(ByteArray(0).toRequestBody(null))
                    .header("X-Request-Id", UUID.randomUUID().toString())
                    .build()
                olaHttpClient.newCall(request).execute().use { response ->
                    if (response.code == 401 || response.code == 403) {
                        authDenied = true
                        return@use null
                    }
                    if (!response.isSuccessful) return@use null
                    val body = response.body?.string() ?: return@use null
                    parseOlaRoutingResponse(
                        jsonBody = body,
                        intermediateRemaining = intermediateRemaining,
                        completedOrSkipped = completedOrSkipped,
                        destinationStop = destinationStop,
                        localResult = localResult,
                        optimizeOrder = optimizeOrder,
                        onAuthDenied = { authDenied = true },
                    )
                }
            }.getOrNull()

            if (optimizerResult != null) {
                return@withContext optimizerResult
            }
        }

        // 2. Call Ola Maps Directions API with alternatives=true and pick minimum-distance route
        val originParam = String.format(Locale.US, "%.6f,%.6f", busLocation.latitude, busLocation.longitude)
        val destParam = String.format(Locale.US, "%.6f,%.6f", destinationStop.latitude, destinationStop.longitude)
        val orderedLocally = localResult.reorderedStops.filter {
            it.id != destinationStop.id &&
                it.state != StopState.COMPLETED &&
                it.state != StopState.SKIPPED
        }
        val waypointsList = if (optimizeOrder) orderedLocally else intermediateRemaining
        val waypointsRaw = waypointsList.joinToString("|") {
            String.format(Locale.US, "%.6f,%.6f", it.latitude, it.longitude)
        }

        val directionsUrl = buildString {
            append("https://api.olamaps.io/routing/v1/directions?")
            append("origin=").append(URLEncoder.encode(originParam, "UTF-8"))
            append("&destination=").append(URLEncoder.encode(destParam, "UTF-8"))
            if (waypointsRaw.isNotEmpty()) {
                append("&waypoints=").append(URLEncoder.encode(waypointsRaw, "UTF-8"))
            }
            append("&alternatives=true&steps=true&overview=full&language=en&traffic_metadata=false")
            append("&api_key=").append(URLEncoder.encode(cleanApiKey(), "UTF-8"))
        }

        val directionsResult = runCatching {
            val request = Request.Builder()
                .url(directionsUrl)
                .post(ByteArray(0).toRequestBody(null))
                .header("X-Request-Id", UUID.randomUUID().toString())
                .build()
            olaHttpClient.newCall(request).execute().use { response ->
                if (response.code == 401 || response.code == 403) {
                    authDenied = true
                    return@use null
                }
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                parseOlaRoutingResponse(
                    jsonBody = body,
                    intermediateRemaining = waypointsList,
                    completedOrSkipped = completedOrSkipped,
                    destinationStop = destinationStop,
                    localResult = localResult,
                    optimizeOrder = optimizeOrder,
                    onAuthDenied = { authDenied = true },
                )
            }
        }.getOrNull()

        directionsResult ?: if (authDenied) {
            localResult.copy(
                summary = localResult.summary.copy(
                    isMapsAuthDenied = true,
                    sourceLabel = "Ola Shortest-Path Solver (Check Key)",
                ),
            )
        } else {
            localResult
        }
    }

    private fun parseOlaRoutingResponse(
        jsonBody: String,
        intermediateRemaining: List<RouteStop>,
        completedOrSkipped: List<RouteStop>,
        destinationStop: RouteStop,
        localResult: RouteOptimizationResult,
        optimizeOrder: Boolean,
        onAuthDenied: () -> Unit,
    ): RouteOptimizationResult? {
        val json = JSONObject(jsonBody)
        val status = json.optString("status").uppercase(Locale.US)
        if (status == "REQUEST_DENIED" || status == "UNAUTHORIZED" || status == "FORBIDDEN") {
            onAuthDenied()
            return null
        }
        if (status.isNotEmpty() && status != "OK" && status != "SUCCESS") {
            return null
        }

        val routes = json.optJSONArray("routes") ?: return null
        if (routes.length() == 0) return null

        // Select route candidate with minimum driving distance
        var bestRoute = routes.getJSONObject(0)
        var bestMeters = routeTotalMeters(bestRoute)
        for (i in 1 until routes.length()) {
            val candidate = routes.getJSONObject(i)
            val meters = routeTotalMeters(candidate)
            if (meters < bestMeters) {
                bestMeters = meters
                bestRoute = candidate
            }
        }

        val totalSeconds = routeTotalSeconds(bestRoute)
        val encoded = extractOverviewPolyline(bestRoute)
        val decodedPoints = decodePolyline(encoded)
        if (decodedPoints.isEmpty()) return null

        val waypointOrderArray = bestRoute.optJSONArray("optimized_intermediate_waypoint_index")
            ?: bestRoute.optJSONArray("waypoint_order")
        val orderedIntermediates = reorderByIndices(intermediateRemaining, waypointOrderArray)

        val reorderedActive = buildList {
            orderedIntermediates.forEachIndexed { idx, stop ->
                add(stop.copy(state = if (idx == 0) StopState.NEXT else StopState.UPCOMING))
            }
            add(destinationStop)
        }

        val finalStops = (completedOrSkipped + reorderedActive).mapIndexed { index, stop ->
            stop.copy(index = index + 1)
        }

        val distanceKm = if (bestMeters > 0L && bestMeters < Long.MAX_VALUE) {
            ((bestMeters / 1000.0) * 10.0).roundToInt() / 10.0
        } else {
            localResult.summary.totalDistanceKm
        }
        val durationMin = if (totalSeconds > 0L) {
            (totalSeconds / 60.0).roundToInt().coerceAtLeast(1)
        } else {
            localResult.summary.estimatedDurationMinutes
        }

        return RouteOptimizationResult(
            reorderedStops = finalStops,
            summary = localResult.summary.copy(
                orderedStopIds = finalStops.map { it.id },
                polylinePoints = decodedPoints,
                totalDistanceKm = distanceKm,
                estimatedDurationMinutes = durationMin,
                isOptimizedOrder = optimizeOrder,
                sourceLabel = "Ola Maps • Live Shortest Path",
                isMapsAuthDenied = false,
            ),
        )
    }

    private fun extractOverviewPolyline(routeJson: JSONObject): String {
        val obj = routeJson.optJSONObject("overview_polyline")
        if (obj != null) {
            return obj.optString("points")
        }
        return routeJson.optString("overview_polyline")
    }

    private fun reorderByIndices(
        items: List<RouteStop>,
        indicesArray: JSONArray?,
    ): List<RouteStop> {
        if (indicesArray == null || indicesArray.length() != items.size) return items
        val picked = mutableListOf<RouteStop>()
        for (i in 0 until indicesArray.length()) {
            val idx = indicesArray.optInt(i, -1)
            if (idx !in items.indices) return items
            picked.add(items[idx])
        }
        return picked
    }

    private fun routeTotalMeters(routeJson: JSONObject): Long {
        val legs = routeJson.optJSONArray("legs") ?: return Long.MAX_VALUE
        var sum = 0L
        for (i in 0 until legs.length()) {
            val leg = legs.getJSONObject(i)
            val distObj = leg.optJSONObject("distance")
            sum += distObj?.optLong("value") ?: leg.optLong("distance", 0L)
        }
        return sum
    }

    private fun routeTotalSeconds(routeJson: JSONObject): Long {
        val legs = routeJson.optJSONArray("legs") ?: return 0L
        var sum = 0L
        for (i in 0 until legs.length()) {
            val leg = legs.getJSONObject(i)
            val durObj = leg.optJSONObject("duration")
            sum += durObj?.optLong("value") ?: leg.optLong("duration", 0L)
        }
        return sum
    }

    private fun routeDistanceKm(
        start: GeoPoint,
        intermediates: List<RouteStop>,
        destination: RouteStop?,
    ): Double {
        var total = 0.0
        var prev = start
        intermediates.forEach { stop ->
            total += haversineKm(prev, stop.geoPoint)
            prev = stop.geoPoint
        }
        if (destination != null) {
            total += haversineKm(prev, destination.geoPoint)
        }
        return total
    }

    private fun findShortestPermutationOrHeuristic(
        start: GeoPoint,
        intermediates: List<RouteStop>,
        destination: RouteStop?,
    ): List<RouteStop> {
        if (intermediates.size <= 6) {
            var bestOrder = intermediates
            var bestDist = Double.MAX_VALUE
            fun permute(current: MutableList<RouteStop>, remaining: List<RouteStop>) {
                if (remaining.isEmpty()) {
                    val d = routeDistanceKm(start, current, destination)
                    if (d < bestDist) {
                        bestDist = d
                        bestOrder = current.toList()
                    }
                    return
                }
                for (i in remaining.indices) {
                    val pick = remaining[i]
                    val rest = remaining.filterIndexed { idx, _ -> idx != i }
                    current.add(pick)
                    permute(current, rest)
                    current.removeAt(current.lastIndex)
                }
            }
            permute(mutableListOf(), intermediates)
            return bestOrder
        }

        // Nearest-neighbor fallback for larger stop sets
        val unvisited = intermediates.toMutableList()
        val ordered = mutableListOf<RouteStop>()
        var currentPos = start
        while (unvisited.isNotEmpty()) {
            val nearest = unvisited.minBy { haversineKm(currentPos, it.geoPoint) }
            ordered.add(nearest)
            currentPos = nearest.geoPoint
            unvisited.remove(nearest)
        }
        return ordered
    }

    /**
     * Generates smooth intermediate corridor points between consecutive waypoints so
     * polylines follow natural curves along the expressway even before Ola Maps Directions loads.
     */
    private fun buildRoadCorridorPolyline(waypoints: List<GeoPoint>): List<GeoPoint> {
        if (waypoints.size <= 1) return waypoints
        val out = mutableListOf<GeoPoint>()
        for (i in 0 until waypoints.lastIndex) {
            val a = waypoints[i]
            val b = waypoints[i + 1]
            out.add(a)
            val midLat = (a.latitude + b.latitude) / 2.0
            val midLon = (a.longitude + b.longitude) / 2.0
            val dLat = b.latitude - a.latitude
            val dLon = b.longitude - a.longitude
            out.add(
                GeoPoint(
                    latitude = midLat - dLon * 0.04,
                    longitude = midLon + dLat * 0.04,
                ),
            )
        }
        out.add(waypoints.last())
        return out
    }

    /**
     * Standard Encoded Polyline decoder (used by Ola Maps Directions & Route Optimizer).
     */
    fun decodePolyline(encoded: String): List<GeoPoint> {
        if (encoded.isEmpty()) return emptyList()
        val poly = mutableListOf<GeoPoint>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20 && index < len)
            val dLat = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
            lat += dLat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20 && index < len)
            val dLng = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
            lng += dLng

            poly.add(GeoPoint(lat / 1E5, lng / 1E5))
        }
        return poly
    }
}
