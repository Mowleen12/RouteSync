package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AttendanceStatus
import com.example.navigation.RouteSyncRoutes
import com.example.ui.components.RouteSyncBackButton
import com.example.ui.components.RouteSyncCenteredContainer
import com.example.ui.components.RouteSyncDestructiveButton
import com.example.ui.components.RouteSyncPill
import com.example.ui.components.RouteSyncPrimaryButton
import com.example.ui.components.RouteSyncSecondaryButton
import com.example.ui.components.RouteSyncTertiaryButton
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
import java.util.Locale

@Composable
private fun CenteredStateScaffold(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    description: String,
    onBack: (() -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
    cardContent: (@Composable () -> Unit)? = null,
    actions: @Composable () -> Unit,
) {
    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            if (onBack != null) {
                RouteSyncBackButton(onClick = onBack)
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                badge?.invoke()

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(36.dp),
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Graphite,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceMuted,
                    textAlign = TextAlign.Center,
                )

                cardContent?.invoke()
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                actions()
            }
        }
    }
}

// 28 — NoVehicleAssignedScreen
@Composable
fun NoVehicleAssignedScreen(
    uiState: RouteSyncUiState,
    onRefreshAssignment: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    CenteredStateScaffold(
        icon = Icons.Filled.DirectionsBus,
        iconBg = LightSage,
        iconTint = Graphite,
        title = "No vehicle assigned",
        description = "Your ${uiState.selectedInstitution.name} account does not currently have an active bus or route assigned. Contact your transport coordinator to map your pass.",
        onBack = onBack,
        actions = {
            RouteSyncPrimaryButton(
                text = "Contact Transport Desk",
                icon = Icons.Filled.Call,
                onClick = { dialPhoneNumber(context, uiState.selectedInstitution.helpline) },
                testTag = "no_vehicle_contact_desk",
            )
            RouteSyncTertiaryButton(
                text = "Refresh Assignment",
                icon = Icons.Filled.Refresh,
                onClick = onRefreshAssignment,
                testTag = "no_vehicle_refresh",
            )
        },
    )
}

// 29 — NoActiveTripScreen
@Composable
fun NoActiveTripScreen(
    onViewSchedule: () -> Unit,
    onBack: () -> Unit,
) {
    CenteredStateScaffold(
        icon = Icons.Filled.Schedule,
        iconBg = Graphite,
        iconTint = ElectricLime,
        title = "No active trip right now",
        description = "Your shuttle is currently in standby between scheduled institutional shifts.",
        onBack = onBack,
        cardContent = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Graphite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "NEXT SCHEDULED PICKUP",
                        style = MaterialTheme.typography.labelSmall,
                        color = LightSage,
                    )
                    Text(
                        text = "04:30 PM",
                        style = MaterialTheme.typography.headlineLarge.tabular(),
                        color = ElectricLime,
                    )
                    Text(
                        text = "Sharda University Bay 4 → Botanical Garden",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite,
                    )
                }
            }
        },
        actions = {
            RouteSyncPrimaryButton(
                text = "View Daily Schedule",
                onClick = onViewSchedule,
                testTag = "no_active_trip_schedule",
            )
            RouteSyncTertiaryButton(
                text = "Back to Home",
                onClick = onBack,
            )
        },
    )
}

// 30 — BusOfflineScreen
@Composable
fun BusOfflineScreen(
    uiState: RouteSyncUiState,
    onRetryLiveTracking: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    CenteredStateScaffold(
        icon = Icons.Filled.CloudOff,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "Bus ${uiState.vehicleNumber} is offline",
        description = "Live GPS telemetry has temporarily paused. Last known location was recorded along ${uiState.routeName}.",
        onBack = onBack,
        cardContent = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "LAST GPS UPDATE",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                    Text(
                        text = "08:38 AM • Near Sector 18 Crossing",
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = Graphite,
                    )
                }
            }
        },
        actions = {
            RouteSyncPrimaryButton(
                text = "Retry Live Tracking",
                icon = Icons.Filled.Refresh,
                onClick = onRetryLiveTracking,
                testTag = "bus_offline_retry",
            )
            RouteSyncSecondaryButton(
                text = "Call ${uiState.driverName}",
                icon = Icons.Filled.Call,
                onClick = { dialPhoneNumber(context, uiState.driverPhone) },
                testTag = "bus_offline_call_driver",
            )
        },
    )
}

