# 릴리스 R8 규칙 (템플릿 docs/SECURITY.md 1장: 릴리스는 축소/난독화, 스택에는 줄 번호만 남긴다).
# 라이브러리 대부분(kotlinx.serialization, Ktor, Room, WorkManager, AdMob, Compose)은 자기 규칙을 함께 배포한다.
# 여기에는 이 앱이 이름이나 리플렉션에 기대는 곳만 적는다.

# 크래시 기록에서 줄 번호를 읽을 수 있게 한다. 파일 이름은 숨긴다.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# 저장된 값과 비교하는 enum 이름(등수 Rank, 복권 종류 LottoType)은 바뀌면 안 된다.
# DB와 설정, 내비게이션 인자에 이름 문자열로 남는다.
-keepclassmembers enum junjange.** { *; }

# WorkManager는 예약한 작업의 클래스 이름을 기기 DB에 저장한다. 이름이 바뀌면 3.3.0 이전에 예약된
# 알림 작업을 새 버전이 찾지 못한다.
-keepnames class * extends androidx.work.ListenableWorker

# Tesseract(OCR)는 JNI 쪽에서 Java 필드와 메서드를 이름으로 찾는다.
-keep class com.googlecode.tesseract.android.** { *; }
