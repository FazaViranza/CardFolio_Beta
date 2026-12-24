package com.example.cardfolio_beta.view.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.unit.IntSize
import com.example.cardfolio_beta.R
import com.example.cardfolio_beta.data.model.PokemonCard

// Half a card of travel reaches full tilt, regardless of screen density or viewer size.
internal fun Offset.dragTilt(delta: Offset, bounds: IntSize): Offset {
    if (bounds.width <= 0 || bounds.height <= 0) return Offset.Zero
    val next = this + Offset(2f * delta.x / bounds.width, 2f * delta.y / bounds.height)
    return next / next.getDistance().coerceAtLeast(1f)
}

@Composable
internal fun TiltCard(card: PokemonCard, image: CardImageState, modifier: Modifier) = key(card.id) {
    var target by remember { mutableStateOf(Offset.Zero) }
    val tilt by animateOffsetAsState(
        targetValue = target,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = if (target == Offset.Zero) Spring.StiffnessMediumLow else Spring.StiffnessHigh,
        ),
    )
    val angle = integerResource(R.integer.card_tilt_degrees).toFloat()
    val depth = integerResource(R.integer.card_camera_depth)
    val corners = RoundedCornerShape(dimensionResource(R.dimen.radius_14))
    val elevation = dimensionResource(R.dimen.elevation_12)
    val glare = listOf(
        colorResource(R.color.card_reflection),
        colorResource(R.color.card_iridescence),
        colorResource(R.color.transparent),
    )

    // Keep touch coordinates on the stationary parent, even when the artwork tilts.
    Box(
        modifier.pointerInput(card.id) {
            detectDragGestures(
                onDragEnd = { target = Offset.Zero },
                onDragCancel = { target = Offset.Zero },
            ) { change, delta ->
                change.consume()
                target = target.dragTilt(delta, size)
            }
        }
    ) {
        CardArt(
            image,
            card.name,
            Modifier.fillMaxSize()
                .graphicsLayer {
                    rotationX = -tilt.y * angle
                    rotationY = tilt.x * angle
                    cameraDistance = size.maxDimension * depth
                    shadowElevation = elevation.toPx() * (1f + tilt.getDistance())
                    shape = corners
                    clip = true
                }
                .drawWithContent {
                    drawContent()
                    val direction = tilt
                    val intensity = direction.getDistance().coerceAtMost(1f)
                    if (intensity > 0f) {
                        val highlight = Offset(
                            center.x * (1f + direction.x),
                            center.y * (1f + direction.y),
                        )
                        drawRect(
                            brush = Brush.radialGradient(glare, highlight, size.minDimension),
                            alpha = intensity,
                        )
                    }
                },
            allowRetry = true,
        )
    }
}
