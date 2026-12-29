package com.kkfishing.app.ui

// Menampilkan jam gaya Indonesia: "14:00:00" -> "14.00", "08:00" -> "08.00".
object WaktuTampil {
    fun jam(nilai: String?): String {
        if (nilai.isNullOrBlank()) return "-"
        return nilai.take(5).replace(':', '.')
    }
}
