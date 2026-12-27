package com.example.booking.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booking.data.model.BookingDto
import com.example.booking.data.model.JadwalDto
import com.example.booking.data.model.PaketDto
import com.example.booking.data.remote.ApiResult
import com.example.booking.data.repository.BookingRepository
import com.example.booking.data.repository.JadwalRepository
import com.example.booking.data.repository.PaketRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class BookingListUiState(
    val items: List<BookingDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

data class BookingDetailUiState(
    val booking: BookingDto? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

data class FormBookingUiState(
    val pakets: List<PaketDto> = emptyList(),
    val selectedPaket: PaketDto? = null,
    val selectedTanggal: String = LocalDate.now(ZoneId.of("Asia/Jakarta")).format(DateTimeFormatter.ISO_LOCAL_DATE),
    val slots: List<JadwalDto> = emptyList(),
    val selectedSlot: JadwalDto? = null,
    val catatan: String = "",
    val isLoadingPakets: Boolean = false,
    val isLoadingSlots: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val createdBooking: BookingDto? = null
)

class BookingViewModel(
    private val bookingRepository: BookingRepository,
    private val paketRepository: PaketRepository,
    private val jadwalRepository: JadwalRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(BookingListUiState())
    val listState: StateFlow<BookingListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(BookingDetailUiState())
    val detailState: StateFlow<BookingDetailUiState> = _detailState.asStateFlow()

    private val _formState = MutableStateFlow(FormBookingUiState())
    val formState: StateFlow<FormBookingUiState> = _formState.asStateFlow()

    private var searchJob: Job? = null

    fun loadBookings(
        search: String = _listState.value.searchQuery,
        status: String? = _listState.value.selectedStatus,
        isAdminSearchByName: Boolean = false
    ) {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (isAdminSearchByName && search.isNotBlank() && !search.uppercase().startsWith("BK")) {
                bookingRepository.getBookings(nama = search, status = status)
            } else {
                bookingRepository.getBookings(search = search, status = status)
            }
            when (result) {
                is ApiResult.Success -> _listState.update { it.copy(items = result.data, isLoading = false) }
                is ApiResult.Error -> _listState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onSearchChange(query: String, isAdmin: Boolean = false) {
        _listState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadBookings(search = query, isAdminSearchByName = isAdmin)
        }
    }

    fun onStatusFilterChange(status: String?, isAdmin: Boolean = false) {
        _listState.update { it.copy(selectedStatus = status) }
        loadBookings(status = status, isAdminSearchByName = isAdmin)
    }

    fun loadDetail(bookingId: Int) {
        viewModelScope.launch {
            _detailState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = bookingRepository.getBookingById(bookingId)) {
                is ApiResult.Success -> _detailState.update { it.copy(booking = result.data, isLoading = false) }
                is ApiResult.Error -> _detailState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun batalkanBooking(bookingId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _detailState.update { it.copy(isSubmitting = true) }
            when (val result = bookingRepository.batalkanBooking(bookingId)) {
                is ApiResult.Success -> {
                    _detailState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message ?: "Booking berhasil dibatalkan"
                        )
                    }
                    loadDetail(bookingId)
                    loadBookings()
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _detailState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
                }
            }
        }
    }

    fun updateStatusBooking(bookingId: Int, status: String) {
        viewModelScope.launch {
            _listState.update { it.copy(isSubmitting = true) }
            when (val result = bookingRepository.updateStatusBooking(bookingId, status)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message ?: "Status berhasil diperbarui"
                        )
                    }
                    loadBookings(isAdminSearchByName = true)
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
                }
            }
        }
    }

    fun deleteBooking(bookingId: Int) {
        viewModelScope.launch {
            _listState.update { it.copy(isSubmitting = true) }
            when (val result = bookingRepository.deleteBooking(bookingId)) {
                is ApiResult.Success -> {
                    _listState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = result.message ?: "Booking berhasil dihapus"
                        )
                    }
                    loadBookings(isAdminSearchByName = true)
                }
                is ApiResult.Error -> {
                    _listState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
                }
            }
        }
    }

    // ===== Form Booking Customer =====
    fun initForm(preselectedPaketId: Int) {
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta")).format(DateTimeFormatter.ISO_LOCAL_DATE)
        _formState.value = FormBookingUiState(selectedTanggal = today, isLoadingPakets = true)

        viewModelScope.launch {
            when (val result = paketRepository.getPakets()) {
                is ApiResult.Success -> {
                    val chosen = result.data.find { it.id == preselectedPaketId } ?: result.data.firstOrNull()
                    _formState.update {
                        it.copy(pakets = result.data, selectedPaket = chosen, isLoadingPakets = false)
                    }
                }
                is ApiResult.Error -> {
                    _formState.update { it.copy(isLoadingPakets = false, errorMessage = result.message) }
                }
            }
        }
        loadSlotsForDate(today)
    }

    fun onSelectPaket(paket: PaketDto) {
        _formState.update { it.copy(selectedPaket = paket, errorMessage = null) }
    }

    fun onSelectTanggal(tanggal: String) {
        _formState.update { it.copy(selectedTanggal = tanggal, selectedSlot = null, errorMessage = null) }
        loadSlotsForDate(tanggal)
    }

    fun loadSlotsForDate(tanggal: String) {
        viewModelScope.launch {
            _formState.update { it.copy(isLoadingSlots = true, errorMessage = null) }
            when (val result = jadwalRepository.getJadwals(tanggal = tanggal)) {
                is ApiResult.Success -> {
                    _formState.update { it.copy(slots = result.data, isLoadingSlots = false) }
                }
                is ApiResult.Error -> {
                    _formState.update { it.copy(isLoadingSlots = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onSelectSlot(slot: JadwalDto) {
        _formState.update { it.copy(selectedSlot = slot, errorMessage = null) }
    }

    fun onCatatanChange(value: String) {
        if (value.length <= 255) {
            _formState.update { it.copy(catatan = value) }
        }
    }

    fun submitBooking() {
        val f = _formState.value
        val paket = f.selectedPaket
        val slot = f.selectedSlot
        if (paket == null) {
            _formState.update { it.copy(errorMessage = "Pilih paket terlebih dahulu") }
            return
        }
        if (slot == null) {
            _formState.update { it.copy(errorMessage = "Pilih slot waktu terlebih dahulu") }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = bookingRepository.createBooking(paket.id, slot.id, f.catatan)) {
                is ApiResult.Success -> {
                    _formState.update { it.copy(isSubmitting = false, createdBooking = result.data) }
                    loadBookings()
                }
                is ApiResult.Error -> {
                    _formState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                    if (result.code == 409) {
                        // Refresh slot jika terjadi bentrok double booking (REQ-37)
                        loadSlotsForDate(f.selectedTanggal)
                    }
                }
            }
        }
    }

    fun clearCreatedBooking() {
        _formState.update { it.copy(createdBooking = null) }
    }

    fun clearListSnackbar() {
        _listState.update { it.copy(snackbarMessage = null) }
    }

    fun clearDetailSnackbar() {
        _detailState.update { it.copy(snackbarMessage = null) }
    }
}
