package io.qualune.abr.model

import io.qualune.manifest.model.Representation

data class PlaybackState(
    val bufferLevelSec: Double,
    val representations: List<Representation>,
    val isLive: Boolean,
    val playbackPositionSec: Double,
    val userPolicy: UserPolicy,
    val nowMs: Long,
)
