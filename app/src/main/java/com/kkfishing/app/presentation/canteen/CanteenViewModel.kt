package com.kkfishing.app.presentation.canteen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Kategori
import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.repository.KategoriRepository
import com.kkfishing.app.data.repository.KeranjangRepository
import com.kkfishing.app.data.repository.ProdukRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CanteenUi(
    val kategori: List<Kategori> = emptyList(),
    val produk: List<ProdukKantin> = emptyList()
)

class CanteenViewModel(
    private val kategoriRepository: KategoriRepository = ServiceLocator.kategoriRepository,
    private val produkRepository: ProdukRepository = ServiceLocator.produkRepository,
    private val keranjangRepository: KeranjangRepository = ServiceLocator.keranjangRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<CanteenUi>>(UiState.Loading)
    val state: StateFlow<UiState<CanteenUi>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    // Jumlah seluruh item di keranjang, dipakai untuk label tombol Keranjang.
    private val _jumlahKeranjang = MutableStateFlow(0)
    val jumlahKeranjang: StateFlow<Int> = _jumlahKeranjang.asStateFlow()

    // Produk yang request-nya sedang berjalan (tombol menampilkan spinner).
    private val _sedangMenambah = MutableStateFlow<Int?>(null)
    val sedangMenambah: StateFlow<Int?> = _sedangMenambah.asStateFlow()

    init {
        muat()
        muatKeranjang()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val kategori = kategoriRepository.getKategori()
                val produk = produkRepository.getProduk()
                _state.value = if (produk.isEmpty()) UiState.Empty else UiState.Success(CanteenUi(kategori, produk))
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun muatKeranjang() {
        viewModelScope.launch {
            runCatching { keranjangRepository.getKeranjang() }
                .onSuccess { daftar ->
                    // GET /api/keranjang belum memfilter per user di backend
                    // (celah lama, di luar cakupan hari ini), jadi disaring di sini.
                    val userId = com.kkfishing.app.data.local.Session.currentUser?.id
                    _jumlahKeranjang.value = daftar
                        .filter { it.userId == userId }
                        .sumOf { it.jumlah }
                }
        }
    }

    // Tambah 1 porsi ke keranjang; hasilnya dikonfirmasi lewat snackbar di layar.
    fun tambahKeKeranjang(produk: ProdukKantin) {
        if (_sedangMenambah.value != null) return
        if (produk.stok <= 0) {
            _pesan.value = "Stok ${produk.nama} habis"
            return
        }
        _sedangMenambah.value = produk.id
        viewModelScope.launch {
            try {
                keranjangRepository.addItem(produk.id, 1)
                muatKeranjang()
                _pesan.value = "${produk.nama} berhasil ditambahkan ke keranjang"
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            } finally {
                _sedangMenambah.value = null
            }
        }
    }

    fun bersihkanPesan() {
        _pesan.value = null
    }
}
