# Wandert

An Android demo app that suggests day hikes around Vienna, built to show
[A2UI](https://a2ui.org): an AI agent describes the UI as JSON, and the app renders it natively with
its own Jetpack Compose components. The agent picks from the building blocks the app offers; the app
decides how they look.

## Text only → A2UI

The same question, first answered with text only, then with A2UI:

<p>
  <img src="docs/images/text-only.png" width="270" alt="A text-only reply: a wall of raw markdown about one hike">
  &nbsp;→&nbsp;
  <img src="docs/images/a2ui.png" width="270" alt="An A2UI reply: hike cards with a photo, stats, an elevation profile and a Choose this hike button">
</p>

The whole flow: ask, choose a hike, follow it live, and get a summary at the end.

| Ask | Choose | Walk | Done |
|---|---|---|---|
| <img src="docs/images/a2ui.png" width="200" alt="Hike cards with a photo, stats, an elevation profile and a Choose this hike button"> | <img src="docs/images/choose.png" width="200" alt="The chosen Kahlenberg loop with a Start here button"> | <img src="docs/images/walk.png" width="200" alt="The live walk: kilometres done and left, the ETA, the position on the elevation profile, and Pause and End hike buttons"> | <img src="docs/images/summary.png" width="200" alt="Hike done: distance, time, ascent and highest point"> |

## How it works

The agent streams A2UI messages (`createSurface`, `updateComponents`, `updateDataModel`).
`ChatViewModel` passes them to the A2UI processor, which checks every component against the app's
trusted catalog; `A2uiSurface` renders them with the app's own design system. When the user taps a
button, the action flows back to the agent, which answers with the next surface.

The agent can only use the components the app provides. Here it asks for a `PayNowWebView`; the app
rejects it with `VALIDATION_FAILED`, and the agent rebuilds the answer from components that exist.
The `{ }` button opens the wire log with every message in and out.

| The app refuses it | The agent answers again | The wire log |
|---|---|---|
| <img src="docs/images/rogue-error.png" width="220" alt="Pay for trailhead parking, with an Error box where the PayNowWebView would be, while the agent thinks"> | <img src="docs/images/rogue-fixed.png" width="220" alt="The same surface, now saying the app blocked PayNowWebView, with an Open payment page button"> | <img src="docs/images/rogue-wire.png" width="220" alt="The wire log: the VALIDATION_FAILED error goes out, and a new createSurface and updateComponents come in"> |

## Run it

You need Android Studio (or the Android SDK) and a device or emulator.

```bash
./gradlew :app:installDebug
```

The app starts on the **live** agent. Switch the top bar to **script** to use canned replies: they
work offline and need no setup. Try the suggestion chips, **Rogue agent** included.

### The live agent

The live agent is Gemini through [Firebase AI Logic](https://firebase.google.com/docs/ai-logic),
protected by [App Check](https://firebase.google.com/docs/app-check). Without the setup below the
app still builds, and every live reply is "Agent unavailable".

1. [Create a Firebase project](https://console.firebase.google.com/) and add an Android app with
   the package name `com.wandert`.
2. In the console, open **AI Logic** and enable the **Gemini Developer API**
   ([guide](https://firebase.google.com/docs/ai-logic/get-started?platform=android)).
3. Download `google-services.json` into `app/`. It is gitignored: each developer uses their own.
4. Install and open the app, then find the App Check debug token in logcat:
   `adb logcat -s com.google.firebase.appcheck.debug.internal.DebugAppCheckProvider`.
5. Register the token in the console under **App Check → Apps → Manage debug tokens**
   ([guide](https://firebase.google.com/docs/app-check/android/debug-provider)).

Each install gets its own token: after uninstalling the app, register the new one.

## Project layout

Modules, build commands and conventions are in [AGENTS.md](AGENTS.md).

## The talk

Wandert was built for the talk **Show, Don't Tell: When AI Agents Write Your UI** at
[Mobileheads Vienna](https://www.mobileheads.at). Slides and recording: _coming soon_.
