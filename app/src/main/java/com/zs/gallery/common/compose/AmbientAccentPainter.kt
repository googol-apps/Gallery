package com.zs.gallery.common.compose

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.painter.Painter

/**
 * Paints [base] with a soft [accent] glow fading inward from all four edges.
 *
 * The glow is two linear gradients (vertical and horizontal) drawn over the base fill.
 * Corners are brighter because the gradients overlap there.
 *
 * @param base Background fill color.
 * @param accent Color at the very edge; fades to fully transparent toward the center.
 * @param thickness Glow depth as a fraction (0..1) of the smaller dimension.
 * Values around 0.5 or higher make the fade reach the center.
 */
class AmbientAccentPainter(
    private val base: Color,
    accent: Color,
    private val thickness: Float = 0.3f
) : Painter() {

    // Same hue as accent but alpha 0, so the fade doesn't turn gray.
    // Built once and shared by both gradients.
    private val clear = accent.copy(alpha = 0f)
    private val colors = listOf(accent, clear, clear, accent)

    // One paint reused for both gradient passes; only its shader changes.
    private val paint = Paint()

    // Shaders are cached and rebuilt only when the draw size changes.
    private var verticalShader: Shader? = null
    private var horizontalShader: Shader? = null
    private var lastSize = Size.Unspecified

    override val intrinsicSize: Size get() = Size.Unspecified

    override fun DrawScope.onDraw() {
        // 1. Solid background.
        drawRect(color = base)

        if (size != lastSize) {
            lastSize = size

            // Convert one pixel thickness into a 0..0.5 gradient stop per axis,
            // so the glow has the same pixel width on all four edges.
            val edge = size.minDimension * thickness.coerceIn(0f, 1f)
            val vStop = (edge / size.height).coerceIn(0f, 0.5f)
            val hStop = (edge / size.width).coerceIn(0f, 0.5f)

            // Stops are mirrored: accent at both edges, transparent in the middle.
            verticalShader = LinearGradientShader(
                from = Offset.Zero,
                to = Offset(0f, size.height),
                colors = colors,
                colorStops = listOf(0f, vStop, 1f - vStop, 1f)
            )
            horizontalShader = LinearGradientShader(
                from = Offset.Zero,
                to = Offset(size.width, 0f),
                colors = colors,
                colorStops = listOf(0f, hStop, 1f - hStop, 1f)
            )
        }

        drawIntoCanvas { canvas ->
            // 2. Top and bottom glow.
            paint.shader = verticalShader
            canvas.drawRect(0f, 0f, size.width, size.height, paint)

            // 3. Left and right glow.
            paint.shader = horizontalShader
            canvas.drawRect(0f, 0f, size.width, size.height, paint)
        }
    }
}