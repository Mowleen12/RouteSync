package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.AttendanceStatus
import com.example.model.BoardingStatus
import com.example.model.NotificationType
import com.example.model.StopState
import com.example.navigation.RouteSyncRoutes
import com.example.ui.components.DriverBottomBar
import com.example.ui.components.RouteSyncBackButton
import com.example.ui.components.RouteSyncCenteredContainer
import com.example.ui.components.RouteSyncDestructiveButton
import com.example.ui.components.RouteSyncOlaMap
import com.example.ui.components.RouteSyncPill
import com.example.ui.components.RouteSyncPrimaryButton
import com.example.ui.components.RouteSyncTertiaryButton
import com.example.ui.components.dialPhoneNumber
import com.example.ui.components.launchOlaMapsShortestRouteNavigation
import com.example.ui.components.tabular
import com.example.ui.theme.BorderGrey
import com.example.ui.theme.Coral
import com.example.ui.theme.CoralSoft
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.example.ui.theme.CoralText
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.Graphite
import com.example.ui.theme.LightSage
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.OnSurfaceMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceDarkElevated
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.RouteSyncUiState
import java.util.Locale

// 19 — DriverDashboardScreen
@Composable
fun DriverDashboardScreen(
    uiState: RouteSyncUiState,
    onNavigate: (String) -> Unit,
) {
    val totalAssigned = 34
    val presentCount = uiState.presentPassengerCount
    val absentCount = uiState.absentPassengerCount

    Scaffold(
        containerColor = WarmIvory,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            DriverBottomBar(
                currentRoute = RouteSyncRoutes.DRIVER_DASHBOARD,
                unreadCount = uiState.unreadDriverNotificationCount,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        RouteSyncCenteredContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(WarmIvory),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Driver Console",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceMuted,
                        )
                        Text(
                            text = uiState.driverName,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Graphite,
                        )
                    }
                    Surface(
                        onClick = { onNavigate(RouteSyncRoutes.DRIVER_PROFILE) },
                        shape = CircleShape,
                        border = BorderStroke(2.dp, Graphite),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("driver_avatar_button"),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_avatar_driver_1796467943182),
                            contentDescription = "Driver profile",
                            contentScale = ContentScale.Crop,
                        )
                    }
                }

                // Assigned Vehicle & Trip Card (Graphite)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Graphite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "ASSIGNED VEHICLE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightSage,
                                )
                                Text(
                                    text = uiState.vehicleNumber,
                                    style = MaterialTheme.typography.headlineMedium.tabular(),
                                    color = PureWhite,
                                )
                                Text(
                                    text = "${uiState.vehicleModel} • ${uiState.vehicleCapacity} Seats",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightSage,
                                )
                            }
                            RouteSyncPill(
                                text = if (uiState.isTripActive) "Trip Active" else "GPS Online",
                                containerColor = SurfaceDarkElevated,
                                contentColor = ElectricLime,
                                dotColor = ElectricLime,
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceDarkElevated,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "MORNING PICKUP ROUTE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LightSage,
                                    )
                                    Text(
                                        text = uiState.routeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Departure",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LightSage,
                                    )
                                    Text(
                                        text = "08:10 AM",
                                        style = MaterialTheme.typography.titleMedium.tabular(),
                                        color = ElectricLime,
                                    )
                                }
                            }
                        }

                        RouteSyncPrimaryButton(
                            text = if (uiState.isTripActive) "Continue Active Trip" else "Start Trip",
                            icon = if (uiState.isTripActive) Icons.Filled.Navigation else Icons.Filled.PlayArrow,
                            onClick = {
                                onNavigate(
                                    if (uiState.isTripActive) RouteSyncRoutes.ACTIVE_TRIP else RouteSyncRoutes.START_TRIP,
                                )
                            },
                            testTag = "driver_start_or_continue_trip_button",
                        )
                    }
                }

                // 3-stat passenger summary grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DriverStatCard(
                        value = totalAssigned.toString(),
                        label = "Assigned",
                        valueColor = Graphite,
                        containerColor = PureWhite,
                        borderColor = BorderGrey,
                        modifier = Modifier.weight(1f),
                    )
                    DriverStatCard(
                        value = presentCount.toString(),
                        label = "Present",
                        valueColor = Graphite,
                        containerColor = LimeSoft,
                        borderColor = ElectricLime,
                        modifier = Modifier.weight(1f),
                    )
                    DriverStatCard(
                        value = absentCount.toString(),
                        label = "Absent",
                        valueColor = CoralText,
                        containerColor = CoralSoft,
                        borderColor = Coral,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Quick Operational Links
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "OPERATIONAL TOOLS",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                    DriverToolLinkCard(
                        icon = Icons.Filled.Groups,
                        iconBg = LightSage,
                        title = "Passenger List",
                        subtitle = "${uiState.boardedPassengerCount} of $presentCount Present Boarded",
                        onClick = { onNavigate(RouteSyncRoutes.PASSENGER_LIST_BOARDING) },
                        testTag = "driver_tool_passengers",
                    )
                    DriverToolLinkCard(
                        icon = Icons.Filled.AltRoute,
                        iconBg = LimeSoft,
                        title = "Route & Stops",
                        subtitle = "Next: ${uiState.nextStop.name} • ${uiState.completedStopCount} of ${uiState.stops.size} done",
                        onClick = { onNavigate(RouteSyncRoutes.ROUTE_STOPS) },
                        testTag = "driver_tool_stops",
                    )
                    DriverToolLinkCard(
                        icon = Icons.Filled.Chat,
                        iconBg = LightSage,
                        title = "Passenger Messages",
                        subtitle = "Quick replies & direct route alerts",
                        onClick = { onNavigate(RouteSyncRoutes.DRIVER_COMMUNICATION) },
                        testTag = "driver_tool_chat",
                    )
                }
            }
        }
    }
}

