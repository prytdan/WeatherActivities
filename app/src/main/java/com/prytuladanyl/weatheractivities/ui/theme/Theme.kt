package com.prytuladanyl.weatheractivities.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SoftBlue,
    onPrimary = NightText,
    primaryContainer = NightPanel,
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightPanel,
    onSurfaceVariant = NightMuted,
    outline = NightPanel,
    secondary = IceBlue,
    tertiary = SoftBlue,
    error = androidx.compose.ui.graphics.Color(0xFFFF6B6B)
)

private val LightColorScheme = lightColorScheme(
    primary = DeepBlue,
    onPrimary = FrostSurface,
    primaryContainer = IceBlue,
    onPrimaryContainer = DeepBlue,
    background = CloudWhite,
    onBackground = Ink,
    surface = FrostSurface,
    onSurface = Ink,
    surfaceVariant = MistSurface,
    onSurfaceVariant = Slate,
    outline = SoftStroke,
    secondary = SoftBlue,
    tertiary = DeepBlue,
    error = androidx.compose.ui.graphics.Color(0xFFD92D20)
)

@Composable
fun WeatherActivitiesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
