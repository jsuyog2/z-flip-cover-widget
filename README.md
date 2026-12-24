# Z Flip Cover Widget

A customizable full-screen cover widget app for **Samsung Galaxy Z Flip5, Z Flip6, Z Flip7 & newer**, built in Kotlin with Jetpack Compose, Material 3, an `AppWidgetProvider` fallback, and a privacy-preserving `AccessibilityService` overlay.

## Features

- **Onboarding Flow** — Welcome screen, device compatibility check, individual permission cards with explicit in-app disclosure dialogs before opening Android Settings, and starting theme selection.
- **6 Built-in Themes** — *Minimal*, *Bold Stack*, *Analog* (with battery dial ring), *Neon* (glowing digits & capsule), *Retro Flip* (flip-card digits & segmented battery cells), and *Frosted Card* (blurred rounded panel & chip). Every element remains customizable afterward.
- **Clock Studio** — Live preview with direct drag-to-position & center snap guides; 5 tabs (*Time*, *Date*, *Battery*, *Position*, *Animation*); custom **TTF / OTF font import**; size, opacity, color picker; opening animations (*None*, *Fade*, *Slide*, *Zoom*, *Typewriter*) with speed control.
- **Background Studio** — Uses Android Photo Picker (no broad storage permission required), Fit/Fill mode, zoom, rotate, pan X/Y, opacity, dimming, border width/color/opacity/blur/corner radius, and original frame effects (*Polaroid*, *Film Strip*, *Soft Glow*, *Shaped Cutout*, *Layered Photo*). Flattened locally to app-private storage for fast cover-screen rendering.
- **Shortcut Studio** — Primary and optional secondary floating corner buttons with built-in icons, installed app selector with search, size, opacity, corner placement, and drag threshold. Drag inward past the threshold (grows & vibrates) to launch; release early to spring back; tap only nudges as a hint to prevent pocket launches.
- **Gesture Studio** — Single tap on time/date opens Android Alarms & Clock (disabled if both are hidden). Configurable double-tap (default: *Lock Screen*) and triple-tap (default: *None*) actions: *Lock Screen*, *Open App*, *Camera*, *Alarm*, *Flashlight*, or *None*, with triple-tap disambiguation timing.
- **Interactive Cover Preview** — Full-size Flex Window simulator with camera cutouts to test taps, multi-taps, and inward-drag shortcut gestures directly inside the app.
- **Fallback AppWidget & Reboot Persistence** — Samsung `sub_screen` AppWidget metadata with `TextClock`, downscaled flattened background photo, battery readout via broadcast (no polling), alarm tap `PendingIntent`, and `BootReceiver`.

## Privacy & Permissions

- **Accessibility Service (`canRetrieveWindowContent="false"`)**: Used strictly to draw the styled cover overlay/floating shortcuts and execute `GLOBAL_ACTION_LOCK_SCREEN`. Does **not** read screen content or collect user data.
- **Display Over Other Apps**: Allows the styled clock & shortcut overlay to appear above the fallback widget.
- **Photo Picker**: Selected photos stay strictly on-device in app-private storage.
- **Battery**: Reads Android's `ACTION_BATTERY_CHANGED` broadcast dynamically with zero continuous polling.

## Build

```bash
gradle assembleRelease
```

The signed release APK is output to:
`app/build/outputs/apk/release/app-release.apk`