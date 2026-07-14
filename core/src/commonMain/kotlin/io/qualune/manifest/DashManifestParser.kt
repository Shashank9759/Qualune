package io.qualune.manifest

import io.qualune.manifest.model.DrmInfo
import io.qualune.manifest.model.DrmScheme
import io.qualune.manifest.model.Representation
import io.qualune.manifest.model.SegmentTemplate
import io.qualune.manifest.model.StreamManifest
import io.qualune.manifest.model.StreamProtocol
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

class DashManifestParser(
    private val httpClient: HttpClient,
) : ManifestParser {

    override suspend fun parse(url: String): StreamManifest {
        val content = httpClient.get(url).bodyAsText()
        return parseContent(content, url)
    }

    companion object {
        fun parseContent(content: String, baseUrl: String): StreamManifest =
            DashManifestParserContent.parse(content, baseUrl)
    }
}

internal object DashManifestParserContent {

    fun parse(content: String, baseUrl: String): StreamManifest {
        require(content.contains("<MPD", ignoreCase = true)) {
            "Invalid DASH manifest: missing <MPD> root element"
        }

        val mpdAttrs = SimpleXmlParser.mpdRootAttributes(content)
        val type = mpdAttrs["type"]?.lowercase() ?: "static"
        val isLive = type == "dynamic"

        val videoAdaptationSet = findVideoAdaptationSet(content)
            ?: error("DASH manifest has no video AdaptationSet")

        val (_, adaptationBody) = videoAdaptationSet

        val segmentTemplate = parseSegmentTemplate(adaptationBody)
        val targetDurationSec = segmentTemplate?.let {
            if (it.timescale > 0) it.duration.toDouble() / it.timescale.toDouble() else 0.0
        } ?: 0.0

        val representations = parseRepresentations(adaptationBody, segmentTemplate)
        val drm = parseContentProtection(content)

        return StreamManifest(
            url = baseUrl,
            protocol = StreamProtocol.DASH,
            representations = representations.sortedBy { it.bitrateBps },
            isLive = isLive,
            targetDurationSec = targetDurationSec,
            drm = drm,
        )
    }

    private fun findVideoAdaptationSet(xml: String): Pair<String, String>? {
        val openings = SimpleXmlParser.findOpeningTags(xml, "AdaptationSet")
        val bodies = SimpleXmlParser.findTags(xml, "AdaptationSet")

        return openings.zip(bodies).firstOrNull { (attrs, body) ->
            val parsed = SimpleXmlParser.parseAttributes("<AdaptationSet $attrs>")
            val mime = parsed["mimeType"].orEmpty()
            val contentType = parsed["contentType"].orEmpty()
            mime.contains("video", ignoreCase = true) ||
                contentType.equals("video", ignoreCase = true) ||
                body.contains("width=\"", ignoreCase = true)
        }
    }

    private fun parseSegmentTemplate(adaptationBody: String): SegmentTemplate? {
        val tagAttrs = SimpleXmlParser.findOpeningTags(adaptationBody, "SegmentTemplate").firstOrNull()
            ?: return null

        val attrs = SimpleXmlParser.parseAttributes("<SegmentTemplate $tagAttrs>")
        val media = attrs["media"] ?: return null

        return SegmentTemplate(
            timescale = attrs["timescale"]?.toLongOrNull() ?: 1L,
            duration = attrs["duration"]?.toLongOrNull() ?: 0L,
            mediaUrlTemplate = media,
            startNumber = attrs["startNumber"]?.toLongOrNull() ?: 1L,
        )
    }

    private fun parseRepresentations(
        adaptationBody: String,
        segmentTemplate: SegmentTemplate?,
    ): List<Representation> {
        val representations = mutableListOf<Representation>()
        val initializationUrl = SimpleXmlParser.findOpeningTags(adaptationBody, "SegmentTemplate")
            .firstOrNull()
            ?.let { SimpleXmlParser.parseAttributes("<SegmentTemplate $it>")["initialization"] }

        val selfClosing = SimpleXmlParser.findSelfClosingTags(adaptationBody, "Representation")
        selfClosing.forEach { attrsString ->
            representations += buildRepresentation(attrsString, segmentTemplate, initializationUrl)
        }

        val blocks = SimpleXmlParser.findTags(adaptationBody, "Representation")
        val openings = SimpleXmlParser.findOpeningTags(adaptationBody, "Representation")
            .filterNot { attr -> selfClosing.any { it == attr } }

        openings.zip(blocks).forEach { (attrsString, _) ->
            representations += buildRepresentation(attrsString, segmentTemplate, initializationUrl)
        }

        return representations.distinctBy { it.id }
    }

    private fun buildRepresentation(
        attrsString: String,
        segmentTemplate: SegmentTemplate?,
        initializationUrl: String?,
    ): Representation {
        val attrs = SimpleXmlParser.parseAttributes("<Representation $attrsString>")
        val id = attrs["id"] ?: "dash-rep-${attrs["bandwidth"]}"
        val bandwidth = attrs["bandwidth"]?.toLongOrNull() ?: 0L
        val width = attrs["width"]?.toIntOrNull() ?: 0
        val height = attrs["height"]?.toIntOrNull() ?: 0
        val codecs = attrs["codecs"].orEmpty()
        val frameRate = parseFrameRate(attrs["frameRate"])

        return Representation(
            id = id,
            bitrateBps = bandwidth,
            width = width,
            height = height,
            codecs = codecs,
            frameRate = frameRate,
            segmentTemplate = segmentTemplate,
            initializationUrl = initializationUrl,
            mediaPlaylistUrl = null,
        )
    }

    private fun parseFrameRate(frameRate: String?): Float? {
        if (frameRate.isNullOrBlank()) return null
        if (frameRate.contains("/")) {
            val parts = frameRate.split("/")
            if (parts.size == 2) {
                val num = parts[0].toFloatOrNull() ?: return null
                val den = parts[1].toFloatOrNull() ?: return null
                if (den != 0f) return num / den
            }
        }
        return frameRate.toFloatOrNull()
    }

    private fun parseContentProtection(xml: String): DrmInfo? {
        val selfClosing = SimpleXmlParser.findSelfClosingTags(xml, "ContentProtection")
        if (selfClosing.isNotEmpty()) {
            return parseDrmFromAttrs(selfClosing.first())
        }

        val opening = SimpleXmlParser.findOpeningTags(xml, "ContentProtection").firstOrNull() ?: return null
        return parseDrmFromAttrs(opening)
    }

    private fun parseDrmFromAttrs(attrsString: String): DrmInfo? {
        val attrs = SimpleXmlParser.parseAttributes("<ContentProtection $attrsString>")
        val schemeIdUri = attrs["schemeIdUri"].orEmpty()
        val value = attrs["value"].orEmpty()

        val scheme = when {
            schemeIdUri.contains("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed", ignoreCase = true) ||
                value.contains("widevine", ignoreCase = true) -> DrmScheme.WIDEVINE
            schemeIdUri.contains("9a04f079-9840-4286-ab92-e65be0885f95", ignoreCase = true) ||
                value.contains("playready", ignoreCase = true) -> DrmScheme.PLAYREADY
            schemeIdUri.contains("fairplay", ignoreCase = true) ||
                value.contains("fairplay", ignoreCase = true) -> DrmScheme.FAIRPLAY
            schemeIdUri.contains("clearkey", ignoreCase = true) -> DrmScheme.CLEARKEY
            else -> return null
        }

        return DrmInfo(
            scheme = scheme,
            licenseServerUrl = attrs["laurl"] ?: "",
            contentId = attrs["default_KID"],
        )
    }
}
