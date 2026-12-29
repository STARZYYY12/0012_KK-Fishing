package com.kkfishing.app.presentation.keranjang

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Booking
import com.kkfishing.app.data.model.KeranjangItem
import com.kkfishing.app.data.model.Kolam
import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.repository.BookingRepository
import com.kkfishing.app.data.repository.KeranjangRepository
import com.kkfishing.app.data.repository.KolamRepository
import com.kkfishing.app.data.repository.PesananRepository
import com.kkfishing.app.data.repository.ProdukRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class KeranjangBaris(
    val item: KeranjangItem,
    val produk: ProdukKantin?
) {
    val subtotal: Double get() = (produk?.harga ?: 0.0) * item.jumlah
}

data class KeranjangUi(
    val baris: List<KeranjangBaris>,
    val total: Double
)

// Booking yang sudah disetujui kasir (DISETUJUI/BERLANGSUNG) + kolamnya.
// Dipakai dialog "Buat Pesanan": customer tidak lagi mengetik ID booking / ID kolam.
data class BookingPilihan(
    val booking: Booking,
    val kolam: Kolam?
) {
    val kode: String get() = booking.kode ?: "Booking #${booking.id}"
    val namaKolam: String
        get() = booking.kolamNama ?: kolam?.nama ?: "Kolam #${booking.kolamId}"
    val kapasitas: Int get() = kolam?.kapasitas ?: 0
    val sesi: String?
        get() = booking.sesiNama
            ?: listOfNotNull(booking.jamMulai, booking.jamSelesai).joinToString(" - ").ifBlank { null }
}

class KeranjangViewModel(
    private val keranjangRepository: KeranjangRepository = ServiceLocator.keranjangRepository,
    private val produkRepository: ProdukRepository = ServiceLocator.produkRepository,
    private val pesananRepository: PesananRepository = ServiceLocator.pesananRepository,
    private val bookingRepository: BookingRepository = ServiceLocator.bookingRepository,
    private val kolamRepository: KolamRepository = ServiceLocator.kolamRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<KeranjangUi>>(UiState.Loading)
    val state: StateFlow<UiState<KeranjangUi>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _pesananDibuat = MutableStateFlow<Int?>(null)
    val pesananDibuat: StateFlow<Int?> = _pesananDibuat.asStateFlow()

    // Daftar booking milik customer yang bisa dipesan (status DISETUJUI/BERLANGSUNG).
    private val _bookingAktif = MutableStateFlow<List<BookingPilihan>>(emptyList())
    val bookingAktif: StateFlow<List<BookingPilihan>> = _bookingAktif.asStateFlow()

    private val _memuatBooking = MutableStateFlow(false)
    val memuatBooking: StateFlow<Boolean> = _memuatBooking.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val item = keranjangRepository.getKeranjang()
                val produk = produkRepository.getProduk()
                val baris = item.map { i -> KeranjangBaris(i, produk.find { it.id == i.produkKantinId }) }
                _state.value = if (baris.isEmpty()) {
                    UiState.Empty
                } else {
                    UiState.Success(KeranjangUi(baris, baris.sumOf { it.subtotal }))
                }
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun ubahJumlah(itemId: Int, jumlahBaru: Int) {
        if (jumlahBaru < 1) {
            hapus(itemId)
            return
        }
        viewModelScope.launch {
            try {
                keranjangRepository.updateItem(itemId, jumlahBaru)
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun hapus(itemId: Int) {
        viewModelScope.launch {
            try {
                keranjangRepository.removeItem(itemId)
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    // Ambil booking customer yang sudah disetujui kasir + data kolamnya.
    // Customer hanya memilih booking (ID booking otomatis) dan mengisi nomor lapak.
    fun muatBookingAktif() {
        _memuatBooking.value = true
        viewModelScope.launch {
            try {
                val semuaBooking = bookingRepository.getBookings()
                val kolam = runCatching { kolamRepository.getKolam() }.getOrDefault(emptyList())
                _bookingAktif.value = semuaBooking
                    .filter { it.status == "DISETUJUI" || it.status == "BERLANGSUNG" }
                    .map { b -> BookingPilihan(b, kolam.find { it.id == b.kolamId }) }
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
                _bookingAktif.value = emptyList()
            } finally {
                _memuatBooking.value = false
            }
        }
    }

    // Buat pesanan dari seluruh item keranjang. Kolam diturunkan dari booking server;
    // nomorLapak diisi customer (lapak yang didapat sebelum sesi dimulai).
    fun buatPesanan(pilihan: BookingPilihan, nomorLapak: Int) {
        if (nomorLapak < 1) {
            _pesan.value = "Nomor lapak harus lebih besar dari 0"
            return
        }
        val kapasitas = pilihan.kapasitas
        if (kapasitas > 0 && nomorLapak > kapasitas) {
            _pesan.value = "Nomor lapak maksimal $kapasitas untuk ${pilihan.namaKolam}"
            return
        }
        val isi = (_state.value as? UiState.Success)?.data ?: return
        val itemIds = isi.baris.map { it.item.id }
        if (itemIds.isEmpty()) return
        viewModelScope.launch {
            try {
                val pesanan = pesananRepository.createFromCart(
                    bookingId = pilihan.booking.id,
                    kolamId = pilihan.booking.kolamId,
                    nomorLapak = nomorLapak,
                    itemIds = itemIds
                )
                _pesananDibuat.value = pesanan.id
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun bersihkanPesan() {
        _pesan.value = null
    }

    fun resetPesananDibuat() {
        _pesananDibuat.value = null
    }
}
