package com.example.gymlogapp.repository

import android.util.Base64
import com.example.gymlogapp.model.LoginRequest
import com.example.gymlogapp.model.LoginResponse
import com.example.gymlogapp.model.RegisterRequest
import com.example.gymlogapp.model.UserProfileResponse
import kotlinx.serialization.Serializable
import com.example.gymlogapp.utils.TokenStore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.get
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.nio.charset.StandardCharsets

class AuthRepository(
    private val client: HttpClient,
    private val tokenStore: TokenStore
) {
    suspend fun login(email: String, password: String): LoginResponse {
        // A failed login must not leave a previous session token in storage.
        tokenStore.clearToken()
        val response = client.post("api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(email, password))
        }.body<LoginResponse>()

        check(response.token.isNotBlank())
        tokenStore.saveToken(response.token)
        tokenStore.saveUsername(
            response.user?.username?.takeIf { it.isNotBlank() }
                ?: email.substringBefore('@').ifBlank { email }
        )
        return response
    }

    suspend fun register(request: RegisterRequest): LoginResponse {
        val response = client.post("api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<LoginResponse>()

        check(response.token.isNotBlank())
        tokenStore.saveToken(response.token)
        tokenStore.saveUsername(
            response.user?.username?.takeIf { it.isNotBlank() }
                ?: request.username
        )
        return response
    }

    fun getUsername(): String? = tokenStore.getUsername()

    suspend fun getCurrentProfile(): UserProfileResponse = client.get("api/auth/me") {
        authorize()
    }.body()

    suspend fun updateProfile(username: String, birthDate: String, gender: String): UserProfileResponse =
        client.put("api/auth/me") {
            authorize()
            contentType(ContentType.Application.Json)
            setBody(UpdateProfileRequest(username, birthDate, gender))
        }.body<UserProfileResponse>().also { tokenStore.saveUsername(it.username) }

    fun hasValidToken(): Boolean {
        val token = tokenStore.getToken()?.takeIf { it.isNotBlank() } ?: return false
        val expirationSeconds = runCatching {
            val payload = token.split('.').getOrNull(1) ?: return@runCatching null
            val payloadBytes = Base64.decode(
                payload,
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
            Json.parseToJsonElement(String(payloadBytes, StandardCharsets.UTF_8))
                .jsonObject["exp"]
                ?.jsonPrimitive
                ?.longOrNull
        }.getOrNull()

        val isValid = expirationSeconds != null &&
            expirationSeconds * 1_000L > System.currentTimeMillis() + TOKEN_EXPIRY_SAFETY_MARGIN_MS
        if (!isValid) tokenStore.clearToken()
        return isValid
    }

    fun logout() {
        tokenStore.clearToken()
    }

    private fun HttpRequestBuilder.authorize() {
        tokenStore.getToken()?.takeIf { it.isNotBlank() }?.let { bearerAuth(it) }
    }

    private companion object {
        const val TOKEN_EXPIRY_SAFETY_MARGIN_MS = 30_000L
    }
}

@Serializable
private data class UpdateProfileRequest(
    val username: String,
    val birthDate: String,
    val gender: String
)
