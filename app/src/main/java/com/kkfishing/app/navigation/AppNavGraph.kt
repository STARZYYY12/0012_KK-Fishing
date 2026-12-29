package com.kkfishing.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kkfishing.app.data.local.AuthEvents
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.presentation.auth.LoginScreen
import com.kkfishing.app.presentation.auth.RegisterScreen
import com.kkfishing.app.presentation.auth.SplashScreen
import com.kkfishing.app.presentation.auth.SplashViewModel
import com.kkfishing.app.presentation.booking.BookingKelolaScreen
import com.kkfishing.app.presentation.booking.BookingScreen
import com.kkfishing.app.presentation.kategori.KategoriScreen
import com.kkfishing.app.presentation.canteen.CanteenScreen
import com.kkfishing.app.presentation.cashier.CashierScreen
import com.kkfishing.app.presentation.dashboard.DashboardScreen
import com.kkfishing.app.presentation.home.HomeScreen
import com.kkfishing.app.presentation.keranjang.KeranjangScreen
import com.kkfishing.app.presentation.kolam.KolamScreen
import com.kkfishing.app.presentation.order.OrderScreen
import com.kkfishing.app.presentation.produk.ProdukScreen
import com.kkfishing.app.presentation.profil.ProfilScreen
import com.kkfishing.app.presentation.kolam.SesiScreen
import com.kkfishing.app.presentation.staf.StafScreen
import com.kkfishing.app.presentation.transaksi.TransaksiScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Refresh token gagal (401 berulang) -> sesi dihapus, kembali ke Login.
    LaunchedEffect(Unit) {
        AuthEvents.sesiBerakhir.collect {
            Session.currentUser = null
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            val splashViewModel: SplashViewModel = viewModel(factory = SplashViewModel.factory(context))
            val tujuan by splashViewModel.tujuan.collectAsStateWithLifecycle()

            SplashScreen()

            LaunchedEffect(tujuan) {
                when (tujuan) {
                    SplashViewModel.Tujuan.HOME -> navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    SplashViewModel.Tujuan.LOGIN -> navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    null -> Unit
                }
            }
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onBookingClick = { navController.navigate(Screen.Booking.route) },
                onBookingKelolaClick = { navController.navigate(Screen.BookingKelola.route) },
                onKolamClick = { navController.navigate(Screen.Kolam.route) },
                onStafClick = { navController.navigate(Screen.Staf.route) },
                onCanteenClick = { navController.navigate(Screen.Canteen.route) },
                onOrdersClick = { navController.navigate(Screen.Orders.route) },
                onCashierClick = { navController.navigate(Screen.Cashier.route) },
                onTransaksiClick = { navController.navigate(Screen.Transaksi.route) },
                onDashboardClick = { navController.navigate(Screen.Dashboard.route) },
                onKategoriClick = { navController.navigate(Screen.Kategori.route) },
                onProdukClick = { navController.navigate(Screen.Produk.route) },
                onProfilClick = { navController.navigate(Screen.Profil.route) },
                onLogoutSelesai = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Canteen.route) {
            CanteenScreen(
                onBack = { navController.popBackStack() },
                onOpenKeranjang = { navController.navigate(Screen.Keranjang.route) }
            )
        }

        composable(Screen.Keranjang.route) {
            KeranjangScreen(
                onBack = { navController.popBackStack() },
                onPesananDibuat = {
                    navController.navigate(Screen.Orders.route) {
                        popUpTo(Screen.Keranjang.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Orders.route) {
            OrderScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Cashier.route) {
            // Kasir memproses pesanan; ADMIN hanya membaca (RBAC versi 3).
            CashierScreen(
                onBack = { navController.popBackStack() },
                bolehProses = Session.currentUser?.role == "KASIR"
            )
        }

        composable(Screen.BookingKelola.route) {
            BookingKelolaScreen(
                bolehUbah = Session.currentUser?.role == "KASIR",
                onBack = { navController.popBackStack() },
                viewModel = viewModel()
            )
        }

        composable(Screen.Kategori.route) {
            KategoriScreen(
                onBack = { navController.popBackStack() },
                viewModel = viewModel()
            )
        }

        composable(Screen.Transaksi.route) {
            TransaksiScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Booking.route) {
            BookingScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Kolam.route) {
            KolamScreen(
                onBack = { navController.popBackStack() },
                onAturSesi = { kolamId -> navController.navigate(Screen.Sesi.route(kolamId)) }
            )
        }

        composable(
            route = Screen.Sesi.route,
            arguments = listOf(navArgument("kolamId") { type = NavType.IntType })
        ) { entry ->
            SesiScreen(
                kolamId = entry.arguments?.getInt("kolamId") ?: 0,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Staf.route) {
            StafScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Produk.route) {
            ProdukScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Profil.route) {
            ProfilScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
