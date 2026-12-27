package com.example.booking.ui.paket

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.booking.data.model.PaketDto
import com.example.booking.data.remote.buildImageUrl
import com.example.booking.ui.components.CaboxLogo
import com.example.booking.ui.components.CaboxSearchBar
import com.example.booking.ui.components.EmptyStateView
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
fun KatalogPaketScreen(
    userName: String,
    viewModel: PaketViewModel,
    onPaketClick: (PaketDto) -> Unit,
    bottomBarPadding: Dp = 88.dp
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val firstName = userName.trim().substringBefore(" ").ifBlank { "Kamu" }

    Scaffold(containerColor = Cream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header besar ala Gen Z minimalis
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hai, $firstName",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Ink
                    )
                    Text(
                        text = "Pilih paket photobox favoritmu hari ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                CaboxLogo(size = 44.dp)
            }

            CaboxSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari paket foto...",
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp)
            )

            when {
                state.isLoading && state.items.isEmpty() -> LoadingView()
                state.errorMessage != null && state.items.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadPakets() }
                )
                state.items.isEmpty() -> EmptyStateView(
                    title = "Paket tidak ditemukan",
                    subtitle = if (state.searchQuery.isNotBlank()) "Coba kata kunci lain." else "Belum ada paket tersedia saat ini.",
                    icon = Icons.Outlined.CameraAlt
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = bottomBarPadding + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(state.items, key = { it.id }) { paket ->
                            PaketCard(paket = paket, onClick = { onPaketClick(paket) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaketCard(
    paket: PaketDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageUrl = buildImageUrl(paket.foto)

    Surface(
        color = White,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Line),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = Coral,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "WithCabox Studio",
                            style = MaterialTheme.typography.labelSmall,
                            color = Coral
                        )
                    }
                }

                // Pill durasi di sudut kiri atas
                Surface(
                    color = White.copy(alpha = 0.92f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = Coral,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${paket.durasiMenit} menit",
                            style = MaterialTheme.typography.labelSmall,
                            color = Ink,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = paket.nama,
                        style = MaterialTheme.typography.titleLarge,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatRupiah(paket.harga),
                        style = MaterialTheme.typography.titleMedium,
                        color = Coral,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (!paket.deskripsi.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = paket.deskripsi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
