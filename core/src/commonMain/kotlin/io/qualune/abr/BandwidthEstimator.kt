package io.qualune.abr

class BandwidthEstimator(
    private val windowSize: Int = 5,
    private val safetyFactor: Double = 0.85,
) {
    private val samples = ArrayDeque<Double>()

    fun onSegmentDownloaded(bytesDownloaded: Long, downloadDurationMs: Long) {
        if (downloadDurationMs <= 0) return
        val bps = (bytesDownloaded * 8.0) / (downloadDurationMs / 1000.0)
        samples.addLast(bps)
        while (samples.size > windowSize) {
            samples.removeFirst()
        }
    }

    fun estimate(): Long {
        if (samples.isEmpty()) return 0L
        // Harmonic mean is more conservative than arithmetic mean when spikes occur.
        val harmonicMean = samples.size / samples.sumOf { 1.0 / it }
        return (harmonicMean * safetyFactor).toLong()
    }

    fun sampleCount(): Int = samples.size

    fun reset() {
        samples.clear()
    }
}
