package com.igcs.mobile

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

internal data class AuthSession(
    val accessToken: String,
    val email: String
)

internal sealed interface AuthOutcome {
    data class SignedIn(val session: AuthSession) : AuthOutcome
    data class Failed(val message: String) : AuthOutcome
}

internal object SupabaseAuthRepository {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun signIn(email: String, password: String): AuthOutcome = withContext(Dispatchers.IO) {
        if (email.isBlank() || password.isBlank()) {
            return@withContext AuthOutcome.Failed("Enter your email address and password.")
        }

        try {
            val payload = JSONObject()
                .put("email", email)
                .put("password", password)
            val request = Request.Builder()
                .url(BuildConfig.SUPABASE_URL.trimEnd('/') + "/auth/v1/token?grant_type=password")
                .header("apikey", BuildConfig.SUPABASE_KEY)
                .header("Accept", "application/json")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val responseText = response.body?.string().orEmpty()
                val responseJson = responseText.toJsonObject()
                if (!response.isSuccessful) {
                    return@withContext AuthOutcome.Failed(responseJson.authErrorMessage())
                }

                val accessToken = responseJson.optString("access_token").trim()
                val user = responseJson.optJSONObject("user")
                val accountEmail = user?.optString("email")?.trim().orEmpty().ifBlank { email }
                if (accessToken.isBlank() || user == null) {
                    return@withContext AuthOutcome.Failed(
                        "The sign-in response was incomplete. Please try again."
                    )
                }

                AuthOutcome.SignedIn(AuthSession(accessToken, accountEmail))
            }
        } catch (_: IOException) {
            AuthOutcome.Failed("Could not reach IGCS. Check your internet connection and try again.")
        } catch (_: Exception) {
            AuthOutcome.Failed("Sign-in could not be completed. Please try again.")
        }
    }

    suspend fun signOut(accessToken: String): Boolean = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) return@withContext true
        try {
            val request = Request.Builder()
                .url(BuildConfig.SUPABASE_URL.trimEnd('/') + "/auth/v1/logout")
                .header("apikey", BuildConfig.SUPABASE_KEY)
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/json")
                .post("{}".toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(request).execute().use { response ->
                response.isSuccessful || response.code == 401
            }
        } catch (_: IOException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    private fun String.toJsonObject(): JSONObject {
        return try {
            if (isBlank()) JSONObject() else JSONObject(this)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun JSONObject.authErrorMessage(): String {
        val raw = optString(
            "msg",
            optString(
                "message",
                optString("error_description", optString("error", "Sign-in failed. Check your details and try again."))
            )
        ).trim()

        return when {
            raw.contains("invalid login credentials", ignoreCase = true) ->
                "The email address or password is incorrect."
            raw.contains("email not confirmed", ignoreCase = true) ->
                "Please verify your email address before signing in."
            raw.contains("too many requests", ignoreCase = true) ->
                "Too many attempts. Wait a little while and try again."
            raw.isBlank() -> "Sign-in failed. Check your details and try again."
            else -> raw.take(180)
        }
    }
}
