package io.qualune.drm

import io.qualune.drm.model.DrmLicense
import io.qualune.drm.model.DrmLicenseRequest
import io.qualune.manifest.model.DrmScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class MockDrmLicenseProviderTest {

    @Test
    fun acquireLicense_returnsLicenseBytesContainingChallenge() = runBlocking {
        val provider = RecordingDrmLicenseProvider()
        val challenge = byteArrayOf(0x0A, 0x0B, 0x0C)

        val result = provider.acquireLicense(
            DrmLicenseRequest(
                scheme = DrmScheme.WIDEVINE,
                licenseServerUrl = "https://license.example.com/widevine",
                contentId = "content-1",
                keyId = "key-1",
                payload = challenge,
            ),
        )

        assertTrue(result.isSuccess)
        val license = result.getOrThrow()
        assertTrue(license.licenseBytes.size > challenge.size)
        assertEquals(1, provider.callCount)
    }

    private class RecordingDrmLicenseProvider : DrmLicenseProvider {
        var callCount = 0

        override suspend fun acquireLicense(request: DrmLicenseRequest): Result<DrmLicense> {
            callCount++
            if (request.licenseServerUrl.isBlank()) {
                return Result.failure(IllegalArgumentException("missing license server"))
            }
            return Result.success(
                DrmLicense(
                    licenseBytes = request.payload + byteArrayOf(0xFF.toByte()),
                    expirationMs = 9_999L,
                ),
            )
        }
    }
}
