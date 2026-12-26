package com.example.booking.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.ui.components.CaboxPasswordField
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.CaboxTextField
import com.example.booking.ui.components.InlineErrorBanner
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onRegisterSuccess: (String) -> Unit
) {
    val state by viewModel.registerState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.registerSuccessMessage) {
        val msg = state.registerSuccessMessage
        if (!msg.isNullOrBlank()) {
            viewModel.clearRegisterSuccess()
            onRegisterSuccess(msg)
        }
    }

    Scaffold(containerColor = Cream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.padding(start = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Ink
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Bikin akun baru",
                style = MaterialTheme.typography.headlineLarge,
                color = Ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Daftar sebagai pelanggan Cabox untuk mulai reservasi sesi fotomu.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (!state.errorMessage.isNullOrBlank()) {
                InlineErrorBanner(message = state.errorMessage!!)
                Spacer(modifier = Modifier.height(16.dp))
            }

            CaboxTextField(
                value = state.nama,
                onValueChange = viewModel::onRegisterNamaChange,
                label = "Nama Lengkap",
                placeholder = "Rina Pratiwi",
                errorText = state.namaError,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            CaboxTextField(
                value = state.email,
                onValueChange = viewModel::onRegisterEmailChange,
                label = "Email",
                placeholder = "rina@contoh.com",
                errorText = state.emailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            CaboxPasswordField(
                value = state.password,
                onValueChange = viewModel::onRegisterPasswordChange,
                label = "Kata Sandi",
                placeholder = "Minimal 6 karakter",
                errorText = state.passwordError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            CaboxPasswordField(
                value = state.konfirmasiPassword,
                onValueChange = viewModel::onRegisterKonfirmasiChange,
                label = "Konfirmasi Kata Sandi",
                placeholder = "Ulangi kata sandi",
                errorText = state.konfirmasiError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.register()
                    }
                )
            )

            Spacer(modifier = Modifier.height(26.dp))

            CaboxPrimaryButton(
                text = "Daftar",
                loading = state.isLoading,
                onClick = {
                    focusManager.clearFocus()
                    viewModel.register()
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
                TextButton(onClick = onNavigateBack) {
                    Text(
                        text = "Masuk",
                        color = Coral,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
