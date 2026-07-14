package io.qualune.dashboard

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.qualune.dashboard.model.SwitchLogEntry

@Composable
fun SwitchLogPanel(
    entries: List<SwitchLogEntry>,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "Switch log",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    if (entries.isEmpty()) {
        Text(
            text = "No quality switches yet",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 120.dp),
    ) {
        items(entries.reversed()) { entry ->
            val from = entry.fromBitrateBps?.let(::formatBitrateShort) ?: "—"
            val to = formatBitrateShort(entry.toBitrateBps)
            Text(
                text = "${entry.timeLabel} — $from → $to — ${entry.reason}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
