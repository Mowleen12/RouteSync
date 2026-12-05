package com.example.navigation

object RouteSyncRoutes {
    // 01–08 Onboarding & Auth
    const val SPLASH = "01_splash"
    const val WELCOME = "02_welcome"
    const val INSTITUTION_SELECTION = "03_institution_selection"
    const val ROLE_SELECTION = "04_role_selection"
    const val LOGIN = "05_login"
    const val OTP_VERIFICATION = "06_otp_verification"
    const val PERMISSIONS = "07_permissions"
    const val FORGOT_RESET_PASSWORD = "08_forgot_reset_password"

    // 09–18 Passenger Workspace
    const val PASSENGER_HOME = "09_passenger_home"
    const val LIVE_BUS_TRACKING = "10_live_bus_tracking"
    const val ATTENDANCE = "11_attendance"
    const val DAILY_SCHEDULE = "12_daily_schedule"
    const val DRIVER_VEHICLE_DETAILS = "13_driver_vehicle_details"
    const val NOTIFICATIONS = "14_notifications"
    const val COMMUNICATION = "15_communication"
    const val EMERGENCY_ASSISTANCE = "16_emergency_assistance"
    const val PROFILE = "17_profile"
    const val SETTINGS = "18_settings"

    // 19–27 Driver Workspace
    const val DRIVER_DASHBOARD = "19_driver_dashboard"
    const val START_TRIP = "20_start_trip"
    const val ACTIVE_TRIP = "21_active_trip"
    const val PASSENGER_LIST_BOARDING = "22_passenger_list_boarding"
    const val ROUTE_STOPS = "23_route_stops"
    const val DRIVER_NOTIFICATIONS = "24_driver_notifications"
    const val DRIVER_COMMUNICATION = "25_driver_communication"
    const val END_TRIP = "26_end_trip"
    const val DRIVER_PROFILE = "27_driver_profile"

    // 28–44 System States, Confirmations & Edge Cases
    const val NO_VEHICLE_ASSIGNED = "28_no_vehicle_assigned"
    const val NO_ACTIVE_TRIP = "29_no_active_trip"
    const val BUS_OFFLINE = "30_bus_offline"
    const val GPS_SIGNAL_LOST = "31_gps_signal_lost"
    const val INTERNET_CONNECTION_LOST = "32_internet_connection_lost"
    const val LOCATION_PERMISSION_DENIED = "33_location_permission_denied"
    const val ATTENDANCE_SUBMITTED = "34_attendance_submitted"
    const val ATTENDANCE_ALREADY_SUBMITTED = "35_attendance_already_submitted"
    const val ATTENDANCE_SUBMISSION_FAILED = "36_attendance_submission_failed"
    const val TRIP_CANCELLED = "37_trip_cancelled"
    const val NO_NOTIFICATIONS = "38_no_notifications"
    const val EMPTY_CHAT = "39_empty_chat"
    const val MESSAGE_DELIVERY_FAILED = "40_message_delivery_failed"
    const val EMERGENCY_CONFIRMATION = "41_emergency_confirmation"
    const val LOGOUT_CONFIRMATION = "42_logout_confirmation"
    const val LOADING_SKELETONS = "43_loading_skeletons"
    const val GENERAL_ERROR_RETRY = "44_general_error_retry"
}
