# Android Development Guide

This document provides instructions on how to compile, build, and run the application on Android devices and emulators.

## Prerequisites

- **Java Development Kit (JDK)** - Version 11 or higher
- **Android Studio** - For Android SDK, emulator, and development tools
- **Android SDK** - Installed through Android Studio
- **Android Emulator** or a physical Android device

## Setting Up Your Environment

### 1. Install Java

If you haven't already installed Java:

1. Run the `fix-java-env.bat` script to set up Java environment variables:
   ```
   .\fix-java-env.bat
   ```

2. Verify your Java installation:
   ```
   .\test-java.bat
   ```

### 2. Install Android Studio

1. Download and install [Android Studio](https://developer.android.com/studio)
2. During installation, make sure to select:
   - Android SDK
   - Android SDK Platform
   - Android Virtual Device (emulator)

### 3. Set Up Android Environment Variables

1. Set the `ANDROID_HOME` environment variable to point to your Android SDK location
   - Typically: `C:\Users\<username>\AppData\Local\Android\Sdk`
   - You can find the exact path in Android Studio under Settings > Appearance & Behavior > System Settings > Android SDK

2. Add Android tools to your PATH:
   ```
   %ANDROID_HOME%\platform-tools
   %ANDROID_HOME%\emulator
   ```

### 4. Create an Android Virtual Device (Emulator)

1. Open Android Studio
2. Click on "More Actions" > "Virtual Device Manager"
3. Click "Create Device"
4. Select a device definition (e.g., Pixel 6)
5. Select a system image (e.g., Android 13)
6. Name your AVD and click "Finish"

## Compiling and Building the Application

### Option 1: Using the Simple Build Script

For a quick build without running the emulator:

```
.\run-android-simple.bat
```

This script will:
1. Check if Java is installed
2. Build the Android application
3. Provide instructions for running on an emulator or device

### Option 2: Using the Full Emulator Script

To build and run the application on an emulator:

```
.\run-android-emulator.bat
```

This script will:
1. Check if Java is installed
2. Verify Android SDK and emulator are available
3. Start an emulator if none is running
4. Build and install the application
5. Launch the application on the emulator

### Option 3: Manual Build and Run

If you prefer to run commands manually:

1. Build the application:
   ```
   .\gradlew :composeApp:build
   ```

2. Install on a connected device or emulator:
   ```
   .\gradlew :composeApp:installDebug
   ```

3. The application should automatically launch on the device/emulator

## Troubleshooting

### Java Issues

If you encounter Java-related errors:
1. Run `fix-java-env.bat` to fix Java environment variables
2. Run `test-java.bat` to verify your Java installation
3. Make sure you have JDK 11 or higher installed

### Android SDK Issues

If the script can't find the Android SDK:
1. Make sure `ANDROID_HOME` is set correctly
2. Verify that Android SDK is installed through Android Studio
3. Check that platform-tools and emulator directories exist in your Android SDK location

### Emulator Issues

If the emulator doesn't start or the application doesn't install:
1. Try starting the emulator manually through Android Studio
2. Make sure your emulator is using a compatible Android version
3. Check that the emulator has enough memory and storage allocated

### Build Failures

If the build fails:
1. Check the error messages for specific issues
2. Try running with more detailed logging:
   ```
   .\gradlew :composeApp:build --info
   ```
3. Make sure all dependencies are available and correctly configured

## Additional Resources

- [Android Developer Documentation](https://developer.android.com/docs)
- [Kotlin Multiplatform Documentation](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Multiplatform Documentation](https://www.jetbrains.com/lp/compose-multiplatform/)