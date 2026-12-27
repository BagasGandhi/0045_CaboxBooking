package com.example.booking.data.repository

import com.example.booking.data.model.PaketDto
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.remote.ApiService
import com.example.booking.data.remote.safeApiCall
import com.example.booking.util.FileUtils
import com.example.booking.util.FileUtils.toMultipartPart
import com.example.booking.util.FileUtils.toPlainPart

class PaketRepository(private val api: ApiService) {

    suspend fun getPakets(search: String? = null): ApiResult<List<PaketDto>> {
        val q = search?.trim()?.ifBlank { null }
        return safeApiCall { api.getPakets(search = q) }
    }

    suspend fun getPaketById(id: Int): ApiResult<PaketDto> {
        return safeApiCall { api.getPaketById(id) }
    }

    suspend fun createPaket(
        nama: String,
        durasiMenit: Int,
        harga: Int,
        deskripsi: String,
        foto: FileUtils.ValidatedImage?
    ): ApiResult<PaketDto> {
        return safeApiCall {
            api.createPaket(
                nama = nama.trim().toPlainPart(),
                durasiMenit = durasiMenit.toString().toPlainPart(),
                harga = harga.toString().toPlainPart(),
                deskripsi = deskripsi.trim().ifBlank { null }?.toPlainPart(),
                foto = foto?.toMultipartPart("foto")
            )
        }
    }

    suspend fun updatePaket(
        id: Int,
        nama: String,
        durasiMenit: Int,
        harga: Int,
        deskripsi: String,
        foto: FileUtils.ValidatedImage?
    ): ApiResult<PaketDto> {
        return safeApiCall {
            api.updatePaket(
                id = id,
                nama = nama.trim().toPlainPart(),
                durasiMenit = durasiMenit.toString().toPlainPart(),
                harga = harga.toString().toPlainPart(),
                deskripsi = deskripsi.trim().ifBlank { null }?.toPlainPart(),
                foto = foto?.toMultipartPart("foto")
            )
        }
    }

    suspend fun deletePaket(id: Int): ApiResult<Unit> {
        return safeApiCall { api.deletePaket(id) }
    }
}
