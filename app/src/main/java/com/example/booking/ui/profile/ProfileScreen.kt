package com.example.booking.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.ui.components.CaboxOutlinedButton
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.CaboxTextField
import com.example.booking.ui.components.ConfirmDialog
import com.example.booking.ui.components.ErrorStateView
import com.example.booking.ui.components.LoadingView
import com.example.booking.ui.components.StatusBadge
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.StatusRedFg
import com.example.booking.ui.theme.White

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit,
    bottomBarPadding: androidx.compose.ui.unit.Dp = 88.dp
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Keluar akun?",
            message = "Kamu harus login lagi untuk mengakses Cabox Booking.",
            confirmText = "Keluar",
            dismissText = "Batal",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = bottomBarPadding)
            )
        }
    ) { innerPadding ->
        when {
            state.isLoading && state.user == null -> LoadingView(modifier = Modifier.padding(innerPadding))
            state.errorMessage != null && state.user == null -> ErrorStateView(
                message = state.errorMessage!!,
                onRetry = viewModel::loadProfile,
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                val user = state.user
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 20.dp, bottom = bottomBarPadding + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        text = "Profil",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Ink
                    )

                    Surface(
                        color = White,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(BlushSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = Coral,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user?.nama.orEmpty().ifBlank { "-" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Ink
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = user?.email.orEmpty().ifBlank { "-" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSoft
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                if (user != null) {
                                    StatusBadge(status = user.role)
                                }
                            }
                        }
                    }

                    Surface(
                        color = White,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Ubah Nama Profil",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Ink
                            )
                            CaboxTextField(
                                value = state.namaInput,
                                onValueChange = viewModel::onNamaChange,
                                label = "Nama Lengkap",
                                placeholder = "Masukkan namamu",
                                errorText = state.namaError
                            )
                            CaboxPrimaryButton(
                                text = "Simpan Perubahan",
                                loading = state.isSaving,
                                onClick = viewModel::saveNama,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    CaboxOutlinedButton(
                        text = "Logout",
                        onClick = { showLogoutDialog = true },
                        contentColor = StatusRedFg,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            tint = InkSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "  Cabox Booking v0.3",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft
                        )
                    }
                }
            }
        }
    }
}
