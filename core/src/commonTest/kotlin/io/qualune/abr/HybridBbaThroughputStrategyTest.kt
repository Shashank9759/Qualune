package io.qualune.abr

import io.qualune.abr.model.AbrInput
import io.qualune.abr.model.BufferState
import io.qualune.abr.model.SubscriptionTier
import io.qualune.abr.model.SwitchReason
import io.qualune.abr.model.UserPolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HybridBbaThroughputStrategyTest {

    private val strategy = HybridBbaThroughputStrategy()
    private val reps = AbrTestFixtures.representations

    @Test
    fun bufferCritical_selectsHighestSafeQualityBelowBandwidthCap() {
        val current = reps[4]
        val input = abrInput(
            bandwidthBps = 2_000_000,
            bufferSec = 2.0,
            bufferState = BufferState.CRITICAL,
            current = current,
        )

        val decision = strategy.decide(input, lastSwitchTimeMs = 0L)

        assertTrue(decision.selectedRepresentation.bitrateBps <= 1_400_000)
        assertEquals(SwitchReason.BUFFER_CRITICAL, decision.reason)
    }

    @Test
    fun hysteresis_blocksUpgradeWhenBandwidthBarelySufficient() {
        val current = reps[2] // 1.5M
        val input = abrInput(
            bandwidthBps = 2_800_000,
            bufferSec = 25.0,
            bufferState = BufferState.HIGH,
            current = current,
        )

        val decision = strategy.decide(input, lastSwitchTimeMs = 0L)

        assertEquals(current, decision.selectedRepresentation)
        assertEquals(SwitchReason.HYSTERESIS_BLOCKED, decision.reason)
    }

    @Test
    fun cooldown_preventsSwitchWithinEightSeconds() {
        val current = reps[0]
        val nowMs = 10_000L
        val input = abrInput(
            bandwidthBps = 5_500_000,
            bufferSec = 25.0,
            bufferState = BufferState.HIGH,
            current = current,
            nowMs = nowMs,
        )

        val decision = strategy.decide(input, lastSwitchTimeMs = nowMs - 2_000)

        assertEquals(current, decision.selectedRepresentation)
        assertEquals(SwitchReason.COOLDOWN_BLOCKED, decision.reason)
    }

    @Test
    fun businessRules_freeTierCapsAtOnePointFiveMbps() {
        val rules = BusinessRulesEngine()
        val filtered = rules.apply(UserPolicy(subscriptionTier = SubscriptionTier.FREE), reps)

        assertTrue(filtered.all { it.bitrateBps <= 1_500_000 })
        assertEquals(3, filtered.size)
    }

    private fun abrInput(
        bandwidthBps: Long,
        bufferSec: Double,
        bufferState: BufferState,
        current: io.qualune.manifest.model.Representation,
        nowMs: Long = 1_000L,
    ) = AbrInput(
        estimatedBandwidthBps = bandwidthBps,
        bufferLevelSec = bufferSec,
        currentRepresentation = current,
        availableRepresentations = reps,
        isLive = false,
        playbackPositionSec = 30.0,
        userPolicy = UserPolicy(subscriptionTier = SubscriptionTier.PREMIUM),
        bandwidthSampleCount = 5,
        nowMs = nowMs,
        bufferState = bufferState,
    )
}
