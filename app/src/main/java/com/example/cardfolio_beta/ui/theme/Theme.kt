package com.example.cardfolio_beta.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Day =
    lightColorScheme(
        primary = Tide,
        onPrimary = Color.White,
        primaryContainer = Mint,
        onPrimaryContainer = Ink,
        secondary = Slate,
        secondaryContainer = Ice,
        onSecondaryContainer = Ink,
        background = Ice,
        onBackground = Ink,
        surface = Color.White,
        onSurface = Ink,
        onSurfaceVariant = Slate,
        surfaceContainer = Ice,
        surfaceContainerHigh = Color.White,
        surfaceContainerHighest = Ice,
        outline = Color(0xFF869BB3),
        outlineVariant = Color(0xFFD4E4F2),
        error = Berry,
    )

@Composable
fun CardFolio_BetaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Day, typography = Typography, content = content)
}
