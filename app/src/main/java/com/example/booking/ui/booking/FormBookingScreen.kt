package com.example.booking.ui.booking

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.CaboxTextField
import com.example.booking.ui.components.InlineErrorBanner
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.StatusGreenFg
import com.example.booking.ui.theme.White
import com.example.booking.util.formatJam
import com.example.booking.util.formatRupiah
import com.example.booking.util.formatTanggalIndo
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormBookingScreen(
    paketId: Int,
    viewModel: BookingViewModel,
    onBack: () -> Unit,
    onBookingCreated: (bookingId: Int) -> Unit
) {
    val state by viewModel.formState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(paketId) {
        viewModel.initForm(paketId)
    }

    // Dialog ringkasan setelah Booking berhasil dibuat (REQ-41)
    val created = state.createdBooking
    if (created != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = White,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = StatusGreenFg,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text("Booking berhasil!", style = MaterialTheme.typography.titleLarge, color = Ink)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Kode Booking: ${created.kodeBooking}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Coral,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Paket: ${created.paket?.nama ?: state.selectedPaket?.nama ?: "-"}", color = Ink)
                    Text(
                        "Jadwal: ${formatTanggalIndo(created.jadwal?.tanggal)} • ${formatJam(created.jadwal?.jamMulai)}–${formatJam(created.jadwal?.jamSelesai)}",
                        color = InkSoft
                    )
                    Text("Lokasi: ${created.jadwal?.lokasi ?: "-"}", color = InkSoft)
                    Text(
                        "Total: ${formatRupiah(created.totalHarga ?: created.paket?.harga ?: state.selectedPaket?.harga ?: 0)}",
                        color = Ink,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = created.id
                        viewModel.clearCreatedBooking()
                        onBookingCreated(id)
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Coral)
                ) {
                    Text("Bayar Sekarang")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.clearCreatedBooking()
                        onBack()
                    }
                ) {
                    Text("Nanti Saja", color = InkSoft)
                }
            }
        )
    }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            Surface(color = White, border = BorderStroke(1.dp, Line)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text("Total Harga", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        Text(
                            text = formatRupiah(state.selectedPaket?.harga ?: 0),
                            style = MaterialTheme.typography.titleLarge,
                            color = Coral,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    CaboxPrimaryButton(
                        text = "Pesan Slot",
                        loading = state.isSubmitting,
                        enabled = state.selectedPaket != null && state.selectedSlot != null,
                        onClick = viewModel::submitBooking,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali", tint = Ink)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text("Buat Reservasi", style = MaterialTheme.typography.headlineMedium, color = Ink)
            }

            if (!state.errorMessage.isNullOrBlank()) {
                InlineErrorBanner(message = state.errorMessage!!)
            }

            // 1. Pilih Paket
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. Paket Foto", style = MaterialTheme.typography.titleMedium, color = Ink)
                if (state.isLoadingPakets) {
                    CircularProgressIndicator(color = Coral, modifier = Modifier.size(24.dp))
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.pakets.forEach { paket ->
                            val selected = state.selectedPaket?.id == paket.id
                            Surface(
                                color = if (selected) BlushSoft else White,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) Coral else Line),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.onSelectPaket(paket) }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = paket.nama,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Coral else Ink
                                    )
                                    Text(
                                        text = "${formatRupiah(paket.harga)} • ${paket.durasiMenit} mnt",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSoft
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Pilih Tanggal (mulai hari ini WIB)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("2. Tanggal Sesi", style = MaterialTheme.typography.titleMedium, color = Ink)
                Surface(
                    color = White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Line),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            val current = runCatching { LocalDate.parse(state.selectedTanggal) }
                                .getOrElse { LocalDate.now(ZoneId.of("Asia/Jakarta")) }
                            val picker = DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val iso = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                    viewModel.onSelectTanggal(iso)
                                },
                                current.year,
                                current.monthValue - 1,
                                current.dayOfMonth
                            )
                            picker.datePicker.minDate = System.currentTimeMillis() - 1000
                            picker.show()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Coral)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formatTanggalIndo(state.selectedTanggal),
                                style = MaterialTheme.typography.titleMedium,
                                color = Ink
                            )
                            Text("Ketuk untuk ganti tanggal", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        }
                    }
                }
            }

            // 3. Pilih Slot Tersedia
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("3. Slot Waktu Tersedia", style = MaterialTheme.typography.titleMedium, color = Ink)
                when {
                    state.isLoadingSlots -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(color = Coral, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Mencari slot tersedia...", color = InkSoft, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    state.slots.isEmpty() -> {
                        Surface(
                            color = White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tidak ada slot tersedia pada tanggal ini. Coba pilih tanggal lain.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSoft,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    else -> {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.slots.forEach { slot ->
                                val selected = state.selectedSlot?.id == slot.id
                                Surface(
                                    color = if (selected) Coral else White,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, if (selected) Coral else Line),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { viewModel.onSelectSlot(slot) }
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Schedule,
                                                contentDescription = null,
                                                tint = if (selected) White else Coral,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "${formatJam(slot.jamMulai)} – ${formatJam(slot.jamSelesai)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) White else Ink
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.LocationOn,
                                                contentDescription = null,
                                                tint = if (selected) White.copy(alpha = 0.85f) else InkSoft,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = slot.lokasi,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (selected) White.copy(alpha = 0.9f) else InkSoft
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Catatan opsional
            CaboxTextField(
                value = state.catatan,
                onValueChange = viewModel::onCatatanChange,
                label = "Catatan (Opsional)",
                placeholder = "Misal: mohon properti ulang tahun",
                singleLine = false,
                minLines = 2
            )
        }
    }
}
