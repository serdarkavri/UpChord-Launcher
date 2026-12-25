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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class UpchordTypographySet(
    val displayTitle: TextStyle,
    val sectionTitle: TextStyle,
    val itemTitle: TextStyle,
    val chipLabel: TextStyle,
    val appLabel: TextStyle,
    val caption: TextStyle,
    val microBadge: TextStyle,
)

object UpchordDesignTokens {
    val AccentRed = Color(0xFFFA2D48)
    val AccentMint = Color(0xFF2ED39A)
    val AccentCrimson = Color(0xFFFF375F)
    val AccentIndigo = Color(0xFF7B9CFF)
    val GlassDarkBase = Color(0xFF101316)
    val GlassLightBase = Color(0xFFF6F6FA)
    val ObsidianBase = Color(0xFF07090B)
    val DeepEmeraldCanvas = Color(0xFF0B1410)

    val DisplayTitleStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.9).sp,
    )

    val SectionTitleStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.25).sp,
    )

    val ChipLabelStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    )

    val AppLabelStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.1.sp,
    )

    val CaptionStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp,
    )

    fun typographyFor(fontStyle: Int): UpchordTypographySet {
        val family = when (fontStyle) {
            UpchordSettings.FONT_EDITORIAL_SERIF -> FontFamily.Serif
            UpchordSettings.FONT_TECHNO_MONO -> FontFamily.Monospace
            else -> FontFamily.SansSerif
        }
        val titleTracking = when (fontStyle) {
            UpchordSettings.FONT_M3E_EXPRESSIVE -> (-0.3).sp
            UpchordSettings.FONT_TECHNO_MONO -> (-0.5).sp
            else -> (-0.9).sp
        }
        val badgeTracking = when (fontStyle) {
            UpchordSettings.FONT_TECHNO_MONO -> 1.4.sp
            else -> 0.9.sp
        }
        return UpchordTypographySet(
            displayTitle = TextStyle(
                fontFamily = family,
                fontWeight = FontWeight.Black,
                fontSize = if (fontStyle == UpchordSettings.FONT_TECHNO_MONO) 24.sp else 28.sp,
                lineHeight = 32.sp,
                letterSpacing = titleTracking,
            ),
            sectionTitle = TextStyle(
                fontFamily = family,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.3).sp,
            ),
            itemTitle = TextStyle(
                fontFamily = family,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                letterSpacing = (-0.15).sp,
            ),
            chipLabel = TextStyle(
                fontFamily = family,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 0.2.sp,
            ),
            appLabel = TextStyle(
                fontFamily = family,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.1.sp,
            ),
            caption = TextStyle(
                fontFamily = family,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.15.sp,
            ),
            microBadge = TextStyle(
                fontFamily = family,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                letterSpacing = badgeTracking,
            ),
        )
    }

    fun resolveAccentColor(preset: Int, albumColor: Color): Color = when (preset) {
        UpchordSettings.THEME_OBSIDIAN_PRO -> AccentIndigo
        UpchordSettings.THEME_UPCHORD_CRIMSON -> AccentCrimson
        UpchordSettings.THEME_ADAPTIVE_ALBUM -> albumColor
        else -> AccentMint
    }
}

fun Modifier.upchordLiquidGlass(
    shape: Shape,
    isDark: Boolean = true,
    opacity: Float = 0.76f,
    tintColor: Color? = null,
): Modifier {
    val baseColor = when {
        tintColor != null -> tintColor.copy(alpha = (opacity * 0.72f).coerceIn(0.24f, 0.88f))
        isDark -> UpchordDesignTokens.GlassDarkBase.copy(alpha = opacity.coerceIn(0.28f, 0.94f))
        else -> UpchordDesignTokens.GlassLightBase.copy(alpha = opacity.coerceIn(0.35f, 0.96f))
    }

    val specularBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.09f),
                Color.White.copy(alpha = 0.18f),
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
 * Frosted luminous glass highlight bubble used on active UpChord GlassNavBar tabs.
 */
fun Modifier.upchordGlassBubble(shape: Shape): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.12f),
            ),
        ),
        shape,
    )
    .border(
        width = 0.9.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.42f),
                Color.White.copy(alpha = 0.12f),
            ),
        ),
        shape = shape,
    )

/**
 * iOS 27 Liquid Glass floating capsule backdrop for the Hotseat dock (when enabled).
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
