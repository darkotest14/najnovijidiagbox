# DiagBox Clone Developer Guide

This guide explains how to use the extracted DiagBox data in the Android application and extend its functionality.

## Project Structure

```
diagbox_clone_app/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/diagboxclone/
│   │   │   ├── data/
│   │   │   │   ├── model/
│   │   │   │   │   ├── Pid.kt
│   │   │   │   │   └── Dtc.kt
│   │   │   │   └── DataManager.kt
│   │   │   ├── bluetooth/
│   │   │   │   └── BluetoothManager.kt
│   │   │   ├── presentation/
│   │   │   │   ├── PidListAdapter.kt
│   │   │   │   └── DtcListAdapter.kt
│   │   │   └── MainActivity.kt
│   │   ├── res/
│   │   │   ├── assets/
│   │   │   │   ├── pids.json
│   │   │   │   └── dtcs.json
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml
│   │   │   └── values/
│   │   │       ├── colors.xml
│   │   │       ├── strings.xml
│   │   │       └── themes.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## Extracted Data Files

### PIDs (Parameter IDs)
Location: `app/src/main/assets/pids.json`

Format:
```json
[
  {
    "id": "0472",
    "name": "ConsommationMinimale",
    "source": "Recherche_Data.xml:ConsommationMinimale"
  },
  // ... more PIDs
]
```

Each PID object contains:
- `id`: The hexadecimal PID code (e.g., "0472")
- `name`: Human-readable name of the parameter
- `source`: File where the PID was extracted from

### DTCs (Diagnostic Trouble Codes)
Location: `app/src/main/assets/dtcs.json`

Format:
```json
[
  {
    "code": "C844",
    "description": "vehicle",
    "source": "contextualisation.xml:vehicle"
  },
  // ... more DTCs
]
```

Each DTC object contains:
- `code`: The DTC code (e.g., "C844", "P1656")
- `description`: Description of the trouble code
- `source`: File where the DTC was extracted from

## Using the Data in the App

### Loading Data

The [DataManager](file:///c%3A/Users/darko/najnovijidiagbox/diagbox_clone_app/app/src/main/java/com/example/diagboxclone/data/DataManager.kt#L5-L84) class handles loading data from the JSON files:

```kotlin
val dataManager = DataManager(context)
val pids = dataManager.loadPids()
val dtcs = dataManager.loadDtcs()
```

### Displaying Data

The app uses RecyclerView adapters to display the data:

1. [PidListAdapter](file:///c%3A/Users/darko/najnovijidiagbox/diagbox_clone_app/app/src/main/java/com/example/diagboxclone/presentation/PidListAdapter.kt#L5-L32) for PIDs
2. [DtcListAdapter](file:///c%3A/Users/darko/najnovijidiagbox/diagbox_clone_app/app/src/main/java/com/example/diagboxclone/presentation/DtcListAdapter.kt#L5-L32) for DTCs

## Bluetooth Communication

The [BluetoothManager](file:///c%3A/Users/darko/najnovijidiagbox/diagbox_clone_app/app/src/main/java/com/example/diagboxclone/bluetooth/BluetoothManager.kt#L7-L100) class handles communication with the Lexia-3 device:

```kotlin
val bluetoothManager = BluetoothManager(context)
bluetoothManager.connectToDevice(device)
bluetoothManager.sendCommand("010C") // Example PID request
val response = bluetoothManager.readResponse()
```

## Extending the App

### Adding New Features

1. **Live Data Display**
   - Implement a service to periodically request PIDs from the ECU
   - Parse responses using the formulas in the PID data
   - Display real-time values in the UI

2. **DTC Reading/Clearing**
   - Implement OBD-II commands to read DTCs (`03` mode)
   - Implement DTC clearing (`04` mode)
   - Match returned codes with descriptions from dtcs.json

3. **Actuator Tests**
   - Extract actuator commands from DiagBox files
   - Implement a command interface to send actuator test commands
   - Add safety confirmations before executing tests

### Updating Data Files

To update the PIDs or DTCs:

1. Run the extraction script on updated DiagBox files:
   ```bash
   python extract_diagbox_data.py
   ```

2. Copy the new JSON files to `app/src/main/assets/`

3. Rebuild the app

## Data Format Details

### PID Format
PIDs follow the OBD-II standard format:
- First two digits indicate the mode (01-09)
- Last two digits indicate the specific parameter

Example: "010C" = Mode 1, PID 0C (Engine RPM)

### DTC Format
DTCs follow standard OBD-II format:
- First character: Category (P=Powertrain, C=Chassis, B=Body)
- Second character: System (0=Generic, 1-3=Manufacturer specific)
- Last four characters: Specific code

Example: "P0100" = Powertrain, Generic, Code 100

## Testing

### Unit Tests
Create tests for:
- Data parsing functions
- Bluetooth communication handlers
- UI components

### Integration Tests
Test with:
- Actual Lexia-3 device
- Different vehicle models
- Various ECU protocols

## Troubleshooting

### Common Issues

1. **Bluetooth Connection Failures**
   - Ensure device is paired
   - Check UUID matches device expectations
   - Verify device is in communication mode

2. **Data Parsing Errors**
   - Validate JSON format of data files
   - Check for missing fields in data objects

3. **UI Performance**
   - Implement pagination for large data sets
   - Use ViewHolder pattern in RecyclerViews

### Debugging Tips

1. Enable Bluetooth logging in [BluetoothManager](file:///c%3A/Users/darko/najnovijidiagbox/diagbox_clone_app/app/src/main/java/com/example/diagboxclone/bluetooth/BluetoothManager.kt#L7-L100)
2. Use Android Studio's Device File Explorer to inspect asset files
3. Add detailed logging for data loading operations

## Future Enhancements

1. **Protocol Support**
   - Implement KWP2000, UDS, ISO 9141 protocols
   - Add protocol detection based on vehicle model

2. **Vehicle-Specific Configurations**
   - Create vehicle selection interface
   - Load vehicle-specific PIDs/DTCs

3. **Advanced Features**
   - Data logging and graphing
   - Actuator test sequences
   - ECU reprogramming capabilities

## Contributing

1. Fork the repository
2. Create a feature branch
3. Implement your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is intended for educational and research purposes only. Ensure you comply with all applicable laws and regulations when using diagnostic tools on vehicles.