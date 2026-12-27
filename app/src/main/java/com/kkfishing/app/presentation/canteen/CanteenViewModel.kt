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

    init {
        muat()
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

    fun tambahKeKeranjang(produkKantinId: Int) {
        viewModelScope.launch {
            try {
                keranjangRepository.addItem(produkKantinId, 1)
                _pesan.value = "Ditambahkan ke keranjang"
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    fun bersihkanPesan() {
        _pesan.value = null
    }
}
