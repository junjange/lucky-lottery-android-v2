import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.ksp)
}

val localPropertiesFile = rootProject.file("local.properties")
val localProperties = Properties()
localProperties.load(FileInputStream(localPropertiesFile))

val adMobAppId = localProperties.getProperty("AD_MOB_APP_ID") ?: ""
val fullScreenAdUnitId = localProperties.getProperty("FULL_SCREEN_AD_UNIT_ID") ?: "\"\""

// iOS 앱 버전과 빌드 번호는 Android와 같은 libs.versions.toml 값을 쓴다.
// Xcode는 빌드 전에 xcconfig를 읽으므로, 값을 바꾸면 syncIosVersion으로 파일을 먼저 고쳐 커밋한다.
// Xcode 빌드(embedAndSign)와 check는 두 값이 어긋나면 멈춘다.
val iosVersionFile = rootProject.layout.projectDirectory.file("iosApp/iosApp/Configuration/Version.xcconfig")
val iosVersionText =
    listOf(
        "// ./gradlew syncIosVersion 이 gradle/libs.versions.toml에서 만든다. 직접 고치지 않는다.",
        "MARKETING_VERSION = ${libs.versions.version.name.get()}",
        "CURRENT_PROJECT_VERSION = ${libs.versions.version.code.get()}",
    ).joinToString(separator = "\n", postfix = "\n")

val syncIosVersion by tasks.registering {
    group = "versioning"
    description = "Writes the app version from libs.versions.toml into the iOS xcconfig."
    val file = iosVersionFile.asFile
    val text = iosVersionText
    outputs.file(file)
    doLast { file.writeText(text) }
}

val checkIosVersion by tasks.registering {
    group = "verification"
    description = "Fails when the iOS xcconfig version differs from libs.versions.toml."
    val file = iosVersionFile.asFile
    val text = iosVersionText
    doLast {
        if (!file.exists() || file.readText() != text) {
            throw GradleException("iOS version is out of sync with libs.versions.toml. Run ./gradlew syncIosVersion and commit it.")
        }
    }
}

tasks.matching { it.name == "check" || it.name == "embedAndSignAppleFrameworkForXcode" }.configureEach {
    dependsOn(checkIosVersion)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_1_8)
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "LuckyLotteryShared"
            isStatic = true
            // Export all transitive dependencies so iOS can link them
            transitiveExport = true
            export(projects.core.domain)
            export(projects.core.data)
            export(projects.core.remote)
            export(projects.core.ui)
            export(projects.feature.home)
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.materialIconsExtended)
            implementation(libs.coroutines.core)
            implementation(libs.kotlinx.serialization)
            implementation(libs.kotlinx.datetime)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            api(projects.core.domain)
            api(projects.core.data)
            api(projects.core.remote)
            api(projects.core.ui)
            api(libs.navigation.compose.multiplatform)
            implementation(projects.core.local)
            implementation(projects.core.ocr)
            api(projects.feature.home)
            implementation(projects.feature.mynumber)
            implementation(projects.feature.notification)
            implementation(projects.feature.randomnumber)
            implementation(projects.feature.randomnumbergeneration)
            implementation(projects.feature.setting)
        }
        androidMain.dependencies {
            // Android 12+ 시스템 스플래시를 하위 버전에도 같게 보인다(공식 가이드 권장).
            implementation(libs.core.splashscreen)
            implementation(libs.koin.android)
            implementation(libs.koin.androidx.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.lifecycle.viewmodel.compose.multiplatform)
            implementation(libs.activity.compose.versioned)
            implementation(libs.compose.navigation)
            implementation(libs.compose.lifecycle)
            implementation(libs.bundles.android)
            implementation(libs.bundles.workmanager)
            implementation(libs.koin.annotations)
            implementation(libs.google.admob.ads)
        }
        androidUnitTest.dependencies {
            implementation(libs.junit)
            implementation(libs.koin.test)
            implementation(libs.koin.test.junit4)
            implementation(libs.ktor.client.core)
            implementation(libs.tesseract.android)
        }
    }
}

android {
    namespace = "com.junjange.lotto3"
    compileSdk =
        libs.versions.compile.sdk
            .get()
            .toInt()

    defaultConfig {
        applicationId = "com.junjange.lotto3"
        minSdk =
            libs.versions.min.sdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.compile.sdk
                .get()
                .toInt()
        versionCode =
            libs.versions.version.code
                .get()
                .toInt()
        versionName =
            libs.versions.version.name
                .get()

        buildConfigField("String", "FULL_SCREEN_AD_UNIT_ID", fullScreenAdUnitId)

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // 릴리스 업로드 키(compose-multiplatform-template docs/RELEASE.md 1장과 같은 방식).
    // 키와 비밀번호는 레포 밖에 둔다. 이 레포에는 이름(release.signing.name)만 있고, 값 네 개는
    // ~/.gradle/gradle.properties의 <이름>.upload.storeFile(절대 경로)/storePassword/keyAlias/keyPassword에서 읽는다.
    // 넷 중 하나라도 없으면 서명하지 않은 채 빌드하고 경고를 남긴다(Play는 받지 않는다).
    val signingName = (findProperty("release.signing.name") as String?)?.takeIf { it.isNotBlank() }
    val upload =
        signingName?.let { name ->
            listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
                .associateWith { findProperty("$name.upload.$it") as String? }
        }
    val missing = upload?.filterValues { it == null }?.keys.orEmpty()
    if (missing.isNotEmpty()) {
        logger.warn(
            "Release signing: missing ${missing.map { "$signingName.upload.$it" }}" +
                " in ~/.gradle/gradle.properties, the release build stays unsigned",
        )
    }
    val uploadSigning =
        if (upload != null && missing.isEmpty()) {
            signingConfigs.create("upload") {
                storeFile = file(upload.getValue("storeFile")!!)
                storePassword = upload["storePassword"]
                keyAlias = upload["keyAlias"]
                keyPassword = upload["keyPassword"]
            }
        } else {
            null
        }

    buildTypes {
        debug {
            resValue("string", "AD_MOB_APP_ID", "ca-app-pub-3940256099942544~3347511713")
        }
        release {
            signingConfig = uploadSigning
            resValue("string", "AD_MOB_APP_ID", adMobAppId)
            // R8 축소/난독화(템플릿 docs/SECURITY.md 1장). 규칙은 proguard-rules.pro.
            // mapping.txt는 출시마다 Play Console(앱 번들 탐색기)에 올려 크래시 기록을 읽는다.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildFeatures {
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Koin KSP Compiler for compile-time verification
    add("kspAndroid", libs.koin.compiler)

    debugImplementation(libs.compose.ui.test)
    debugImplementation(libs.compose.ui.tooling.debug)
    androidTestImplementation(libs.junit.ext)
    androidTestImplementation(libs.junit.espresso)
    androidTestImplementation(platform(libs.compose.bom))
}
