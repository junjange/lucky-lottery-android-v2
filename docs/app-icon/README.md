# 앱 아이콘

흰 바탕에 두 톤(진한 초록 `#23904A`, 밝은 초록 `#3DBE6A`) 네잎클로버. 마주 보는 잎끼리 같은 톤이고 선이 없다.
모든 크기는 `icon.svg`와 같은 도형(하트 잎 네 장, 잎 사이 틈 14)에서 만든다.

| 결과물 | 위치 | 만드는 법 |
|---|---|---|
| iOS 아이콘 1024 (알파 없음) | `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/AppIcon.png` | `python3 make.py icon` → 1024로 렌더 |
| iOS 런치 로고 1179x2556 @3x | `iosApp/iosApp/Assets.xcassets/LaunchLogo.imageset/` | `python3 make.py launch` (로고 상자 360px, 가운데) |
| 스플래시 로고 512 (투명) | `feature/splash/src/commonMain/composeResources/drawable/app_logo.png` | `python3 make.py logo` |
| Android 적응형 아이콘 | `composeApp/src/androidMain/res/drawable/ic_launcher_{foreground,background,monochrome}.xml` | `python3 vec.py` (안전 영역 지름 66dp 안) |
| Android 7.x 이하 아이콘 | `composeApp/src/androidMain/res/mipmap-*/ic_launcher{,_round}.png` | `python3 make.py legacy`, `legacyround` |
| 알림 작은 아이콘 (흰 실루엣) | `composeApp/src/androidMain/res/drawable/ic_notification.xml` | `python3 vec.py` |
| 알림 큰 아이콘, Play 512 | `composeApp/src/androidMain/res/drawable/app_icon.png` | `python3 make.py icon` → 512로 렌더 |

PNG는 SVG를 헤드리스 Chrome으로 그 크기 그대로 렌더한다. App Store 아이콘은 알파 채널이 없어야 해서
`sips -s format jpeg` → `sips -s format png`로 알파를 뺀다(`sips -g hasAlpha`로 확인).
