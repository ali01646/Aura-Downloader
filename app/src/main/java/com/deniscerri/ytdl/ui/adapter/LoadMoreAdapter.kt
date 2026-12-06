package com.deniscerri.ytdl.ui.adapter

import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.deniscerri.ytdl.R
import com.google.android.material.button.MaterialButton

class LoadMoreAdapter(
    private val onLoadMore: () -> Unit
) : RecyclerView.Adapter<LoadMoreAdapter.LoadMoreViewHolder>() {
    private var isVisible = false
    private var isLoading = false

    fun setState(visible: Boolean, loading: Boolean) {
        if (isVisible == visible && isLoading == loading) return
        val wasVisible = isVisible
        isVisible = visible
        isLoading = loading
        when {
            !wasVisible && isVisible -> notifyItemInserted(0)
            wasVisible && !isVisible -> notifyItemRemoved(0)
            isVisible -> notifyItemChanged(0)
        }
    }

    override fun getItemCount() = if (isVisible) 1 else 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoadMoreViewHolder {
        val context = parent.context
        val button = MaterialButton(context)
        button.textSize = 14f
        button.isAllCaps = false
        button.setIconResource(R.drawable.baseline_expand_more_24)
        button.iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
        button.setOnClickListener { if (!isLoading) onLoadMore() }
        val frame = FrameLayout(context).apply {
            val margin = (16 * resources.displayMetrics.density).toInt()
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(margin, margin / 2, margin, margin)
            }
            addView(button, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ))
        }
        return LoadMoreViewHolder(frame, button)
    }

    override fun onBindViewHolder(holder: LoadMoreViewHolder, position: Int) {
        holder.bind(isLoading)
    }

    inner class LoadMoreViewHolder(
        itemView: FrameLayout,
        private val button: MaterialButton
    ) : RecyclerView.ViewHolder(itemView) {
        fun bind(loading: Boolean) {
            button.setText(if (loading) R.string.loading else R.string.load_more)
            button.isEnabled = !loading
            button.icon = null
        }
    }
}
