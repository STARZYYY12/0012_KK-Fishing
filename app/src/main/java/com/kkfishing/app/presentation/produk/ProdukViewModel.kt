package com.kkfishing.app.presentation.produk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Kategori
import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.repository.KategoriRepository
import com.kkfishing.app.data.repository.ProdukRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProdukUi(
    val produk: List<ProdukKantin> = emptyList(),
    val kategori: List<Kategori> = emptyList()
)

// Kelola produk kantin + foto produk (ADMIN). Foto maksimal 2 MB (validasi backend juga).
class ProdukViewModel(
    private val repository: ProdukRepository = ServiceLocator.produkRepository,
    private val kategoriRepository: KategoriRepository = ServiceLocator.kategoriRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<ProdukUi>>(UiState.Loading)
    val state: StateFlow<UiState<ProdukUi>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val produk = repository.getProduk()
                val kategori = kategoriRepository.getKategori()
                _state.value = if (produk.isEmpty()) UiState.Empty else UiState.Success(ProdukUi(produk, kategori))
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun simpan(
        id: Int?,
        kode: String?,
        nama: String,
        kategoriId: Int,
        harga: Double,
        stok: Int,
        isAktif: Boolean
    ) {
        if (nama.isBlank()) {
            _pesan.value = "Nama produk wajib diisi"
            return
        }
        if (kategoriId <= 0) {
            _pesan.value = "Pilih kategori dulu"
            return
        }
        if (harga <= 0) {
            _pesan.value = "Harga harus lebih dari 0"
            return
        }
        viewModelScope.launch {
            try {
                if (id == null) {
                    repository.createProduk(kode, nama.trim(), kategoriId, harga, stok, isAktif)
                    _pesan.value = "Produk ditambahkan"
                } else {
                    repository.updateProduk(id, kode, nama.trim(), kategoriId, harga, stok, isAktif)
                    _pesan.value = "Produk diperbarui"
                }
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteProduk(id)
                _pesan.value = "Produk dihapus"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    // Foto produk dari Photo Picker: JPEG/PNG maksimal 2 MB.
    fun uploadFoto(id: Int, bytes: ByteArray?, tipe: String) {
        if (bytes == null || bytes.isEmpty()) {
            _pesan.value = "Gambar tidak terbaca"
            return
        }
        if (bytes.size > 2 * 1024 * 1024) {
            _pesan.value = "Ukuran foto maksimal 2 MB"
            return
        }
        if (tipe != "image/jpeg" && tipe != "image/png") {
            _pesan.value = "Foto harus JPEG atau PNG"
            return
        }
        viewModelScope.launch {
            try {
                val ext = if (tipe == "image/png") "png" else "jpg"
                repository.uploadFoto(id, bytes, "produk.$ext", tipe)
                _pesan.value = "Foto produk tersimpan"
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
