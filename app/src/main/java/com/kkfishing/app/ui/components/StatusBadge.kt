package com.kkfishing.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kkfishing.app.ui.theme.BookingBlue
import com.kkfishing.app.ui.theme.MaintenanceSlate

// Badge status: pill kecil berwarna sesuai makna (Disetujui=hijau, Pending=amber,
// Berlangsung=biru, Selesai=slate, Dibatalkan=merah).
@Composable
fun StatusBadge(status: String?, modifier: Modifier = Modifier) {
    val teks = when (status) {
        null, "" -> "-"
        else -> status.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
    }
    val (latar, isi) = warnaStatus(status)
    Text(
        text = teks,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = isi,
        modifier = modifier
            .background(latar, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

private fun warnaStatus(status: String?): Pair<Color, Color> = when (status) {
    "DISETUJUI" -> Color(0xFFF0FDF4) to Color(0xFF15803D)
    "BERLANGSUNG" -> Color(0xFFEFF6FF) to BookingBlue
    "PENDING" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
    "SELESAI" -> Color(0xFFF1F5F9) to MaintenanceSlate
    "DIBATALKAN" -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
    "LUNAS" -> Color(0xFFF0FDF4) to Color(0xFF15803D)
    "BELUM_LUNAS" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
    else -> Color(0xFFF1F5F9) to MaintenanceSlate
}
