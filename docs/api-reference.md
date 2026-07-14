# API Reference

Generate HTML docs:

```bash
./gradlew :core:dokkaHtml
# Output: core/build/dokka/html/
```

## Maven coordinates

| Artifact | Gradle dependency |
|----------|-------------------|
| `io.qualune:qualune-core:0.1.0-SNAPSHOT` | `implementation("io.qualune:qualune-core:0.1.0-SNAPSHOT")` |
| `io.qualune:qualune-android:0.1.0-SNAPSHOT` | `implementation("io.qualune:qualune-android:0.1.0-SNAPSHOT")` |

Publish to local Maven:

```bash
./gradlew publishToMavenLocal
```

## Public entry points

### Android

```kotlin
import io.qualune.android.Qualune

val player = Qualune.create(context, QualuneConfig())
player.play("https://cdn.example.com/master.m3u8")
player.getNativePlayer() // ExoPlayer escape hatch
```

### iOS (Kotlin)

```kotlin
import io.qualune.ios.QualuneIos

val player = QualuneIos.create(QualuneConfig())
player.play("https://cdn.example.com/master.m3u8")
player.tick() // refresh ABR decisions
player.getNativePlayer() // AVPlayer escape hatch
```

### Core (KMP)

```kotlin
import io.qualune.api.QualuneEngineFactory
import io.qualune.api.QualuneConfig
import io.qualune.manifest.ManifestParserFactory

val engine = QualuneEngineFactory.create(QualuneConfig())
val manifest = ManifestParserFactory.create(httpClient, url).parse(url)
```

## Configuration (`QualuneConfig`)

| Property | Default | Description |
|----------|---------|-------------|
| `abrStrategy` | `HYBRID_BBA_THROUGHPUT` | ABR algorithm |
| `userPolicy` | `FREE` tier | Business rules |
| `bandwidthWindowSize` | 5 | Harmonic mean window |
| `bandwidthSafetyFactor` | 0.85 | Bandwidth safety margin |
| `switchCooldownMs` | 8000 | Min time between switches |
| `upgradeHeadroom` | 1.30 | Upgrade bandwidth headroom |
| `drmLicenseProvider` | null | DRM license abstraction |
| `enableDebugDashboard` | false | Compose debug UI flag |

## Telemetry (`AbrTelemetryEvent`)

Emitted on every ABR decision with `reason`, `selectedBitrateBps`, `bufferLevelSec`, `estimatedBandwidthBps`.

## See also

- [integration-guide.md](integration-guide.md) — Android setup
- [abr-algorithm.md](abr-algorithm.md) — algorithm details
- [benchmarks.md](benchmarks.md) — simulation results
- [drm.md](drm.md) — DRM flow
