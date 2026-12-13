@file:OptIn(InternalResourceApi::class)

package org.michaelbel.mobiledevemoji.ktx

import androidx.compose.ui.graphics.painter.Painter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.readResourceBytes
import org.jetbrains.skia.svg.SVGDOM
import org.michaelbel.mobiledevemoji.svg.SvgPainter
import org.michaelbel.mobiledevemoji.svg.decodeSvg

suspend fun String.decodeJsonToString(): String {
    return readResourceBytes(this).decodeToString()
}

suspend fun String.emojiPainter(): Painter? {
    return readSvg()?.let(::SvgPainter)
}

suspend fun String.readSvg(): SVGDOM? {
    return try {
        val bytes = readResourceBytes(this)
        currentCoroutineContext().ensureActive()
        bytes.decodeSvg()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}
