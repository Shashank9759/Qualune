package io.qualune.android.drm

import io.qualune.drm.DrmLicenseProvider
import io.qualune.drm.model.DrmLicense
import io.qualune.drm.model.DrmLicenseRequest
import kotlinx.coroutines.delay

/**
 * Simulates challenge → license server → license bytes for portfolio demos.
 * Replace with a real license server integration in production.
 */
class MockDrmLicenseProvider(
    private val simulatedLatencyMs: Long = 150L,
) : DrmLicenseProvider {

    var acquireCount: Int = 0
        private set

    override suspend fun acquireLicense(request: DrmLicenseRequest): Result<DrmLicense> {
        acquireCount++
        delay(simulatedLatencyMs)

        if (request.licenseServerUrl.isBlank()) {
            return Result.failure(IllegalArgumentException("licenseServerUrl is required"))
        }

        val licenseBytes = byteArrayOf(
            0x51, 0x75, 0x61, 0x6C, 0x75, 0x6E, 0x65, // "Qualune"
        ) + request.payload

        return Result.success(
            DrmLicense(
                licenseBytes = licenseBytes,
                expirationMs = null,
            ),
        )
    }
}
