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

Planning documentation is in place. The Android Gradle project has not yet been generated. Begin with Milestone 0 in docs/ROADMAP.md: inspect the Codespaces toolchain, create the minimal Android project, and verify a debug build before adding product features.
