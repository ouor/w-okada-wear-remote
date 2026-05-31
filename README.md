<p align="center">
  <img src="docs/logo.png" alt="w-okada Wear Remote" width="460" />
</p>

<p align="center">
  <b>English</b> | <a href="README.ko.md">한국어</a>
</p>

<p align="center">
  <img src="docs/framed.png" alt="App running on a Galaxy Watch" width="300" />
</p>

<p align="center">
  Change your voice from your wrist — a Wear OS remote for the
  <a href="https://github.com/w-okada/voice-changer">w-okada Voice Changer</a>.
</p>

> Unofficial community tool. Not affiliated with the w-okada Voice Changer project.

## When you'd want this

You're using a real-time voice changer on your PC, but your hands (or eyes) aren't on the keyboard:

- **VRChat with a headset on** — you can't see the screen or reach the mouse, but you still want to switch characters or drop back to your real voice. Flick your wrist instead.
- **Live-streaming / recording** — change your voice between scenes, or mute the effect for a quick aside, without alt-tabbing out of your game or capture.
- **Mic set up across the room** — the PC running w-okada is out of arm's reach, but your watch isn't.

## What it does

- **Change your voice** — spin the bezel through your model list and tap to apply. The model's avatar and name show right on the watch.
- **Turn conversion on/off instantly** — triple-tap to switch between your converted voice and your real voice.
- **Set your pitch once** — it stays put even when you switch models.
- **See your status at a glance** — connection light, conversion light, the current model, and whether it's applied.
- **Stays in sync** — if you change something on the PC, the watch follows.
- **Screen stays awake** while charging or while you're actively using it.
- **Korean & English** — follows your watch's language.

| Gesture | What it does |
| --- | --- |
| Rotate the bezel | Browse your models (a tick of haptic per step) |
| Tap | Apply the selected model |
| Triple-tap | Turn the voice changer on / off |
| Long-press (5 s) | Open Settings |

## What you need

- A **Wear OS** watch (built and tested on a **Galaxy Watch6**, Wear OS 6).
- A PC running the **w-okada Voice Changer**, on the **same Wi-Fi** as the watch.
- w-okada's server reachable on your local network — i.e. bound to `0.0.0.0` (its usual setup), default port `18888`.

## Setting it up

1. **Start w-okada** on your PC and note the PC's **LAN IP** (and port, default `18888`).
2. **Install the app** on your watch (connected via wireless debugging) — either:
   - download the APK from the [latest release](https://github.com/ouor/w-okada-wear-remote/releases/latest) and run `adb install w-okada-remote-<version>-armeabi-v7a.apk`, **or**
   - build from source: `./gradlew installDebug` (or open the project in Android Studio and run it on the watch).
3. On the watch, **long-press for 5 seconds → Settings**, enter the PC's **IP and port**, tap **Test connection**, then **Save**.
4. That's it — **spin the bezel** to browse, **tap** to apply.

<p align="center">
  <img src="docs/settings.png" alt="Settings screen — server IP and port" width="240" />
</p>

## Good to know

- It works over your **local network only** — no account, no cloud. The watch talks straight to w-okada.
- Communication is plain **HTTP on your LAN** (w-okada itself has no login), so keep it to a network you trust.
- A dim **"always-on" face isn't available** for apps on this watch, so the screen is instead **kept on while charging or during an active session**.

## Under the hood

- **Kotlin**, **OkHttp**, classic View-based UI (no Compose).
- Drives w-okada through its built-in **REST API** — `GET /info`, `POST /update_settings` (`modelSlotIndex` / `passThrough` / `tran`), and model icons via `GET /model_dir/{slot}/{iconFile}`.
- Layered architecture: `input → RemoteController → VcGateway` for logic, `MainRenderer` for the UI, `KeepAwake` for power, a small `ServiceLocator` for wiring.
- Target: **Galaxy Watch6 (SM-R945N)**, Wear OS 6 / Android 16 (API 36), `minSdk 28`.

## License

[MIT](LICENSE) © 2026 ouor
