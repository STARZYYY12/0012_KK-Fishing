package com.kkfishing.app.presentation.keranjang

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.KeranjangItem
import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.repository.KeranjangRepository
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

class KeranjangViewModel(
    private val keranjangRepository: KeranjangRepository = ServiceLocator.keranjangRepository,
    private val produkRepository: ProdukRepository = ServiceLocator.produkRepository,
    private val pesananRepository: PesananRepository = ServiceLocator.pesananRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<KeranjangUi>>(UiState.Loading)
    val state: StateFlow<UiState<KeranjangUi>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _pesananDibuat = MutableStateFlow<Int?>(null)
    val pesananDibuat: StateFlow<Int?> = _pesananDibuat.asStateFlow()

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

    // Buat pesanan dari seluruh item keranjang (butuh booking DISETUJUI/BERLANGSUNG).
    // nomorLapak wajib: target pengantaran 1..kapasitas kolam (divalidasi server).
    fun buatPesanan(bookingId: Int, kolamId: Int, nomorLapak: Int) {
        if (nomorLapak < 1) {
            _pesan.value = "Nomor lapak harus lebih besar dari 0"
            return
        }
        val isi = (_state.value as? UiState.Success)?.data ?: return
        val itemIds = isi.baris.map { it.item.id }
        if (itemIds.isEmpty()) return
        viewModelScope.launch {
            try {
                val pesanan = pesananRepository.createFromCart(bookingId, kolamId, nomorLapak, itemIds)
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
