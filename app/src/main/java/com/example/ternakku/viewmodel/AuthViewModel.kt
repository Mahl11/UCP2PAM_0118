package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.remote.AuthInterceptor
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.util.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class LoginSuccess(val username: String) : AuthUiState
    data class RegisterSuccess(val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn.asStateFlow()

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _sessionNotice = MutableStateFlow<String?>(null)
    val sessionNotice: StateFlow<String?> = _sessionNotice.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoggedIn.value = authRepository.hasToken()
        }
        viewModelScope.launch {
            authRepository.usernameFlow.collect { name ->
                _username.value = name.orEmpty()
            }
        }
        viewModelScope.launch {
            AuthInterceptor.sessionExpired.collect {
                _isLoggedIn.value = false
                _uiState.value = AuthUiState.Idle
                _sessionNotice.value = "Sesi login berakhir atau tidak valid, silakan masuk kembali"
            }
        }
    }

    fun login(email: String, password: String) {
        val emailErr = ValidationUtils.validateEmail(email)
        if (emailErr != null) {
            _uiState.value = AuthUiState.Error(emailErr)
            return
        }
        if (password.isBlank()) {
            _uiState.value = AuthUiState.Error("Kata sandi wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            authRepository.login(email, password)
                .onSuccess { res ->
                    _isLoggedIn.value = true
                    _sessionNotice.value = null
                    _uiState.value = AuthUiState.LoginSuccess(res.user?.username.orEmpty())
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(err.message ?: "Gagal login")
                }
        }
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        val userErr = ValidationUtils.validateUsername(username)
        val emailErr = ValidationUtils.validateEmail(email)
        val passErr = ValidationUtils.validatePassword(password)
        val errMsg = when {
            userErr != null -> userErr
            emailErr != null -> emailErr
            passErr != null -> passErr
            password != confirmPassword -> "Konfirmasi kata sandi tidak cocok"
            else -> null
        }
        if (errMsg != null) {
            _uiState.value = AuthUiState.Error(errMsg)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            authRepository.register(username, email, password)
                .onSuccess { res ->
                    val successMsg = res.message ?: "Registrasi berhasil, silakan masuk dengan akun Anda"
                    _sessionNotice.value = successMsg
                    _uiState.value = AuthUiState.RegisterSuccess(successMsg)
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(err.message ?: "Gagal mendaftar")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _isLoggedIn.value = false
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    fun clearSessionNotice() {
        _sessionNotice.value = null
    }
}
