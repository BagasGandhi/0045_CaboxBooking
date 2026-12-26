package com.example.booking.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.booking.di.AppContainer
import com.example.booking.ui.auth.AuthViewModel
import com.example.booking.ui.auth.LoginScreen
import com.example.booking.ui.auth.RegisterScreen
import com.example.booking.ui.auth.SessionUiState
import com.example.booking.ui.components.CaboxLogo
import com.example.booking.ui.components.CaboxOutlinedButton
import com.example.booking.ui.components.StatusBadge
import com.example.booking.ui.theme.Cream
import com.example.booking.ui.theme.Ink
import com.example.booking.ui.theme.InkSoft

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CUSTOMER_HOME = "customer_home"
    const val ADMIN_HOME = "admin_home"
}

@Composable
fun CaboxApp(container: AppContainer) {
    val authViewModel = remember { AuthViewModel(container.authRepository) }
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()

    when (val state = sessionState) {
        SessionUiState.Checking -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CaboxLogo(size = 88.dp)
            }
        }

        SessionUiState.LoggedOut -> {
            val navController = rememberNavController()
            var loginNotice by remember { mutableStateOf<String?>(null) }

            NavHost(navController = navController, startDestination = Routes.LOGIN) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        viewModel = authViewModel,
                        successNotice = loginNotice,
                        onSuccessNoticeShown = { loginNotice = null },
                        onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                    )
                }
                composable(Routes.REGISTER) {
                    RegisterScreen(
                        viewModel = authViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onRegisterSuccess = { msg ->
                            loginNotice = msg
                            navController.popBackStack()
                        }
                    )
                }
            }
        }

        is SessionUiState.LoggedIn -> {
            val session = state.session
            // Sementara placeholder sampai fitur Katalog Paket & Kelola Booking dibangun
            Scaffold(containerColor = Cream) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CaboxLogo(size = 76.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (session.isAdmin) "Halo, Admin ${session.nama}" else "Hai, ${session.nama}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusBadge(status = session.role)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (session.isAdmin) {
                            "Halaman utama Admin: Kelola Booking"
                        } else {
                            "Halaman utama Customer: Katalog Paket"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    CaboxOutlinedButton(
                        text = "Logout",
                        onClick = { authViewModel.logout() }
                    )
                }
            }
        }
    }
}
