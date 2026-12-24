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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.cardfolio_beta.ui.theme.Prism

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
        loading = { CardBack("✦") },
        error = { CardBack(contentDescription.take(2).uppercase()) },
    )
}

@Composable
private fun CardBack(mark: String) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        Modifier.fillMaxSize()
            .background(Prism, shape)
            .padding(2.dp)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF288E98), Color(0xFF345C91), Color(0xFF645FA6))
                ),
                shape,
            )
            .padding(4.dp)
            .border(1.dp, Color.White.copy(alpha = .55f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(mark, color = Color.White, fontSize = 18.sp, maxLines = 1)
    }
}
