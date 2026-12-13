package org.michaelbel.mobiledevemoji.svg

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Color
import org.jetbrains.skia.impl.use
import org.jetbrains.skia.svg.SVGDOM
import org.michaelbel.mobiledevemoji.ktx.readSvg

class ThumbnailLoader {

    private val cache = LinkedHashMap<Pair<String, Int>, ImageBitmap>()
    private val loadLocks = List(6) { Mutex() }
    private var cachedBytes = 0

    fun cached(path: String, sizePx: Int): ImageBitmap? {
        val key = path to sizePx
        val image = cache.remove(key) ?: return null
        cache[key] = image
        return image
    }

    suspend fun load(path: String, sizePx: Int): ImageBitmap? {
        if (sizePx <= 0 || sizePx > MAX_BYTES / BYTES_PER_PIXEL / sizePx) return null
        cached(path, sizePx)?.let { return it }

        val lock = loadLocks[path.hashCode().mod(loadLocks.size)]
        return lock.withLock {
            cached(path, sizePx)?.let { return it }
            val image = path.readSvg()?.use { rasterize(it, sizePx) } ?: return null
            cache[path to sizePx] = image
            cachedBytes += sizePx * sizePx * BYTES_PER_PIXEL
            while (cachedBytes > MAX_BYTES) {
                val oldest = cache.entries.first()
                cachedBytes -= oldest.value.width * oldest.value.height * BYTES_PER_PIXEL
                cache.remove(oldest.key)
            }
            image
        }
    }

    private fun rasterize(svg: SVGDOM, sizePx: Int): ImageBitmap? {
        val bitmap = Bitmap()
        return try {
            check(bitmap.allocN32Pixels(sizePx, sizePx))
            Canvas(bitmap).use { canvas ->
                canvas.clear(Color.TRANSPARENT)
                svg.setContainerSize(sizePx.toFloat(), sizePx.toFloat())
                svg.render(canvas)
            }
            bitmap.setImmutable().asComposeImageBitmap()
        } catch (_: Exception) {
            bitmap.close()
            null
        }
    }

    private companion object {
        private const val MAX_BYTES = 32 * 1024 * 1024
        private const val BYTES_PER_PIXEL = 4
    }
}