// 31 — GpsSignalLostScreen
@Composable
fun GpsSignalLostScreen(
    uiState: RouteSyncUiState,
    onReconnectGps: () -> Unit,
    onBack: () -> Unit,
) {
    val mins = uiState.tripElapsedSeconds / 60
    val secs = uiState.tripElapsedSeconds % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)

    CenteredStateScaffold(
        icon = Icons.Filled.GpsOff,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "GPS Interrupted",
        description = "Driver GPS telemetry lost satellite lock near an underpass. Keep the active trip running while RouteSync reconnects.",
        onBack = onBack,
        badge = {
            RouteSyncPill(
                text = "Driver Mode",
                containerColor = Graphite,
                contentColor = ElectricLime,
            )
        },
        cardContent = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Graphite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "TRIP TIMER",
                            style = MaterialTheme.typography.labelSmall,
                            color = LightSage,
                        )
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.headlineMedium.tabular(),
                            color = PureWhite,
                        )
                    }
                    RouteSyncPill(
                        text = uiState.vehicleNumber,
                        containerColor = SurfaceDarkElevated,
                        contentColor = ElectricLime,
                    )
                }
            }
        },
        actions = {
            RouteSyncPrimaryButton(
                text = "Reconnect GPS",
                icon = Icons.Filled.Refresh,
                onClick = onReconnectGps,
                testTag = "gps_lost_reconnect",
            )
        },
    )
}

// 32 — InternetConnectionLostScreen
@Composable
fun InternetConnectionLostScreen(
    onRetryConnection: () -> Unit,
    onViewCachedSchedule: () -> Unit,
) {
    CenteredStateScaffold(
        icon = Icons.Filled.WifiOff,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "You're offline",
        description = "Live GPS updates and attendance submissions require an active network connection. You can still review your cached daily timetable.",
        actions = {
            RouteSyncPrimaryButton(
                text = "Retry Connection",
                icon = Icons.Filled.Refresh,
                onClick = onRetryConnection,
                testTag = "offline_retry_button",
            )
            RouteSyncTertiaryButton(
                text = "View Cached Schedule",
                onClick = onViewCachedSchedule,
                testTag = "offline_cached_schedule_button",
            )
        },
    )
}

// 33 — LocationPermissionDeniedScreen
@Composable
fun LocationPermissionDeniedScreen(
    onContinueWithoutLocation: () -> Unit,
) {
    val context = LocalContext.current
    CenteredStateScaffold(
        icon = Icons.Filled.LocationOff,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "Location access is turned off",
        description = "RouteSync uses device location to orient pickup maps and show your distance to ${"Botanical Garden"}. You can enable permission in Android Settings.",
        actions = {
            RouteSyncPrimaryButton(
                text = "Open Device Settings",
                icon = Icons.Filled.Settings,
                onClick = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null),
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(intent) }
                },
                testTag = "open_device_settings_button",
            )
            RouteSyncTertiaryButton(
                text = "Continue Without Location",
                onClick = onContinueWithoutLocation,
                testTag = "continue_without_location_button",
            )
        },
    )
}

