# DiagBox Clone Build Instructions

This document provides detailed instructions for building both the Android and Windows versions of the DiagBox Clone application.

## Android Version

### Prerequisites

1. **Android Studio** (latest version recommended)
2. **Android SDK** (API level 33 or higher)
3. **Java Development Kit (JDK)** 11 or higher
4. **Git** (optional, for version control)

### Building the Android App

#### Method 1: Using Android Studio (Recommended)

1. Open Android Studio
2. Select "Open an existing Android Studio project"
3. Navigate to `diagbox_clone_app` directory and open it
4. Wait for Gradle to sync the project (this may take several minutes)
5. Connect an Android device or start an emulator
6. Click the "Run" button (green play button) or press Shift+F10

#### Method 2: Using Command Line

1. Open a terminal/command prompt
2. Navigate to the project directory:
   ```
   cd diagbox_clone_app
   ```
3. On Windows:
   ```
   gradlew.bat assembleDebug
   ```
4. On macOS/Linux:
   ```
   ./gradlew assembleDebug
   ```
5. The APK will be generated at:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

#### Method 3: Building Release Version

1. Open a terminal/command prompt
2. Navigate to the project directory:
   ```
   cd diagbox_clone_app
   ```
3. On Windows:
   ```
   gradlew.bat assembleRelease
   ```
4. On macOS/Linux:
   ```
   ./gradlew assembleRelease
   ```
5. The signed APK will be generated at:
   ```
   app/build/outputs/apk/release/app-release.apk
   ```

### Troubleshooting Android Build Issues

1. **Gradle Sync Failed**
   - Try "File > Sync Project with Gradle Files"
   - Check internet connection for downloading dependencies
   - Verify Android SDK path in `local.properties`

2. **Kotlin Compilation Errors**
   - Ensure all imports are correct
   - Check that dependencies are properly configured in `app/build.gradle`
   - Clean and rebuild the project

3. **Installation Blocked**
   - Enable "Install from unknown sources" in your phone's settings
   - Enable Developer Options and USB Debugging

## Windows Version

### Prerequisites

1. **Visual Studio 2022** or later (Community edition is fine)
2. **.NET 6.0 SDK** or later
3. **Git** (optional, for version control)

### Building the Windows App

#### Method 1: Using Visual Studio (Recommended)

1. Open Visual Studio
2. Select "Open a project or solution"
3. Navigate to `diagbox_clone_windows` directory
4. Open `DiagBoxClone.sln`
5. Build the solution (Ctrl+Shift+B)
6. Run the application (F5)

#### Method 2: Using Command Line

1. Open a terminal/command prompt
2. Navigate to the project directory:
   ```
   cd diagbox_clone_windows\DiagBoxClone
   ```
3. Build the project:
   ```
   dotnet build
   ```
4. Run the application:
   ```
   dotnet run
   ```

#### Method 3: Building Release Version

1. Open a terminal/command prompt
2. Navigate to the project directory:
   ```
   cd diagbox_clone_windows\DiagBoxClone
   ```
3. Build the release version:
   ```
   dotnet publish -c Release -r win-x64 --self-contained
   ```
4. The executable will be generated at:
   ```
   bin\Release\net6.0-windows\win-x64\publish\DiagBoxClone.exe
   ```

### Using the Build Script

1. Navigate to the Windows project directory:
   ```
   cd diagbox_clone_windows\DiagBoxClone
   ```
2. Run the build script:
   ```
   build.bat
   ```

## Project Structure

### Android Version
```
diagbox_clone_app/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/diagboxclone/
│   │   │   ├── data/           # Data models and managers
│   │   │   ├── bluetooth/      # Bluetooth communication
│   │   │   ├── presentation/   # UI components
│   │   │   ├── utils/          # Utility classes
│   │   │   ├── MainActivity.kt
│   │   │   └── VehicleSelectionActivity.kt
│   │   ├── res/                # Resources
│   │   │   ├── assets/         # JSON data files
│   │   │   ├── layout/         # XML layouts
│   │   │   └── values/         # String resources
│   │   └── AndroidManifest.xml
│   └── build.gradle           # App build configuration
├── build.gradle               # Project build configuration
├── settings.gradle            # Project settings
└── local.properties           # Local SDK configuration
```

### Windows Version
```
diagbox_clone_windows/
├── DiagBoxClone/
│   ├── data/                  # JSON data files
│   ├── Form1.cs              # Main form logic
│   ├── Form1.Designer.cs     # Form designer file
│   ├── Program.cs            # Application entry point
│   ├── DiagBoxClone.csproj   # Project file
│   └── build.bat             # Build script
└── DiagBoxClone.sln          # Solution file
```

## Diagnostic Data Files

Both versions use the same diagnostic data extracted from the DiagBox AWRoot directory:

- **pids.json**: Parameter IDs for live data readings
- **dtcs.json**: Diagnostic Trouble Codes with descriptions

These files are automatically copied to the appropriate locations during the build process.

## Hardware Requirements

### Android Version
- Android 7.0 (API level 24) or higher
- Bluetooth 2.1+ compatible device
- Lexia-3 diagnostic adapter

### Windows Version
- Windows 10 or later
- USB-C port
- Lexia-3 diagnostic adapter with USB-C connectivity

## Testing

### Android Testing
1. Unit tests can be run from Android Studio
2. Instrumentation tests require a connected device or emulator
3. UI tests can be run using Espresso

### Windows Testing
1. Unit tests can be run using MSTest or xUnit
2. UI tests can be run using WinAppDriver
3. Integration tests require a connected Lexia-3 device

## Deployment

### Android Deployment
1. Create a signed APK for release
2. Upload to Google Play Store or distribute directly
3. Ensure proper permissions are requested

### Windows Deployment
1. Create an installer using tools like Inno Setup or WiX
2. Sign the executable with a code signing certificate
3. Distribute through Microsoft Store or direct download

## Common Issues and Solutions

### Gradle Issues
- **"Could not find method module()"**: Update Android Gradle Plugin version
- **"Unable to resolve dependency"**: Check internet connection and repository URLs
- **"Gradle daemon disappeared"**: Increase heap size in gradle.properties

### .NET Issues
- **"MSB4236: The SDK 'Microsoft.NET.Sdk' could not be found"**: Install .NET SDK
- **"The reference assemblies for .NETFramework were not found"**: Install targeting pack
- **"Could not load file or assembly"**: Check .NET runtime version compatibility

### Bluetooth/Serial Communication Issues
- **"Access to port is denied"**: Run as administrator
- **"The device is not connected"**: Check physical connections
- **"Timeout occurred"**: Verify baud rate and communication settings

## Next Steps

1. Test both applications with actual Lexia-3 hardware
2. Implement complete OBD-II protocol support
3. Add advanced diagnostic features
4. Create comprehensive test suites
5. Prepare for production deployment