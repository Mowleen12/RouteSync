package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.location.RouteDirectionsRepository
import com.example.network.RouteSyncApi
import com.example.model.AttendanceHistoryEntry
import com.example.model.AttendanceStatus
import com.example.model.BoardingStatus
import com.example.model.ChatMessage
import com.example.model.EmergencyDispatchRecord
import com.example.model.GeoPoint
import com.example.model.Institution
import com.example.model.NotificationItem
import com.example.model.NotificationType
import com.example.model.PassengerBoardingItem
import com.example.model.RouteStop
import com.example.model.ScheduleDay
import com.example.model.ShortestPathSummary
import com.example.model.StopState
import com.example.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class RouteSyncUiState(
    val institutions: List<Institution> = defaultInstitutions(),
    val selectedInstitutionId: String = "sharda",
    val institutionSearchQuery: String = "Sharda",
    val selectedRole: UserRole = UserRole.STUDENT,
    val loginIdentifier: String = "",
    val loginPassword: String = "",
    val otpDigits: List<String> = listOf("4", "8", "2", "9", "1", ""),
    val otpSecondsRemaining: Int = 102,
    val locationGranted: Boolean = false,
    val notificationGranted: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isSigningIn: Boolean = false,
    val apiError: String? = null,
    val apiPassengerId: String? = null,
    val vehicleNumber: String = "DL 3C AB 1234",
    val vehicleModel: String = "Tata Starbus Ultra AC",
    val vehicleCapacity: Int = 42,
    val routeName: String = "Sector 18 – University Campus",
    val driverName: String = "Rajesh Kumar",
    val driverId: String = "DRV-SU-104",
    val driverPhone: String = "+91 98104 55123",
    val passengerName: String = "Aarav Sharma",
    val passengerId: String = "SU-2024-0842",
    val passengerDepartment: String = "B.Tech CSE — Year 3",
    val passengerPhone: String = "+91 98104 77412",
    val pickupStop: String = "Botanical Garden",
    val morningStatus: AttendanceStatus = AttendanceStatus.PRESENT,
    val morningSubmitted: Boolean = true,
    val morningLockedByCutoff: Boolean = false,
    val eveningSelection: AttendanceStatus = AttendanceStatus.PENDING,
    val eveningSubmitted: Boolean = false,
    val simulateAttendanceFailure: Boolean = false,
    val attendanceHistory: List<AttendanceHistoryEntry> = defaultAttendanceHistory(),
    val scheduleDays: List<ScheduleDay> = defaultScheduleDays(),
    val selectedScheduleDayIndex: Int = 5,
    val stops: List<RouteStop> = defaultRouteStops(),
    val passengers: List<PassengerBoardingItem> = defaultPassengers(),
    val passengerSearchQuery: String = "",
    val isTripActive: Boolean = true,
    val tripElapsedSeconds: Int = 18 * 60 + 24,
    val lastIncidentNote: String = "",
    val passengerNotifications: List<NotificationItem> = defaultPassengerNotifications(),
    val driverNotifications: List<NotificationItem> = defaultDriverNotifications(),
    val chatMessages: List<ChatMessage> = defaultChatMessages(),
    val failedMessageText: String = "Please wait, reaching Botanical Garden Gate 1 now.",
    val notificationsEnabled: Boolean = true,
    val selectedLanguage: String = "English (India)",
    val lastEmergencyDispatch: EmergencyDispatchRecord = EmergencyDispatchRecord(
        category = "24/7 Transport Control Alert",
        timestamp = "08:50 AM",
    ),
    val resetPasswordSuccess: Boolean = false,
    val busLocation: GeoPoint = GeoPoint(28.5674, 77.3304),
    val shortestPath: ShortestPathSummary = RouteDirectionsRepository.computeLocalShortestPath(
        busLocation = GeoPoint(28.5674, 77.3304),
        stops = defaultRouteStops(),
        optimizeOrder = true,
    ).summary,
    val isComputingShortestPath: Boolean = false,
) {
    val selectedInstitution: Institution
        get() = institutions.firstOrNull { it.id == selectedInstitutionId } ?: institutions.first()

    val filteredInstitutions: List<Institution>
        get() {
            val q = institutionSearchQuery.trim()
            if (q.isEmpty()) return institutions
            val filtered = institutions.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.code.contains(q, ignoreCase = true) ||
                    it.type.contains(q, ignoreCase = true)
            }
            return filtered.ifEmpty { institutions }
        }

    val unreadPassengerNotificationCount: Int
        get() = passengerNotifications.count { it.isUnread }

    val unreadDriverNotificationCount: Int
        get() = driverNotifications.count { it.isUnread }

    val presentPassengerCount: Int
        get() = 28 + if (morningStatus == AttendanceStatus.PRESENT) 1 else 0

    val absentPassengerCount: Int
        get() = 5 + if (morningStatus == AttendanceStatus.ABSENT) 1 else 0

    val boardedPassengerCount: Int
        get() = 13 + passengers.count { it.boardingStatus == BoardingStatus.BOARDED }

    val completedStopCount: Int
        get() = stops.count { it.state == StopState.COMPLETED || it.state == StopState.SKIPPED }

    val nextStop: RouteStop
        get() = stops.firstOrNull { it.state == StopState.NEXT }
            ?: stops.firstOrNull { it.state == StopState.UPCOMING }
            ?: stops.last()
}

class RouteSyncViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RouteSyncUiState())
    val uiState: StateFlow<RouteSyncUiState> = _uiState.asStateFlow()
    private val api = RouteSyncApi()
    private var authToken: String? = null
    private var signedInUser: JSONObject? = null
    private var lastLocationSentAtMillis = 0L

    init {
        recalculateShortestPath(optimizeStopOrder = true)
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val nextOtp = if (state.otpSecondsRemaining > 0) state.otpSecondsRemaining - 1 else 0
                    val nextTripSec = if (state.isTripActive) state.tripElapsedSeconds + 1 else state.tripElapsedSeconds
                    state.copy(
                        otpSecondsRemaining = nextOtp,
                        tripElapsedSeconds = nextTripSec,
                    )
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(15_000L)
                val token = authToken ?: continue
                val user = signedInUser ?: continue
                try {
                    refreshWorkspace(token, user)
                } catch (error: Exception) {
                    showApiError(error.message ?: "Could not refresh the shared RouteSync workspace.")
                }
            }
        }
    }

    fun updateInstitutionSearch(query: String) {
        _uiState.update { it.copy(institutionSearchQuery = query) }
    }

    fun selectInstitution(id: String) {
        _uiState.update { it.copy(selectedInstitutionId = id) }
    }

    fun selectRole(role: UserRole) {
        _uiState.update { state ->
            val defaultIdentifier = ""
            val displayPassengerName = when (role) {
                UserRole.FACULTY -> "Dr. Meera Iyer"
                else -> "Aarav Sharma"
            }
            val displayDepartment = when (role) {
                UserRole.FACULTY -> "Associate Professor • CSE"
                else -> "B.Tech CSE — Year 3"
            }
            state.copy(
                selectedRole = role,
                loginIdentifier = defaultIdentifier,
                passengerName = displayPassengerName,
                passengerDepartment = displayDepartment,
            )
        }
    }

    fun updateLoginIdentifier(value: String) {
        _uiState.update { it.copy(loginIdentifier = value) }
    }

    fun updateLoginPassword(value: String) {
        _uiState.update { it.copy(loginPassword = value) }
    }

    fun updateOtpDigit(index: Int, value: String) {
        val clean = value.filter { it.isDigit() }.takeLast(1)
        _uiState.update { state ->
            val updated = state.otpDigits.toMutableList()
            if (index in updated.indices) {
                updated[index] = clean
            }
            state.copy(otpDigits = updated)
        }
    }

    fun resendOtp() {
        _uiState.update { it.copy(otpSecondsRemaining = 120) }
    }

    fun signIn(onComplete: (Boolean) -> Unit) {
        if (_uiState.value.isSigningIn) return
        _uiState.update { it.copy(isSigningIn = true, apiError = null) }
        viewModelScope.launch {
            try {
                val session = api.signIn(
                    email = _uiState.value.loginIdentifier.trim(),
                    password = _uiState.value.loginPassword,
                )
                val workspace = api.loadWorkspace(session.token)
                val signedInState = workspace.toSignedInState(session.user)
                authToken = session.token
                signedInUser = session.user
                _uiState.update {
                    signedInState.copy(
                        isLoggedIn = true,
                        isSigningIn = false,
                        apiError = null,
                    )
                }
                onComplete(true)
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isSigningIn = false,
                        apiError = error.message ?: "Could not connect to the RouteSync service.",
                    )
                }
                onComplete(false)
            }
        }
    }

    fun rejectUnsupportedOtpLogin() {
        _uiState.update {
            it.copy(apiError = "One-time-code sign-in is not available yet. Sign in with your institution password.")
        }
    }

    private fun JSONObject.toSignedInState(user: JSONObject): RouteSyncUiState {
        val email = user.optString("email").lowercase()
        val role = user.optString("role")
        val passengers = optJSONArray("passengers").asJsonObjects()
        val drivers = optJSONArray("drivers").asJsonObjects()
        val passenger = passengers.firstOrNull { it.optString("email").equals(email, ignoreCase = true) }
        val driver = drivers.firstOrNull { it.optString("email").equals(email, ignoreCase = true) }
        val selectedDriver = driver.takeIf { role == "driver" }
        val selectedPassenger = passenger.takeIf { role == "passenger" }
        if (selectedDriver == null && selectedPassenger == null) {
            throw IllegalStateException("This account has no assigned passenger or driver profile in the RouteSync workspace.")
        }

        val routes = optJSONArray("routes").asJsonObjects()
        val vehicles = optJSONArray("vehicles").asJsonObjects()
        val selectedRouteId = selectedDriver?.optString("routeId")
            ?: selectedPassenger?.optString("routeId").orEmpty()
        val route = routes.firstOrNull { it.optString("id") == selectedRouteId }
        if (selectedRouteId.isBlank() || route == null) {
            throw IllegalStateException("No route is assigned to this RouteSync account yet.")
        }
        val assignedVehicleId = selectedDriver?.optString("vehicleId")
        val vehicle = vehicles.firstOrNull {
            (assignedVehicleId != null && it.optString("id") == assignedVehicleId) ||
                it.optString("registration") == route.optString("vehicleReg")
        }
        val routeStops = optJSONArray("stops").asJsonObjects()
            .filter { it.optString("routeId") == selectedRouteId }
            .sortedBy { it.optInt("orderIndex") }
        if (routeStops.isEmpty()) {
            throw IllegalStateException("No stops are configured for the assigned RouteSync route.")
        }
        val mappedStops = routeStops.mapIndexed { index, stop ->
            val coordinates = stop.optString("coordinates").split(',')
            val latitude = stop.optDoubleOrNull("lat") ?: coordinates.getOrNull(0)?.trim()?.toDoubleOrNull() ?: 0.0
            val longitude = stop.optDoubleOrNull("lng") ?: coordinates.getOrNull(1)?.trim()?.toDoubleOrNull() ?: 0.0
            RouteStop(
                id = stop.optString("id"),
                index = index + 1,
                name = stop.optString("name", "Stop ${index + 1}"),
                subtitle = stop.optString("designation"),
                scheduledTime = stop.optString("estArrival"),
                etaMinutes = 0,
                passengerCount = stop.optInt("passengerCount"),
                state = when {
                    index == 0 -> StopState.NEXT
                    index == routeStops.lastIndex -> StopState.DESTINATION
                    else -> StopState.UPCOMING
                },
                latitude = latitude,
                longitude = longitude,
            )
        }

        val routePassengers = passengers.filter { it.optString("routeId") == selectedRouteId }
        val mappedPassengers = routePassengers.map { item ->
            PassengerBoardingItem(
                id = item.optString("id"),
                name = item.optString("name"),
                studentId = item.optString("externalId").ifBlank { item.optString("id") },
                stopName = item.optString("pickupStop"),
                selfAttendance = item.optString("selfReportedStatus").toAttendanceStatus(),
                boardingStatus = when (item.optString("driverVerifiedStatus")) {
                    "Boarded" -> BoardingStatus.BOARDED
                    "Not Boarded" -> BoardingStatus.NOT_BOARDED
                    else -> BoardingStatus.AWAITING
                },
            )
        }
        val loggedInPassenger = selectedPassenger ?: JSONObject()
        val institution = optJSONObject("institution") ?: JSONObject()
        val selectedRole = if (selectedDriver != null) UserRole.DRIVER else {
            if (loggedInPassenger.optString("role").equals("Student", ignoreCase = true)) {
                UserRole.STUDENT
            } else {
                UserRole.FACULTY
            }
        }
        val defaults = RouteSyncUiState()
        val location = vehicle?.let {
            GeoPoint(it.optDouble("lat", defaults.busLocation.latitude), it.optDouble("lng", defaults.busLocation.longitude))
        } ?: defaults.busLocation
        val name = selectedDriver?.optString("name") ?: loggedInPassenger.optString("name")
        val institutionName = institution.optString("name", defaults.selectedInstitution.name)
        val primaryStop = selectedDriver?.let { mappedStops.first().name } ?: loggedInPassenger.optString("pickupStop")
        val status = loggedInPassenger.optString("selfReportedStatus").toAttendanceStatus()
        val workspaceNotifications = optJSONArray("notifications").asJsonObjects().map { item ->
            val title = item.optString("title")
            val type = when {
                title.contains("delay", ignoreCase = true) -> NotificationType.DELAYED
                title.contains("trip", ignoreCase = true) -> NotificationType.TRIP_STARTED
                title.contains("schedule", ignoreCase = true) -> NotificationType.SCHEDULE_UPDATE
                title.contains("complete", ignoreCase = true) -> NotificationType.COMPLETED
                else -> NotificationType.REMINDER
            }
            NotificationItem(
                id = item.optString("id"),
                group = item.optString("audience"),
                title = title,
                message = item.optString("message"),
                time = item.optString("sentAt"),
                type = type,
                isUnread = true,
            )
        }
        val activeTrip = optJSONArray("trips").asJsonObjects().any {
            it.optString("routeId") == selectedRouteId &&
                (it.optString("status") == "On Route" || it.optString("status") == "Delayed")
        }

        return defaults.copy(
            selectedRole = selectedRole,
            loginIdentifier = email,
            selectedInstitutionId = "sharda",
            institutions = listOf(defaults.selectedInstitution.copy(name = institutionName)),
            passengerName = name.ifBlank { defaults.passengerName },
            passengerId = loggedInPassenger.optString("externalId").ifBlank { loggedInPassenger.optString("id", defaults.passengerId) },
            apiPassengerId = loggedInPassenger.optString("id").takeIf { it.isNotBlank() },
            passengerDepartment = loggedInPassenger.optString("department", defaults.passengerDepartment),
            passengerPhone = loggedInPassenger.optString("phone", defaults.passengerPhone),
            routeName = route.optString("name", defaults.routeName),
            vehicleNumber = vehicle?.optString("registration").orEmpty(),
            vehicleModel = vehicle?.optString("model").orEmpty(),
            vehicleCapacity = vehicle?.optInt("capacity", defaults.vehicleCapacity) ?: defaults.vehicleCapacity,
            driverName = selectedDriver?.optString("name") ?: route.optString("driverName", defaults.driverName),
            driverId = selectedDriver?.optString("employeeId") ?: selectedDriver?.optString("id") ?: defaults.driverId,
            driverPhone = vehicle?.optString("driverPhone") ?: defaults.driverPhone,
            pickupStop = primaryStop?.ifBlank { defaults.pickupStop } ?: defaults.pickupStop,
            morningStatus = status,
            morningSubmitted = status != AttendanceStatus.PENDING,
            stops = mappedStops,
            passengers = mappedPassengers,
            passengerNotifications = workspaceNotifications,
            driverNotifications = workspaceNotifications,
            attendanceHistory = emptyList(),
            chatMessages = emptyList(),
            isTripActive = selectedDriver != null && activeTrip,
            tripElapsedSeconds = 0,
            busLocation = if (vehicle != null) location else mappedStops.first().geoPoint,
        )
    }

    private suspend fun refreshWorkspace(token: String, user: JSONObject) {
        val refreshed = api.loadWorkspace(token).toSignedInState(user)
        _uiState.update { current ->
            refreshed.copy(
                isLoggedIn = current.isLoggedIn,
                locationGranted = current.locationGranted,
                notificationGranted = current.notificationGranted,
                selectedLanguage = current.selectedLanguage,
                notificationsEnabled = current.notificationsEnabled,
                apiError = null,
            )
        }
    }

    private fun JSONArray?.asJsonObjects(): List<JSONObject> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optJSONObject(it) }
    }

    private fun JSONObject.optDoubleOrNull(key: String): Double? {
        if (!has(key) || isNull(key)) return null
        return optDouble(key).takeIf { it.isFinite() }
    }

    private fun String.toAttendanceStatus(): AttendanceStatus = when (lowercase()) {
        "present" -> AttendanceStatus.PRESENT
        "absent" -> AttendanceStatus.ABSENT
        else -> AttendanceStatus.PENDING
    }

    private fun AttendanceStatus.toApiValue(): String = when (this) {
        AttendanceStatus.PRESENT -> "Present"
        AttendanceStatus.ABSENT -> "Absent"
        AttendanceStatus.PENDING -> "Pending"
    }

    private fun BoardingStatus.toApiValue(): String = when (this) {
        BoardingStatus.BOARDED -> "Boarded"
        BoardingStatus.NOT_BOARDED -> "Not Boarded"
        BoardingStatus.AWAITING -> "Not Boarded"
    }

    fun updatePermissions(locationGranted: Boolean, notificationGranted: Boolean) {
        _uiState.update {
            it.copy(
                locationGranted = locationGranted,
                notificationGranted = notificationGranted,
            )
        }
    }

    fun completePasswordReset() {
        _uiState.update { it.copy(resetPasswordSuccess = true) }
    }

    fun clearPasswordResetBanner() {
        _uiState.update { it.copy(resetPasswordSuccess = false) }
    }

    fun setMorningAttendance(status: AttendanceStatus) {
        val token = authToken ?: return showApiError("Sign in to submit attendance.")
        val passengerId = _uiState.value.apiPassengerId
            ?: return showApiError("No passenger record is assigned to this account.")
        if (_uiState.value.morningLockedByCutoff) return
        viewModelScope.launch {
            try {
                api.updateAttendance(token, passengerId, status.toApiValue())
                _uiState.update { state ->
                    state.copy(
                        morningStatus = status,
                        morningSubmitted = true,
                        apiError = null,
                        passengers = state.passengers.map {
                            if (it.id == passengerId) it.copy(selfAttendance = status) else it
                        },
                    )
                }
            } catch (error: Exception) {
                showApiError(error.message ?: "Attendance could not be saved.")
            }
        }
    }

    fun toggleMorningCutoffLock() {
        _uiState.update { it.copy(morningLockedByCutoff = !it.morningLockedByCutoff) }
    }

    fun setEveningSelection(status: AttendanceStatus) {
        _uiState.update { it.copy(eveningSelection = status) }
    }

    /**
     * Submits evening attendance. Returns true on success, false if failure simulation is enabled.
     */
    fun submitEveningAttendance(): Boolean {
        val current = _uiState.value
        if (current.simulateAttendanceFailure) return false
        val finalStatus = if (current.eveningSelection == AttendanceStatus.PENDING) {
            AttendanceStatus.PRESENT
        } else {
            current.eveningSelection
        }
        _uiState.update { state ->
            val badge = if (finalStatus == AttendanceStatus.PRESENT) "Submitted" else "Absent"
            val newEntry = AttendanceHistoryEntry(
                id = "hist_today_eve",
                dateLabel = "Sat, 05 Dec (Evening)",
                summary = "Self: ${badge} • Cutoff 03:30 PM",
                badgeLabel = badge,
                isPositive = finalStatus == AttendanceStatus.PRESENT,
            )
            val filtered = state.attendanceHistory.filterNot { it.id == "hist_today_eve" }
            state.copy(
                eveningSelection = finalStatus,
                eveningSubmitted = true,
                attendanceHistory = listOf(newEntry) + filtered,
            )
        }
        return true
    }

    fun toggleSimulateAttendanceFailure(enabled: Boolean) {
        _uiState.update { it.copy(simulateAttendanceFailure = enabled) }
    }

    fun selectScheduleDay(index: Int) {
        _uiState.update { it.copy(selectedScheduleDayIndex = index) }
    }

    fun markAllPassengerNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                passengerNotifications = state.passengerNotifications.map { it.copy(isUnread = false) },
            )
        }
    }

    fun clearAllPassengerNotifications() {
        _uiState.update { it.copy(passengerNotifications = emptyList()) }
    }

    fun restoreSampleNotifications() {
        _uiState.update {
            it.copy(
                passengerNotifications = defaultPassengerNotifications(),
                driverNotifications = defaultDriverNotifications(),
            )
        }
    }

    fun clearAllDriverNotifications() {
        _uiState.update { it.copy(driverNotifications = emptyList()) }
    }

    fun sendChatMessage(text: String, fromPassenger: Boolean): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return false
        _uiState.update { state ->
            val msg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}",
                senderIsPassenger = fromPassenger,
                text = trimmed,
                timestamp = "08:51 AM",
                isDelivered = true,
                isRead = true,
            )
            state.copy(chatMessages = state.chatMessages + msg)
        }
        return true
    }

    fun retryFailedChatMessage() {
        _uiState.update { state ->
            val msg = ChatMessage(
                id = "msg_retry_${System.currentTimeMillis()}",
                senderIsPassenger = true,
                text = state.failedMessageText,
                timestamp = "08:52 AM",
                isDelivered = true,
                isRead = true,
            )
            state.copy(chatMessages = state.chatMessages + msg)
        }
    }

    fun clearChatMessages() {
        _uiState.update { it.copy(chatMessages = emptyList()) }
    }

    fun updatePassengerSearch(query: String) {
        _uiState.update { it.copy(passengerSearchQuery = query) }
    }

    fun setPassengerBoarding(passengerId: String, status: BoardingStatus) {
        val token = authToken ?: return showApiError("Sign in to update passenger boarding.")
        viewModelScope.launch {
            try {
                api.updateBoarding(token, passengerId, status.toApiValue())
                _uiState.update { state ->
                    state.copy(
                        apiError = null,
                        passengers = state.passengers.map {
                            if (it.id == passengerId) it.copy(boardingStatus = status) else it
                        },
                    )
                }
            } catch (error: Exception) {
                showApiError(error.message ?: "Boarding status could not be saved.")
            }
        }
    }

    private fun showApiError(message: String) {
        _uiState.update { it.copy(apiError = message) }
    }

    fun updateStopState(stopId: String, newState: StopState) {
        _uiState.update { state ->
            val updated = state.stops.map { stop ->
                if (stop.id == stopId) stop.copy(state = newState) else stop
            }.toMutableList()
            // Automatically promote the first upcoming stop to NEXT if none is currently NEXT
            if (updated.none { it.state == StopState.NEXT }) {
                val nextIdx = updated.indexOfFirst { it.state == StopState.UPCOMING || it.state == StopState.DESTINATION }
                if (nextIdx >= 0) {
                    updated[nextIdx] = updated[nextIdx].copy(state = StopState.NEXT)
                }
            }
            val updatedBusLocation = if (newState == StopState.COMPLETED) {
                updated.firstOrNull { it.id == stopId }?.geoPoint ?: state.busLocation
            } else {
                state.busLocation
            }
            val localSummary = RouteDirectionsRepository.computeLocalShortestPath(
                busLocation = updatedBusLocation,
                stops = updated,
                optimizeOrder = true,
            )
            state.copy(
                stops = localSummary.reorderedStops,
                busLocation = updatedBusLocation,
                shortestPath = localSummary.summary,
            )
        }
        recalculateShortestPath(optimizeStopOrder = true)
    }

    fun startTrip(onComplete: (Boolean) -> Unit = {}) {
        val token = authToken ?: return showApiError("Sign in to start a trip.")
        val user = signedInUser ?: return showApiError("Sign in to start a trip.")
        viewModelScope.launch {
            try {
                api.startTrip(token)
                refreshWorkspace(token, user)
                onComplete(true)
            } catch (error: Exception) {
                showApiError(error.message ?: "The trip could not be started.")
                onComplete(false)
            }
        }
    }

    fun completeTrip(note: String, onComplete: (Boolean) -> Unit = {}) {
        val token = authToken ?: return showApiError("Sign in to complete a trip.")
        val user = signedInUser ?: return showApiError("Sign in to complete a trip.")
        viewModelScope.launch {
            try {
                api.completeTrip(token, note)
                refreshWorkspace(token, user)
                _uiState.update { it.copy(lastIncidentNote = note) }
                onComplete(true)
            } catch (error: Exception) {
                showApiError(error.message ?: "The trip could not be completed.")
                onComplete(false)
            }
        }
    }

    fun updateBusLocation(latitude: Double, longitude: Double) {
        val token = authToken
        val now = System.currentTimeMillis()
        val shouldSync = now - lastLocationSentAtMillis >= 5_000L
        if (token != null && shouldSync) lastLocationSentAtMillis = now
        val newLocation = GeoPoint(latitude, longitude)
        _uiState.update { state ->
            val localSummary = RouteDirectionsRepository.computeLocalShortestPath(
                busLocation = newLocation,
                stops = state.stops,
                optimizeOrder = true,
            )
            state.copy(
                busLocation = newLocation,
                shortestPath = localSummary.summary,
            )
        }
        recalculateShortestPath(optimizeStopOrder = true)
        if (token != null && shouldSync) {
            viewModelScope.launch {
                try {
                    api.updateLocation(token, latitude, longitude)
                    _uiState.update { it.copy(apiError = null) }
                } catch (error: Exception) {
                    showApiError(error.message ?: "The vehicle location could not be shared.")
                }
            }
        }
    }

    fun recalculateShortestPath(optimizeStopOrder: Boolean = true) {
        val snapshot = _uiState.value
        val immediate = RouteDirectionsRepository.computeLocalShortestPath(
            busLocation = snapshot.busLocation,
            stops = snapshot.stops,
            optimizeOrder = optimizeStopOrder,
        )
        _uiState.update {
            it.copy(
                stops = immediate.reorderedStops,
                shortestPath = immediate.summary,
                isComputingShortestPath = RouteDirectionsRepository.hasValidOlaMapsApiKey(),
            )
        }
        if (RouteDirectionsRepository.hasValidOlaMapsApiKey()) {
            viewModelScope.launch {
                val apiResult = RouteDirectionsRepository.fetchShortestPath(
                    busLocation = snapshot.busLocation,
                    stops = snapshot.stops,
                    optimizeOrder = optimizeStopOrder,
                )
                _uiState.update {
                    it.copy(
                        stops = apiResult.reorderedStops,
                        shortestPath = apiResult.summary,
                        isComputingShortestPath = false,
                    )
                }
            }
        }
    }

    fun toggleNotificationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun selectLanguage(language: String) {
        _uiState.update { it.copy(selectedLanguage = language) }
    }

    fun dispatchEmergency(category: String) {
        _uiState.update {
            it.copy(
                lastEmergencyDispatch = EmergencyDispatchRecord(
                    category = category,
                    timestamp = "08:50 AM",
                ),
            )
        }
    }

    fun logout() {
        authToken = null
        signedInUser = null
        lastLocationSentAtMillis = 0L
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                loginPassword = "",
                apiError = null,
            )
        }
    }
}

