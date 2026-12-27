package com.kkfishing.app

import android.app.Application
import com.kkfishing.app.core.AppContextHolder
import com.kkfishing.app.data.local.TokenMemory
import com.kkfishing.app.data.local.TokenStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class KKFishingApp : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        AppContextHolder.init(this)

        // Pulihkan token dari DataStore ke memori supaya request pertama setelah
        // aplikasi dibuka sudah membawa Authorization tanpa menunggu layar Login.
        scope.launch {
            runCatching { TokenStore.get(this@KKFishingApp).muatKeMemori() }
                .onFailure { TokenMemory.clear() }
        }
    }
}
