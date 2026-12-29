package com.kkfishing.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.AppContextHolder
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.model.Booking
import com.kkfishing.app.data.model.DashboardRingkasan
import com.kkfishing.app.data.model.Kolam
import com.kkfishing.app.data.model.User
import com.kkfishing.app.data.repository.AuthRepository
import com.kkfishing.app.data.repository.BookingRepository
import com.kkfishing.app.data.repository.KolamRepository
import com.kkfishing.app.data.repository.LaporanRepository
import com.kkfishing.app.data.repository.PesananRepository
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Data ringkas untuk beranda (isi berbeda per role).
data class HomeData(
    // Customer: booking aktif + daftar kolam yang bisa dipesan.
    val bookingAktif: Booking? = null,
    val kolam: List<Kolam> = emptyList(),
    // Admin: ringkasan dashboard (pendapatan, booking menunggu, dsb).
    val ringkasan: DashboardRingkasan? = null,
    // Kasir: jumlah pesanan yang perlu ditangani.
    val pesananMenunggu: Int = 0,
    val pesananBerjalan: Int = 0
)

// Home: user aktif, ringkasan sesuai role, dan logout.
// UI tidak pernah memanggil Retrofit/repository langsung (MVVM).
class HomeViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository(AppContextHolder.require()),
    private val bookingRepository: BookingRepository = ServiceLocator.bookingRepository,
    private val kolamRepository: KolamRepository = ServiceLocator.kolamRepository,
    private val laporanRepository: LaporanRepository = ServiceLocator.laporanRepository,
    private val pesananRepository: PesananRepository = ServiceLocator.pesananRepository
) : ViewModel() {

    private val _user = MutableStateFlow(Session.currentUser)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _data = MutableStateFlow(HomeData())
    val data: StateFlow<HomeData> = _data.asStateFlow()

    private val _memuat = MutableStateFlow(false)
    val memuat: StateFlow<Boolean> = _memuat.asStateFlow()

    private val _galat = MutableStateFlow<String?>(null)
    val galat: StateFlow<String?> = _galat.asStateFlow()

    private val _logoutSelesai = MutableStateFlow(false)
    val logoutSelesai: StateFlow<Boolean> = _logoutSelesai.asStateFlow()

    init {
        segarkan()
    }

    fun segarkan() {
        _user.value = Session.currentUser
        val role = Session.currentUser?.role ?: return
        viewModelScope.launch {
            _memuat.value = true
            _galat.value = null
            try {
                _data.value = when (role) {
                    "ADMIN" -> HomeData(ringkasan = laporanRepository.getDashboard())
                    "KASIR" -> {
                        val pesanan = runCatching { pesananRepository.getPesanan() }.getOrDefault(emptyList())
                        HomeData(
                            pesananMenunggu = pesanan.count { it.status == "PENDING" || it.status == "DITERIMA" },
                            pesananBerjalan = pesanan.count { it.status == "DIPROSES" || it.status == "SIAP_DIANTAR" }
                        )
                    }
                    else -> {
                        val kolam = runCatching { kolamRepository.getKolam() }.getOrDefault(emptyList())
                        val bookings = runCatching { bookingRepository.getBookings() }.getOrDefault(emptyList())
                        HomeData(bookingAktif = pilihBookingAktif(bookings), kolam = kolam)
                    }
                }
            } catch (e: Exception) {
                _galat.value = e.pesanRamah()
            } finally {
                _memuat.value = false
            }
        }
    }

    // Booking yang paling relevan ditampilkan: yang sedang berjalan dulu,
    // lalu yang sudah disetujui, lalu yang masih menunggu persetujuan.
    private fun pilihBookingAktif(bookings: List<Booking>): Booking? {
        val berjalan = bookings.firstOrNull { it.status == "BERLANGSUNG" }
        if (berjalan != null) return berjalan
        val disetujui = bookings.firstOrNull { it.status == "DISETUJUI" }
        if (disetujui != null) return disetujui
        return bookings.firstOrNull { it.status == "PENDING" }
    }

    fun bersihkanGalat() {
        _galat.value = null
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { authRepository.logout() }
            Session.currentUser = null
            _user.value = null
            _logoutSelesai.value = true
        }
    }
}
