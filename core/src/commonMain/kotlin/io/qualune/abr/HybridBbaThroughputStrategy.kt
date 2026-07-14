package io.qualune.abr

import io.qualune.abr.model.AbrDecision
import io.qualune.abr.model.AbrInput
import io.qualune.abr.model.BufferState
import io.qualune.abr.model.SwitchReason
import io.qualune.manifest.model.Representation
import kotlin.math.min

class HybridBbaThroughputStrategy(
    private val constants: AbrConstants = AbrConstants(),
) : AbrStrategy {

    override fun decide(input: AbrInput, lastSwitchTimeMs: Long): AbrDecision {
        val reps = input.availableRepresentations
        val current = input.currentRepresentation
        val timestampMs = input.nowMs

        if (reps.isEmpty()) {
            return AbrDecision(current, SwitchReason.NO_CHANGE, 1f, timestampMs)
        }

        val startupDecision = startupDecision(input, reps, current, timestampMs)
        if (startupDecision != null) {
            return startupDecision
        }

        val bypassCooldown = input.bufferState == BufferState.CRITICAL
        val bandwidthEmergency = input.estimatedBandwidthBps <
            (current.bitrateBps * constants.downgradeBandwidthRatio).toLong()
        val canSwitch = bypassCooldown || bandwidthEmergency ||
            (timestampMs - lastSwitchTimeMs >= constants.switchCooldownMs)

        val (rawCandidate, rawReason) = pickCandidate(input, reps)

        var candidate = rawCandidate
        var reason = rawReason

        if (candidate.bitrateBps > current.bitrateBps) {
            val requiredBandwidth = (candidate.bitrateBps * constants.upgradeHeadroom).toLong()
            if (input.estimatedBandwidthBps < requiredBandwidth) {
                candidate = current
                reason = SwitchReason.HYSTERESIS_BLOCKED
            }
        } else if (candidate.bitrateBps < current.bitrateBps) {
            val bandwidthTriggered = input.estimatedBandwidthBps <
                (current.bitrateBps * constants.downgradeBandwidthRatio).toLong()
            val bufferTriggered = input.bufferLevelSec < constants.downgradeBufferSec
            if (!bandwidthTriggered && !bufferTriggered) {
                candidate = current
                reason = SwitchReason.HYSTERESIS_BLOCKED
            }
        }

        if (!bypassCooldown && !canSwitch && candidate.bitrateBps != current.bitrateBps) {
            candidate = current
            reason = SwitchReason.COOLDOWN_BLOCKED
        }

        if (candidate.bitrateBps == current.bitrateBps && reason !in BLOCKED_REASONS) {
            reason = SwitchReason.NO_CHANGE
        } else if (candidate.bitrateBps > current.bitrateBps && reason !in BLOCKED_REASONS) {
            reason = when (input.bufferState) {
                BufferState.HIGH -> SwitchReason.BUFFER_HEALTHY_UPGRADE
                else -> SwitchReason.BANDWIDTH_INCREASE
            }
        } else if (candidate.bitrateBps < current.bitrateBps && reason !in BLOCKED_REASONS) {
            reason = when (input.bufferState) {
                BufferState.CRITICAL -> SwitchReason.BUFFER_CRITICAL
                BufferState.LOW -> SwitchReason.BUFFER_LOW
                else -> SwitchReason.BANDWIDTH_DECREASE
            }
        }

        return AbrDecision(
            selectedRepresentation = candidate,
            reason = reason,
            confidence = computeConfidence(input.estimatedBandwidthBps, candidate.bitrateBps),
            timestampMs = timestampMs,
        )
    }

    private fun startupDecision(
        input: AbrInput,
        reps: List<Representation>,
        current: Representation,
        timestampMs: Long,
    ): AbrDecision? {
        if (input.playbackPositionSec >= constants.startupPositionSec) return null
        if (input.bandwidthSampleCount >= constants.startupMinSamples) return null

        val capBps = (input.estimatedBandwidthBps * constants.startupBitrateFraction).toLong()
        val candidate = highestAtOrBelow(reps, capBps) ?: reps.first()
        return AbrDecision(
            selectedRepresentation = candidate,
            reason = SwitchReason.STARTUP,
            confidence = computeConfidence(input.estimatedBandwidthBps, candidate.bitrateBps),
            timestampMs = timestampMs,
        )
    }

    private fun pickCandidate(
        input: AbrInput,
        reps: List<Representation>,
    ): Pair<Representation, SwitchReason> {
        val utilization = when (input.bufferState) {
            BufferState.CRITICAL -> constants.bandwidthUtilizationCritical
            BufferState.LOW -> constants.bandwidthUtilizationLow
            BufferState.HIGH, BufferState.HEALTHY -> constants.bandwidthUtilizationHealthy
        }
        val reason = when (input.bufferState) {
            BufferState.CRITICAL -> SwitchReason.BUFFER_CRITICAL
            BufferState.LOW -> SwitchReason.BUFFER_LOW
            BufferState.HIGH -> SwitchReason.BUFFER_HEALTHY_UPGRADE
            BufferState.HEALTHY -> SwitchReason.BANDWIDTH_INCREASE
        }
        val capBps = (input.estimatedBandwidthBps * utilization).toLong()
        val candidate = highestAtOrBelow(reps, capBps) ?: reps.first()
        return candidate to reason
    }

    private fun highestAtOrBelow(reps: List<Representation>, capBps: Long): Representation? =
        reps.filter { it.bitrateBps <= capBps }.maxByOrNull { it.bitrateBps }

    private fun computeConfidence(estimatedBandwidthBps: Long, selectedBitrateBps: Long): Float {
        if (selectedBitrateBps <= 0) return 0f
        return min(1f, estimatedBandwidthBps.toFloat() / selectedBitrateBps.toFloat())
    }

    private companion object {
        val BLOCKED_REASONS = setOf(
            SwitchReason.HYSTERESIS_BLOCKED,
            SwitchReason.COOLDOWN_BLOCKED,
        )
    }
}
