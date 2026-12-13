package org.michaelbel.mobiledevemoji.svg

import org.jetbrains.skia.Data
import org.jetbrains.skia.Rect
import org.jetbrains.skia.impl.use
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit

fun ByteArray.decodeSvg(): SVGDOM {
    val svg = Data.makeFromBytes(this).use { SVGDOM(it) }
    svg.root?.use { root ->
        if (root.viewBox == null) {
            val width = root.width.value
            val height = root.height.value
            if (width > 0F && height > 0F) {
                root.viewBox = Rect.makeWH(width, height)
            }
        }
        root.width = SVGLength(100F, SVGLengthUnit.PERCENTAGE)
        root.height = SVGLength(100F, SVGLengthUnit.PERCENTAGE)
    }
    return svg
}
