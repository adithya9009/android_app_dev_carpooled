# Carpooled — Copilot Execution Roadmap

Status: Approved planning baseline
Execution model: One milestone per Copilot task, reviewed and built before proceeding.

## Working agreement

Copilot is the implementation agent. The project owner reviews product behaviour, architecture, and acceptance criteria.

For every milestone, Copilot must:
1. Inspect the repository and current branch before editing.
2. Read README.md, PROJECT_SPEC.md, ARCHITECTURE.md, ROADMAP.md, and .github/copilot-instructions.md.
3. Summarise the plan and exact files expected to change.
4. Implement only the current milestone.
5. Run the relevant tests and Gradle build commands.
6. Report commands, outcomes, changed files, known issues, and anything not tested.
7. Stop when the milestone acceptance criteria are met. Do not silently begin the next milestone.

Do not allow Copilot to invent product decisions, add unapproved services, or replace the architecture wholesale. Review diffs before accepting changes.

## Milestone 0 — Inspect and bootstrap Android project

Goal: Convert the documentation-only repository into a valid Android project.

Tasks:
- Inspect current repository contents and environment.
- Create a minimal single-Activity Android application using Kotlin, Jetpack Compose, and Material 3.
- Configure Gradle Kotlin DSL and a version catalog.
- Set a sensible application ID, app name Carpooled, min/target SDK based on current stable Android tooling, and Java/Kotlin toolchain compatibility.
- Add Navigation Compose only if required for the shell.
- Add a minimal theme with light/dark support.
- Add a basic launch screen and one placeholder screen.
- Add a Gradle wrapper using a compatible official Gradle distribution.
- Add a basic README section describing how to build.
- Do not add map, Room, backend, authentication SDK, analytics, ads, or payment dependencies yet.

Acceptance:
- Project syncs successfully in the chosen environment.
- ./gradlew testDebugUnitTest succeeds.
- ./gradlew assembleDebug succeeds.
- Debug APK can be installed and launched on a physical Android device.
- No generated project files or local SDK paths are committed.

## Milestone 1 — App shell and design system

Goal: Build the complete navigation shell and reusable UI foundation.

Tasks:
- One Activity.
- Four bottom-navigation destinations: Discover, Publish, My Journeys, Profile.
- Navigation Compose with sensible back-stack behaviour and preserved top-level navigation state.
- Material 3 light/dark theme, typography, spacing and shape tokens.
- Reusable buttons, cards, chips, empty-state, loading and error components.
- Each destination has a meaningful placeholder state, not a blank screen.
- Add accessible labels/content descriptions and system-bar insets.
- Add previews for reusable composables.

Acceptance:
- All four destinations are reachable.
- Top-level navigation behaves consistently.
- Light and dark themes render correctly.
- No inert/fake controls.
- UI tests cover navigation and launch.
- assembleDebug and unit tests pass.

## Milestone 2 — Domain models and shared mock data

Goal: Establish the data contracts before building disconnected screens.

Tasks:
- Add domain models, enums, repository interfaces and use cases.
- Add curated Chennai demo places and journey fixtures in one location.
- Add a shared mock repository/data source.
- Add deterministic search/filter behaviour.
- Define explicit booking rules and test them.
- Add a mock demo profile/session.
- Keep domain models independent of Compose and Android framework classes.

Acceptance:
- All features can read from the same mock data source.
- Journey filtering returns deterministic results.
- Booking invariants have unit tests.
- No screen-specific duplicate fixture databases.
- Tests and build pass.

## Milestone 3 — Discover and OpenStreetMap map

Goal: Deliver usable journey discovery with map/list parity.

Tasks:
- Build Discover filters: origin, destination, departure date/time, vehicle category and minimum seats.
- Build journey cards and detail navigation.
- Add map/list toggle.
- Integrate MapLibre Native with an OSM-based tile source after verifying current dependency/API compatibility.
- Centralise tile provider configuration and attribution.
- Add journey markers and marker selection.
- Add list fallback when map loading fails.
- Use the curated demo-place catalogue; no live geocoding dependency.
- Do not add routing or fabricated route lines.

Acceptance:
- The same filtered journeys appear in map markers and list cards.
- Marker/card selection opens the corresponding journey.
- OSM/provider attribution is visible.
- The map can fail without blocking list discovery.
- No public tile bulk-download/prefetch behaviour.
- Tests and build pass.

## Milestone 4 — Journey details and publishing

Goal: Allow demo users to inspect and publish journeys.

Tasks:
- Journey details screen.
- Publish form with validation and review step.
- Vehicle categories: car, bus, van, professional taxi.
- Date/time, places, seat capacity, available seats, optional fare and optional note.
- Persist created journeys through the repository.
- Make newly published journeys visible in Discover and My Journeys.

