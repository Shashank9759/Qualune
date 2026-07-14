package io.qualune.manifest

import io.ktor.client.HttpClient

object ManifestParserFactory {

    fun create(httpClient: HttpClient, url: String): ManifestParser {
        return when {
            isDashUrl(url) -> DashManifestParser(httpClient)
            else -> HlsManifestParser(httpClient)
        }
    }

    fun isDashUrl(url: String): Boolean =
        url.contains(".mpd", ignoreCase = true) ||
            url.contains("/manifest.mpd", ignoreCase = true)
}
