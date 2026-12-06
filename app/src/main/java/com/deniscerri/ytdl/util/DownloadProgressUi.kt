package com.deniscerri.ytdl.util

import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import com.deniscerri.ytdl.R
import com.deniscerri.ytdl.database.models.DownloadItem
import com.deniscerri.ytdl.ui.view.NeonProgressView

object DownloadProgressUi {
    fun bind(container: View, item: DownloadItem, progress: Int, output: String) {
        val details = container.findViewById<View>(R.id.download_progress_details) ?: container
        val info = DownloadProgressInfo.from(item, progress, output)
        details.isVisible = info != null
        if (info == null) return

        container.findViewById<NeonProgressView>(R.id.neon_progress)?.setProgress(info.percent, animate = false)
        container.findViewById<TextView>(R.id.progress_percent)?.text = "${info.percent}%"
        container.findViewById<TextView>(R.id.progress_size)?.text = "${info.downloadedText} / ${info.totalText}"
        container.findViewById<TextView>(R.id.progress_speed)?.text = info.speedText
    }
}
