package io.qualune.android

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.source.LoadEventInfo
import androidx.media3.exoplayer.source.MediaLoadData
import io.qualune.abr.AbrEngine

@UnstableApi
class SegmentDownloadReporter(
    private val abrEngine: AbrEngine,
    private val onSegmentDownloaded: () -> Unit,
) : AnalyticsListener {

    override fun onLoadCompleted(
        eventTime: AnalyticsListener.EventTime,
        loadEventInfo: LoadEventInfo,
        mediaLoadData: MediaLoadData,
    ) {
        if (mediaLoadData.dataType == androidx.media3.common.C.DATA_TYPE_MEDIA) {
            abrEngine.onSegmentDownloaded(
                bytes = loadEventInfo.bytesLoaded,
                durationMs = loadEventInfo.loadDurationMs,
            )
            onSegmentDownloaded()
        }
    }
}
