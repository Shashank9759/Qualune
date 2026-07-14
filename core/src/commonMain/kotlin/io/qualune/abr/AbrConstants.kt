package io.qualune.abr

data class AbrConstants(
    val upgradeHeadroom: Double = 1.30,
    val downgradeBandwidthRatio: Double = 0.80,
    val downgradeBufferSec: Double = 6.0,
    val switchCooldownMs: Long = 8_000,
    val startupBitrateFraction: Double = 0.50,
    val bandwidthUtilizationHealthy: Double = 0.90,
    val bandwidthUtilizationLow: Double = 0.75,
    val bandwidthUtilizationCritical: Double = 0.70,
    val criticalThresholdSec: Double = 4.0,
    val lowThresholdSec: Double = 8.0,
    val highThresholdSec: Double = 20.0,
    val liveCriticalThresholdSec: Double = 2.0,
    val liveLowThresholdSec: Double = 4.0,
    val liveHighThresholdSec: Double = 8.0,
    val startupPositionSec: Double = 10.0,
    val startupMinSamples: Int = 3,
)
