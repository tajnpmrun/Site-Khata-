package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val AppColorScheme = lightColorScheme(
    primary = RoyalBlue600,
    onPrimary = Color.White,
    primaryContainer = RoyalBlue50,
    onPrimaryContainer = RoyalBlue700,
    secondary = EmeraldGreen600,
    onSecondary = Color.White,
    secondaryContainer = EmeraldGreen50,
    onSecondaryContainer = EmeraldGreen600,
    tertiary = AmberGold600,
    background = SleekBg,
    surface = Color.White,
    onBackground = Slate900,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = SleekBorderMedium,
    error = RoseRed600,
    errorContainer = RoseRed50,
    onError = Color.White,
    onErrorContainer = Color(0xFF9F1239)
)

@Composable
fun SiteKhataTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    SiteKhataTheme(darkTheme = false, dynamicColor = false, content = content)
}

