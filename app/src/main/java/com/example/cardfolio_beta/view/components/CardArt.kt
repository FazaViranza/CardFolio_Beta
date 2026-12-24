package com.example.cardfolio_beta.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import coil.compose.SubcomposeAsyncImage
import com.example.cardfolio_beta.R
import com.example.cardfolio_beta.ui.theme.Prism
import com.example.cardfolio_beta.ui.theme.textDimension

@Composable
fun CardArt(
    model: String?,
    contentDescription: String,
    modifier: Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        loading = { CardBack(stringResource(R.string.sparkle)) },
        error = { CardBack(contentDescription.take(2).uppercase()) },
    )
}

@Composable
private fun CardBack(mark: String) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.radius_6))
    Box(
        Modifier.fillMaxSize()
            .background(Prism, shape)
            .padding(dimensionResource(R.dimen.space_2))
            .background(
                Brush.linearGradient(
                    listOf(
                        colorResource(R.color.back_start),
                        colorResource(R.color.back_center),
                        colorResource(R.color.back_end),
                    )
                ),
                shape,
            )
            .padding(dimensionResource(R.dimen.space_4))
            .border(dimensionResource(R.dimen.space_1), colorResource(R.color.back_border), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            mark,
            color = colorResource(R.color.white),
            fontSize = textDimension(R.dimen.text_section),
            maxLines = 1,
        )
    }
}