// 34 — AttendanceSubmittedScreen
@Composable
fun AttendanceSubmittedScreen(
    uiState: RouteSyncUiState,
    onBackToHome: () -> Unit,
) {
    val statusLabel = when (uiState.eveningSelection) {
        AttendanceStatus.ABSENT -> "ABSENT"
        else -> "PRESENT"
    }
    CenteredStateScaffold(
        icon = Icons.Filled.CheckCircle,
        iconBg = ElectricLime,
        iconTint = Graphite,
        title = "Attendance Confirmed",
        description = "Your shuttle attendance has been synced with ${uiState.driverName} and ${uiState.selectedInstitution.name} Transport Desk.",
        cardContent = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Graphite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Evening Drop-off • Sat, 05 Dec",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                        )
                        RouteSyncPill(
                            text = statusLabel,
                            containerColor = ElectricLime,
                            contentColor = Graphite,
                        )
                    }
                    Text(
                        text = "Verified by driver at pickup • Bus ${uiState.vehicleNumber}",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = LightSage,
                    )
                }
            }
        },
        actions = {
            RouteSyncPrimaryButton(
                text = "Back to Home",
                onClick = onBackToHome,
                testTag = "attendance_confirmed_home",
            )
        },
    )
}

// 35 — AttendanceAlreadySubmittedScreen
@Composable
fun AttendanceAlreadySubmittedScreen(
    onNotifyDriver: () -> Unit,
    onBackToAttendance: () -> Unit,
) {
    CenteredStateScaffold(
        icon = Icons.Filled.LockClock,
        iconBg = LightSage,
        iconTint = Graphite,
        title = "Attendance Locked",
        description = "The 07:30 AM cutoff passed for morning pickup changes. Your recorded status is already shared with the driver manifest.",
        cardContent = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "RECORDED STATUS",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                    Text(
                        text = "PRESENT • 07:30 AM cutoff passed",
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = Graphite,
                    )
                }
            }
        },
        actions = {
            RouteSyncSecondaryButton(
                text = "Notify Driver Instead",
                onClick = onNotifyDriver,
                testTag = "attendance_locked_notify_driver",
            )
            RouteSyncTertiaryButton(
                text = "Back to Attendance",
                onClick = onBackToAttendance,
                testTag = "attendance_locked_back",
            )
        },
    )
}

// 36 — AttendanceSubmissionFailedScreen
@Composable
fun AttendanceSubmissionFailedScreen(
    onTryAgain: () -> Unit,
    onBackToHome: () -> Unit,
) {
    CenteredStateScaffold(
        icon = Icons.Filled.ErrorOutline,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "Sync Failed",
        description = "We could not reach the institutional attendance server before timeout. Your status has not been saved yet.",
        cardContent = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CoralSoft,
                border = BorderStroke(1.dp, Coral),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Error code: RS-SYNC-504 • Please verify your network connection and retry.",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = CoralText,
                    modifier = Modifier.padding(16.dp),
                )
            }
        },
        actions = {
            RouteSyncPrimaryButton(
                text = "Try Submitting Again",
                icon = Icons.Filled.Refresh,
                onClick = onTryAgain,
                testTag = "attendance_failed_retry",
            )
            RouteSyncTertiaryButton(
                text = "Back to Home",
                onClick = onBackToHome,
            )
        },
    )
}

// 37 — TripCancelledScreen
@Composable
fun TripCancelledScreen(
    uiState: RouteSyncUiState,
    onCheckEveningSchedule: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    CenteredStateScaffold(
        icon = Icons.Filled.EventBusy,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "Morning trip cancelled",
        description = "Today's morning trip for Bus ${uiState.vehicleNumber} was cancelled by ${uiState.selectedInstitution.name} Transport Desk due to route rescheduling.",
        onBack = onBack,
        actions = {
            RouteSyncDestructiveButton(
                text = "Contact Transport Helpline",
                icon = Icons.Filled.Call,
                solid = true,
                onClick = { dialPhoneNumber(context, uiState.selectedInstitution.helpline) },
                testTag = "trip_cancelled_helpline",
            )
            RouteSyncTertiaryButton(
                text = "Check Evening Schedule",
                onClick = onCheckEveningSchedule,
                testTag = "trip_cancelled_schedule",
            )
        },
    )
}

