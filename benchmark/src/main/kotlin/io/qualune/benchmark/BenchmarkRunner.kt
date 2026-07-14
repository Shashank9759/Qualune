package io.qualune.benchmark

import io.qualune.abr.AbrEngine
import io.qualune.abr.BandwidthEstimator
import io.qualune.abr.BufferHealthMonitor
import io.qualune.abr.BusinessRulesEngine
import io.qualune.abr.HybridBbaThroughputStrategy
import io.qualune.abr.ThroughputOnlyStrategy
import io.qualune.abr.simulation.AbrPlaybackSimulator
import io.qualune.abr.simulation.BandwidthProvider
import io.qualune.abr.simulation.SimulationConfig
import io.qualune.abr.simulation.SimulationMetrics
import io.qualune.api.AbrStrategyType
import io.qualune.api.QualuneConfig
import io.qualune.api.QualuneEngineFactory
import io.qualune.manifest.model.Representation
import io.qualune.telemetry.TelemetryEmitter

object BenchmarkRunner {

    private val defaultRepresentations = listOf(
        rep("400k", 400_000, 640, 360),
        rep("800k", 800_000, 854, 480),
        rep("1.5M", 1_500_000, 1280, 720),
        rep("2.5M", 2_500_000, 1280, 720),
        rep("4M", 4_000_000, 1920, 1080),
    )

    fun run(
        profiles: List<NetworkProfile> = NetworkProfile.entries,
        runsPerProfile: Int = 10,
        simulationConfig: SimulationConfig = SimulationConfig(),
    ): BenchmarkReport {
        val results = profiles.map { profile ->
            val qualuneSamples = (0 until runsPerProfile).map { runIndex ->
                simulate(
                    engine = createQualuneEngine(),
                    profile = profile,
                    config = simulationConfig.copy(seed = simulationConfig.seed + runIndex),
                )
            }
            val exoSamples = (0 until runsPerProfile).map { runIndex ->
                simulate(
                    engine = createExoDefaultEngine(),
                    profile = profile,
                    config = simulationConfig.copy(seed = simulationConfig.seed + runIndex),
                )
            }
            ProfileBenchmarkResult(
                profile = profile,
                qualune = AggregatedMetrics.average(qualuneSamples),
                exoPlayerDefault = AggregatedMetrics.average(exoSamples),
                runs = runsPerProfile,
            )
        }
        return BenchmarkReport(results)
    }

    fun simulate(
        engine: AbrEngine,
        profile: NetworkProfile,
        config: SimulationConfig = SimulationConfig(),
        representations: List<Representation> = defaultRepresentations,
    ): SimulationMetrics {
        val provider = BandwidthProvider { positionSec, random -> profile.bandwidthAt(positionSec, random) }
        return AbrPlaybackSimulator().simulate(engine, representations, config, provider)
    }

    fun createQualuneEngine(): AbrEngine =
        QualuneEngineFactory.create(QualuneConfig(), AbrStrategyType.HYBRID_BBA_THROUGHPUT)

    fun createExoDefaultEngine(): AbrEngine =
        AbrEngine(
            bandwidthEstimator = BandwidthEstimator(),
            bufferMonitor = BufferHealthMonitor(),
            strategy = ThroughputOnlyStrategy(),
            businessRules = BusinessRulesEngine(),
            telemetry = TelemetryEmitter(),
        )

    private fun rep(id: String, bitrateBps: Long, width: Int, height: Int): Representation =
        Representation(
            id = id,
            bitrateBps = bitrateBps,
            width = width,
            height = height,
            codecs = "avc1.test",
            frameRate = 30f,
            segmentTemplate = null,
            initializationUrl = null,
            mediaPlaylistUrl = null,
        )
}
