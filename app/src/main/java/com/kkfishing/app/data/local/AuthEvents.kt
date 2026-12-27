package com.kkfishing.app.data.local

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// Sinyal global: sesi tidak bisa dipulihkan lagi (refresh token gagal) -> paksa ke Login.
object AuthEvents {
    private val _sesiBerakhir = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sesiBerakhir: SharedFlow<Unit> = _sesiBerakhir.asSharedFlow()

    fun kirimSesiBerakhir() {
        _sesiBerakhir.tryEmit(Unit)
    }
}
