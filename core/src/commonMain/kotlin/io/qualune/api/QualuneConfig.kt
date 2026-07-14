package io.qualune.api

import io.qualune.abr.AbrConstants
import io.qualune.abr.model.AbrTelemetryEvent
import io.qualune.abr.model.UserPolicy
import io.qualune.drm.DrmLicenseProvider

enum class AbrStrategyType {
    HYBRID_BBA_THROUGHPUT,
    THROUGHPUT_ONLY,
    BUFFER_ONLY,
}

data class QualuneConfig(
    val abrStrategy: AbrStrategyType = AbrStrategyType.HYBRID_BBA_THROUGHPUT,
    val userPolicy: UserPolicy = UserPolicy(),
    val bandwidthWindowSize: Int = 5,
    val bandwidthSafetyFactor: Double = 0.85,
    val switchCooldownMs: Long = 8_000,
    val upgradeHeadroom: Double = 1.30,
    val telemetryListener: ((AbrTelemetryEvent) -> Unit)? = null,
    val enableDebugDashboard: Boolean = false,
    val drmLicenseProvider: DrmLicenseProvider? = null,
) {
    fun toAbrConstants(): AbrConstants = AbrConstants(
        upgradeHeadroom = upgradeHeadroom,
        switchCooldownMs = switchCooldownMs,
    )
}
