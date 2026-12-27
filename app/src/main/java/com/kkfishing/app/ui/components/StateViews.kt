package com.kkfishing.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kkfishing.app.ui.UiState
import kotlinx.coroutines.delay

// Render standar UiState: Loading, Error (+ coba lagi), Empty, Success.
@Composable
fun <T> WhenState(
    state: UiState<T>,
    onRetry: () -> Unit,
    pesanKosong: String = "Belum ada data",
    content: @Composable (T) -> Unit
) {
    when (state) {
        is UiState.Loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is UiState.Error -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "⚠ ${state.message}",
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedButton(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
                Text("Coba lagi")
            }
        }

        is UiState.Empty -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(pesanKosong, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
        }

        is UiState.Success -> content(state.data)
    }
}

// Menampilkan pesan hasil aksi (sukses/gagal) selama beberapa detik.
@Composable
fun PesanBar(pesan: String?, modifier: Modifier = Modifier) {
    if (pesan == null) return
    Text(
        text = pesan,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

// Bersihkan pesan otomatis supaya tidak menumpuk.
@Composable
fun AutoHapusPesan(pesan: String?, onHapus: () -> Unit, setelahMs: Long = 3000) {
    LaunchedEffect(pesan) {
        if (pesan != null) {
            delay(setelahMs)
            onHapus()
        }
    }
}