private fun defaultInstitutions(): List<Institution> = listOf(
    Institution(
        id = "sharda",
        initials = "SU",
        name = "Sharda University",
        type = "University",
        code = "SHARDA-01",
        helpline = "1800 112 233",
    ),
    Institution(
        id = "dpsn",
        initials = "DP",
        name = "Delhi Public School Noida",
        type = "School",
        code = "DPSN-14",
        helpline = "1800 114 455",
    ),
    Institution(
        id = "apex",
        initials = "AT",
        name = "Apex Tech Park Corporate",
        type = "Corporate Office",
        code = "APEX-09",
        helpline = "1800 118 899",
    ),
)

private fun defaultAttendanceHistory(): List<AttendanceHistoryEntry> = listOf(
    AttendanceHistoryEntry(
        id = "hist_fri",
        dateLabel = "Fri, 04 Dec",
        summary = "Self: Present • Driver: Boarded",
        badgeLabel = "Boarded",
        isPositive = true,
    ),
    AttendanceHistoryEntry(
        id = "hist_thu",
        dateLabel = "Thu, 03 Dec",
        summary = "Self: Absent • Cutoff 07:30 AM",
        badgeLabel = "Absent",
        isPositive = false,
    ),
)

private fun defaultScheduleDays(): List<ScheduleDay> = listOf(
    ScheduleDay("Mon", "30", "08:45 AM", "ETA 08:50 AM", "09:15 AM", "04:30 PM", "05:05 PM"),
    ScheduleDay("Tue", "01", "08:45 AM", "ETA 08:48 AM", "09:12 AM", "04:30 PM", "05:02 PM"),
    ScheduleDay("Wed", "02", "08:45 AM", "ETA 08:51 AM", "09:15 AM", "04:30 PM", "05:05 PM"),
    ScheduleDay("Thu", "03", "08:45 AM", "ETA 08:49 AM", "09:14 AM", "04:30 PM", "05:04 PM"),
    ScheduleDay("Fri", "04", "08:45 AM", "ETA 08:52 AM", "09:16 AM", "04:30 PM", "05:06 PM"),
    ScheduleDay("Sat", "05", "08:45 AM", "ETA 08:53 AM", "09:15 AM", "04:30 PM", "05:05 PM"),
)

