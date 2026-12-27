package com.example.booking.ui.admin

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.data.model.JadwalDto
import com.example.booking.ui.components.CaboxSearchBar
import com.example.booking.ui.components.CaboxTextField
import com.example.booking.ui.components.ConfirmDialog
import com.example.booking.ui.components.EmptyStateView
import com.example.booking.ui.components.ErrorStateView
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
import com.example.booking.util.formatTanggalIndo
import java.time.LocalDate
import java.util.Locale

@Composable
fun AdminJadwalScreen(
    viewModel: AdminJadwalViewModel,
    bottomBarPadding: Dp = 88.dp
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showForm by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<JadwalDto?>(null) }
    var deletingSlot by remember { mutableStateOf<JadwalDto?>(null) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    if (showForm) {
        JadwalFormDialog(
            initial = editingSlot,
            isSubmitting = state.isSubmitting,
            onDismiss = {
                showForm = false
                editingSlot = null
            },
            onSave = { tgl, mulai, selesai, lokasi ->
                val target = editingSlot
                if (target == null) {
                    viewModel.createJadwal(tgl, mulai, selesai, lokasi) { showForm = false }
                } else {
                    viewModel.updateJadwal(target.id, tgl, mulai, selesai, lokasi) {
                        showForm = false
                        editingSlot = null
                    }
                }
            }
        )
    }

    deletingSlot?.let { slot ->
        ConfirmDialog(
            title = "Hapus slot jadwal?",
            message = "${formatTanggalIndo(slot.tanggal)} • ${formatJam(slot.jamMulai)}–${formatJam(slot.jamSelesai)} (${slot.lokasi}) akan dihapus.",
            confirmText = "Hapus",
            onConfirm = {
                viewModel.deleteJadwal(slot.id)
                deletingSlot = null
            },
            onDismiss = { deletingSlot = null }
        )
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.padding(bottom = bottomBarPadding)) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSlot = null
                    showForm = true
                },
                containerColor = Coral,
                contentColor = White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = bottomBarPadding)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Tambah Jadwal")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 10.dp)
            ) {
                Text("Kelola Jadwal", style = MaterialTheme.typography.headlineLarge, color = Ink)
                Text("Atur ketersediaan slot dan booth sesi foto.", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CaboxSearchBar(
                    query = state.lokasiQuery,
                    onQueryChange = viewModel::onLokasiQueryChange,
                    placeholder = "Filter lokasi/booth...",
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (state.tanggalFilter.isNotBlank()) Coral else White,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (state.tanggalFilter.isNotBlank()) Coral else Line),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            if (state.tanggalFilter.isNotBlank()) {
                                viewModel.onTanggalFilterChange("")
                            } else {
                                val today = LocalDate.now()
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        val iso = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                        viewModel.onTanggalFilterChange(iso)
                                    },
                                    today.year, today.monthValue - 1, today.dayOfMonth
                                ).show()
                            }
                        }
                ) {
                    Icon(
                        imageVector = if (state.tanggalFilter.isNotBlank()) Icons.Outlined.Close else Icons.Outlined.CalendarMonth,
                        contentDescription = "Filter tanggal",
                        tint = if (state.tanggalFilter.isNotBlank()) White else Ink,
                        modifier = Modifier.padding(14.dp).size(22.dp)
                    )
                }
            }

            if (state.tanggalFilter.isNotBlank()) {
                Text(
                    text = "Menampilkan tanggal: ${formatTanggalIndo(state.tanggalFilter)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Coral,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }

            when {
                state.isLoading && state.items.isEmpty() -> LoadingView()
                state.errorMessage != null && state.items.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadJadwals() }
                )
                state.items.isEmpty() -> EmptyStateView(
                    title = "Belum ada slot jadwal",
                    subtitle = "Tekan tombol + untuk menambah slot baru.",
                    icon = Icons.Outlined.Schedule
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp, end = 20.dp, top = 8.dp, bottom = bottomBarPadding + 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.items, key = { it.id }) { slot ->
                            Surface(
                                color = White,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, Line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${formatTanggalIndo(slot.tanggal)} • ${slot.lokasi}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Ink
                                        )
                                        Text(
                                            text = "${formatJam(slot.jamMulai)} – ${formatJam(slot.jamSelesai)} WIB",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkSoft
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        StatusBadge(status = slot.status)
                                    }
                                    if (slot.status == "Tersedia") {
                                        IconButton(onClick = {
                                            editingSlot = slot
                                            showForm = true
                                        }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Ubah", tint = Ink)
                                        }
                                        IconButton(onClick = { deletingSlot = slot }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus", tint = StatusRedFg)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JadwalFormDialog(
    initial: JadwalDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (tanggal: String, mulai: String, selesai: String, lokasi: String) -> Unit
) {
    val defaultDate = initial?.tanggal ?: LocalDate.now().plusDays(1).toString()
    var tanggal by remember { mutableStateOf(defaultDate) }
    var jamMulai by remember { mutableStateOf(initial?.jamMulai?.take(5) ?: "10:00") }
    var jamSelesai by remember { mutableStateOf(initial?.jamSelesai?.take(5) ?: "10:30") }
    var lokasi by remember { mutableStateOf(initial?.lokasi ?: "Booth A") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (initial == null) "Tambah Slot Jadwal" else "Ubah Slot Jadwal", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CaboxTextField(tanggal, { tanggal = it; error = null }, "Tanggal (YYYY-MM-DD)", placeholder = "2026-12-30")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CaboxTextField(jamMulai, { jamMulai = it; error = null }, "Mulai", placeholder = "10:00", modifier = Modifier.weight(1f))
                    CaboxTextField(jamSelesai, { jamSelesai = it; error = null }, "Selesai", placeholder = "10:30", modifier = Modifier.weight(1f))
                }
                CaboxTextField(lokasi, { lokasi = it; error = null }, "Lokasi / Booth", placeholder = "Booth A")
                if (!error.isNullOrBlank()) {
                    Text(error!!, color = StatusRedFg, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    when {
                        !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tanggal.trim()) -> error = "Format tanggal YYYY-MM-DD"
                        !Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(jamMulai.trim()) -> error = "Format jam mulai HH:mm"
                        !Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(jamSelesai.trim()) -> error = "Format jam selesai HH:mm"
                        jamSelesai.trim() <= jamMulai.trim() -> error = "Jam selesai harus setelah jam mulai"
                        lokasi.isBlank() -> error = "Lokasi wajib diisi"
                        else -> onSave(tanggal, jamMulai, jamSelesai, lokasi)
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Coral)
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = InkSoft) }
        }
    )
}
