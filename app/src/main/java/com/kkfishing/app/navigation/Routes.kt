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
    var pesan by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    var filterStatus by remember { mutableStateOf<String?>(null) }
    var filterMetode by remember { mutableStateOf<String?>(null) }
    var filterDari by remember { mutableStateOf<String?>(null) }
    var filterSampai by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(refresh, filterStatus, filterMetode, filterDari, filterSampai) {
        runCatching { repo.getTransaksi(filterStatus, filterMetode, filterDari, filterSampai) }
            .onSuccess {
                list = it
                pesan = null
            }
            .onFailure { pesan = "Gagal memuat transaksi: ${it.message}" }
    }

    TransaksiScreen(
        transaksiList = list,
        pesan = pesan,
        onRefresh = { refresh++ },
        onTerapkanFilter = { status, metode, dari, sampai ->
            filterStatus = status
            filterMetode = metode
            filterDari = dari
            filterSampai = sampai
        },
        onTandaiLunas = { id ->
            scope.launch {
                runCatching { repo.updateStatus(id, "LUNAS") }
                    .onSuccess {
                        pesan = "Transaksi ${it.kode ?: it.id} ditandai LUNAS"
                        refresh++
                    }
                    .onFailure { pesan = "Gagal tandai lunas: ${it.message}" }
            }
        },
        onCreateTransaksi = { pesananId, bookingId, metode ->
            scope.launch {
                runCatching { repo.createTransaksi(pesananId, bookingId, metode) }
                    .onSuccess {
                        pesan = "Transaksi tercatat: ${it.kode ?: it.id} (Rp ${it.totalBayar})"
                        refresh++
                    }
                    .onFailure { pesan = "Gagal mencatat transaksi: ${it.message}" }
            }
        },
        onBack = onBack
    )
}
