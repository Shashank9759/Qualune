# Qualune iOS Sample

SwiftUI sample app that plays the Apple HLS test stream through **QualuneIos**.

## Prerequisites

- macOS with **Xcode 15+**
- Java 17 (`JAVA_HOME` set for the Gradle embed step)
- iOS 15+ simulator or device

## Run in Xcode

1. Open `sample-ios/iosApp/iosApp.xcodeproj` in Xcode
2. Set your **Team** in Signing & Capabilities (or set `TEAM_ID` in `Configuration/Config.xcconfig`)
3. Select an iOS Simulator (e.g. iPhone 15)
4. Press **Run** (⌘R)

The **Compile Kotlin Framework** build phase runs:

```bash
./gradlew :ios:embedAndSignAppleFrameworkForXcode
```

This links the `QualuneIos` framework from the `:ios` module.

## Run from terminal (simulator)

```bash
export JAVA_HOME=/path/to/java17
cd /path/to/qualune

# Build framework for simulator
./gradlew :ios:linkDebugFrameworkIosSimulatorArm64

# Then open Xcode and run, or:
xcodebuild -project sample-ios/iosApp/iosApp.xcodeproj \
  -scheme iosApp \
  -destination 'platform=iOS Simulator,name=iPhone 15' \
  build
```

## What it demonstrates

- `QualuneIos.create()` with default `QualuneConfig`
- HLS playback via shared KMP ABR (`QualuneAvPlayerBridge`)
- `tick()` called every second to refresh ABR decisions
- Native `AVPlayer` surfaced through SwiftUI `VideoPlayer`

## Stream

Apple bipbop HLS: same test vector as `sample-android`.
