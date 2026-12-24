package com.example.cardfolio_beta.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.cardfolio_beta.R

val Ink: Color
    @Composable get() = colorResource(R.color.ink)
val Slate: Color
    @Composable get() = colorResource(R.color.slate)
val Tide: Color
    @Composable get() = colorResource(R.color.tide)
val Lagoon: Color
    @Composable get() = colorResource(R.color.lagoon)
val Ice: Color
    @Composable get() = colorResource(R.color.ice)
val Mint: Color
    @Composable get() = colorResource(R.color.mint)
val Berry: Color
    @Composable get() = colorResource(R.color.berry)
val Frost: Color
    @Composable get() = colorResource(R.color.frost)
val Prism: Brush
    @Composable
    get() =
        Brush.horizontalGradient(
            listOf(
                colorResource(R.color.prism_1),
                colorResource(R.color.prism_2),
                colorResource(R.color.prism_3),
                colorResource(R.color.prism_4),
                colorResource(R.color.prism_5),
                colorResource(R.color.prism_6),
            )
        )
