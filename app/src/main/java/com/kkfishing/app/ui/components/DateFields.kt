package com.kkfishing.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Helper tanggal & jam. Sengaja memakai java.util (bukan java.time) karena
// minSdk 24 tanpa core library desugaring.
object TanggalUtil {
    private const val POLA = "yyyy-MM-dd"
    private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

    // Tanggal hari ini menurut zona waktu perangkat (untuk nilai awal form).
    fun hariIni(): String = SimpleDateFormat(POLA, Locale.US).format(Date())

    // DatePicker mengembalikan millis tengah malam UTC.
    fun keMillis(tanggal: String?): Long? {
        if (tanggal.isNullOrBlank()) return null
        return runCatching {
            SimpleDateFormat(POLA, Locale.US).apply {
                timeZone = UTC
                isLenient = false
            }.parse(tanggal.trim())?.time
        }.getOrNull()
    }

    fun dariMillis(millis: Long): String =
        SimpleDateFormat(POLA, Locale.US).apply { timeZone = UTC }.format(Date(millis))

    // "HH:mm" -> (jam, menit), null bila format salah.
    fun bacaJam(jam: String?): Pair<Int, Int>? {
        if (jam.isNullOrBlank()) return null
        val bagian = jam.trim().split(":")
        if (bagian.size != 2) return null
        val h = bagian[0].toIntOrNull() ?: return null
        val m = bagian[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h to m
    }

    fun tulisJam(jam: Int, menit: Int): String = String.format(Locale.US, "%02d:%02d", jam, menit)

    // Tambah sejumlah jam ke "HH:mm". Null bila hasilnya melewati 23:59
    // (backend menolak jam selesai yang lebih kecil / beda hari).
    fun tambahJam(jam: String?, tambahJam: Int): String? {
        val awal = bacaJam(jam) ?: return null
        if (tambahJam < 0) return null
        val total = awal.first * 60 + awal.second + tambahJam * 60
        if (total > 23 * 60 + 59) return null
        return tulisJam(total / 60, total % 60)
    }

    // "2026-12-29" -> "Sel, 29 Des 2026" (nama hari & bulan Bahasa Indonesia).
    fun formatIndonesia(tanggal: String?): String {
        val bersih = tanggal?.trim().orEmpty()
        if (bersih.isEmpty()) return "-"
        return runCatching {
            val masuk = SimpleDateFormat(POLA, Locale.US).apply {
                timeZone = UTC
                isLenient = false
            }.parse(bersih) ?: return bersih
            val keluar = SimpleDateFormat("EEE, d MMM yyyy", Locale("in", "ID")).apply {
                timeZone = UTC
            }
            keluar.format(masuk).replaceFirstChar { it.uppercase() }
        }.getOrDefault(bersih)
    }
}

// Field tanggal read-only + dialog kalender Material 3.
// Nilai yang keluar selalu format "yyyy-MM-dd" (format yang dipakai API).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanggalField(
    label: String,
    tanggal: String,
    onTanggal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tampilDialog by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = tanggal,
        onValueChange = { },
        readOnly = true,
        singleLine = true,
        label = { Text(label) },
        placeholder = { Text("Pilih tanggal") },
        trailingIcon = {
            IconButton(onClick = { tampilDialog = true }) {
                Icon(Icons.Filled.DateRange, contentDescription = "Pilih tanggal")
            }
        },
        modifier = modifier
    )

    if (tampilDialog) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = TanggalUtil.keMillis(tanggal)
        )
        DatePickerDialog(
            onDismissRequest = { tampilDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onTanggal(TanggalUtil.dariMillis(it)) }
                    tampilDialog = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialog = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

// Field jam read-only + dialog jam Material 3 (24 jam).
// Nilai yang keluar selalu format "HH:mm".
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JamField(
    label: String,
    jam: String,
    onJam: (String) -> Unit,
    modifier: Modifier = Modifier,
    jamAwal: Pair<Int, Int> = 8 to 0
) {
    var tampilDialog by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = jam,
        onValueChange = { },
        readOnly = true,
        singleLine = true,
        label = { Text(label) },
        placeholder = { Text("Pilih jam") },
        trailingIcon = {
            TextButton(onClick = { tampilDialog = true }) { Text("Pilih") }
        },
        modifier = modifier
    )

    if (tampilDialog) {
        val awal = TanggalUtil.bacaJam(jam) ?: jamAwal
        val state = rememberTimePickerState(
            initialHour = awal.first,
            initialMinute = awal.second,
            is24Hour = true
        )

        Dialog(
            onDismissRequest = { tampilDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                tonalElevation = 6.dp,
                modifier = Modifier.padding(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    TimePicker(state = state)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { tampilDialog = false }) { Text("Batal") }
                        TextButton(onClick = {
                            onJam(TanggalUtil.tulisJam(state.hour, state.minute))
                            tampilDialog = false
                        }) { Text("Pilih") }
                    }
                }
            }
        }
    }
}
