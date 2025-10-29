@echo off
echo Building DiagBox Clone for Windows...
echo.

REM Check if dotnet is installed
dotnet --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: .NET 6.0 SDK is not installed.
    echo Please install .NET 6.0 SDK from https://dotnet.microsoft.com/download/dotnet/6.0
    echo.
    pause
    exit /b 1
)

REM Create data directory if it doesn't exist
if not exist "data" mkdir "data"

REM Copy JSON files from extracted_data directory
copy "..\..\extracted_data\pids.json" "data\" >nul 2>&1
copy "..\..\extracted_data\dtcs.json" "data\" >nul 2>&1

REM Build the project
echo Building project...
dotnet build --configuration Release

if %errorlevel% equ 0 (
    echo.
    echo Build successful!
    echo.
    echo To run the application, execute:
    echo dotnet run --project DiagBoxClone.csproj
    echo.
    echo Or run the executable from:
    echo bin\Release\net6.0-windows\DiagBoxClone.exe
) else (
    echo.
    echo Build failed. Please check the error messages above.
)

pause