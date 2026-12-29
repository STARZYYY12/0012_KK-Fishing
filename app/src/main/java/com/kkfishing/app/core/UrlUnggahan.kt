package com.kkfishing.app.core

// Helper URL untuk menampilkan gambar hasil upload ('/uploads/...' dari backend).
// Dipakai lapisan UI tanpa menyentuh Retrofit/repository.
object UrlUnggahan {
    fun penuh(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http")) return path
        return Konfigurasi.BASE_URL.trimEnd('/') + "/" + path.trimStart('/')
    }
}
