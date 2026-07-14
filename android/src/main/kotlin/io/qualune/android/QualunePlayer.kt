package io.qualune.android

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import io.qualune.abr.AbrEngine
import io.qualune.abr.model.AbrTelemetryEvent
import io.qualune.abr.model.PlaybackState
import io.qualune.api.QualuneConfig
import io.qualune.api.QualuneEngineFactory
import io.qualune.manifest.HlsManifestParser
import io.qualune.manifest.ManifestParserFactory
import io.qualune.manifest.model.StreamManifest
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@UnstableApi
class QualunePlayer private constructor(
    private val exoPlayer: ExoPlayer,
    private val abrEngine: AbrEngine,
    private val trackSelector: QualuneTrackSelector,
    private val config: QualuneConfig,
    private val scope: CoroutineScope,
    private val httpClient: HttpClient,
    private val telemetryFlow: MutableSharedFlow<AbrTelemetryEvent>,
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var streamManifest: StreamManifest? = null

    private val playbackListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) {
                evaluateAndApply()
            }
        }

        override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
            evaluateAndApply()
        }
    }

    private val downloadReporter = SegmentDownloadReporter(abrEngine) {
        mainHandler.post { evaluateAndApply() }
    }

    init {
        exoPlayer.addListener(playbackListener)
        exoPlayer.addAnalyticsListener(downloadReporter)
    }

    fun play(url: String) {
        withContextOnMain {
            trackSelector.resetToDefaults()
            streamManifest = null
            abrEngine.reset()
            exoPlayer.setMediaItem(MediaItem.fromUri(url))
            exoPlayer.prepare()
            exoPlayer.play()
        }

        scope.launch {
            try {
                val parser = ManifestParserFactory.create(httpClient, url)
                val manifest = parser.parse(url)
                streamManifest = manifest
                abrEngine.reset()
                withContext(Dispatchers.Main) { evaluateAndApply() }
            } catch (_: Exception) {
                // ExoPlayer still plays; ABR stays on ExoPlayer defaults until manifest loads.
            }
        }
    }

    fun pause() {
        exoPlayer.pause()
    }

    fun release() {
        scope.cancel()
        httpClient.close()
        exoPlayer.removeListener(playbackListener)
        exoPlayer.removeAnalyticsListener(downloadReporter)
        exoPlayer.release()
    }

    fun observeTelemetry(): Flow<AbrTelemetryEvent> = telemetryFlow.asSharedFlow()

    fun getNativePlayer(): ExoPlayer = exoPlayer

    private fun evaluateAndApply() {
        val manifest = streamManifest ?: return
        if (!exoPlayer.isCommandAvailable(Player.COMMAND_GET_CURRENT_MEDIA_ITEM)) return
        if (!exoPlayer.currentTracks.groups.any { it.type == androidx.media3.common.C.TRACK_TYPE_VIDEO }) return

        val bufferSec = ((exoPlayer.bufferedPosition - exoPlayer.currentPosition).coerceAtLeast(0L)) / 1000.0
        val decision = abrEngine.decide(
            PlaybackState(
                bufferLevelSec = bufferSec,
                representations = manifest.representations,
                isLive = manifest.isLive,
                playbackPositionSec = exoPlayer.currentPosition / 1000.0,
                userPolicy = config.userPolicy,
                nowMs = System.currentTimeMillis(),
            ),
        )

        // Live HLS: ExoPlayer's native adaptive track selection is more reliable than
        // forcing overrides (many public live test streams also mismatch manifest bitrates).
        if (!manifest.isLive) {
            trackSelector.applyRepresentation(decision.selectedRepresentation, exoPlayer.currentTracks)
        }
    }

    private fun withContextOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    companion object {
        fun create(context: Context, config: QualuneConfig = QualuneConfig()): QualunePlayer {
            val telemetryFlow = MutableSharedFlow<AbrTelemetryEvent>(extraBufferCapacity = 64)
            val bridgedConfig = config.copy(
                telemetryListener = { event ->
                    telemetryFlow.tryEmit(event)
                    config.telemetryListener?.invoke(event)
                },
            )

            val trackSelector = QualuneTrackSelector(context)
            val abrEngine = QualuneEngineFactory.create(bridgedConfig)
            val exoPlayer = ExoPlayer.Builder(context)
                .setTrackSelector(trackSelector)
                .build()
            // drmLicenseProvider from config is stored for v2 Media3 DRM session wiring

            return QualunePlayer(
                exoPlayer = exoPlayer,
                abrEngine = abrEngine,
                trackSelector = trackSelector,
                config = bridgedConfig,
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
                httpClient = HttpClient(CIO),
                telemetryFlow = telemetryFlow,
            )
        }
    }
}
