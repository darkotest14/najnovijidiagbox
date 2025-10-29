# DiagBox Clone User Manual

## Introduction

DiagBox Clone is an Android application that replicates the functionality of the Peugeot DiagBox diagnostic tool. It connects to a Lexia-3 device via Bluetooth to perform vehicle diagnostics on Peugeot, Citroën, and DS vehicles.

## System Requirements

- Android device running Android 7.0 (Nougat) or higher
- Bluetooth connectivity
- Lexia-3 diagnostic interface
- Compatible Peugeot/Citroën/DS vehicle

## Installation

1. Download the DiagBox Clone APK file
2. Enable "Install from unknown sources" in your Android settings
3. Open and install the APK file
4. Grant necessary permissions when prompted

## Initial Setup

### Connecting the Hardware

1. Connect the Lexia-3 device to your vehicle's OBD-II port
2. Ensure your vehicle's ignition is in the "ON" position (do not start the engine)
3. Pair your Android device with the Lexia-3 via Bluetooth:
   - Go to Settings > Bluetooth
   - Enable Bluetooth scanning
   - Select the Lexia-3 device from the list
   - Enter pairing code if prompted (usually 0000 or 1234)

## Using the App

### Main Screen

When you first launch the app, you'll see the main screen with the following elements:

1. **Status Bar**: Shows current connection status and app information
2. **Connect Button**: Establishes connection with the Lexia-3 device
3. **Load Data Button**: Loads diagnostic parameters and trouble codes
4. **PIDs Section**: Displays available Parameter IDs for live data
5. **DTCs Section**: Displays available Diagnostic Trouble Codes

### Connecting to Your Vehicle

1. Tap the "Connect to Lexia-3" button
2. If Bluetooth is not enabled, you'll be prompted to enable it
3. The app will attempt to connect to the paired Lexia-3 device
4. Once connected, the status bar will show "Connected to [Device Name]"

### Loading Diagnostic Data

1. Tap the "Load Data" button
2. The app will load PIDs and DTCs from the internal database
3. The PIDs and DTCs sections will populate with available data

### Reading Live Data

1. Ensure the Lexia-3 is connected to your vehicle
2. Select a PID from the list to request live data
3. The app will send the PID request to the vehicle's ECU
4. The response will be displayed in the appropriate format

### Reading Diagnostic Trouble Codes

1. Ensure the Lexia-3 is connected to your vehicle
2. Use the OBD-II "Read DTCs" command (mode 03)
3. The app will retrieve stored trouble codes from the ECU
4. Codes will be matched with descriptions from the database

### Clearing Diagnostic Trouble Codes

1. Ensure the Lexia-3 is connected to your vehicle
2. Confirm you want to clear codes (this action cannot be undone)
3. Use the OBD-II "Clear DTCs" command (mode 04)
4. The app will clear all stored trouble codes from the ECU

## Vehicle Selection

The app currently loads all available PIDs and DTCs. Future versions will include vehicle-specific filtering:

1. Select your vehicle make (Peugeot/Citroën/DS)
2. Select your vehicle model
3. Select your vehicle year
4. The app will load only relevant diagnostic parameters

## Offline Mode

The DiagBox Clone app works completely offline:

- All diagnostic data is stored locally on your device
- No internet connection is required for basic diagnostics
- Database updates can be installed as APK updates

## Troubleshooting

### Connection Issues

**Problem**: Unable to connect to Lexia-3
**Solutions**:
- Ensure Bluetooth is enabled on both devices
- Verify the Lexia-3 is properly paired with your Android device
- Check that the Lexia-3 has power (vehicle ignition ON)
- Restart both devices and try again

**Problem**: Intermittent connection
**Solutions**:
- Check the OBD-II connector is fully inserted
- Ensure there are no obstructions between devices
- Move closer to the vehicle's OBD-II port

### Data Issues

**Problem**: No data returned from vehicle
**Solutions**:
- Verify the vehicle is supported
- Check that the ignition is ON (engine off)
- Try a different PID or diagnostic mode
- Ensure the vehicle's battery is adequately charged

**Problem**: Incomplete or garbled data
**Solutions**:
- Check for loose connections
- Restart the diagnostic session
- Try a different communication protocol

### App Issues

**Problem**: App crashes or freezes
**Solutions**:
- Force close and restart the app
- Clear app cache and data
- Reinstall the app
- Check for available updates

## Safety Information

### Vehicle Safety

- Always park safely before performing diagnostics
- Keep the engine off during most diagnostic procedures
- Do not perform actuator tests while driving
- Follow all vehicle manufacturer safety guidelines

### Device Safety

- Do not disconnect the Lexia-3 while the engine is running
- Avoid exposing the device to extreme temperatures
- Keep the device dry and clean
- Use only the provided cable for connections

## Technical Specifications

### Supported Protocols

- OBD-II (SAE J1979)
- KWP2000 (ISO 14230)
- UDS (ISO 14229)
- ISO 9141-2

### Bluetooth Specifications

- Bluetooth 2.1+EDR or higher
- Serial Port Profile (SPP)
- Baud rate: 9600 bps (configurable)

### Data Formats

- PIDs: Hexadecimal format (e.g., 010C for engine RPM)
- DTCs: Standard OBD-II format (e.g., P0100)
- Responses: ASCII hexadecimal with carriage return

## Frequently Asked Questions

**Q: Is this app compatible with all Peugeot/Citroën/DS vehicles?**
A: The app supports most vehicles that work with the original DiagBox. Some newer models may require updates.

**Q: Do I need an internet connection to use this app?**
A: No, the app works completely offline. All data is stored locally.

**Q: Can I use this app with other OBD-II scanners?**
A: The app is specifically designed for the Lexia-3 interface. Other scanners may not work correctly.

**Q: How often is the diagnostic database updated?**
A: The database is updated with each new version of the app.

**Q: Is it safe to clear diagnostic trouble codes?**
A: Clearing codes is safe, but only do so after addressing the underlying issue. Codes provide valuable diagnostic information.

## Support

For technical support, please contact:
- Email: support@diagboxclone.example.com
- Website: https://diagboxclone.example.com

## Legal Disclaimer

This application is provided for educational and research purposes only. The developers are not responsible for any damage caused to vehicles or diagnostic equipment. Always follow proper safety procedures when working with automotive systems. Use at your own risk.

## Version Information

Current Version: 1.0
Release Date: October 2025
Database Version: Based on DiagBox AWRoot extraction