package com.kkfishing.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.presentation.auth.HomeScreen
import com.kkfishing.app.presentation.auth.LoginScreen
import com.kkfishing.app.presentation.auth.RegisterScreen
import com.kkfishing.app.presentation.auth.SplashScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { user ->
                    Session.currentUser = user
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { user ->
                    Session.currentUser = user
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onCanteenClick = { navController.navigate(Screen.Canteen.route) },
                onOrdersClick = { navController.navigate(Screen.Orders.route) },
                onCashierClick = { navController.navigate(Screen.Cashier.route) },
                onTransaksiClick = { navController.navigate(Screen.Transaksi.route) },
                onHasilPancingClick = { navController.navigate(Screen.HasilPancing.route) },
                onLogoutClick = {
                    Session.currentUser = null
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Canteen.route) {
            CanteenRoute(
                onBack = { navController.popBackStack() },
                onOpenKeranjang = { navController.navigate(Screen.Keranjang.route) }
            )
        }
        composable(Screen.Keranjang.route) {
            KeranjangRoute(
                onBack = { navController.popBackStack() },
                onCheckout = { navController.navigate(Screen.Orders.route) }
            )
        }
        composable(Screen.Cashier.route) {
            CashierRoute(onBack = { navController.popBackStack() })
        }
        composable(Screen.Orders.route) {
            OrderRoute(onBack = { navController.popBackStack() })
        }
        composable(Screen.Transaksi.route) {
            TransaksiRoute(onBack = { navController.popBackStack() })
        }
        composable(Screen.HasilPancing.route) {
            HasilPancingRoute(onBack = { navController.popBackStack() })
        }
    }
}
