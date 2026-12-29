package com.kkfishing.app.presentation.transaksi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Transaksi
import com.kkfishing.app.data.repository.TransaksiRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TransaksiFilter(
    val status: String? = null,
    val metodeBayar: String? = null,
    val dari: String? = null,
    val sampai: String? = null
)

// Layar transaksi (KASIR — RBAC versi 3): catat, lihat + filter, tandai LUNAS, unggah bukti TRANSFER.
// Semua akses data lewat repository; UI tidak menyentuh Retrofit.
class TransaksiViewModel(
    private val repository: TransaksiRepository = ServiceLocator.transaksiRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Transaksi>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Transaksi>>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    var filter: TransaksiFilter = TransaksiFilter()
        private set

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val data = repository.getTransaksi(
                    status = filter.status,
                    metodeBayar = filter.metodeBayar,
                    dari = filter.dari,
                    sampai = filter.sampai
                )
                _state.value = if (data.isEmpty()) UiState.Empty else UiState.Success(data)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun terapkanFilter(status: String?, metodeBayar: String?, dari: String?, sampai: String?) {
        filter = TransaksiFilter(status, metodeBayar, dari, sampai)
        muat()
    }

    // beratKg hanya dipakai untuk booking kolam KILOAN (total = berat x harga per kg, dihitung server).
    fun catat(pesananId: Int?, bookingId: Int?, metodeBayar: String, beratKg: Double? = null) {
        if (beratKg != null && (!beratKg.isFinite() || beratKg <= 0)) {
            _pesan.value = "Berat harus lebih besar dari 0"
            return
        }
        viewModelScope.launch {
            try {
                val trx = repository.createTransaksi(pesananId, bookingId, metodeBayar, beratKg)
                val berat = trx.beratKg?.let { " · berat ${it} kg" } ?: ""
                _pesan.value = "Transaksi ${trx.kode ?: trx.id} tercatat (${com.kkfishing.app.ui.Rupiah.format(trx.totalBayar)}$berat)"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    // RBAC versi 3: kasir menerima uang, jadi metode pembayaran wajib saat pelunasan.
    fun tandaiLunas(id: Int, metodeBayar: String) {
        if (metodeBayar != "TUNAI" && metodeBayar != "TRANSFER") {
            _pesan.value = "Metode pembayaran harus TUNAI atau TRANSFER"
            return
        }
        viewModelScope.launch {
            try {
                val trx = repository.updateStatus(id, "LUNAS", metodeBayar)
                _pesan.value = "Transaksi ${trx.kode ?: trx.id} ditandai LUNAS ($metodeBayar)"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    // Bukti bayar dari Photo Picker (khusus TRANSFER, JPEG/PNG maks 2 MB).
    fun unggahBukti(id: Int, bytes: ByteArray?, tipe: String) {
        if (bytes == null || bytes.isEmpty()) {
            _pesan.value = "Gambar tidak terbaca"
            return
        }
        if (bytes.size > 2 * 1024 * 1024) {
            _pesan.value = "Ukuran bukti maksimal 2 MB"
            return
        }
        if (tipe != "image/jpeg" && tipe != "image/png") {
            _pesan.value = "Bukti harus JPEG atau PNG"
            return
        }
        viewModelScope.launch {
            try {
                val nama = if (tipe == "image/png") "bukti.png" else "bukti.jpg"
                repository.uploadBukti(id, bytes, nama, tipe)
                _pesan.value = "Bukti bayar tersimpan"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun bersihkanPesan() {
        _pesan.value = null
    }
}
