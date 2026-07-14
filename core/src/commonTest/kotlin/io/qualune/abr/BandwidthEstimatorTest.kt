package io.qualune.abr

import kotlin.test.Test
import kotlin.test.assertTrue

class BandwidthEstimatorTest {

    @Test
    fun harmonicMean_isConservativeAgainstBandwidthSpikes() {
        val estimator = BandwidthEstimator(windowSize = 5, safetyFactor = 1.0)

        repeat(4) {
            estimator.onSegmentDownloaded(bytesDownloaded = 125_000, downloadDurationMs = 1_000)
        }
        estimator.onSegmentDownloaded(bytesDownloaded = 6_250_000, downloadDurationMs = 1_000)

        val harmonicEstimate = estimator.estimate()
        val arithmeticEstimate = ((4 * 1_000_000.0) + 50_000_000.0) / 5.0

        assertTrue(harmonicEstimate < arithmeticEstimate * 0.5)
        assertTrue(harmonicEstimate < 5_000_000)
    }

    @Test
    fun safetyFactor_reducesEstimate() {
        val estimator = BandwidthEstimator(windowSize = 3, safetyFactor = 0.85)
        estimator.onSegmentDownloaded(bytesDownloaded = 125_000, downloadDurationMs = 1_000)

        assertTrue(estimator.estimate() < 1_000_000)
    }

    @Test
    fun reset_clearsSamples() {
        val estimator = BandwidthEstimator()
        estimator.onSegmentDownloaded(bytesDownloaded = 125_000, downloadDurationMs = 1_000)
        estimator.reset()
        assertTrue(estimator.estimate() == 0L)
        assertTrue(estimator.sampleCount() == 0)
    }
}
