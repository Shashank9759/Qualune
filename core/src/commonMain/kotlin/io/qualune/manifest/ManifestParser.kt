package io.qualune.manifest

import io.qualune.manifest.model.StreamManifest

interface ManifestParser {
  suspend fun parse(url: String): StreamManifest
}
