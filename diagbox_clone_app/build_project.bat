@echo off
echo Building DiagBox Clone App...

REM Check if we have the Android SDK
if not exist "%ANDROID_HOME%" (
    echo ERROR: ANDROID_HOME environment variable not set
    echo Please set ANDROID_HOME to point to your Android SDK installation
    exit /b 1
)

REM Try to build using Gradle directly
echo Using Gradle from Android SDK...
"%ANDROID_HOME%\bin\gradle.bat" clean build

if %errorlevel% neq 0 (
    echo Build failed with error level %errorlevel%
    exit /b %errorlevel%
)

echo Build completed successfully!