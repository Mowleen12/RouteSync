package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AttendanceStatus
import com.example.model.NotificationType
import com.example.model.StopState
import com.example.navigation.RouteSyncRoutes
import com.example.ui.components.PassengerBottomBar
import com.example.ui.components.RouteSyncBackButton
import com.example.ui.components.RouteSyncCenteredContainer
import com.example.ui.components.RouteSyncOlaMap
import com.example.ui.components.RouteSyncPill
import com.example.ui.components.RouteSyncSecondaryButton
import com.example.ui.components.dialPhoneNumber
import com.example.ui.components.tabular
import com.example.ui.theme.BorderGrey
import com.example.ui.theme.Coral
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralText
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.Graphite
import com.example.ui.theme.LightSage
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OnSurfaceMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceDarkElevated
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.RouteSyncUiState

// 09 — PassengerHomeDashboardScreen
@Composable
fun PassengerHomeDashboardScreen(
    uiState: RouteSyncUiState,
    onNavigate: (String) -> Unit,
) {
    val firstName = uiState.passengerName.split(" ").firstOrNull { it != "Dr." } ?: "Aarav"
    Scaffold(
        containerColor = WarmIvory,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            PassengerBottomBar(
                currentRoute = RouteSyncRoutes.PASSENGER_HOME,
                unreadCount = uiState.unreadPassengerNotificationCount,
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
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Graphite),
                            )
                            Text(
                                text = "RouteSync",
                                style = MaterialTheme.typography.labelMedium,
                                color = Graphite,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Good morning, $firstName",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Graphite,
                        )
                        Text(
                            text = "Sat, 05 Dec • ${uiState.selectedInstitution.name}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = OnSurfaceMuted,
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_student_1796467942038),
                        contentDescription = "Open profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(1.dp, BorderGrey, CircleShape)
                            .clickable { onNavigate(RouteSyncRoutes.PROFILE) }
                            .testTag("home_profile_avatar"),
                    )
                }

                // Graphite Journey Status Panel
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Graphite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journey_status_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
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
                                    text = uiState.routeName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightSage,
                                )
                            }
                            RouteSyncPill(
                                text = if (uiState.isTripActive) "On the Way" else "Scheduled",
                                containerColor = ElectricLime,
                                contentColor = Graphite,
                                dotColor = Graphite,
                            )
                        }

                        HorizontalDivider(color = SurfaceDarkElevated, thickness = 1.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Column {
                                Text(
                                    text = "Estimated Arrival",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightSage,
                                )
                                Text(
                                    text = if (uiState.isTripActive) "08:53 AM" else "04:30 PM",
                                    style = MaterialTheme.typography.displayMedium.tabular(),
                                    color = ElectricLime,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Scheduled Pickup",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightSage,
                                )
                                Text(
                                    text = "08:45 AM",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    color = PureWhite,
                                )
                            }
                        }

                        HorizontalDivider(color = SurfaceDarkElevated, thickness = 1.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = ElectricLime,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = "Next Pickup",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LightSage,
                                    )
                                    Text(
                                        text = uiState.nextStop.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                    )
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier
                                    .clickable { onNavigate(RouteSyncRoutes.DRIVER_VEHICLE_DETAILS) }
                                    .padding(4.dp)
                                    .testTag("home_driver_link"),
                            ) {
                                Text(
                                    text = "Driver",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightSage,
                                )
                                Text(
                                    text = uiState.driverName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        textDecoration = TextDecoration.Underline,
                                    ),
                                    color = PureWhite,
                                )
                            }
                        }
                    }
                }

                // Live Map Preview Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderGrey),
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp),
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
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                RouteSyncPill(
                                    text = "1.4 km away • 8 min",
                                    containerColor = PureWhite,
                                    contentColor = Graphite,
                                    borderColor = BorderGrey,
                                )
                                RouteSyncPill(
                                    text = "GPS 12s ago",
                                    containerColor = Graphite,
                                    contentColor = PureWhite,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                Button(
                                    onClick = {
                                        if (uiState.isTripActive) {
                                            onNavigate(RouteSyncRoutes.LIVE_BUS_TRACKING)
                                        } else {
                                            onNavigate(RouteSyncRoutes.NO_ACTIVE_TRIP)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricLime,
                                        contentColor = Graphite,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("track_your_bus_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NearMe,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Track Your Bus",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }
                }

                // Attendance Summary Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderGrey),
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Today's Attendance",
                                style = MaterialTheme.typography.titleMedium,
                                color = Graphite,
                            )
                            Text(
                                text = "Update",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    textDecoration = TextDecoration.Underline,
                                ),
                                color = Graphite,
                                modifier = Modifier
                                    .clickable { onNavigate(RouteSyncRoutes.ATTENDANCE) }
                                    .padding(4.dp)
                                    .testTag("home_attendance_update"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AttendanceSummaryTile(
                                label = "Morning Pickup",
                                status = uiState.morningStatus,
                                modifier = Modifier.weight(1f),
                            )
                            AttendanceSummaryTile(
                                label = "Evening Drop-off",
                                status = uiState.eveningSelection,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Quick Actions Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickActionTile(
                        icon = Icons.Filled.MyLocation,
                        label = "Track",
                        onClick = { onNavigate(RouteSyncRoutes.LIVE_BUS_TRACKING) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_track",
                    )
                    QuickActionTile(
                        icon = Icons.Filled.FactCheck,
                        label = "Attend",
                        onClick = { onNavigate(RouteSyncRoutes.ATTENDANCE) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_attend",
                    )
                    QuickActionTile(
                        icon = Icons.Filled.Chat,
                        label = "Driver",
                        onClick = { onNavigate(RouteSyncRoutes.COMMUNICATION) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_driver",
                    )
                    QuickActionTile(
                        icon = Icons.Filled.Emergency,
                        label = "SOS",
                        containerColor = CoralSoft,
                        borderColor = Coral,
                        contentColor = CoralText,
                        onClick = { onNavigate(RouteSyncRoutes.EMERGENCY_ASSISTANCE) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_sos",
                    )
                }
            }
        }
    }
}

@Composable
private fun AttendanceSummaryTile(
    label: String,
    status: AttendanceStatus,
    modifier: Modifier = Modifier,
) {
    val isPresent = status == AttendanceStatus.PRESENT
    val isAbsent = status == AttendanceStatus.ABSENT
    val bg = when {
        isPresent -> LimeSoft
        isAbsent -> CoralSoft
        else -> LightSage
    }
    val dotColor = when {
        isPresent -> Graphite
        isAbsent -> CoralText
        else -> MutedSage
    }
    val textColor = when {
        isPresent -> Graphite
        isAbsent -> CoralText
        else -> OnSurfaceMuted
    }
    val valueText = when (status) {
        AttendanceStatus.PRESENT -> "Present"
        AttendanceStatus.ABSENT -> "Absent"
        AttendanceStatus.PENDING -> "Pending"
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = if (isPresent || isAbsent) BorderStroke(1.dp, BorderGrey) else null,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PureWhite,
    borderColor: Color = BorderGrey,
    contentColor: Color = Graphite,
    testTag: String = "quick_action",
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

// 10 — LiveBusTrackingScreen
@Composable
fun LiveBusTrackingScreen(
    uiState: RouteSyncUiState,
    onNavigate: (String) -> Unit,
) {
    val context = LocalContext.current
    var recenterTrigger by remember { mutableIntStateOf(0) }
    Scaffold(
        containerColor = LightSage,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            PassengerBottomBar(
                currentRoute = RouteSyncRoutes.LIVE_BUS_TRACKING,
                unreadCount = uiState.unreadPassengerNotificationCount,
                onNavigate = onNavigate,
            )
        },
    ) { innerPadding ->
        RouteSyncCenteredContainer(modifier = Modifier.padding(innerPadding)) {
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
                )

                // Top floating status bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderGrey),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ElectricLime)
                                    .border(1.dp, Graphite, CircleShape),
                            )
                            Column {
                                Text(
                                    text = "On the Way • ${uiState.shortestPath.totalDistanceKm} km left",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = Graphite,
                                )
                                Text(
                                    text = "GPS live • ETA ${uiState.nextStop.etaMinutes} min",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = OnSurfaceMuted,
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { recenterTrigger++ },
                            shape = RoundedCornerShape(12.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, BorderGrey),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tracking_recenter_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.MyLocation,
                                    contentDescription = "Recenter route map",
                                    tint = Graphite,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        Surface(
                            onClick = { onNavigate(RouteSyncRoutes.DAILY_SCHEDULE) },
                            shape = RoundedCornerShape(12.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, BorderGrey),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tracking_schedule_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Route,
                                    contentDescription = "View stops and schedule",
                                    tint = Graphite,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Bottom floating Graphite info panel
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Graphite,
                    border = BorderStroke(1.dp, SurfaceDarkElevated),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${uiState.vehicleNumber} • Sector 18 – Campus",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = LightSage,
                                )
                                Text(
                                    text = "Next: ${uiState.nextStop.name}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "ETA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightSage,
                                )
                                Text(
                                    text = "08:53 AM",
                                    style = MaterialTheme.typography.headlineLarge.tabular(),
                                    color = ElectricLime,
                                )
                            }
                        }

                        // Upcoming stops pill strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            uiState.stops.filter { it.state != StopState.COMPLETED && it.state != StopState.SKIPPED }
                                .forEach { stop ->
                                    val isNext = stop.state == StopState.NEXT
                                    RouteSyncPill(
                                        text = "${stop.index}. ${stop.name} (${stop.etaMinutes} min)",
                                        containerColor = if (isNext) ElectricLime else SurfaceDarkElevated,
                                        contentColor = if (isNext) Graphite else WarmIvory,
                                    )
                                }
                        }

                        HorizontalDivider(color = SurfaceDarkElevated, thickness = 1.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigate(RouteSyncRoutes.DRIVER_VEHICLE_DETAILS) }
                                    .testTag("tracking_driver_details"),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_avatar_driver_1796467943182),
                                    contentDescription = uiState.driverName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, SurfaceDarkElevated, CircleShape),
                                )
                                Column {
                                    Text(
                                        text = uiState.driverName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                    )
                                    Text(
                                        text = "Driver • Verified",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LightSage,
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    onClick = { dialPhoneNumber(context, uiState.driverPhone) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDarkElevated,
                                    modifier = Modifier.testTag("tracking_call_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = "Call Driver",
                                            tint = WarmIvory,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Call",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = WarmIvory,
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { onNavigate(RouteSyncRoutes.COMMUNICATION) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = ElectricLime,
                                    modifier = Modifier.testTag("tracking_message_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Chat,
                                            contentDescription = "Message Driver",
                                            tint = Graphite,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Message",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Graphite,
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

// 11 — AttendanceScreen
@Composable
fun AttendanceScreen(
    uiState: RouteSyncUiState,
    onSetMorningStatus: (AttendanceStatus) -> Unit,
    onSetEveningSelection: (AttendanceStatus) -> Unit,
    onSubmitEvening: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    Scaffold(
        containerColor = WarmIvory,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            PassengerBottomBar(
                currentRoute = RouteSyncRoutes.ATTENDANCE,
                unreadCount = uiState.unreadPassengerNotificationCount,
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
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sat, 05 Dec 2026",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = OnSurfaceMuted,
                        )
                        Text(
                            text = "Daily Attendance",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Graphite,
                        )
                        Text(
                            text = "${uiState.vehicleNumber} • ${uiState.routeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceMuted,
                        )
                    }
                    RouteSyncPill(
                        text = "Transport Only",
                        containerColor = LightSage,
                        contentColor = OnSurfaceMuted,
                    )
                }

                // Morning Pickup Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Morning Pickup",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Graphite,
                                )
                                Text(
                                    text = "${uiState.pickupStop} • 08:45 AM",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = OnSurfaceMuted,
                                )
                            }
                            RouteSyncPill(
                                text = if (uiState.morningLockedByCutoff) "Locked" else "Submitted",
                                containerColor = if (uiState.morningLockedByCutoff) LightSage else LimeSoft,
                                contentColor = Graphite,
                                borderColor = BorderGrey,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AttendanceToggleButton(
                                text = "PRESENT",
                                icon = Icons.Filled.CheckCircle,
                                selected = uiState.morningStatus == AttendanceStatus.PRESENT,
                                isPositive = true,
                                onClick = {
                                    if (uiState.morningLockedByCutoff) {
                                        onNavigate(RouteSyncRoutes.ATTENDANCE_ALREADY_SUBMITTED)
                                    } else {
                                        onSetMorningStatus(AttendanceStatus.PRESENT)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "am_present_button",
                            )
                            AttendanceToggleButton(
                                text = "ABSENT",
                                icon = Icons.Filled.Cancel,
                                selected = uiState.morningStatus == AttendanceStatus.ABSENT,
                                isPositive = false,
                                onClick = {
                                    if (uiState.morningLockedByCutoff) {
                                        onNavigate(RouteSyncRoutes.ATTENDANCE_ALREADY_SUBMITTED)
                                    } else {
                                        onSetMorningStatus(AttendanceStatus.ABSENT)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "am_absent_button",
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmIvory,
                            border = BorderStroke(1.dp, BorderGrey),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Driver Boarding Verification",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceMuted,
                                )
                                Text(
                                    text = "Awaiting Boarding",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnSurfaceMuted,
                                )
                            }
                        }
                    }
                }

                // Evening Drop-off Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Evening Drop-off",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Graphite,
                                )
                                Text(
                                    text = "University Gate 2 • Cutoff 03:30 PM",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = OnSurfaceMuted,
                                )
                            }
                            RouteSyncPill(
                                text = if (uiState.eveningSubmitted) "Submitted" else "Pending",
                                containerColor = if (uiState.eveningSubmitted) LimeSoft else LightSage,
                                contentColor = if (uiState.eveningSubmitted) Graphite else OnSurfaceMuted,
                                borderColor = if (uiState.eveningSubmitted) BorderGrey else null,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AttendanceToggleButton(
                                text = "PRESENT",
                                icon = Icons.Filled.CheckCircle,
                                selected = uiState.eveningSelection == AttendanceStatus.PRESENT,
                                isPositive = true,
                                onClick = { onSetEveningSelection(AttendanceStatus.PRESENT) },
                                modifier = Modifier.weight(1f),
                                testTag = "pm_present_button",
                            )
                            AttendanceToggleButton(
                                text = "ABSENT",
                                icon = Icons.Filled.Cancel,
                                selected = uiState.eveningSelection == AttendanceStatus.ABSENT,
                                isPositive = false,
                                onClick = { onSetEveningSelection(AttendanceStatus.ABSENT) },
                                modifier = Modifier.weight(1f),
                                testTag = "pm_absent_button",
                            )
                        }

                        RouteSyncSecondaryButton(
                            text = "Submit Evening Attendance",
                            onClick = onSubmitEvening,
                            testTag = "submit_evening_attendance_button",
                        )
                    }
                }

                // Recent History
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Recent History",
                        style = MaterialTheme.typography.titleMedium,
                        color = Graphite,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderGrey),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            uiState.attendanceHistory.forEachIndexed { idx, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.dateLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Graphite,
                                        )
                                        Text(
                                            text = entry.summary,
                                            style = MaterialTheme.typography.bodySmall.tabular(),
                                            color = OnSurfaceMuted,
                                        )
                                    }
                                    RouteSyncPill(
                                        text = entry.badgeLabel,
                                        containerColor = if (entry.isPositive) ElectricLime else CoralSoft,
                                        contentColor = if (entry.isPositive) Graphite else CoralText,
                                    )
                                }
                                if (idx < uiState.attendanceHistory.lastIndex) {
                                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceToggleButton(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    isPositive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    val bg = when {
        selected && isPositive -> ElectricLime
        selected && !isPositive -> CoralSoft
        else -> LightSage
    }
    val fg = when {
        selected && !isPositive -> CoralText
        selected && isPositive -> Graphite
        else -> OnSurfaceMuted
    }
    val border = when {
        selected && isPositive -> Graphite
        selected && !isPositive -> Coral
        else -> BorderGrey
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
            .height(50.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
            )
        }
    }
}

