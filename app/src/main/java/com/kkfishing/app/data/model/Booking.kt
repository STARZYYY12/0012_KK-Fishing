package com.kkfishing.app.data.model

// Booking kolam. totalHarga = snapshot tarif kolam x durasi (dihitung server).
data class Booking(
    val id: Int,
    val kode: String? = null,
    val userId: Int,
    val kolamId: Int,
    val tanggal: String,
    // Sesi yang dipakai bila kolam memakai jadwal sesi (null untuk kolam kiloan/data lama).
    val sesiId: Int? = null,
    val jamMulai: String? = null,
    val jamSelesai: String? = null,
    val status: String,
    val totalHarga: Double = 0.0,
    // Diisi server pada daftar booking supaya layar tidak perlu request tambahan.
    val kolamNama: String? = null,
    val kolamSistem: String? = null,
    val customerNama: String? = null,
    // Nama sesi (Sesi 1 / Sesi 2) bila booking memakai jadwal sesi.
    val sesiNama: String? = null
)
