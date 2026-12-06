package com.deniscerri.ytdl.util

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.drawable.Drawable
import kotlin.math.min

class RotatingGradientBorderDrawable(
    private val density: Float,
    private val circular: Boolean = false
) : Drawable() {
    private val gradientMatrix = Matrix()
    private val boundsRect = RectF()
    private var gradient: SweepGradient? = null
    private var rotation = 0f
    private var drawableAlpha = 255
    private var colorFilter: ColorFilter? = null

    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.argb(48, 124, 58, 237)
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    fun setRotation(degrees: Float) {
        rotation = degrees
        updateGradientMatrix()
        invalidateSelf()
    }

    override fun draw(canvas: Canvas) {
        val rect = boundsRect
        if (rect.isEmpty) return

        val centerX = rect.centerX()
        val centerY = rect.centerY()
        val radius = if (circular) min(rect.width(), rect.height()) / 2f else min(rect.height() / 2f, 32f * density)
        val strokeWidth = 2.25f * density

        basePaint.alpha = (48 * drawableAlpha / 255f).toInt()
        basePaint.strokeWidth = strokeWidth
        basePaint.colorFilter = colorFilter
        if (circular) canvas.drawCircle(rect.centerX(), rect.centerY(), radius, basePaint)
        else canvas.drawRoundRect(rect, radius, radius, basePaint)

        if (gradient == null) {
            gradient = SweepGradient(
                centerX,
                centerY,
                intArrayOf(
                    0x00FF4D6D,
                    0xFFFF4D6D.toInt(),
                    0xFF7C3AED.toInt(),
                    0xFF00D4FF.toInt(),
                    0x007C3AED,
                    0x007C3AED
                ),
                floatArrayOf(0f, 0.08f, 0.2f, 0.32f, 0.43f, 1f)
            ).also {
                updateGradientMatrix()
            }
        }

        glowPaint.shader = gradient
        glowPaint.colorFilter = colorFilter
        glowPaint.alpha = (72 * drawableAlpha / 255f).toInt()
        glowPaint.strokeWidth = 8f * density
        if (circular) canvas.drawCircle(rect.centerX(), rect.centerY(), radius, glowPaint)
        else canvas.drawRoundRect(rect, radius, radius, glowPaint)

        borderPaint.shader = gradient
        borderPaint.colorFilter = colorFilter
        borderPaint.alpha = drawableAlpha
        borderPaint.strokeWidth = strokeWidth
        if (circular) canvas.drawCircle(rect.centerX(), rect.centerY(), radius, borderPaint)
        else canvas.drawRoundRect(rect, radius, radius, borderPaint)
    }

    override fun onBoundsChange(bounds: android.graphics.Rect) {
        val inset = 2f * density
        boundsRect.set(bounds)
        boundsRect.inset(inset, inset)
        gradient = null
    }

    private fun updateGradientMatrix() {
        if (boundsRect.isEmpty) return
        gradientMatrix.setRotate(rotation, boundsRect.centerX(), boundsRect.centerY())
        gradient?.setLocalMatrix(gradientMatrix)
    }

    override fun setAlpha(alpha: Int) {
        drawableAlpha = alpha.coerceIn(0, 255)
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        this.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Android")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
