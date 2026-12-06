# Carpooled — Product and Implementation Specification

Status: Approved planning baseline
Platform: Android
Initial release target: Functional demonstration build
Product: Shared-journey marketplace

## 1. Locked decisions

| Area | Decision |
|---|---|
| Map data | OpenStreetMap (OSM) |
| Initial map renderer | MapLibre Native for Android, subject to compatibility verification |
| Initial authentication | Mock/demo authentication |
| Visual design | Modern, clean, native Android UI using Material 3 |
| Offline support | Basic local persistence and cached demo data |
| Android language | Kotlin |
| UI toolkit | Jetpack Compose |
| Architecture | MVVM with UI/domain/data separation |
| Initial backend dependency | None; mock repositories first |

The map data source, map renderer, and tile-hosting provider are separate concerns. Keep the tile source configurable and replaceable. Display required OSM/provider attribution and comply with the selected tile provider's usage policy. Do not bulk-download or prefetch public OSM tiles. Do not treat the public OSM standard tile service as a guaranteed production hosting service.

## 2. Product objective

Carpooled helps people discover and publish shared journeys. A publisher offers spare seats on a journey; a rider discovers a compatible journey and submits a request. The app recommends possible matches, but people make the final decisions.

The initial app must be demonstrable without a live backend, account service, routing engine, payment provider, or external geocoding service.

## 3. Target demonstration

Use a compact Chennai demonstration area with these named places:

- Pallavaram
- Chromepet
- Pammal
- Guindy
- Velachery
- Chennai Airport
- Adambakkam

Treat the selected coverage area as a demonstration geography, not a legal, municipal, or production service boundary. Store demo place coordinates in one curated fixture/configuration file. Use representative, checked coordinates; do not scatter coordinates through composables or invent exact addresses. Make it clear in the UI that the initial dataset is demonstration data.

Example journeys include Pallavaram to Guindy, Chromepet to Velachery, Pammal to Guindy, Chennai Airport to Adambakkam, and Chromepet to Guindy. These are fixture examples, not promises of live availability.

## 4. Main navigation

The app has four top-level destinations:

1. Discover
2. Publish
3. My Journeys
4. Profile

Use one Activity and Navigation Compose. Preserve navigation state when switching top-level destinations where practical. Back navigation must behave predictably. Show a useful empty state when a destination has no items.

## 5. Functional requirements

### 5.1 Demo entry and profile

- Start directly in a clearly labelled demo session or provide a simple demo-entry screen.
- Provide at least one seeded demo account.
- Allow switching between seeded demo personas where this helps demonstrate publisher and rider flows.
- Expose an AuthRepository interface and a MockAuthRepository implementation.
- Do not collect real passwords, OTPs, government ID numbers, or identity documents.
- Do not describe mock login or mock verification as real security or identity verification.
- Keep the authentication boundary replaceable for a future real authentication provider.

### 5.2 Discover

The Discover screen is the main landing destination.

Required capabilities:
- Show a map and a list of available demo journeys.
- Allow switching between map and list presentation.
- Let the user select an origin and destination from the Chennai demo-place catalogue.
- Allow a departure date/time filter.
- Filter by vehicle category and available seats.
- Offer a clear empty state and a reset-filters action.
- Show journey cards with origin, destination, departure, vehicle category, available seats, and listed fare where supplied.
- Selecting a card opens Journey Details.
- Map markers and list cards must represent the same filtered result set.
- Selecting a marker should identify/highlight the corresponding journey card or open its details.
- Show an OSM/provider attribution notice on the map.
- Request location permission only if a feature genuinely needs it. The app must remain usable without location permission.

Vehicle categories:
- Car
- Bus
- Van
- Professional taxi

Do not add bikes to the vehicle catalogue.

Search and matching:
- The initial implementation uses deterministic local filtering and a transparent compatibility heuristic, not a remote AI service.
- Consider origin proximity, destination proximity, departure-time window, vehicle category, and remaining seats.
- Explain why a result matched when practical.
- Never automatically book, accept, or reserve a seat.
- Do not show a numerical route-fit percentage unless the calculation is defined, deterministic, and tested.
- Do not claim road-route similarity when no route geometry or routing service is available.

### 5.3 Map and place selection

- Use OpenStreetMap-based map data through a replaceable MapLibre map integration.
- Keep map rendering behind a small reusable map component/interface so the rest of the app does not depend directly on the map SDK.
- Keep tile URL/provider configuration in one location; do not hard-code tile URLs in screen composables.
- Display attribution required by OSM and the tile provider.
- Do not bulk-download, crawl, or prefetch tiles from public OSM infrastructure.
- Do not promise offline map tiles. Basic offline support means saved app data remains available; the basemap may require connectivity.
- The first demo can use the curated place catalogue rather than live geocoding.
- Use actual road-route geometry only when supplied by a routing provider. Otherwise show endpoints and textual route information; never draw a straight line and present it as a real driving route.
- Provide graceful map loading/error/empty states and a list fallback if the map cannot load.

### 5.4 Publish

Provide a clear journey-publishing flow with validation.

Required fields:
- Origin
- Destination
- Departure date
- Departure time
- Vehicle category
- Total seat capacity offered
- Available seats at publication
- Fare per seat, optional
- Short note/preferences, optional

Rules:
- Origin and destination must differ.
- Departure must be in the future for a newly published journey.
- Seat counts must be positive and internally consistent.
- Fare cannot be negative.
- Required fields must have inline validation and accessible error messages.
- Show a review/confirmation step before publishing.
- Publishing updates the local mock repository and the journey becomes discoverable.
- A successful publish action must have visible confirmation.
- No payment collection or money transfer is in scope.

