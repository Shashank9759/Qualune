package io.qualune.drm.model

import io.qualune.manifest.model.DrmScheme

data class DrmLicenseRequest(
    val scheme: DrmScheme,
    val licenseServerUrl: String,
    val contentId: String?,
    val keyId: String?,
    val payload: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DrmLicenseRequest) return false
        return scheme == other.scheme &&
            licenseServerUrl == other.licenseServerUrl &&
            contentId == other.contentId &&
            keyId == other.keyId &&
            payload.contentEquals(other.payload)
    }

    override fun hashCode(): Int {
        var result = scheme.hashCode()
        result = 31 * result + licenseServerUrl.hashCode()
        result = 31 * result + (contentId?.hashCode() ?: 0)
        result = 31 * result + (keyId?.hashCode() ?: 0)
        result = 31 * result + payload.contentHashCode()
        return result
    }
}

data class DrmLicense(
    val licenseBytes: ByteArray,
    val expirationMs: Long?,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DrmLicense) return false
        return licenseBytes.contentEquals(other.licenseBytes) && expirationMs == other.expirationMs
    }

    override fun hashCode(): Int {
        var result = licenseBytes.contentHashCode()
        result = 31 * result + (expirationMs?.hashCode() ?: 0)
        return result
    }
}
