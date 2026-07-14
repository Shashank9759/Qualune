# Qualune

**One quality brain. Every platform.**

Qualune is a Kotlin Multiplatform SDK that implements a shared adaptive bitrate (ABR) decision engine in `commonMain`, driving ExoPlayer on Android and AVPlayer on iOS — delivering identical quality-switching behavior across platforms with measurable improvements over ExoPlayer's default ABR.

**Package namespace:** `io.qualune`  
**Version:** `0.1.0-SNAPSHOT`

## What is Qualune?

Qualune is the shared "brain" for adaptive streaming decisions. Platform players (ExoPlayer, AVPlayer) handle download, decode, and render. Qualune decides which quality representation to play, with observable telemetry, tunable anti-oscillation, and business-rule-aware policies.

**What Qualune is NOT:** a video decoder, CDN, or full UI player replacement.

## Architecture

```mermaid
flowchart TB
    subgraph core["qualune-core (KMP commonMain)"]
        MP[Manifest Parser HLS + DASH]
        BE[Bandwidth Estimator]
        ABR[Hybrid BBA + Throughput ABR]
        TE[Telemetry]
        API[QualuneConfig / Engine]
    end

    subgraph platforms["Platform Bridges"]
        AND[qualune-android Media3]
        IOS[qualune-ios AVPlayer]
        DASH[compose-dashboard Debug UI]
    end

    core --> AND
    core --> IOS
    core --> DASH
```

## Quickstart (Android)

```kotlin
val player = Qualune.create(
    context = context,
    config = QualuneConfig(
        userPolicy = UserPolicy(subscriptionTier = SubscriptionTier.PREMIUM),
    ),
)
player.play("https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_4x3/bipbop_4x3_variant.m3u8")
binding.playerView.player = player.getNativePlayer()
```

## Quickstart (iOS)

```kotlin
val player = QualuneIos.create(QualuneConfig())
player.play(masterUrl)
player.tick() // call ~1 Hz for ABR updates
```

> v1 iOS: swaps HLS variant URLs + `preferredPeakBitRate`. Segment-level control is v2.

### iOS sample app

Open `sample-ios/iosApp/iosApp.xcodeproj` in Xcode and run on a simulator. See [sample-ios/README.md](sample-ios/README.md).

```swift
let player = QualuneIos.shared.create()
player.play(url: masterUrl) { _ in }
player.tick() // ~1 Hz
```

## Platform support

| Feature | Android | iOS | KMP Core |
|---------|---------|-----|----------|
| HLS manifest parse | ✅ | ✅ | ✅ |
| DASH manifest parse | ✅ | ✅ | ✅ |
| Custom ABR engine | ✅ | ✅ | ✅ |
| ExoPlayer / AVPlayer bridge | ✅ | ✅ | — |
| Debug dashboard | ✅ | — | — |
| DRM license abstraction | ✅ stub | v2 | ✅ |
| Maven publish | ✅ | framework | ✅ |

## Modules

| Module | Artifact | Description |
|--------|----------|-------------|
| `:core` | `qualune-core` | KMP ABR engine, parsers, telemetry |
| `:android` | `qualune-android` | Media3 / ExoPlayer bridge |
| `:ios` | `qualune-ios` | AVPlayer variant switching |
| `:compose-dashboard` | — | Live debug dashboard |
| `:sample-android` | — | Sample Android app with dashboard |
| `:sample-ios` | — | Sample iOS app (SwiftUI + QualuneIos) |
| `:benchmark` | — | JVM ABR benchmarks |

## Benchmark highlights

On **THROTTLED** (800 kbps) and **FLAPPING** networks, Qualune matches or beats ExoPlayer-default on rebuffers and reduces bitrate oscillations. See [docs/benchmarks.md](docs/benchmarks.md).

## Development

```bash
export JAVA_HOME=/path/to/java17

./gradlew :core:cleanTest :core:jvmTest
./gradlew :benchmark:test
./gradlew :sample-android:assembleDebug
./gradlew :ios:linkDebugFrameworkIosSimulatorArm64
./gradlew publishToMavenLocal
./gradlew :core:dokkaHtml
```

## Documentation

- [Architecture](docs/architecture.md)
- [ABR algorithm](docs/abr-algorithm.md)
- [Android integration](docs/integration-guide.md)
- [iOS integration](docs/ios-integration.md)
- [iOS sample app](sample-ios/README.md)
- [API reference](docs/api-reference.md)
- [DRM](docs/drm.md)
- [Benchmarks](docs/benchmarks.md)

## Roadmap

- [x] Phases 1–7 complete (core, Android, iOS v1, dashboard, DASH, DRM, benchmarks)
- [ ] Maven Central publish
- [ ] iOS segment-level loader (v2)
- [ ] Production Widevine / FairPlay wiring

## Contributing

1. Fork the repo and create a feature branch
2. Run `./gradlew :core:jvmTest :benchmark:test` before opening a PR
3. Follow existing `io.qualune` package conventions
4. Add unit tests for algorithm changes

## License

Apache License 2.0 — see [LICENSE](LICENSE).
