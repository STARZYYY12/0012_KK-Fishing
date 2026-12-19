package com.kkfishing.app.presentation.hasilpancing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kkfishing.app.data.model.HasilPancing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HasilPancingScreen(
    hasilList: List<HasilPancing>,
    onRefresh: () -> Unit,
    onCreateHasil: (Int, Int, Int, Double?, String, String?) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var userId by remember { mutableStateOf("") }
    var kolamId by remember { mutableStateOf("") }
    var jumlahIkan by remember { mutableStateOf("") }
    var bobotTotal by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hasil Pancing") },
                actions = {
                    TextButton(onClick = { showDialog = true }) { Text("Catat") }
                    TextButton(onClick = onRefresh) { Text("Refresh") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(hasilList) { h ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Hasil ${h.kode}", style = MaterialTheme.typography.titleMedium)
                            Text("User: ${h.userId}, Kolam: ${h.kolamId}")
                            Text("Ikan: ${h.jumlahIkan}, Bobot: ${h.bobotTotal ?: "-"} kg")
                            Text("Tanggal: ${h.tanggal}")
                            h.catatan?.let { Text("Catatan: $it") }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Catat Hasil Pancing") },
            text = {
                Column {
                    OutlinedTextField(value = userId, onValueChange = { userId = it }, label = { Text("User ID") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = kolamId, onValueChange = { kolamId = it }, label = { Text("Kolam ID") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = jumlahIkan, onValueChange = { jumlahIkan = it }, label = { Text("Jumlah Ikan") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = bobotTotal, onValueChange = { bobotTotal = it }, label = { Text("Bobot Total (kg)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = tanggal, onValueChange = { tanggal = it }, label = { Text("Tanggal (YYYY-MM-DD)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = catatan, onValueChange = { catatan = it }, label = { Text("Catatan") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    onCreateHasil(
                        userId.toIntOrNull() ?: 0,
                        kolamId.toIntOrNull() ?: 0,
                        jumlahIkan.toIntOrNull() ?: 0,
                        bobotTotal.toDoubleOrNull(),
                        tanggal,
                        catatan.ifEmpty { null }
                    )
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}
