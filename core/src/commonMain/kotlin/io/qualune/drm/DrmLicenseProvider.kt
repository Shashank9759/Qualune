package io.qualune.drm

import io.qualune.drm.model.DrmLicense
import io.qualune.drm.model.DrmLicenseRequest

interface DrmLicenseProvider {
    suspend fun acquireLicense(request: DrmLicenseRequest): Result<DrmLicense>
}
