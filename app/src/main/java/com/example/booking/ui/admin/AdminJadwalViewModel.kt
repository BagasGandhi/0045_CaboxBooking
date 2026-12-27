package com.example.booking.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booking.data.model.JadwalDto
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.repository.JadwalRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminJadwalUiState(
    val items: List<JadwalDto> = emptyList(),
    val lokasiQuery: String = "",
    val tanggalFilter: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

class AdminJadwalViewModel(private val repository: JadwalRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminJadwalUiState())
    val uiState: StateFlow<AdminJadwalUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadJadwals()
    }

    fun loadJadwals(
        tanggal: String = _uiState.value.tanggalFilter,
        lokasi: String = _uiState.value.lokasiQuery
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getJadwals(tanggal = tanggal, lokasi = lokasi)) {
                is ApiResult.Success -> _uiState.update { it.copy(items = result.data, isLoading = false) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onLokasiQueryChange(value: String) {
        _uiState.update { it.copy(lokasiQuery = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadJadwals(lokasi = value)
        }
    }

    fun onTanggalFilterChange(value: String) {
        _uiState.update { it.copy(tanggalFilter = value) }
        loadJadwals(tanggal = value)
    }

    fun createJadwal(tanggal: String, jamMulai: String, jamSelesai: String, lokasi: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = repository.createJadwal(tanggal, jamMulai, jamSelesai, lokasi)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message ?: "Slot ditambahkan")
                    }
                    loadJadwals()
                    onDone()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
            }
        }
    }

    fun updateJadwal(id: Int, tanggal: String, jamMulai: String, jamSelesai: String, lokasi: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = repository.updateJadwal(id, tanggal, jamMulai, jamSelesai, lokasi)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message ?: "Slot diperbarui")
                    }
                    loadJadwals()
                    onDone()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
            }
        }
    }

    fun deleteJadwal(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = repository.deleteJadwal(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message ?: "Slot dihapus")
                    }
                    loadJadwals()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
