package io.qualune.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun BandwidthChart(
    bandwidthHistoryBps: List<Long>,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "Bandwidth",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    if (bandwidthHistoryBps.isEmpty()) {
        Text(
            text = "Waiting for samples…",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.height(80.dp),
        )
        return
    }

    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    val maxBps = bandwidthHistoryBps.max().coerceAtLeast(1L).toFloat()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp),
    ) {
        val width = size.width
        val height = size.height
        val stepX = if (bandwidthHistoryBps.size <= 1) width else width / (bandwidthHistoryBps.size - 1)

        drawLine(
            color = gridColor,
            start = Offset(0f, height),
            end = Offset(width, height),
            strokeWidth = 1f,
        )

        val path = Path()
        bandwidthHistoryBps.forEachIndexed { index, bps ->
            val x = index * stepX
            val y = height - (bps / maxBps) * height * 0.9f
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 3f))
    }
}

internal fun formatBitrateShort(bps: Long): String {
    return when {
        bps >= 1_000_000 -> "${bps / 1_000_000.0}M"
        bps >= 1_000 -> "${bps / 1_000}k"
        else -> "${bps}bps"
    }
}

internal fun formatQualityLabel(bitrateBps: Long): String {
    val resolution = when {
        bitrateBps >= 3_000_000 -> "1080p"
        bitrateBps >= 1_500_000 -> "720p"
        bitrateBps >= 700_000 -> "480p"
        else -> "360p"
    }
    val mbps = bitrateBps / 1_000_000.0
    return "$resolution @ ${"%.1f".format(mbps)} Mbps"
}
