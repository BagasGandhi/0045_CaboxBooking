package com.example.booking.ui.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.ui.components.CaboxOutlinedButton
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.ConfirmDialog
import com.example.booking.ui.components.ErrorStateView
import com.example.booking.ui.components.InlineErrorBanner
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.components.StatusBadge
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

@Composable
fun DetailBookingScreen(
    bookingId: Int,
    viewModel: BookingViewModel,
    onBack: () -> Unit,
    onUploadPembayaran: (bookingId: Int) -> Unit
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(bookingId) {
        viewModel.loadDetail(bookingId)
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearDetailSnackbar()
        }
    }

    if (showCancelDialog) {
        ConfirmDialog(
            title = "Batalkan booking?",
            message = "Slot yang kamu pesan akan langsung dikembalikan menjadi Tersedia.",
            confirmText = "Ya, Batalkan",
            dismissText = "Tidak",
            isDestructive = true,
            onConfirm = {
                showCancelDialog = false
                viewModel.batalkanBooking(bookingId)
            },
            onDismiss = { showCancelDialog = false }
        )
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when {
            state.isLoading && state.booking == null -> LoadingView(modifier = Modifier.padding(innerPadding))
            state.errorMessage != null && state.booking == null -> ErrorStateView(
                message = state.errorMessage!!,
                onRetry = { viewModel.loadDetail(bookingId) },
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                val b = state.booking ?: return@Scaffold
                val payments = b.pembayarans.orEmpty()
                val hasPendingPayment = payments.any { it.status == "Menunggu Verifikasi" }
                val canPay = b.status == "Menunggu Pembayaran" && !hasPendingPayment
                val canCancel = b.status == "Menunggu Pembayaran" || b.status == "Terkonfirmasi"

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali", tint = Ink)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Detail Booking", style = MaterialTheme.typography.headlineMedium, color = Ink)
                    }

                    // Header kode & status
                    Surface(
                        color = White,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(b.kodeBooking, style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold)
                                StatusBadge(status = b.status)
                            }
                            Text(b.paket?.nama ?: "-", style = MaterialTheme.typography.headlineMedium, color = Ink)
                            Text(
                                text = formatRupiah(b.paket?.harga ?: 0),
                                style = MaterialTheme.typography.titleLarge,
                                color = Coral,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Info Jadwal
                    Surface(
                        color = White,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, Line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Detail Sesi", style = MaterialTheme.typography.titleMedium, color = Ink)
                            InfoRow("Tanggal", formatTanggalIndo(b.jadwal?.tanggal))
                            InfoRow("Jam", "${formatJam(b.jadwal?.jamMulai)} – ${formatJam(b.jadwal?.jamSelesai)} WIB")
                            InfoRow("Lokasi / Booth", b.jadwal?.lokasi ?: "-")
                            InfoRow("Durasi", "${b.paket?.durasiMenit ?: 0} menit")
                            if (!b.catatan.isNullOrBlank()) {
                                InfoRow("Catatan", b.catatan)
                            }
                        }
                    }

                    // Riwayat pembayaran terkait (REQ-44, REQ-65)
                    if (payments.isNotEmpty()) {
                        Surface(
                            color = White,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, Line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Riwayat Pembayaran", style = MaterialTheme.typography.titleMedium, color = Ink)
                                payments.forEach { p ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${p.metode} • ${formatRupiah(p.jumlah)}", color = Ink, fontWeight = FontWeight.Medium)
                                            StatusBadge(status = p.status)
                                        }
                                        if (p.status == "Ditolak" && !p.catatanAdmin.isNullOrBlank()) {
                                            InlineErrorBanner(message = "Ditolak: ${p.catatanAdmin}")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (canPay) {
                        CaboxPrimaryButton(
                            text = if (payments.any { it.status == "Ditolak" }) "Unggah Ulang Bukti Bayar" else "Bayar & Unggah Bukti",
                            onClick = { onUploadPembayaran(b.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (hasPendingPayment) {
                        Text(
                            text = "Bukti pembayaran sudah dikirim dan sedang menunggu verifikasi Admin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft
                        )
                    }

                    if (canCancel) {
                        CaboxOutlinedButton(
                            text = "Batalkan Booking",
                            onClick = { showCancelDialog = true },
                            enabled = !state.isSubmitting,
                            contentColor = StatusRedFg,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
        Spacer(modifier = Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = Ink, fontWeight = FontWeight.Medium)
    }
}
