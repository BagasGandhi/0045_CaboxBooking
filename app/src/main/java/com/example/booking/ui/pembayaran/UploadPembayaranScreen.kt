package com.example.booking.ui.pembayaran

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.InlineErrorBanner
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.White
import com.example.booking.util.FileUtils
import com.example.booking.util.formatRupiah

private val METODE_PEMBAYARAN = listOf("QRIS", "Transfer Bank", "E-Wallet")

@Composable
fun UploadPembayaranScreen(
    bookingId: Int,
    viewModel: PembayaranViewModel,
    onBack: () -> Unit,
    onUploadSuccess: () -> Unit
) {
    val state by viewModel.uploadState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val (validated, error) = FileUtils.validateAndCopyToCache(context, uri, prefix = "bukti")
            viewModel.onImageSelected(validated, error)
        }
    }

    LaunchedEffect(bookingId) {
        viewModel.initUpload(bookingId)
    }

    LaunchedEffect(state.uploadSuccess) {
        if (state.uploadSuccess) {
            onUploadSuccess()
        }
    }

    Scaffold(containerColor = Cream) { innerPadding ->
        if (state.isLoadingBooking && state.booking == null) {
            LoadingView(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }

        val booking = state.booking
        val nominal = booking?.paket?.harga ?: 0

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali", tint = Ink)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text("Unggah Bukti Bayar", style = MaterialTheme.typography.headlineMedium, color = Ink)
            }

            if (!state.errorMessage.isNullOrBlank()) {
                InlineErrorBanner(message = state.errorMessage!!)
            }

            // Ringkasan nominal terkunci (REQ-51)
            Surface(
                color = White,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, Line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = booking?.kodeBooking ?: "Booking #$bookingId",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSoft
                    )
                    Text(
                        text = booking?.paket?.nama ?: "-",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = InkSoft, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Nominal otomatis (tidak dapat diubah):",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft
                        )
                    }
                    Text(
                        text = formatRupiah(nominal),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Coral,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Pilih metode (REQ-50)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Metode Pembayaran", style = MaterialTheme.typography.titleMedium, color = Ink)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    METODE_PEMBAYARAN.forEach { metode ->
                        val selected = state.selectedMetode == metode
                        Surface(
                            color = if (selected) Coral else White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (selected) Coral else Line),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.onSelectMetode(metode) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = metode,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) White else Ink,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Pilih gambar dari galeri (REQ-52, REQ-53)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Bukti Transfer (JPG/PNG, maks 2 MB)", style = MaterialTheme.typography.titleMedium, color = Ink)
                Surface(
                    color = if (state.selectedImage != null) White else BlushSoft.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, if (state.selectedImage != null) Coral else Line),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                ) {
                    if (state.selectedImage != null) {
                        AsyncImage(
                            model = state.selectedImage!!.file,
                            contentDescription = "Preview bukti bayar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(White, shape = RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.CloudUpload, contentDescription = null, tint = Coral, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Pilih gambar dari galeri", style = MaterialTheme.typography.titleMedium, color = Ink)
                            Text("Format JPG atau PNG, maksimal 2 MB", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        }
                    }
                }
            }

            if (state.isSubmitting) {
                Text(
                    text = "Mengunggah bukti ke server & menyimpan salinan lokal...",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }

            CaboxPrimaryButton(
                text = "Kirim Bukti Pembayaran",
                loading = state.isSubmitting,
                enabled = booking != null && state.selectedImage != null,
                onClick = { viewModel.submitPembayaran(bookingId) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
