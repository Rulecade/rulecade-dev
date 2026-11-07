# Rulecade

[English](README.md) | **한국어**

정차·충전 중에 짧은 아케이드 게임으로 교통법규를 익히는 Pleos Connect 앱입니다.

## 실행

```bash
scripts/emu.sh start && scripts/emu.sh wait
./gradlew installDebug
adb shell am start -n io.github.rulecade/.MainActivity
```

Virtual Console: `scripts/emu.sh console` → http://127.0.0.1:8282

## 테스트 환경

- Pleos Connect Emulator v2.1.0 (Android 14, API 34), Cold boot AVD
- Pleos Connect 시스템 이미지가 설치된 Android SDK ([설정 가이드](https://document.pleos.ai/docs/connect/guide/getting-started/application-development/setup-connect-sdk-emulator))
- JDK 17 이상, Gradle wrapper 포함
- Pleos Vehicle SDK 2.3.2 (빌드할 때 Pleos Maven 저장소에서 받음)

## APK

릴리스 빌드는 [`apk/`](apk/)에 있습니다.

## 구성

| 경로 | 내용 |
| --- | --- |
| `app/` | Android 앱 (Kotlin, Jetpack Compose) |
| `scripts/` | 에뮬레이터 제어(`emu.sh`)와 브랜치 정리(`sync.sh`) |
| `apk/` | 심사용 릴리스 APK |

기여 방법: [CONTRIBUTING.md](CONTRIBUTING.md)

---

All rights reserved. Pleos SDK와 에뮬레이터 이미지는 42dot SDK 라이선스에 따라 사용하며 이 저장소에서 재배포하지 않습니다.
