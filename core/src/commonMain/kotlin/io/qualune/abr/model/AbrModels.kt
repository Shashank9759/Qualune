package io.qualune.abr.model

import io.qualune.manifest.model.Representation

data class AbrInput(
    val estimatedBandwidthBps: Long,
    val bufferLevelSec: Double,
    val currentRepresentation: Representation,
    val availableRepresentations: List<Representation>,
    val isLive: Boolean,
    val playbackPositionSec: Double,
    val userPolicy: UserPolicy,
    val bandwidthSampleCount: Int,
    val nowMs: Long,
    val bufferState: BufferState,
)

data class AbrDecision(
    val selectedRepresentation: Representation,
    val reason: SwitchReason,
    val confidence: Float,
    val timestampMs: Long,
)

enum class SwitchReason {
    STARTUP,
    BANDWIDTH_INCREASE,
    BANDWIDTH_DECREASE,
    BUFFER_CRITICAL,
    BUFFER_LOW,
    BUFFER_HEALTHY_UPGRADE,
    BUSINESS_RULE_CAP,
    HYSTERESIS_BLOCKED,
    COOLDOWN_BLOCKED,
    NO_CHANGE,
}

data class UserPolicy(
    val maxBitrateBps: Long? = null,
    val minBitrateBps: Long? = null,
    val dataSaverMode: Boolean = false,
    val preferLowLatency: Boolean = false,
    val maxResolution: Int? = null,
    val subscriptionTier: SubscriptionTier = SubscriptionTier.FREE,
)

enum class SubscriptionTier {
    FREE,
    BASIC,
    PREMIUM,
}

enum class BufferState {
    CRITICAL,
    LOW,
    HEALTHY,
    HIGH,
}

data class AbrTelemetryEvent(
    val timestampMs: Long,
    val bufferLevelSec: Double,
    val bufferState: BufferState,
    val estimatedBandwidthBps: Long,
    val selectedBitrateBps: Long,
    val previousBitrateBps: Long?,
    val reason: SwitchReason,
    val representationId: String,
)
