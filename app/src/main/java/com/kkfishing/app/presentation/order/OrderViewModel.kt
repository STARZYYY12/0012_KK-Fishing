package com.kkfishing.app.presentation.order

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

// Daftar pesanan (customer: miliknya; admin: semua). Aksi ubah status ada di layar Kasir.
class OrderViewModel(
    private val pesananRepository: PesananRepository = ServiceLocator.pesananRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Pesanan>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Pesanan>>> = _state.asStateFlow()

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
}
