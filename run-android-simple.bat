@echo off
setlocal enabledelayedexpansion

echo ===================================================
echo Android Build and Run (Simple Version)
echo ===================================================
echo.
echo This script will compile and build the application for Android.
echo.

:: Check if Java is installed
echo Checking for Java installation...
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Java is not found in PATH.
    echo Please run fix-java-env.bat first to set up Java environment variables.
    goto :end
)

echo Java found. Building the application...
echo.

:: Build the application
call .\gradlew :composeApp:build

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Failed to build the application. Please check the error messages above.
) else (
    echo.
    echo Application built successfully!
    echo.
    echo To run on an emulator or device:
    echo 1. Make sure you have Android Studio installed
    echo 2. Start an emulator from Android Studio or connect a device
    echo 3. Run the following command to install and run the app:
    echo    .\gradlew :composeApp:installDebug
    echo.
    echo If you want to use the full emulator script:
    echo    .\run-android-emulator.bat
)

:end
endlocal