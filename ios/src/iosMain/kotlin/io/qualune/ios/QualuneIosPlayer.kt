package io.qualune.ios

import io.qualune.abr.model.AbrTelemetryEvent
import io.qualune.api.QualuneConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import kotlinx.coroutines.flow.SharedFlow
import platform.AVFoundation.AVPlayer

class QualuneIosPlayer private constructor(
    private val bridge: QualuneAvPlayerBridge,
    private val adapter: IosAvPlayerAdapter,
    private val httpClient: HttpClient,
) {
    val telemetry: SharedFlow<AbrTelemetryEvent> = bridge.telemetry

    suspend fun play(url: String) = adapter.play(url)

    fun pause() = adapter.pausePlayback()

    fun release() {
        adapter.release()
        httpClient.close()
    }

    /** Call periodically (e.g. once per second) to refresh ABR decisions. */
    fun tick() = adapter.tick()

    fun getNativePlayer(): AVPlayer = adapter.player

    companion object {
        fun create(config: QualuneConfig = QualuneConfig()): QualuneIosPlayer {
            val httpClient = HttpClient(Darwin)
            val bridge = QualuneAvPlayerBridge(config, httpClient)
            val adapter = IosAvPlayerAdapter(bridge)
            return QualuneIosPlayer(bridge, adapter, httpClient)
        }
    }
}
