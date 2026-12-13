<h1 align="center">🍀 행운복권 🍀</h1>

<p align="center">
  로또 6/45 · 연금복권 720+ 당첨 확인 앱<br/>
  <b>Kotlin Multiplatform + Compose Multiplatform</b>으로 Android와 iOS를 한 코드베이스에서 만듭니다.
</p>

<p align="center">
  <a href="https://apps.apple.com/kr/app/id6845330987"><img alt="App Store" src="https://img.shields.io/badge/App%20Store-다운로드-0D96F6?logo=appstore&logoColor=white"/></a>
  <a href="https://play.google.com/store/apps/details?id=com.junjange.lotto3"><img alt="Google Play" src="https://img.shields.io/badge/Google%20Play-다운로드-34A853?logo=googleplay&logoColor=white"/></a>
</p>

["행운복권"](https://github.com/junjange/lucky-lottery-android)은 개발자의 꿈을 갖고 처음으로 개발부터 배포까지 진행한 프로젝트입니다.
"행운복권v2"는 이를 Jetpack Compose로 마이그레이션하고 클린 아키텍처를 적용해 리팩터링했고,
지금은 한 걸음 더 나아가 **Kotlin Multiplatform으로 전환해 Android와 iOS를 같은 코드로 서비스**합니다.

전환 과정에서 앱의 성격도 다시 잡았습니다. 자체 서버와 로그인을 걷어내고
**로그인 없이 동작하는 로컬 우선(local-first) 앱**이 되었습니다. 당첨번호는 동행복권
공식 사이트에서 직접 받아오고, 내가 저장한 번호는 기기 안에만 남습니다.

## 주요 기능

- 로또 6/45 및 연금복권 720+의 회차별 당첨번호 조회
- 산 번호를 담아 두면 추첨 뒤 회차별 등수를 자동으로 확인
- 번호 직접 고르기, 자동으로 뽑기, 복권 용지 사진에서 번호 읽기(OCR)
- 복권 QR 코드로 동행복권 당첨 확인 페이지 열기
- 추첨일 당첨번호 발표 알림
- 화면 테마(시스템 설정 / 라이트 모드 / 다크 모드)

<br/>

# Architecture

## MVI + Clean Architecture

```
presentation (feature) → domain → data
         ↓                          ↓
    ViewModel              Repository Implementation
         ↓                          ↓
      UseCase              Local/Remote DataSource
```

주요 화면은 `Contract`에 State / Event / Effect를 한곳에 선언하고, 단방향 데이터 흐름으로 상태를 다룹니다.
당첨 규칙과 번호 규칙(등수 계산, 추첨 일정, 자동 뽑기)은 `core:domain`에 모아 두 플랫폼이 같은 규칙을 씁니다.
ViewModel은 플랫폼 타입(Activity, UIViewController 등)에 의존하지 않아 그대로 두 플랫폼에서 재사용됩니다.

## 공용 코드 / 플랫폼 코드

화면, 상태, 비즈니스 로직은 `commonMain`에 있고, 플랫폼 코드는 OS API를 감싸는 얇은 어댑터만 남깁니다.

**바깥 틀만 OS를 따릅니다.** Android는 Material 3 `NavigationBar`, iOS는 SwiftUI `TabView`(Liquid Glass)와
시스템 내비게이션 바가 틀을 그리고, 그 안의 화면은 같은 Compose 코드입니다.

```
Android                              iOS
─────────────────────────────        ─────────────────────────────
MainActivity                         SwiftUI ContentView (TabView)
   └─ LotteryNavHost (공용)             └─ ComposeUIViewController (IosShell.kt)
        └─ HomeScreen ─┐                     └─ HomeScreen ─┐
                       │                                    │
                       └──── commonMain Compose 화면 공유 ───┘
```

OS별 구현이 필요한 기능은 `expect` / `actual`로, iOS 네이티브 SDK가 필요한 경우에는 Swift가 구현해 등록하는 브리지로 연결합니다.

| 기능 | Android | iOS |
|---|---|---|
| QR 스캔 | ZXing | AVFoundation (`QrScannerBridge.swift`) |
| OCR | Tesseract4Android | Apple Vision |
| 이미지 선택 / 자르기 | Android Image Cropper | PHPicker (`PhotoPickerBridge.swift`) |
| 광고 | Google Mobile Ads | Google Mobile Ads (`AdBridge.swift`) |
| 로컬 알림 | WorkManager | UNUserNotificationCenter |
| 설정 저장 | SharedPreferences | NSUserDefaults |

## 모듈 구조

```
lucky-lottery-android-v2
├── composeApp        Android 애플리케이션 + iOS 프레임워크(LuckyLotteryShared)
├── iosApp            Xcode 프로젝트 (SwiftUI 셸 + 네이티브 브리지)
├── core              domain / data / remote / local / ocr / ui
├── feature           home / mynumber / notification / setting
└── build-logic       Gradle Convention Plugins
```

| 모듈 | 설명 |
|---|---|
| `core:domain` | 모델, Repository 인터페이스, UseCase, 당첨 / 번호 규칙 |
| `core:data` | Repository 구현체, DTO / Entity 매퍼 |
| `core:remote` | Ktor + Ktorfit 기반 동행복권 API 클라이언트 |
| `core:local` | Room(KMP), multiplatform-settings, 알림 예약 |
| `core:ocr` | OCR 추상화 (Tesseract / Vision) |
| `core:ui` | 디자인 시스템, 공통 컴포넌트, BaseViewModel |
| `feature:*` | 화면별 Screen / ViewModel / Contract / DI |

<br/>

# Tech Stacks

- **Kotlin Multiplatform**, **Compose Multiplatform**, **Material 3**, **SwiftUI**
- **Coroutines / Flow**
- **Koin** (KSP) - 멀티플랫폼 DI
- **Ktor**, **Ktorfit**, **Kotlinx Serialization** - 네트워크
- **Room (KMP)**, **Multiplatform Settings** - 로컬 저장소
- **Coil** - 이미지 로딩
- **Gradle Version Catalog** + **Convention Plugins**, **spotless(ktlint)**, **detekt**

라이브러리 버전은 [`gradle/libs.versions.toml`](gradle/libs.versions.toml)을 기준으로 합니다.

<br/>

# Build

- **Android** — Android Studio에서 열고 `:composeApp` 실행 (`./gradlew :composeApp:assembleDebug`).
  `local.properties`에 AdMob 키(`AD_MOB_APP_ID`, `BANNER_AD_UNIT_ID`, `FULL_SCREEN_AD_UNIT_ID`)가 필요합니다.
- **iOS** — `iosApp/iosApp.xcodeproj`를 Xcode에서 열고 실행하면
  `LuckyLotteryShared.framework`가 자동으로 빌드 · embed됩니다. 광고 ID는 `Configuration/*.xcconfig`에 있습니다.
- **버전** — 두 플랫폼이 같은 버전과 빌드 번호를 씁니다. `gradle/libs.versions.toml`의 `version-name` / `version-code`를
  바꾼 뒤 `./gradlew :composeApp:syncIosVersion`으로 iOS 설정(`Version.xcconfig`)을 맞춥니다.
