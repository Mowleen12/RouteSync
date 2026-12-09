package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.model.UserRole
import com.example.navigation.RouteSyncRoutes
import com.example.ui.screens.ActiveTripScreen
import com.example.ui.screens.AttendanceAlreadySubmittedScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.AttendanceSubmissionFailedScreen
import com.example.ui.screens.AttendanceSubmittedScreen
import com.example.ui.screens.BusOfflineScreen
import com.example.ui.screens.CommunicationScreen
import com.example.ui.screens.DailyScheduleScreen
import com.example.ui.screens.DriverCommunicationScreen
import com.example.ui.screens.DriverDashboardScreen
import com.example.ui.screens.DriverNotificationsScreen
import com.example.ui.screens.DriverProfileScreen
import com.example.ui.screens.DriverVehicleDetailsScreen
import com.example.ui.screens.EmergencyAssistanceScreen
import com.example.ui.screens.EmergencyConfirmationScreen
import com.example.ui.screens.EmptyChatScreen
import com.example.ui.screens.EndTripScreen
import com.example.ui.screens.ForgotResetPasswordScreen
import com.example.ui.screens.GeneralErrorRetryScreen
import com.example.ui.screens.GpsSignalLostScreen
import com.example.ui.screens.InstitutionSelectionScreen
import com.example.ui.screens.InternetConnectionLostScreen
import com.example.ui.screens.LiveBusTrackingScreen
import com.example.ui.screens.LoadingSkeletonsScreen
import com.example.ui.screens.LocationPermissionDeniedScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.LogoutConfirmationScreen
import com.example.ui.screens.MessageDeliveryFailedScreen
import com.example.ui.screens.NoActiveTripScreen
import com.example.ui.screens.NoNotificationsScreen
import com.example.ui.screens.NoVehicleAssignedScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OtpVerificationScreen
import com.example.ui.screens.PassengerHomeDashboardScreen
import com.example.ui.screens.PassengerListBoardingScreen
import com.example.ui.screens.PermissionsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoleSelectionScreen
import com.example.ui.screens.RouteStopsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StartTripScreen
import com.example.ui.screens.TripCancelledScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.components.OlaMapInitializer
import com.example.ui.theme.RouteSyncTheme
import com.example.viewmodel.RouteSyncViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        OlaMapInitializer.ensureInitialized(applicationContext)
        enableEdgeToEdge()
        setContent {
            RouteSyncTheme {
                RouteSyncApp()
            }
        }
    }
}

private val passengerTabRoutes = setOf(
    RouteSyncRoutes.PASSENGER_HOME,
    RouteSyncRoutes.LIVE_BUS_TRACKING,
    RouteSyncRoutes.ATTENDANCE,
    RouteSyncRoutes.NOTIFICATIONS,
    RouteSyncRoutes.PROFILE,
)

private val driverTabRoutes = setOf(
    RouteSyncRoutes.DRIVER_DASHBOARD,
    RouteSyncRoutes.ACTIVE_TRIP,
    RouteSyncRoutes.PASSENGER_LIST_BOARDING,
    RouteSyncRoutes.DRIVER_NOTIFICATIONS,
    RouteSyncRoutes.DRIVER_PROFILE,
)

