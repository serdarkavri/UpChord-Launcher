package app.lawnchair.upchord

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

object UpchordDesignTokens {
    val AccentRed = Color(0xFFFA2D48)
    val GlassDarkBase = Color(0xFF121218)
    val GlassLightBase = Color(0xFFF6F6FA)
    val ObsidianBase = Color(0xFF07070A)
}

fun Modifier.upchordLiquidGlass(
    shape: Shape,
    isDark: Boolean = true,
    opacity: Float = 0.78f,
    tintColor: Color? = null,
): Modifier {
    val baseColor = when {
        tintColor != null -> tintColor.copy(alpha = (opacity * 0.76f).coerceIn(0.25f, 0.90f))
        isDark -> UpchordDesignTokens.GlassDarkBase.copy(alpha = opacity.coerceIn(0.25f, 0.95f))
        else -> UpchordDesignTokens.GlassLightBase.copy(alpha = opacity.coerceIn(0.35f, 0.96f))
    }

    val specularBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.16f),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.72f),
                Color.White.copy(alpha = 0.24f),
                Color.Black.copy(alpha = 0.08f),
            ),
        )
    }

    return this
        .clip(shape)
        .background(baseColor, shape)
        .border(width = 1.dp, brush = specularBrush, shape = shape)
}

/**
 * iOS 27 Liquid Glass floating capsule backdrop for the Hotseat dock.
 */
class UpchordDockDrawable(
    context: Context,
    private val isDark: Boolean,
    private val opacity: Float,
    cornerDp: Int,
) : Drawable() {

    private val density = context.resources.displayMetrics.density
    private val cornerPx = cornerDp * density
    private val horizontalInsetPx = 14f * density
    private val verticalInsetPx = 6f * density
    private val strokePx = 1.1f * density
    private val rect = RectF()

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return

        rect.set(
            b.left + horizontalInsetPx,
            b.top + verticalInsetPx,
            b.right - horizontalInsetPx,
            b.bottom - verticalInsetPx,
        )
        if (rect.width() <= 0f || rect.height() <= 0f) return

        val clampedAlpha = (opacity.coerceIn(0.25f, 0.95f) * 255).toInt()
        val topFill = if (isDark) {
            AndroidColor.argb((clampedAlpha * 0.92f).toInt(), 24, 24, 32)
        } else {
            AndroidColor.argb((clampedAlpha * 0.94f).toInt(), 248, 248, 252)
        }
        val bottomFill = if (isDark) {
            AndroidColor.argb(clampedAlpha, 12, 12, 18)
        } else {
            AndroidColor.argb(clampedAlpha, 232, 234, 242)
        }

        fillPaint.shader = LinearGradient(
            rect.left,
            rect.top,
            rect.left,
            rect.bottom,
            topFill,
            bottomFill,
            Shader.TileMode.CLAMP,
        )

        val borderTop = if (isDark) {
            AndroidColor.argb(92, 255, 255, 255)
        } else {
            AndroidColor.argb(196, 255, 255, 255)
        }
        val borderMid = if (isDark) {
            AndroidColor.argb(24, 255, 255, 255)
        } else {
            AndroidColor.argb(68, 255, 255, 255)
        }
        val borderBottom = if (isDark) {
            AndroidColor.argb(46, 255, 255, 255)
        } else {
            AndroidColor.argb(28, 0, 0, 0)
        }

        borderPaint.shader = LinearGradient(
            rect.left,
            rect.top,
            rect.left,
            rect.bottom,
            intArrayOf(borderTop, borderMid, borderBottom),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )

        canvas.drawRoundRect(rect, cornerPx, cornerPx, fillPaint)
        canvas.drawRoundRect(rect, cornerPx, cornerPx, borderPaint)
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = alpha
        borderPaint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter
        borderPaint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
