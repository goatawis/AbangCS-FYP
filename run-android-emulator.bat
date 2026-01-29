@echo off
setlocal enabledelayedexpansion

echo ===================================================
echo Android Emulator Runner
echo ===================================================
echo.
echo This script will compile, build, and run the application on the Android emulator.
echo.

:: Check if Java is installed
echo Checking for Java installation...
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Java is not found in PATH.
    echo Please run fix-java-env.bat first to set up Java environment variables.
    goto :end
)

:: Verify Java version
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set "JAVA_VERSION=%%v"
    set "JAVA_VERSION=!JAVA_VERSION:"=!"
    for /f "tokens=1 delims=." %%n in ("!JAVA_VERSION!") do (
        set "JAVA_MAJOR_VERSION=%%n"
        if !JAVA_MAJOR_VERSION! LSS 11 (
            echo WARNING: Java version !JAVA_VERSION! detected.
            echo This project requires Java 11 or higher.
            echo Please install a newer version of Java.
            goto :end
        )
    )
)

echo Java version check passed.
echo.

:: Check if Android SDK is available
echo Checking for Android SDK...
if not defined ANDROID_HOME (
    echo ANDROID_HOME environment variable is not set.
    echo Please install Android Studio and set ANDROID_HOME to your Android SDK location.
    goto :end
)

if not exist "%ANDROID_HOME%\platform-tools\adb.exe" (
    echo Android SDK platform-tools not found.
    echo Please install Android SDK platform-tools using Android Studio.
    goto :end
)

echo Android SDK found at: %ANDROID_HOME%
echo.

:: Check if emulator is available
echo Checking for Android Emulator...
if not exist "%ANDROID_HOME%\emulator\emulator.exe" (
    echo Android Emulator not found.
    echo Please install Android Emulator using Android Studio.
    goto :end
)

echo Android Emulator found.
echo.

:: Check for running emulators
echo Checking for running emulators...
"%ANDROID_HOME%\platform-tools\adb.exe" devices | findstr "emulator" >nul
if %ERRORLEVEL% EQU 0 (
    echo Emulator is already running.
) else (
    echo No emulator running. Starting emulator...
    
    :: List available emulators
    echo Available emulators:
    "%ANDROID_HOME%\emulator\emulator.exe" -list-avds
    
    :: Ask user which emulator to start
    set /p AVD_NAME="Enter the name of the emulator to start (from the list above): "
    
    :: Start the emulator in the background
    start "" "%ANDROID_HOME%\emulator\emulator.exe" -avd !AVD_NAME!
    
    echo Waiting for emulator to boot...
    
    :: Wait for device to be online
    :wait_for_device
    "%ANDROID_HOME%\platform-tools\adb.exe" wait-for-device
    
    :: Wait for boot to complete
    :wait_for_boot
    "%ANDROID_HOME%\platform-tools\adb.exe" shell getprop sys.boot_completed | findstr "1" >nul
    if %ERRORLEVEL% NEQ 0 (
        timeout /t 2 >nul
        goto :wait_for_boot
    )
    
    echo Emulator is now running.
)

echo.
echo Building and installing the application...
echo.

:: Build and install the application
call .\gradlew :composeApp:installDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Failed to build or install the application. Please check the error messages above.
) else (
    echo.
    echo Application built and installed successfully!
    
    :: Launch the application
    echo Launching the application...
    "%ANDROID_HOME%\platform-tools\adb.exe" shell am start -n org.example.mykmpapp/.MainActivity
    
    echo.
    echo Application launched on the emulator.
)

:end
endlocal