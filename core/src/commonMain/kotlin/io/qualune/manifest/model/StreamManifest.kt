package io.qualune.manifest.model

data class StreamManifest(
    val url: String,
    val protocol: StreamProtocol,
    val representations: List<Representation>,
    val isLive: Boolean,
    val targetDurationSec: Double,
    val drm: DrmInfo?,
)

enum class StreamProtocol {
    HLS,
    DASH,
}

data class Representation(
    val id: String,
    val bitrateBps: Long,
    val width: Int,
    val height: Int,
    val codecs: String,
    val frameRate: Float?,
    val segmentTemplate: SegmentTemplate?,
    val initializationUrl: String?,
    val mediaPlaylistUrl: String?,
)

data class SegmentTemplate(
    val timescale: Long,
    val duration: Long,
    val mediaUrlTemplate: String,
    val startNumber: Long,
)

data class MediaSegment(
    val url: String,
    val durationSec: Double,
    val sequenceNumber: Long?,
)

data class DrmInfo(
    val scheme: DrmScheme,
    val licenseServerUrl: String,
    val contentId: String?,
)

enum class DrmScheme {
    WIDEVINE,
    PLAYREADY,
    FAIRPLAY,
    CLEARKEY,
    NONE,
}
