package com.example.presensiapp.model

import kotlinx.serialization.Serializable

@Serializable
data class Presensi(
    val presensi_id: Long,
    val user_id: Long,
    val tanggal: String,      // format: 2026-03-01
    val jam_masuk: String? = null,   // format: 08:00:00
    val jam_pulang: String? = null
)

@Serializable
data class PresensiInsert(
    val user_id: Long,
    val tanggal: String,
    val jam_masuk: String? = null,
    val jam_pulang: String? = null
)
