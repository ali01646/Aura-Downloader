package com.deniscerri.ytdl.util

import android.graphics.Color
import android.text.TextPaint
import android.text.style.CharacterStyle
import android.text.style.UpdateAppearance

class AnimatedGradientTitleSpan(
    initialColor: Int,
    private val glowRadius: Float
) : CharacterStyle(), UpdateAppearance {
    private var color = initialColor

    fun setColor(color: Int) {
        this.color = color
    }

    override fun updateDrawState(textPaint: TextPaint) {
        textPaint.shader = null
        textPaint.color = color
        textPaint.isFakeBoldText = true
        textPaint.setShadowLayer(
            glowRadius,
            0f,
            0f,
            Color.argb(105, Color.red(color), Color.green(color), Color.blue(color))
        )
    }
}
