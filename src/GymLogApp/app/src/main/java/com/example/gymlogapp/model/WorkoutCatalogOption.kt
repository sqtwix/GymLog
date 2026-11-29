package com.example.gymlogapp.model

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutTypeOption(
    val id: Long,
    val type: String
)

@Serializable
data class WorkoutLocationOption(
    val id: Long,
    val location: String
)
