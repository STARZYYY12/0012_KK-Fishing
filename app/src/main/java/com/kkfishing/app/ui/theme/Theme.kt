package com.kkfishing.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = OceanBlue,
    onPrimary = OnOceanBlue,
    primaryContainer = OceanBlueContainer,
    onPrimaryContainer = OnOceanBlueContainer,
    secondary = SunsetOrange,
    onSecondary = OnSunsetOrange,
    secondaryContainer = SunsetOrangeContainer,
    onSecondaryContainer = OnSunsetOrangeContainer,
    tertiary = ReedGreen,
    onTertiary = OnReedGreen,
    tertiaryContainer = ReedGreenContainer,
    onTertiaryContainer = OnReedGreenContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = ErrorRed,
    onError = OnErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = OceanBluePale,
    onPrimary = OnOceanBluePale,
    primaryContainer = OceanBlueDarkContainer,
    onPrimaryContainer = OnOceanBlueDarkContainer,
    secondary = SunsetOrangePale,
    onSecondary = OnSunsetOrangePale,
    secondaryContainer = SunsetOrangeDarkContainer,
    onSecondaryContainer = OnSunsetOrangeDarkContainer,
    tertiary = ReedGreenPale,
    onTertiary = OnReedGreenPale,
    tertiaryContainer = ReedGreenDarkContainer,
    onTertiaryContainer = OnReedGreenDarkContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = ErrorRedPale,
    onError = OnErrorRedPale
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
        content = content
    )
}