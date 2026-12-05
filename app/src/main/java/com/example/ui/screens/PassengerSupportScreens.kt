package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UserRole
import com.example.navigation.RouteSyncRoutes
import com.example.ui.components.PassengerBottomBar
import com.example.ui.components.RouteSyncBackButton
import com.example.ui.components.RouteSyncCenteredContainer
import com.example.ui.components.RouteSyncDestructiveButton
import com.example.ui.components.RouteSyncPill
import com.example.ui.components.RouteSyncTertiaryButton
import com.example.ui.components.dialPhoneNumber
import com.example.ui.components.shareTripLocation
import com.example.ui.components.tabular
import com.example.ui.theme.BorderGrey
import com.example.ui.theme.Coral
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralText
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.Graphite
import com.example.ui.theme.LightSage
import com.example.ui.theme.OnSurfaceMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.RouteSyncUiState

// 15 — CommunicationScreen (Passenger <-> Driver)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunicationScreen(
    uiState: RouteSyncUiState,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit,
    onSimulateFailure: () -> Unit,
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    val presets = listOf(
        "I am coming.",
        "I have reached the pickup point.",
        "I will be 5 minutes late.",
        "I cannot board today.",
        "Please wait.",
    )

    RouteSyncCenteredContainer(modifier = Modifier.background(WarmIvory)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding(),
        ) {
            // Header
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
                                painter = painterResource(id = R.drawable.img_avatar_driver_1796467943182),
                                contentDescription = uiState.driverName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, BorderGrey, CircleShape),
                            )
                            Column {
                                Text(
                                    text = uiState.driverName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Graphite,
                                )
                                Text(
                                    text = "Driver • ${uiState.vehicleNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceMuted,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = { dialPhoneNumber(context, uiState.driverPhone) },
                                shape = RoundedCornerShape(12.dp),
                                color = Graphite,
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("chat_call_driver_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Call Driver",
                                        tint = ElectricLime,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                }
            }

            // Route scope notice
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LightSage,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Authorised route chat • ${uiState.routeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceMuted,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.labelSmall,
                            color = CoralText,
                            modifier = Modifier
                                .clickable { onClearChat() }
                                .padding(start = 8.dp)
                                .testTag("clear_chat_button"),
                        )
                    }
                }
            }

            // Messages thread
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                uiState.chatMessages.forEach { msg ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (msg.senderIsPassenger) Alignment.CenterEnd else Alignment.CenterStart,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (msg.senderIsPassenger) Graphite else PureWhite,
                            border = if (msg.senderIsPassenger) null else BorderStroke(1.dp, BorderGrey),
                            modifier = Modifier.widthIn(max = 290.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.senderIsPassenger) PureWhite else Graphite,
                                )
                                Row(
                                    modifier = Modifier.align(if (msg.senderIsPassenger) Alignment.End else Alignment.Start),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = msg.timestamp,
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = if (msg.senderIsPassenger) LightSage else OnSurfaceMuted,
                                    )
                                    if (msg.senderIsPassenger) {
                                        Icon(
                                            imageVector = Icons.Filled.DoneAll,
                                            contentDescription = "Delivered",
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

            // Quick replies + Composer
            Surface(color = PureWhite) {
                Column {
                    HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            presets.forEachIndexed { idx, preset ->
                                Surface(
                                    onClick = { onSendMessage(preset) },
                                    shape = RoundedCornerShape(9999.dp),
                                    color = WarmIvory,
                                    border = BorderStroke(1.dp, BorderGrey),
                                    modifier = Modifier.testTag("quick_reply_$idx"),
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
                                        text = "Message ${uiState.driverName}...",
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
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_field"),
                            )

                            Surface(
                                onClick = {
                                    if (draft.trim().equals("fail", ignoreCase = true)) {
                                        draft = ""
                                        onSimulateFailure()
                                    } else if (draft.isNotBlank()) {
                                        onSendMessage(draft)
                                        draft = ""
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = ElectricLime,
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("chat_send_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send message",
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

// 16 — EmergencyAssistanceScreen
@Composable
fun EmergencyAssistanceScreen(
    uiState: RouteSyncUiState,
    onBack: () -> Unit,
    onDispatchEmergency: (String) -> Unit,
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
                    text = "Emergency Assistance",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CoralText,
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            // Active Trip Details Alert
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CoralSoft,
                border = BorderStroke(1.dp, Coral),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = CoralText,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "Active Trip Details",
                            style = MaterialTheme.typography.titleMedium,
                            color = CoralText,
                        )
                    }
                    Text(
                        text = "Bus ${uiState.vehicleNumber} • ${uiState.routeName} • Driver: ${uiState.driverName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Graphite,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Call Transport Helpline
                Surface(
                    onClick = { onDispatchEmergency("Transport Helpline Dispatch") },
                    shape = RoundedCornerShape(16.dp),
                    color = Coral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sos_helpline_button"),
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
                                imageVector = Icons.Filled.SupportAgent,
                                contentDescription = null,
                                tint = Graphite,
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = "Call Transport Helpline",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Graphite,
                                )
                                Text(
                                    text = "${uiState.selectedInstitution.name} 24/7 Control • ${uiState.selectedInstitution.helpline}",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = Graphite,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Call",
                            tint = Graphite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Contact Assigned Driver
                Surface(
                    onClick = { dialPhoneNumber(context, uiState.driverPhone) },
                    shape = RoundedCornerShape(16.dp),
                    color = Graphite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sos_driver_call_button"),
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
                                imageVector = Icons.Filled.DirectionsBus,
                                contentDescription = null,
                                tint = ElectricLime,
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = "Contact Assigned Driver",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                )
                                Text(
                                    text = "${uiState.driverName} • ${uiState.driverPhone}",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = LightSage,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Call Driver",
                            tint = ElectricLime,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                EmergencyOptionCard(
                    icon = Icons.Filled.CarCrash,
                    iconTint = CoralText,
                    title = "Report Vehicle Breakdown",
                    subtitle = "Alert transport desk for backup shuttle",
                    trailingIcon = Icons.Filled.ChevronRight,
                    onClick = { onDispatchEmergency("Vehicle Breakdown Report") },
                    testTag = "sos_breakdown_button",
                )

                EmergencyOptionCard(
                    icon = Icons.Filled.Shield,
                    iconTint = CoralText,
                    title = "Report Safety Concern",
                    subtitle = "Direct priority escalation to campus security",
                    trailingIcon = Icons.Filled.ChevronRight,
                    onClick = { onDispatchEmergency("Priority Safety Concern") },
                    testTag = "sos_safety_button",
                )

                EmergencyOptionCard(
                    icon = Icons.Filled.ShareLocation,
                    iconTint = Graphite,
                    title = "Share Trip with Emergency Contact",
                    subtitle = "Send live bus location & ETA link",
                    trailingIcon = Icons.Filled.Share,
                    onClick = {
                        shareTripLocation(
                            context,
                            "RouteSync Live Trip: ${uiState.passengerName} is travelling on Bus ${uiState.vehicleNumber} (${uiState.routeName}). Driver: ${uiState.driverName} (${uiState.driverPhone}). Next Stop: ${uiState.nextStop.name}, ETA 08:53 AM.",
                        )
                    },
                    testTag = "sos_share_trip_button",
                )
            }
        }
    }
}

@Composable
private fun EmergencyOptionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailingIcon: ImageVector,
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
                Column {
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
            }
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = OnSurfaceMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// 17 — ProfileScreen
@Composable
fun ProfileScreen(
    uiState: RouteSyncUiState,
    onNavigate: (String) -> Unit,
) {
    Scaffold(
        containerColor = WarmIvory,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            PassengerBottomBar(
                currentRoute = RouteSyncRoutes.PROFILE,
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
                    Text(
                        text = "Profile",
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
                            .testTag("profile_settings_button"),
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

                // Identity Card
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
                            painter = painterResource(id = R.drawable.img_avatar_student_1796467942038),
                            contentDescription = uiState.passengerName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, ElectricLime, CircleShape),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = uiState.passengerName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = "ID: ${uiState.passengerId} • ${uiState.selectedRole.title}",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = LightSage,
                            )
                            RouteSyncPill(
                                text = uiState.passengerDepartment,
                                containerColor = ElectricLime,
                                contentColor = Graphite,
                            )
                        }
                    }
                }

                // Institutional Details
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        KeyValueDetailRow("Institution", uiState.selectedInstitution.name)
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        KeyValueDetailRow("Registered Phone", uiState.passengerPhone, tabular = true)
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        KeyValueDetailRow("Assigned Route", "Sector 18 – Campus")
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        KeyValueDetailRow("Assigned Vehicle", uiState.vehicleNumber, tabular = true)
                        HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                        KeyValueDetailRow("Pickup Stop", uiState.pickupStop)
                    }
                }

                RouteSyncTertiaryButton(
                    text = "Update Contact Preferences",
                    onClick = { onNavigate(RouteSyncRoutes.SETTINGS) },
                    icon = Icons.Filled.Edit,
                    testTag = "profile_update_preferences_button",
                )
            }
        }
    }
}

