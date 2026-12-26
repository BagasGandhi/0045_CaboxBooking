package com.example.booking.data.model

import com.google.gson.annotations.SerializedName

/**
 * Pembungkus respons standar dari backend Cabox Booking API.
 */
data class ApiResponse<T>(
    val message: String? = null,
    val data: T? = null
)

data class ErrorResponse(
    val message: String? = null
)

data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AuthData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: UserDto
)

data class TokenPair(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("konfirmasi_password") val konfirmasiPassword: String
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class UpdateProfileRequest(
    val nama: String
)

data class CreateUserRequest(
    val nama: String,
    val email: String,
    val password: String,
    val role: String
)

data class UpdateUserRequest(
    val nama: String,
    val email: String,
    val role: String
)

data class PaketDto(
    val id: Int,
    val nama: String,
    @SerializedName("durasi_menit") val durasiMenit: Int,
    val harga: Int,
    val deskripsi: String? = null,
    val foto: String? = null
)

data class JadwalDto(
    val id: Int,
    val tanggal: String,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    val lokasi: String,
    val status: String
)

data class JadwalRequest(
    val tanggal: String,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    val lokasi: String
)

data class BookingDto(
    val id: Int,
    @SerializedName("kode_booking") val kodeBooking: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("paket_id") val paketId: Int,
    @SerializedName("jadwal_id") val jadwalId: Int,
    val status: String,
    val catatan: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("total_harga") val totalHarga: Int? = null,
    @SerializedName("User") val user: UserDto? = null,
    @SerializedName("Paket") val paket: PaketDto? = null,
    @SerializedName("Jadwal") val jadwal: JadwalDto? = null,
    @SerializedName("Pembayarans") val pembayarans: List<PembayaranDto>? = null
)

data class CreateBookingRequest(
    @SerializedName("paket_id") val paketId: Int,
    @SerializedName("jadwal_id") val jadwalId: Int,
    val catatan: String? = null
)

data class UpdateBookingStatusRequest(
    val status: String
)

data class PembayaranDto(
    val id: Int,
    @SerializedName("booking_id") val bookingId: Int,
    val metode: String,
    val jumlah: Int,
    val status: String,
    @SerializedName("bukti_bayar") val buktiBayar: String,
    @SerializedName("catatan_admin") val catatanAdmin: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("Booking") val booking: BookingDto? = null
)

data class VerifikasiPembayaranRequest(
    val status: String,
    @SerializedName("catatan_admin") val catatanAdmin: String? = null
)
