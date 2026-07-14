package io.qualune.ios

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.isPlaybackLikelyToKeepUp
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.preferredPeakBitRate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.CoreMedia.CMTimeGetSeconds
import platform.Foundation.NSURL

/**
 * AVPlayer adapter — swaps [AVPlayerItem] when Qualune selects a new HLS variant.
 */
@OptIn(ExperimentalForeignApi::class)
class IosAvPlayerAdapter(
    private val bridge: QualuneAvPlayerBridge,
) : AvPlayerSurface {

    val player: AVPlayer = AVPlayer()

    suspend fun play(masterUrl: String) {
        // Start immediately with the master playlist; AVPlayer handles multivariant HLS natively.
        replaceStream(masterUrl, 0L)
        player.play()

        bridge.loadManifest(masterUrl)
        bridge.evaluateAndApply(this)
    }

    fun pausePlayback() {
        player.pause()
    }

    fun release() {
        player.pause()
        player.replaceCurrentItemWithPlayerItem(null)
        bridge.reset()
    }

    fun tick() {
        bridge.evaluateAndApply(this)
    }

    override fun replaceStream(url: String, peakBitrateBps: Long) {
        val nsUrl = NSURL.URLWithString(url) ?: return
        val item = AVPlayerItem(uRL = nsUrl)
        if (peakBitrateBps > 0) {
            item.preferredPeakBitRate = peakBitrateBps.toDouble()
        }
        player.replaceCurrentItemWithPlayerItem(item)
    }

    override fun currentBufferSec(): Double {
        // v1: AVPlayer buffer depth requires KVO on loadedTimeRanges — estimated here for ABR input.
        val item = player.currentItem ?: return 0.0
        return if (item.isPlaybackLikelyToKeepUp()) 12.0 else 4.0
    }

    override fun currentPositionSec(): Double {
        val seconds = CMTimeGetSeconds(player.currentTime())
        return if (seconds.isNaN()) 0.0 else seconds
    }

    override fun currentTimeMs(): Long = (currentPositionSec() * 1000).toLong()

    override fun play() {
        player.play()
    }

    override fun pause() {
        player.pause()
    }
}
