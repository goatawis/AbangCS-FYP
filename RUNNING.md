# Running the Chat Application

This document provides instructions on how to run the Chat Application on different platforms.

## Prerequisites

- **Java Development Kit (JDK)** - Version 11 or higher
- **Gradle** (included as a wrapper in the project)

## Quick Start

Now that Java is installed and properly configured, you can run the application directly using Gradle:

1. Open a Command Prompt or PowerShell in the project directory
2. Run the application:

   ```
   .\gradlew :composeApp:wasmJsBrowserDevelopmentRun
   ```

This will compile and run the web (Wasm) version of the application.

## Manual Setup

If you prefer to set up the environment manually or if you're on a non-Windows platform, follow these steps:

### 1. Install Java Development Kit (JDK)
Download and install JDK 11 or higher from one of these sources:
- [Eclipse Temurin (formerly AdoptOpenJDK)](https://adoptium.net/)
- [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)
- [Amazon Corretto](https://aws.amazon.com/corretto/)

Installation tips:
- For Eclipse Temurin/AdoptOpenJDK: Select the "HotSpot VM" version
- For Oracle JDK:
  1. Visit the [Oracle JDK download page](https://www.oracle.com/java/technologies/downloads/)
  2. Select Java 21 (LTS) for your operating system
  3. Accept the license agreement before downloading
  4. Follow the installation instructions
- For Amazon Corretto: Use the MSI installer for easier installation
- For all distributions: Use the 64-bit version if your system supports it

### 2. Set JAVA_HOME Environment Variable

#### Windows:
1. Right-click on 'This PC' or 'My Computer' and select 'Properties'
2. Click on 'Advanced system settings'
3. Click on 'Environment Variables'
4. Under 'System variables', click 'New'
5. Set the variable name to 'JAVA_HOME'
6. Set the value to your Java installation path (e.g., `C:\Program Files\Java\jdk-11.0.12`)
7. Click 'OK'

#### macOS/Linux:
Add these lines to your `~/.bash_profile`, `~/.zshrc`, or equivalent:
```bash
export JAVA_HOME=/path/to/your/jdk
export PATH=$JAVA_HOME/bin:$PATH
```
Then reload your profile with `source ~/.bash_profile` or restart your terminal.

### 3. Add Java to PATH

#### Windows:
1. In the Environment Variables dialog, find the 'Path' variable under 'System variables'
2. Click 'Edit'
3. Click 'New' and add `%JAVA_HOME%\bin`
4. Click 'OK' on all dialogs

#### macOS/Linux:
This is handled by the export commands above.

### 4. Verify Java Installation

Open a new terminal or command prompt and run:
```
java -version
```

You should see output indicating the installed Java version.

### 5. Run the Application

#### Web (Wasm) Version:
```
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```
(On Windows, use `.\gradlew` instead)

#### Desktop (JVM) Version:
```
./gradlew :composeApp:run
```

#### Android Version:
```
./gradlew :composeApp:installDebug
```
(Requires Android SDK and a connected device or emulator)

## Troubleshooting

### Verifying Your Java Installation

If you're experiencing issues, first verify your Java installation:

```
java -version
```

You should see output indicating the installed Java version. Make sure it's version 11 or higher.

To check if JAVA_HOME is set correctly:

```
echo %JAVA_HOME%
```

### "JAVA_HOME is not set and no 'java' command could be found in your PATH"

This error occurs when Java is not properly installed or configured. Try these solutions:

1. Make sure Java is installed correctly
2. Set the JAVA_HOME environment variable as described in the manual setup instructions above
3. Add Java to your PATH as described in the manual setup instructions above
4. Open a new command prompt or terminal window after making these changes

### Gradle Build Fails

If you encounter build failures:
1. Make sure you have the correct JDK version installed (version 11 or higher)
2. Verify that JAVA_HOME is set correctly and points to a valid Java installation
3. Try running with the `--info` or `--debug` flag for more details:
   ```
   ./gradlew --info :composeApp:wasmJsBrowserDevelopmentRun
   ```

### Browser Issues with Wasm Version

If the web application doesn't load properly:
1. Make sure you're using a modern browser (Chrome, Firefox, Edge)
2. Check the browser console for any JavaScript errors
