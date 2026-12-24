package com.example.cardfolio_beta.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.cardfolio_beta.R

@Composable
private fun dayScheme() =
    lightColorScheme(
        primary = Tide,
        onPrimary = colorResource(R.color.white),
        primaryContainer = Mint,
        onPrimaryContainer = Ink,
        secondary = Slate,
        secondaryContainer = Ice,
        onSecondaryContainer = Ink,
        background = Ice,
        onBackground = Ink,
        surface = colorResource(R.color.white),
        onSurface = Ink,
        onSurfaceVariant = Slate,
        surfaceContainer = Ice,
        surfaceContainerHigh = colorResource(R.color.white),
        surfaceContainerHighest = Ice,
        outline = colorResource(R.color.outline),
        outlineVariant = colorResource(R.color.outline_soft),
        error = Berry,
    )

@Composable
fun CardFolio_BetaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = dayScheme(), typography = appTypography(), content = content)
}
