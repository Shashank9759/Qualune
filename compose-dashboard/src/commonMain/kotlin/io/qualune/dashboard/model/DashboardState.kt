package io.qualune.dashboard.model

data class DashboardState(
    val bandwidthHistoryBps: List<Long> = emptyList(),
    val bufferLevelSec: Double = 0.0,
    val currentBitrateBps: Long = 0L,
    val switchLog: List<SwitchLogEntry> = emptyList(),
    val switchCount: Int = 0,
    val rebufferCount: Int = 0,
    val averageBitrateBps: Long = 0L,
    val startupTimeMs: Long? = null,
    val telemetryEventCount: Int = 0,
    val wasCritical: Boolean = false,
)

data class SwitchLogEntry(
    val timeLabel: String,
    val fromBitrateBps: Long?,
    val toBitrateBps: Long,
    val reason: String,
)
