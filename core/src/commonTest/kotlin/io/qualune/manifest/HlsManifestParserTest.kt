package io.qualune.manifest

import io.qualune.manifest.model.StreamProtocol
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HlsManifestParserTest {

    @Test
    fun parseLiveHlsMasterPlaylist_hasRepresentations_masterOnlyNotMarkedLive() {
        val manifest = HlsManifestParser.parseContent(NASA_LIVE_MASTER, NASA_LIVE_BASE_URL)

        assertEquals(StreamProtocol.HLS, manifest.protocol)
        assertEquals(false, manifest.isLive)
        assertTrue(manifest.representations.size >= 2)
    }

    @Test
    fun isLivePlaylist_vodWithEndlist_isFalse() {
        assertEquals(false, HlsManifestParserContent.isLivePlaylist(MUX_VOD_MEDIA))
    }

    @Test
    fun isLivePlaylist_slidingWindow_isTrue() {
        assertEquals(true, HlsManifestParserContent.isLivePlaylist(LIVE_MEDIA_SNIPPET))
    }

    @Test
    fun parseAppleBipbopMasterPlaylist_hasAtLeastThreeRepresentations() {
        val manifest = HlsManifestParser.parseContent(BIPBOP_MASTER_PLAYLIST, BIPBOP_BASE_URL)

        assertEquals(StreamProtocol.HLS, manifest.protocol)
        assertTrue(
            manifest.representations.size >= 3,
            "Expected at least 3 representations, got ${manifest.representations.size}",
        )
        assertTrue(manifest.representations.all { it.bitrateBps > 0 })
        assertTrue(manifest.representations.all { it.mediaPlaylistUrl != null })
    }

    private companion object {
        const val NASA_LIVE_BASE_URL =
            "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"

        val NASA_LIVE_MASTER = """
            #EXTM3U
            #EXT-X-VERSION:3
            #EXT-X-STREAM-INF:BANDWIDTH=549960,RESOLUTION=1280x720,CODECS="avc1.42c01f,mp4a.40.2"
            master_500.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=2059041,RESOLUTION=1280x720,CODECS="avc1.64001f,mp4a.40.2"
            master_2000.m3u8
        """.trimIndent()

        val MUX_VOD_MEDIA = """
            #EXTM3U
            #EXT-X-TARGETDURATION:5
            #EXTINF:4.800,
            seg0.ts
            #EXT-X-ENDLIST
        """.trimIndent()

        val LIVE_MEDIA_SNIPPET = """
            #EXTM3U
            #EXT-X-TARGETDURATION:10
            #EXT-X-MEDIA-SEQUENCE:12345
            #EXTINF:10.0,
            seg0.ts
        """.trimIndent()

        const val BIPBOP_BASE_URL =
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_4x3/bipbop_4x3_variant.m3u8"

        val BIPBOP_MASTER_PLAYLIST = """
            #EXTM3U

            #EXT-X-STREAM-INF:PROGRAM-ID=1,BANDWIDTH=232370,CODECS="mp4a.40.2, avc1.4d4015"
            gear1/prog_index.m3u8

            #EXT-X-STREAM-INF:PROGRAM-ID=1,BANDWIDTH=649879,CODECS="mp4a.40.2, avc1.4d401e"
            gear2/prog_index.m3u8

            #EXT-X-STREAM-INF:PROGRAM-ID=1,BANDWIDTH=991714,CODECS="mp4a.40.2, avc1.4d401e"
            gear3/prog_index.m3u8

            #EXT-X-STREAM-INF:PROGRAM-ID=1,BANDWIDTH=1927833,CODECS="mp4a.40.2, avc1.4d401f"
            gear4/prog_index.m3u8

            #EXT-X-STREAM-INF:PROGRAM-ID=1,BANDWIDTH=41457,CODECS="mp4a.40.2"
            gear0/prog_index.m3u8
        """.trimIndent()
    }
}
