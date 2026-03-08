package com.example.presensiapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presensiapp.data.PresensiRepository
import com.example.presensiapp.data.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PresensiUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val tanggal: String = "",
    val jam: String = ""
)

class PresensiViewModel(
    private val repository: PresensiRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PresensiUiState())
    val uiState: StateFlow<PresensiUiState> = _uiState.asStateFlow()

    init {
        startClock()
    }

    fun simpanPresensi(jenis_presensi: String = "masuk") {
        viewModelScope.launch {
            val userId: Long? = sessionManager.getUserId()
            val tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Date())
            val waktuPresensi = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(Date())
            _uiState.value = PresensiUiState(isLoading = true)

            val result = when (jenis_presensi.lowercase()) {
                "masuk" -> {
                    repository.simpanPresensi(
                        userId = userId!!,
                        tanggal = tanggal,
                        jamMasuk = waktuPresensi
                    )
                }
                "pulang" -> {
                    repository.simpanPresensi(
                        userId = userId!!,
                        tanggal = tanggal,
                        jamPulang = waktuPresensi
                    )
                }
                else -> Result.failure(Exception("Jenis presensi tidak valid"))
            }

            if (result.isSuccess) {
                val jenisText = jenis_presensi.replaceFirstChar { it.uppercase() }
                _uiState.value = PresensiUiState(
                    message = "Presensi $jenisText berhasil disimpan"
                )
            } else {
                _uiState.value = PresensiUiState(
                    message = result.exceptionOrNull()?.message
                        ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun simpanPresensiPulang() {
        viewModelScope.launch {
            val userId: Long? = sessionManager.getUserId()
            val tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Date())
            val jamPulang = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(Date())
            _uiState.value = PresensiUiState(isLoading = true)
            val result = repository.simpanPresensi(
                userId = userId!!,
                tanggal = tanggal,
                jamPulang = jamPulang
            )
            if (result.isSuccess) {
                _uiState.value = PresensiUiState(
                    message = "Presensi Pulang berhasil disimpan"
                )
            } else {
                _uiState.value = PresensiUiState(
                    message = result.exceptionOrNull()?.message
                        ?: "Terjadi kesalahan"
                )
            }
        }
    }

    private fun startClock() {
        viewModelScope.launch {
            while (true) {
                val currentTime = Calendar.getInstance()
                val jamFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                val tanggalFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
                _uiState.value = _uiState.value.copy(
                    jam = jamFormat.format(currentTime.time),
                    tanggal = tanggalFormat.format(currentTime.time)
                        .uppercase()
                )
                delay(1000)
            }
        }
    }

    fun clearMessage() {
        _uiState.value = PresensiUiState()
    }
}