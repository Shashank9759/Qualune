# Android Integration Guide

## Quickstart

```kotlin
val player = Qualune.create(
    context = context,
    config = QualuneConfig(
        userPolicy = UserPolicy(subscriptionTier = SubscriptionTier.PREMIUM),
        telemetryListener = { event ->
            analytics.log("qualune_switch", event.reason.name)
        },
    ),
)

player.play("https://cdn.example.com/master.m3u8")

player.observeTelemetry().collect { event ->
    println("${event.reason}: ${event.selectedBitrateBps}")
}
```

## Architecture

```
QualunePlayer
├── ExoPlayer (decode + render)
├── QualuneTrackSelector (applies AbrDecision to Media3 tracks)
├── SegmentDownloadReporter (feeds bandwidth samples to AbrEngine)
└── AbrEngine (shared KMP decision logic from :core)
```

## Escape hatch

Use `player.getNativePlayer()` for advanced ExoPlayer configuration.

## Sample app

Run the `sample-android` module on a device or emulator:

```bash
./gradlew :sample-android:installDebug
```

Default stream: Apple bipbop HLS test vector.

## Debug dashboard

The sample app includes `QualuneDebugDashboard` from `:compose-dashboard`:

- Live bandwidth chart
- Buffer gauge (red / yellow / green)
- Current quality badge
- Switch log with reason codes
- Stats row (switches, rebuffers, avg bitrate, startup time)

Enable via `QualuneConfig(enableDebugDashboard = true)` — wired automatically in the sample app.

## Requirements

- `INTERNET` permission in `AndroidManifest.xml`
- `minSdk 24`
- Java 17 for Gradle
