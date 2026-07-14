package io.qualune.abr

import io.qualune.abr.model.PlaybackState
import io.qualune.abr.model.SubscriptionTier
import io.qualune.abr.model.UserPolicy
import io.qualune.telemetry.TelemetryEmitter
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

class AbrEngineSimulationTest {

    @Test
    fun flappingNetwork_producesZeroCriticalBufferStates() {
        val engine = createEngine()
        val reps = AbrTestFixtures.representations
        val random = Random(42)
        val constants = AbrConstants()

        var bufferSec = 20.0
        var positionSec = 0.0
        var nowMs = 0L
        var criticalStates = 0
        val segmentDurationSec = 2.0

        while (positionSec < 60.0) {
            val bandwidthBps = flappingBandwidthBps(positionSec, random)

            val decision = engine.decide(
                PlaybackState(
                    bufferLevelSec = bufferSec,
                    representations = reps,
                    isLive = false,
                    playbackPositionSec = positionSec,
                    userPolicy = UserPolicy(subscriptionTier = SubscriptionTier.PREMIUM),
                    nowMs = nowMs,
                ),
            )

            val selectedBitrate = decision.selectedRepresentation.bitrateBps
            val downloadSec = segmentDurationSec * selectedBitrate.toDouble() / bandwidthBps.toDouble()
            val segmentBytes = (selectedBitrate / 8.0 * segmentDurationSec).toLong().coerceAtLeast(1L)
            val downloadMs = (downloadSec * 1000.0).toLong().coerceAtLeast(1L)

            engine.onSegmentDownloaded(segmentBytes, downloadMs)

            bufferSec -= downloadSec
            if (bufferSec < constants.criticalThresholdSec) {
                criticalStates++
            }
            bufferSec += segmentDurationSec

            positionSec += segmentDurationSec
            nowMs += (segmentDurationSec * 1000).toLong()
        }

        assertEquals(0, criticalStates, "Expected zero CRITICAL buffer states, got $criticalStates")
    }

    private fun createEngine(): AbrEngine =
        AbrEngine(
            bandwidthEstimator = BandwidthEstimator(),
            bufferMonitor = BufferHealthMonitor(),
            strategy = HybridBbaThroughputStrategy(),
            businessRules = BusinessRulesEngine(),
            telemetry = TelemetryEmitter(),
        )

    private fun flappingBandwidthBps(positionSec: Double, random: Random): Long {
        val base = when {
            positionSec < 20.0 -> 5_000_000L
            positionSec < 40.0 -> 800_000L
            else -> 5_000_000L
        }
        val jitter = 1.0 + ((random.nextDouble() * 2.0) - 1.0) * 0.60
        return (base * jitter).toLong().coerceAtLeast(100_000L)
    }
}
