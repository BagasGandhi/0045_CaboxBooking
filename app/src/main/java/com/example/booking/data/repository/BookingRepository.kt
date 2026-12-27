package com.example.booking.data.repository

import com.example.booking.data.model.BookingDto
import com.example.booking.data.model.CreateBookingRequest
import com.example.booking.data.model.UpdateBookingStatusRequest
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.remote.ApiService
import com.example.booking.data.remote.safeApiCall

class BookingRepository(private val api: ApiService) {

    suspend fun getBookings(
        search: String? = null,
        tanggal: String? = null,
        status: String? = null,
        nama: String? = null
    ): ApiResult<List<BookingDto>> {
        return safeApiCall {
            api.getBookings(
                search = search?.trim()?.ifBlank { null },
                tanggal = tanggal?.trim()?.ifBlank { null },
                status = status?.trim()?.ifBlank { null },
                nama = nama?.trim()?.ifBlank { null }
            )
        }
    }

    suspend fun getBookingById(id: Int): ApiResult<BookingDto> {
        return safeApiCall { api.getBookingById(id) }
    }

    suspend fun createBooking(paketId: Int, jadwalId: Int, catatan: String?): ApiResult<BookingDto> {
        return safeApiCall {
            api.createBooking(
                CreateBookingRequest(
                    paketId = paketId,
                    jadwalId = jadwalId,
                    catatan = catatan?.trim()?.ifBlank { null }
                )
            )
        }
    }

    suspend fun batalkanBooking(id: Int): ApiResult<BookingDto> {
        return safeApiCall { api.batalkanBooking(id) }
    }

    suspend fun updateStatusBooking(id: Int, status: String): ApiResult<BookingDto> {
        return safeApiCall { api.updateStatusBooking(id, UpdateBookingStatusRequest(status)) }
    }

    suspend fun deleteBooking(id: Int): ApiResult<Unit> {
        return safeApiCall { api.deleteBooking(id) }
    }
}
