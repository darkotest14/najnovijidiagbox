@echo off
echo Setting up Gradle wrapper...

REM Create a temporary directory
mkdir temp_gradle_setup
cd temp_gradle_setup

REM Download Gradle 8.0
echo Downloading Gradle 8.0...
powershell -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.0-bin.zip' -OutFile 'gradle-8.0-bin.zip'"

REM Extract Gradle
echo Extracting Gradle...
powershell -Command "Expand-Archive -Path 'gradle-8.0-bin.zip' -DestinationPath 'extracted'"

REM Copy the wrapper JAR file
echo Copying wrapper JAR...
copy "extracted\gradle-8.0\lib\gradle-wrapper-shared-8.0.jar" "..\gradle\wrapper\gradle-wrapper.jar"

REM Clean up
cd ..
rmdir /s /q temp_gradle_setup

echo Gradle wrapper setup completed!