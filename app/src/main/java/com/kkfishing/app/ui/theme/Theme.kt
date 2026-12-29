package com.kkfishing.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Warna mengikuti referensi desain: latar terang netral, kartu putih, aksen teal.
private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = OnTealPrimary,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = OnTealPrimaryContainer,
    secondary = SunsetAmber,
    onSecondary = OnSunsetAmber,
    secondaryContainer = SunsetAmberContainer,
    onSecondaryContainer = OnSunsetAmberContainer,
    tertiary = GrassGreen,
    onTertiary = OnGrassGreen,
    tertiaryContainer = GrassGreenContainer,
    onTertiaryContainer = OnGrassGreenContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = ErrorRed,
    onError = OnErrorRed,
    errorContainer = ErrorRedContainer,
    onErrorContainer = OnErrorRedContainer
)

// Mode gelap tetap didukung (SRS 4.1) dengan aksen teal yang sama.
private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = OnTealPrimaryDark,
    primaryContainer = TealPrimaryContainerDark,
    onPrimaryContainer = OnTealPrimaryContainerDark,
    secondary = SunsetAmberDark,
    onSecondary = OnSunsetAmberDark,
    secondaryContainer = SunsetAmberContainerDark,
    onSecondaryContainer = OnSunsetAmberContainerDark,
    tertiary = GrassGreenDark,
    onTertiary = OnGrassGreenDark,
    tertiaryContainer = GrassGreenContainerDark,
    onTertiaryContainer = OnGrassGreenContainerDark,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = ErrorRedDark,
    onError = OnErrorRedDark,
    errorContainer = ErrorRedContainerDark,
    onErrorContainer = OnErrorRedContainerDark
)

// Sudut kartu mengikuti referensi (rounded ~16dp; chip/pill 8-12dp).
private val KKFishingShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KKFishingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Dynamic color sengaja dimatikan supaya warna brand KK Fishing konsisten
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KKFishingShapes,
        content = content
    )
}