private fun defaultRouteStops(): List<RouteStop> = listOf(
    RouteStop(
        id = "stop_1",
        index = 1,
        name = "Sector 18 Metro Gate",
        subtitle = "08:10 AM • 9 boarded",
        scheduledTime = "08:10 AM",
        etaMinutes = 0,
        passengerCount = 9,
        state = StopState.COMPLETED,
        latitude = 28.5708,
        longitude = 77.3261,
    ),
    RouteStop(
        id = "stop_2",
        index = 2,
        name = "Botanical Garden",
        subtitle = "ETA 08:53 AM • 12 passengers",
        scheduledTime = "08:45 AM",
        etaMinutes = 8,
        passengerCount = 12,
        state = StopState.NEXT,
        latitude = 28.5643,
        longitude = 77.3342,
    ),
    RouteStop(
        id = "stop_3",
        index = 3,
        name = "Amity University Gate",
        subtitle = "ETA 09:02 AM • 8 passengers",
        scheduledTime = "09:02 AM",
        etaMinutes = 14,
        passengerCount = 8,
        state = StopState.UPCOMING,
        latitude = 28.5441,
        longitude = 77.3332,
    ),
    RouteStop(
        id = "stop_4",
        index = 4,
        name = "Sharda University Campus",
        subtitle = "ETA 09:15 AM • Drop-off",
        scheduledTime = "09:15 AM",
        etaMinutes = 22,
        passengerCount = 0,
        state = StopState.DESTINATION,
        latitude = 28.4744,
        longitude = 77.4820,
    ),
)

