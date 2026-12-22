package com.example.cardfolio_beta.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage

@Composable
fun CardArt(model: String?, contentDescription: String, modifier: Modifier,
            contentScale: ContentScale = ContentScale.Fit) {
    SubcomposeAsyncImage(model = model, contentDescription = contentDescription,
        modifier = modifier, contentScale = contentScale,
        error = {
            Box(Modifier.fillMaxSize().background(Color(0xFF243650), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center) {
                Text(contentDescription.take(2).uppercase(), color = Color(0xFFFFC857), fontSize = 18.sp)
            }
        })
}
