# DRM (v1)

Qualune v1 implements the **license flow abstraction** without full production Widevine wiring.

## Flow

```
Player DRM challenge
       ↓
DrmLicenseRequest (scheme, license server URL, payload)
       ↓
DrmLicenseProvider.acquireLicense()
       ↓
DrmLicense (license bytes)
       ↓
Platform player (Media3 / AVPlayer) — v2
```

## API

```kotlin
interface DrmLicenseProvider {
    suspend fun acquireLicense(request: DrmLicenseRequest): Result<DrmLicense>
}
```

Configure via `QualuneConfig`:

```kotlin
Qualune.create(
    context = context,
    config = QualuneConfig(
        drmLicenseProvider = MockDrmLicenseProvider(),
    ),
)
```

## Android

- `MockDrmLicenseProvider` — portfolio demo (simulates license server round-trip)
- `DrmSessionManagerFactory` — stub for Media3 `DefaultDrmSessionManager` (v2)

## DASH DRM detection

`DashManifestParser` reads `<ContentProtection>` and maps:

| schemeIdUri / value | DrmScheme |
|---------------------|-----------|
| Widevine UUID | WIDEVINE |
| PlayReady UUID | PLAYREADY |
| FairPlay | FAIRPLAY |
| clearkey | CLEARKEY |

## Roadmap (v2)

- Full Media3 `HttpMediaDrmCallback` integration
- FairPlay via `AVAssetResourceLoader` on iOS
- Axinom / Shaka Packager test vectors
