package com.example.booking.di

import android.content.Context
import com.example.booking.data.local.TokenStore
import com.example.booking.data.remote.ApiClient
import com.example.booking.data.remote.ApiService
import com.example.booking.data.repository.AuthRepository
import com.example.booking.data.repository.BookingRepository
import com.example.booking.data.repository.JadwalRepository
import com.example.booking.data.repository.PaketRepository
import com.example.booking.data.repository.PembayaranRepository
import com.example.booking.data.repository.UserRepository

/**
 * Container sederhana untuk menyediakan dependency aplikasi secara terpusat (tanpa library DI berat).
 */
class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext

    val tokenStore: TokenStore = TokenStore(appContext)
    val apiClient: ApiClient = ApiClient(tokenStore)
    val apiService: ApiService = apiClient.apiService

    val authRepository: AuthRepository = AuthRepository(apiService, tokenStore)
    val userRepository: UserRepository = UserRepository(apiService)
    val paketRepository: PaketRepository = PaketRepository(apiService)
    val jadwalRepository: JadwalRepository = JadwalRepository(apiService)
    val bookingRepository: BookingRepository = BookingRepository(apiService)
    val pembayaranRepository: PembayaranRepository = PembayaranRepository(apiService, appContext)
}
