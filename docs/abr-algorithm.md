# ABR Algorithm

Qualune uses a **Hybrid BBA + Throughput** strategy in `HybridBbaThroughputStrategy`.

## Components

| Class | Role |
|-------|------|
| `BandwidthEstimator` | Harmonic mean of last N segment downloads (conservative vs spikes) |
| `BufferHealthMonitor` | Classifies buffer as CRITICAL / LOW / HEALTHY / HIGH |
| `BusinessRulesEngine` | Applies subscription tier, resolution, and data-saver caps |
| `HybridBbaThroughputStrategy` | Picks representation using buffer + bandwidth |
| `AbrEngine` | Orchestrates inputs, tracks switch cooldown, emits telemetry |

## Constants (defaults in `AbrConstants`)

| Constant | Default | Purpose |
|----------|---------|---------|
| `upgradeHeadroom` | 1.30 | Need 30% extra bandwidth to upgrade |
| `downgradeBandwidthRatio` | 0.80 | Downgrade when bandwidth < 80% of current bitrate |
| `downgradeBufferSec` | 6.0 | Downgrade when buffer below this (hysteresis) |
| `switchCooldownMs` | 8000 | Min 8s between switches |
| `startupBitrateFraction` | 0.50 | Start at ~50% of estimated bandwidth |
| `bandwidthUtilizationHealthy` | 0.90 | Max bitrate fraction when buffer healthy |
| `bandwidthUtilizationLow` | 0.75 | Max bitrate fraction when buffer low |
| `bandwidthUtilizationCritical` | 0.70 | Max bitrate fraction when buffer critical |

## Decision flow

1. **Startup** — first 10s with < 3 bandwidth samples → pick ~50% of estimated bandwidth
2. **Candidate selection** — based on buffer state and bandwidth utilization
3. **Hysteresis** — block yo-yo upgrades/downgrades unless bandwidth or buffer triggers
4. **Cooldown** — block switches within 8s (bypassed for CRITICAL buffer or bandwidth emergency)
5. **Business rules** — applied before strategy via `BusinessRulesEngine`

## References

- BOLA: Near-optimal bitrate adaptation (INFOCOM 2016)
- Netflix BBA: Using the Buffer to Avoid Rebuffers (arxiv 1401.2209)
