package com.example.cardfolio_beta.ui.theme

import androidx.annotation.DimenRes
import androidx.annotation.FractionRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.TextUnit

/** Convert the resolved sp dimension back to a TextUnit with the current font scale. */
@Composable
fun textDimension(@DimenRes id: Int): TextUnit {
    val size = dimensionResource(id)
    return with(LocalDensity.current) { size.toSp() }
}

@Composable
fun layoutFraction(@FractionRes id: Int): Float = LocalResources.current.getFraction(id, 1, 1)
