# iOS Integration Guide

## Sample app

The fastest way to try Qualune on iOS is the **sample-ios** app:

1. Open `sample-ios/iosApp/iosApp.xcodeproj` in Xcode
2. Set your development team (or `TEAM_ID` in `Configuration/Config.xcconfig`)
3. Run on a simulator or device

See [sample-ios/README.md](../sample-ios/README.md) for details.

## Quickstart

```kotlin
import io.qualune.ios.QualuneIos
import io.qualune.api.QualuneConfig

val player = QualuneIos.create(QualuneConfig())
player.play("https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_4x3/bipbop_4x3_variant.m3u8")

// Refresh ABR ~once per second
player.tick()

player.getNativePlayer() // AVPlayer escape hatch
```

## Architecture

```
QualuneIosPlayer
├── QualuneAvPlayerBridge (KMP — manifest + AbrEngine)
└── IosAvPlayerAdapter (AVPlayer — variant URL swap)
```

## v1 limitations

AVPlayer does not expose track selection like ExoPlayer. Qualune v1:

1. Parses the HLS master manifest in shared KMP code
2. On `AbrDecision` change → replaces `AVPlayerItem` with the variant URL
3. Sets `preferredPeakBitRate` as a hint

**v2:** `AVAssetResourceLoaderDelegate` for segment-level control.

## Requirements

- iOS 14+
- Build `:ios` framework via Gradle for Xcode embedding
