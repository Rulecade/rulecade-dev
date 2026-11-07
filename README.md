# Rulecade

**English** | [한국어](README-KOR.md)

Learn traffic rules through quick arcade games while the car is parked or charging — built for Pleos Connect.

## Run

```bash
scripts/emu.sh start && scripts/emu.sh wait
./gradlew installDebug
adb shell am start -n io.github.rulecade/.MainActivity
```

Virtual Console: `scripts/emu.sh console` → http://127.0.0.1:8282

## Test environment

- Pleos Connect Emulator v2.1.0 (Android 14, API 34), AVD with Cold boot
- Android SDK with the Pleos Connect system image ([setup guide](https://document.pleos.ai/docs/connect/guide/getting-started/application-development/setup-connect-sdk-emulator))
- JDK 17+, Gradle wrapper included
- Pleos Vehicle SDK 2.3.2 (resolved from the Pleos Maven repository at build time)

## APK

Release builds go in [`apk/`](apk/).

## Layout

| Path | What |
| --- | --- |
| `app/` | Android app (Kotlin, Jetpack Compose) |
| `scripts/` | Emulator control (`emu.sh`) and branch cleanup (`sync.sh`) |
| `apk/` | Release APKs for review |

Contributing: [CONTRIBUTING.md](CONTRIBUTING.md)

---

All rights reserved. The Pleos SDK and emulator image are used under the 42dot SDK License Agreement and are not redistributed here.
