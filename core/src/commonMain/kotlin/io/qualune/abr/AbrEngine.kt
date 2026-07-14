package io.qualune.abr

import io.qualune.abr.model.AbrDecision
import io.qualune.abr.model.AbrInput
import io.qualune.abr.model.PlaybackState
import io.qualune.abr.model.SwitchReason
import io.qualune.manifest.model.Representation
import io.qualune.telemetry.TelemetryEmitter

class AbrEngine(
    private val bandwidthEstimator: BandwidthEstimator,
    private val bufferMonitor: BufferHealthMonitor,
    private val strategy: AbrStrategy,
    private val businessRules: BusinessRulesEngine,
    private val telemetry: TelemetryEmitter,
) {
    private var lastSwitchTimeMs: Long = 0L
    private var currentRepresentation: Representation? = null

    fun onSegmentDownloaded(bytes: Long, durationMs: Long) {
        bandwidthEstimator.onSegmentDownloaded(bytes, durationMs)
    }

    fun decide(input: PlaybackState): AbrDecision {
        val filteredReps = businessRules.apply(input.userPolicy, input.representations)
        val current = resolveCurrentRepresentation(filteredReps)
        val bufferState = bufferMonitor.getState(input.bufferLevelSec, input.isLive)
        val estimatedBandwidth = bandwidthEstimator.estimate()

        val abrInput = AbrInput(
            estimatedBandwidthBps = estimatedBandwidth,
            bufferLevelSec = input.bufferLevelSec,
            currentRepresentation = current,
            availableRepresentations = filteredReps,
            isLive = input.isLive,
            playbackPositionSec = input.playbackPositionSec,
            userPolicy = input.userPolicy,
            bandwidthSampleCount = bandwidthEstimator.sampleCount(),
            nowMs = input.nowMs,
            bufferState = bufferState,
        )

        val businessRuleCapped = current.bitrateBps != (currentRepresentation?.bitrateBps) &&
            currentRepresentation != null &&
            filteredReps.none { it.id == currentRepresentation?.id }

        val decision = strategy.decide(abrInput, lastSwitchTimeMs)
        val finalDecision = if (businessRuleCapped && decision.reason == SwitchReason.NO_CHANGE) {
            decision.copy(
                selectedRepresentation = current,
                reason = SwitchReason.BUSINESS_RULE_CAP,
            )
        } else {
            decision
        }

        if (finalDecision.selectedRepresentation != currentRepresentation &&
            finalDecision.reason !in NON_SWITCH_REASONS
        ) {
            lastSwitchTimeMs = finalDecision.timestampMs
            currentRepresentation = finalDecision.selectedRepresentation
        } else if (currentRepresentation == null) {
            currentRepresentation = finalDecision.selectedRepresentation
        }

        telemetry.emit(finalDecision, abrInput)
        return finalDecision
    }

    fun reset() {
        bandwidthEstimator.reset()
        telemetry.reset()
        lastSwitchTimeMs = 0L
        currentRepresentation = null
    }

    fun getCurrentRepresentation(): Representation? = currentRepresentation

    private fun resolveCurrentRepresentation(filteredReps: List<Representation>): Representation {
        val existing = currentRepresentation
        if (existing != null && filteredReps.any { it.id == existing.id }) {
            return existing
        }
        return filteredReps.first()
    }

    private companion object {
        val NON_SWITCH_REASONS = setOf(
            SwitchReason.HYSTERESIS_BLOCKED,
            SwitchReason.COOLDOWN_BLOCKED,
            SwitchReason.NO_CHANGE,
        )
    }
}
