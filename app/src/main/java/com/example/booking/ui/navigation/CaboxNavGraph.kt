package com.example.booking.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.booking.data.local.UserSession
import com.example.booking.di.AppContainer
import com.example.booking.ui.admin.AdminBookingScreen
import com.example.booking.ui.admin.AdminJadwalScreen
import com.example.booking.ui.admin.AdminJadwalViewModel
import com.example.booking.ui.admin.AdminPaketScreen
import com.example.booking.ui.admin.AdminPembayaranScreen
import com.example.booking.ui.admin.AdminUsersScreen
import com.example.booking.ui.admin.AdminUsersViewModel
import com.example.booking.ui.auth.AuthViewModel
import com.example.booking.ui.auth.LoginScreen
import com.example.booking.ui.auth.RegisterScreen
import com.example.booking.ui.auth.SessionUiState
import com.example.booking.ui.booking.BookingViewModel
import com.example.booking.ui.booking.DetailBookingScreen
import com.example.booking.ui.booking.FormBookingScreen
import com.example.booking.ui.booking.RiwayatBookingScreen
import com.example.booking.ui.components.CaboxLogo
import com.example.booking.ui.paket.DetailPaketScreen
import com.example.booking.ui.paket.KatalogPaketScreen
import com.example.booking.ui.paket.PaketViewModel
import com.example.booking.ui.pembayaran.PembayaranViewModel
import com.example.booking.ui.pembayaran.RiwayatPembayaranScreen
import com.example.booking.ui.pembayaran.UploadPembayaranScreen
import com.example.booking.ui.profile.ProfileScreen
import com.example.booking.ui.profile.ProfileViewModel
import com.example.booking.ui.theme.BlushSoft
import com.example.booking.ui.theme.Coral
import com.example.booking.ui.theme.InkSoft
import com.example.booking.ui.theme.Line
import com.example.booking.ui.theme.White

object Routes {
    // Auth
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Customer tabs
    const val C_PAKET = "c_paket"
    const val C_BOOKING = "c_booking"
    const val C_BAYAR = "c_bayar"
    const val C_PROFIL = "c_profil"

    // Customer detail/form
    const val C_PAKET_DETAIL = "c_paket_detail/{paketId}"
    const val C_BOOKING_FORM = "c_booking_form/{paketId}"
    const val C_BOOKING_DETAIL = "c_booking_detail/{bookingId}"
    const val C_BAYAR_UPLOAD = "c_bayar_upload/{bookingId}"

    // Admin tabs
    const val A_BOOKING = "a_booking"
    const val A_PAKET = "a_paket"
    const val A_JADWAL = "a_jadwal"
    const val A_BAYAR = "a_bayar"
    const val A_PROFIL = "a_profil"

    // Admin sub-screen
    const val A_USERS = "a_users"
}

private data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun CaboxApp(container: AppContainer) {
    val authViewModel = remember { AuthViewModel(container.authRepository) }
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()

    when (val state = sessionState) {
        SessionUiState.Checking -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
            if (state.session.isAdmin) {
                AdminShell(
                    session = state.session,
                    container = container,
                    onLogout = { authViewModel.logout() }
                )
            } else {
                CustomerShell(
                    session = state.session,
                    container = container,
                    onLogout = { authViewModel.logout() }
                )
            }
        }
    }
}

