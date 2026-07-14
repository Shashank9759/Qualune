package io.qualune.abr

import io.qualune.abr.model.AbrDecision
import io.qualune.abr.model.AbrInput
import io.qualune.abr.model.SwitchReason
import io.qualune.manifest.model.Representation
import kotlin.math.min

/**
 * Approximates ExoPlayer default adaptive track selection: throughput-based with no hysteresis or cooldown.
 */
class ThroughputOnlyStrategy(
    private val utilization: Double = 0.90,
    private val safetyFactor: Double = 0.85,
) : AbrStrategy {

    override fun decide(input: AbrInput, lastSwitchTimeMs: Long): AbrDecision {
        val reps = input.availableRepresentations
        if (reps.isEmpty()) {
            return AbrDecision(
                selectedRepresentation = input.currentRepresentation,
                reason = SwitchReason.NO_CHANGE,
                confidence = 1f,
                timestampMs = input.nowMs,
            )
        }

        val capBps = (input.estimatedBandwidthBps * utilization * safetyFactor).toLong()
        val candidate = reps.filter { it.bitrateBps <= capBps }.maxByOrNull { it.bitrateBps }
            ?: reps.first()

        val reason = when {
            candidate.bitrateBps > input.currentRepresentation.bitrateBps -> SwitchReason.BANDWIDTH_INCREASE
            candidate.bitrateBps < input.currentRepresentation.bitrateBps -> SwitchReason.BANDWIDTH_DECREASE
            else -> SwitchReason.NO_CHANGE
        }

        return AbrDecision(
            selectedRepresentation = candidate,
            reason = reason,
            confidence = min(1f, input.estimatedBandwidthBps.toFloat() / candidate.bitrateBps.coerceAtLeast(1).toFloat()),
            timestampMs = input.nowMs,
        )
    }
}
