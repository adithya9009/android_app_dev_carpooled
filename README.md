# Carpooled — Android app

Native Android client for the Carpooled shared-journey marketplace.

## Development environment

**Windows project workspace:** `C:\Users\adith\android-dev`

Keep all project-related local files under that directory. Clone the repository into:

```powershell
New-Item -ItemType Directory -Force -Path "C:\Users\adith\android-dev"
Set-Location "C:\Users\adith\android-dev"
git clone https://github.com/adithya9009/android_app_dev_carpooled.git carpooled
Set-Location "C:\Users\adith\android-dev\carpooled"
```

The repository is also intended for GitHub Codespaces. Codespaces files live in the cloud workspace; clone/sync the repository there rather than expecting it to access the Windows path directly.

## Planned stack

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- MVVM, repositories, coroutines and Flow
- Retrofit/OkHttp + Kotlin Serialization for backend communication
- Room when local persistence is needed
- FastAPI backend as a separate service

## Main app areas

- **Discover:** find shared journeys, with map and list views
- **Publish:** publish a journey and available seats
- **My Journeys:** manage journeys and booking requests
- **Profile:** account, trust and verification status

The initial demonstration focuses on a compact Chennai area including Pallavaram, Chromepet, Pammal, Guindy, Velachery and Chennai Airport.

## Product principles

- Users make final booking decisions; matching is recommendation, not automatic booking.
- Verification is required before real participation.
- No advertisements or AI-generated artwork.
- Keep the interface fast, accessible and uncluttered.

## Current status

Repository bootstrap documentation only. The Android Gradle project has not yet been generated. Start with the Android app shell and navigation, then add discovery and publishing flows using mock repositories before integrating a backend.
