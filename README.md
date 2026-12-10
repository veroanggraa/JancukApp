# J.A.N.C.U.K. App

**J**aringan **A**sisten **C**erdas **U**ntuk **K**onferensi — a 100% native Android, agentic AI assistant built as a demo showcase for **DevFest 2026 Surabaya** (GDG Surabaya), 12 December 2026.

J.A.N.C.U.K. helps conference attendees compare ride-hailing fares to the venue, capture and recall session notes from photographed slides, and submit event feedback — all through a single conversational interface, with no WebView involved anywhere in the stack.

<p align="center">
  <img src="docs/screenshots/home.png" width="31%" alt="Home screen" />
  <img src="docs/screenshots/a2ui-greeting.png" width="31%" alt="A2UI greeting card with quick actions" />
  <img src="docs/screenshots/session-note.png" width="31%" alt="Session note captured from a slide photo" />
</p>

## What it demonstrates

Two agentic capabilities of modern Android, side by side:

1. **In-app generative UI** — the user chats with the assistant inside the app; the agent calls local functions and the model's response is rendered as native Jetpack Compose UI via a small **A2UI Atomic Design** component catalog (not a chat bubble of raw text).
2. **Bidirectional cross-app integration** — the **Google Gemini app** can discover and invoke the same local functions (save/read session notes, submit feedback, etc.) via **Jetpack AppFunctions** IPC, and J.A.N.C.U.K. can hand a conversation off *to* the Gemini app via an intent.

## Features

- **Ride fare comparison** — deterministic mock estimates across Gojek, Grab, Maxim and Bluebird to the event venue, with an `ActionTrigger` that deep-links into the real provider app.
- **Session note capture** — attach a photo of a slide plus a short caption; the agent summarizes it into key points and saves it locally (Room).
- **Event feedback** — either a fixed form (`submitEventFeedback`) or a fully dynamic flow that reads an arbitrary Google Form's structure from a QR-coded URL and fills it in from a free-text description of the user's experience.
- **Generative UI catalog (`JancukA2UICatalog`)** — 9 atomic/molecular Compose primitives (`SurfaceContainer`, `RowGroup`, `ColumnGroup`, `StyledText`, `BrandIconBadge`, `SemanticPill`, `ActionTrigger`, `ThinDivider`, `MetricRow`) that the model composes freely via a constrained JSON schema.
- **Hybrid on-device/cloud agent routing** — tries Gemini Nano on-device first (ML Kit GenAI Agent SDK, AICore), and falls back to Gemini in the cloud (Firebase AI Logic) when on-device inference isn't available.
- **OS-level AppFunctions** — the same four capabilities are exposed to the Android system (API 36+) so the Google Gemini app can call into J.A.N.C.U.K. directly.

## Architecture

```
ChatViewModel
      │
      ▼
HybridAgentRepositoryImpl ──tries first──▶ OnDeviceAgentDataSource (ML Kit GenAI Agent, AICore/Gemini Nano)
      │                                          uses: JancukOnDeviceTools (@AppFunctionDeclaration)
      │
      └──falls back to───────────────────▶ AgentRepositoryImpl (Firebase AI Logic, Gemini cloud)
                                                 uses: GeminiFunctionDeclarations + manual tool-call loop

Both paths return the same AgentReply, parsed by parseAgentReplyText() into either:
  • AgentReply.Structured(A2UiComponent)  → rendered by JancukA2UICatalog
  • AgentReply.PlainText                  → shown as a normal chat bubble
```

Separately, `appfunctions/BaseJancukAppFunctionService` exposes the four capabilities to the OS as an `AppFunctionService`, so the Google Gemini app can discover and call them independently of the in-app chat.

## Tech stack

- **UI:** Jetpack Compose, Material 3, single-activity architecture
- **AI (cloud):** Firebase AI Logic (Gemini), with Firebase App Check
- **AI (on-device):** ML Kit GenAI Agent SDK (AICore / Gemini Nano, developer preview)
- **Cross-app tools:** Jetpack AppFunctions (`androidx.appfunctions`)
- **Persistence:** Room
- **DI:** Koin
- **Camera / QR:** CameraX, ML Kit Barcode Scanning
- **Serialization:** kotlinx.serialization
- **Images:** Coil

## Project structure

```
app/src/main/java/dev/veroanggra/jancukapp/
├── a2ui/              # A2UiComponent sealed model + JSON (de)serialization
├── appfunctions/       # OS-level AppFunctionService (Gemini app ⇄ this app)
├── data/
│   ├── local/          # Room database
│   ├── network/        # Firebase AI Logic data source, system prompt, function declarations
│   ├── ondevice/        # ML Kit GenAI Agent data source + on-device tool surface
│   └── repository/      # Hybrid routing, reply parsing
├── di/                 # Koin modules
├── domain/             # Use cases and plain Kotlin models
└── ui/
    ├── catalog/         # The 9 A2UI atomic/molecular Compose primitives
    ├── home/            # Landing screen
    ├── workspace/        # Chat surface, A2UI renderer, QR scanner
    └── theme/            # Brand colors, gradients, typography
```

## Setup

1. Clone the repo and open it in Android Studio.
2. Add your own `app/google-services.json` (Firebase project with AI Logic and App Check enabled) — this file is gitignored and never committed.
3. On first debug run, grab the App Check debug token Logcat prints (search for `DebugAppCheckProvider`) and register it in the Firebase console under *App Check → this app → Manage debug tokens*.
4. Run on an emulator or device. On-device inference (AICore/Gemini Nano) only works on supported physical hardware; an emulator will always fall back to the cloud path, which is expected.

## Demo Mode

Neither AICore nor a conference Wi-Fi network is something a presenter controls mid-talk. **Demo Mode** (`demo/`) is a safety switch for exactly that: long-press the home screen's menu icon (top right) to toggle it — undiscoverable to an audience, with a one-line `Demo Mode: ON/OFF` toast as the only feedback.

While on, every chat message is checked against `DemoScript`'s small set of rehearsed triggers (greeting, "catat/rangkum" a slide, asking what a term means, adding that explanation to notes, listing all notes, and a one-sentence bulk feedback across several sessions) before either real agent path is touched. A match returns an instant, zero-network `AgentReply`; anything else falls through to the real on-device/cloud agent, same as with Demo Mode off. Session notes still read/write the real local database, so that part of the story — including a note that looks "handed off" from the Gemini app ahead of time — stays genuinely consistent.

## Known limitations

- `GoogleFormRemoteDataSource` ships with a placeholder form ID (`REPLACE_WITH_REAL_FORM_ID`) — swap in your own event's Google Form details before relying on `submitEventFeedback` end-to-end.
- Ride fares are a deterministic mock calculation, not a real pricing API call — by design, to keep live demos stable.
- AICore/Gemini Nano is unavailable on any emulator and on unsupported physical devices; the app is designed to fall back gracefully to the cloud path in that case.
