package io.qualune.abr.simulation

import io.qualune.abr.AbrConstants
import io.qualune.abr.AbrEngine
import io.qualune.abr.model.PlaybackState
import io.qualune.abr.model.SubscriptionTier
import io.qualune.abr.model.SwitchReason
import io.qualune.abr.model.UserPolicy
import io.qualune.manifest.model.Representation
import kotlin.random.Random

data class SimulationConfig(
    val durationSec: Double = 60.0,
    val segmentDurationSec: Double = 2.0,
    val initialBufferSec: Double = 15.0,
    val seed: Int = 42,
)

data class SimulationMetrics(
    val rebufferCount: Int,
    val rebufferDurationMs: Long,
    val startupTimeMs: Long,
    val bitrateOscillationCount: Int,
    val averageWatchedBitrateBps: Long,
    val switchCount: Int,
    val criticalBufferEvents: Int,
)

fun interface BandwidthProvider {
    fun bandwidthBps(positionSec: Double, random: Random): Long
}

class AbrPlaybackSimulator(
    private val constants: AbrConstants = AbrConstants(),
) {

    fun simulate(
        engine: AbrEngine,
        representations: List<Representation>,
        config: SimulationConfig,
        bandwidthProvider: BandwidthProvider,
    ): SimulationMetrics {
        engine.reset()
        val random = Random(config.seed)

        var bufferSec = config.initialBufferSec
        var positionSec = 0.0
        var nowMs = 0L
        var rebufferCount = 0
        var rebufferDurationMs = 0L
        var criticalEvents = 0
        var switchCount = 0
        var startupTimeMs = 0L
        var startupRecorded = false

        var lastBitrate: Long? = null
        var lastSwitchDirection: Int? = null
        var oscillationCount = 0

        var watchedBitrateSum = 0L
        var watchedSamples = 0

        while (positionSec < config.durationSec) {
            val bandwidthBps = bandwidthProvider.bandwidthBps(positionSec, random)

            val decision = engine.decide(
                PlaybackState(
                    bufferLevelSec = bufferSec,
                    representations = representations,
                    isLive = false,
                    playbackPositionSec = positionSec,
                    userPolicy = UserPolicy(subscriptionTier = SubscriptionTier.PREMIUM),
                    nowMs = nowMs,
                ),
            )

            if (!startupRecorded && decision.reason != SwitchReason.STARTUP) {
                startupTimeMs = nowMs
                startupRecorded = true
            }

            val selectedBitrate = decision.selectedRepresentation.bitrateBps
            watchedBitrateSum += selectedBitrate
            watchedSamples++

            if (decision.reason !in NON_SWITCH_REASONS &&
                lastBitrate != null &&
                decision.selectedRepresentation.bitrateBps != lastBitrate
            ) {
                switchCount++
                val direction = when {
                    decision.selectedRepresentation.bitrateBps > lastBitrate!! -> 1
                    decision.selectedRepresentation.bitrateBps < lastBitrate!! -> -1
                    else -> 0
                }
                if (direction != 0 && lastSwitchDirection != null && direction != lastSwitchDirection) {
                    oscillationCount++
                }
                if (direction != 0) {
                    lastSwitchDirection = direction
                }
            }
            lastBitrate = decision.selectedRepresentation.bitrateBps

            val downloadSec = config.segmentDurationSec * selectedBitrate.toDouble() / bandwidthBps.toDouble()
            val segmentBytes = (selectedBitrate / 8.0 * config.segmentDurationSec).toLong().coerceAtLeast(1L)
            val downloadMs = (downloadSec * 1000.0).toLong().coerceAtLeast(1L)

            engine.onSegmentDownloaded(segmentBytes, downloadMs)

            val bufferBefore = bufferSec
            bufferSec -= downloadSec
            if (bufferSec < constants.criticalThresholdSec) {
                criticalEvents++
                if (bufferBefore >= constants.criticalThresholdSec) {
                    rebufferCount++
                }
                rebufferDurationMs += ((constants.criticalThresholdSec - bufferSec).coerceAtLeast(0.0) * 1000).toLong()
            }
            bufferSec += config.segmentDurationSec

            positionSec += config.segmentDurationSec
            nowMs += (config.segmentDurationSec * 1000).toLong()
        }

        if (!startupRecorded) {
            startupTimeMs = nowMs
        }

        return SimulationMetrics(
            rebufferCount = rebufferCount,
            rebufferDurationMs = rebufferDurationMs,
            startupTimeMs = startupTimeMs,
            bitrateOscillationCount = oscillationCount,
            averageWatchedBitrateBps = if (watchedSamples > 0) watchedBitrateSum / watchedSamples else 0L,
            switchCount = switchCount,
            criticalBufferEvents = criticalEvents,
        )
    }

    private companion object {
        val NON_SWITCH_REASONS = setOf(
            SwitchReason.NO_CHANGE,
            SwitchReason.HYSTERESIS_BLOCKED,
            SwitchReason.COOLDOWN_BLOCKED,
        )
    }
}