private fun defaultPassengers(): List<PassengerBoardingItem> = listOf(
    PassengerBoardingItem(
        id = "p_aarav",
        name = "Aarav Sharma",
        studentId = "SU-2024-0842",
        stopName = "Botanical Garden",
        selfAttendance = AttendanceStatus.PRESENT,
        boardingStatus = BoardingStatus.BOARDED,
    ),
    PassengerBoardingItem(
        id = "p_priya",
        name = "Priya Nair",
        studentId = "SU-2023-1104",
        stopName = "Botanical Garden",
        selfAttendance = AttendanceStatus.PRESENT,
        boardingStatus = BoardingStatus.AWAITING,
    ),
    PassengerBoardingItem(
        id = "p_rohan",
        name = "Rohan Verma",
        studentId = "SU-2024-0391",
        stopName = "Botanical Garden",
        selfAttendance = AttendanceStatus.ABSENT,
        boardingStatus = BoardingStatus.NOT_BOARDED,
    ),
    PassengerBoardingItem(
        id = "p_ananya",
        name = "Ananya Gupta",
        studentId = "SU-2024-0519",
        stopName = "Amity University Gate",
        selfAttendance = AttendanceStatus.PRESENT,
        boardingStatus = BoardingStatus.AWAITING,
    ),
)

