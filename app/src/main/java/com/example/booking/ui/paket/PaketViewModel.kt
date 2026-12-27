package com.example.booking.ui.paket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booking.data.model.PaketDto
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.repository.PaketRepository
import com.example.booking.util.FileUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PaketListUiState(
    val items: List<PaketDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

data class PaketDetailUiState(
    val paket: PaketDto? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PaketViewModel(private val repository: PaketRepository) : ViewModel() {

    private val _listState = MutableStateFlow(PaketListUiState())
    val listState: StateFlow<PaketListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(PaketDetailUiState())
    val detailState: StateFlow<PaketDetailUiState> = _detailState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadPakets()
    }

    fun loadPakets(query: String = _listState.value.searchQuery) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getPakets(query)) {
                is ApiResult.Success -> {
                    _listState.update { it.copy(items = result.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onSearchChange(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadPakets(query)
        }
    }

    fun loadDetail(paketId: Int) {
        viewModelScope.launch {
            _detailState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getPaketById(paketId)) {
                is ApiResult.Success -> {
                    _detailState.update { it.copy(paket = result.data, isLoading = false) }
                }
                is ApiResult.Error -> {
                    _detailState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun createPaket(
        nama: String,
        durasiMenit: Int,
        harga: Int,
        deskripsi: String,
        foto: FileUtils.ValidatedImage?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _listState.update { it.copy(isSubmitting = true) }
            when (val result = repository.createPaket(nama, durasiMenit, harga, deskripsi, foto)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message ?: "Paket berhasil ditambahkan"
                        )
                    }
                    loadPakets()
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _listState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message)
                    }
                }
            }
        }
    }

    fun updatePaket(
        id: Int,
        nama: String,
        durasiMenit: Int,
        harga: Int,
        deskripsi: String,
        foto: FileUtils.ValidatedImage?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _listState.update { it.copy(isSubmitting = true) }
            when (val result = repository.updatePaket(id, nama, durasiMenit, harga, deskripsi, foto)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message ?: "Paket berhasil diperbarui"
                        )
                    }
                    loadPakets()
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _listState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message)
                    }
                }
            }
        }
    }

    fun deletePaket(id: Int) {
        viewModelScope.launch {
            _listState.update { it.copy(isSubmitting = true) }
            when (val result = repository.deletePaket(id)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message ?: "Paket berhasil dihapus"
                        )
                    }
                    loadPakets()
                }
                is ApiResult.Error -> {
                    _listState.update {
                        it.copy(isSubmitting = false, snackbarMessage = result.message)
                    }
                }
            }
        }
    }

    fun showMessage(msg: String) {
        _listState.update { it.copy(snackbarMessage = msg) }
    }

    fun clearSnackbar() {
        _listState.update { it.copy(snackbarMessage = null) }
    }
}
