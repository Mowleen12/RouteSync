package com.example.network

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

internal class RouteSyncApi {
    private val baseUrl = BuildConfig.ROUTESYNC_API_BASE_URL.trim().trimEnd('/')
    private val client = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    data class Session(val token: String, val user: JSONObject)

    suspend fun signIn(email: String, password: String): Session = withContext(Dispatchers.IO) {
        val response = request(
            path = "/api/auth/login",
            body = JSONObject()
                .put("email", email)
                .put("password", password),
        )
        val token = response.optString("token")
        val user = response.optJSONObject("user")
        if (token.isBlank() || user == null) {
            throw IOException("The RouteSync API returned an invalid sign-in response.")
        }
        Session(token, user)
    }

    suspend fun loadWorkspace(token: String): JSONObject = withContext(Dispatchers.IO) {
        request(path = "/api/workspace", token = token)
    }

    suspend fun updateAttendance(token: String, passengerId: String, status: String) {
        withContext(Dispatchers.IO) {
            request(
                path = "/api/attendance/${passengerId.encodePathSegment()}",
                token = token,
                method = "PATCH",
                body = JSONObject().put("selfReportedStatus", status),
            )
        }
    }

    suspend fun updateBoarding(token: String, passengerId: String, status: String) {
        withContext(Dispatchers.IO) {
            request(
                path = "/api/attendance/${passengerId.encodePathSegment()}",
                token = token,
                method = "PATCH",
                body = JSONObject().put("driverVerifiedStatus", status),
            )
        }
    }

    suspend fun startTrip(token: String) {
        withContext(Dispatchers.IO) {
            request(
                path = "/api/mobile/driver/trip/start",
                token = token,
                method = "POST",
                body = JSONObject(),
            )
        }
    }

    suspend fun completeTrip(token: String, note: String) {
        withContext(Dispatchers.IO) {
            request(
                path = "/api/mobile/driver/trip/complete",
                token = token,
                method = "POST",
                body = JSONObject().put("note", note),
            )
        }
    }

    suspend fun updateLocation(token: String, latitude: Double, longitude: Double) {
        withContext(Dispatchers.IO) {
            request(
                path = "/api/mobile/driver/location",
                token = token,
                method = "POST",
                body = JSONObject()
                    .put("latitude", latitude)
                    .put("longitude", longitude),
            )
        }
    }

    private fun request(
        path: String,
        token: String? = null,
        method: String = "GET",
        body: JSONObject? = null,
    ): JSONObject {
        if (baseUrl.isBlank()) {
            throw IOException("RouteSync API is not configured. Set ROUTESYNC_API_BASE_URL in the app .env file.")
        }
        if (!baseUrl.startsWith("https://", ignoreCase = true)) {
            throw IOException("ROUTESYNC_API_BASE_URL must use HTTPS.")
        }
        val requestBody = body?.toString()?.toRequestBody(JSON_MEDIA_TYPE)
        val builder = Request.Builder().url("$baseUrl$path")
        if (token != null) builder.header("Authorization", "Bearer $token")
        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post(requestBody ?: "{}".toRequestBody(JSON_MEDIA_TYPE))
            "PATCH" -> builder.patch(requestBody ?: "{}".toRequestBody(JSON_MEDIA_TYPE))
            else -> throw IllegalArgumentException("Unsupported RouteSync API method: $method")
        }

        client.newCall(builder.build()).execute().use { response ->
            val responseText = response.body?.string().orEmpty()
            val json = if (responseText.isBlank()) JSONObject() else JSONObject(responseText)
            if (!response.isSuccessful) {
                throw IOException(json.optString("error").ifBlank { "RouteSync API request failed (${response.code})." })
            }
            return json
        }
    }

    private fun String.encodePathSegment(): String =
        java.net.URLEncoder.encode(this, Charsets.UTF_8.name()).replace("+", "%20")

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
