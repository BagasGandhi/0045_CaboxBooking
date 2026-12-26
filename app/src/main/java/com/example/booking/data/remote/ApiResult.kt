package com.example.booking.data.remote

import com.example.booking.data.model.ApiResponse
import com.example.booking.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

private val gson = Gson()

/**
 * Menangani respons Retrofit, parsing kolom "message", serta kegagalan jaringan/timeout/5xx
 * tanpa menyebabkan force close (NFR-8, NFR-17).
 */
suspend fun <T> safeApiCall(block: suspend () -> Response<ApiResponse<T>>): ApiResult<T> {
    return try {
        val response = block()
        if (response.isSuccessful) {
            val body = response.body()
            val data = body?.data
            if (data != null) {
                ApiResult.Success(data, body.message)
            } else {
                @Suppress("UNCHECKED_CAST")
                ApiResult.Success(Unit as T, body?.message)
            }
        } else {
            val rawError = response.errorBody()?.string()
            val parsedMessage = try {
                gson.fromJson(rawError, ErrorResponse::class.java)?.message
            } catch (_: Exception) {
                null
            }
            val fallback = when (response.code()) {
                401 -> "Sesi berakhir, silakan login ulang"
                403 -> "Anda tidak memiliki akses ke fitur ini"
                404 -> "Data tidak ditemukan"
                409 -> "Data bertentangan dengan kondisi saat ini"
                in 500..599 -> "Server sedang bermasalah, coba lagi nanti"
                else -> "Permintaan gagal (${response.code()})"
            }
            ApiResult.Error(parsedMessage ?: fallback, response.code())
        }
    } catch (_: SocketTimeoutException) {
        ApiResult.Error("Koneksi habis waktu. Periksa jaringan lalu coba lagi")
    } catch (_: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internet kamu")
    } catch (_: Exception) {
        ApiResult.Error("Terjadi kesalahan yang tidak terduga")
    }
}