// 38 — NoNotificationsScreen
@Composable
fun NoNotificationsScreen(
    onNotificationPreferences: () -> Unit,
    onRestoreSamples: () -> Unit,
    onBack: () -> Unit,
) {
    CenteredStateScaffold(
        icon = Icons.Filled.NotificationsOff,
        iconBg = LightSage,
        iconTint = Graphite,
        title = "All caught up",
        description = "You have no active bus approach, delay, or attendance alerts right now.",
        onBack = onBack,
        actions = {
            RouteSyncSecondaryButton(
                text = "Notification Preferences",
                icon = Icons.Filled.Settings,
                onClick = onNotificationPreferences,
                testTag = "empty_notifications_preferences",
            )
            RouteSyncTertiaryButton(
                text = "Restore Sample Alerts",
                icon = Icons.Filled.Refresh,
                onClick = onRestoreSamples,
                testTag = "empty_notifications_restore",
            )
        },
    )
}

// 39 — EmptyChatScreen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmptyChatScreen(
    uiState: RouteSyncUiState,
    onSendPreset: (String) -> Unit,
    onBack: () -> Unit,
) {
    val presets = listOf(
        "I am coming.",
        "I have reached the pickup point.",
        "I will be 5 minutes late.",
    )
    CenteredStateScaffold(
        icon = Icons.Filled.ChatBubbleOutline,
        iconBg = LimeSoft,
        iconTint = Graphite,
        title = "No messages yet",
        description = "Send a quick route update to ${uiState.driverName} (${uiState.vehicleNumber}). Messages stay within your authorised trip.",
        onBack = onBack,
        cardContent = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presets.forEachIndexed { idx, preset ->
                    Surface(
                        onClick = { onSendPreset(preset) },
                        shape = RoundedCornerShape(9999.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderGrey),
                        modifier = Modifier.testTag("empty_chat_preset_$idx"),
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelLarge,
                            color = Graphite,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        },
        actions = {
            RouteSyncTertiaryButton(
                text = "Back",
                onClick = onBack,
            )
        },
    )
}

// 40 — MessageDeliveryFailedScreen
@Composable
fun MessageDeliveryFailedScreen(
    uiState: RouteSyncUiState,
    onRetryMessage: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    CenteredStateScaffold(
        icon = Icons.Filled.ErrorOutline,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "Message not delivered",
        description = "Your route message to ${uiState.driverName} timed out while offline.",
        onBack = onBack,
        cardContent = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CoralSoft,
                border = BorderStroke(1.dp, Coral),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = uiState.failedMessageText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Graphite,
                    )
                    Text(
                        text = "Not delivered • Tap to Retry below",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralText,
                    )
                }
            }
        },
        actions = {
            RouteSyncPrimaryButton(
                text = "Tap to Retry",
                icon = Icons.Filled.Refresh,
                onClick = onRetryMessage,
                testTag = "retry_failed_message_button",
            )
            RouteSyncSecondaryButton(
                text = "Call Driver Instead",
                icon = Icons.Filled.Call,
                onClick = { dialPhoneNumber(context, uiState.driverPhone) },
                testTag = "failed_message_call_driver",
            )
        },
    )
}

// 41 — EmergencyConfirmationScreen
@Composable
fun EmergencyConfirmationScreen(
    uiState: RouteSyncUiState,
    onReturnHome: () -> Unit,
) {
    val context = LocalContext.current
    RouteSyncCenteredContainer(modifier = Modifier.background(Graphite)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Coral),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Graphite,
                        modifier = Modifier.size(40.dp),
                    )
                }

                RouteSyncPill(
                    text = "SOS DISPATCHED • ${uiState.lastEmergencyDispatch.timestamp}",
                    containerColor = SurfaceDarkElevated,
                    contentColor = ElectricLime,
                    dotColor = Coral,
                )

                Text(
                    text = "Priority Alert Sent",
                    style = MaterialTheme.typography.displayLarge,
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "Transport Desk notified with your live bus coordinates, vehicle ${uiState.vehicleNumber}, and ${uiState.lastEmergencyDispatch.category}.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = LightSage,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceDarkElevated,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "ACTIVE DISPATCH DETAILS",
                            style = MaterialTheme.typography.labelSmall,
                            color = LightSage,
                        )
                        Text(
                            text = "${uiState.selectedInstitution.name} Control Room",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = "Bus ${uiState.vehicleNumber} • Driver: ${uiState.driverName}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = ElectricLime,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RouteSyncDestructiveButton(
                    text = "Call Helpline Now (${uiState.selectedInstitution.helpline})",
                    icon = Icons.Filled.Call,
                    solid = true,
                    onClick = { dialPhoneNumber(context, uiState.selectedInstitution.helpline) },
                    testTag = "emergency_confirm_call_helpline",
                )
                RouteSyncPrimaryButton(
                    text = "Return to Home",
                    onClick = onReturnHome,
                    testTag = "emergency_confirm_home",
                )
            }
        }
    }
}

