# Carpooled — Android app

Native Android client for the Carpooled shared-journey marketplace.

## Approved planning documents

- [Product specification](docs/PROJECT_SPEC.md)
- [Android architecture](docs/ARCHITECTURE.md)
- [Copilot execution roadmap](docs/ROADMAP.md)
- [Copilot repository instructions](.github/copilot-instructions.md)

These documents are the source of truth for implementation. Work one milestone at a time and review each milestone before proceeding.

## Locked decisions

- OpenStreetMap map data, with MapLibre as the planned Android renderer
- Mock/demo authentication for the initial demonstration
- Modern native Android UI with Kotlin, Jetpack Compose and Material 3
- Basic offline persistence for saved demo data; map tiles are not guaranteed offline
- MVVM, repository pattern, coroutines and Flow
- Mock repositories before backend integration

## Development environment

**Suggested Windows project workspace:** `C:\Users\adith\android-dev`

Keep local project-related files under that directory. Clone the repository into:

```powershell
New-Item -ItemType Directory -Force -Path "C:\Users\adith\android-dev"
Set-Location "C:\Users\adith\android-dev"
git clone https://github.com/adithya9009/android_app_dev_carpooled.git carpooled
Set-Location "C:\Users\adith\android-dev\carpooled"
```

The repository is intended for GitHub Codespaces as well. A Codespace is a separate cloud workspace; it cannot directly use files from the Windows path. Build in the Codespace and retrieve the debug APK artifact for installation on a physical Android device. Do not assume an Android emulator is available in the Codespace.

## Main app areas

1. Discover — find shared journeys on a map and in a list
2. Publish — publish a journey and available seats
3. My Journeys — manage published journeys and booking requests
4. Profile — demo account, trust label and settings

## Initial demo geography

Pallavaram, Chromepet, Pammal, Guindy, Velachery, Chennai Airport and Adambakkam. This is a compact demonstration area, not a production service boundary.

## Product principles

- Users make final booking decisions; matching is recommendation, not automatic booking.
- Demo authentication and verification are clearly labelled as mock.
- No advertisements, AI-generated artwork, or unnecessary decorative assets.
- Keep the interface fast, accessible and uncluttered.
- Do not claim live routing, real verification, payments, or production safety guarantees.

## Current status

Milestone 1 shell is implemented with four Compose destinations, persistent bottom navigation, and a Material 3 light/dark design system.

Milestone 2 adds the immutable domain models, repository contracts, Chennai fixtures, deterministic journey filtering, and in-memory mock repositories. The UI remains unchanged.

Milestone 2.1 centralizes repository ownership and makes booking mutations atomic under a shared in-memory lock.

Milestone 3 adds the MapLibre-based Discover map, MapTiler configuration, journey markers, and map/list filtering. Live map-tile verification on the test device remains pending.

## Build

Use JDK 25 and Android SDK 36:

```powershell
# Ensure JAVA_HOME points to JDK 25 and ANDROID_HOME points to Android SDK 36.
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

## MapTiler demo map

The Discover map uses the MapTiler `streets-v4` style. Configure a MapTiler API
key locally as `maptiler.apiKey=...` in the ignored `local.properties` file, or
set the `MAPTILER_API_KEY` environment variable before building. The key is
packaged in the client APK and is extractable. Apply suitable usage restrictions
and monitor its quota in MapTiler Cloud. Without a key, Discover keeps the journey list
available and shows a map-unavailable message.
MapTiler's free plan is non-commercial; reassess the provider plan before any
commercial launch.
