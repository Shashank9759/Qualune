package io.qualune.android

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import io.qualune.manifest.model.Representation

class QualuneTrackSelector(
    context: Context,
) : DefaultTrackSelector(context) {

    private val appContext = context.applicationContext

    fun resetToDefaults() {
        parameters = Parameters.Builder(appContext).build()
    }

    fun applyRepresentation(representation: Representation, tracks: Tracks) {
        val match = findTrackMatch(tracks, representation)
        val builder = buildUponParameters()
            .setForceHighestSupportedBitrate(false)
            .setExceedVideoConstraintsIfNecessary(true)

        if (match != null) {
            val (group, index) = match
            builder
                .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                .addOverride(TrackSelectionOverride(group, index))
        } else if (representation.bitrateBps > 0) {
            // Cap quality only — pinning min=max blocks playback when ExoPlayer bitrates
            // differ from manifest BANDWIDTH (common on live HLS).
            builder
                .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                .clearVideoSizeConstraints()
                .setMaxVideoBitrate(representation.bitrateBps.toInt())
        }

        parameters = builder.build()
    }

    private fun findTrackMatch(
        tracks: Tracks,
        representation: Representation,
    ): Pair<TrackGroup, Int>? {
        var bestMatch: Pair<TrackGroup, Int>? = null
        var bestScore = Long.MAX_VALUE

        for (group in tracks.groups) {
            if (group.type != C.TRACK_TYPE_VIDEO || !group.isSupported) continue
            val trackGroup = group.mediaTrackGroup
            for (index in 0 until trackGroup.length) {
                val format = trackGroup.getFormat(index)
                val bitrateDelta = kotlin.math.abs(format.bitrate - representation.bitrateBps)
                val heightPenalty = if (representation.height > 0 && format.height != representation.height) {
                    10_000_000L
                } else {
                    0L
                }
                val score = bitrateDelta + heightPenalty
                if (score < bestScore) {
                    bestScore = score
                    bestMatch = trackGroup to index
                }
            }
        }

        return bestMatch
    }
}
