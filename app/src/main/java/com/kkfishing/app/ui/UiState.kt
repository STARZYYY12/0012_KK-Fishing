package com.kkfishing.app.ui

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

// State standar semua layar (Loading / Success / Empty / Error).
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data object Empty : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
}

// Ubah exception jaringan/HTTP menjadi pesan yang bisa dibaca pengguna.
fun Throwable.pesanRamah(): String = when (this) {
    is com.kkfishing.app.data.remote.ApiException -> message
    is UnknownHostException -> "Tidak bisa terhubung ke server. Pastikan backend jalan di 10.0.2.2:3000."
    is SocketTimeoutException -> "Koneksi ke server timeout. Coba lagi."
    is IOException -> "Jaringan bermasalah: ${message ?: "tidak diketahui"}."
    is HttpException -> when (code()) {
        401 -> "Sesi berakhir. Silakan login ulang."
        403 -> "Akses ditolak untuk peran akun ini."
        404 -> "Data tidak ditemukan."
        else -> "Server menolak permintaan (HTTP ${code()})."
    }
    is IllegalStateException -> message ?: "Permintaan gagal."
    else -> message ?: "Terjadi kesalahan tidak terduga."
}
