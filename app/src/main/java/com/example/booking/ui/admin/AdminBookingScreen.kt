package com.example.booking.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.data.model.BookingDto
import com.example.booking.ui.booking.BookingCard
import com.example.booking.ui.booking.BookingViewModel
import com.example.booking.ui.components.CaboxOutlinedButton
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.CaboxSearchBar
import com.example.booking.ui.components.ConfirmDialog
import com.example.booking.ui.components.EmptyStateView
import com.example.booking.ui.components.ErrorStateView
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.components.StatusBadge
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.StatusRedFg
import com.example.booking.ui.theme.White
import com.example.booking.util.formatJam
import com.example.booking.util.formatRupiah
import com.example.booking.util.formatTanggalIndo

private val ADMIN_BOOKING_FILTERS = listOf(
    null to "Semua",
    "Menunggu Pembayaran" to "Menunggu Bayar",
    "Terkonfirmasi" to "Terkonfirmasi",
    "Selesai" to "Selesai",
    "Dibatalkan" to "Dibatalkan"
)

@Composable
fun AdminBookingScreen(
    adminName: String,
    viewModel: BookingViewModel,
    onOpenUsers: () -> Unit,
    bottomBarPadding: Dp = 88.dp
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedBooking by remember { mutableStateOf<BookingDto?>(null) }
    var confirmAction by remember { mutableStateOf<Pair<BookingDto, String>?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadBookings(isAdminSearchByName = true)
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearListSnackbar()
        }
    }

    confirmAction?.let { (booking, action) ->
        val (title, msg, confirmLabel) = when (action) {
            "Selesai" -> Triple("Tandai Selesai?", "Booking ${booking.kodeBooking} akan ditandai Selesai.", "Ya, Selesai")
            "Dibatalkan" -> Triple("Batalkan booking?", "Slot ${booking.kodeBooking} akan kembali Tersedia.", "Ya, Batalkan")
            else -> Triple("Hapus booking?", "Booking ${booking.kodeBooking} akan dihapus permanen.", "Hapus")
        }
        ConfirmDialog(
            title = title,
            message = msg,
            confirmText = confirmLabel,
            isDestructive = action != "Selesai",
            onConfirm = {
                when (action) {
                    "Hapus" -> viewModel.deleteBooking(booking.id)
                    else -> viewModel.updateStatusBooking(booking.id, action)
                }
                confirmAction = null
                selectedBooking = null
            },
            onDismiss = { confirmAction = null }
        )
    }

    selectedBooking?.let { b ->
        AlertDialog(
            onDismissRequest = { selectedBooking = null },
            containerColor = White,
            shape = RoundedCornerShape(24.dp),
            title = { Text(b.kodeBooking, style = MaterialTheme.typography.titleLarge, color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(status = b.status)
                    Text("Pelanggan: ${b.user?.nama ?: "-"} (${b.user?.email ?: "-"})", color = Ink)
                    Text("Paket: ${b.paket?.nama ?: "-"} • ${formatRupiah(b.paket?.harga ?: 0)}", color = Ink)
                    Text(
                        "Jadwal: ${formatTanggalIndo(b.jadwal?.tanggal)} • ${formatJam(b.jadwal?.jamMulai)}–${formatJam(b.jadwal?.jamSelesai)}",
                        color = InkSoft
                    )
                    Text("Lokasi: ${b.jadwal?.lokasi ?: "-"}", color = InkSoft)
                    if (!b.catatan.isNullOrBlank()) {
                        Text("Catatan: ${b.catatan}", color = InkSoft)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (b.status == "Terkonfirmasi") {
                        CaboxPrimaryButton(
                            text = "Tandai Selesai",
                            onClick = { confirmAction = b to "Selesai" },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (b.status == "Menunggu Pembayaran" || b.status == "Terkonfirmasi") {
                        CaboxOutlinedButton(
                            text = "Batalkan Booking",
                            onClick = { confirmAction = b to "Dibatalkan" },
                            contentColor = StatusRedFg,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (b.status == "Dibatalkan") {
                        CaboxOutlinedButton(
                            text = "Hapus Booking",
                            onClick = { confirmAction = b to "Hapus" },
                            contentColor = StatusRedFg,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedBooking = null }) {
                    Text("Tutup", color = InkSoft)
                }
            }
        )
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.padding(bottom = bottomBarPadding)) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kelola Booking", style = MaterialTheme.typography.headlineLarge, color = Ink)
                    Text("Halo Admin ${adminName.substringBefore(" ")}, pantau semua pesanan.", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                }
                Surface(
                    color = BlushSoft,
                    shape = CircleShape,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenUsers)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.Group, contentDescription = null, tint = Coral)
                        Text("User", color = Coral, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            CaboxSearchBar(
                query = state.searchQuery,
                onQueryChange = { viewModel.onSearchChange(it, isAdmin = true) },
                placeholder = "Cari kode booking atau nama pelanggan...",
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ADMIN_BOOKING_FILTERS.forEach { (value, label) ->
                    val selected = state.selectedStatus == value
                    Surface(
                        color = if (selected) Ink else White,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (selected) Ink else Line),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { viewModel.onStatusFilterChange(value, isAdmin = true) }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) White else InkSoft,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            when {
                state.isLoading && state.items.isEmpty() -> LoadingView()
                state.errorMessage != null && state.items.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadBookings(isAdminSearchByName = true) }
                )
                state.items.isEmpty() -> EmptyStateView(
                    title = "Belum ada booking",
                    subtitle = "Pesanan pelanggan akan tampil di sini.",
                    icon = Icons.Outlined.ConfirmationNumber
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomBarPadding + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.items, key = { it.id }) { booking ->
                            BookingCard(
                                booking = booking,
                                showCustomerName = true,
                                onClick = { selectedBooking = booking }
                            )
                        }
                    }
                }
            }
        }
    }
}
