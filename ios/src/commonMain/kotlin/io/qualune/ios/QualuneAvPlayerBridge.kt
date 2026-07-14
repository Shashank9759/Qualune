package io.qualune.ios

import io.qualune.abr.model.AbrDecision
import io.qualune.abr.model.AbrTelemetryEvent
import io.qualune.abr.model.PlaybackState
import io.qualune.api.QualuneConfig
import io.qualune.api.QualuneEngineFactory
import io.qualune.manifest.ManifestParserFactory
import io.qualune.manifest.model.Representation
import io.qualune.manifest.model.StreamManifest
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Shared KMP bridge: parses manifests, runs [io.qualune.abr.AbrEngine], emits variant URLs for AVPlayer.
 *
 * v1 limitation: switches HLS variant URLs on representation change (no segment-level loader).
 */
class QualuneAvPlayerBridge(
    config: QualuneConfig,
    private val httpClient: HttpClient,
) {
    private val telemetryFlow = MutableSharedFlow<AbrTelemetryEvent>(extraBufferCapacity = 64)
    private val bridgedConfig = config.copy(
        telemetryListener = { event ->
            telemetryFlow.tryEmit(event)
            config.telemetryListener?.invoke(event)
        },
    )
    private val config = bridgedConfig
    private val engine = QualuneEngineFactory.create(bridgedConfig)
    private var manifest: StreamManifest? = null
    private var lastAppliedRepresentationId: String? = null

    val telemetry: SharedFlow<AbrTelemetryEvent> = telemetryFlow.asSharedFlow()

    suspend fun loadManifest(masterUrl: String) {
        val parser = ManifestParserFactory.create(httpClient, masterUrl)
        manifest = parser.parse(masterUrl)
        engine.reset()
        lastAppliedRepresentationId = null
    }

    fun onSegmentDownloaded(bytes: Long, durationMs: Long) {
        engine.onSegmentDownloaded(bytes, durationMs)
    }

    fun evaluateAndApply(surface: AvPlayerSurface): AbrDecision? {
        val streamManifest = manifest ?: return null
        val decision = engine.decide(
            PlaybackState(
                bufferLevelSec = surface.currentBufferSec(),
                representations = streamManifest.representations,
                isLive = streamManifest.isLive,
                playbackPositionSec = surface.currentPositionSec(),
                userPolicy = config.userPolicy,
                nowMs = surface.currentTimeMs(),
            ),
        )

        applyToSurface(surface, decision.selectedRepresentation, lastAppliedRepresentationId != decision.selectedRepresentation.id)
        lastAppliedRepresentationId = decision.selectedRepresentation.id
        return decision
    }

    fun getManifest(): StreamManifest? = manifest

    fun getCurrentRepresentation(): Representation? = engine.getCurrentRepresentation()

    fun reset() {
        engine.reset()
        manifest = null
        lastAppliedRepresentationId = null
    }

    internal fun loadManifestForTest(streamManifest: StreamManifest) {
        manifest = streamManifest
        engine.reset()
        lastAppliedRepresentationId = null
    }

    private fun applyToSurface(surface: AvPlayerSurface, representation: Representation, changed: Boolean) {
        val variantUrl = representation.mediaPlaylistUrl ?: manifest?.url ?: return
        if (changed || lastAppliedRepresentationId == null) {
            surface.replaceStream(variantUrl, representation.bitrateBps)
        }
    }
}
