# Carpooled — Android Architecture

Status: Approved planning baseline

## 1. Architecture goals

- Keep the first release small enough for a single Android app module.
- Separate UI, domain rules, and data access.
- Allow mock repositories to be replaced by network-backed repositories later.
- Keep map SDK details isolated from feature screens.
- Make screen state observable and testable.
- Avoid architecture and dependency complexity that does not serve the demo.

## 2. Proposed project structure

Use one Gradle app module initially. Organize code by responsibility and feature:

- app/
  - MainActivity and application entry point
  - app-level dependency/container wiring
- core/
  - common: shared result/state types and small utilities
  - design system: theme, typography, reusable UI components
  - navigation: destinations, navigation graph, top-level navigation
  - map: map abstraction, MapLibre integration, map configuration and attribution
- domain/
  - model: UserProfile, Place, Journey, BookingRequest, enums and filters
  - repository: interfaces for auth, journeys, bookings, and preferences
  - usecase: search/filter journeys, publish journey, create/cancel/respond to request
- data/
  - mock: seeded data and mock repository implementations
  - local: Room database, entities, DAOs and mappings
  - repository: repository implementations that coordinate local sources
- feature/
  - auth or demo entry
  - discover
  - publish
  - journey details
  - my journeys
  - profile

Keep this structure pragmatic. Do not create a separate Gradle module for every feature during the first milestone.

## 3. Dependency direction

- UI depends on domain use cases/models and design-system components.
- ViewModels depend on domain use cases/repository interfaces.
- Domain depends on Kotlin standard library and contains no Android UI types.
- Data implements domain repository interfaces.
- Core map wraps the map SDK and exposes a small app-owned interface/model.
- Feature composables must not directly call DAOs, HTTP clients, or map-provider tile APIs.

Avoid circular dependencies. Keep models flowing inward from data mappings to domain and then to UI state.

## 4. UI pattern

Each feature screen should follow:

- Screen composable: renders state and emits user actions.
- ViewModel: owns screen state and coordinates use cases.
- UI state: immutable state object or sealed state with explicit loading/content/empty/error representation.
- UI events/actions: typed events or callbacks for user interactions.

Use StateFlow for screen state and collect it lifecycle-aware from Compose. Keep business rules out of composables. Do not store important app state only in a composable remember block.

## 5. Repository boundaries

Define interfaces such as:

- AuthRepository
- JourneyRepository
- BookingRepository
- ProfileRepository or PreferencesRepository where justified

Initial implementations:
- MockAuthRepository
- MockJourneyRepository
- MockBookingRepository

Use one seeded demo data source so Discover, Journey Details, Publish, and My Journeys see consistent changes. Do not let each screen maintain its own disconnected fixture list.

Later implementations can use:
- Retrofit/OkHttp API clients
- Kotlin Serialization DTOs
- Room cache/local data source
- Repository implementations that coordinate network and local persistence

Do not add Retrofit, a server URL, or networking scaffolding before a feature needs it. Do not create a fake remote API.

## 6. Local persistence

Basic offline support:
- Room stores the demo journeys and booking requests.
- Room stores the minimum profile/demo-session data needed to restore the demo.
- DataStore may store small preferences, such as selected demo persona and theme preference.
- Seed fixtures safely and idempotently; do not reset user-created demo journeys on every launch.
- The list view must remain usable offline.
- Map tiles are not guaranteed to be available offline.

Do not introduce a background sync engine, WorkManager jobs, conflict resolution, or offline write queue in this phase.

## 7. Map boundary

Use MapLibre Native for Android if its current stable version is compatible with the project's Android/Kotlin/Gradle setup.

Expose a small app-owned map contract rather than allowing feature screens to depend on MapLibre classes. The contract should cover only what the app needs at first:
- Display a map centred on the demo region.
- Display journey/place markers.
- Notify the app when a marker is selected.
- Provide a way to focus the map on a selected place or marker.

Map source requirements:
- Use OpenStreetMap-based data.
- Keep tile provider URL/configuration centralised and replaceable.
- Display required OSM and tile-provider attribution.
- Respect the tile provider's terms and rate limits.
- Never bulk-download or prefetch tiles from the public OSM standard tile service.
- Do not commit private tile/API credentials.
- Keep Discover usable with a list fallback if map rendering fails.

Do not draw straight lines between endpoints and label them as road routes. A route line requires actual route geometry from an explicitly selected routing service. Routing is outside the initial scope.

Place search in the first demo can use curated Chennai places. Avoid depending on public geocoding rate limits for core app operation.

## 8. Matching and booking rules

Initial matching is a deterministic local filter/heuristic, not machine learning or generative AI.

Candidate compatibility may consider:
- Origin proximity
- Destination proximity
- Departure-time compatibility
- Vehicle category
- Available seats

Keep thresholds explicit and testable. Do not claim road-route overlap without route geometry. Return a list of candidates and optional human-readable match reasons; never auto-book.

Booking invariants:
- A rider cannot hold duplicate active requests for the same journey.
- Only the requesting rider can cancel a pending request.
- Only the publisher can accept or decline a pending request.
- Accepted requests cannot exceed seat capacity.
- State transitions must update every screen from the same repository source of truth.
- These are demo rules. The production backend must enforce the same rules transactionally.

## 9. Dependency and library policy

- Use current stable, mutually compatible versions at implementation time.
- Centralise versions in Gradle version catalog (libs.versions.toml).
- Do not copy old snippets with stale APIs.
- Add dependencies only when needed by the current milestone.
- Prefer Jetpack/AndroidX and well-maintained libraries.
- Avoid unnecessary dependency injection frameworks for the first app shell; simple constructor injection or an AppContainer is sufficient.
- Record why a non-standard library is required.
- Do not add ad, analytics, or tracking SDKs without explicit approval.

## 10. Testing strategy

Domain unit tests:
- Journey publish validation
- Journey filtering and matching
- Duplicate request rejection
- Ownership checks for request actions
- Seat-capacity enforcement
- Allowed booking state transitions

ViewModel tests:
- Loading/content/empty/error state
- Filter updates
- Publish success/failure
- Booking request state updates
- Consistent updates after accept/decline/cancel

UI/instrumentation tests:
- App launches and top-level navigation works
- Discover switches map/list modes
- Journey card opens details
- Publish validation is visible
- Demo request flow works
- Theme and content descriptions are sensible

Build checks:
- Run unit tests and assembleDebug after each meaningful milestone.
- Report exact command and outcome.
- Never claim success for a command that was not executed.

## 11. Future backend seam

When the UI and local workflows are stable, replace mock repositories with API-backed implementations.

Expected future backend:
- FastAPI
- PostgreSQL + PostGIS
- Server-authoritative authentication and verification
- Server-authoritative journey and booking rules
- RouteFit matching service

The Android app should not know database details. It should depend on domain repository interfaces and stable DTO-to-domain mappings.

Do not implement backend deployment, OSRM hosting, payment processing, or identity verification in the frontend milestone.
