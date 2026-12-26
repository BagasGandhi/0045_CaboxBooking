package com.example.booking.data.remote

import com.example.booking.BuildConfig
import com.example.booking.data.local.TokenStore
import com.example.booking.data.model.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Menyediakan instance Retrofit dengan penyisipan JWT otomatis (REQ-7)
 * dan pembaruan Access Token otomatis saat respons 401 (REQ-8, REQ-9).
 */
class ApiClient(private val tokenStore: TokenStore) {

    // Client terpisah tanpa Authenticator untuk memanggil /auth/refresh agar tidak rekursif
    private val refreshRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
        )
        .build()

    private val refreshApi: ApiService = refreshRetrofit.create(ApiService::class.java)

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicAuth = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")

        if (isPublicAuth) {
            return@Interceptor chain.proceed(original)
        }

        val token = runBlocking { tokenStore.getAccessToken() }
        val request = if (token.isNotBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        chain.proceed(request)
    }

    private val tokenAuthenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            val path = response.request.url.encodedPath
            // Jangan refresh untuk endpoint login/register/refresh atau jika sudah dicoba ulang sekali
            if (path.endsWith("/auth/login") ||
                path.endsWith("/auth/register") ||
                path.endsWith("/auth/refresh") ||
                responseCount(response) >= 2
            ) {
                return null
            }

            synchronized(this) {
                val currentToken = runBlocking { tokenStore.getAccessToken() }
                val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ").orEmpty()

                // Jika thread lain sudah memperbarui token, langsung pakai token baru
                if (currentToken.isNotBlank() && currentToken != requestToken) {
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                }

                val refreshToken = runBlocking { tokenStore.getRefreshToken() }
                if (refreshToken.isBlank()) {
                    runBlocking { tokenStore.clear() }
                    return null
                }

                return try {
                    val refreshResponse = runBlocking {
                        refreshApi.refresh(RefreshRequest(refreshToken))
                    }
                    val tokens = refreshResponse.body()?.data
                    if (refreshResponse.isSuccessful && tokens != null) {
                        runBlocking {
                            tokenStore.updateTokens(tokens.accessToken, tokens.refreshToken)
                        }
                        response.request.newBuilder()
                            .header("Authorization", "Bearer ${tokens.accessToken}")
                            .build()
                    } else {
                        // Refresh token tidak valid / kedaluwarsa -> hapus sesi lokal (REQ-9)
                        runBlocking { tokenStore.clear() }
                        null
                    }
                } catch (e: Exception) {
                    null
                }
            }
        }

        private fun responseCount(response: Response): Int {
            var count = 1
            var prior = response.priorResponse
            while (prior != null) {
                count++
                prior = prior.priorResponse
            }
            return count
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // NFR-11: Jangan pernah mencatat header Authorization atau body sensitif (token/password)
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .authenticator(tokenAuthenticator)
        .addInterceptor(loggingInterceptor)
        .build()

    val apiService: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}

fun buildImageUrl(relativePath: String?): String? {
    if (relativePath.isNullOrBlank()) return null
    if (relativePath.startsWith("http")) return relativePath
    val base = BuildConfig.BASE_URL.trimEnd('/')
    val clean = relativePath.trimStart('/')
    return "$base/$clean"
}
