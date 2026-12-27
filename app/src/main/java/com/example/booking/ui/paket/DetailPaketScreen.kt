package com.example.booking.ui.paket

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.booking.data.remote.buildImageUrl
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.ErrorStateView
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.White
import com.example.booking.util.formatRupiah

@Composable
fun DetailPaketScreen(
    paketId: Int,
    viewModel: PaketViewModel,
    onBack: () -> Unit,
    onPesanClick: (Int) -> Unit
) {
    val state by viewModel.detailState.collectAsStateWithLifecycle()

    LaunchedEffect(paketId) {
        viewModel.loadDetail(paketId)
    }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            val paket = state.paket
            if (paket != null) {
                Surface(
                    color = White,
                    border = BorderStroke(1.dp, Line)
                ) {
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
                                text = formatRupiah(paket.harga),
                                style = MaterialTheme.typography.titleLarge,
                                color = Coral,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        CaboxPrimaryButton(
                            text = "Pesan Sekarang",
                            onClick = { onPesanClick(paket.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading && state.paket == null -> LoadingView(modifier = Modifier.padding(innerPadding))
            state.errorMessage != null && state.paket == null -> ErrorStateView(
                message = state.errorMessage!!,
                onRetry = { viewModel.loadDetail(paketId) },
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                val paket = state.paket ?: return@Scaffold
                val imageUrl = buildImageUrl(paket.foto)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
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
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                tint = Coral,
                                modifier = Modifier.size(56.dp)
                            )
                        }

                        Surface(
                            color = White.copy(alpha = 0.92f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                        ) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = Ink
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(color = BlushSoft, shape = CircleShape) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = Coral,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${paket.durasiMenit} menit sesi",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Coral,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Text(
                            text = paket.nama,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Ink
                        )

                        Surface(
                            color = White,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Deskripsi Paket",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Ink
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = paket.deskripsi?.ifBlank { "Belum ada deskripsi untuk paket ini." }
                                        ?: "Belum ada deskripsi untuk paket ini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSoft
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}
