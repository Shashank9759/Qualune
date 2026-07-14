package io.qualune.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.qualune.dashboard.model.DashboardState

@Composable
fun QualuneDebugDashboard(
    state: DashboardState,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Qualune Debug",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            QualityBadge(bitrateBps = state.currentBitrateBps)

            BandwidthChart(bandwidthHistoryBps = state.bandwidthHistoryBps)

            BufferGauge(bufferLevelSec = state.bufferLevelSec)

            StatsRow(state = state)

            SwitchLogPanel(entries = state.switchLog)
        }
    }
}

@Composable
private fun QualityBadge(bitrateBps: Long) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = if (bitrateBps > 0) formatQualityLabel(bitrateBps) else "Waiting…",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun StatsRow(state: DashboardState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        StatChip(label = "Switches", value = state.switchCount.toString())
        StatChip(label = "Rebuffers", value = state.rebufferCount.toString())
        StatChip(
            label = "Avg bitrate",
            value = if (state.averageBitrateBps > 0) formatBitrateShort(state.averageBitrateBps) else "—",
        )
        StatChip(
            label = "Startup",
            value = state.startupTimeMs?.let { "${it}ms" } ?: "—",
        )
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