private fun defaultPassengerNotifications(): List<NotificationItem> = listOf(
    NotificationItem(
        id = "n1",
        group = "Today • 05 Dec",
        title = "Bus Approaching",
        message = "DL 3C AB 1234 is 8 minutes from Botanical Garden. ETA 08:53 AM.",
        time = "08:45 AM",
        type = NotificationType.APPROACHING,
        isUnread = true,
    ),
    NotificationItem(
        id = "n2",
        group = "Today • 05 Dec",
        title = "Bus Delayed",
        message = "Minor traffic near DND Flyway. Arrival shifted by 8 minutes.",
        time = "08:31 AM",
        type = NotificationType.DELAYED,
        isUnread = true,
    ),
    NotificationItem(
        id = "n3",
        group = "Today • 05 Dec",
        title = "Trip Started",
        message = "Rajesh Kumar started Sector 18 – University Campus morning trip.",
        time = "08:10 AM",
        type = NotificationType.TRIP_STARTED,
        isUnread = true,
    ),
    NotificationItem(
        id = "n4",
        group = "Yesterday • 04 Dec",
        title = "Attendance Reminder",
        message = "Mark your morning pickup status before the 07:30 AM cutoff.",
        time = "07:00 PM",
        type = NotificationType.REMINDER,
        isUnread = false,
    ),
    NotificationItem(
        id = "n5",
        group = "Yesterday • 04 Dec",
        title = "Trip Completed",
        message = "Evening drop-off at Botanical Garden completed at 05:06 PM.",
        time = "05:06 PM",
        type = NotificationType.COMPLETED,
        isUnread = false,
    ),
)

