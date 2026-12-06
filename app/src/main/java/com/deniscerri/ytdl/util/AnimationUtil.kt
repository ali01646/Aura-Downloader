package com.deniscerri.ytdl.util

import android.view.View
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.view.animation.DecelerateInterpolator
import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.view.animation.LinearInterpolator
import androidx.appcompat.content.res.AppCompatResources
import com.deniscerri.ytdl.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.color.MaterialColors

object AnimationUtil {
    fun animateScreenEntrance(view: View) {
        view.post {
            view.animate().cancel()
            view.alpha = 0.35f
            view.translationY = view.resources.displayMetrics.density * 32f
            view.scaleX = 0.985f
            view.scaleY = 0.985f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(460)
                .setInterpolator(DecelerateInterpolator(1.5f))
                .start()
        }
    }

    fun installPressFeedback(root: View) {
        if (root is MaterialButton) {
            root.setOnTouchListener { view, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> view.animate()
                        .scaleX(0.93f).scaleY(0.93f).setDuration(85).start()
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> view.animate()
                        .scaleX(1f).scaleY(1f).setDuration(240)
                        .setInterpolator(DecelerateInterpolator(1.7f)).start()
                }
                false
            }
        }

        if (root is ViewGroup) {
            for (index in 0 until root.childCount) {
                installPressFeedback(root.getChildAt(index))
            }
        }
    }

    fun applyAuraDownloadStyle(button: MaterialButton, iconRes: Int) {
        val density = button.resources.displayMetrics.density
        val darkMode = button.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        button.backgroundTintList = ColorStateList.valueOf(
            MaterialColors.getColor(
                button,
                if (darkMode) com.google.android.material.R.attr.colorSurfaceContainerHigh
                else com.google.android.material.R.attr.colorSecondaryContainer
            )
        )
        if (darkMode) {
            button.strokeWidth = density.toInt().coerceAtLeast(1)
            button.strokeColor = ColorStateList.valueOf(
                MaterialColors.getColor(button, androidx.appcompat.R.attr.colorPrimary)
            )
        } else {
            button.strokeWidth = 0
        }
        button.iconTint = null
        button.iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
        button.iconSize = (40 * density).toInt()
        button.iconPadding = 0
        button.setPadding(0, 0, 0, 0)

        val drawable = NeonGradientIconDrawable(
            AppCompatResources.getDrawable(button.context, iconRes)!!,
            density,
            ringAlwaysVisible = true,
            darkMode = darkMode
        )
        button.icon = drawable

        val controller = (button.getTag(R.id.neon_ring_animator_controller) as? RingAnimationController)
            ?: RingAnimationController(button).also {
                button.setTag(R.id.neon_ring_animator_controller, it)
                button.addOnAttachStateChangeListener(it)
            }
        controller.setDrawable(drawable)
    }

    private class RingAnimationController(private val view: View) : View.OnAttachStateChangeListener {
        private var drawable: NeonGradientIconDrawable? = null
        private var animator: ValueAnimator? = null

        fun setDrawable(drawable: NeonGradientIconDrawable) {
            this.drawable = drawable
            animator?.animatedValue?.let { drawable.setRotation(it as Float) }
            if (view.isAttachedToWindow) start()
        }

        private fun start() {
            if (animator?.isRunning == true || drawable == null) return
            animator = ValueAnimator.ofFloat(0f, 360f).apply {
                duration = 5_500L
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener { update -> drawable?.setRotation(update.animatedValue as Float) }
                start()
            }
        }

        private fun stop() {
            animator?.cancel()
            animator = null
        }

        override fun onViewAttachedToWindow(view: View) = start()
        override fun onViewDetachedFromWindow(view: View) = stop()
    }

    fun animateEntrance(view: View, delay: Long = 0) {
        runCatching {
            val animation = AnimationUtils.loadAnimation(view.context, R.anim.item_slide_up_fade)
            animation.startOffset = delay
            view.startAnimation(animation)
        }
    }

    fun animateBounce(view: View) {
        runCatching {
            val animation = AnimationUtils.loadAnimation(view.context, R.anim.button_bounce)
            view.startAnimation(animation)
        }
    }

    fun startPulseGlow(view: View) {
        runCatching {
            val animation = AnimationUtils.loadAnimation(view.context, R.anim.pulse_glow)
            view.startAnimation(animation)
        }
    }

    fun stopPulseGlow(view: View) {
        runCatching {
            view.clearAnimation()
        }
    }
}

fun View.animateEntrance(delay: Long = 0) {
    AnimationUtil.animateEntrance(this, delay)
}

fun View.bounceOnClick(onClick: (View) -> Unit) {
    setOnClickListener { v ->
        AnimationUtil.animateBounce(v)
        onClick(v)
    }
}
