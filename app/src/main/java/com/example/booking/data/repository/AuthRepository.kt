package com.example.booking.data.repository

import com.example.booking.data.local.TokenStore
import com.example.booking.data.local.UserSession
import com.example.booking.data.model.AuthData
import com.example.booking.data.model.LoginRequest
import com.example.booking.data.model.RegisterRequest
import com.example.booking.data.model.UpdateProfileRequest
import com.example.booking.data.model.UserDto
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.remote.ApiService
import com.example.booking.data.remote.safeApiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    val sessionFlow: Flow<UserSession> = tokenStore.sessionFlow

    suspend fun login(email: String, password: String): ApiResult<AuthData> {
        val result = safeApiCall {
            api.login(LoginRequest(email.trim(), password))
        }
        if (result is ApiResult.Success) {
            tokenStore.saveSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        konfirmasiPassword: String
    ): ApiResult<UserDto> {
        return safeApiCall {
            api.register(
                RegisterRequest(
                    nama = nama.trim(),
                    email = email.trim(),
                    password = password,
                    konfirmasiPassword = konfirmasiPassword
                )
            )
        }
    }

    suspend fun logout() {
        // Batalkan Refresh Token di server (REQ-10); hapus sesi lokal apa pun hasilnya
        safeApiCall { api.logout() }
        tokenStore.clear()
    }

    suspend fun getProfile(): ApiResult<UserDto> {
        val result = safeApiCall { api.getProfile() }
        if (result is ApiResult.Success) {
            tokenStore.updateUserInfo(result.data)
        }
        return result
    }

    suspend fun updateProfile(nama: String): ApiResult<UserDto> {
        val result = safeApiCall { api.updateProfile(UpdateProfileRequest(nama.trim())) }
        if (result is ApiResult.Success) {
            tokenStore.updateUserInfo(result.data)
        }
        return result
    }
}
