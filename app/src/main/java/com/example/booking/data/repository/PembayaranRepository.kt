package com.example.booking.data.repository

import android.content.Context
import com.example.booking.data.model.PembayaranDto
import com.example.booking.data.model.VerifikasiPembayaranRequest
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.remote.ApiService
import com.example.booking.data.remote.safeApiCall
import com.example.booking.util.FileUtils
import com.example.booking.util.FileUtils.toMultipartPart
import com.example.booking.util.FileUtils.toPlainPart

class PembayaranRepository(
    private val api: ApiService,
    private val context: Context
) {

    suspend fun getPembayarans(
        search: String? = null,
        metode: String? = null,
        status: String? = null
    ): ApiResult<List<PembayaranDto>> {
        return safeApiCall {
            api.getPembayarans(
                search = search?.trim()?.ifBlank { null },
                metode = metode?.trim()?.ifBlank { null },
                status = status?.trim()?.ifBlank { null }
            )
        }
    }

    suspend fun getPembayaranById(id: Int): ApiResult<PembayaranDto> {
        return safeApiCall { api.getPembayaranById(id) }
    }

    suspend fun createPembayaran(
        bookingId: Int,
        metode: String,
        bukti: FileUtils.ValidatedImage
    ): ApiResult<PembayaranDto> {
        val result = safeApiCall {
            api.createPembayaran(
                bookingId = bookingId.toString().toPlainPart(),
                metode = metode.toPlainPart(),
                buktiBayar = bukti.toMultipartPart("bukti_bayar")
            )
        }
        // REQ-55: Simpan salinan bukti ke direktori internal aplikasi Customer
        if (result is ApiResult.Success) {
            FileUtils.saveBuktiCopyLocally(context, bukti.file, result.data.buktiBayar)
        }
        return result
    }

    suspend fun verifikasiPembayaran(
        id: Int,
        status: String,
        catatanAdmin: String? = null
    ): ApiResult<PembayaranDto> {
        return safeApiCall {
            api.verifikasiPembayaran(
                id = id,
                body = VerifikasiPembayaranRequest(
                    status = status,
                    catatanAdmin = catatanAdmin?.trim()?.ifBlank { null }
                )
            )
        }
    }

    suspend fun deletePembayaran(id: Int): ApiResult<Unit> {
        return safeApiCall { api.deletePembayaran(id) }
    }
}
