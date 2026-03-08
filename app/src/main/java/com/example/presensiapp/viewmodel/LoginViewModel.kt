package com.example.presensiapp.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.presensiapp.data.AuthRepository
import com.example.presensiapp.data.SessionManager
import com.example.presensiapp.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    init {
        preloadSession()
    }

    private fun preloadSession() {
        viewModelScope.launch {
            val user = sessionManager.getUser()
            if (user != null) {
                _currentUser.value = user
                _loginState.value = LoginState.Success
            }
        }
    }

    fun login(username: String, password: String) {
        _loginState.value = LoginState.Loading
        if (username.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Username dan Password wajib diisi")
            return
        }
        viewModelScope.launch {
            val result = repository.login(username, password)
            if (result.isSuccess) {
                val user = result.getOrNull()!!
                _currentUser.value = user
                sessionManager.saveUser(
                    user.user_id,
                    user.username,
                    user.nama_lengkap
                )
                _loginState.value = LoginState.Success
            } else {
                _loginState.value =
                    LoginState.Error(result.exceptionOrNull()?.message ?: "Login gagal")
            }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras
                ): T {
                    if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                        val repository = AuthRepository()
                        val sessionManager = SessionManager(context.applicationContext)
                        @Suppress("UNCHECKED_CAST")
                        return LoginViewModel(repository, sessionManager) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}