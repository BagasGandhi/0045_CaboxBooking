package com.example.booking.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.booking.data.model.PaketDto
import com.example.booking.data.remote.buildImageUrl
import com.example.booking.ui.components.CaboxSearchBar
import com.example.booking.ui.components.CaboxTextField
import com.example.booking.ui.components.ConfirmDialog
import com.example.booking.ui.components.EmptyStateView
import com.example.booking.ui.components.ErrorStateView
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.paket.PaketViewModel
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.StatusRedFg
import com.example.booking.ui.theme.White
import com.example.booking.util.FileUtils
import com.example.booking.util.formatRupiah

@Composable
fun AdminPaketScreen(
    viewModel: PaketViewModel,
    bottomBarPadding: Dp = 88.dp
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showForm by remember { mutableStateOf(false) }
    var editingPaket by remember { mutableStateOf<PaketDto?>(null) }
    var deletingPaket by remember { mutableStateOf<PaketDto?>(null) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    if (showForm) {
        PaketFormDialog(
            initial = editingPaket,
            isSubmitting = state.isSubmitting,
            onDismiss = {
                showForm = false
                editingPaket = null
            },
            onSave = { nama, durasi, harga, deskripsi, foto ->
                val target = editingPaket
                if (target == null) {
                    viewModel.createPaket(nama, durasi, harga, deskripsi, foto) { showForm = false }
                } else {
                    viewModel.updatePaket(target.id, nama, durasi, harga, deskripsi, foto) {
                        showForm = false
                        editingPaket = null
                    }
                }
            }
        )
    }

    deletingPaket?.let { paket ->
        ConfirmDialog(
            title = "Hapus paket?",
            message = "Paket ${paket.nama} akan dihapus. Penolakan otomatis jika masih direferensikan oleh Booking.",
            confirmText = "Hapus",
            onConfirm = {
                viewModel.deletePaket(paket.id)
                deletingPaket = null
            },
            onDismiss = { deletingPaket = null }
        )
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.padding(bottom = bottomBarPadding)) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPaket = null
                    showForm = true
                },
                containerColor = Coral,
                contentColor = White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = bottomBarPadding)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Tambah Paket")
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
                Text("Kelola Paket", style = MaterialTheme.typography.headlineLarge, color = Ink)
                Text("Tambah, ubah, atau hapus katalog paket foto.", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            }

            CaboxSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari paket...",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )

            when {
                state.isLoading && state.items.isEmpty() -> LoadingView()
                state.errorMessage != null && state.items.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadPakets() }
                )
                state.items.isEmpty() -> EmptyStateView(
                    title = "Belum ada paket",
                    subtitle = "Tekan tombol + untuk membuat paket pertama.",
                    icon = Icons.Outlined.CameraAlt
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp, end = 20.dp, top = 8.dp, bottom = bottomBarPadding + 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.items, key = { it.id }) { paket ->
                            val imageUrl = buildImageUrl(paket.foto)
                            Surface(
                                color = White,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, Line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(BlushSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (imageUrl != null) {
                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = paket.nama,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = Coral)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(paket.nama, style = MaterialTheme.typography.titleMedium, color = Ink)
                                        Text("${paket.durasiMenit} menit", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                                        Text(
                                            formatRupiah(paket.harga),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Coral,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingPaket = paket
                                        showForm = true
                                    }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Ubah", tint = Ink)
                                    }
                                    IconButton(onClick = { deletingPaket = paket }) {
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

@Composable
private fun PaketFormDialog(
    initial: PaketDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (nama: String, durasi: Int, harga: Int, deskripsi: String, foto: FileUtils.ValidatedImage?) -> Unit
) {
    val context = LocalContext.current
    var nama by remember { mutableStateOf(initial?.nama.orEmpty()) }
    var durasi by remember { mutableStateOf(initial?.durasiMenit?.toString().orEmpty()) }
    var harga by remember { mutableStateOf(initial?.harga?.toString().orEmpty()) }
    var deskripsi by remember { mutableStateOf(initial?.deskripsi.orEmpty()) }
    var foto by remember { mutableStateOf<FileUtils.ValidatedImage?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val (img, err) = FileUtils.validateAndCopyToCache(context, uri, prefix = "paket")
            foto = img
            error = err
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (initial == null) "Tambah Paket" else "Ubah Paket", color = Ink) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlushSoft)
                        .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.Center
                ) {
                    val model: Any? = foto?.file ?: buildImageUrl(initial?.foto)
                    if (model != null) {
                        AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = Coral)
                            Text("Pilih Foto (Opsional)", style = MaterialTheme.typography.bodySmall, color = Coral)
                        }
                    }
                }
                CaboxTextField(nama, { nama = it; error = null }, "Nama Paket")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CaboxTextField(durasi, { durasi = it.filter(Char::isDigit); error = null }, "Durasi (mnt)", modifier = Modifier.weight(1f))
                    CaboxTextField(harga, { harga = it.filter(Char::isDigit); error = null }, "Harga (Rp)", modifier = Modifier.weight(1f))
                }
                CaboxTextField(deskripsi, { deskripsi = it }, "Deskripsi", singleLine = false, minLines = 2)
                if (!error.isNullOrBlank()) {
                    Text(error!!, color = StatusRedFg, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val d = durasi.toIntOrNull()
                    val h = harga.toIntOrNull()
                    when {
                        nama.isBlank() -> error = "Nama paket wajib diisi"
                        d == null || d <= 0 -> error = "Durasi harus lebih dari 0"
                        h == null || h <= 0 -> error = "Harga harus lebih dari 0"
                        else -> onSave(nama, d, h, deskripsi, foto)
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
