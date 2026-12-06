package com.deniscerri.ytdl.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.drawable.Drawable
import android.graphics.BlurMaskFilter

class NeonGradientIconDrawable(
    private val icon: Drawable,
    private val density: Float,
    private val ringAlwaysVisible: Boolean = false,
    private val darkMode: Boolean = false
) : Drawable() {
    private var iconMask: Bitmap? = null
    private var glowMask: Bitmap? = null
    private var glowOffset = IntArray(2)
    private var selected = false
    private var rotation = 0f
    private var ringGradient: SweepGradient? = null
    private val ringMatrix = Matrix()
    private var drawableAlpha = 255
    private var colorFilter: ColorFilter? = null

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val glowMaskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        maskFilter = BlurMaskFilter(4f * density, BlurMaskFilter.Blur.NORMAL)
    }
    private val gradientColors = if (darkMode) intArrayOf(
        0xFFFF70B7.toInt(),
        0xFFD18BFF.toInt(),
        0xFF68E5FF.toInt()
    ) else intArrayOf(
        0xFFFF4D6D.toInt(),
        0xFF7C3AED.toInt(),
        0xFF00D4FF.toInt()
    )
    private val ringBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val ringGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    init {
        icon.mutate()
        icon.setTint(Color.WHITE)
    }

    override fun draw(canvas: Canvas) {
        val bounds = bounds
        val mask = iconMask ?: return
        if (bounds.isEmpty) return

        if (selected || ringAlwaysVisible) drawActiveRing(canvas, bounds)

        val expanded = RectF(
            bounds.left - 7f * density,
            bounds.top - 7f * density,
            bounds.right + 7f * density,
            bounds.bottom + 7f * density
        )
        glowMask?.let { blurred ->
            drawGradientMask(
                canvas,
                blurred,
                bounds.left + glowOffset[0].toFloat(),
                bounds.top + glowOffset[1].toFloat(),
                expanded,
                if (selected) 245 else if (darkMode) 150 else 48
            )
        }
        drawGradientMask(
            canvas,
            mask,
            bounds.left.toFloat(),
            bounds.top.toFloat(),
            RectF(bounds),
            if (selected || darkMode) 255 else 150
        )
    }

    fun setRotation(degrees: Float) {
        rotation = degrees
        ringGradient?.setLocalMatrix(ringMatrix.apply {
            setRotate(rotation, bounds.exactCenterX(), bounds.exactCenterY())
        })
        invalidateSelf()
    }

    private fun drawActiveRing(canvas: Canvas, bounds: Rect) {
        val inset = 2f * density
        val ring = RectF(bounds).apply { inset(inset, inset) }
        val radius = ring.width().coerceAtMost(ring.height()) / 2f
        val shader = ringGradient ?: SweepGradient(
            ring.centerX(), ring.centerY(),
            intArrayOf(
                if (darkMode) 0x00FF70B7 else 0x00FF4D6D,
                if (darkMode) 0xFFFF70B7.toInt() else 0xFFFF4D6D.toInt(),
                if (darkMode) 0xFFD18BFF.toInt() else 0xFF7C3AED.toInt(),
                if (darkMode) 0xFF68E5FF.toInt() else 0xFF00D4FF.toInt(),
                if (darkMode) 0x00D18BFF else 0x007C3AED,
                if (darkMode) 0x00D18BFF else 0x007C3AED
            ),
            floatArrayOf(0f, 0.08f, 0.2f, 0.32f, 0.43f, 1f)
        ).also { ringGradient = it }
        ringMatrix.setRotate(rotation, ring.centerX(), ring.centerY())
        shader.setLocalMatrix(ringMatrix)

        ringBasePaint.color = if (darkMode) Color.argb(82, 209, 139, 255) else Color.argb(38, 124, 58, 237)
        ringBasePaint.colorFilter = colorFilter
        ringBasePaint.strokeWidth = 1.8f * density
        canvas.drawCircle(ring.centerX(), ring.centerY(), radius, ringBasePaint)

        ringGlowPaint.shader = shader
        ringGlowPaint.colorFilter = colorFilter
        ringGlowPaint.alpha = (if (darkMode) 150 else 88) * drawableAlpha / 255
        ringGlowPaint.strokeWidth = (if (darkMode) 8f else 7f) * density
        canvas.drawCircle(ring.centerX(), ring.centerY(), radius, ringGlowPaint)

        ringPaint.shader = shader
        ringPaint.colorFilter = colorFilter
        ringPaint.alpha = drawableAlpha
        ringPaint.strokeWidth = 1.8f * density
        canvas.drawCircle(ring.centerX(), ring.centerY(), radius, ringPaint)
    }

    private fun drawGradientMask(
        canvas: Canvas,
        mask: Bitmap,
        maskLeft: Float,
        maskTop: Float,
        drawBounds: RectF,
        effectAlpha: Int
    ) {
        val layer = canvas.saveLayer(drawBounds, null)
        canvas.drawBitmap(mask, maskLeft, maskTop, bitmapPaint)

        val gradientPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                bounds.left.toFloat(),
                bounds.top.toFloat(),
                bounds.right.toFloat(),
                bounds.bottom.toFloat(),
                gradientColors,
                null,
                Shader.TileMode.CLAMP
            )
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            alpha = effectAlpha * drawableAlpha / 255
            colorFilter = this@NeonGradientIconDrawable.colorFilter
        }
        canvas.drawRect(drawBounds, gradientPaint)
        canvas.restoreToCount(layer)
    }

    override fun onBoundsChange(bounds: Rect) {
        val width = bounds.width().coerceAtLeast(1)
        val height = bounds.height().coerceAtLeast(1)
        iconMask?.recycle()
        glowMask?.recycle()

        iconMask = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
            val iconCanvas = Canvas(bitmap)
            val iconSize = (26f * density).toInt().coerceAtMost(minOf(width, height))
            val insetX = (width - iconSize) / 2
            val insetY = (height - iconSize) / 2
            icon.setBounds(insetX, insetY, insetX + iconSize, insetY + iconSize)
            icon.draw(iconCanvas)
        }
        glowMask = iconMask?.extractAlpha(glowMaskPaint, glowOffset)
    }

    override fun onStateChange(state: IntArray): Boolean {
        val isSelected = state.contains(android.R.attr.state_checked)
        if (selected == isSelected) return false
        selected = isSelected
        invalidateSelf()
        return true
    }

    override fun isStateful() = true

    override fun setAlpha(alpha: Int) {
        drawableAlpha = alpha.coerceIn(0, 255)
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        this.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Android")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