@Composable
private fun DriverStatCard(
    value: String,
    label: String,
    valueColor: Color,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.tabular(),
                color = valueColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
            )
        }
    }
}

@Composable
private fun DriverToolLinkCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderGrey),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Graphite,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = Graphite,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = OnSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = OnSurfaceMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// 20 — StartTripScreen
@Composable
fun StartTripScreen(
    uiState: RouteSyncUiState,
    onConfirmStartTrip: () -> Unit,
    onCancel: () -> Unit,
) {
    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RouteSyncBackButton(onClick = onCancel)
                    Text(
                        text = "Confirm Trip Start",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Graphite,
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Graphite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "TRIP SUMMARY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightSage,
                                )
                                Text(
                                    text = uiState.vehicleNumber,
                                    style = MaterialTheme.typography.headlineMedium.tabular(),
                                    color = ElectricLime,
                                )
                            }
                            RouteSyncPill(
                                text = "Morning Shift",
                                containerColor = SurfaceDarkElevated,
                                contentColor = PureWhite,
                            )
                        }
                        HorizontalDivider(color = SurfaceDarkElevated, thickness = 1.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Sector 18 Metro Gate → ${uiState.selectedInstitution.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = "${uiState.stops.size} Scheduled Stops • Shortest path: ${uiState.shortestPath.totalDistanceKm} km (${uiState.shortestPath.estimatedDurationMinutes} min)",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = LightSage,
                            )
                        }
                    }
                }

                // Shortest Path Map Preview Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp),
                    ) {
                        RouteSyncOlaMap(
                            busLocation = uiState.busLocation,
                            stops = uiState.stops,
                            shortestPath = uiState.shortestPath,
                            vehicleNumber = uiState.vehicleNumber,
                            driverName = uiState.driverName,
                            locationGranted = uiState.locationGranted,
                            interactive = false,
                            isCompactPreview = true,
                        )
                        RouteSyncPill(
                            text = "Shortest Path • ${uiState.stops.size} Stops Marked",
                            containerColor = Graphite,
                            contentColor = ElectricLime,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "PRE-TRIP CHECKLIST",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderGrey),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            ChecklistRow(
                                icon = Icons.Filled.LocationOn,
                                title = "GPS Location Sharing",
                                detail = "Ready — High-accuracy campus telemetry",
                                badge = "Ready",
                                positive = true,
                            )
                            HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                            ChecklistRow(
                                icon = Icons.Filled.Groups,
                                title = "Expected Passengers",
                                detail = "${uiState.presentPassengerCount} Present / ${uiState.absentPassengerCount} Absent",
                                badge = "Synced",
                                positive = true,
                            )
                            HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                            ChecklistRow(
                                icon = Icons.Filled.Notifications,
                                title = "Passenger Dispatch Alert",
                                detail = "Will notify students along ${uiState.routeName}",
                                badge = "Auto",
                                positive = true,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RouteSyncPrimaryButton(
                    text = "Start Trip & Share GPS",
                    icon = Icons.Filled.PlayArrow,
                    onClick = onConfirmStartTrip,
                    testTag = "confirm_start_trip_button",
                )
                RouteSyncTertiaryButton(
                    text = "Cancel",
                    onClick = onCancel,
                    testTag = "cancel_start_trip_button",
                )
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    badge: String,
    positive: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Graphite,
                modifier = Modifier.size(20.dp),
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Graphite,
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = OnSurfaceMuted,
                )
            }
        }
        RouteSyncPill(
            text = badge,
            containerColor = if (positive) LimeSoft else CoralSoft,
            contentColor = if (positive) Graphite else CoralText,
        )
    }
}

