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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booking.ui.components.CaboxLogo
import com.example.booking.ui.components.CaboxPasswordField
import com.example.booking.ui.components.CaboxPrimaryButton
import com.example.booking.ui.components.CaboxTextField
import com.example.booking.ui.components.InlineErrorBanner
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    successNotice: String? = null,
    onSuccessNoticeShown: () -> Unit = {},
    onNavigateToRegister: () -> Unit
) {
    val state by viewModel.loginState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(successNotice) {
        if (!successNotice.isNullOrBlank()) {
            snackbarHostState.showSnackbar(successNotice)
            onSuccessNoticeShown()
        }
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            CaboxLogo(size = 76.dp)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Hai, balik lagi.",
                style = MaterialTheme.typography.headlineLarge,
                color = Ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Masuk buat pesan slot photobox favoritmu tanpa ribet.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (!state.errorMessage.isNullOrBlank()) {
                InlineErrorBanner(message = state.errorMessage!!)
                Spacer(modifier = Modifier.height(16.dp))
            }

            CaboxTextField(
                value = state.email,
                onValueChange = viewModel::onLoginEmailChange,
                label = "Email",
                placeholder = "kamu@contoh.com",
                errorText = state.emailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            CaboxPasswordField(
                value = state.password,
                onValueChange = viewModel::onLoginPasswordChange,
                label = "Kata Sandi",
                placeholder = "Masukkan kata sandi",
                errorText = state.passwordError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.login()
                    }
                )
            )

            Spacer(modifier = Modifier.height(28.dp))

            CaboxPrimaryButton(
                text = "Masuk",
                loading = state.isLoading,
                onClick = {
                    focusManager.clearFocus()
                    viewModel.login()
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Belum punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
                TextButton(onClick = onNavigateToRegister) {
                    Text(
                        text = "Daftar sekarang",
                        color = Coral,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