private fun defaultDriverNotifications(): List<NotificationItem> = listOf(
    NotificationItem(
        id = "dn1",
        group = "Today • 05 Dec",
        title = "Route Diversion Notice",
        message = "Use Mahamaya Flyover service lane due to road maintenance near Amity Gate.",
        time = "08:05 AM • Transport Desk",
        type = NotificationType.DIVERSION,
        isUnread = true,
    ),
    NotificationItem(
        id = "dn2",
        group = "Today • 05 Dec",
        title = "Passenger Attendance Update",
        message = "Rohan Verma (Botanical Garden) marked Absent for today's morning pickup.",
        time = "07:22 AM",
        type = NotificationType.PASSENGER_UPDATE,
        isUnread = true,
    ),
    NotificationItem(
        id = "dn3",
        group = "Yesterday • 04 Dec",
        title = "Schedule Update",
        message = "Evening campus departure shifted to 04:30 PM at Bay 4 for Saturday.",
        time = "Yesterday • Admin",
        type = NotificationType.SCHEDULE_UPDATE,
        isUnread = false,
    ),
)

private fun defaultChatMessages(): List<ChatMessage> = listOf(
    ChatMessage(
        id = "c1",
        senderIsPassenger = false,
        text = "Crossing Sector 18 signal now. Will reach Botanical Garden in 8 minutes.",
        timestamp = "08:45 AM",
    ),
    ChatMessage(
        id = "c2",
        senderIsPassenger = true,
        text = "I have reached the pickup point.",
        timestamp = "08:46 AM",
    ),
    ChatMessage(
        id = "c3",
        senderIsPassenger = false,
        text = "Reaching Botanical Garden in 5 minutes.",
        timestamp = "08:47 AM",
    ),
)
