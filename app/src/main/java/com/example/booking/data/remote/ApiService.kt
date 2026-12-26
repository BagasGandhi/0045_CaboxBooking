package com.example.booking.data.remote

import com.example.booking.data.model.ApiResponse
import com.example.booking.data.model.AuthData
import com.example.booking.data.model.BookingDto
import com.example.booking.data.model.CreateBookingRequest
import com.example.booking.data.model.CreateUserRequest
import com.example.booking.data.model.JadwalDto
import com.example.booking.data.model.JadwalRequest
import com.example.booking.data.model.LoginRequest
import com.example.booking.data.model.PaketDto
import com.example.booking.data.model.PembayaranDto
import com.example.booking.data.model.RefreshRequest
import com.example.booking.data.model.RegisterRequest
import com.example.booking.data.model.TokenPair
import com.example.booking.data.model.UpdateBookingStatusRequest
import com.example.booking.data.model.UpdateProfileRequest
import com.example.booking.data.model.UpdateUserRequest
import com.example.booking.data.model.UserDto
import com.example.booking.data.model.VerifikasiPembayaranRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ===== Auth =====
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<ApiResponse<TokenPair>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // ===== Profile =====
    @GET("api/profile")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    @PUT("api/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    // ===== Users (Admin) =====
    @GET("api/users")
    suspend fun getUsers(@Query("search") search: String? = null): Response<ApiResponse<List<UserDto>>>

    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Int): Response<ApiResponse<UserDto>>

    @POST("api/users")
    suspend fun createUser(@Body body: CreateUserRequest): Response<ApiResponse<UserDto>>

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body body: UpdateUserRequest
    ): Response<ApiResponse<UserDto>>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // ===== Pakets =====
    @GET("api/pakets")
    suspend fun getPakets(@Query("search") search: String? = null): Response<ApiResponse<List<PaketDto>>>

    @GET("api/pakets/{id}")
    suspend fun getPaketById(@Path("id") id: Int): Response<ApiResponse<PaketDto>>

    @Multipart
    @POST("api/pakets")
    suspend fun createPaket(
        @Part("nama") nama: RequestBody,
        @Part("durasi_menit") durasiMenit: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody?,
        @Part foto: MultipartBody.Part?
    ): Response<ApiResponse<PaketDto>>

    @Multipart
    @PUT("api/pakets/{id}")
    suspend fun updatePaket(
        @Path("id") id: Int,
        @Part("nama") nama: RequestBody,
        @Part("durasi_menit") durasiMenit: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody?,
        @Part foto: MultipartBody.Part?
    ): Response<ApiResponse<PaketDto>>

    @DELETE("api/pakets/{id}")
    suspend fun deletePaket(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // ===== Jadwals =====
    @GET("api/jadwals")
    suspend fun getJadwals(
        @Query("tanggal") tanggal: String? = null,
        @Query("lokasi") lokasi: String? = null
    ): Response<ApiResponse<List<JadwalDto>>>

    @POST("api/jadwals")
    suspend fun createJadwal(@Body body: JadwalRequest): Response<ApiResponse<JadwalDto>>

    @PUT("api/jadwals/{id}")
    suspend fun updateJadwal(
        @Path("id") id: Int,
        @Body body: JadwalRequest
    ): Response<ApiResponse<JadwalDto>>

    @DELETE("api/jadwals/{id}")
    suspend fun deleteJadwal(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // ===== Bookings =====
    @GET("api/bookings")
    suspend fun getBookings(
        @Query("search") search: String? = null,
        @Query("tanggal") tanggal: String? = null,
        @Query("status") status: String? = null,
        @Query("nama") nama: String? = null
    ): Response<ApiResponse<List<BookingDto>>>

    @GET("api/bookings/{id}")
    suspend fun getBookingById(@Path("id") id: Int): Response<ApiResponse<BookingDto>>

    @POST("api/bookings")
    suspend fun createBooking(@Body body: CreateBookingRequest): Response<ApiResponse<BookingDto>>

    @PUT("api/bookings/{id}/batal")
    suspend fun batalkanBooking(@Path("id") id: Int): Response<ApiResponse<BookingDto>>

    @PUT("api/bookings/{id}")
    suspend fun updateStatusBooking(
        @Path("id") id: Int,
        @Body body: UpdateBookingStatusRequest
    ): Response<ApiResponse<BookingDto>>

    @DELETE("api/bookings/{id}")
    suspend fun deleteBooking(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // ===== Pembayarans =====
    @GET("api/pembayarans")
    suspend fun getPembayarans(
        @Query("search") search: String? = null,
        @Query("metode") metode: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<PembayaranDto>>>

    @GET("api/pembayarans/{id}")
    suspend fun getPembayaranById(@Path("id") id: Int): Response<ApiResponse<PembayaranDto>>

    @Multipart
    @POST("api/pembayarans")
    suspend fun createPembayaran(
        @Part("booking_id") bookingId: RequestBody,
        @Part("metode") metode: RequestBody,
        @Part buktiBayar: MultipartBody.Part
    ): Response<ApiResponse<PembayaranDto>>

    @PUT("api/pembayarans/{id}")
    suspend fun verifikasiPembayaran(
        @Path("id") id: Int,
        @Body body: VerifikasiPembayaranRequest
    ): Response<ApiResponse<PembayaranDto>>

    @DELETE("api/pembayarans/{id}")
    suspend fun deletePembayaran(@Path("id") id: Int): Response<ApiResponse<Unit>>
}
