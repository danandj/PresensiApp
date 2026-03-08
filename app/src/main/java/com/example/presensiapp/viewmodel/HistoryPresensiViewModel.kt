package com.example.presensiapp.ui.viewmodel

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.presensiapp.data.PresensiRepository
import com.example.presensiapp.data.SessionManager
import com.example.presensiapp.model.Presensi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale


// State untuk membungkus data riwayat
data class HistoryUiState(
    val isLoading: Boolean = true,
    val records: List<Presensi> = emptyList(),
    val errorMessage: String? = null
)

class HistoryPresensiViewModel(
    private val repository: PresensiRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistoryPresensi()
    }

    fun refresh() {
        loadHistoryPresensi()
    }

    fun loadHistoryPresensi() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                // 1. Ambil User ID dari Session
                val userId = sessionManager.getUserId()

                if (userId == null) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali.") }
                    return@launch
                }

                // 2. Ambil data mentah dari Repository
                val presensiList = repository.getListPresensi(userId)

                // 3. Update State
                _uiState.update {
                    it.copy(isLoading = false, records = presensiList)
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Gagal memuat data: ${e.message}")
                }
            }
        }
    }
}