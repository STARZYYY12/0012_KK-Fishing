package com.kkfishing.app.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kkfishing.app.core.ServiceLocator
import com.kkfishing.app.data.model.DashboardRingkasan
import com.kkfishing.app.data.model.LaporanPendapatan
import com.kkfishing.app.data.repository.LaporanRepository
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.pesanRamah
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class DashboardFilter(
    val dari: String,
    val sampai: String,
    val grup: String = "hari",
    val metodeBayar: String? = null
)

data class DashboardUi(
    val ringkasan: DashboardRingkasan,
    val laporan: LaporanPendapatan
)

// Fase 3: dashboard & laporan pendapatan (ADMIN).
// Pendapatan dihitung server dari transaksi LUNAS pada dibayar_pada.
class DashboardViewModel(
    private val repository: LaporanRepository = ServiceLocator.laporanRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<DashboardUi>>(UiState.Loading)
    val state: StateFlow<UiState<DashboardUi>> = _state.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    var filter: DashboardFilter = defaultFilter()
        private set

    init {
        muat()
    }

    fun muat() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                // Dashboard + laporan diambil paralel supaya layar cepat terbuka.
                val ringkasan = async { repository.getDashboard() }
                val laporan = async {
                    repository.getPendapatan(
                        dari = filter.dari,
                        sampai = filter.sampai,
                        grup = filter.grup,
                        metodeBayar = filter.metodeBayar
                    )
                }
                _state.value = UiState.Success(DashboardUi(ringkasan.await(), laporan.await()))
            } catch (e: Exception) {
                _state.value = UiState.Error(e.pesanRamah())
            }
        }
    }

    fun terapkanFilter(dari: String, sampai: String, grup: String, metodeBayar: String?) {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dari) || !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(sampai)) {
            _pesan.value = "Tanggal harus format YYYY-MM-DD"
            return
        }
        if (dari > sampai) {
            _pesan.value = "Tanggal awal tidak boleh setelah tanggal akhir"
            return
        }
        filter = DashboardFilter(dari, sampai, grup, metodeBayar)
        muat()
    }

    fun bersihkanPesan() {
        _pesan.value = null
    }

    companion object {
        // Default: awal bulan berjalan s/d hari ini (zona Asia/Jakarta).
        fun defaultFilter(): DashboardFilter {
            val zona = TimeZone.getTimeZone("Asia/Jakarta")
            val kalender = Calendar.getInstance(zona)
            val tahun = kalender.get(Calendar.YEAR)
            val bulan = kalender.get(Calendar.MONTH) + 1
            val hari = kalender.get(Calendar.DAY_OF_MONTH)
            val dua = { n: Int -> if (n < 10) "0$n" else "$n" }
            return DashboardFilter(
                dari = "$tahun-${dua(bulan)}-01",
                sampai = "$tahun-${dua(bulan)}-${dua(hari)}"
            )
        }
    }
}
