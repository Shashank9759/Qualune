package io.qualune.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun BufferGauge(
    bufferLevelSec: Double,
    modifier: Modifier = Modifier,
    maxBufferSec: Double = 30.0,
) {
    val fraction = (bufferLevelSec / maxBufferSec).toFloat().coerceIn(0f, 1f)
    val color = when {
        bufferLevelSec < 4.0 -> Color(0xFFE53935)
        bufferLevelSec < 8.0 -> Color(0xFFFFB300)
        else -> Color(0xFF43A047)
    }

    Text(
        text = "Buffer: ${"%.1f".format(bufferLevelSec)}s",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction)
                .clip(RoundedCornerShape(8.dp))
                .background(color),
        )
    }
}
