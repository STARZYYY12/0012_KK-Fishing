package com.kkfishing.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.kkfishing.app.data.model.Pesanan
import com.kkfishing.app.data.model.Transaksi
import com.kkfishing.app.data.remote.ApiClient
import com.kkfishing.app.data.remote.PesananApi
import com.kkfishing.app.data.remote.TransaksiApi
import com.kkfishing.app.data.repository.PesananRepository
import com.kkfishing.app.data.repository.TransaksiRepository
import com.kkfishing.app.presentation.cashier.CashierScreen
import com.kkfishing.app.presentation.canteen.CanteenScreen
import com.kkfishing.app.presentation.keranjang.KeranjangScreen
import com.kkfishing.app.presentation.order.OrderScreen
import com.kkfishing.app.presentation.transaksi.TransaksiScreen
import kotlinx.coroutines.launch

@Composable
fun CanteenRoute(onBack: () -> Unit, onOpenKeranjang: () -> Unit) {
    CanteenScreen(onBack = onBack, onOpenKeranjang = onOpenKeranjang)
}

@Composable
fun KeranjangRoute(onBack: () -> Unit, onCheckout: () -> Unit) {
    KeranjangScreen(onBack = onBack, onCheckout = onCheckout)
}

@Composable
fun OrderRoute(onBack: () -> Unit) {
    val repo = remember { PesananRepository(ApiClient.retrofit.create(PesananApi::class.java)) }
    var list by remember { mutableStateOf<List<Pesanan>>(emptyList()) }
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(refresh) {
        list = runCatching { repo.getPesanan() }.getOrDefault(emptyList())
    }
    // Pesanan = tampilan saja (customer lihat status, admin lihat semua). Ubah status oleh kasir di CashierScreen.
    OrderScreen(
        pesananList = list,
        onRefresh = { refresh++ }
    )
}

@Composable
fun CashierRoute(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val repo = remember { PesananRepository(ApiClient.retrofit.create(PesananApi::class.java)) }
    var list by remember { mutableStateOf<List<Pesanan>>(emptyList()) }
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(refresh) {
        list = runCatching { repo.getPesanan() }.getOrDefault(emptyList())
    }
    CashierScreen(
        pesananList = list,
        onRefresh = { refresh++ },
        onUpdateStatus = { id, status ->
            scope.launch {
                runCatching { repo.updateStatus(id, status) }
                refresh++
            }
        }
    )
}

@Composable
fun TransaksiRoute(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val repo = remember { TransaksiRepository(ApiClient.retrofit.create(TransaksiApi::class.java)) }
    var list by remember { mutableStateOf<List<Transaksi>>(emptyList()) }
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(refresh) {
        list = runCatching { repo.getTransaksi() }.getOrDefault(emptyList())
    }
    TransaksiScreen(
        transaksiList = list,
        onRefresh = { refresh++ },
        onCreateTransaksi = { pesananId, metode, status, total, tgl ->
            scope.launch {
                runCatching { repo.createTransaksi(pesananId, metode, status, total, tgl) }
                refresh++
            }
        }
    )
}
