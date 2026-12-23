# Counter Flame Visuals 0.3.0 — System Foundation

Foundation-only Android app. Crosshair, HUD, game integration, and performance features are intentionally not included yet.

- Minimum Android: 8.0 (API 26)
- Target Android: 16 (API 36)
- Java/Kotlin bytecode target: 17
- No background service and no game-memory access
- Displays Android/API version and overlay permission status

## Build
GitHub Actions workflow: **Counter Flame APK**.
The workflow builds `app-debug.apk` from this directory and uploads it as an artifact.

## Installing updates
- The Android package ID stays `cf.visuals`.
- Each release must increase `versionCode`; this build is version `0.3.0` / code `3`.
- Android's installer offers **Update** when the installed app and new APK use the same signing certificate. The workflow caches the debug signing key so later builds can reuse it. GitHub may eventually evict caches; for long-term release stability, move to a dedicated private release keystore stored in GitHub Actions secrets.
- If the currently installed APK was signed with a different temporary key, it may need to be uninstalled once before updates work with this stable key.