// 18 — SettingsScreen (with interactive preferences, legal info dialogs, role switcher, and full 44-screen directory)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: RouteSyncUiState,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleCutoffLock: () -> Unit,
    onToggleSimulateAttendanceFailure: (Boolean) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var legalSheetTitle by remember { mutableStateOf<String?>(null) }
    var showAllScreensSheet by remember { mutableStateOf(false) }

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
                    RouteSyncBackButton(onClick = onBack)
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Graphite,
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }

                // Preferences
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PREFERENCES",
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Notification Preferences",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Graphite,
                                    )
                                    Text(
                                        text = "Approaching, delay, and cutoff alerts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceMuted,
                                    )
                                }
                                Switch(
                                    checked = uiState.notificationsEnabled,
                                    onCheckedChange = onToggleNotifications,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Graphite,
                                        checkedTrackColor = ElectricLime,
                                        uncheckedThumbColor = PureWhite,
                                        uncheckedTrackColor = LightSage,
                                    ),
                                )
                            }
                            HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                            SettingsLinkRow(
                                title = "Location Permissions",
                                subtitle = if (uiState.locationGranted) "Allowed while using the app" else "Tap to review permissions",
                                onClick = { onNavigate(RouteSyncRoutes.PERMISSIONS) },
                            )
                            HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                            SettingsLinkRow(
                                title = "Language",
                                subtitle = uiState.selectedLanguage,
                                onClick = { showLanguageDialog = true },
                            )
                        }
                    }
                }

                // Legal & Support
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "LEGAL & SUPPORT",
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
                            SettingsLinkRow(
                                title = "Privacy & Data Scope",
                                subtitle = null,
                                onClick = { legalSheetTitle = "Privacy & Data Scope" },
                            )
                            HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                            SettingsLinkRow(
                                title = "Help & Support",
                                subtitle = "Transport Helpline: ${uiState.selectedInstitution.helpline}",
                                onClick = { legalSheetTitle = "Help & Support" },
                            )
                            HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                            SettingsLinkRow(
                                title = "Terms & Conditions",
                                subtitle = null,
                                onClick = { legalSheetTitle = "Terms & Conditions" },
                            )
                        }
                    }
                }

                // Workspace Switch & Diagnostics (for accessing Driver mode & all 44 screens anytime)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "WORKSPACE & SCREEN DIRECTORY",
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
                            SettingsLinkRow(
                                title = if (uiState.selectedRole == UserRole.DRIVER) {
                                    "Switch to Passenger Workspace"
                                } else {
                                    "Switch to Driver Console"
                                },
                                subtitle = "Current role: ${uiState.selectedRole.title}",
                                onClick = {
                                    val nextRole = if (uiState.selectedRole == UserRole.DRIVER) {
                                        UserRole.STUDENT
                                    } else {
                                        UserRole.DRIVER
                                    }
                                    onSwitchRole(nextRole)
                                    onNavigate(
                                        if (nextRole == UserRole.DRIVER) {
                                            RouteSyncRoutes.DRIVER_DASHBOARD
                                        } else {
                                            RouteSyncRoutes.PASSENGER_HOME
                                        },
                                    )
                                },
                            )
                            HorizontalDivider(color = BorderGrey, thickness = 1.dp)
                            SettingsLinkRow(
                                title = "All 44 Screens & Edge States",
                                subtitle = "Jump to any onboarding, error, or confirmation view",
                                onClick = { showAllScreensSheet = true },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            RouteSyncDestructiveButton(
                text = "Logout",
                icon = Icons.AutoMirrored.Filled.Logout,
                onClick = { onNavigate(RouteSyncRoutes.LOGOUT_CONFIRMATION) },
                testTag = "settings_logout_button",
            )
        }
    }

    if (showLanguageDialog) {
        val languages = listOf("English (India)", "English (US)", "Hindi (हिन्दी)")
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = PureWhite,
            title = { Text("Select Language", style = MaterialTheme.typography.headlineSmall, color = Graphite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    languages.forEach { lang ->
                        Surface(
                            onClick = {
                                onSelectLanguage(lang)
                                showLanguageDialog = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (lang == uiState.selectedLanguage) ElectricLime else WarmIvory,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = lang,
                                style = MaterialTheme.typography.labelLarge,
                                color = Graphite,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close", color = Graphite)
                }
            },
        )
    }

    if (legalSheetTitle != null) {
        val body = when (legalSheetTitle) {
            "Privacy & Data Scope" -> "RouteSync shares live GPS telemetry strictly during active institutional trips. Your pickup location and attendance records are visible only to your assigned driver and ${uiState.selectedInstitution.name} Transport Control."
            "Help & Support" -> "For route reassignments, pass renewals, or urgent vehicle issues, contact the ${uiState.selectedInstitution.name} 24/7 Transport Desk at ${uiState.selectedInstitution.helpline}."
            else -> "Institutional transport passes are non-transferable. Morning pickup attendance locks at 07:30 AM and evening drop-off attendance locks at 03:30 PM."
        }
        AlertDialog(
            onDismissRequest = { legalSheetTitle = null },
            containerColor = PureWhite,
            title = { Text(legalSheetTitle ?: "", style = MaterialTheme.typography.headlineSmall, color = Graphite) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted) },
            confirmButton = {
                if (legalSheetTitle == "Help & Support") {
                    TextButton(onClick = { dialPhoneNumber(context, uiState.selectedInstitution.helpline) }) {
                        Text("Call Helpline", color = CoralText)
                    }
                }
                TextButton(onClick = { legalSheetTitle = null }) {
                    Text("Done", color = Graphite)
                }
            },
        )
    }

    if (showAllScreensSheet) {
        val directoryItems = listOf(
            "01 Splash" to RouteSyncRoutes.SPLASH,
            "02 Welcome" to RouteSyncRoutes.WELCOME,
            "03 Institution Selection" to RouteSyncRoutes.INSTITUTION_SELECTION,
            "04 Role Selection" to RouteSyncRoutes.ROLE_SELECTION,
            "05 Login" to RouteSyncRoutes.LOGIN,
            "06 OTP Verification" to RouteSyncRoutes.OTP_VERIFICATION,
            "07 Permissions" to RouteSyncRoutes.PERMISSIONS,
            "08 Forgot / Reset Password" to RouteSyncRoutes.FORGOT_RESET_PASSWORD,
            "09 Passenger Home" to RouteSyncRoutes.PASSENGER_HOME,
            "10 Live Bus Tracking" to RouteSyncRoutes.LIVE_BUS_TRACKING,
            "11 Attendance" to RouteSyncRoutes.ATTENDANCE,
            "12 Daily Schedule" to RouteSyncRoutes.DAILY_SCHEDULE,
            "13 Driver & Vehicle Details" to RouteSyncRoutes.DRIVER_VEHICLE_DETAILS,
            "14 Notifications" to RouteSyncRoutes.NOTIFICATIONS,
            "15 Communication (Passenger)" to RouteSyncRoutes.COMMUNICATION,
            "16 Emergency Assistance" to RouteSyncRoutes.EMERGENCY_ASSISTANCE,
            "17 Profile" to RouteSyncRoutes.PROFILE,
            "18 Settings" to RouteSyncRoutes.SETTINGS,
            "19 Driver Dashboard" to RouteSyncRoutes.DRIVER_DASHBOARD,
            "20 Start Trip" to RouteSyncRoutes.START_TRIP,
            "21 Active Trip" to RouteSyncRoutes.ACTIVE_TRIP,
            "22 Passenger Boarding List" to RouteSyncRoutes.PASSENGER_LIST_BOARDING,
            "23 Route & Stops" to RouteSyncRoutes.ROUTE_STOPS,
            "24 Driver Notifications" to RouteSyncRoutes.DRIVER_NOTIFICATIONS,
            "25 Driver Communication" to RouteSyncRoutes.DRIVER_COMMUNICATION,
            "26 End Trip" to RouteSyncRoutes.END_TRIP,
            "27 Driver Profile" to RouteSyncRoutes.DRIVER_PROFILE,
            "28 No Vehicle Assigned" to RouteSyncRoutes.NO_VEHICLE_ASSIGNED,
            "29 No Active Trip" to RouteSyncRoutes.NO_ACTIVE_TRIP,
            "30 Bus Offline" to RouteSyncRoutes.BUS_OFFLINE,
            "31 GPS Signal Lost" to RouteSyncRoutes.GPS_SIGNAL_LOST,
            "32 Internet Connection Lost" to RouteSyncRoutes.INTERNET_CONNECTION_LOST,
            "33 Location Permission Denied" to RouteSyncRoutes.LOCATION_PERMISSION_DENIED,
            "34 Attendance Submitted" to RouteSyncRoutes.ATTENDANCE_SUBMITTED,
            "35 Attendance Already Submitted" to RouteSyncRoutes.ATTENDANCE_ALREADY_SUBMITTED,
            "36 Attendance Submission Failed" to RouteSyncRoutes.ATTENDANCE_SUBMISSION_FAILED,
            "37 Trip Cancelled" to RouteSyncRoutes.TRIP_CANCELLED,
            "38 No Notifications" to RouteSyncRoutes.NO_NOTIFICATIONS,
            "39 Empty Chat" to RouteSyncRoutes.EMPTY_CHAT,
            "40 Message Delivery Failed" to RouteSyncRoutes.MESSAGE_DELIVERY_FAILED,
            "41 Emergency Confirmation" to RouteSyncRoutes.EMERGENCY_CONFIRMATION,
            "42 Logout Confirmation" to RouteSyncRoutes.LOGOUT_CONFIRMATION,
            "43 Loading Skeletons" to RouteSyncRoutes.LOADING_SKELETONS,
            "44 General Error & Retry" to RouteSyncRoutes.GENERAL_ERROR_RETRY,
        )
        ModalBottomSheet(
            onDismissRequest = { showAllScreensSheet = false },
            containerColor = WarmIvory,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "RouteSync Screen Directory (44)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Graphite,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Lock Morning Cutoff (07:30 AM)",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceMuted,
                    )
                    Switch(
                        checked = uiState.morningLockedByCutoff,
                        onCheckedChange = { onToggleCutoffLock() },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Simulate Attendance Sync Failure",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceMuted,
                    )
                    Switch(
                        checked = uiState.simulateAttendanceFailure,
                        onCheckedChange = onToggleSimulateAttendanceFailure,
                    )
                }
                directoryItems.forEach { (label, route) ->
                    Surface(
                        onClick = {
                            showAllScreensSheet = false
                            onNavigate(route)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderGrey),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Graphite,
                            )
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = OnSurfaceMuted,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingsLinkRow(
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Graphite,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted,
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
