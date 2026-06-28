# Virgin Active - Submission

## Running the app locally

**Prerequisites:** Android Studio (latest stable).

1. Open the project root in Android Studio.
2. Select the `app` run configuration and target a device or emulator running API 36+.
3. Build and run:
   ```
   ./gradlew installDebug
   # or just hit play in Android Studio
   ```

No API keys or local config needed - the app points at the mock server included in the assessment bundle. The base URL is set in `core/network`.

---
## Approach & design choices

### Multi-module clean architecture

The project is structured as `app → feature:* → core:*`. Feature modules never depend on each other; they communicate only through the `app` navigation host. This keeps build times incremental and prevents accidental coupling.

This project was scaffolded from a personal Android template that uses a weather app as its reference implementation. I used an LLM to assist with the initial conversion - renaming packages, replacing placeholder screens, and wiring up the Virgin Active API (serialisers + DTOs) in place of the weather service. Link: https://github.com/frankyang289/modular-compose-template .

### Server-driven home screen

The home feed is assembled from a polymorphic JSON manifest. Each block has a `type` field and its own shape; the deserializer is a `JsonContentPolymorphicSerializer` that switches on `type` before delegating to the concrete DTO. Unknown types fall through to a `ManifestBlock.Unknown` so the app never crashes on a block the client hasn't seen before.

This is a nice property for rolling out new block types server-side without a forced app update, though it does mean the client can't validate the full contract at compile time. If the team ever moves to a schema first approach (Protobuf + schema) you'd get that safety back.

What I'd do with more time:
- Observability - log a non-fatal event whenever ManifestBlock.Unknown is hit, so the team has visibility when a block is being dropped on a given client version.
- Caching & offline - cache the last-known manifest locally (Room/DataStore) and serve it while a fresh fetch is in progress, for instant load and offline support.
- Block versioning - add a versioning mechanism so the server can ship breaking changes to existing blocks without a forced client update.
- Skeleton loading - implement into the client a shimmer placeholder rendered in the expected layout before the real data arrives.

### Auth & token lifecycle

Auth tokens are stored in encrypted DataStore. On every authenticated request an `AuthInterceptor` injects the `Authorization` header. If the token is within 60 seconds of expiry, `SessionTokenProvider.getAccessToken()` returns `null`, causing the interceptor to omit the header deliberately - triggering a 401, which the `TokenAuthenticator` catches and uses to perform a silent refresh before retrying the original request.

What I implemented that was not in the spec:
- Logout - added a logout option in the settings menu that clears the stored session from DataStore and returns the user to the login screen.

What I'd do with more time:
- Request cancellation on logout - cancel all ongoing OkHttp calls the moment logout is triggered so no request can sneak through with a stale token.
- Proactive expiry checks - rather than relying on a 401 to trigger refresh, schedule a background refresh before the token expires so the user never hits an unnecessary round-trip.

### Reusable `core/ui` composables

Common UI patterns (`ScreenLoading`, `ScreenError`, `InfoRow`, `ClassStatusChip`) live in `core:ui` rather than being duplicated across feature screens.

What I'd do with more time:
- Preview annotations - add @Preview for each composable in core:ui so designers and reviewers can inspect them in isolation without running the app.
- Screenshot tests - the template already has Roborazzi wired up; core:ui composables are the ideal candidates for screenshot regression tests since they're stateless and self-contained.
- Theming variants - test and preview each component in light, dark, and large-font configurations to catch contrast and layout issues early.
- Granular UI composables - break down block-level composables (e.g. HeroBlock, ClassCarouselBlock) into smaller primitives (SectionHeader, HorizontalCardList, BadgeChip) so new server-driven block types can be assembled from existing pieces rather than written from scratch each time.
- Primitive design tokens - wrap Material 3 Button, Text, Chip etc. in core:ui equivalents (VaButton, VaText) so typography, colour, and spacing are enforced consistently across every screen, and a single change propagates everywhere rather than hunting down every call site.

### Use of AI
- Initial conversion - renaming packages, generating DTOs and serialisers from the API responses, and wiring up the network layer from the weather template.
- Navigation wiring - I used AI to wire up the Navigation 3 back stack, entry providers, and bottom navigation bar. I questioned the initial approach of reading club and class IDs from SavedStateHandle (as you would with Navigation Component), which surfaced the incompatibility with typed nav keys and led to the @AssistedInject factory pattern as the correct solution.
- Refactoring - AI was used to refactor composables like `InfoRow` and `StatusChip` to the `core:ui` module.
- Calendar & reminder integration - I had no prior experience with the Android Calendar Provider or reminder APIs, so I used AI to implement the "Add to calendar" flow on the booking confirmation screen.
- Placeholder images - the mock API references image assets that aren't included in the bundle. I used AI to generate a placeholder drawable that renders in place of any missing image, so the UI remains visually coherent rather than showing empty space.
---

## API observations worth flagging

**Class detail is derived from the timetable, not a dedicated endpoint.**
There is no `/classes/{id}` endpoint; detail data is fetched by loading the full club timetable and finding the matching `classId`. This means a request for a class detail screen costs a full timetable fetch. If direct class lookup becomes common (push notifications, share links), a dedicated endpoint would be worth raising.

