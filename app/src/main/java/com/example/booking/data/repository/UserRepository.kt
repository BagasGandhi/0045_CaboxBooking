package com.example.booking.data.repository

import com.example.booking.data.model.CreateUserRequest
import com.example.booking.data.model.UpdateUserRequest
import com.example.booking.data.model.UserDto
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.remote.ApiService
import com.example.booking.data.remote.safeApiCall

class UserRepository(private val api: ApiService) {

    suspend fun getUsers(search: String? = null): ApiResult<List<UserDto>> {
        return safeApiCall { api.getUsers(search = search?.trim()?.ifBlank { null }) }
    }

    suspend fun createUser(
        nama: String,
        email: String,
        password: String,
        role: String
    ): ApiResult<UserDto> {
        return safeApiCall {
            api.createUser(CreateUserRequest(nama.trim(), email.trim(), password, role))
        }
    }

    suspend fun updateUser(
        id: Int,
        nama: String,
        email: String,
        role: String
    ): ApiResult<UserDto> {
        return safeApiCall {
            api.updateUser(id, UpdateUserRequest(nama.trim(), email.trim(), role))
        }
    }

    suspend fun deleteUser(id: Int): ApiResult<Unit> {
        return safeApiCall { api.deleteUser(id) }
    }
}
