package com.example.gymlogapp.model

import kotlinx.serialization.Serializable

@Serializable
data class TipResponse(
    val id: Long,
    val text: String
)
