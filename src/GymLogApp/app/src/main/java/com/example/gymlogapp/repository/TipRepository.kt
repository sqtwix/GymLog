package com.example.gymlogapp.repository

import com.example.gymlogapp.model.TipResponse
import com.example.gymlogapp.utils.TokenStore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class TipRepository(
    private val client: HttpClient,
    private val tokenStore: TokenStore
) {
    suspend fun getRandomTip(language: String): TipResponse = client.get("api/tips/random") {
        tokenStore.getToken()?.takeIf { it.isNotBlank() }?.let { bearerAuth(it) }
        parameter("lang", language)
    }.body()

    suspend fun getTips(language: String): List<TipResponse> = client.get("api/tips") {
        tokenStore.getToken()?.takeIf { it.isNotBlank() }?.let { bearerAuth(it) }
        parameter("lang", language)
    }.body()
}