@Composable
private fun CustomerShell(
    session: UserSession,
    container: AppContainer,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val paketVm = remember { PaketViewModel(container.paketRepository) }
    val bookingVm = remember { BookingViewModel(container.bookingRepository, container.paketRepository, container.jadwalRepository) }
    val bayarVm = remember { PembayaranViewModel(container.pembayaranRepository, container.bookingRepository) }
    val profileVm = remember { ProfileViewModel(container.authRepository) }

    val tabs = remember {
        listOf(
            NavTab(Routes.C_PAKET, "Paket", Icons.Outlined.CameraAlt),
            NavTab(Routes.C_BOOKING, "Booking", Icons.Outlined.ConfirmationNumber),
            NavTab(Routes.C_BAYAR, "Bayar", Icons.Outlined.ReceiptLong),
            NavTab(Routes.C_PROFIL, "Profil", Icons.Outlined.Person)
        )
    }

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = Routes.C_PAKET) {
            composable(Routes.C_PAKET) {
                KatalogPaketScreen(
                    userName = session.nama,
                    viewModel = paketVm,
                    onPaketClick = { paket -> navController.navigate("c_paket_detail/${paket.id}") }
                )
            }
            composable(
                route = Routes.C_PAKET_DETAIL,
                arguments = listOf(navArgument("paketId") { type = NavType.IntType })
            ) { backStack ->
                val paketId = backStack.arguments?.getInt("paketId") ?: return@composable
                DetailPaketScreen(
                    paketId = paketId,
                    viewModel = paketVm,
                    onBack = { navController.popBackStack() },
                    onPesanClick = { id -> navController.navigate("c_booking_form/$id") }
                )
            }
            composable(
                route = Routes.C_BOOKING_FORM,
                arguments = listOf(navArgument("paketId") { type = NavType.IntType })
            ) { backStack ->
                val paketId = backStack.arguments?.getInt("paketId") ?: return@composable
                FormBookingScreen(
                    paketId = paketId,
                    viewModel = bookingVm,
                    onBack = { navController.popBackStack() },
                    onBookingCreated = { bookingId ->
                        navController.popBackStack(Routes.C_PAKET, inclusive = false)
                        navController.navigate("c_bayar_upload/$bookingId")
                    }
                )
            }
            composable(Routes.C_BOOKING) {
                RiwayatBookingScreen(
                    viewModel = bookingVm,
                    onBookingClick = { id -> navController.navigate("c_booking_detail/$id") }
                )
            }
            composable(
                route = Routes.C_BOOKING_DETAIL,
                arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
            ) { backStack ->
                val bookingId = backStack.arguments?.getInt("bookingId") ?: return@composable
                DetailBookingScreen(
                    bookingId = bookingId,
                    viewModel = bookingVm,
                    onBack = { navController.popBackStack() },
                    onUploadPembayaran = { id -> navController.navigate("c_bayar_upload/$id") }
                )
            }
            composable(
                route = Routes.C_BAYAR_UPLOAD,
                arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
            ) { backStack ->
                val bookingId = backStack.arguments?.getInt("bookingId") ?: return@composable
                UploadPembayaranScreen(
                    bookingId = bookingId,
                    viewModel = bayarVm,
                    onBack = { navController.popBackStack() },
                    onUploadSuccess = {
                        navController.navigate(Routes.C_BAYAR) {
                            popUpTo(Routes.C_PAKET) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Routes.C_BAYAR) {
                RiwayatPembayaranScreen(viewModel = bayarVm)
            }
            composable(Routes.C_PROFIL) {
                ProfileScreen(viewModel = profileVm, onLogout = onLogout)
            }
        }

        if (showBottomBar) {
            FloatingPillBottomBar(
                tabs = tabs,
                currentRoute = currentRoute,
                onSelect = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.C_PAKET) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun AdminShell(
    session: UserSession,
    container: AppContainer,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val bookingVm = remember { BookingViewModel(container.bookingRepository, container.paketRepository, container.jadwalRepository) }
    val paketVm = remember { PaketViewModel(container.paketRepository) }
    val jadwalVm = remember { AdminJadwalViewModel(container.jadwalRepository) }
    val bayarVm = remember { PembayaranViewModel(container.pembayaranRepository, container.bookingRepository) }
    val usersVm = remember { AdminUsersViewModel(container.userRepository) }
    val profileVm = remember { ProfileViewModel(container.authRepository) }

    val tabs = remember {
        listOf(
            NavTab(Routes.A_BOOKING, "Booking", Icons.Outlined.ConfirmationNumber),
            NavTab(Routes.A_PAKET, "Paket", Icons.Outlined.CameraAlt),
            NavTab(Routes.A_JADWAL, "Jadwal", Icons.Outlined.Schedule),
            NavTab(Routes.A_BAYAR, "Bayar", Icons.Outlined.ReceiptLong),
            NavTab(Routes.A_PROFIL, "Profil", Icons.Outlined.Person)
        )
    }

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = Routes.A_BOOKING) {
            composable(Routes.A_BOOKING) {
                AdminBookingScreen(
                    adminName = session.nama,
                    viewModel = bookingVm,
                    onOpenUsers = { navController.navigate(Routes.A_USERS) }
                )
            }
            composable(Routes.A_USERS) {
                AdminUsersScreen(
                    viewModel = usersVm,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.A_PAKET) {
                AdminPaketScreen(viewModel = paketVm)
            }
            composable(Routes.A_JADWAL) {
                AdminJadwalScreen(viewModel = jadwalVm)
            }
            composable(Routes.A_BAYAR) {
                AdminPembayaranScreen(viewModel = bayarVm)
            }
            composable(Routes.A_PROFIL) {
                ProfileScreen(viewModel = profileVm, onLogout = onLogout)
            }
        }

        if (showBottomBar) {
            FloatingPillBottomBar(
                tabs = tabs,
                currentRoute = currentRoute,
                onSelect = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.A_BOOKING) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

/**
 * Floating pill bottom navigation bar bergaya Gen Z minimalis.
 */
@Composable
private fun FloatingPillBottomBar(
    tabs: List<NavTab>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = White,
        shape = CircleShape,
        border = BorderStroke(1.dp, Line),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                Surface(
                    color = if (selected) BlushSoft else White,
                    shape = CircleShape,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelect(tab.route) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) Coral else InkSoft,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Coral else InkSoft,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
