package io.qualune.benchmark

import io.qualune.abr.simulation.SimulationMetrics

data class ProfileBenchmarkResult(
    val profile: NetworkProfile,
    val qualune: AggregatedMetrics,
    val exoPlayerDefault: AggregatedMetrics,
    val runs: Int,
)

data class AggregatedMetrics(
    val rebufferCount: Double,
    val rebufferDurationMs: Double,
    val startupTimeMs: Double,
    val bitrateOscillationCount: Double,
    val averageWatchedBitrateBps: Double,
    val switchCount: Double,
    val criticalBufferEvents: Double,
) {
    companion object {
        fun average(samples: List<SimulationMetrics>): AggregatedMetrics {
            if (samples.isEmpty()) return AggregatedMetrics(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
            val n = samples.size.toDouble()
            return AggregatedMetrics(
                rebufferCount = samples.sumOf { it.rebufferCount } / n,
                rebufferDurationMs = samples.sumOf { it.rebufferDurationMs } / n,
                startupTimeMs = samples.sumOf { it.startupTimeMs } / n,
                bitrateOscillationCount = samples.sumOf { it.bitrateOscillationCount } / n,
                averageWatchedBitrateBps = samples.sumOf { it.averageWatchedBitrateBps } / n,
                switchCount = samples.sumOf { it.switchCount } / n,
                criticalBufferEvents = samples.sumOf { it.criticalBufferEvents } / n,
            )
        }
    }
}

data class BenchmarkReport(
    val results: List<ProfileBenchmarkResult>,
) {
    fun formatMarkdown(): String = buildString {
        appendLine("# Qualune Benchmark Results")
        appendLine()
        appendLine("JVM simulation — Qualune hybrid ABR vs throughput-only (ExoPlayer-style default).")
        appendLine("Each profile: ${results.firstOrNull()?.runs ?: 0} runs × 60s playback.")
        appendLine()
        results.forEach { result ->
            appendLine("## ${result.profile.name}")
            appendLine()
            appendLine("| Metric | Qualune | ExoPlayer default | Winner |")
            appendLine("|--------|---------|-------------------|--------|")
            appendRow("Rebuffer count", result.qualune.rebufferCount, result.exoPlayerDefault.rebufferCount, lowerIsBetter = true)
            appendRow("Rebuffer duration (ms)", result.qualune.rebufferDurationMs, result.exoPlayerDefault.rebufferDurationMs, lowerIsBetter = true)
            appendRow("Startup time (ms)", result.qualune.startupTimeMs, result.exoPlayerDefault.startupTimeMs, lowerIsBetter = true)
            appendRow("Bitrate oscillations", result.qualune.bitrateOscillationCount, result.exoPlayerDefault.bitrateOscillationCount, lowerIsBetter = true)
            appendRow("Avg watched bitrate (bps)", result.qualune.averageWatchedBitrateBps, result.exoPlayerDefault.averageWatchedBitrateBps, lowerIsBetter = false)
            appendRow("Switch count", result.qualune.switchCount, result.exoPlayerDefault.switchCount, lowerIsBetter = true)
            appendLine()
        }
    }

    private fun StringBuilder.appendRow(
        label: String,
        qualune: Double,
        exo: Double,
        lowerIsBetter: Boolean,
    ) {
        val winner = when {
            qualune == exo -> "Tie"
            lowerIsBetter && qualune < exo -> "Qualune"
            !lowerIsBetter && qualune > exo -> "Qualune"
            lowerIsBetter && qualune > exo -> "ExoPlayer"
            else -> "ExoPlayer"
        }
        appendLine("| $label | ${"%.2f".format(qualune)} | ${"%.2f".format(exo)} | $winner |")
    }
}
