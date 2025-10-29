# DiagBox Clone App

An Android application that replicates the functionality of Peugeot DiagBox, connecting to a Lexia-3 device via Bluetooth to perform vehicle diagnostics.

## Features

1. **Bluetooth Connectivity**
   - Pair and connect to Lexia-3 via Bluetooth
   - Handle serial communication (UART) with the device
   - Auto-reconnect and error handling for disconnections

2. **Vehicle Selection**
   - Select Peugeot/Citroën/DS model and year
   - Load ECU-specific configurations from extracted DiagBox files

3. **Live Data Display**
   - Show real-time data (e.g., RPM, speed, temperature)
   - Use extracted PIDs from DiagBox files

4. **DTC Reading/Clearing**
   - Read and display Diagnostic Trouble Codes
   - Clear codes with confirmation
   - Use DTC definitions from DiagBox files

5. **Actuator Tests**
   - Trigger actuator tests (e.g., fuel pump, injectors)
   - Send manufacturer-specific commands

6. **Offline Mode**
   - Work without internet
   - Store all data locally on the device

## Data Sources

The app uses data extracted from the DiagBox AWRoot directory:

- **PIDs**: Parameter IDs for live data readings
- **DTCs**: Diagnostic Trouble Codes with descriptions
- **Protocols**: ECU communication protocols (KWP2000, UDS, ISO 9141)
- **Actuator Commands**: Commands for triggering actuator tests

## Technical Implementation

### Android App
- **Platform**: Android 7.0+
- **Language**: Kotlin
- **Bluetooth API**: BluetoothSocket, BluetoothAdapter
- **UI**: Jetpack Compose
- **Storage**: Room DB for PIDs/DTCs

### Lexia-3 Communication
- **Protocol**: UART over Bluetooth (9600 baud, 8N1)
- **Commands**: Send/receive hex commands
- **Responses**: Parse OBD-II/UDS responses

## Project Structure

```
app/
├── src/main/java/com/example/diagboxclone/
│   ├── data/
│   │   ├── model/
│   │   ├── repository/
│   │   └── local/
│   ├── domain/
│   │   ├── usecase/
│   │   └── repository/
│   ├── presentation/
│   │   ├── ui/
│   │   ├── viewmodel/
│   │   └── navigation/
│   ├── bluetooth/
│   └── utils/
├── src/main/res/
│   ├── raw/           # Extracted DiagBox data files
│   ├── drawable/
│   ├── layout/
│   └── values/
└── build.gradle
```

## Setup Instructions

1. Install Android Studio
2. Open this project
3. Build and run on an Android device
4. Pair your device with a Lexia-3 adapter
5. Select your vehicle model
6. Start diagnostics

## Development Roadmap

### Phase 1: Research & Data Extraction (Completed)
- Extracted PIDs, DTCs, protocols from DiagBox files
- Created JSON data files for use in the app

### Phase 2: App Development
- Implement Bluetooth connectivity
- Create vehicle selection UI
- Implement live data display
- Add DTC reading/clearing functionality
- Implement actuator tests

### Phase 3: Testing & Validation
- Unit tests for data parsing
- Integration tests with Bluetooth communication
- Vehicle testing with real Peugeot/Citroën vehicles

### Phase 4: Documentation
- User manual
- Developer guide for PID/DTC updates