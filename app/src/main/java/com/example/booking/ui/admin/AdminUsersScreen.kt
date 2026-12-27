package com.example.booking.ui.admin

import android.util.Patterns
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.data.model.UserDto
import com.example.booking.ui.components.CaboxPasswordField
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

@Composable
fun AdminUsersScreen(
    viewModel: AdminUsersViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showForm by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserDto?>(null) }
    var deletingUser by remember { mutableStateOf<UserDto?>(null) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    if (showForm) {
        UserFormDialog(
            initial = editingUser,
            isSubmitting = state.isSubmitting,
            onDismiss = {
                showForm = false
                editingUser = null
            },
            onSave = { nama, email, password, role ->
                val target = editingUser
                if (target == null) {
                    viewModel.createUser(nama, email, password, role) {
                        showForm = false
                    }
                } else {
                    viewModel.updateUser(target.id, nama, email, role) {
                        showForm = false
                        editingUser = null
                    }
                }
            }
        )
    }

    deletingUser?.let { user ->
        ConfirmDialog(
            title = "Hapus pengguna?",
            message = "Akun ${user.nama} (${user.email}) akan dihapus permanen.",
            confirmText = "Hapus",
            onConfirm = {
                viewModel.deleteUser(user.id)
                deletingUser = null
            },
            onDismiss = { deletingUser = null }
        )
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingUser = null
                    showForm = true
                },
                containerColor = Coral,
                contentColor = White,
                shape = CircleShape
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Tambah Pengguna")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali", tint = Ink)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text("Kelola Pengguna", style = MaterialTheme.typography.headlineMedium, color = Ink)
            }

            CaboxSearchBar(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari nama atau email...",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            when {
                state.isLoading && state.items.isEmpty() -> LoadingView()
                state.errorMessage != null && state.items.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadUsers() }
                )
                state.items.isEmpty() -> EmptyStateView(
                    title = "Pengguna tidak ditemukan",
                    icon = Icons.Outlined.Group
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.items, key = { it.id }) { user ->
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
                                        Text(user.nama, style = MaterialTheme.typography.titleMedium, color = Ink)
                                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        StatusBadge(status = user.role)
                                    }
                                    IconButton(onClick = {
                                        editingUser = user
                                        showForm = true
                                    }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Ubah", tint = Ink)
                                    }
                                    IconButton(onClick = { deletingUser = user }) {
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
private fun UserFormDialog(
    initial: UserDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (nama: String, email: String, password: String, role: String) -> Unit
) {
    var nama by remember { mutableStateOf(initial?.nama.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(initial?.role ?: "Customer") }
    var namaErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (initial == null) "Tambah Pengguna" else "Ubah Pengguna", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CaboxTextField(nama, { nama = it; namaErr = null }, "Nama", errorText = namaErr)
                CaboxTextField(email, { email = it; emailErr = null }, "Email", errorText = emailErr)
                if (initial == null) {
                    CaboxPasswordField(password, { password = it; passErr = null }, "Kata Sandi", errorText = passErr)
                }
                Text("Role", style = MaterialTheme.typography.labelMedium, color = Ink)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Customer", "Admin").forEach { option ->
                        val selected = role == option
                        Surface(
                            color = if (selected) Coral else Cream,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, if (selected) Coral else Line),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { role = option }
                        ) {
                            Text(
                                text = option,
                                color = if (selected) White else Ink,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    namaErr = if (nama.isBlank()) "Wajib diisi" else null
                    emailErr = if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) "Format tidak valid" else null
                    passErr = if (initial == null && password.length < 6) "Minimal 6 karakter" else null
                    if (namaErr == null && emailErr == null && passErr == null) {
                        onSave(nama, email, password, role)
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
