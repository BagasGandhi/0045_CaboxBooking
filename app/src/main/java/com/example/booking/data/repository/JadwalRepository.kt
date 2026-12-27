package com.example.booking.data.repository

import com.example.booking.data.model.JadwalDto
import com.example.booking.data.model.JadwalRequest
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.remote.ApiService
import com.example.booking.data.remote.safeApiCall

class JadwalRepository(private val api: ApiService) {

    suspend fun getJadwals(tanggal: String? = null, lokasi: String? = null): ApiResult<List<JadwalDto>> {
        return safeApiCall {
            api.getJadwals(
                tanggal = tanggal?.trim()?.ifBlank { null },
                lokasi = lokasi?.trim()?.ifBlank { null }
            )
        }
    }

    suspend fun createJadwal(
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        lokasi: String
    ): ApiResult<JadwalDto> {
        return safeApiCall {
            api.createJadwal(
                JadwalRequest(tanggal.trim(), jamMulai.trim(), jamSelesai.trim(), lokasi.trim())
            )
        }
    }

    suspend fun updateJadwal(
        id: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        lokasi: String
    ): ApiResult<JadwalDto> {
        return safeApiCall {
            api.updateJadwal(
                id,
                JadwalRequest(tanggal.trim(), jamMulai.trim(), jamSelesai.trim(), lokasi.trim())
            )
        }
    }

    suspend fun deleteJadwal(id: Int): ApiResult<Unit> {
        return safeApiCall { api.deleteJadwal(id) }
    }
}
