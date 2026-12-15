# Wandert: agent instructions

## What the app is

**Wandert** is an Android demo app, not a product, that suggests day hikes around Vienna. It uses
the A2UI protocol: an AI agent describes the UI, and the app renders it natively with its own
trusted components. So far it shows a chat: an empty chat invites you with a trail picture and
"Where to today?"; type a message or tap a suggestion, and Gemini answers with native A2UI cards and text.
Tap "Choose this hike" on a card, and it answers the tap with that hike.
"Start here" walks it live on screen, and you can pause, resume or end the walk.
An ended walk turns into a "Hike done" summary.
The "Rogue agent" suggestion shows the safety net: the agent asks for a component outside the catalog, the app
refuses it, and the agent answers again with a link button.
The `script | live` switch in the app bar swaps Gemini for canned replies, so the demo also runs with no network. The
app starts live.

## Build

```bash
./gradlew :app:assembleDebug testDebugUnitTest   # build and unit tests
./gradlew spotlessCheck detekt lint              # formatting, static analysis, Android Lint
ANDROID_SERIAL=<device> ./gradlew connectedDebugAndroidTest   # UI tests
ANDROID_SERIAL=<device> ./gradlew :app:installDebug
```

CI (`.github/workflows/ci.yml`) runs the first two lines on every pull request.

## Where things live

| Module                       | Put here                                                                                                                                                                                     |
|------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `build-logic`                | Convention plugins (application, library, compose, jvm.library, android.lint)                                                                                                                |
| `:app`                       | `MainActivity`, `WandertApp` (App Check, then Koin with every module; Coil gets its image loader from Koin), `wandertModule` and `imageModule` in `di/`, window theme                        |
| `:core:a2ui`                 | `wandertCatalog`, the Basic Catalog under our own `WANDERT_CATALOG_ID` (Image loads with Coil, `AppImagePlaceholder` while loading or failed; Button and Card are `BrandButton`/`BrandCard`, drawn with `AppButton`/`AppCard`, same schema), our own `ElevationProfile`, `TrailProgress` and `HikeSummary` (`components/HikeComponents.kt`, over `AppElevationChart`/`AppTrailProgress`/`AppHikeSummary`), its JSON schema for the model, and `wire/toWireJson()` (a tap or error as v0.9.1 JSON)             |
| `:core:designsystem`         | Tokens in `theme/`, `AppTheme`, every `App*` component in `component/<name>/`                                                                                                                |
| `:feature:chat:domain`       | Plain Kotlin, no Android: what the chat needs, such as `SUGGESTIONS`, `AgentSource`, `AgentSwitch` (live or scripted agent; errors go to both) and `HikeTracker`                                                                                                     |
| `:feature:chat:data`         | The agent: `A2uiAgent` (stream → A2UI messages, `reply<n>`; a tap is the next turn, an error on a reply goes back to the model once and the fix keeps its surface), prompts in `assets/prompts/`; `GeminiModel`, the only Firebase code; `ScriptedAgent`, the offline backup (canned A2UI from `assets/scripts/`, surfaces from `reply101`); `hike/FakeHikeTracker` (walks a generated hike, a point a second, on the `progress` surface, with Pause and End hike buttons; ended, it becomes the `HikeSummary`)                                                         |
| `:feature:chat:presentation` | `ChatScreen`, its state, actions and ViewModel (a walkable `start_hike`, `pause_hike` and `end_hike` go to the `HikeTracker`, any other tap to `sendAction`, every error to `sendError`), `wire/Wire` (the log of every A2UI message in and out, `ChatState.wire`); rows, `EmptyChat`, `WireSheet` (the log, opened by the top bar's `{ }` button) and `SurfaceFrame` (every agent surface, "AI-generated" on `reply<n>`, "simulated walk" on `progress`) in `components/`; `chatPresentationModule` in `di/` |

The agent needs `app/google-services.json` (gitignored, each developer's own). Without it the app
builds, and every reply is "Agent unavailable". A debug install answers only once its App Check
debug token (logcat, `DebugAppCheckProvider`) is registered in Firebase.

## Tech stack

Use what is already here:

- Kotlin, Jetpack Compose, Material 3 (Compose BOM), coroutines and Flow
- Firebase AI Logic (Gemini) and App Check, only in `:feature:chat:data` and `:app`
- Coil for images, with the app's `ImageLoader` from Koin (Wikimedia needs our User-Agent)
- kotlinx-serialization-json, tree API only (no `@Serializable`, no compiler plugin; never `org.json`)
- Koin: one module per layer in its `di/`, assembled in `WandertApp`; screens get their ViewModel
  with `koinViewModel()`
- Spotless with ktlint, detekt with compose-rules, Android Lint

Every version lives in `gradle/libs.versions.toml`, none in a build file.

## UI

`:core:designsystem` is the source of truth for the UI. Build every screen from its components and
read tokens only through `AppTheme`. Never invent a component, colour, size, spacing or layout. If a
screen needs something the design system does not have, stop and tell us what is missing; we decide
how to proceed.

## Definition of done

A change is done only when all of these pass:

1. The build: `./gradlew :app:assembleDebug`
2. Unit tests: `./gradlew testDebugUnitTest`
3. Formatting, static analysis and lint: `./gradlew spotlessCheck detekt lint`
4. UI tests on a device: `ANDROID_SERIAL=<device> ./gradlew connectedDebugAndroidTest`

New behaviour brings its own tests. A UI change also brings a device screenshot. Lint has no
baselines: fix a finding, or suppress it in place with a one-line reason.

JVM tests give `ChatViewModel` a fake A2UI parser: the library's uses Android's `JsonReader`, a stub
there.

## Assumptions

Don't assume. If a requirement is unclear, ask. If you must assume something to keep going, list it
under an **Assumptions** heading in your reply: what you assumed, why, and how to undo it, so we can
challenge it.
