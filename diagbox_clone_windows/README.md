# DiagBox Clone for Windows

A Windows desktop application that replicates the functionality of Peugeot DiagBox, connecting to a Lexia-3 device via USB-C to perform vehicle diagnostics.

## Features

1. **USB-C Connectivity**
   - Connect to Lexia-3 via USB-C
   - Handle serial communication with the device
   - Auto-reconnect and error handling

2. **Vehicle Selection**
   - Select Peugeot/Citroën/DS model and year
   - Load ECU-specific configurations

3. **Live Data Display**
   - Show real-time data (e.g., RPM, speed, temperature)
   - Use extracted PIDs from DiagBox files

4. **DTC Reading/Clearing**
   - Read and display Diagnostic Trouble Codes
   - Clear codes with confirmation

5. **Actuator Tests**
   - Trigger actuator tests (e.g., fuel pump, injectors)
   - Send manufacturer-specific commands

6. **Offline Mode**
   - Work without internet
   - Store all data locally

## System Requirements

- Windows 10 or later
- .NET 6.0 Runtime
- USB-C port
- Lexia-3 diagnostic interface
- Compatible Peugeot/Citroën/DS vehicle

## Installation

### Prerequisites

1. Install [.NET 6.0 Runtime](https://dotnet.microsoft.com/download/dotnet/6.0) if not already installed

### Building from Source

1. Install [.NET 6.0 SDK](https://dotnet.microsoft.com/download/dotnet/6.0)
2. Run `build.bat` to build the application
3. Find the executable in `bin\Release\net6.0-windows\DiagBoxClone.exe`

### Direct Installation

Download the pre-built executable from the releases page.

## Usage

1. Connect the Lexia-3 device to your vehicle's OBD-II port
2. Connect the Lexia-3 to your computer via USB-C
3. Launch the DiagBox Clone application
4. Select your vehicle make, model, and year
5. Select the appropriate COM port for your Lexia-3 device
6. Click "Connect" to establish communication
7. Use the various tabs to access different diagnostic functions

## Technical Implementation

### Windows App
- **Platform**: .NET 6.0 Windows Forms
- **Language**: C#
- **Serial Communication**: System.IO.Ports
- **UI**: Windows Forms
- **Data Storage**: JSON files

### Lexia-3 Communication
- **Protocol**: UART over USB-C (9600 baud, 8N1)
- **Commands**: Send/receive hex commands
- **Responses**: Parse OBD-II/UDS responses

## Project Structure

```
DiagBoxClone/
├── DiagBoxClone.csproj     # Project file
├── Program.cs             # Application entry point
├── Form1.cs               # Main form logic
├── Form1.Designer.cs      # Form designer file
├── data/                  # Diagnostic data files
│   ├── pids.json         # Parameter IDs
│   └── dtcs.json         # Diagnostic Trouble Codes
└── build.bat             # Build script
```

## Diagnostic Data

The application uses the same diagnostic data extracted from the DiagBox AWRoot directory:

- **PIDs**: Parameter IDs for live data readings
- **DTCs**: Diagnostic Trouble Codes with descriptions

## Troubleshooting

### Connection Issues

**Problem**: Unable to connect to Lexia-3
**Solutions**:
- Ensure the Lexia-3 driver is installed
- Check that the correct COM port is selected
- Verify the Lexia-3 has power (vehicle ignition ON)
- Try a different USB cable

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

## Development

### Prerequisites

- Visual Studio 2022 or later
- .NET 6.0 SDK
- Windows 10 or later

### Building

1. Open `DiagBoxClone.sln` in Visual Studio
2. Build the solution (Ctrl+Shift+B)
3. Run the application (F5)

### Dependencies

- Newtonsoft.Json (for JSON parsing)
- System.IO.Ports (for serial communication)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Implement your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is intended for educational and research purposes only. Ensure you comply with all applicable laws and regulations when using diagnostic tools on vehicles.