package com.example.booking.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booking.data.model.UserDto
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUsersUiState(
    val items: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

class AdminUsersViewModel(private val repository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUsersUiState())
    val uiState: StateFlow<AdminUsersUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadUsers()
    }

    fun loadUsers(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getUsers(query)) {
                is ApiResult.Success -> _uiState.update { it.copy(items = result.data, isLoading = false) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadUsers(query)
        }
    }

    fun createUser(nama: String, email: String, password: String, role: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = repository.createUser(nama, email, password, role)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message ?: "Pengguna ditambahkan")
                    }
                    loadUsers()
                    onDone()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
            }
        }
    }

    fun updateUser(id: Int, nama: String, email: String, role: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = repository.updateUser(id, nama, email, role)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message ?: "Pengguna diperbarui")
                    }
                    loadUsers()
                    onDone()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
            }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = repository.deleteUser(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message ?: "Pengguna dihapus")
                    }
                    loadUsers()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
