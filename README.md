# Chowdhury Mills (Android)

Android client for the [Chowdhury Mills](https://github.com/ovi-salman/chowdhury-mills) mustard-oil ledger.

The phone talks to the same Next.js API the web app uses (`/api/login`, `/api/me`, posting, directory, ledger, balances, and the rest). Default **Server address** is the public mill `https://chowdhurymills.apps.grok.bot`. Override on the sign-in screen for a private LAN host (emulator example: `http://10.0.2.2:3210`).

## Stack

- Kotlin
- Jetpack Compose + Material 3
- OkHttp + kotlinx.serialization
- DataStore for base URL and `mill_session` cookie

## Build

```bash
./gradlew :app:assembleDebug
```

Install the debug APK from `app/build/outputs/apk/debug/`.

### Release (sideload)

1. Create a local JKS (once) and a gitignored `keystore.properties` from `keystore.properties.example`, **or** set `RELEASE_STORE_FILE` / `RELEASE_STORE_PASSWORD` / `RELEASE_KEY_ALIAS` / `RELEASE_KEY_PASSWORD`.
2. Run:

```bash
./gradlew :app:assembleRelease
```

Signed APK: `app/build/outputs/apk/release/app-release.apk`.

Do not commit `*.jks`, `*.keystore`, or `keystore.properties`. The project release keystore is for phone sideload only — not Play Store App Signing.

For local development, open the web ledger first (see the web repo README), then override **Server address** to that host. Shop / settings screens remain web-only.