// 12 — DailyScheduleScreen
@Composable
fun DailyScheduleScreen(
    uiState: RouteSyncUiState,
    onSelectDay: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val selectedDay = uiState.scheduleDays.getOrElse(uiState.selectedScheduleDayIndex) {
        uiState.scheduleDays.last()
    }

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RouteSyncBackButton(onClick = onBack)
                Text(
                    text = "Daily Schedule",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Graphite,
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            // Weekly strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                uiState.scheduleDays.forEachIndexed { idx, day ->
                    val selected = idx == uiState.selectedScheduleDayIndex
                    Surface(
                        onClick = { onSelectDay(idx) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Graphite else PureWhite,
                        border = BorderStroke(1.dp, if (selected) Graphite else BorderGrey),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("schedule_day_$idx"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = day.dayShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) LightSage else OnSurfaceMuted,
                            )
                            Text(
                                text = day.dayNumber,
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = if (selected) ElectricLime else Graphite,
                            )
                        }
                    }
                }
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
                            text = "Assigned Bus & Route",
                            style = MaterialTheme.typography.labelSmall,
                            color = LightSage,
                        )
                        Text(
                            text = "${uiState.vehicleNumber} • Sector 18 – Campus",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = PureWhite,
                        )
                    }
                    RouteSyncPill(
                        text = "Active",
                        containerColor = ElectricLime,
                        contentColor = Graphite,
                    )
                }
            }

            // Morning Pickup Timeline
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Morning Pickup",
                    style = MaterialTheme.typography.titleMedium,
                    color = Graphite,
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TimelineStopRow(
                            title = uiState.pickupStop,
                            subtitle = "Pickup Location • Gate 1",
                            time = selectedDay.morningPickupTime,
                            subTime = selectedDay.morningEtaTime,
                            dotColor = ElectricLime,
                            dotBorder = Graphite,
                            showConnector = true,
                        )
                        TimelineStopRow(
                            title = uiState.selectedInstitution.name,
                            subtitle = "Drop-off • Academic Block",
                            time = selectedDay.morningArrivalTime,
                            subTime = null,
                            dotColor = Graphite,
                            dotBorder = Graphite,
                            showConnector = false,
                        )
                    }
                }
            }

            // Evening Drop-off Timeline
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Evening Drop-off",
                    style = MaterialTheme.typography.titleMedium,
                    color = Graphite,
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TimelineStopRow(
                            title = uiState.selectedInstitution.name,
                            subtitle = "Departure • Bay 4",
                            time = selectedDay.eveningDepartTime,
                            subTime = null,
                            dotColor = LightSage,
                            dotBorder = OnSurfaceMuted,
                            showConnector = true,
                        )
                        TimelineStopRow(
                            title = uiState.pickupStop,
                            subtitle = "Drop-off Location",
                            time = selectedDay.eveningArrivalTime,
                            subTime = null,
                            dotColor = LightSage,
                            dotBorder = OnSurfaceMuted,
                            showConnector = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineStopRow(
    title: String,
    subtitle: String,
    time: String,
    subTime: String?,
    dotColor: Color,
    dotBorder: Color,
    showConnector: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(2.dp, dotBorder, CircleShape),
            )
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(44.dp)
                        .padding(vertical = 4.dp)
                        .background(BorderGrey),
                )
            }
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Graphite,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = Graphite,
                )
                if (subTime != null) {
                    Text(
                        text = subTime,
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = OnSurfaceMuted,
                    )
                }
            }
        }
    }
}

