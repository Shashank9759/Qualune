package io.qualune.api

import io.qualune.abr.AbrConstants
import io.qualune.abr.AbrEngine
import io.qualune.abr.AbrStrategy
import io.qualune.abr.BandwidthEstimator
import io.qualune.abr.BufferHealthMonitor
import io.qualune.abr.BusinessRulesEngine
import io.qualune.abr.HybridBbaThroughputStrategy
import io.qualune.abr.ThroughputOnlyStrategy
import io.qualune.telemetry.TelemetryEmitter

object QualuneEngineFactory {

    fun create(config: QualuneConfig): AbrEngine = create(config, config.abrStrategy)

    fun create(config: QualuneConfig, strategyType: AbrStrategyType): AbrEngine {
        val constants = config.toAbrConstants()
        val strategy: AbrStrategy = when (strategyType) {
            AbrStrategyType.HYBRID_BBA_THROUGHPUT -> HybridBbaThroughputStrategy(constants)
            AbrStrategyType.THROUGHPUT_ONLY -> ThroughputOnlyStrategy()
            AbrStrategyType.BUFFER_ONLY -> HybridBbaThroughputStrategy(constants)
        }
        return AbrEngine(
            bandwidthEstimator = BandwidthEstimator(
                windowSize = config.bandwidthWindowSize,
                safetyFactor = config.bandwidthSafetyFactor,
            ),
            bufferMonitor = BufferHealthMonitor(constants),
            strategy = strategy,
            businessRules = BusinessRulesEngine(),
            telemetry = TelemetryEmitter(config.telemetryListener),
        )
    }
}