// 21 — ActiveTripScreen
@SuppressLint("MissingPermission")
@Composable
fun ActiveTripScreen(
    uiState: RouteSyncUiState,
    onOptimizeShortestPath: () -> Unit,
    onLocationUpdate: (Double, Double) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val context = LocalContext.current
    var recenterTrigger by remember { mutableIntStateOf(0) }
    val minutes = uiState.tripElapsedSeconds / 60
    val seconds = uiState.tripElapsedSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d", minutes, seconds)
    val remainingStopsCount = uiState.stops.count {
        it.state != StopState.COMPLETED && it.state != StopState.SKIPPED
    }

    // Stream live GPS coordinates when fine/coarse location permission is granted
    DisposableEffect(context, uiState.isTripActive) {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (!uiState.isTripActive || (!hasFine && !hasCoarse)) {
            onDispose { }
        } else {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000L)
                .setMinUpdateDistanceMeters(25f)
                .build()
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc = result.lastLocation ?: return
                    onLocationUpdate(loc.latitude, loc.longitude)
                }
            }
            runCatching {
                client.requestLocationUpdates(request, callback, context.mainLooper)
            }
            onDispose {
                runCatching { client.removeLocationUpdates(callback) }
            }
        }
    }

    Scaffold(
        containerColor = LightSage,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            DriverBottomBar(
                currentRoute = RouteSyncRoutes.ACTIVE_TRIP,
                unreadCount = uiState.unreadDriverNotificationCount,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        RouteSyncCenteredContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(LightSage),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                RouteSyncOlaMap(
                    busLocation = uiState.busLocation,
                    stops = uiState.stops,
                    shortestPath = uiState.shortestPath,
                    vehicleNumber = uiState.vehicleNumber,
                    driverName = uiState.driverName,
                    locationGranted = uiState.locationGranted,
                    interactive = true,
                    showTraffic = true,
                    isCompactPreview = false,
                    recenterTrigger = recenterTrigger,
                    modifier = Modifier.fillMaxSize(),
                )

                // Top Operational Floating Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = { onNavigate(RouteSyncRoutes.GPS_SIGNAL_LOST) },
                        shape = RoundedCornerShape(9999.dp),
                        color = Graphite,
                        border = BorderStroke(1.dp, SurfaceDarkElevated),
                        modifier = Modifier.testTag("active_trip_gps_pill"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ElectricLime),
                            )
                            Text(
                                text = "GPS Live • $formattedTimer",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = PureWhite,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { recenterTrigger++ },
                            shape = CircleShape,
                            color = PureWhite,
                            border = BorderStroke(1.dp, BorderGrey),
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("active_trip_recenter_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.MyLocation,
                                    contentDescription = "Recenter shortest route",
                                    tint = Graphite,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        Surface(
                            onClick = { onNavigate(RouteSyncRoutes.EMERGENCY_ASSISTANCE) },
                            shape = RoundedCornerShape(9999.dp),
                            color = CoralSoft,
                            border = BorderStroke(1.dp, Coral),
                            modifier = Modifier.testTag("active_trip_sos_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = CoralText,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "SOS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoralText,
                                )
                            }
                        }
                    }
                }

                // Bottom Graphite Operational Panel
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = Graphite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(9999.dp))
                                .background(SurfaceDarkElevated)
                                .align(Alignment.CenterHorizontally),
                        )

                        // Shortest Path Summary Pill Bar
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceDarkElevated,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Route,
                                        contentDescription = null,
                                        tint = ElectricLime,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "Shortest Path • ${uiState.shortestPath.totalDistanceKm} km (${uiState.shortestPath.estimatedDurationMinutes} min)",
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "$remainingStopsCount stops remaining to destination",
                                            style = MaterialTheme.typography.bodySmall.tabular(),
                                            color = LightSage,
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        onClick = {
                                            onOptimizeShortestPath()
                                            recenterTrigger++
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Graphite,
                                        border = BorderStroke(1.dp, ElectricLime),
                                        modifier = Modifier.testTag("active_trip_optimize_route"),
                                    ) {
                                        Text(
                                            text = "Shortest",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricLime,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            launchOlaMapsShortestRouteNavigation(
                                                context = context,
                                                busLocation = uiState.busLocation,
                                                stops = uiState.stops,
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = ElectricLime,
                                        modifier = Modifier.testTag("active_trip_open_maps_nav"),
                                    ) {
                                        Text(
                                            text = "Navigate",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Graphite,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "NEXT STOP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightSage,
                                )
                                Text(
                                    text = uiState.nextStop.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite,
                                )
                                Text(
                                    text = "${uiState.nextStop.passengerCount} waiting • ${uiState.completedStopCount}/${uiState.stops.size} stops done",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = LightSage,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${uiState.nextStop.etaMinutes} min",
                                    style = MaterialTheme.typography.displayLarge.tabular(),
                                    color = ElectricLime,
                                )
                                Text(
                                    text = uiState.nextStop.scheduledTime,
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = LightSage,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onNavigate(RouteSyncRoutes.PASSENGER_LIST_BOARDING) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricLime,
                                    contentColor = Graphite,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("active_trip_verify_boarding"),
                            ) {
                                Text("Verify Boarding", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                            Button(
                                onClick = { onNavigate(RouteSyncRoutes.ROUTE_STOPS) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SurfaceDarkElevated,
                                    contentColor = PureWhite,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("active_trip_mark_reached"),
                            ) {
                                Text("Mark Reached", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                            Surface(
                                onClick = { onNavigate(RouteSyncRoutes.DRIVER_COMMUNICATION) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDarkElevated,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("active_trip_message_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Chat,
                                        contentDescription = "Message passengers",
                                        tint = ElectricLime,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        RouteSyncDestructiveButton(
                            text = "End Trip",
                            icon = Icons.Filled.StopCircle,
                            solid = true,
                            onClick = { onNavigate(RouteSyncRoutes.END_TRIP) },
                            testTag = "active_trip_end_button",
                        )
                    }
                }
            }
        }
    }
}

// 22 — PassengerListBoardingScreen
@Composable
fun PassengerListBoardingScreen(
    uiState: RouteSyncUiState,
    onSearchChange: (String) -> Unit,
    onSetBoardingStatus: (String, BoardingStatus) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val query = uiState.passengerSearchQuery.trim()
    val filteredPassengers = uiState.passengers.filter {
        query.isEmpty() ||
            it.name.contains(query, ignoreCase = true) ||
            it.stopName.contains(query, ignoreCase = true) ||
            it.studentId.contains(query, ignoreCase = true)
    }

    Scaffold(
        containerColor = WarmIvory,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            DriverBottomBar(
                currentRoute = RouteSyncRoutes.PASSENGER_LIST_BOARDING,
                unreadCount = uiState.unreadDriverNotificationCount,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        RouteSyncCenteredContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(WarmIvory),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Passenger Boarding",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Graphite,
                        )
                        Text(
                            text = "${uiState.boardedPassengerCount} of ${uiState.presentPassengerCount} Present Boarded",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = OnSurfaceMuted,
                        )
                    }
                    RouteSyncPill(
                        text = uiState.nextStop.name,
                        containerColor = Graphite,
                        contentColor = ElectricLime,
                    )
                }

                OutlinedTextField(
                    value = uiState.passengerSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "Search passenger or stop...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceMuted,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = OnSurfaceMuted,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = Graphite,
                        unfocusedBorderColor = BorderGrey,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("passenger_search_input"),
                )

                filteredPassengers.forEach { passenger ->
                    val isBoarded = passenger.boardingStatus == BoardingStatus.BOARDED
                    val isNotBoarded = passenger.boardingStatus == BoardingStatus.NOT_BOARDED
                    val selfPresent = passenger.selfAttendance == AttendanceStatus.PRESENT

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, if (isBoarded) Graphite else BorderGrey),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = passenger.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Graphite,
                                    )
                                    Text(
                                        text = "${passenger.studentId} • ${passenger.stopName}",
                                        style = MaterialTheme.typography.bodySmall.tabular(),
                                        color = OnSurfaceMuted,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    RouteSyncPill(
                                        text = if (selfPresent) "Self: Present" else "Self: Absent",
                                        containerColor = if (selfPresent) LimeSoft else CoralSoft,
                                        contentColor = if (selfPresent) Graphite else CoralText,
                                    )
                                    Surface(
                                        onClick = { onNavigate(RouteSyncRoutes.DRIVER_COMMUNICATION) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = WarmIvory,
                                        border = BorderStroke(1.dp, BorderGrey),
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Chat,
                                                contentDescription = "Message ${passenger.name}",
                                                tint = Graphite,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    onClick = { onSetBoardingStatus(passenger.id, BoardingStatus.BOARDED) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isBoarded) ElectricLime else LightSage,
                                    border = BorderStroke(1.dp, if (isBoarded) Graphite else BorderGrey),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .testTag("boarded_${passenger.id}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Boarded",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Graphite,
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { onSetBoardingStatus(passenger.id, BoardingStatus.NOT_BOARDED) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isNotBoarded) CoralSoft else PureWhite,
                                    border = BorderStroke(1.dp, if (isNotBoarded) Coral else BorderGrey),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .testTag("not_boarded_${passenger.id}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Not Boarded",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isNotBoarded) CoralText else OnSurfaceMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 23 — RouteStopsScreen
@Composable
fun RouteStopsScreen(
    uiState: RouteSyncUiState,
    onUpdateStopState: (String, StopState) -> Unit,
    onOptimizeShortestPath: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var recenterTrigger by remember { mutableIntStateOf(0) }

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RouteSyncBackButton(onClick = onBack)
                Text(
                    text = "Route & Stops",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Graphite,
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            // Route Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Graphite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.routeName,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = "${uiState.completedStopCount} of ${uiState.stops.size} Stops Completed • ${uiState.shortestPath.totalDistanceKm} km shortest path",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = LightSage,
                        )
                    }
                    RouteSyncPill(
                        text = "${uiState.completedStopCount}/${uiState.stops.size}",
                        containerColor = ElectricLime,
                        contentColor = Graphite,
                    )
                }
            }

            // Interactive Ola Map with Shortest Path & Marked Stops
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(224.dp),
                    ) {
                        RouteSyncOlaMap(
                            busLocation = uiState.busLocation,
                            stops = uiState.stops,
                            shortestPath = uiState.shortestPath,
                            vehicleNumber = uiState.vehicleNumber,
                            driverName = uiState.driverName,
                            locationGranted = uiState.locationGranted,
                            interactive = true,
                            showTraffic = true,
                            isCompactPreview = false,
                            recenterTrigger = recenterTrigger,
                        )
                        RouteSyncPill(
                            text = uiState.shortestPath.sourceLabel,
                            containerColor = Graphite,
                            contentColor = ElectricLime,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                        )
                    }
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Shortest Path: ${uiState.shortestPath.totalDistanceKm} km • ${uiState.shortestPath.estimatedDurationMinutes} min",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = Graphite,
                            )
                            Text(
                                text = "Stops 1–${uiState.stops.size} marked to ${uiState.stops.lastOrNull()?.name ?: "Destination"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceMuted,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = {
                                    onOptimizeShortestPath()
                                    recenterTrigger++
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = LimeSoft,
                                border = BorderStroke(1.dp, ElectricLime),
                                modifier = Modifier.testTag("route_stops_optimize_button"),
                            ) {
                                Text(
                                    text = "Optimize",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Graphite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                            Surface(
                                onClick = {
                                    launchOlaMapsShortestRouteNavigation(
                                        context = context,
                                        busLocation = uiState.busLocation,
                                        stops = uiState.stops,
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Graphite,
                                modifier = Modifier.testTag("route_stops_launch_maps_button"),
                            ) {
                                Text(
                                    text = "Navigate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricLime,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            uiState.stops.forEach { stop ->
                val badgeText = when (stop.state) {
                    StopState.COMPLETED -> "Completed"
                    StopState.NEXT -> "Next Stop"
                    StopState.UPCOMING -> "Upcoming"
                    StopState.DESTINATION -> "Destination"
                    StopState.SKIPPED -> "Skipped"
                }
                val badgeBg = when (stop.state) {
                    StopState.COMPLETED -> LimeSoft
                    StopState.NEXT -> ElectricLime
                    StopState.SKIPPED -> CoralSoft
                    else -> LightSage
                }
                val badgeFg = when (stop.state) {
                    StopState.SKIPPED -> CoralText
                    StopState.UPCOMING, StopState.DESTINATION -> OnSurfaceMuted
                    else -> Graphite
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, if (stop.state == StopState.NEXT) Graphite else BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (stop.state == StopState.NEXT) Graphite else LightSage),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${stop.index}",
                                        style = MaterialTheme.typography.labelLarge.tabular(),
                                        color = if (stop.state == StopState.NEXT) ElectricLime else Graphite,
                                    )
                                }
                                Column {
                                    Text(
                                        text = stop.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Graphite,
                                    )
                                    Text(
                                        text = stop.subtitle,
                                        style = MaterialTheme.typography.bodySmall.tabular(),
                                        color = OnSurfaceMuted,
                                    )
                                }
                            }
                            RouteSyncPill(
                                text = badgeText,
                                containerColor = badgeBg,
                                contentColor = badgeFg,
                            )
                        }

                        if (stop.state == StopState.NEXT || stop.state == StopState.UPCOMING || stop.state == StopState.DESTINATION) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    onClick = { onUpdateStopState(stop.id, StopState.NEXT) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = WarmIvory,
                                    border = BorderStroke(1.dp, BorderGrey),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("Reached", style = MaterialTheme.typography.labelSmall, color = Graphite)
                                    }
                                }
                                Surface(
                                    onClick = { onUpdateStopState(stop.id, StopState.COMPLETED) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = ElectricLime,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .testTag("complete_stop_${stop.id}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("Completed", style = MaterialTheme.typography.labelSmall, color = Graphite)
                                    }
                                }
                                Surface(
                                    onClick = { onUpdateStopState(stop.id, StopState.SKIPPED) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = CoralSoft,
                                    border = BorderStroke(1.dp, Coral),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("Skip Stop", style = MaterialTheme.typography.labelSmall, color = CoralText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 24 — DriverNotificationsScreen
@Composable
fun DriverNotificationsScreen(
    uiState: RouteSyncUiState,
    onClearAll: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    Scaffold(
        containerColor = WarmIvory,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            DriverBottomBar(
                currentRoute = RouteSyncRoutes.DRIVER_NOTIFICATIONS,
                unreadCount = uiState.unreadDriverNotificationCount,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        RouteSyncCenteredContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(WarmIvory),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Driver Alerts",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Graphite,
                        )
                        Text(
                            text = "${uiState.unreadDriverNotificationCount} operational notices",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = OnSurfaceMuted,
                        )
                    }
                    if (uiState.driverNotifications.isNotEmpty()) {
                        Text(
                            text = "Clear all",
                            style = MaterialTheme.typography.labelMedium.copy(
                                textDecoration = TextDecoration.Underline,
                            ),
                            color = CoralText,
                            modifier = Modifier
                                .clickable {
                                    onClearAll()
                                    onNavigate(RouteSyncRoutes.NO_NOTIFICATIONS)
                                }
                                .padding(4.dp)
                                .testTag("driver_clear_notifications"),
                        )
                    }
                }

                uiState.driverNotifications.forEach { item ->
                    val (icon, iconBg, iconTint) = when (item.type) {
                        NotificationType.DIVERSION -> Triple(Icons.Filled.AltRoute, CoralSoft, CoralText)
                        NotificationType.PASSENGER_UPDATE -> Triple(Icons.Filled.Groups, ElectricLime, Graphite)
                        else -> Triple(Icons.Filled.Schedule, LightSage, OnSurfaceMuted)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, if (item.isUnread) Graphite else BorderGrey),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (item.isUnread) 1f else 0.85f),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iconBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Graphite,
                                )
                                Text(
                                    text = item.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceMuted,
                                )
                                Text(
                                    text = item.time,
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = OnSurfaceMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 25 — DriverCommunicationScreen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DriverCommunicationScreen(
    uiState: RouteSyncUiState,
    onSendDriverReply: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    val driverPresets = listOf(
        "Arriving in 5 mins",
        "At the stop now",
        "Slight traffic delay",
        "Waiting 2 mins",
    )

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding(),
        ) {
            Surface(color = PureWhite) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RouteSyncBackButton(onClick = onBack)
                            Image(
                                painter = painterResource(id = R.drawable.img_avatar_student_1796467942038),
                                contentDescription = uiState.passengerName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, BorderGrey, CircleShape),
                            )
                            Column {
                                Text(
                                    text = uiState.passengerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Graphite,
                                )
                                Text(
                                    text = "Stop: ${uiState.pickupStop}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceMuted,
                                )
                            }
                        }

                        Surface(
                            onClick = { dialPhoneNumber(context, uiState.selectedInstitution.helpline) },
                            shape = RoundedCornerShape(10.dp),
                            color = Graphite,
                            modifier = Modifier.testTag("driver_call_admin_desk"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = null,
                                    tint = ElectricLime,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Admin Desk",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                uiState.chatMessages.forEach { msg ->
                    val fromDriver = !msg.senderIsPassenger
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (fromDriver) Alignment.CenterEnd else Alignment.CenterStart,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (fromDriver) Graphite else PureWhite,
                            border = if (fromDriver) null else BorderStroke(1.dp, BorderGrey),
                            modifier = Modifier.widthIn(max = 290.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (fromDriver) PureWhite else Graphite,
                                )
                                Row(
                                    modifier = Modifier.align(if (fromDriver) Alignment.End else Alignment.Start),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = msg.timestamp,
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = if (fromDriver) LightSage else OnSurfaceMuted,
                                    )
                                    if (fromDriver) {
                                        Icon(
                                            imageVector = Icons.Filled.DoneAll,
                                            contentDescription = "Sent",
                                            tint = ElectricLime,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Surface(color = PureWhite) {
                Column {
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "One-tap driver quick replies (safe while stopped)",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceMuted,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            driverPresets.forEachIndexed { idx, preset ->
                                Surface(
                                    onClick = { onSendDriverReply(preset) },
                                    shape = RoundedCornerShape(9999.dp),
                                    color = LimeSoft,
                                    border = BorderStroke(1.dp, ElectricLime),
                                    modifier = Modifier.testTag("driver_quick_reply_$idx"),
                                ) {
                                    Text(
                                        text = preset,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Graphite,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { draft = it },
                                placeholder = {
                                    Text(
                                        text = "Reply to ${uiState.passengerName}...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurfaceMuted,
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = WarmIvory,
                                    unfocusedContainerColor = WarmIvory,
                                    focusedBorderColor = Graphite,
                                    unfocusedBorderColor = BorderGrey,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                onClick = {
                                    if (draft.isNotBlank()) {
                                        onSendDriverReply(draft)
                                        draft = ""
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = ElectricLime,
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send driver message",
                                        tint = Graphite,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 26 — EndTripScreen
@Composable
fun EndTripScreen(
    uiState: RouteSyncUiState,
    onConfirmEndTrip: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var incidentNote by remember { mutableStateOf(uiState.lastIncidentNote) }

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RouteSyncBackButton(onClick = onCancel)
                    Text(
                        text = "End Trip Summary",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Graphite,
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Graphite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "TRIP METRICS",
                                style = MaterialTheme.typography.labelSmall,
                                color = LightSage,
                            )
                            RouteSyncPill(
                                text = uiState.vehicleNumber,
                                containerColor = ElectricLime,
                                contentColor = Graphite,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TripMetricTile("18.4 km", "Distance", Modifier.weight(1f))
                            TripMetricTile("52 min", "Duration", Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TripMetricTile("${uiState.completedStopCount} / ${uiState.stops.size}", "Stops Completed", Modifier.weight(1f))
                            TripMetricTile("${uiState.boardedPassengerCount}", "Passengers Boarded", Modifier.weight(1f))
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Incident / Delay Note (Optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Graphite,
                    )
                    OutlinedTextField(
                        value = incidentNote,
                        onValueChange = { incidentNote = it },
                        placeholder = {
                            Text(
                                text = "Log traffic delays, route detours, or vehicle notes...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceMuted,
                            )
                        },
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedBorderColor = Graphite,
                            unfocusedBorderColor = BorderGrey,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("end_trip_note_field"),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RouteSyncDestructiveButton(
                    text = "End Trip & Stop GPS",
                    icon = Icons.Filled.StopCircle,
                    solid = true,
                    onClick = { onConfirmEndTrip(incidentNote) },
                    testTag = "confirm_end_trip_button",
                )
                RouteSyncTertiaryButton(
                    text = "Continue Trip",
                    onClick = onCancel,
                    testTag = "cancel_end_trip_button",
                )
            }
        }
    }
}

@Composable
private fun TripMetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDarkElevated,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.tabular(),
                color = ElectricLime,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = LightSage,
            )
        }
    }
}

// 27 — DriverProfileScreen
@Composable
fun DriverProfileScreen(
    uiState: RouteSyncUiState,
    onNavigate: (String) -> Unit,
) {
    Scaffold(
        containerColor = WarmIvory,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            DriverBottomBar(
                currentRoute = RouteSyncRoutes.DRIVER_PROFILE,
                unreadCount = uiState.unreadDriverNotificationCount,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        RouteSyncCenteredContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(WarmIvory),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Driver Profile",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Graphite,
                    )
                    Surface(
                        onClick = { onNavigate(RouteSyncRoutes.SETTINGS) },
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderGrey),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("driver_profile_settings_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Open settings",
                                tint = Graphite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Graphite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_avatar_driver_1796467943182),
                            contentDescription = uiState.driverName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, ElectricLime, CircleShape),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = uiState.driverName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = "Employee ID: ${uiState.driverId}",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = LightSage,
                            )
                            RouteSyncPill(
                                text = "Verified Fleet Driver",
                                containerColor = ElectricLime,
                                contentColor = Graphite,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        KeyValueDetailRow("Institution", uiState.selectedInstitution.name)
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        KeyValueDetailRow("Assigned Vehicle", uiState.vehicleNumber, tabular = true)
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        KeyValueDetailRow("Vehicle Model", uiState.vehicleModel)
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        KeyValueDetailRow("Assigned Route", uiState.routeName)
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        KeyValueDetailRow("Registered Phone", uiState.driverPhone, tabular = true)
                    }
                }

                RouteSyncDestructiveButton(
                    text = "Logout",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    onClick = { onNavigate(RouteSyncRoutes.LOGOUT_CONFIRMATION) },
                    testTag = "driver_logout_button",
                )
            }
        }
    }
}
