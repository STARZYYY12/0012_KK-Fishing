package com.kkfishing.app.data.repository

import com.google.gson.Gson
import com.kkfishing.app.data.model.Transaksi
import com.kkfishing.app.data.remote.CreateTransaksiRequest
import com.kkfishing.app.data.remote.ResponseData
import com.kkfishing.app.data.remote.TransaksiApi
import com.kkfishing.app.data.remote.UpdateTransaksiStatusRequest
import com.kkfishing.app.data.remote.partGambar
import retrofit2.Response

class TransaksiRepository(private val api: TransaksiApi) {

    private val gson = Gson()

    // Ambil pesan penolakan dari backend (mis. 403 "Akses ditolak", 400 "sudah punya transaksi").
    private fun pesanGagal(response: Response<*>): String {
        val mentah = response.errorBody()?.string()
        val pesan = runCatching {
            gson.fromJson(mentah, ResponseData::class.java)?.message
        }.getOrNull()
        return pesan ?: "Permintaan gagal (HTTP ${response.code()})"
    }

    suspend fun getTransaksi(
        status: String? = null,
        metodeBayar: String? = null,
        dari: String? = null,
        sampai: String? = null
    ): List<Transaksi> {
        val response = api.getTransaksi(
            status = status,
            metodeBayar = metodeBayar,
            dari = dari,
            sampai = sampai
        )
        if (!response.isSuccessful) throw IllegalStateException(pesanGagal(response))
        return response.body()?.data ?: emptyList()
    }

    suspend fun createTransaksi(pesananId: Int?, bookingId: Int?, metodeBayar: String, beratKg: Double? = null): Transaksi {
        val response = api.createTransaksi(
            CreateTransaksiRequest(
                pesananId = pesananId,
                bookingId = bookingId,
                metodeBayar = metodeBayar,
                beratKg = beratKg
            )
        )
        if (!response.isSuccessful) throw IllegalStateException(pesanGagal(response))
        return response.body()?.data ?: throw IllegalStateException("Respons server kosong")
    }

    suspend fun updateStatus(id: Int, status: String, metodeBayar: String? = null): Transaksi {
        val response = api.updateStatus(id, UpdateTransaksiStatusRequest(status, metodeBayar))
        if (!response.isSuccessful) throw IllegalStateException(pesanGagal(response))
        return response.body()?.data ?: throw IllegalStateException("Respons server kosong")
    }

    // Bukti bayar: hanya untuk transaksi TRANSFER (ditolak backend bila bukan).
    suspend fun uploadBukti(id: Int, bytes: ByteArray, namaFile: String, tipe: String): Transaksi {
        val response = api.uploadBukti(id, partGambar("bukti", bytes, namaFile, tipe))
        if (!response.isSuccessful) throw IllegalStateException(pesanGagal(response))
        return response.body()?.data ?: throw IllegalStateException("Respons server kosong")
    }
}
