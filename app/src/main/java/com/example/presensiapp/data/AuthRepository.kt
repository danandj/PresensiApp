package com.example.presensiapp.data

import android.util.Log
import com.example.presensiapp.model.User
import com.example.presensiapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.from

class AuthRepository {

    suspend fun login(username: String, password: String): Result<User> {
        return try {
            val result = SupabaseClient.client
                .from("user")
                .select {
                    filter {
                        eq("username", username)
                        eq("password", password)
                    }
                }
                .decodeList<User>()
            if (result.isNotEmpty()) {
                Result.success(result.first())
            } else {
                Result.failure(Exception("Username atau Password salah"))
            }

        } catch (e: Exception) {
            e.message?.let { Log.d("TAG", it) }
            Result.failure(e)
        }
    }
}