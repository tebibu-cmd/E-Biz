package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = BrightCyan,
    onPrimary = SpaceDark,
    secondary = SoftCyan,
    onSecondary = IceWhite,
    tertiary = RoyalPurple,
    background = SpaceDark,
    onBackground = PaleSilver,
    surface = SlateCard,
    onSurface = IceWhite,
    error = HotPink,
    onError = IceWhite
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for premium tech boutique vibe
    dynamicColor: Boolean = false, // Use our handcrafted brand theme for consistent aesthetics
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