### 5.5 Journey details

Show:
- Origin and destination
- Departure date/time
- Vehicle category
- Publisher profile summary and demo verification label
- Available seats
- Fare if supplied
- Publisher's optional note
- Map/route overview when supported
- Clear request-to-join action for eligible demo riders

Keep route information honest. If actual road geometry is unavailable, show place names and a simple endpoint overview rather than a fabricated route.

### 5.6 Booking requests

For the demo, implement the request lifecycle locally.

Rider actions:
- Submit a request to join a journey.
- View the request status.
- Cancel a pending request.

Publisher actions:
- View incoming requests for journeys they published.
- Accept or decline a pending request.

Suggested states:
- PENDING
- ACCEPTED
- DECLINED
- CANCELLED

Rules:
- Only the publisher can accept or decline a request.
- Only the requesting rider can cancel their pending request.
- Accepted requests must not exceed the journey's seat capacity.
- Do not automatically accept a request.
- Prevent duplicate active requests from the same rider for the same journey.
- State changes must update Discover and My Journeys consistently.
- Demo status is not a real-world booking guarantee.

### 5.7 My Journeys

Provide clear sections or tabs for:
- Journeys I published
- Requests/journeys I joined
- Incoming requests requiring the publisher's attention

Show meaningful status labels and empty states. Allow a publisher to inspect incoming requests and act on pending requests. Keep the experience understandable without a backend.

### 5.8 Profile and trust

Show:
- Demo user's display name
- Basic profile information
- Published and joined journey counts where available
- Clearly labelled demo verification status
- Basic app preferences

Do not request, store, or display real identity-document information. Do not implement real identity verification in the Android client. In a production release, eligibility and verification must be enforced by the backend, not trusted from a client-side boolean.

## 6. Domain model baseline

Use typed domain models rather than passing UI strings through the data layer.

Suggested entities:
- UserProfile: id, displayName, optional avatar reference, demoVerificationStatus
- Place: id, name, locality, latitude, longitude
- Journey: id, publisherId, origin, destination, departureAt, vehicleCategory, seatCapacity, availableSeats, optional farePerSeat, optional note, status
- BookingRequest: id, journeyId, riderId, requestedAt, status
- JourneySearchFilter: origin, destination, departure window/date, vehicle category, minimum seats
- DemoVerificationStatus: NOT_VERIFIED, DEMO_VERIFIED
- VehicleCategory: CAR, BUS, VAN, PROFESSIONAL_TAXI
- JourneyStatus: PUBLISHED, CANCELLED, COMPLETED
- BookingRequestStatus: PENDING, ACCEPTED, DECLINED, CANCELLED

Use stable IDs and a single source of truth for demo fixtures. Avoid embedding display text as logic.

## 7. Data and offline behaviour

- Use repository interfaces in the domain layer.
- Begin with mock implementations and seeded fixture data.
- Add Room for persistent demo journeys, profiles, and booking requests when implementing persistence.
- Use DataStore only for small preferences such as selected demo persona or UI settings.
- The app must launch and show saved demo content without network access.
- Clearly distinguish cached/saved data from live data in the UI where relevant.
- If an operation is local-only, describe it as a demo/local action.
- Do not build a complex background synchronization queue in this phase.
- The map basemap may be unavailable offline; keep list-based access to saved journeys.

## 8. Visual and interaction requirements

Design direction:
- Modern native Android visual language.
- Material 3 components and typography.
- Clear information hierarchy and compact, legible journey cards.
- Consistent spacing, iconography, shape, and colour tokens.
- Light and dark theme support.
- Responsive layouts and proper system-bar insets.
- Restrained transitions and animation; avoid decorative motion.
- No ads, ad SDKs, AI-generated artwork, or decorative stock imagery.
- Use native/vector icons and meaningful labels.
- Include loading, empty, error, and success feedback.
- All controls must perform their advertised action; no decorative fake buttons.
- Support content descriptions, sensible touch targets, and readable contrast.

## 9. Non-goals for the initial demo

Do not implement these unless separately approved:
- Production authentication or phone OTP
- Real identity document capture or verification
- Payments, wallets, refunds, or payouts
- Live GPS tracking or background location tracking
- Real-time chat or calling
- Push notifications
- Production geocoding/search
- A self-hosted routing engine such as OSRM
- Backend deployment, PostgreSQL hosting, or Docker infrastructure
- Complex offline mutation synchronization
- Commercial launch, legal compliance claims, or guarantees of user safety

## 10. Quality requirements

- App builds and launches on a physical Android device.
- Core workflows work with seeded demo data and without backend connectivity.
- No crashes on empty, loading, or error states.
- Form inputs are validated.
- Booking capacity and ownership rules are tested.
- Map failure does not make Discover unusable.
- Light and dark themes are usable.
- Tests cover domain rules, ViewModel state, navigation, and key UI interactions.
- Add no secret keys or private user data to the repository.

## 11. Completion definition

The initial demonstration is complete when a tester can:
1. Enter a demo session.
2. Browse the seeded Chennai journeys on the map and in a list.
3. Filter and open journey details.
4. Publish a new journey.
5. See the new journey in Discover and My Journeys.
6. Submit a join request from a rider persona.
7. Accept or decline that request from a publisher persona.
8. See the resulting status reflected consistently.
9. Restart the app and retain locally saved demo data.
10. Use the app's core list-based functionality when the map/network is unavailable.
