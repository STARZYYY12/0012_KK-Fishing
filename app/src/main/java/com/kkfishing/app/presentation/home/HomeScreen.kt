package com.kkfishing.app.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.data.model.Booking
import com.kkfishing.app.data.model.Kolam
import com.kkfishing.app.ui.Rupiah
import com.kkfishing.app.ui.WaktuTampil
import com.kkfishing.app.ui.components.StatusBadge
import com.kkfishing.app.ui.components.TanggalUtil

// Beranda: tampilan kartu per role (Customer / Kasir / Admin) dengan bottom navigation.
// Gaya mengikuti referensi desain: latar netral, kartu putih rounded, aksen teal.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onBookingClick: () -> Unit,
    onBookingKelolaClick: () -> Unit,
    onKolamClick: () -> Unit,
    onStafClick: () -> Unit,
    onCanteenClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCashierClick: () -> Unit,
    onTransaksiClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onKategoriClick: () -> Unit,
    onProdukClick: () -> Unit,
    onProfilClick: () -> Unit,
    onLogoutSelesai: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val data by viewModel.data.collectAsStateWithLifecycle()
    val memuat by viewModel.memuat.collectAsStateWithLifecycle()
    val galat by viewModel.galat.collectAsStateWithLifecycle()
    val logoutSelesai by viewModel.logoutSelesai.collectAsStateWithLifecycle()

    LaunchedEffect(logoutSelesai) {
        if (logoutSelesai) onLogoutSelesai()
    }

    val role = user?.role
    val isCustomer = role == "CUSTOMER"
    val isKasir = role == "KASIR"
    val isAdmin = role == "ADMIN"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("KK Fishing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            when {
                                isAdmin -> "Dashboard Admin"
                                isKasir -> "Dashboard Kasir"
                                else -> "Pemancingan & Kantin"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Ikon profil di ujung kanan atas: satu-satunya jalan ke layar Profil.
                    IconButton(onClick = onProfilClick) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Profil saya",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (role != null) {
                HomeBottomBar(
                    role = role,
                    onHome = { },
                    onBooking = if (isCustomer) onBookingClick else onBookingKelolaClick,
                    onCanteen = onCanteenClick,
                    onOrders = onOrdersClick,
                    onCashier = onCashierClick,
                    onDashboard = onDashboardClick
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Salam + tanggal hari ini (gaya header referensi desain)
            Column {
                Text(
                    "Halo, ${user?.name ?: "User"}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    TanggalUtil.formatIndonesia(TanggalUtil.hariIni()) + " · ${role ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (memuat) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            galat?.let { pesan ->
                KartuGaris {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            pesan,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        TextButton(onClick = viewModel::segarkan) { Text("Coba lagi") }
                    }
                }
            }

            if (isCustomer) {
                BerandaCustomer(
                    data = data,
                    onPesanMakanan = onCanteenClick,
                    onBookingClick = onBookingClick,
                    onPesananClick = onOrdersClick
                )
            }

            if (isAdmin) {
                BerandaAdmin(
                    data = data,
                    onDashboardClick = onDashboardClick,
                    onBookingClick = onBookingKelolaClick,
                    onKategoriClick = onKategoriClick,
                    onKolamClick = onKolamClick,
                    onProdukClick = onProdukClick,
                    onStafClick = onStafClick,
                    onBookingKelolaClick = onBookingKelolaClick,
                    onTransaksiClick = onTransaksiClick,
                    onCanteenClick = onCanteenClick,
                    onOrdersClick = onOrdersClick,
                    onCashierClick = onCashierClick,
                    onSegarkan = viewModel::segarkan
                )
            }

            if (isKasir) {
                BerandaKasir(
                    data = data,
                    onCashierClick = onCashierClick,
                    onOrdersClick = onOrdersClick,
                    onCanteenClick = onCanteenClick,
                    onBookingKelolaClick = onBookingKelolaClick,
                    onTransaksiClick = onTransaksiClick
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(onClick = { viewModel.logout() }, modifier = Modifier.fillMaxWidth()) {
                Text("Keluar")
            }
        }
    }
}

// ---------------- Customer ----------------

@Composable
private fun BerandaCustomer(
    data: HomeData,
    onPesanMakanan: () -> Unit,
    onBookingClick: () -> Unit,
    onPesananClick: () -> Unit
) {
    val booking = data.bookingAktif
    if (booking != null) {
        KartuBookingAktif(booking, onPesanMakanan, onBookingClick)
    } else {
        KartuGaris {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Belum ada booking aktif", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "Pilih kolam dan sesi mancing favoritmu hari ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onBookingClick, modifier = Modifier.fillMaxWidth()) { Text("Booking kolam") }
            }
        }
    }

    // Aksi cepat
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TileMenu(
            ikon = Icons.Filled.ShoppingCart,
            judul = "Kantin",
            keterangan = "Pesan makanan & minuman",
            onClick = onPesanMakanan,
            modifier = Modifier.weight(1f)
        )
        TileMenu(
            ikon = Icons.Filled.List,
            judul = "Pesanan Saya",
            keterangan = "Status pesanan kantin",
            onClick = onPesananClick,
            modifier = Modifier.weight(1f)
        )
    }

    JudulBagian("KOLAM")
    if (data.kolam.isEmpty()) {
        Text(
            "Belum ada kolam yang bisa dipesan. Coba muat ulang.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        data.kolam.forEach { kolam -> KartuKolam(kolam, onBookingClick) }
    }

    Button(onClick = onBookingClick, modifier = Modifier.fillMaxWidth()) { Text("Booking kolam baru") }
}

@Composable
private fun KartuBookingAktif(booking: Booking, onPesanMakanan: () -> Unit, onLihatBooking: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Booking aktif",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(booking.status)
            }
            Text(
                booking.kolamNama ?: "Kolam #${booking.kolamId}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                buildString {
                    booking.sesiNama?.let { append(it).append(" · ") }
                    append(TanggalUtil.formatIndonesia(booking.tanggal))
                    if (!booking.jamMulai.isNullOrBlank()) {
                        append(" · ")
                        append(WaktuTampil.jam(booking.jamMulai))
                        if (!booking.jamSelesai.isNullOrBlank()) {
                            append("–")
                            append(WaktuTampil.jam(booking.jamSelesai))
                        }
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${booking.kode ?: "Booking #${booking.id}"} · ${Rupiah.format(booking.totalHarga)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onPesanMakanan, modifier = Modifier.weight(1f)) { Text("Pesan makanan") }
                OutlinedButton(onClick = onLihatBooking, modifier = Modifier.weight(1f)) { Text("Detail") }
            }
        }
    }
}

