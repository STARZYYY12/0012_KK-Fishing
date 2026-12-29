package com.kkfishing.app.ui

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

// Format rupiah Indonesia: pemisah ribuan titik, tanpa desimal, tanpa spasi setelah "Rp".
// Contoh: 100000 -> "Rp100.000", 35000.0 -> "Rp35.000".
object Rupiah {

    private val format by lazy {
        val simbol = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        DecimalFormat("#,##0", simbol)
    }

    fun format(nilai: Number?): String {
        val angka = nilai?.toDouble() ?: 0.0
        val bulat = Math.round(angka)
        return "Rp" + format.format(bulat)
    }
}
