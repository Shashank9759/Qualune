# QUALUNE — Cross-Platform Adaptive Streaming SDK (KMP)
## Master Build Prompt for Cursor AI

> Full specification for building Qualune phase by phase.
> Start with Section 20, then proceed through phases sequentially.

---

## 0. PROJECT IDENTITY

**Name:** Qualune  
**Tagline:** One quality brain. Every platform.  
**Package namespace:** `io.qualune`  
**GitHub org/repo:** `qualune-sdk/qualune` (monorepo)  
**License:** Apache 2.0  

**One-line pitch:**  
Qualune is a Kotlin Multiplatform SDK that implements a shared adaptive bitrate (ABR) decision engine in `commonMain`, driving ExoPlayer on Android and AVPlayer on iOS.

---

## Build Phases

| Phase | Focus | Status |
|-------|-------|--------|
| 1 | Monorepo skeleton, HLS parser, models | ✅ Complete |
| 2 | ABR core (BandwidthEstimator, HybridBbaThroughputStrategy) | ✅ Complete |
| 3 | Android Media3 integration | ✅ Complete |
| 4 | Telemetry + Compose debug dashboard | ✅ Complete |
| 5 | DASH parser + DRM abstraction | ✅ Complete |
| 6 | Benchmark harness | ✅ Complete |
| 7 | iOS bridge + Maven Central publish | ✅ Complete |

---

## First Task (Section 20) — DONE

1. Root `settings.gradle.kts` with modules: `:core`, `:android`, `:compose-dashboard`, `:sample-android`, `:benchmark`
2. `core/build.gradle.kts` with KMP targets: android, iosArm64, iosSimulatorArm64, jvm
3. Package `io.qualune.manifest.model` with all data classes from Section 5
4. `HlsManifestParser.kt` — fetches and parses Apple bipbop master playlist
5. `HlsManifestParserTest.kt` — asserts `representations.size >= 3`
6. Root `README.md` with architecture mermaid diagram

**Verify:** `./gradlew :core:cleanTest :core:jvmTest`

---

## Next Step

Say: **"Phase 6 complete. Proceed to Phase 7."**

Phase 7 deliverables:
- iOS HLS variant URL switching bridge
- Dokka API docs
- Maven Local publish setup
- Final README polish

---

## Full Specification

The complete master prompt (Sections 0–21) was provided at project inception.
Key reference docs in this repo:

- [README.md](README.md) — overview and quickstart
- [docs/architecture.md](docs/architecture.md) — module boundaries

For the full algorithm spec, data models, Android/iOS integration details, benchmark requirements, and success criteria, refer to the original master prompt or ask Cursor to expand any section.

---

## Key Constants (ABR Algorithm)

```
UPGRADE_HEADROOM              = 1.30
DOWNGRADE_BANDWIDTH_RATIO     = 0.80
DOWNGRADE_BUFFER_SEC          = 6.0
SWITCH_COOLDOWN_MS            = 8000
STARTUP_BITRATE_FRACTION      = 0.50
BANDWIDTH_UTILIZATION_HEALTHY = 0.90
BANDWIDTH_UTILIZATION_LOW     = 0.75
BANDWIDTH_UTILIZATION_CRITICAL = 0.70
```

## Test Streams

- Apple HLS: `https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_4x3/bipbop_4x3_variant.m3u8`
- Big Buck Bunny HLS: `https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8`
- DASH-IF: `https://dash.akamaized.net/envivio/EnvivioDash3/manifest.mpd`

---

END OF PROMPT. Build Qualune phase by phase. Do not skip tests or benchmarks.
