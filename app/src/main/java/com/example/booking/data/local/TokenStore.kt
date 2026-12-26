package com.example.booking.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.booking.data.model.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "cabox_session")

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val userId: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = ""
) {
    val isLoggedIn: Boolean get() = accessToken.isNotBlank() && refreshToken.isNotBlank()
    val isAdmin: Boolean get() = role.equals("Admin", ignoreCase = true)
}

/**
 * Penyimpanan privat sesi JWT dan profil singkat di DataStore (REQ-7, NFR-11).
 * Token tidak pernah dicatat ke Logcat.
 */
class TokenStore(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAMA = stringPreferencesKey("user_nama")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_ROLE = stringPreferencesKey("user_role")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[Keys.ACCESS_TOKEN].orEmpty(),
            refreshToken = prefs[Keys.REFRESH_TOKEN].orEmpty(),
            userId = prefs[Keys.USER_ID] ?: 0,
            nama = prefs[Keys.USER_NAMA].orEmpty(),
            email = prefs[Keys.USER_EMAIL].orEmpty(),
            role = prefs[Keys.USER_ROLE].orEmpty()
        )
    }

    suspend fun getSession(): UserSession = sessionFlow.first()

    suspend fun getAccessToken(): String = context.dataStore.data.first()[Keys.ACCESS_TOKEN].orEmpty()

    suspend fun getRefreshToken(): String = context.dataStore.data.first()[Keys.REFRESH_TOKEN].orEmpty()

    suspend fun saveSession(accessToken: String, refreshToken: String, user: UserDto) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.USER_NAMA] = user.nama
            prefs[Keys.USER_EMAIL] = user.email
            prefs[Keys.USER_ROLE] = user.role
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun updateUserInfo(user: UserDto) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAMA] = user.nama
            prefs[Keys.USER_EMAIL] = user.email
            prefs[Keys.USER_ROLE] = user.role
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
