package com.example.booking.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booking.data.local.UserSession
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class SessionUiState {
    data object Checking : SessionUiState()
    data object LoggedOut : SessionUiState()
    data class LoggedIn(val session: UserSession) : SessionUiState()
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val konfirmasiError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val registerSuccessMessage: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    val sessionState: StateFlow<SessionUiState> = repository.sessionFlow
        .map { session ->
            if (session.isLoggedIn) SessionUiState.LoggedIn(session)
            else SessionUiState.LoggedOut
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SessionUiState.Checking
        )

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    fun onLoginEmailChange(value: String) {
        _loginState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _loginState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun login() {
        val current = _loginState.value
        val emailErr = when {
            current.email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(current.email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        val passErr = if (current.password.isBlank()) "Kata sandi wajib diisi" else null

        if (emailErr != null || passErr != null) {
            _loginState.update { it.copy(emailError = emailErr, passwordError = passErr) }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.login(current.email, current.password)) {
                is ApiResult.Success -> {
                    _loginState.value = LoginUiState()
                }
                is ApiResult.Error -> {
                    _loginState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun onRegisterNamaChange(value: String) {
        _registerState.update { it.copy(nama = value, namaError = null, errorMessage = null) }
    }

    fun onRegisterEmailChange(value: String) {
        _registerState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onRegisterPasswordChange(value: String) {
        _registerState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun onRegisterKonfirmasiChange(value: String) {
        _registerState.update {
            it.copy(konfirmasiPassword = value, konfirmasiError = null, errorMessage = null)
        }
    }

    fun register() {
        val s = _registerState.value
        val namaErr = if (s.nama.isBlank()) "Nama lengkap wajib diisi" else null
        val emailErr = when {
            s.email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        val passErr = when {
            s.password.isBlank() -> "Kata sandi wajib diisi"
            s.password.length < 6 -> "Kata sandi minimal 6 karakter"
            else -> null
        }
        val konfErr = when {
            s.konfirmasiPassword.isBlank() -> "Konfirmasi kata sandi wajib diisi"
            s.konfirmasiPassword != s.password -> "Konfirmasi kata sandi tidak sama"
            else -> null
        }

        if (namaErr != null || emailErr != null || passErr != null || konfErr != null) {
            _registerState.update {
                it.copy(
                    namaError = namaErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    konfirmasiError = konfErr
                )
            }
            return
        }

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.register(s.nama, s.email, s.password, s.konfirmasiPassword)) {
                is ApiResult.Success -> {
                    _registerState.value = RegisterUiState(
                        registerSuccessMessage = result.message ?: "Registrasi berhasil, silakan login"
                    )
                }
                is ApiResult.Error -> {
                    _registerState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearRegisterSuccess() {
        _registerState.update { it.copy(registerSuccessMessage = null) }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}
