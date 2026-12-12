# Wandert: agent instructions

## What the app is

**Wandert** is an Android demo app, not a product, that suggests day hikes around Vienna. It uses
the A2UI protocol: an AI agent describes the UI, and the app renders it natively with its own
trusted components. So far it shows a chat: an empty chat invites you with a trail picture and
"Where to today?"; type a message or tap a suggestion and it appears as your message; no agent
answers yet.

## Build

```bash
./gradlew :app:assembleDebug testDebugUnitTest   # build and unit tests
./gradlew spotlessCheck detekt lint              # formatting, static analysis, Android Lint
ANDROID_SERIAL=<device> ./gradlew connectedDebugAndroidTest   # UI tests
ANDROID_SERIAL=<device> ./gradlew :app:installDebug
```

CI (`.github/workflows/ci.yml`) runs the first two lines on every pull request.

## Where things live

| Module                       | Put here                                                                                                                 |
|------------------------------|--------------------------------------------------------------------------------------------------------------------------|
| `build-logic`                | Convention plugins (application, library, compose, jvm.library, android.lint)                                            |
| `:app`                       | `MainActivity`, `WandertApp` (starts Koin with every module), window theme                                               |
| `:core:designsystem`         | Tokens in `theme/`, `AppTheme`, every `App*` component in `component/<name>/`                                            |
| `:feature:chat:domain`       | Plain Kotlin, no Android: what the chat needs, such as `SUGGESTIONS`                                                     |
| `:feature:chat:presentation` | `ChatScreen`, its state, actions and ViewModel; rows and `EmptyChat` in `components/`; `chatPresentationModule` in `di/` |

## Tech stack

Use what is already here:

- Kotlin, Jetpack Compose, Material 3 (Compose BOM)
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

## Assumptions

Don't assume. If a requirement is unclear, ask. If you must assume something to keep going, list it
under an **Assumptions** heading in your reply: what you assumed, why, and how to undo it, so we can
challenge it.
