package io.qualune.benchmark

import kotlin.test.Test
import kotlin.test.assertTrue

class BenchmarkRunnerTest {

    @Test
    fun throttledProfile_qualuneHasFewerRebuffersThanExoDefault() {
        val config = io.qualune.abr.simulation.SimulationConfig(
            durationSec = 60.0,
            initialBufferSec = 12.0,
            seed = 7,
        )

        val qualune = BenchmarkRunner.simulate(
            engine = BenchmarkRunner.createQualuneEngine(),
            profile = NetworkProfile.THROTTLED,
            config = config,
        )
        val exoDefault = BenchmarkRunner.simulate(
            engine = BenchmarkRunner.createExoDefaultEngine(),
            profile = NetworkProfile.THROTTLED,
            config = config,
        )

        assertTrue(
            qualune.rebufferCount <= exoDefault.rebufferCount,
            "Qualune rebuffer count (${qualune.rebufferCount}) should be <= ExoPlayer default (${exoDefault.rebufferCount})",
        )
    }

    @Test
    fun throttledProfile_qualuneHasFewerOscillationsThanExoDefault() {
        val config = io.qualune.abr.simulation.SimulationConfig(
            durationSec = 60.0,
            initialBufferSec = 15.0,
            seed = 11,
        )

        val qualune = BenchmarkRunner.simulate(
            engine = BenchmarkRunner.createQualuneEngine(),
            profile = NetworkProfile.THROTTLED,
            config = config,
        )
        val exoDefault = BenchmarkRunner.simulate(
            engine = BenchmarkRunner.createExoDefaultEngine(),
            profile = NetworkProfile.THROTTLED,
            config = config,
        )

        assertTrue(
            qualune.bitrateOscillationCount <= exoDefault.bitrateOscillationCount,
            "Qualune oscillations (${qualune.bitrateOscillationCount}) should be <= ExoPlayer default (${exoDefault.bitrateOscillationCount})",
        )
    }
}
