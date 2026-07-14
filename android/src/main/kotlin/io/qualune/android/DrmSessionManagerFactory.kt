package io.qualune.android

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.DrmSessionManager
import io.qualune.drm.DrmLicenseProvider

/**
 * Bridges [DrmLicenseProvider] to Media3. Full Widevine wiring ships in v2.
 */
@UnstableApi
object DrmSessionManagerFactory {

    fun create(
        context: Context,
        licenseProvider: DrmLicenseProvider?,
    ): DrmSessionManager? {
        if (licenseProvider == null) return null
        // v2: HttpMediaDrmCallback + DefaultDrmSessionManager using licenseProvider.acquireLicense()
        return null
    }

    fun createWidevine(
        context: Context,
        licenseProvider: DrmLicenseProvider,
    ): DefaultDrmSessionManager? = null
}
