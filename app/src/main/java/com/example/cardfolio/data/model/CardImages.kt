package com.example.cardfolio.data.model

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val IMAGE_TIMEOUT_MS = 12_000L
private const val CDN = "https://limitlesstcg.nyc3.cdn.digitaloceanspaces.com/"
private const val ORIGIN = "https://limitlesstcg.nyc3.digitaloceanspaces.com/"

private suspend fun <T : Any> fetchImage(url: String?, fetch: suspend (String) -> T?): T? {
    if (url.isNullOrBlank()) return null
    val result = withTimeoutOrNull(IMAGE_TIMEOUT_MS) { fetch(url) }
    if (result != null || !url.startsWith(CDN)) return result
    return withTimeoutOrNull(IMAGE_TIMEOUT_MS) { fetch(ORIGIN + url.removePrefix(CDN)) }
}

// A late preview must never replace the full-resolution image.
internal suspend fun <T : Any> loadCardImages(
    url: String?,
    previewUrl: String?,
    fetch: suspend (String) -> T?,
    display: (T) -> Unit,
) = coroutineScope {
    val preview = launch {
        if (previewUrl != url) fetchImage(previewUrl, fetch)?.let(display)
    }
    val image = fetchImage(url, fetch) ?: if (previewUrl == null && url != null &&
        url.startsWith(CDN) && url.endsWith("_R_EN_SM.png")
    ) {
        fetchImage(url.removeSuffix("_SM.png") + ".png", fetch)
    } else null
    if (image != null) {
        preview.cancelAndJoin()
        display(image)
    }
}
