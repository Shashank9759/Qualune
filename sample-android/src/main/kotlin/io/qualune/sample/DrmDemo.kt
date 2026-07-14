package io.qualune.sample

import android.util.Log
import io.qualune.android.drm.MockDrmLicenseProvider
import io.qualune.drm.model.DrmLicenseRequest
import io.qualune.manifest.model.DrmScheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Demonstrates the DRM license flow: challenge → license server → license bytes.
 */
object DrmDemo {

    fun runIn(scope: CoroutineScope) {
        scope.launch {
            val provider = MockDrmLicenseProvider()
            val result = provider.acquireLicense(
                DrmLicenseRequest(
                    scheme = DrmScheme.WIDEVINE,
                    licenseServerUrl = "https://license.uat.widevine.com/cenc/getlicense/widevine",
                    contentId = "qualune-demo",
                    keyId = "demo-key-id",
                    payload = byteArrayOf(0x08, 0x04),
                ),
            )

            result.fold(
                onSuccess = { license ->
                    Log.i(TAG, "Mock DRM license acquired (${license.licenseBytes.size} bytes)")
                },
                onFailure = { error ->
                    Log.e(TAG, "Mock DRM license failed", error)
                },
            )
        }
    }

    private const val TAG = "QualuneDrmDemo"
}
