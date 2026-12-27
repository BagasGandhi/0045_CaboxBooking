package com.example.booking.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.booking.data.model.PembayaranDto
import com.example.booking.data.remote.buildImageUrl
import com.example.booking.ui.components.CaboxOutlinedButton
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.CaboxSearchBar
import com.example.booking.ui.components.CaboxTextField
import com.example.booking.ui.components.ConfirmDialog
import com.example.booking.ui.components.EmptyStateView
import com.example.booking.ui.components.ErrorStateView
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.components.StatusBadge
import com.example.booking.ui.pembayaran.PembayaranCard
import com.example.booking.ui.pembayaran.PembayaranViewModel
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.StatusGreenFg
import com.example.booking.ui.theme.StatusRedFg
import com.example.booking.ui.theme.White
import com.example.booking.util.formatRupiah

private val ADMIN_PAYMENT_FILTERS = listOf(
    null to "Semua",
    "Menunggu Verifikasi" to "Perlu Verifikasi",
    "Lunas" to "Lunas",
    "Ditolak" to "Ditolak"
)

@Composable
fun AdminPembayaranScreen(
    viewModel: PembayaranViewModel,
    bottomBarPadding: Dp = 88.dp
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedItem by remember { mutableStateOf<PembayaranDto?>(null) }
    var deletingItem by remember { mutableStateOf<PembayaranDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadPembayarans()
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearListSnackbar()
        }
    }

    deletingItem?.let { item ->
        ConfirmDialog(
            title = "Hapus pembayaran ditolak?",
            message = "Data pembayaran untuk ${item.booking?.kodeBooking ?: "#${item.bookingId}"} akan dihapus.",
            confirmText = "Hapus",
            onConfirm = {
                viewModel.deletePembayaran(item.id) {
                    selectedItem = null
                }
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }

    selectedItem?.let { item ->
        VerifikasiDialog(
            item = item,
            isSubmitting = state.isSubmitting,
            onDismiss = { selectedItem = null },
            onApprove = {
                viewModel.verifikasi(item.id, "Lunas") { selectedItem = null }
            },
            onReject = { reason ->
                viewModel.verifikasi(item.id, "Ditolak", reason) { selectedItem = null }
            },
            onDelete = { deletingItem = item }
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
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 12.dp)
            ) {
                Text("Verifikasi Bayar", style = MaterialTheme.typography.headlineLarge, color = Ink)
                Text("Periksa bukti transfer dan konfirmasi pesanan.", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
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
                ADMIN_PAYMENT_FILTERS.forEach { (value, label) ->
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
                    subtitle = "Bukti transfer pelanggan akan tampil di sini.",
                    icon = Icons.Outlined.ReceiptLong
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomBarPadding + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.items, key = { it.id }) { p ->
                            PembayaranCard(
                                item = p,
                                showCustomerName = true,
                                onClick = { selectedItem = p }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerifikasiDialog(
    item: PembayaranDto,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onApprove: () -> Unit,
    onReject: (String) -> Unit,
    onDelete: () -> Unit
) {
    var alasan by remember { mutableStateOf("") }
    var showRejectField by remember { mutableStateOf(false) }
    var alasanErr by remember { mutableStateOf<String?>(null) }
    val imageUrl = buildImageUrl(item.buktiBayar)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(item.booking?.kodeBooking ?: "Verifikasi", style = MaterialTheme.typography.titleLarge, color = Ink)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusBadge(status = item.status)
                Text("Pelanggan: ${item.booking?.user?.nama ?: "-"}", color = Ink)
                Text("${item.metode} • ${formatRupiah(item.jumlah)}", color = Coral, fontWeight = FontWeight.Bold)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlushSoft),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUrl != null) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Bukti transfer",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("Gambar tidak tersedia", color = InkSoft)
                    }
                }

                if (item.status == "Menunggu Verifikasi") {
                    if (showRejectField) {
                        CaboxTextField(
                            value = alasan,
                            onValueChange = { alasan = it; alasanErr = null },
                            label = "Alasan Penolakan (Wajib)",
                            placeholder = "Misal: nominal tidak sesuai",
                            errorText = alasanErr,
                            singleLine = false,
                            minLines = 2
                        )
                        CaboxPrimaryButton(
                            text = "Konfirmasi Tolak",
                            loading = isSubmitting,
                            containerColor = StatusRedFg,
                            onClick = {
                                if (alasan.isBlank()) alasanErr = "Alasan wajib diisi"
                                else onReject(alasan.trim())
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        CaboxPrimaryButton(
                            text = "Tetapkan Lunas",
                            loading = isSubmitting,
                            containerColor = StatusGreenFg,
                            onClick = onApprove,
                            modifier = Modifier.fillMaxWidth()
                        )
                        CaboxOutlinedButton(
                            text = "Tolak Bukti",
                            onClick = { showRejectField = true },
                            contentColor = StatusRedFg,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (item.status == "Ditolak") {
                    if (!item.catatanAdmin.isNullOrBlank()) {
                        Text("Alasan sebelumnya: ${item.catatanAdmin}", color = StatusRedFg, style = MaterialTheme.typography.bodySmall)
                    }
                    CaboxOutlinedButton(
                        text = "Hapus Pembayaran",
                        onClick = onDelete,
                        contentColor = StatusRedFg,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = InkSoft)
            }
        }
    )
}
