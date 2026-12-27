package com.kkfishing.app.presentation.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.Pesanan
import com.kkfishing.app.data.repository.PesananRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Layar Kasir: proses pesanan (PENDING -> DITERIMA -> DIPROSES -> SIAP_DIANTAR -> SELESAI)
// dan batalkan pesanan sebelum DIPROSES (stok dikembalikan server).
class CashierViewModel(
    private val pesananRepository: PesananRepository = ServiceLocator.pesananRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Pesanan>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Pesanan>>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val data = pesananRepository.getPesanan()
                _state.value = if (data.isEmpty()) UiState.Empty else UiState.Success(data)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun ubahStatus(pesananId: Int, status: String) {
        viewModelScope.launch {
            try {
                pesananRepository.updateStatus(pesananId, status)
                _pesan.value = "Status pesanan diubah ke $status"
                muat()
            } catch (e: Exception) {
                _pesan.value = e.pesanRamah()
            }
        }
    }

    // Hanya KASIR (backend menolak role lain) dan hanya untuk status PENDING/DITERIMA.
    fun batalkan(pesananId: Int) {
        viewModelScope.launch {
            try {
                pesananRepository.batalPesanan(pesananId)
                _pesan.value = "Pesanan dibatalkan, stok dikembalikan"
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
