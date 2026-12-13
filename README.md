# Mason Mallane Tennis (Android)

A native Android tennis game built with **Kotlin** and **Jetpack Compose**, pre-configured for **compileSdk 34** (compatible with on-device Android IDEs) and **GitHub Actions** cloud APK builds.

## Option A: Build in the Cloud via GitHub Actions (No PC Required)
1. Extract `MasonMallaneTennis-MobileBuild.zip` and upload its contents (including `.github/workflows/build.yml`) to a GitHub repository.
2. Open the **Actions** tab on GitHub in your phone's browser and run **Build Android APK** (or push any commit).
3. Download the `MasonMallaneTennis-debug-apk` artifact zip, extract `app-debug.apk`, and tap it to install on your phone.

## Option B: Build On-Device with Android Code Studio / AndroidIDE
1. Extract `MasonMallaneTennis-MobileBuild.zip` to internal storage.
2. Open the `MasonMallaneTennis` folder in **Android Code Studio** or **AndroidIDE** (with JDK 17 + SDK 34 installed).
3. Run the Gradle build and install the generated APK.
