package com.example.cardfolio

import com.example.cardfolio.data.catalog.deltaReignCards
import com.example.cardfolio.data.model.loadCardImages
import com.example.cardfolio.data.model.thumbnailUrl
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class CardImagesTest {
    private val shaymin = deltaReignCards.single { it.id == "DLR-008" }

    @Test
    fun previewAppearsBeforeFullImage() = runBlocking {
        val shown = mutableListOf<String>()
        val first = CompletableDeferred<Unit>()
        withTimeout(2000) {
            loadCardImages(shaymin.imageUrl, shaymin.thumbnailUrl, { url ->
                if (url == shaymin.imageUrl) first.await()
                url
            }) {
                shown.add(it)
                first.complete(Unit)
            }
        }
        assertEquals(listOf(shaymin.thumbnailUrl, shaymin.imageUrl), shown)
    }

    @Test
    fun failedFullImageKeepsPreview() = runBlocking {
        val shown = mutableListOf<String>()
        loadCardImages(shaymin.imageUrl, shaymin.thumbnailUrl, { url ->
            url.takeIf { it == shaymin.thumbnailUrl }
        }) { shown.add(it) }
        assertEquals(listOf(shaymin.thumbnailUrl), shown)
    }

    @Test
    fun fullImageDoesNotWaitForStalledPreview() = runBlocking {
        val shown = mutableListOf<String>()
        val started = CompletableDeferred<Unit>()
        withTimeout(2000) {
            loadCardImages(shaymin.imageUrl, shaymin.thumbnailUrl, { url ->
                if (url == shaymin.thumbnailUrl) {
                    started.complete(Unit)
                    awaitCancellation()
                }
                started.await()
                url
            }) { shown.add(it) }
        }
        assertEquals(listOf(shaymin.imageUrl), shown)
    }

    @Test
    fun retriesSameCardAtOriginWhenCdnFails() = runBlocking {
        val shown = mutableListOf<String>()
        loadCardImages(shaymin.imageUrl, null, { url -> url.takeUnless { ".cdn." in it } }) {
            shown.add(it)
        }
        assertEquals(listOf("https://limitlesstcg.nyc3.digitaloceanspaces.com/tpci/DLR/DLR_008_R_EN.png"), shown)
    }

    @Test
    fun missingThumbnailLoadsMatchingFullCard() = runBlocking {
        val shown = mutableListOf<String>()
        loadCardImages(shaymin.thumbnailUrl, null, { it.takeIf { url -> url == shaymin.imageUrl } }) {
            shown.add(it)
        }
        assertEquals(listOf(shaymin.imageUrl), shown)
    }
}