private fun NavHostController.navigateRouteSync(
    route: String,
    currentRole: UserRole,
) {
    if (route in passengerTabRoutes) {
        navigate(route) {
            popUpTo(RouteSyncRoutes.PASSENGER_HOME) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
        return
    }
    if (route in driverTabRoutes) {
        navigate(route) {
            popUpTo(RouteSyncRoutes.DRIVER_DASHBOARD) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
        return
    }
    if (route == RouteSyncRoutes.COMMUNICATION && currentRole == UserRole.DRIVER) {
        navigate(RouteSyncRoutes.DRIVER_COMMUNICATION) {
            launchSingleTop = true
        }
        return
    }
    navigate(route) {
        launchSingleTop = true
    }
}

@Composable
fun RouteSyncApp(
    viewModel: RouteSyncViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val roleHomeRoute = if (uiState.selectedRole == UserRole.DRIVER) {
        RouteSyncRoutes.DRIVER_DASHBOARD
    } else {
        RouteSyncRoutes.PASSENGER_HOME
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigateRouteSync(route, uiState.selectedRole)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = RouteSyncRoutes.SPLASH,
        ) {
        // 01 — Splash
        composable(RouteSyncRoutes.SPLASH) {
            SplashScreen(
                onFinish = {
                    navController.navigate(RouteSyncRoutes.WELCOME) {
                        popUpTo(RouteSyncRoutes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        // 02 — Welcome
        composable(RouteSyncRoutes.WELCOME) {
            WelcomeScreen(
                onGetStarted = { navController.navigate(RouteSyncRoutes.INSTITUTION_SELECTION) },
                onLogin = { navController.navigate(RouteSyncRoutes.LOGIN) },
            )
        }

        // 03 — Institution Selection
        composable(RouteSyncRoutes.INSTITUTION_SELECTION) {
            InstitutionSelectionScreen(
                uiState = uiState,
                onSearchChange = viewModel::updateInstitutionSearch,
                onSelectInstitution = viewModel::selectInstitution,
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(RouteSyncRoutes.ROLE_SELECTION) },
            )
        }

        // 04 — Role Selection
        composable(RouteSyncRoutes.ROLE_SELECTION) {
            RoleSelectionScreen(
                uiState = uiState,
                onSelectRole = viewModel::selectRole,
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(RouteSyncRoutes.LOGIN) },
            )
        }

        // 05 — Login
        composable(RouteSyncRoutes.LOGIN) {
            LoginScreen(
                uiState = uiState,
                onIdentifierChange = viewModel::updateLoginIdentifier,
                onPasswordChange = viewModel::updateLoginPassword,
                onBack = { navController.popBackStack() },
                isSigningIn = uiState.isSigningIn,
                onForgotPassword = {
                    viewModel.clearPasswordResetBanner()
                    navController.navigate(RouteSyncRoutes.FORGOT_RESET_PASSWORD)
                },
                onLoginSubmit = {
                    viewModel.signIn { success ->
                        if (success) navController.navigate(RouteSyncRoutes.PERMISSIONS)
                    }
                },
                onLoginWithOtp = viewModel::rejectUnsupportedOtpLogin,
            )
        }

        // 06 — OTP Verification
        composable(RouteSyncRoutes.OTP_VERIFICATION) {
            OtpVerificationScreen(
                uiState = uiState,
                onDigitChange = viewModel::updateOtpDigit,
                onResendOtp = viewModel::resendOtp,
                onBack = { navController.popBackStack() },
                onVerify = viewModel::rejectUnsupportedOtpLogin,
            )
        }

        // 07 — Permissions
        composable(RouteSyncRoutes.PERMISSIONS) {
            PermissionsScreen(
                uiState = uiState,
                onUpdatePermissions = viewModel::updatePermissions,
                onLocationDeniedNavigate = {
                    navController.navigate(RouteSyncRoutes.LOCATION_PERMISSION_DENIED)
                },
                onContinue = {
                    navController.navigate(roleHomeRoute) {
                        popUpTo(RouteSyncRoutes.WELCOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
        }

        // 08 — Forgot / Reset Password
        composable(RouteSyncRoutes.FORGOT_RESET_PASSWORD) {
            ForgotResetPasswordScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onCompleteReset = {
                    viewModel.completePasswordReset()
                    navController.navigate(RouteSyncRoutes.LOGIN) {
                        popUpTo(RouteSyncRoutes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        // 09 — Passenger Home Dashboard
        composable(RouteSyncRoutes.PASSENGER_HOME) {
            PassengerHomeDashboardScreen(
                uiState = uiState,
                onNavigate = navigateTo,
            )
        }

        // 10 — Live Bus Tracking
        composable(RouteSyncRoutes.LIVE_BUS_TRACKING) {
            LiveBusTrackingScreen(
                uiState = uiState,
                onNavigate = navigateTo,
            )
        }

        // 11 — Attendance
        composable(RouteSyncRoutes.ATTENDANCE) {
            AttendanceScreen(
                uiState = uiState,
                onSetMorningStatus = { status ->
                    if (uiState.morningLockedByCutoff) {
                        navController.navigate(RouteSyncRoutes.ATTENDANCE_ALREADY_SUBMITTED)
                    } else {
                        viewModel.setMorningAttendance(status)
                    }
                },
                onSetEveningSelection = viewModel::setEveningSelection,
                onSubmitEvening = {
                    val ok = viewModel.submitEveningAttendance()
                    if (ok) {
                        navController.navigate(RouteSyncRoutes.ATTENDANCE_SUBMITTED)
                    } else {
                        navController.navigate(RouteSyncRoutes.ATTENDANCE_SUBMISSION_FAILED)
                    }
                },
                onNavigate = navigateTo,
            )
        }

        // 12 — Daily Schedule
        composable(RouteSyncRoutes.DAILY_SCHEDULE) {
            DailyScheduleScreen(
                uiState = uiState,
                onSelectDay = viewModel::selectScheduleDay,
                onBack = { navController.popBackStack() },
            )
        }

        // 13 — Driver & Vehicle Details
        composable(RouteSyncRoutes.DRIVER_VEHICLE_DETAILS) {
            DriverVehicleDetailsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onMessageDriver = { navController.navigate(RouteSyncRoutes.COMMUNICATION) },
            )
        }

        // 14 — Notifications
        composable(RouteSyncRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                uiState = uiState,
                onMarkAllRead = viewModel::markAllPassengerNotificationsRead,
                onClearAll = viewModel::clearAllPassengerNotifications,
                onNavigate = navigateTo,
            )
        }

        // 15 — Communication (Passenger)
        composable(RouteSyncRoutes.COMMUNICATION) {
            CommunicationScreen(
                uiState = uiState,
                onSendMessage = { text -> viewModel.sendChatMessage(text, fromPassenger = true) },
                onClearChat = {
                    viewModel.clearChatMessages()
                    navController.navigate(RouteSyncRoutes.EMPTY_CHAT) {
                        popUpTo(RouteSyncRoutes.COMMUNICATION) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
                onSimulateFailure = {
                    navController.navigate(RouteSyncRoutes.MESSAGE_DELIVERY_FAILED)
                },
            )
        }

        // 16 — Emergency Assistance
        composable(RouteSyncRoutes.EMERGENCY_ASSISTANCE) {
            EmergencyAssistanceScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onDispatchEmergency = { category ->
                    viewModel.dispatchEmergency(category)
                    navController.navigate(RouteSyncRoutes.EMERGENCY_CONFIRMATION)
                },
            )
        }

        // 17 — Profile
        composable(RouteSyncRoutes.PROFILE) {
            ProfileScreen(
                uiState = uiState,
                onNavigate = navigateTo,
            )
        }

        // 18 — Settings
        composable(RouteSyncRoutes.SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                onToggleNotifications = viewModel::toggleNotificationsEnabled,
                onSelectLanguage = viewModel::selectLanguage,
                onToggleCutoffLock = viewModel::toggleMorningCutoffLock,
                onToggleSimulateAttendanceFailure = viewModel::toggleSimulateAttendanceFailure,
                onSwitchRole = viewModel::selectRole,
                onBack = { navController.popBackStack() },
                onNavigate = { route ->
                    when (route) {
                        RouteSyncRoutes.PASSENGER_HOME,
                        RouteSyncRoutes.DRIVER_DASHBOARD -> {
                            navController.navigate(route) {
                                popUpTo(0) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                        else -> navController.navigate(route) { launchSingleTop = true }
                    }
                },
            )
        }

        // 19 — Driver Dashboard
        composable(RouteSyncRoutes.DRIVER_DASHBOARD) {
            DriverDashboardScreen(
                uiState = uiState,
                onNavigate = navigateTo,
            )
        }

        // 20 — Start Trip
        composable(RouteSyncRoutes.START_TRIP) {
            StartTripScreen(
                uiState = uiState,
                onConfirmStartTrip = {
                    viewModel.startTrip { success ->
                        if (success) {
                            navController.navigate(RouteSyncRoutes.ACTIVE_TRIP) {
                                popUpTo(RouteSyncRoutes.DRIVER_DASHBOARD)
                                launchSingleTop = true
                            }
                        }
                    }
                },
                onCancel = { navController.popBackStack() },
            )
        }

        // 21 — Active Trip
        composable(RouteSyncRoutes.ACTIVE_TRIP) {
            ActiveTripScreen(
                uiState = uiState,
                onOptimizeShortestPath = { viewModel.recalculateShortestPath(optimizeStopOrder = true) },
                onLocationUpdate = viewModel::updateBusLocation,
                onNavigate = navigateTo,
            )
        }

        // 22 — Passenger List & Boarding
        composable(RouteSyncRoutes.PASSENGER_LIST_BOARDING) {
            PassengerListBoardingScreen(
                uiState = uiState,
                onSearchChange = viewModel::updatePassengerSearch,
                onSetBoardingStatus = viewModel::setPassengerBoarding,
                onNavigate = navigateTo,
            )
        }

        // 23 — Route & Stops
        composable(RouteSyncRoutes.ROUTE_STOPS) {
            RouteStopsScreen(
                uiState = uiState,
                onUpdateStopState = viewModel::updateStopState,
                onOptimizeShortestPath = { viewModel.recalculateShortestPath(optimizeStopOrder = true) },
                onBack = { navController.popBackStack() },
            )
        }

        // 24 — Driver Notifications
        composable(RouteSyncRoutes.DRIVER_NOTIFICATIONS) {
            DriverNotificationsScreen(
                uiState = uiState,
                onClearAll = viewModel::clearAllDriverNotifications,
                onNavigate = navigateTo,
            )
        }

        // 25 — Driver Communication
        composable(RouteSyncRoutes.DRIVER_COMMUNICATION) {
            DriverCommunicationScreen(
                uiState = uiState,
                onSendDriverReply = { text -> viewModel.sendChatMessage(text, fromPassenger = false) },
                onBack = { navController.popBackStack() },
            )
        }

        // 26 — End Trip
        composable(RouteSyncRoutes.END_TRIP) {
            EndTripScreen(
                uiState = uiState,
                onConfirmEndTrip = { note ->
                    viewModel.completeTrip(note) { success ->
                        if (success) {
                            navController.navigate(RouteSyncRoutes.DRIVER_DASHBOARD) {
                                popUpTo(RouteSyncRoutes.DRIVER_DASHBOARD) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                },
                onCancel = { navController.popBackStack() },
            )
        }

        // 27 — Driver Profile
        composable(RouteSyncRoutes.DRIVER_PROFILE) {
            DriverProfileScreen(
                uiState = uiState,
                onNavigate = navigateTo,
            )
        }

        // 28 — No Vehicle Assigned
        composable(RouteSyncRoutes.NO_VEHICLE_ASSIGNED) {
            NoVehicleAssignedScreen(
                uiState = uiState,
                onRefreshAssignment = {
                    navController.navigate(roleHomeRoute) {
                        popUpTo(roleHomeRoute) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        // 29 — No Active Trip
        composable(RouteSyncRoutes.NO_ACTIVE_TRIP) {
            NoActiveTripScreen(
                onViewSchedule = { navController.navigate(RouteSyncRoutes.DAILY_SCHEDULE) },
                onBack = { navController.popBackStack() },
            )
        }

        // 30 — Bus Offline
        composable(RouteSyncRoutes.BUS_OFFLINE) {
            BusOfflineScreen(
                uiState = uiState,
                onRetryLiveTracking = {
                    navController.navigate(RouteSyncRoutes.LIVE_BUS_TRACKING) {
                        popUpTo(RouteSyncRoutes.BUS_OFFLINE) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        // 31 — GPS Signal Lost
        composable(RouteSyncRoutes.GPS_SIGNAL_LOST) {
            GpsSignalLostScreen(
                uiState = uiState,
                onReconnectGps = {
                    navController.navigate(RouteSyncRoutes.ACTIVE_TRIP) {
                        popUpTo(RouteSyncRoutes.GPS_SIGNAL_LOST) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        // 32 — Internet Connection Lost
        composable(RouteSyncRoutes.INTERNET_CONNECTION_LOST) {
            InternetConnectionLostScreen(
                onRetryConnection = {
                    navController.navigate(roleHomeRoute) {
                        popUpTo(RouteSyncRoutes.INTERNET_CONNECTION_LOST) { inclusive = true }
                    }
                },
                onViewCachedSchedule = { navController.navigate(RouteSyncRoutes.DAILY_SCHEDULE) },
            )
        }

        // 33 — Location Permission Denied
        composable(RouteSyncRoutes.LOCATION_PERMISSION_DENIED) {
            LocationPermissionDeniedScreen(
                onContinueWithoutLocation = {
                    navController.navigate(roleHomeRoute) {
                        popUpTo(RouteSyncRoutes.WELCOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
        }

        // 34 — Attendance Submitted
        composable(RouteSyncRoutes.ATTENDANCE_SUBMITTED) {
            AttendanceSubmittedScreen(
                uiState = uiState,
                onBackToHome = {
                    navController.navigate(RouteSyncRoutes.PASSENGER_HOME) {
                        popUpTo(RouteSyncRoutes.PASSENGER_HOME) { inclusive = true }
                    }
                },
            )
        }

        // 35 — Attendance Already Submitted
        composable(RouteSyncRoutes.ATTENDANCE_ALREADY_SUBMITTED) {
            AttendanceAlreadySubmittedScreen(
                onNotifyDriver = { navController.navigate(RouteSyncRoutes.COMMUNICATION) },
                onBackToAttendance = { navController.popBackStack() },
            )
        }

        // 36 — Attendance Submission Failed
        composable(RouteSyncRoutes.ATTENDANCE_SUBMISSION_FAILED) {
            AttendanceSubmissionFailedScreen(
                onTryAgain = { navController.popBackStack() },
                onBackToHome = {
                    navController.navigate(RouteSyncRoutes.PASSENGER_HOME) {
                        popUpTo(RouteSyncRoutes.PASSENGER_HOME) { inclusive = true }
                    }
                },
            )
        }

        // 37 — Trip Cancelled
        composable(RouteSyncRoutes.TRIP_CANCELLED) {
            TripCancelledScreen(
                uiState = uiState,
                onCheckEveningSchedule = { navController.navigate(RouteSyncRoutes.DAILY_SCHEDULE) },
                onBack = { navController.popBackStack() },
            )
        }

        // 38 — No Notifications
        composable(RouteSyncRoutes.NO_NOTIFICATIONS) {
            NoNotificationsScreen(
                onNotificationPreferences = { navController.navigate(RouteSyncRoutes.SETTINGS) },
                onRestoreSamples = {
                    viewModel.restoreSampleNotifications()
                    val alertsRoute = if (uiState.selectedRole == UserRole.DRIVER) {
                        RouteSyncRoutes.DRIVER_NOTIFICATIONS
                    } else {
                        RouteSyncRoutes.NOTIFICATIONS
                    }
                    navController.navigate(alertsRoute) {
                        popUpTo(RouteSyncRoutes.NO_NOTIFICATIONS) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        // 39 — Empty Chat
        composable(RouteSyncRoutes.EMPTY_CHAT) {
            EmptyChatScreen(
                uiState = uiState,
                onSendPreset = { preset ->
                    viewModel.sendChatMessage(preset, fromPassenger = true)
                    navController.navigate(RouteSyncRoutes.COMMUNICATION) {
                        popUpTo(RouteSyncRoutes.EMPTY_CHAT) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        // 40 — Message Delivery Failed
        composable(RouteSyncRoutes.MESSAGE_DELIVERY_FAILED) {
            MessageDeliveryFailedScreen(
                uiState = uiState,
                onRetryMessage = {
                    viewModel.retryFailedChatMessage()
                    navController.navigate(RouteSyncRoutes.COMMUNICATION) {
                        popUpTo(RouteSyncRoutes.MESSAGE_DELIVERY_FAILED) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        // 41 — Emergency Confirmation
        composable(RouteSyncRoutes.EMERGENCY_CONFIRMATION) {
            EmergencyConfirmationScreen(
                uiState = uiState,
                onReturnHome = {
                    navController.navigate(roleHomeRoute) {
                        popUpTo(roleHomeRoute) { inclusive = true }
                    }
                },
            )
        }

        // 42 — Logout Confirmation
        composable(RouteSyncRoutes.LOGOUT_CONFIRMATION) {
            LogoutConfirmationScreen(
                uiState = uiState,
                onConfirmSignOut = {
                    viewModel.logout()
                    navController.navigate(RouteSyncRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onStaySignedIn = { navController.popBackStack() },
            )
        }

        // 43 — Loading Skeletons
        composable(RouteSyncRoutes.LOADING_SKELETONS) {
            LoadingSkeletonsScreen(
                onBack = { navController.popBackStack() },
            )
        }

        // 44 — General Error & Retry
        composable(RouteSyncRoutes.GENERAL_ERROR_RETRY) {
            GeneralErrorRetryScreen(
                uiState = uiState,
                onRetry = {
                    navController.navigate(roleHomeRoute) {
                        popUpTo(RouteSyncRoutes.GENERAL_ERROR_RETRY) { inclusive = true }
                    }
                },
            )
        }
        }
        uiState.apiError?.let { message ->
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFE7E1),
                contentColor = Color(0xFF7A271A),
                shadowElevation = 6.dp,
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}
