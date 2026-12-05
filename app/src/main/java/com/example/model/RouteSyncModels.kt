package com.example.model

enum class UserRole(val title: String, val description: String) {
    STUDENT(
        title = "Student",
        description = "Track your campus bus, mark daily pickup attendance, and message your driver.",
    ),
    FACULTY(
        title = "Faculty / Employee",
        description = "View daily staff shuttle schedules, live ETAs, and commute history.",
    ),
    DRIVER(
        title = "Driver",
        description = "Start daily trips, share live GPS, navigate stops, and verify passenger boarding.",
    ),
}

data class Institution(
    val id: String,
    val initials: String,
    val name: String,
    val type: String,
    val code: String,
    val helpline: String,
)

enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    PENDING,
}

enum class BoardingStatus {
    BOARDED,
    NOT_BOARDED,
    AWAITING,
}

data class AttendanceHistoryEntry(
    val id: String,
    val dateLabel: String,
    val summary: String,
    val badgeLabel: String,
    val isPositive: Boolean,
)

data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
)

data class RouteStop(
    val id: String,
    val index: Int,
    val name: String,
    val subtitle: String,
    val scheduledTime: String,
    val etaMinutes: Int,
    val passengerCount: Int,
    val state: StopState,
    val latitude: Double,
    val longitude: Double,
) {
    val geoPoint: GeoPoint
        get() = GeoPoint(latitude, longitude)
}

enum class StopState {
    COMPLETED,
    NEXT,
    UPCOMING,
    DESTINATION,
    SKIPPED,
}

data class ShortestPathSummary(
    val orderedStopIds: List<String> = emptyList(),
    val completedPathPoints: List<GeoPoint> = emptyList(),
    val polylinePoints: List<GeoPoint> = emptyList(),
    val totalDistanceKm: Double = 0.0,
    val estimatedDurationMinutes: Int = 0,
    val distanceSavedKm: Double = 0.0,
    val isOptimizedOrder: Boolean = false,
    val sourceLabel: String = "Local Shortest-Path Solver",
    val isMapsAuthDenied: Boolean = false,
)

data class PassengerBoardingItem(
    val id: String,
    val name: String,
    val studentId: String,
    val stopName: String,
    val selfAttendance: AttendanceStatus,
    val boardingStatus: BoardingStatus,
)

data class ScheduleDay(
    val dayShort: String,
    val dayNumber: String,
    val morningPickupTime: String,
    val morningEtaTime: String,
    val morningArrivalTime: String,
    val eveningDepartTime: String,
    val eveningArrivalTime: String,
)

data class NotificationItem(
    val id: String,
    val group: String,
    val title: String,
    val message: String,
    val time: String,
    val type: NotificationType,
    val isUnread: Boolean,
)

enum class NotificationType {
    APPROACHING,
    DELAYED,
    TRIP_STARTED,
    REMINDER,
    COMPLETED,
    DIVERSION,
    PASSENGER_UPDATE,
    SCHEDULE_UPDATE,
}

data class ChatMessage(
    val id: String,
    val senderIsPassenger: Boolean,
    val text: String,
    val timestamp: String,
    val isDelivered: Boolean = true,
    val isRead: Boolean = true,
)

data class EmergencyDispatchRecord(
    val category: String,
    val timestamp: String,
)