@Composable
private fun KartuKolam(kolam: Kolam, onBookingClick: () -> Unit) {
    val kiloan = kolam.sistem == "KILOAN"
    KartuGaris(onClick = onBookingClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(kolam.nama, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    if (kiloan) {
                        "Buka ${WaktuTampil.jam(kolam.jamBuka)} sampai ${WaktuTampil.jam(kolam.jamTutup)} · bayar setelah ditimbang"
                    } else {
                        "${kolam.jenisIkan ?: "Ikan"} · ${kolam.kapasitas} lapak · ${kolam.durasiJam} jam per sesi"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    Rupiah.format(kolam.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    if (kiloan) "per kg" else "per sesi",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ---------------- Admin ----------------

@Composable
private fun BerandaAdmin(
    data: HomeData,
    onDashboardClick: () -> Unit,
    onBookingClick: () -> Unit,
    onKategoriClick: () -> Unit,
    onKolamClick: () -> Unit,
    onProdukClick: () -> Unit,
    onStafClick: () -> Unit,
    onTransaksiClick: () -> Unit,
    onCanteenClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCashierClick: () -> Unit,
    onSegarkan: () -> Unit
) {
    val r = data.ringkasan

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KartuStatistik(
            judul = "Pendapatan hari ini",
            nilai = Rupiah.format(r?.pendapatanHariIni ?: 0.0),
            keterangan = "${r?.transaksiLunasHariIni ?: 0} transaksi lunas",
            modifier = Modifier.weight(1f)
        )
        KartuStatistik(
            judul = "Booking menunggu",
            nilai = "${r?.bookingMenungguPersetujuan ?: 0}",
            keterangan = "perlu disetujui",
            modifier = Modifier.weight(1f)
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KartuStatistik(
            judul = "Pesanan berjalan",
            nilai = "${r?.pesananBerjalan ?: 0}",
            keterangan = "diproses kasir",
            modifier = Modifier.weight(1f)
        )
        KartuStatistik(
            judul = "Belum lunas",
            nilai = Rupiah.format(r?.nominalBelumLunas ?: 0.0),
            keterangan = "${r?.transaksiBelumLunas ?: 0} transaksi",
            modifier = Modifier.weight(1f)
        )
    }
    KartuGaris {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Ringkasan operasional", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "${r?.jumlahKolam ?: 0} kolam · ${r?.jumlahProduk ?: 0} produk · ${r?.jumlahStafAktif ?: 0} staf aktif",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onSegarkan) {
                Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
            }
        }
    }

    JudulBagian("MENU CEPAT")
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TileMenu(Icons.Filled.Star, "Dashboard & Laporan", "Pendapatan & grafik", onDashboardClick, Modifier.weight(1f))
        TileMenu(Icons.Filled.DateRange, "Daftar Booking", "Lihat saja (kasir yang memproses)", onBookingClick, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TileMenu(Icons.Filled.Build, "Kelola Kolam", "Tarif, lapak, sesi", onKolamClick, Modifier.weight(1f))
        TileMenu(Icons.Filled.List, "Kategori", "Kategori kantin", onKategoriClick, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TileMenu(Icons.Filled.ShoppingCart, "Kelola Produk", "Menu kantin & foto", onProdukClick, Modifier.weight(1f))
        TileMenu(Icons.Filled.Person, "Akun Staf", "Admin & kasir", onStafClick, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TileMenu(Icons.Filled.List, "Pesanan", "Lihat semua pesanan", onCashierClick, Modifier.weight(1f))
        TileMenu(Icons.Filled.ShoppingCart, "Kantin", "Lihat menu", onCanteenClick, Modifier.weight(1f))
    }
}

// ---------------- Kasir ----------------

@Composable
private fun BerandaKasir(
    data: HomeData,
    onCashierClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCanteenClick: () -> Unit,
    onBookingKelolaClick: () -> Unit,
    onTransaksiClick: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KartuStatistik(
            judul = "Menunggu diproses",
            nilai = "${data.pesananMenunggu}",
            keterangan = "pesanan masuk",
            modifier = Modifier.weight(1f)
        )
        KartuStatistik(
            judul = "Sedang berjalan",
            nilai = "${data.pesananBerjalan}",
            keterangan = "diproses / diantar",
            modifier = Modifier.weight(1f)
        )
    }

    JudulBagian("MENU CEPAT")
    TileMenu(
        Icons.Filled.List,
        "Pesanan Masuk",
        "Terima, proses, antar, atau batalkan pesanan",
        onCashierClick,
        Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TileMenu(Icons.Filled.DateRange, "Booking", "Setujui, mulai, selesai + terima bayar", onBookingKelolaClick, Modifier.weight(1f))
        TileMenu(Icons.Filled.CheckCircle, "Transaksi", "Tandai lunas & bukti transfer", onTransaksiClick, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TileMenu(Icons.Filled.List, "Daftar Pesanan", "Semua pesanan", onOrdersClick, Modifier.weight(1f))
        TileMenu(Icons.Filled.ShoppingCart, "Kantin", "Lihat menu", onCanteenClick, Modifier.weight(1f))
    }
}

// ---------------- Komponen bersama ----------------

@Composable
private fun JudulBagian(teks: String) {
    Text(
        teks,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun KartuGaris(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    isi: @Composable ColumnScope.() -> Unit
) {
    val bentuk = RoundedCornerShape(16.dp)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, bentuk)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = bentuk,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), content = isi)
    }
}

@Composable
private fun KartuStatistik(
    judul: String,
    nilai: String,
    keterangan: String?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                judul,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                nilai,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (keterangan != null) {
                Text(
                    keterangan,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TileMenu(
    ikon: ImageVector,
    judul: String,
    keterangan: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
            Text(judul, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                keterangan,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeBottomBar(
    role: String,
    onHome: () -> Unit,
    onBooking: () -> Unit,
    onCanteen: () -> Unit,
    onOrders: () -> Unit,
    onCashier: () -> Unit,
    onDashboard: () -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
            selected = true,
            onClick = onHome,
            icon = { Icon(Icons.Filled.Home, contentDescription = "Beranda") },
            label = { Text("Beranda") }
        )
        when (role) {
            "ADMIN" -> {
                NavigationBarItem(false, onBooking, { Icon(Icons.Filled.DateRange, contentDescription = null) }, label = { Text("Booking") })
                NavigationBarItem(false, onOrders, { Icon(Icons.Filled.List, contentDescription = null) }, label = { Text("Pesanan") })
                NavigationBarItem(false, onDashboard, { Icon(Icons.Filled.Star, contentDescription = null) }, label = { Text("Laporan") })
            }

            "KASIR" -> {
                NavigationBarItem(false, onBooking, { Icon(Icons.Filled.DateRange, contentDescription = null) }, label = { Text("Booking") })
                NavigationBarItem(false, onCashier, { Icon(Icons.Filled.List, contentDescription = null) }, label = { Text("Pesanan") })
                NavigationBarItem(false, onOrders, { Icon(Icons.Filled.CheckCircle, contentDescription = null) }, label = { Text("Transaksi") })
            }

            else -> {
                NavigationBarItem(false, onBooking, { Icon(Icons.Filled.DateRange, contentDescription = null) }, label = { Text("Booking") })
                NavigationBarItem(false, onCanteen, { Icon(Icons.Filled.ShoppingCart, contentDescription = null) }, label = { Text("Kantin") })
                NavigationBarItem(false, onOrders, { Icon(Icons.Filled.List, contentDescription = null) }, label = { Text("Pesanan") })
            }
        }
    }
}