// 13 — DriverVehicleDetailsScreen
@Composable
fun DriverVehicleDetailsScreen(
    uiState: RouteSyncUiState,
    onBack: () -> Unit,
    onMessageDriver: () -> Unit,
) {
    val context = LocalContext.current

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RouteSyncBackButton(onClick = onBack)
                Text(
                    text = "Driver & Vehicle",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Graphite,
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            // Driver Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Graphite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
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
                            RouteSyncPill(
                                text = "Assigned Driver",
                                containerColor = ElectricLime,
                                contentColor = Graphite,
                            )
                            Text(
                                text = uiState.driverName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = uiState.driverPhone,
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = LightSage,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = { dialPhoneNumber(context, uiState.driverPhone) },
                            shape = RoundedCornerShape(12.dp),
                            color = ElectricLime,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("call_driver_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = null,
                                    tint = Graphite,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Call Driver",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Graphite,
                                )
                            }
                        }

                        Surface(
                            onClick = onMessageDriver,
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceDarkElevated,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("message_driver_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Chat,
                                    contentDescription = null,
                                    tint = WarmIvory,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Message",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmIvory,
                                )
                            }
                        }
                    }
                }
            }

            // Vehicle Details
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    KeyValueDetailRow("Registration Number", uiState.vehicleNumber, tabular = true)
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                    KeyValueDetailRow("Vehicle Model", uiState.vehicleModel)
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                    KeyValueDetailRow("Assigned Route", "Sector 18 – Campus")
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { dialPhoneNumber(context, uiState.selectedInstitution.helpline) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Transport Helpline",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceMuted,
                        )
                        Text(
                            text = uiState.selectedInstitution.helpline,
                            style = MaterialTheme.typography.labelLarge.tabular().copy(
                                textDecoration = TextDecoration.Underline,
                            ),
                            color = CoralText,
                        )
                    }
                }
            }

            Text(
                text = "Driver details are limited to institution-authorised transport contacts.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun KeyValueDetailRow(
    label: String,
    value: String,
    tabular: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceMuted,
        )
        Text(
            text = value,
            style = if (tabular) MaterialTheme.typography.labelLarge.tabular() else MaterialTheme.typography.labelLarge,
            color = Graphite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// 14 — NotificationsScreen
@Composable
fun NotificationsScreen(
    uiState: RouteSyncUiState,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val grouped = uiState.passengerNotifications.groupBy { it.group }

    Scaffold(
        containerColor = WarmIvory,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            PassengerBottomBar(
                currentRoute = RouteSyncRoutes.NOTIFICATIONS,
                unreadCount = uiState.unreadPassengerNotificationCount,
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
                    Column {
                        Text(
                            text = "Notifications",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Graphite,
                        )
                        Text(
                            text = "${uiState.unreadPassengerNotificationCount} unread alerts",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = OnSurfaceMuted,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Mark all as read",
                            style = MaterialTheme.typography.labelMedium.copy(
                                textDecoration = TextDecoration.Underline,
                            ),
                            color = Graphite,
                            modifier = Modifier
                                .clickable { onMarkAllRead() }
                                .padding(4.dp)
                                .testTag("mark_all_read_button"),
                        )
                        if (uiState.passengerNotifications.isNotEmpty()) {
                            Text(
                                text = "Clear",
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
                                    .testTag("clear_notifications_button"),
                            )
                        }
                    }
                }

                grouped.forEach { (groupName, items) ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = groupName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceMuted,
                        )
                        items.forEach { item ->
                            val (icon, iconBg, iconTint) = when (item.type) {
                                NotificationType.APPROACHING -> Triple(Icons.Filled.DirectionsBus, ElectricLime, Graphite)
                                NotificationType.DELAYED -> Triple(Icons.Filled.Schedule, CoralSoft, CoralText)
                                NotificationType.TRIP_STARTED -> Triple(Icons.Filled.PlayCircle, Graphite, ElectricLime)
                                NotificationType.REMINDER -> Triple(Icons.Filled.EventAvailable, LightSage, OnSurfaceMuted)
                                else -> Triple(Icons.Filled.CheckCircle, LightSage, OnSurfaceMuted)
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, if (item.isUnread && item.type == NotificationType.APPROACHING) Graphite else BorderGrey),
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
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Graphite,
                                            )
                                            if (item.isUnread) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(if (item.type == NotificationType.DELAYED) Coral else ElectricLime)
                                                        .border(1.dp, Graphite, CircleShape),
                                                )
                                            }
                                        }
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
    }
}
