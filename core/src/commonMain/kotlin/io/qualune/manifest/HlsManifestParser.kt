package io.qualune.manifest

import io.qualune.manifest.model.DrmInfo
import io.qualune.manifest.model.DrmScheme
import io.qualune.manifest.model.Representation
import io.qualune.manifest.model.StreamManifest
import io.qualune.manifest.model.StreamProtocol
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

class HlsManifestParser(
    private val httpClient: HttpClient,
) : ManifestParser {

    override suspend fun parse(url: String): StreamManifest {
        val content = httpClient.get(url).bodyAsText()
        val manifest = parseContent(content, url)
        return manifest.withResolvedLiveFlag(httpClient)
    }

    private suspend fun StreamManifest.withResolvedLiveFlag(httpClient: HttpClient): StreamManifest {
        val variantUrl = representations.firstOrNull()?.mediaPlaylistUrl ?: return this
        val childContent = httpClient.get(variantUrl).bodyAsText()
        return copy(isLive = HlsManifestParserContent.isLivePlaylist(childContent))
    }

    companion object {
        fun parseContent(content: String, baseUrl: String): StreamManifest =
            HlsManifestParserContent.parse(content, baseUrl)
    }
}

internal object HlsManifestParserContent {

    fun parse(content: String, baseUrl: String): StreamManifest {
        val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
        require(lines.firstOrNull()?.startsWith("#EXTM3U") == true) {
            "Invalid HLS manifest: missing #EXTM3U header"
        }

        val isMaster = lines.any { it.startsWith("#EXT-X-STREAM-INF:") }
        val isLive = if (isMaster) {
            false // multivariant master: fetch a media playlist in parse() to detect live vs VOD
        } else {
            isLivePlaylist(content)
        }
        val targetDuration = parseTargetDuration(lines)
        val drm = parseDrmInfo(lines)
        val representations = parseRepresentations(lines, baseUrl)

        return StreamManifest(
            url = baseUrl,
            protocol = StreamProtocol.HLS,
            representations = representations.sortedBy { it.bitrateBps },
            isLive = isLive,
            targetDurationSec = targetDuration,
            drm = drm,
        )
    }

    fun isLivePlaylist(content: String): Boolean {
        if (content.contains("#EXT-X-PLAYLIST-TYPE:VOD", ignoreCase = true)) return false
        if (content.contains("#EXT-X-ENDLIST")) return false
        return true
    }

    private fun parseTargetDuration(lines: List<String>): Double {
        val tag = lines.firstOrNull { it.startsWith("#EXT-X-TARGETDURATION:") } ?: return 0.0
        return tag.substringAfter(":").trim().toDoubleOrNull() ?: 0.0
    }

    private fun parseDrmInfo(lines: List<String>): DrmInfo? {
        val keyLine = lines.firstOrNull { it.startsWith("#EXT-X-KEY:") } ?: return null
        val attributes = parseAttributes(keyLine.removePrefix("#EXT-X-KEY:"))
        val method = attributes["METHOD"] ?: return null
        if (method.equals("NONE", ignoreCase = true)) return null

        val uri = attributes["URI"]?.trim('"') ?: return null
        val scheme = when (method.uppercase()) {
            "AES-128" -> DrmScheme.NONE
            "SAMPLE-AES" -> DrmScheme.FAIRPLAY
            else -> DrmScheme.NONE
        }

        return DrmInfo(
            scheme = scheme,
            licenseServerUrl = uri,
            contentId = attributes["KEYFORMATVERSIONS"],
        )
    }

    private fun parseRepresentations(lines: List<String>, baseUrl: String): List<Representation> {
        val representations = mutableListOf<Representation>()
        var index = 0

        while (index < lines.size) {
            val line = lines[index]
            if (line.startsWith("#EXT-X-STREAM-INF:")) {
                val attributes = parseAttributes(line.removePrefix("#EXT-X-STREAM-INF:"))
                val mediaUrl = lines.getOrNull(index + 1)?.takeIf { !it.startsWith("#") }
                if (mediaUrl != null) {
                    representations += buildRepresentation(
                        attributes = attributes,
                        mediaPlaylistUrl = resolveUrl(baseUrl, mediaUrl),
                        index = representations.size,
                    )
                    index += 2
                    continue
                }
            }
            index++
        }

        return representations
    }

    private fun buildRepresentation(
        attributes: Map<String, String>,
        mediaPlaylistUrl: String,
        index: Int,
    ): Representation {
        val bandwidth = attributes["BANDWIDTH"]?.toLongOrNull() ?: 0L
        val (width, height) = parseResolution(attributes["RESOLUTION"])
        val codecs = attributes["CODECS"]?.trim('"') ?: ""
        val frameRate = attributes["FRAME-RATE"]?.toFloatOrNull()

        return Representation(
            id = "hls-$index-${bandwidth}",
            bitrateBps = bandwidth,
            width = width,
            height = height,
            codecs = codecs,
            frameRate = frameRate,
            segmentTemplate = null,
            initializationUrl = null,
            mediaPlaylistUrl = mediaPlaylistUrl,
        )
    }

    private fun parseResolution(resolution: String?): Pair<Int, Int> {
        if (resolution.isNullOrBlank()) return 0 to 0
        val parts = resolution.split("x", "X")
        if (parts.size != 2) return 0 to 0
        return (parts[0].toIntOrNull() ?: 0) to (parts[1].toIntOrNull() ?: 0)
    }

    private fun parseAttributes(raw: String): Map<String, String> {
        val attributes = mutableMapOf<String, String>()
        val pattern = Regex("""([A-Z0-9-]+)=("[^"]*"|[^,]*)""")
        pattern.findAll(raw).forEach { match ->
            val key = match.groupValues[1]
            val value = match.groupValues[2].trim().trim('"')
            attributes[key] = value
        }
        return attributes
    }

    private fun resolveUrl(baseUrl: String, relativeUrl: String): String {
        if (relativeUrl.startsWith("http://") || relativeUrl.startsWith("https://")) {
            return relativeUrl
        }
        val base = baseUrl.substringBeforeLast("/")
        return "$base/$relativeUrl"
    }
}
