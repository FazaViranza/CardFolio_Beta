package com.example.cardfolio_beta.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Size
import com.example.cardfolio_beta.R
import com.example.cardfolio_beta.data.model.loadCardImages
import com.example.cardfolio_beta.ui.theme.Prism
import com.example.cardfolio_beta.ui.theme.textDimension

internal class CardImageState {
    var bitmap by mutableStateOf<ImageBitmap?>(null)
    var failed by mutableStateOf(false)
    var attempt by mutableIntStateOf(0)
}

@Composable
internal fun rememberCardImage(url: String?, previewUrl: String? = null): CardImageState {
    val context = LocalContext.current.applicationContext
    val state = remember(url, previewUrl) { CardImageState() }
    LaunchedEffect(state, state.attempt) {
        state.failed = false
        loadCardImages(
            url,
            previewUrl,
            fetch = { source ->
                // Use identical cache keys and dimensions in the grid and detail viewer.
                val request = ImageRequest.Builder(context).data(source).size(Size.ORIGINAL).build()
                val result = context.imageLoader.execute(request) as? SuccessResult
                result?.drawable?.toBitmap()?.asImageBitmap()
            },
            display = { state.bitmap = it },
        )
        state.failed = state.bitmap == null
    }
    return state
}

@Composable
internal fun CardArt(
    state: CardImageState,
    contentDescription: String,
    modifier: Modifier,
    allowRetry: Boolean = false,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        val bitmap = state.bitmap
        if (bitmap != null) {
            Image(bitmap, contentDescription, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else {
            CardBack(
                if (state.failed) contentDescription.take(2).uppercase()
                else stringResource(R.string.sparkle)
            )
            if (state.failed && allowRetry) {
                Button(onClick = { state.attempt++ }) {
                    Text(stringResource(R.string.retry_image))
                }
            }
        }
    }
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
