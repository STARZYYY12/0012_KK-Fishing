package com.kkfishing.app.data.model

// Akun staf (Kasir/Admin) untuk layar manajemen akun.
data class StafAkun(
    val id: Int,
    val kode: String? = null,
    val name: String,
    val email: String,
    val role: String,
    val isActive: Boolean = true
)
