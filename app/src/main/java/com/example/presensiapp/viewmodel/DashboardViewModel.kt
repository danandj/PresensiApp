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
import java.util.*

data class DashboardUiState(
    val namaLengkap: String = "",
    val tanggal: String = "",
    val jam: String = "",
    val sudahPresensi: Boolean = false,
    val jumlahPresensi: Int = 0,
    val isLoading: Boolean = false
)

class DashboardViewModel(
    private val repository: PresensiRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadUser()
        startClock()
    }

    private fun loadUser() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val user = sessionManager.getUser()

            if (user == null) {
                _uiState.value = _uiState.value.copy(
                    namaLengkap = "User",
                    isLoading = false
                )
                return@launch
            }

            val tanggalFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val today = tanggalFormat.format(Date())

            val sudahPresensi = repository.sudahPresensiHariIni(user.user_id, today)
            val jumlahPresensi = repository.hitungJumlahPresensi(user.user_id)

            _uiState.value = _uiState.value.copy(
                namaLengkap = user.nama_lengkap,
                sudahPresensi = sudahPresensi,
                jumlahPresensi = jumlahPresensi,
                isLoading = false
            )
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
}