package com.example.cardfolio_beta.ui.theme

import android.content.res.Configuration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.colorResource
import com.example.cardfolio_beta.R

@Composable
private fun cardScheme(dark: Boolean): ColorScheme {
    val defaults = if (dark) darkColorScheme() else lightColorScheme()
    val surface = colorResource(R.color.panel)
    val onAccent = colorResource(R.color.on_accent)
    return defaults.copy(
        primary = Tide,
        onPrimary = onAccent,
        primaryContainer = Mint,
        onPrimaryContainer = Ink,
        secondary = Slate,
        onSecondary = onAccent,
        secondaryContainer = Ice,
        onSecondaryContainer = Ink,
        background = Ice,
        onBackground = Ink,
        surface = surface,
        surfaceTint = Tide,
        onSurface = Ink,
        onSurfaceVariant = Slate,
        surfaceContainerLowest = Ice,
        surfaceContainerLow = surface,
        surfaceContainer = Ice,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = Ice,
        outline = colorResource(R.color.outline),
        outlineVariant = colorResource(R.color.outline_soft),
        error = Berry,
    )
}

@Composable
fun CardFolio_BetaTheme(dark: Boolean = true, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val config = LocalConfiguration.current
    val themed =
        remember(config, dark, context) {
            val night =
                if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
            Configuration(config).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
            }
        }
    // Resolve values-night without replacing the Activity that owns navigation and ViewModels.
    val resources =
        remember(context, themed) { context.createConfigurationContext(themed).resources }
    CompositionLocalProvider(
        LocalConfiguration provides themed,
        LocalResources provides resources,
    ) {
        MaterialTheme(
            colorScheme = cardScheme(dark),
            typography = appTypography(),
            content = content,
        )
    }
}
