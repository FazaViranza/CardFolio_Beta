package com.example.cardfolio_beta

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.example.cardfolio_beta.view.components.dragTilt
import org.junit.Assert.assertEquals
import org.junit.Test

class TiltCardTest {
    private val bounds = IntSize(200, 300)

    @Test
    fun tiltIsRelativeToCardSize() {
        val tilt = Offset.Zero.dragTilt(Offset(50f, -75f), bounds)
        assertEquals(Offset(.5f, -.5f), tilt)
        assertEquals(tilt, Offset.Zero.dragTilt(Offset(100f, -150f), IntSize(400, 600)))
    }

    @Test
    fun diagonalDragIsBoundedAndReversesImmediately() {
        val limit = Offset.Zero.dragTilt(Offset(500f, 750f), bounds)
        assertEquals(1f, limit.getDistance(), .0001f)
        val reversed = limit.dragTilt(Offset(-10f, -15f), bounds)
        assertEquals(limit.x - .1f, reversed.x, .0001f)
        assertEquals(limit.y - .1f, reversed.y, .0001f)
    }

    @Test
    fun unmeasuredCardStaysFlat() {
        assertEquals(Offset.Zero, Offset.Zero.dragTilt(Offset(5f, 2f), IntSize.Zero))
    }
}
