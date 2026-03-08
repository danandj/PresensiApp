package com.example.presensiapp.data

import android.util.Log
import com.example.presensiapp.network.SupabaseClient
import com.example.presensiapp.model.Presensi
import com.example.presensiapp.model.PresensiInsert
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class PresensiRepository {

    /**
     * 1️⃣ Simpan presensi masuk / pulang
     */
    suspend fun simpanPresensi(
        userId: Long,
        tanggal: String,
        jamMasuk: String? = null,
        jamPulang: String? = null
    ): Result<Unit> {

        if (jamMasuk == null && jamPulang == null) {
            return Result.failure(Exception("Jam masuk dan jam pulang tidak boleh keduanya null"))
        }

        return try {
            val existing = SupabaseClient.client
                .from("presensi")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("tanggal", tanggal)
                    }
                }
                .decodeList<Presensi>()

            if (existing.isNotEmpty()) {
                // UPDATE Presensi
                if (jamMasuk != null) {
                    SupabaseClient.client
                        .from("presensi")
                        .update(mapOf("jam_masuk" to jamMasuk)) {
                            filter {
                                eq("user_id", userId)
                                eq("tanggal", tanggal)
                            }
                        }
                }
                if (jamPulang != null) {
                    SupabaseClient.client
                        .from("presensi")
                        .update(mapOf("jam_pulang" to jamPulang)) {
                            filter {
                                eq("user_id", userId)
                                eq("tanggal", tanggal)
                            }
                        }
                }
            } else {
                // INSERT Presensi
                val insertData = if (jamMasuk != null) {
                    PresensiInsert(
                        user_id = userId,
                        tanggal = tanggal,
                        jam_masuk = jamMasuk
                    )
                } else {
                    PresensiInsert(
                        user_id = userId,
                        tanggal = tanggal,
                        jam_pulang = jamPulang!!
                    )
                }

                SupabaseClient.client
                    .from("presensi")
                    .insert(insertData)
            }

            Result.success(Unit)

        } catch (e: Exception) {
            Log.e("error", e.message.toString())
            Result.failure(e)
        }
    }

    /**
     * 2️⃣ Hitung jumlah presensi
     */
    suspend fun hitungJumlahPresensi(userId: Long): Int {
        return try {
            SupabaseClient.client
                .from("presensi")
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<Presensi>()
                .size
        } catch (e: Exception) {
            0
        }
    }

    /**
     * 3️⃣ Cek sudah presensi hari ini
     */
    suspend fun sudahPresensiHariIni(
        userId: Long,
        tanggal: String
    ): Boolean {
        return try {
            SupabaseClient.client
                .from("presensi")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("tanggal", tanggal)
                    }
                }
                .decodeList<Presensi>()
                .isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 4️⃣ Ambil list presensi
     */
    suspend fun getListPresensi(userId: Long): List<Presensi> {
        return try {
            SupabaseClient.client
                .from("presensi")
                .select {
                    filter { eq("user_id", userId) }
                    order("tanggal", Order.DESCENDING)
                }
                .decodeList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}