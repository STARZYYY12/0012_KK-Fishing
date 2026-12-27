package com.kkfishing.app.data.model

data class User(
    val id: Int,
    val kode: String? = null,
    val name: String,
    val email: String,
    val role: String,
    val isActive: Boolean = true
)
