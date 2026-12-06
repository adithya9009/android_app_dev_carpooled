# Carpooled Android — Copilot instructions

## Source of truth
Before planning or editing, read these repository documents:
- docs/PROJECT_SPEC.md — product requirements and locked decisions
- docs/ARCHITECTURE.md — boundaries, models, repositories, map and testing design
- docs/ROADMAP.md — milestones, acceptance criteria and Copilot workflow
- README.md — repository overview and environment notes

If instructions appear to conflict, do not silently choose. Explain the conflict and ask the project owner. The approved specification and architecture take precedence over Copilot assumptions.

## Locked product decisions
- Native Android application for a shared-journey marketplace.
- Map data: OpenStreetMap; initial renderer: MapLibre Native, after compatibility verification.
- Authentication for the demo: mock/demo accounts only.
- Visual design: modern, clean native Android UI using Material 3.
- Offline: basic local persistence and saved demo data; no complex synchronization.
- Main destinations: Discover, Publish, My Journeys, Profile.
- Vehicle categories: car, bus, van, professional taxi. Do not add bikes.
- Users make all final booking decisions; matching only recommends.
- No advertisements, ad SDKs, AI-generated artwork, or decorative stock imagery.

## Initial Chennai demo geography
Use a curated set of representative places: Pallavaram, Chromepet, Pammal, Guindy, Velachery, Chennai Airport and Adambakkam. This is demo geography, not a production service boundary. Keep coordinates centralised and checked; do not invent exact addresses.

## Engineering rules
- Inspect the existing repository and current environment before changing anything.
- Work on one roadmap milestone at a time.
- Before editing, summarise the plan and exact files expected to change.
- Keep the first application in one Gradle app module; do not over-modularise.
- Use Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM, repositories, coroutines and Flow.
- Keep UI, domain and data responsibilities separate.
- Keep business logic out of composables.
- Use ViewModels for screen state and repository interfaces for data access.
- Use one shared mock data source so screens show consistent state.
- Use Room/DataStore only when the relevant milestone needs local persistence/preferences.
- Isolate MapLibre behind an app-owned map component/interface.
- Display required OSM and tile-provider attribution. Respect tile service policies. Never bulk-download or prefetch public OSM tiles.
- Do not draw straight endpoint lines and label them as real road routes.
- Do not add real authentication, ID-document capture, payments, live tracking, chat, backend hosting, OSRM or Docker unless explicitly approved.
- No fake buttons or silently non-functional controls.
- Add previews and tests for meaningful UI/domain behaviour.
- Use current stable, compatible dependencies and centralise versions in the Gradle version catalog.
- Explain and seek approval before adding an architectural dependency or changing a product decision.
- Never commit API keys, credentials, signing keys, private personal data or secrets.
- Do not claim mock verification is real verification. Production eligibility and booking rules must be enforced by the backend.
- Preserve accessibility, light/dark themes, responsive layouts and system-bar handling.
- Do not rewrite unrelated files.

## Workflow and validation
- After implementation, run relevant Gradle tests and assembleDebug where the environment permits.
- If the Codespace lacks Java or Android SDK components, report exactly what is missing and propose a user-space/Codespaces-compatible setup before attempting system-wide changes.
- Report exact commands and actual results. Never claim a build or test passed unless it was run.
- Stop at the current milestone's acceptance criteria and wait for review before starting the next one.
