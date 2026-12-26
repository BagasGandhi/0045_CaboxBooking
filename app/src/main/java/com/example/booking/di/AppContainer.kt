package com.example.booking.di

import android.content.Context
import com.example.booking.data.local.TokenStore
import com.example.booking.data.remote.ApiClient
import com.example.booking.data.remote.ApiService
import com.example.booking.data.repository.AuthRepository

/**
 * Container sederhana untuk menyediakan dependency aplikasi secara terpusat (tanpa library DI berat).
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val tokenStore: TokenStore = TokenStore(appContext)
    val apiClient: ApiClient = ApiClient(tokenStore)
    val apiService: ApiService = apiClient.apiService

    val authRepository: AuthRepository = AuthRepository(apiService, tokenStore)
}
