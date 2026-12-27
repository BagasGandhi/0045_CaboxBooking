package com.example.booking.ui.pembayaran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.booking.data.model.PembayaranDto
import com.example.booking.data.remote.buildImageUrl
import com.example.booking.ui.components.CaboxSearchBar
import com.example.booking.ui.components.EmptyStateView
import com.example.booking.ui.components.ErrorStateView
import com.example.booking.ui.components.InlineErrorBanner
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.components.StatusBadge
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.White
import com.example.booking.util.FileUtils
import com.example.booking.util.formatRupiah

private val PAYMENT_STATUS_FILTERS = listOf(
    null to "Semua",
    "Menunggu Verifikasi" to "Menunggu",
    "Lunas" to "Lunas",
    "Ditolak" to "Ditolak"
)

@Composable
fun RiwayatPembayaranScreen(
    viewModel: PembayaranViewModel,
    bottomBarPadding: Dp = 88.dp
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    var selectedItem by remember { mutableStateOf<PembayaranDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadPembayarans()
    }

    selectedItem?.let { item ->
        PembayaranDetailDialog(
            item = item,
            onDismiss = { selectedItem = null }
        )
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
                Text("Pembayaran", style = MaterialTheme.typography.headlineLarge, color = Ink)
                Text("Riwayat transaksi dan bukti bayar kamu.", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            }

            CaboxSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari kode booking...",
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PAYMENT_STATUS_FILTERS.forEach { (value, label) ->
                    val selected = state.selectedStatus == value
                    Surface(
                        color = if (selected) Ink else White,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (selected) Ink else Line),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { viewModel.onStatusFilterChange(value) }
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
                    onRetry = { viewModel.loadPembayarans() }
                )
                state.items.isEmpty() -> EmptyStateView(
                    title = "Belum ada pembayaran",
                    subtitle = "Unggah bukti transfer dari detail booking kamu.",
                    icon = Icons.Outlined.ReceiptLong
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
                        items(state.items, key = { it.id }) { p ->
                            PembayaranCard(item = p, onClick = { selectedItem = p })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PembayaranCard(
    item: PembayaranDto,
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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.booking?.kodeBooking ?: "Booking #${item.bookingId}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft,
                    fontWeight = FontWeight.SemiBold
                )
                StatusBadge(status = item.status)
            }

            if (showCustomerName && item.booking?.user != null) {
                Text(
                    text = item.booking.user.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.metode, style = MaterialTheme.typography.bodyMedium, color = Ink)
                Text(
                    text = formatRupiah(item.jumlah),
                    style = MaterialTheme.typography.titleMedium,
                    color = Coral,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            if (item.status == "Ditolak" && !item.catatanAdmin.isNullOrBlank()) {
                InlineErrorBanner(message = "Alasan: ${item.catatanAdmin}")
            }
        }
    }
}

@Composable
private fun PembayaranDetailDialog(
    item: PembayaranDto,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // REQ-56: Prioritaskan salinan lokal, fallback ke URL server jika tidak tersedia
    val localFile = remember(item.buktiBayar) { FileUtils.getLocalBuktiFile(context, item.buktiBayar) }
    val imageModel: Any? = localFile ?: buildImageUrl(item.buktiBayar)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(item.booking?.kodeBooking ?: "Detail Pembayaran", style = MaterialTheme.typography.titleLarge, color = Ink)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusBadge(status = item.status)
                Text("Metode: ${item.metode}", color = Ink)
                Text("Nominal: ${formatRupiah(item.jumlah)}", color = Coral, fontWeight = FontWeight.Bold)
                Text(
                    text = if (localFile != null) "Sumber bukti: Salinan lokal perangkat" else "Sumber bukti: Server",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlushSoft),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageModel != null) {
                        AsyncImage(
                            model = imageModel,
                            contentDescription = "Bukti bayar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("Gambar tidak tersedia", color = InkSoft)
                    }
                }
                if (item.status == "Ditolak" && !item.catatanAdmin.isNullOrBlank()) {
                    InlineErrorBanner(message = "Alasan penolakan: ${item.catatanAdmin}")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = Coral, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
