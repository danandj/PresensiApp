package com.example.presensiapp.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val user_id: Long,
    val username: String,
    val nama_lengkap: String
)