Acceptance:
- Invalid forms show clear validation.
- Valid forms publish successfully.
- New journeys appear in all relevant screens from one data source.
- Fare is optional and cannot be negative.
- No payment functionality.
- Tests and build pass.

## Milestone 5 — Booking request workflow

Goal: Implement the end-to-end demo request lifecycle.

Tasks:
- Rider submits a request from Journey Details.
- Publisher sees incoming requests.
- Publisher accepts or declines pending requests.
- Rider can cancel their own pending request.
- Reflect status consistently in Journey Details, Discover, and My Journeys.
- Enforce duplicate-request, ownership, state-transition and capacity rules in domain/use-case/repository layers.

Acceptance:
- Demo can be tested by switching between seeded rider and publisher personas.
- All state transitions work.
- Accepted requests cannot exceed seats.
- Unauthorized actions are unavailable in the UI and rejected by domain logic.
- Tests cover allowed and rejected transitions.
- Build passes.

## Milestone 6 — My Journeys and Profile

Goal: Complete all four primary app areas.

Tasks:
- Published journeys section.
- Rider requests/joined journeys section.
- Incoming publisher requests section.
- Profile details and demo verification label.
- Demo persona switch.
- Useful empty, loading, and error states.
- No collection of real personal identity data.

Acceptance:
- All core user tasks can be completed from the four navigation destinations.
- Demo verification is clearly labelled as mock.
- States are consistent after booking actions.
- Build and tests pass.

## Milestone 7 — Basic offline persistence and resilience

Goal: Preserve useful demo data between app launches and handle missing connectivity.

Tasks:
- Add Room for demo journeys and booking requests.
- Persist the minimum demo profile/session data needed for the demo.
- Seed fixtures idempotently without overwriting user-created demo data on each launch.
- Add DataStore only if preference persistence is required.
- Ensure list discovery and saved data work offline.
- Provide a clear map loading/error fallback.
- Do not implement background sync or promise offline map tiles.

Acceptance:
- User-created demo journey/request state survives app restart.
- Core list workflow works with network disabled.
- Map unavailable state is handled gracefully.
- No repeated fixture reset or data duplication.
- Tests and build pass.

## Milestone 8 — Polish, QA and demo readiness

Goal: Make the app dependable for the project demonstration.

Tasks:
- Review spacing, typography, contrast, touch targets and content descriptions.
- Test smaller and larger screen sizes.
- Test light/dark modes.
- Test slow/no network and map failure.
- Test empty data and invalid form states.
- Remove dead code, unused dependencies and placeholder controls.
- Verify app label/icon and demo flow.
- Produce a debug APK and document installation steps.
- Prepare a short scripted demo journey.

Acceptance:
- Fresh install demo works reliably.
- Main user journey can be demonstrated without a backend.
- No known blocking crash or broken primary action.
- Tests and assembleDebug pass.
- Final known limitations are documented.

## Deferred post-demo milestone — Backend integration

Only begin after the Android demo is stable and separately approved.

Potential scope:
- FastAPI service
- PostgreSQL + PostGIS
- Authentication
- Server-side verification/eligibility
- Journey and booking APIs
- RouteFit candidate service
- Routing provider integration if needed

The backend must enforce booking ownership, seat capacity, and verification. Never rely on Android client checks as the production security boundary.

## Copilot prompts by stage

### Planning/inspection prompt

Read the project documentation and inspect the entire repository. Do not edit files yet. Compare the existing state with Milestone 0 in ROADMAP.md. Return: (1) detected repository/environment state, (2) implementation plan, (3) exact files to create/change, (4) compatibility risks and dependency choices, and (5) exact validation commands. Do not start implementation until asked.

### Milestone implementation prompt

Implement only Milestone [N] from ROADMAP.md. Follow PROJECT_SPEC.md, ARCHITECTURE.md, and .github/copilot-instructions.md as the source of truth. First inspect the current code and explain the plan and expected file changes. Then implement the milestone with small, reviewable changes. Do not implement later milestones or introduce unapproved dependencies/product behaviour. Run all relevant tests and ./gradlew assembleDebug where available. Report exact commands and outcomes, changed files, and unresolved issues. Never claim tests/build passed unless they were actually run.

### Review/fix prompt

Review the current diff against the acceptance criteria for Milestone [N]. Look for compile errors, broken flows, state inconsistencies, accessibility issues, dependency problems, and violations of project documentation. Do not add new features. Fix only defects within this milestone, rerun relevant tests/build, and provide a concise review report with exact results.

### Pre-merge review prompt

Do a read-only review of the full diff since the previous accepted milestone. Identify correctness, architecture, UI, accessibility, privacy, offline, and test coverage issues. Rank findings by severity and cite exact file/line locations. Do not change files. Do not approve the milestone if any blocking issue remains.
