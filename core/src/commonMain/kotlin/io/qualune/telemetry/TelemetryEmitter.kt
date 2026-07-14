package io.qualune.telemetry

import io.qualune.abr.model.AbrDecision
import io.qualune.abr.model.AbrInput
import io.qualune.abr.model.AbrTelemetryEvent

class TelemetryEmitter(
    private val listener: ((AbrTelemetryEvent) -> Unit)? = null,
) {
    private var previousBitrateBps: Long? = null

    fun emit(decision: AbrDecision, input: AbrInput) {
        val event = AbrTelemetryEvent(
            timestampMs = decision.timestampMs,
            bufferLevelSec = input.bufferLevelSec,
            bufferState = input.bufferState,
            estimatedBandwidthBps = input.estimatedBandwidthBps,
            selectedBitrateBps = decision.selectedRepresentation.bitrateBps,
            previousBitrateBps = previousBitrateBps,
            reason = decision.reason,
            representationId = decision.selectedRepresentation.id,
        )
        previousBitrateBps = decision.selectedRepresentation.bitrateBps
        listener?.invoke(event)
    }

    fun reset() {
        previousBitrateBps = null
    }
}
