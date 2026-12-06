# Carpooled Android — Copilot instructions

## Product
Build a native Android app for discovering and publishing shared journeys. Users make all final booking decisions; matching software only recommends compatible journeys.

Initial demo geography: the selected compact Chennai region covering Pallavaram, Chromepet, Pammal, Guindy, Velachery and Chennai Airport. Treat this as a demo area, not a hard-coded production boundary.

## Android stack
- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- MVVM with UI, domain and data separation
- Coroutines and Flow
- Repository pattern
- Retrofit/OkHttp and Kotlin Serialization when backend integration begins
- Room only when local persistence is needed

## Main destinations
1. Discover
2. Publish
3. My Journeys
4. Profile

Discovery should support both map and list presentations. Route selection/details should support both map and readable route information. User verification must be completed before a user can participate in real bookings; UI prototypes may use clearly labelled mock states.

## Engineering rules
- Inspect the existing project before changing it.
- Make small, reviewable changes; do not rewrite unrelated files.
- Keep business logic out of composables.
- Use ViewModels for screen state and repositories for data access.
- No fake buttons or silently non-functional controls.
- Add previews and tests for meaningful UI/domain behaviour.
- Keep dependencies current and compatible; explain version choices.
- Never commit API keys, credentials, signing keys, personal data or secrets.
- Do not add ad SDKs.
- Do not add AI-generated artwork or decorative image assets.
- Prefer native vector icons, clear typography and restrained animation.
- Preserve accessibility, light/dark theme support and responsive layouts.
- Do not implement real identity verification by trusting client-side state. Enforce eligibility on the backend before launch.

## Workflow
- Work one milestone at a time.
- Before editing, summarize the plan and list files expected to change.
- After editing, run the relevant Gradle tests/build and report exact results.
- Do not claim a build passed unless it was actually run.
- Ask before introducing a new architectural dependency or changing product decisions.
