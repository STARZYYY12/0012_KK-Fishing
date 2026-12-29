package com.kkfishing.app.data.model

// Jadwal sesi mancing yang ditentukan ADMIN untuk satu kolam.
// Contoh: Sesi 1 14:00-17:00 dan Sesi 2 20:00-23:00 (berlaku setiap hari).
data class SesiKolam(
    val id: Int,
    val kolamId: Int,
    val nama: String,
    val jamMulai: String,
    val jamSelesai: String,
    val isAktif: Boolean = true,
    // Kuota peserta; null berarti memakai kolam.kapasitas.
    val kuota: Int? = null
)
