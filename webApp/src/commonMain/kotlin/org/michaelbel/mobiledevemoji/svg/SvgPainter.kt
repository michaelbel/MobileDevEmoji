package org.michaelbel.mobiledevemoji.svg

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.skiaCanvas
import org.jetbrains.skia.svg.SVGDOM

class SvgPainter(
    private val svg: SVGDOM
): Painter() {

    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        svg.setContainerSize(size.width, size.height)
        svg.render(drawContext.canvas.skiaCanvas)
    }
}
