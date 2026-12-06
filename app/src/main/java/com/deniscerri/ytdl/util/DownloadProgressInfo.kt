package com.deniscerri.ytdl.util

import com.deniscerri.ytdl.database.models.DownloadItem
import java.util.Locale

data class DownloadProgressInfo(
    val percent: Int,
    val downloadedText: String,
    val totalText: String,
    val speedText: String
) {
    val displayText: String
        get() = "$percent%  •  $downloadedText / $totalText  •  $speedText"

    companion object {
        private val totalSizeRegex = Regex("""(?i)\b[\d,.]+%\s+of\s+~?([\d,.]+)\s*(B|KiB|MiB|GiB|TiB|KB|MB|GB|TB)\b""")
        private val speedRegex = Regex("""(?i)\bat\s+([\d,.]+)\s*(B|KiB|MiB|GiB|TiB|KB|MB|GB|TB)/s\b""")
        private val percentRegex = Regex("""\b(\d+(?:\.\d+)?)%""")

        fun from(item: DownloadItem, progress: Int, output: String): DownloadProgressInfo? {
            val sizeInOutput = totalSizeRegex.find(output)?.let {
                parseBytes(it.groupValues[1], it.groupValues[2])
            } ?: 0L
            val totalBytes = sizeInOutput.takeIf { it > 0L } ?: item.format.filesize
            val speed = speedRegex.find(output)?.let {
                parseBytes(it.groupValues[1], it.groupValues[2])
            }
            if (totalBytes <= 1L && speed == null && progress <= 0 && percentRegex.find(output) == null) return null

            val safeProgress = progress.coerceIn(0, 100)
            val downloaded = if (totalBytes > 1L) totalBytes * safeProgress / 100L else 0L
            return DownloadProgressInfo(
                safeProgress,
                if (totalBytes > 1L) formatSize(downloaded) else "—",
                if (totalBytes > 1L) formatSize(totalBytes) else "—",
                speed?.let(::formatSpeed) ?: "—"
            )
        }

        private fun parseBytes(value: String, unit: String): Long? {
            val amount = value.replace(",", "").toDoubleOrNull() ?: return null
            val normalized = unit.lowercase(Locale.US)
            val power = when (normalized) {
                "b" -> 0
                "kb", "kib" -> 1
                "mb", "mib" -> 2
                "gb", "gib" -> 3
                "tb", "tib" -> 4
                else -> return null
            }
            val base = if (normalized.endsWith("ib") || normalized == "b") 1024.0 else 1000.0
            return (amount * Math.pow(base, power.toDouble())).toLong()
        }

        private fun formatSize(bytes: Long): String {
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            var size = bytes.toDouble().coerceAtLeast(0.0)
            var unit = 0
            while (size >= 1024.0 && unit < units.lastIndex) {
                size /= 1024.0
                unit++
            }
            return String.format(Locale.US, if (unit == 0) "%.0f %s" else "%.1f %s", size, units[unit])
        }

        private fun formatSpeed(bytesPerSecond: Long): String = "${formatSize(bytesPerSecond)}/s"
    }
}
