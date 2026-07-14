package io.qualune.manifest

import io.qualune.manifest.model.StreamProtocol
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DashManifestParserTest {

    @Test
    fun parseDashIfEnvivioManifest_hasMultipleVideoRepresentations() {
        val manifest = DashManifestParser.parseContent(ENVIVIO_MPD, ENVIVIO_BASE_URL)

        assertEquals(StreamProtocol.DASH, manifest.protocol)
        assertEquals(false, manifest.isLive)
        assertTrue(
            manifest.representations.size >= 3,
            "Expected at least 3 representations, got ${manifest.representations.size}",
        )
        assertTrue(manifest.representations.all { it.bitrateBps > 0 })
        assertTrue(manifest.representations.all { it.width > 0 && it.height > 0 })
        assertTrue(manifest.representations.all { it.segmentTemplate != null })
        assertTrue(manifest.targetDurationSec > 0.0)
    }

    @Test
    fun parseWidevineContentProtection_detectsDrmScheme() {
        val manifest = DashManifestParser.parseContent(WIDEVINE_MPD_SNIPPET, "https://example.com/manifest.mpd")

        assertTrue(manifest.drm != null)
        assertEquals(io.qualune.manifest.model.DrmScheme.WIDEVINE, manifest.drm?.scheme)
    }

    private companion object {
        const val ENVIVIO_BASE_URL = "https://dash.akamaized.net/envivio/EnvivioDash3/manifest.mpd"

        val ENVIVIO_MPD = """
            <?xml version="1.0" encoding="UTF-8"?>
            <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT193.680S">
              <Period id="period0">
                <AdaptationSet mimeType="video/mp4" segmentAlignment="true">
                  <SegmentTemplate timescale="90000" initialization="${'$'}RepresentationID${'$'}-Header.m4s"
                    media="${'$'}RepresentationID${'$'}-270146-i-${'$'}Number${'$'}.m4s" startNumber="1" duration="179704"/>
                  <Representation id="v4_257" bandwidth="200000" codecs="avc1.4D401E" width="320" height="180" frameRate="30000/1001"/>
                  <Representation id="v1_257" bandwidth="1200000" codecs="avc1.4D401E" width="768" height="432" frameRate="30000/1001"/>
                  <Representation id="v7_257" bandwidth="5300000" codecs="avc1.4D401E" width="1920" height="1080" frameRate="30000/1001"/>
                </AdaptationSet>
                <AdaptationSet mimeType="audio/mp4" lang="qaa">
                  <Representation id="v4_258" bandwidth="130800" codecs="mp4a.40.2"/>
                </AdaptationSet>
              </Period>
            </MPD>
        """.trimIndent()

        val WIDEVINE_MPD_SNIPPET = """
            <?xml version="1.0" encoding="UTF-8"?>
            <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static">
              <Period>
                <AdaptationSet mimeType="video/mp4" contentType="video">
                  <ContentProtection schemeIdUri="urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed" value="Widevine"/>
                  <Representation id="1" bandwidth="1000000" width="1280" height="720" codecs="avc1.4d401f"/>
                </AdaptationSet>
              </Period>
            </MPD>
        """.trimIndent()
    }
}