// 42 — LogoutConfirmationScreen
@Composable
fun LogoutConfirmationScreen(
    uiState: RouteSyncUiState,
    onConfirmSignOut: () -> Unit,
    onStaySignedIn: () -> Unit,
) {
    CenteredStateScaffold(
        icon = Icons.AutoMirrored.Filled.Logout,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "Sign out of RouteSync?",
        description = "You will stop receiving live bus approaching alerts and attendance reminders for ${uiState.selectedInstitution.name} until you sign back in.",
        onBack = onStaySignedIn,
        actions = {
            RouteSyncDestructiveButton(
                text = "Yes, Sign Out",
                icon = Icons.AutoMirrored.Filled.Logout,
                solid = true,
                onClick = onConfirmSignOut,
                testTag = "confirm_logout_button",
            )
            RouteSyncTertiaryButton(
                text = "Stay Signed In",
                onClick = onStaySignedIn,
                testTag = "stay_signed_in_button",
            )
        },
    )
}

// 43 — LoadingSkeletonsScreen
@Composable
fun LoadingSkeletonsScreen(
    onBack: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "alpha",
    )

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(width = 110.dp, height = 14.dp)
                            .alpha(pulseAlpha)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BorderGrey),
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 180.dp, height = 26.dp)
                            .alpha(pulseAlpha)
                            .clip(RoundedCornerShape(8.dp))
                            .background(LightSage),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .background(BorderGrey),
                )
            }

            // Dark Graphite Journey Skeleton
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Graphite,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 140.dp, height = 24.dp)
                                .alpha(pulseAlpha)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceDarkElevated),
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 72.dp, height = 24.dp)
                                .alpha(pulseAlpha)
                                .clip(RoundedCornerShape(9999.dp))
                                .background(SurfaceDarkElevated),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .alpha(pulseAlpha)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceDarkElevated),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .alpha(pulseAlpha)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MutedSage.copy(alpha = 0.25f)),
                    )
                }
            }

            // Map Skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .alpha(pulseAlpha)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LightSage)
                    .border(1.dp, BorderGrey, RoundedCornerShape(16.dp)),
            )

            // Attendance Skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .alpha(pulseAlpha)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PureWhite)
                    .border(1.dp, BorderGrey, RoundedCornerShape(16.dp)),
            )

            Spacer(modifier = Modifier.weight(1f))
            RouteSyncTertiaryButton(
                text = "Return",
                onClick = onBack,
                testTag = "skeleton_return_button",
            )
        }
    }
}

// 44 — GeneralErrorRetryScreen
@Composable
fun GeneralErrorRetryScreen(
    uiState: RouteSyncUiState,
    onRetry: () -> Unit,
) {
    val context = LocalContext.current
    CenteredStateScaffold(
        icon = Icons.Filled.ErrorOutline,
        iconBg = CoralSoft,
        iconTint = CoralText,
        title = "Something went wrong",
        description = "We ran into an unexpected hiccup loading your institutional transport feed. Please try again.",
        actions = {
            RouteSyncPrimaryButton(
                text = "Retry",
                icon = Icons.Filled.Refresh,
                onClick = onRetry,
                testTag = "general_error_retry",
            )
            RouteSyncSecondaryButton(
                text = "Call Transport Helpline",
                icon = Icons.Filled.Call,
                onClick = { dialPhoneNumber(context, uiState.selectedInstitution.helpline) },
                testTag = "general_error_helpline",
            )
        },
    )
}
