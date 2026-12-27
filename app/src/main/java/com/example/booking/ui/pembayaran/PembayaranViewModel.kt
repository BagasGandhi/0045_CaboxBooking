package com.example.booking.ui.pembayaran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booking.data.model.BookingDto
import com.example.booking.data.model.PembayaranDto
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.repository.BookingRepository
import com.example.booking.data.repository.PembayaranRepository
import com.example.booking.util.FileUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PembayaranListUiState(
    val items: List<PembayaranDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

data class UploadPembayaranUiState(
    val booking: BookingDto? = null,
    val selectedMetode: String = "QRIS",
    val selectedImage: FileUtils.ValidatedImage? = null,
    val isLoadingBooking: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val uploadSuccess: Boolean = false
)

class PembayaranViewModel(
    private val pembayaranRepository: PembayaranRepository,
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(PembayaranListUiState())
    val listState: StateFlow<PembayaranListUiState> = _listState.asStateFlow()

    private val _uploadState = MutableStateFlow(UploadPembayaranUiState())
    val uploadState: StateFlow<UploadPembayaranUiState> = _uploadState.asStateFlow()

    private var searchJob: Job? = null

    fun loadPembayarans(
        search: String = _listState.value.searchQuery,
        status: String? = _listState.value.selectedStatus
    ) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = pembayaranRepository.getPembayarans(search = search, status = status)) {
                is ApiResult.Success -> _listState.update { it.copy(items = result.data, isLoading = false) }
                is ApiResult.Error -> _listState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onSearchChange(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadPembayarans(search = query)
        }
    }

    fun onStatusFilterChange(status: String?) {
        _listState.update { it.copy(selectedStatus = status) }
        loadPembayarans(status = status)
    }

    fun initUpload(bookingId: Int) {
        _uploadState.value = UploadPembayaranUiState(isLoadingBooking = true)
        viewModelScope.launch {
            when (val result = bookingRepository.getBookingById(bookingId)) {
                is ApiResult.Success -> _uploadState.update {
                    it.copy(booking = result.data, isLoadingBooking = false)
                }
                is ApiResult.Error -> _uploadState.update {
                    it.copy(isLoadingBooking = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onSelectMetode(metode: String) {
        _uploadState.update { it.copy(selectedMetode = metode, errorMessage = null) }
    }

    fun onImageSelected(image: FileUtils.ValidatedImage?, error: String?) {
        _uploadState.update { it.copy(selectedImage = image, errorMessage = error) }
    }

    fun submitPembayaran(bookingId: Int) {
        val state = _uploadState.value
        val image = state.selectedImage
        if (image == null) {
            _uploadState.update { it.copy(errorMessage = "Pilih gambar bukti pembayaran terlebih dahulu (JPG/PNG, maks 2 MB)") }
            return
        }

        viewModelScope.launch {
            _uploadState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = pembayaranRepository.createPembayaran(bookingId, state.selectedMetode, image)) {
                is ApiResult.Success -> {
                    _uploadState.update { it.copy(isSubmitting = false, uploadSuccess = true) }
                    loadPembayarans()
                }
                is ApiResult.Error -> {
                    _uploadState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun verifikasi(pembayaranId: Int, status: String, catatanAdmin: String? = null, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _listState.update { it.copy(isSubmitting = true) }
            when (val result = pembayaranRepository.verifikasiPembayaran(pembayaranId, status, catatanAdmin)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message ?: "Pembayaran ditetapkan $status"
                        )
                    }
                    loadPembayarans()
                    onDone()
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
                }
            }
        }
    }

    fun deletePembayaran(pembayaranId: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _listState.update { it.copy(isSubmitting = true) }
            when (val result = pembayaranRepository.deletePembayaran(pembayaranId)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message ?: "Pembayaran berhasil dihapus"
                        )
                    }
                    loadPembayarans()
                    onDone()
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
                }
            }
        }
    }

    fun clearListSnackbar() {
        _listState.update { it.copy(snackbarMessage = null) }
    }
}
