package com.example.booking.ui.booking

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.data.model.BookingDto
import com.example.booking.ui.components.CaboxSearchBar
import com.example.booking.ui.components.EmptyStateView
import com.example.booking.ui.components.ErrorStateView
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.components.StatusBadge
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.White
import com.example.booking.util.formatJam
import com.example.booking.util.formatRupiah
import com.example.booking.util.formatTanggalIndo

private val BOOKING_STATUS_FILTERS = listOf(
    null to "Semua",
    "Menunggu Pembayaran" to "Menunggu Bayar",
    "Terkonfirmasi" to "Terkonfirmasi",
    "Selesai" to "Selesai",
    "Dibatalkan" to "Dibatalkan"
)

@Composable
fun RiwayatBookingScreen(
    viewModel: BookingViewModel,
    onBookingClick: (Int) -> Unit,
    bottomBarPadding: Dp = 88.dp
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadBookings()
    }

    Scaffold(containerColor = Cream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 12.dp)
            ) {
                Text("Riwayat Booking", style = MaterialTheme.typography.headlineLarge, color = Ink)
                Text("Pantau status reservasi photobox kamu.", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            }

            CaboxSearchBar(
                query = state.searchQuery,
                onQueryChange = { viewModel.onSearchChange(it, isAdmin = false) },
                placeholder = "Cari kode booking (mis. BK2026...)",
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BOOKING_STATUS_FILTERS.forEach { (value, label) ->
                    val selected = state.selectedStatus == value
                    Surface(
                        color = if (selected) Ink else White,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (selected) Ink else Line),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { viewModel.onStatusFilterChange(value, isAdmin = false) }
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
                    onRetry = { viewModel.loadBookings() }
                )
                state.items.isEmpty() -> EmptyStateView(
                    title = "Belum ada booking",
                    subtitle = "Yuk pilih paket favoritmu dan pesan slot sekarang.",
                    icon = Icons.Outlined.ConfirmationNumber
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = bottomBarPadding + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.items, key = { it.id }) { booking ->
                            BookingCard(booking = booking, onClick = { onBookingClick(booking.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingCard(
    booking: BookingDto,
    onClick: () -> Unit,
    showCustomerName: Boolean = false
) {
    Surface(
        color = White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Line),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.kodeBooking,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft,
                    fontWeight = FontWeight.SemiBold
                )
                StatusBadge(status = booking.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = booking.paket?.nama ?: "Paket #${booking.paketId}",
                style = MaterialTheme.typography.titleLarge,
                color = Ink
            )

            if (showCustomerName && booking.user != null) {
                Text(
                    text = "Pemesan: ${booking.user.nama}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Coral,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = InkSoft, modifier = Modifier.size(15.dp))
                Text(
                    text = "${formatTanggalIndo(booking.jadwal?.tanggal)} • ${formatJam(booking.jadwal?.jamMulai)}–${formatJam(booking.jadwal?.jamSelesai)} WIB",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = InkSoft, modifier = Modifier.size(15.dp))
                    Text(
                        text = booking.jadwal?.lokasi ?: "-",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft
                    )
                }
                Text(
                    text = formatRupiah(booking.paket?.harga ?: 0),
                    style = MaterialTheme.typography.titleMedium,
                    color = Coral,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
