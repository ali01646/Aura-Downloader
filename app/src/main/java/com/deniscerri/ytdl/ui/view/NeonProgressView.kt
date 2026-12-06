package com.deniscerri.ytdl.ui.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.max

class NeonProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private val density = resources.displayMetrics.density
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x337C78FF }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        setShadowLayer(4f * density, 0f, 0f, 0xAA26C6FF.toInt())
    }
    private val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackRect = RectF()
    private val clipPath = Path()
    private var progress = 0f
    private var shimmer = 0f
    private var shimmerAnimator: ValueAnimator? = null
    private var progressAnimator: ValueAnimator? = null

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        minimumHeight = (6 * density).toInt()
    }

    fun setProgress(value: Int, animate: Boolean = true) {
        val target = value.coerceIn(0, 100).toFloat()
        progressAnimator?.cancel()
        if (!animate) {
            progress = target
            invalidate()
            return
        }
        progressAnimator = ValueAnimator.ofFloat(progress, target).apply {
            duration = 280L
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        shimmerAnimator?.cancel()
        shimmerAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1800L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                shimmer = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        shimmerAnimator?.cancel()
        progressAnimator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val barHeight = max(2f * density, height.toFloat())
        val radius = barHeight / 2f
        trackRect.set(0f, 0f, width.toFloat(), barHeight)
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint)
        val filledWidth = width * progress / 100f
        if (filledWidth <= 0f) return

        val filled = RectF(0f, 0f, filledWidth, barHeight)
        glowPaint.shader = LinearGradient(
            0f, 0f, max(filledWidth, 1f), barHeight,
            intArrayOf(0xFF24D8FF.toInt(), 0xFF477BFF.toInt(), 0xFF9B4DFF.toInt(), 0xFFFF4DA6.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.save()
        clipPath.reset()
        clipPath.addRoundRect(filled, radius, radius, Path.Direction.CW)
        canvas.clipPath(clipPath)
        canvas.drawRoundRect(filled, radius, radius, glowPaint)

        val highlightWidth = 32f * density
        val highlightX = (width + highlightWidth) * shimmer - highlightWidth
        shimmerPaint.shader = LinearGradient(
            highlightX, 0f, highlightX + highlightWidth, 0f,
            intArrayOf(0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF), null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(filled, radius, radius, shimmerPaint)
        canvas.restore()
    }
}
