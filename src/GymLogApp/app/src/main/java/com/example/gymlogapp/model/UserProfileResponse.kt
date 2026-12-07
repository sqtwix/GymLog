package com.example.gymlogapp.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileResponse(
    val id: Long,
    val username: String,
    val email: String,
    val birthDate: String? = null,
    val gender: String? = null
)
