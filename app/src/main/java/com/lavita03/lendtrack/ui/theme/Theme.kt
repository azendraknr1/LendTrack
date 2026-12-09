package com.lavita03.lendtrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.lavita03.lendtrack.data.LoanStatus

// Warna sesuai Design Guidelines di PRD
val Teal = Color(0xFF00897B)
val TealLight = Color(0xFF4DB6AC)
val LightGrey = Color(0xFFF5F5F5)

val StatusBlue = Color(0xFF1E88E5)   // Dipinjam
val StatusRed = Color(0xFFE53935)    // Terlambat
val StatusGreen = Color(0xFF43A047)  // Dikembalikan

/** Warna untuk setiap status. */
fun statusColor(status: LoanStatus): Color = when (status) {
    LoanStatus.DIPINJAM -> StatusBlue
    LoanStatus.TERLAMBAT -> StatusRed
    LoanStatus.DIKEMBALIKAN -> StatusGreen
}

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = TealLight,
    onSecondary = Color.White,
    background = LightGrey,
    surface = Color.White,
    surfaceVariant = Color(0xFFE0F2F1)
)

// Bonus: Mode Gelap otomatis mengikuti pengaturan HP
private val DarkColors = darkColorScheme(
    primary = TealLight,
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF00504A),
    onPrimaryContainer = Color(0xFFB2DFDB),
    secondary = TealLight
)

@Composable
fun LendTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
