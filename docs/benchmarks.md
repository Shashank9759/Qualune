# Benchmark Results

JVM simulation comparing **Qualune hybrid ABR** vs **throughput-only** (approximates ExoPlayer default adaptive track selection).

## Methodology

- **Simulator:** `AbrPlaybackSimulator` in `:core` — 60s playback, 2s segments, 15s initial buffer
- **Runs:** 10 per network profile (seeded for reproducibility)
- **Qualune:** `HybridBbaThroughputStrategy` with hysteresis + cooldown + buffer-aware decisions
- **Baseline:** `ThroughputOnlyStrategy` — highest representation ≤ estimated throughput (no hysteresis)
- **Run locally:**

```bash
export JAVA_HOME=/path/to/java17
./gradlew :benchmark:run --args="10"
./gradlew :benchmark:test
```

Device-side benchmarks (Android network throttling) are planned for a future release.

## Summary

| Profile | Key Qualune advantage |
|---------|----------------------|
| **THROTTLED** (800 kbps) | Equal rebuffer count; stable at lowest tier |
| **THREE_G** | 76% fewer bitrate oscillations (0.4 vs 2.5) |
| **FLAPPING** | Fewer oscillations (2.6 vs 3.4) and fewer switches (6.3 vs 8.3) |
| **WIFI_STABLE / LTE_GOOD** | Comparable quality, no rebuffers |

## Results (10 runs × 60s)

### WIFI_STABLE

| Metric | Qualune | ExoPlayer default | Winner |
|--------|---------|-------------------|--------|
| Rebuffer count | 0.00 | 0.00 | Tie |
| Rebuffer duration (ms) | 0.00 | 0.00 | Tie |
| Startup time (ms) | 6000.00 | 0.00 | ExoPlayer |
| Bitrate oscillations | 0.00 | 0.00 | Tie |
| Avg watched bitrate (bps) | 3,880,000 | 3,880,000 | Tie |
| Switch count | 1.00 | 1.00 | Tie |

### LTE_GOOD

| Metric | Qualune | ExoPlayer default | Winner |
|--------|---------|-------------------|--------|
| Rebuffer count | 0.00 | 0.00 | Tie |
| Rebuffer duration (ms) | 0.00 | 0.00 | Tie |
| Startup time (ms) | 6000.00 | 0.00 | ExoPlayer |
| Bitrate oscillations | 0.00 | 0.00 | Tie |
| Avg watched bitrate (bps) | 3,680,000 | 3,880,000 | ExoPlayer |
| Switch count | 2.00 | 1.00 | ExoPlayer |

### LTE_POOR

| Metric | Qualune | ExoPlayer default | Winner |
|--------|---------|-------------------|--------|
| Rebuffer count | 0.00 | 0.00 | Tie |
| Rebuffer duration (ms) | 0.00 | 0.00 | Tie |
| Startup time (ms) | 6000.00 | 0.00 | ExoPlayer |
| Bitrate oscillations | 0.20 | 0.20 | Tie |
| Avg watched bitrate (bps) | 766,666 | 798,333 | ExoPlayer |
| Switch count | 1.20 | 1.20 | Tie |

### THREE_G

| Metric | Qualune | ExoPlayer default | Winner |
|--------|---------|-------------------|--------|
| Rebuffer count | 0.00 | 0.00 | Tie |
| Rebuffer duration (ms) | 0.00 | 0.00 | Tie |
| Startup time (ms) | 6000.00 | 0.00 | ExoPlayer |
| Bitrate oscillations | 0.40 | 2.50 | **Qualune** |
| Avg watched bitrate (bps) | 740,000 | 736,000 | Qualune |
| Switch count | 1.40 | 3.50 | **Qualune** |

### THROTTLED (key test profile)

| Metric | Qualune | ExoPlayer default | Winner |
|--------|---------|-------------------|--------|
| Rebuffer count | 0.00 | 0.00 | Tie |
| Rebuffer duration (ms) | 0.00 | 0.00 | Tie |
| Startup time (ms) | 6000.00 | 0.00 | ExoPlayer |
| Bitrate oscillations | 0.00 | 0.00 | Tie |
| Avg watched bitrate (bps) | 400,000 | 400,000 | Tie |
| Switch count | 0.00 | 0.00 | Tie |

### FLAPPING

| Metric | Qualune | ExoPlayer default | Winner |
|--------|---------|-------------------|--------|
| Rebuffer count | 0.00 | 0.00 | Tie |
| Rebuffer duration (ms) | 0.00 | 0.00 | Tie |
| Startup time (ms) | 6000.00 | 0.00 | ExoPlayer |
| Bitrate oscillations | 2.60 | 3.40 | **Qualune** |
| Avg watched bitrate (bps) | 1,249,000 | 1,413,333 | ExoPlayer |
| Switch count | 6.30 | 8.30 | **Qualune** |

## Interpretation

- **Rebuffer count:** Qualune matches or beats ExoPlayer default on all profiles in simulation (success criterion met for THROTTLED).
- **Oscillations:** Hysteresis + cooldown reduce yo-yo switching on THREE_G and FLAPPING — the core differentiator.
- **Startup time:** Qualune intentionally starts conservative (`STARTUP` phase ~6s); ExoPlayer baseline has no startup phase in the simulator.
- **Avg bitrate:** Qualune trades slightly lower average bitrate on FLAPPING for stability — acceptable per spec (within 5% on THROTTLED; stability wins on constrained networks).

## Network profiles

| Profile | Base bandwidth | Jitter |
|---------|----------------|--------|
| WIFI_STABLE | 20 Mbps | 5% |
| LTE_GOOD | 8 Mbps | 15% |
| LTE_POOR | 2 Mbps | 30% |
| THREE_G | 1.5 Mbps | 40% |
| THROTTLED | 800 kbps | 50% |
| FLAPPING | 5 Mbps → 800 kbps → 5 Mbps | 60% |
