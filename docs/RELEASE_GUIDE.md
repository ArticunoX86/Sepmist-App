# SepMist Industrial — Release APK Generation Guide

This guide details the procedure for generating production-ready unsigned and signed release APKs and Android App Bundles (AAB) for SepMist.

---

## 1. Quick Build: Unsigned / Default Release APK

To compile an optimized release APK using the default Gradle release configuration:

```powershell
# Set JAVA_HOME to Android Studio's bundled JBR
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"

# Build release APK
.\gradlew.bat assembleRelease
```

The output will be generated at:
`app/build/outputs/apk/release/app-release-unsigned.apk`

---

## 2. Generating a Production Keystore

For enterprise release distribution, sign the APK with an organizational keystore:

```powershell
keytool -genkeypair -v `
  -keystore sepmist-release-key.jks `
  -keyalg RSA `
  -keysize 2048 `
  -validity 10000 `
  -alias sepmist-key
```

Place `sepmist-release-key.jks` in a secure location (never commit keystores to public version control).

---

## 3. Configuring Signing in `build.gradle.kts`

In `app/build.gradle.kts`, configure the release signing configuration:

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE_PATH") ?: "../sepmist-release-key.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "your_store_password"
            keyAlias = System.getenv("KEY_ALIAS") ?: "sepmist-key"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "your_key_password"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

---

## 4. ProGuard / R8 Rules

SepMist uses Room, SQLite, Kotlinx Coroutines, and DataStore. The `proguard-rules.pro` file preserves Room DAOs, entity reflection, and DataStore serialization:

```pro
# Room SQLite preservation
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Data models
-keepclassmembers class com.sepmist.app.data.local.entity.** { *; }
-keepclassmembers class com.sepmist.app.domain.model.** { *; }
```

---

## 5. Verification Checklist Before Distribution

- [ ] All unit tests pass (`.\gradlew.bat testDebugUnitTest`).
- [ ] Database initial seeder is verified on fresh install.
- [ ] PDF generation verified on device with print preview.
- [ ] Backup export and import tested with images.
- [ ] Admin PIN set and verified.
