package io.qualune.ios

import io.qualune.abr.model.SubscriptionTier
import io.qualune.abr.model.UserPolicy
import io.qualune.api.QualuneConfig
import io.qualune.manifest.model.Representation
import io.qualune.manifest.model.StreamManifest
import io.qualune.manifest.model.StreamProtocol
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertTrue

class QualuneAvPlayerBridgeTest {

    @Test
    fun evaluateAndApply_replacesStreamWhenBufferIsHealthy() {
        val bridge = QualuneAvPlayerBridge(
            config = QualuneConfig(userPolicy = UserPolicy(subscriptionTier = SubscriptionTier.PREMIUM)),
            httpClient = HttpClient(MockEngine { respond("", HttpStatusCode.OK) }),
        )
        val surface = RecordingSurface()
        bridge.loadManifestForTest(testManifest())

        bridge.onSegmentDownloaded(bytes = 100_000, durationMs = 500)
        bridge.onSegmentDownloaded(bytes = 120_000, durationMs = 500)

        surface.bufferSec = 20.0
        val decision = bridge.evaluateAndApply(surface)

        assertTrue(decision != null)
        assertTrue(surface.replaceCount >= 1)
        assertTrue(surface.lastUrl?.contains(".m3u8") == true)
    }

    private fun testManifest() = StreamManifest(
        url = "https://example.com/master.m3u8",
        protocol = StreamProtocol.HLS,
        representations = listOf(
            rep("low", 400_000, "https://example.com/low.m3u8"),
            rep("high", 2_000_000, "https://example.com/high.m3u8"),
        ),
        isLive = false,
        targetDurationSec = 4.0,
        drm = null,
    )

    private fun rep(id: String, bitrate: Long, url: String) = Representation(
        id = id,
        bitrateBps = bitrate,
        width = 1280,
        height = 720,
        codecs = "avc1.test",
        frameRate = 30f,
        segmentTemplate = null,
        initializationUrl = null,
        mediaPlaylistUrl = url,
    )
}

private class RecordingSurface : AvPlayerSurface {
    var bufferSec = 5.0
    var replaceCount = 0
    var lastUrl: String? = null

    override fun replaceStream(url: String, peakBitrateBps: Long) {
        replaceCount++
        lastUrl = url
    }

    override fun currentBufferSec(): Double = bufferSec
    override fun currentPositionSec(): Double = 15.0
    override fun currentTimeMs(): Long = 15_000L
    override fun play() = Unit
    override fun pause() = Unit
}
