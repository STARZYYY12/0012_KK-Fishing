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

    // Tombol cepat dashboard: 7 atau 30 hari terakhir (untuk grafik batang).
    fun muatHari(hari: Int) {
        val zona = TimeZone.getTimeZone("Asia/Jakarta")
        val kalender = Calendar.getInstance(zona)
        val akhir = formatTanggal(kalender)
        kalender.add(Calendar.DAY_OF_MONTH, -(hari - 1))
        val awal = formatTanggal(kalender)
        filter = DashboardFilter(awal, akhir, grup = "hari", metodeBayar = null)
        muat()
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
        private fun dua(n: Int): String = if (n < 10) "0$n" else "$n"

        private fun formatTanggal(kalender: Calendar): String {
            val tahun = kalender.get(Calendar.YEAR)
            val bulan = kalender.get(Calendar.MONTH) + 1
            val hari = kalender.get(Calendar.DAY_OF_MONTH)
            return "$tahun-${dua(bulan)}-${dua(hari)}"
        }

        // Default dashboard: 7 hari terakhir (server juga memakai default 7 hari, maks 90).
        fun defaultFilter(): DashboardFilter {
            val kalender = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"))
            val sampai = formatTanggal(kalender)
            kalender.add(Calendar.DAY_OF_MONTH, -6)
            return DashboardFilter(dari = formatTanggal(kalender), sampai = sampai, grup = "hari")
        }
    }
}
