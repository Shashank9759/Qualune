# Architecture

See [README.md](../README.md) for the high-level architecture diagram.

## Core principle

Platform players = hands (download, decode, render). Qualune = brain (decide quality).

## Module boundaries

| Module | Role |
|--------|------|
| **qualune-core** | Pure Kotlin ABR logic, HLS/DASH parsers, telemetry, DRM models |
| **qualune-android** | Media3 `TrackSelector` bridge, segment download reporting |
| **qualune-ios** | AVPlayer variant URL switching + `preferredPeakBitRate` (v1) |
| **compose-dashboard** | Debug UI for portfolio demos |
| **sample-android** | Compose + ExoPlayer demo with debug dashboard |
| **sample-ios** | SwiftUI + AVPlayer demo (Xcode project) |
| **benchmark** | JVM simulation vs ExoPlayer-style throughput baseline |

## Data flow (Android)

```
Segment download → BandwidthEstimator
Buffer position  → BufferHealthMonitor
                        ↓
                   AbrEngine.decide()
                        ↓
              QualuneTrackSelector → ExoPlayer
                        ↓
                 TelemetryEmitter
```

## Data flow (iOS v1)

```
QualuneAvPlayerBridge.decide()
        ↓
IosAvPlayerAdapter.replaceStream(variantUrl)
        ↓
AVPlayerItem.preferredPeakBitRate
```

## Publishing

Artifacts `io.qualune:qualune-core` and `io.qualune:qualune-android` via `publishToMavenLocal`.
