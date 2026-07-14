package io.qualune.ios

/**
 * Platform-neutral playback surface used by [QualuneAvPlayerBridge].
 * Implemented by [IosAvPlayerAdapter] on iOS.
 */
interface AvPlayerSurface {
    fun replaceStream(url: String, peakBitrateBps: Long)
    fun currentBufferSec(): Double
    fun currentPositionSec(): Double
    fun currentTimeMs(): Long
    fun play()
    fun pause()
}
