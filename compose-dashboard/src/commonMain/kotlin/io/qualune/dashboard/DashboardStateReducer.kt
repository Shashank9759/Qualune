package io.qualune.dashboard

import io.qualune.abr.model.AbrTelemetryEvent
import io.qualune.abr.model.SwitchReason
import io.qualune.dashboard.model.DashboardState
import io.qualune.dashboard.model.SwitchLogEntry

object DashboardStateReducer {

    private const val MAX_BANDWIDTH_POINTS = 60
    private const val MAX_LOG_ENTRIES = 50
    private const val CRITICAL_BUFFER_SEC = 4.0

    private val nonSwitchReasons = setOf(
        SwitchReason.NO_CHANGE,
        SwitchReason.HYSTERESIS_BLOCKED,
        SwitchReason.COOLDOWN_BLOCKED,
    )

    fun reduce(current: DashboardState, event: AbrTelemetryEvent, sessionStartMs: Long): DashboardState {
        val bandwidthHistory = (current.bandwidthHistoryBps + event.estimatedBandwidthBps)
            .takeLast(MAX_BANDWIDTH_POINTS)

        val isSwitch = event.reason !in nonSwitchReasons &&
            event.previousBitrateBps != null &&
            event.previousBitrateBps != event.selectedBitrateBps

        val switchLog = if (isSwitch) {
            (current.switchLog + SwitchLogEntry(
                timeLabel = formatTime(event.timestampMs),
                fromBitrateBps = event.previousBitrateBps,
                toBitrateBps = event.selectedBitrateBps,
                reason = event.reason.name,
            )).takeLast(MAX_LOG_ENTRIES)
        } else {
            current.switchLog
        }

        val isCritical = event.bufferLevelSec < CRITICAL_BUFFER_SEC
        val rebufferCount = if (isCritical && !current.wasCritical) {
            current.rebufferCount + 1
        } else {
            current.rebufferCount
        }

        val eventCount = current.telemetryEventCount + 1
        val averageBitrate = if (event.selectedBitrateBps > 0) {
            ((current.averageBitrateBps * current.telemetryEventCount) + event.selectedBitrateBps) / eventCount
        } else {
            current.averageBitrateBps
        }

        val startupTimeMs = current.startupTimeMs ?: run {
            if (event.reason != SwitchReason.STARTUP && sessionStartMs > 0) {
                event.timestampMs - sessionStartMs
            } else {
                null
            }
        }

        return current.copy(
            bandwidthHistoryBps = bandwidthHistory,
            bufferLevelSec = event.bufferLevelSec,
            currentBitrateBps = event.selectedBitrateBps,
            switchLog = switchLog,
            switchCount = current.switchCount + if (isSwitch) 1 else 0,
            rebufferCount = rebufferCount,
            averageBitrateBps = averageBitrate,
            startupTimeMs = startupTimeMs,
            telemetryEventCount = eventCount,
            wasCritical = isCritical,
        )
    }

    private fun formatTime(timestampMs: Long): String {
        val totalSeconds = (timestampMs / 1000) % (24 * 60 * 60)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return "${hours.toString().padStart(2, '0')}:" +
            "${minutes.toString().padStart(2, '0')}:" +
            seconds.toString().padStart(2, '0')
    }
}
