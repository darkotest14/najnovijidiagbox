"""
Script to extract PIDs, DTCs, and Actuator Commands from DiagBox AWRoot directory
"""

import os
import json
import xml.etree.ElementTree as ET
import configparser
import csv
import re
from collections import defaultdict

# === Configuration ===
ROOT_DIR = r"C:\AWRoot"
OUTPUT_DIR = "extracted_data"
PID_OUTPUT = os.path.join(OUTPUT_DIR, "pids.json")
DTC_OUTPUT = os.path.join(OUTPUT_DIR, "dtcs.json")
ACTUATOR_OUTPUT = os.path.join(OUTPUT_DIR, "actuators.json")
PROTOCOL_OUTPUT = os.path.join(OUTPUT_DIR, "protocols.json")

# Create output directory if it doesn't exist
os.makedirs(OUTPUT_DIR, exist_ok=True)

# === PID Extraction Functions ===
def extract_pids_from_xml(file_path):
    """Extract PIDs from XML files"""
    pids = []
    try:
        tree = ET.parse(file_path)
        root = tree.getroot()
        
        # Look for elements that might contain PID information
        for elem in root.iter():
            # Check for common PID attributes
            pid_id = elem.get("id") or elem.get("pid") or elem.get("parameter_id")
            if pid_id:
                pid_data = {
                    "id": pid_id,
                    "name": elem.get("name") or elem.get("description") or elem.text or elem.tag,
                    "unit": elem.get("unit"),
                    "formula": elem.get("formula") or elem.get("calculation"),
                    "source_file": file_path
                }
                pids.append(pid_data)
                
        # Special handling for structured PID data
        # Look for elements specifically named pid, parameter, or sensor
        for elem in root.iter():
            tag_lower = elem.tag.lower()
            if 'pid' in tag_lower or 'parameter' in tag_lower or 'sensor' in tag_lower:
                pid_data = {
                    "id": elem.get("id") or elem.get("pid") or elem.get("code"),
                    "name": elem.get("name") or elem.get("description") or elem.text,
                    "unit": elem.get("unit"),
                    "formula": elem.get("formula") or elem.get("expression"),
                    "source_file": file_path
                }
                if pid_data["id"]:
                    pids.append(pid_data)
                    
    except ET.ParseError as e:
        print(f"[XML] Parse error in {file_path}: {e}")
    except Exception as e:
        print(f"[XML] Error parsing {file_path}: {e}")
    return pids

def extract_pids_from_ini(file_path):
    """Extract PIDs from INI files"""
    pids = []
    config = configparser.ConfigParser()
    try:
        config.read(file_path, encoding='utf-8')
        for section in config.sections():
            section_lower = section.lower()
            # Look for sections that might contain PID data
            if 'pid' in section_lower or 'parameter' in section_lower or 'sensor' in section_lower:
                pid_data = {
                    "id": config.get(section, "id", fallback=None),
                    "name": config.get(section, "name", fallback=section),
                    "unit": config.get(section, "unit", fallback=None),
                    "formula": config.get(section, "formula", fallback=None),
                    "source_file": file_path
                }
                if pid_data["id"]:
                    pids.append(pid_data)
            # Also check for key-value pairs that might contain PID data
            for key, value in config.items(section):
                if 'pid' in key.lower() or 'parameter' in key.lower():
                    try:
                        # Try to parse as JSON if it looks like structured data
                        data = json.loads(value)
                        if isinstance(data, dict) and ('id' in data or 'pid' in data):
                            pid_data = {
                                "id": data.get("id") or data.get("pid"),
                                "name": data.get("name") or section,
                                "unit": data.get("unit"),
                                "formula": data.get("formula"),
                                "source_file": file_path
                            }
                            if pid_data["id"]:
                                pids.append(pid_data)
                    except json.JSONDecodeError:
                        # If not JSON, treat as simple key-value
                        pass
    except Exception as e:
        print(f"[INI] Error parsing {file_path}: {e}")
    return pids

def extract_pids_from_json(file_path):
    """Extract PIDs from JSON files"""
    pids = []
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            data = json.load(f)
            # Handle list of PID objects
            if isinstance(data, list):
                for item in data:
                    if isinstance(item, dict) and ('pid' in item or 'id' in item or 'parameter_id' in item):
                        pids.append({
                            "id": item.get("pid") or item.get("id") or item.get("parameter_id"),
                            "name": item.get("name") or item.get("description"),
                            "unit": item.get("unit"),
                            "formula": item.get("formula") or item.get("expression") or item.get("calculation"),
                            "source_file": file_path
                        })
            # Handle dictionary structures
            elif isinstance(data, dict):
                # Look for keys that might contain PID arrays
                for key, value in data.items():
                    key_lower = key.lower()
                    if ('pid' in key_lower or 'parameter' in key_lower or 'sensor' in key_lower) and isinstance(value, list):
                        for item in value:
                            if isinstance(item, dict):
                                pids.append({
                                    "id": item.get("pid") or item.get("id") or item.get("parameter_id"),
                                    "name": item.get("name") or item.get("description") or key,
                                    "unit": item.get("unit"),
                                    "formula": item.get("formula") or item.get("expression"),
                                    "source_file": file_path
                                })
                    # Handle direct PID dictionaries
                    elif isinstance(value, dict) and ('pid' in key_lower or 'id' in value):
                        pids.append({
                            "id": value.get("pid") or value.get("id") or key,
                            "name": value.get("name") or value.get("description") or key,
                            "unit": value.get("unit"),
                            "formula": value.get("formula") or value.get("expression"),
                            "source_file": file_path
                        })
    except Exception as e:
        print(f"[JSON] Error parsing {file_path}: {e}")
    return pids

def extract_pids_from_csv(file_path):
    """Extract PIDs from CSV files"""
    pids = []
    try:
        with open(file_path, newline='', encoding='utf-8') as csvfile:
            # Try to detect delimiter
            sample = csvfile.read(1024)
            csvfile.seek(0)
            sniffer = csv.Sniffer()
            delimiter = sniffer.sniff(sample).delimiter
            
            reader = csv.DictReader(csvfile, delimiter=delimiter)
            for row in reader:
                # Look for columns that might contain PID data
                pid_id = row.get("pid") or row.get("id") or row.get("parameter_id")
                if pid_id:
                    pids.append({
                        "id": pid_id,
                        "name": row.get("name") or row.get("description"),
                        "unit": row.get("unit"),
                        "formula": row.get("formula") or row.get("expression"),
                        "source_file": file_path
                    })
    except Exception as e:
        print(f"[CSV] Error parsing {file_path}: {e}")
    return pids

# === DTC Extraction Functions ===
def extract_dtcs_from_xml(file_path):
    """Extract DTCs from XML files"""
    dtcs = []
    try:
        tree = ET.parse(file_path)
        root = tree.getroot()
        
        # Look for elements that might contain DTC information
        for elem in root.iter():
            # Check for common DTC attributes
            dtc_code = elem.get("code") or elem.get("dtc") or elem.get("id")
            if dtc_code and re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', dtc_code.upper()):
                dtc_data = {
                    "code": dtc_code.upper(),
                    "description": elem.get("description") or elem.get("name") or elem.text or elem.tag,
                    "source_file": file_path
                }
                dtcs.append(dtc_data)
                
        # Special handling for structured DTC data
        for elem in root.iter():
            tag_lower = elem.tag.lower()
            if 'dtc' in tag_lower or 'code' in tag_lower or 'trouble' in tag_lower:
                dtc_data = {
                    "code": elem.get("code") or elem.get("dtc") or elem.get("id"),
                    "description": elem.get("description") or elem.get("name") or elem.text,
                    "source_file": file_path
                }
                if dtc_data["code"] and re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', dtc_data["code"].upper()):
                    dtcs.append(dtc_data)
                    
    except ET.ParseError as e:
        print(f"[XML] Parse error in {file_path}: {e}")
    except Exception as e:
        print(f"[XML] Error parsing {file_path}: {e}")
    return dtcs

def extract_dtcs_from_ini(file_path):
    """Extract DTCs from INI files"""
    dtcs = []
    config = configparser.ConfigParser()
    try:
        config.read(file_path, encoding='utf-8')
        for section in config.sections():
            # Look for sections that might contain DTC data
            section_upper = section.upper()
            if re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', section_upper):
                dtc_data = {
                    "code": section_upper,
                    "description": config.get(section, "description", fallback=config.get(section, "name", fallback=section)),
                    "source_file": file_path
                }
                dtcs.append(dtc_data)
            else:
                # Check for DTC entries within sections
                for key, value in config.items(section):
                    key_upper = key.upper()
                    if re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', key_upper):
                        dtc_data = {
                            "code": key_upper,
                            "description": value,
                            "source_file": file_path
                        }
                        dtcs.append(dtc_data)
    except Exception as e:
        print(f"[INI] Error parsing {file_path}: {e}")
    return dtcs

def extract_dtcs_from_json(file_path):
    """Extract DTCs from JSON files"""
    dtcs = []
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            data = json.load(f)
            if isinstance(data, list):
                for item in data:
                    if isinstance(item, dict):
                        code = item.get("code") or item.get("dtc") or item.get("id")
                        if code and re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', code.upper()):
                            dtcs.append({
                                "code": code.upper(),
                                "description": item.get("description") or item.get("name"),
                                "source_file": file_path
                            })
            elif isinstance(data, dict):
                # Check if top-level keys are DTC codes
                for key, value in data.items():
                    if re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', key.upper()):
                        if isinstance(value, str):
                            dtcs.append({
                                "code": key.upper(),
                                "description": value,
                                "source_file": file_path
                            })
                        elif isinstance(value, dict):
                            dtcs.append({
                                "code": key.upper(),
                                "description": value.get("description") or value.get("name") or str(value),
                                "source_file": file_path
                            })
                    # Look for DTC arrays in values
                    elif isinstance(value, list):
                        for item in value:
                            if isinstance(item, dict):
                                code = item.get("code") or item.get("dtc") or item.get("id")
                                if code and re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', code.upper()):
                                    dtcs.append({
                                        "code": code.upper(),
                                        "description": item.get("description") or item.get("name"),
                                        "source_file": file_path
                                    })
    except Exception as e:
        print(f"[JSON] Error parsing {file_path}: {e}")
    return dtcs

def extract_dtcs_from_csv(file_path):
    """Extract DTCs from CSV files"""
    dtcs = []
    try:
        with open(file_path, newline='', encoding='utf-8') as csvfile:
            sample = csvfile.read(1024)
            csvfile.seek(0)
            sniffer = csv.Sniffer()
            delimiter = sniffer.sniff(sample).delimiter
            
            reader = csv.DictReader(csvfile, delimiter=delimiter)
            for row in reader:
                code = row.get("code") or row.get("dtc") or row.get("id")
                if code and re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', code.upper()):
                    dtcs.append({
                        "code": code.upper(),
                        "description": row.get("description") or row.get("name"),
                        "source_file": file_path
                    })
    except Exception as e:
        print(f"[CSV] Error parsing {file_path}: {e}")
    return dtcs

# === Actuator Command Extraction Functions ===
def extract_actuators_from_xml(file_path):
    """Extract actuator commands from XML files"""
    actuators = []
    try:
        tree = ET.parse(file_path)
        root = tree.getroot()
        
        # Look for elements that might contain actuator information
        for elem in root.iter():
            tag_lower = elem.tag.lower()
            if 'test' in tag_lower or 'actuator' in tag_lower or 'command' in tag_lower:
                actuator_data = {
                    "name": elem.get("name") or elem.get("description") or elem.tag,
                    "command": elem.get("command") or elem.get("cmd") or elem.text,
                    "source_file": file_path
                }
                if actuator_data["command"]:
                    actuators.append(actuator_data)
    except Exception as e:
        print(f"[XML] Error parsing {file_path}: {e}")
    return actuators

def extract_actuators_from_ini(file_path):
    """Extract actuator commands from INI files"""
    actuators = []
    config = configparser.ConfigParser()
    try:
        config.read(file_path, encoding='utf-8')
        for section in config.sections():
            section_lower = section.lower()
            if 'test' in section_lower or 'actuator' in section_lower or 'command' in section_lower:
                for key, value in config.items(section):
                    actuators.append({
                        "name": key,
                        "command": value,
                        "section": section,
                        "source_file": file_path
                    })
    except Exception as e:
        print(f"[INI] Error parsing {file_path}: {e}")
    return actuators

def extract_actuators_from_json(file_path):
    """Extract actuator commands from JSON files"""
    actuators = []
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            data = json.load(f)
            if isinstance(data, dict):
                for key, value in data.items():
                    key_lower = key.lower()
                    if 'test' in key_lower or 'actuator' in key_lower or 'command' in key_lower:
                        if isinstance(value, str):
                            actuators.append({
                                "name": key,
                                "command": value,
                                "source_file": file_path
                            })
                        elif isinstance(value, dict):
                            actuators.append({
                                "name": key,
                                "command": value.get("command") or value.get("cmd") or str(value),
                                "description": value.get("description"),
                                "source_file": file_path
                            })
                        elif isinstance(value, list):
                            for i, cmd in enumerate(value):
                                if isinstance(cmd, str):
                                    actuators.append({
                                        "name": f"{key}_{i}",
                                        "command": cmd,
                                        "source_file": file_path
                                    })
                                elif isinstance(cmd, dict):
                                    actuators.append({
                                        "name": cmd.get("name") or f"{key}_{i}",
                                        "command": cmd.get("command") or cmd.get("cmd") or str(cmd),
                                        "source_file": file_path
                                    })
    except Exception as e:
        print(f"[JSON] Error parsing {file_path}: {e}")
    return actuators

def extract_actuators_from_txt(file_path):
    """Extract actuator commands from text files"""
    actuators = []
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
            # Look for hexadecimal command patterns
            hex_commands = re.findall(r'[0-9A-F]{2,16}\s*[=\s>]\s*[^\n]*', content, re.IGNORECASE)
            for i, cmd in enumerate(hex_commands):
                # Split command from description
                parts = re.split(r'\s*[=\s>]\s*', cmd.strip(), 1)
                if len(parts) == 2:
                    actuators.append({
                        "name": parts[1].strip() or f"Command_{i}",
                        "command": parts[0].strip(),
                        "source_file": file_path
                    })
                else:
                    actuators.append({
                        "name": f"Command_{i}",
                        "command": cmd.strip(),
                        "source_file": file_path
                    })
    except Exception as e:
        print(f"[TXT] Error parsing {file_path}: {e}")
    return actuators

# === Protocol Extraction Functions ===
def extract_protocols_from_ini(file_path):
    """Extract protocol information from INI files"""
    protocols = []
    config = configparser.ConfigParser()
    try:
        config.read(file_path, encoding='utf-8')
        for section in config.sections():
            if 'protocol' in section.lower():
                protocol_data = {
                    "name": section,
                    "settings": dict(config.items(section)),
                    "source_file": file_path
                }
                protocols.append(protocol_data)
    except Exception as e:
        print(f"[INI] Error parsing {file_path}: {e}")
    return protocols

def extract_protocols_from_xml(file_path):
    """Extract protocol information from XML files"""
    protocols = []
    try:
        tree = ET.parse(file_path)
        root = tree.getroot()
        
        for elem in root.iter():
            tag_lower = elem.tag.lower()
            if 'protocol' in tag_lower:
                protocol_data = {
                    "name": elem.get("name") or elem.get("id") or elem.tag,
                    "baudrate": elem.get("baudrate"),
                    "settings": {},
                    "source_file": file_path
                }
                # Collect all attributes as settings
                for attr, value in elem.attrib.items():
                    if attr not in ["name", "id"]:
                        protocol_data["settings"][attr] = value
                protocols.append(protocol_data)
    except Exception as e:
        print(f"[XML] Error parsing {file_path}: {e}")
    return protocols

# === File Discovery Functions ===
def find_files_by_type(directory, extensions):
    """Find files with specific extensions"""
    files = []
    for root, dirs, filenames in os.walk(directory):
        for filename in filenames:
            if any(filename.lower().endswith(ext) for ext in extensions):
                files.append(os.path.join(root, filename))
    return files

def find_files_by_keyword(directory, keywords):
    """Find files whose names contain specific keywords"""
    files = []
    for root, dirs, filenames in os.walk(directory):
        for filename in filenames:
            filename_lower = filename.lower()
            if any(keyword.lower() in filename_lower for keyword in keywords):
                files.append(os.path.join(root, filename))
    return files

# === Main Extraction Logic ===
def main():
    print("Starting DiagBox data extraction...")
    
    # Initialize collections
    all_pids = []
    all_dtcs = []
    all_actuators = []
    all_protocols = []
    
    # Define file extensions to search for
    xml_files = find_files_by_type(ROOT_DIR, ['.xml'])
    ini_files = find_files_by_type(ROOT_DIR, ['.ini'])
    json_files = find_files_by_type(ROOT_DIR, ['.json'])
    csv_files = find_files_by_type(ROOT_DIR, ['.csv'])
    txt_files = find_files_by_type(ROOT_DIR, ['.txt', '.s'])
    
    # Define keyword-based searches
    pid_files = find_files_by_keyword(ROOT_DIR, ['pid', 'parameter', 'sensor'])
    dtc_files = find_files_by_keyword(ROOT_DIR, ['dtc', 'trouble', 'code'])
    actuator_files = find_files_by_keyword(ROOT_DIR, ['actuator', 'test', 'command'])
    
    print(f"Found {len(xml_files)} XML files")
    print(f"Found {len(ini_files)} INI files")
    print(f"Found {len(json_files)} JSON files")
    print(f"Found {len(csv_files)} CSV files")
    print(f"Found {len(txt_files)} TXT/S files")
    print(f"Found {len(pid_files)} potential PID files")
    print(f"Found {len(dtc_files)} potential DTC files")
    print(f"Found {len(actuator_files)} potential actuator files")
    
    # Process XML files for PIDs
    print("\nProcessing XML files for PIDs...")
    for file_path in xml_files:
        pids = extract_pids_from_xml(file_path)
        all_pids.extend(pids)
        if pids:
            print(f"  Found {len(pids)} PIDs in {file_path}")
    
    # Process INI files for PIDs
    print("\nProcessing INI files for PIDs...")
    for file_path in ini_files:
        pids = extract_pids_from_ini(file_path)
        all_pids.extend(pids)
        if pids:
            print(f"  Found {len(pids)} PIDs in {file_path}")
    
    # Process JSON files for PIDs
    print("\nProcessing JSON files for PIDs...")
    for file_path in json_files:
        pids = extract_pids_from_json(file_path)
        all_pids.extend(pids)
        if pids:
            print(f"  Found {len(pids)} PIDs in {file_path}")
    
    # Process CSV files for PIDs
    print("\nProcessing CSV files for PIDs...")
    for file_path in csv_files:
        pids = extract_pids_from_csv(file_path)
        all_pids.extend(pids)
        if pids:
            print(f"  Found {len(pids)} PIDs in {file_path}")
    
    # Process XML files for DTCs
    print("\nProcessing XML files for DTCs...")
    for file_path in xml_files:
        dtcs = extract_dtcs_from_xml(file_path)
        all_dtcs.extend(dtcs)
        if dtcs:
            print(f"  Found {len(dtcs)} DTCs in {file_path}")
    
    # Process INI files for DTCs
    print("\nProcessing INI files for DTCs...")
    for file_path in ini_files:
        dtcs = extract_dtcs_from_ini(file_path)
        all_dtcs.extend(dtcs)
        if dtcs:
            print(f"  Found {len(dtcs)} DTCs in {file_path}")
    
    # Process JSON files for DTCs
    print("\nProcessing JSON files for DTCs...")
    for file_path in json_files:
        dtcs = extract_dtcs_from_json(file_path)
        all_dtcs.extend(dtcs)
        if dtcs:
            print(f"  Found {len(dtcs)} DTCs in {file_path}")
    
    # Process CSV files for DTCs
    print("\nProcessing CSV files for DTCs...")
    for file_path in csv_files:
        dtcs = extract_dtcs_from_csv(file_path)
        all_dtcs.extend(dtcs)
        if dtcs:
            print(f"  Found {len(dtcs)} DTCs in {file_path}")
    
    # Process files for actuators
    print("\nProcessing files for actuator commands...")
    # Process TXT/S files (likely to contain actuator commands)
    for file_path in txt_files:
        actuators = extract_actuators_from_txt(file_path)
        all_actuators.extend(actuators)
        if actuators:
            print(f"  Found {len(actuators)} actuator commands in {file_path}")
    
    # Process XML files for actuators
    for file_path in xml_files:
        actuators = extract_actuators_from_xml(file_path)
        all_actuators.extend(actuators)
        if actuators:
            print(f"  Found {len(actuators)} actuator commands in {file_path}")
    
    # Process INI files for actuators
    for file_path in ini_files:
        actuators = extract_actuators_from_ini(file_path)
        all_actuators.extend(actuators)
        if actuators:
            print(f"  Found {len(actuators)} actuator commands in {file_path}")
    
    # Process JSON files for actuators
    for file_path in json_files:
        actuators = extract_actuators_from_json(file_path)
        all_actuators.extend(actuators)
        if actuators:
            print(f"  Found {len(actuators)} actuator commands in {file_path}")
    
    # Process INI files for protocols
    print("\nProcessing INI files for protocols...")
    protocol_ini_files = find_files_by_keyword(ROOT_DIR, ['protocol'])
    for file_path in protocol_ini_files:
        protocols = extract_protocols_from_ini(file_path)
        all_protocols.extend(protocols)
        if protocols:
            print(f"  Found {len(protocols)} protocols in {file_path}")
    
    # Process XML files for protocols
    print("\nProcessing XML files for protocols...")
    for file_path in xml_files:
        protocols = extract_protocols_from_xml(file_path)
        all_protocols.extend(protocols)
        if protocols:
            print(f"  Found {len(protocols)} protocols in {file_path}")
    
    # Remove duplicates
    print("\nRemoving duplicates...")
    unique_pids = {}
    for pid in all_pids:
        key = pid["id"]
        if key not in unique_pids:
            unique_pids[key] = pid
        else:
            # Merge information if available
            for k, v in pid.items():
                if v and not unique_pids[key].get(k):
                    unique_pids[key][k] = v
    
    unique_dtcs = {}
    for dtc in all_dtcs:
        key = dtc["code"]
        if key not in unique_dtcs:
            unique_dtcs[key] = dtc
        else:
            # Merge information if available
            for k, v in dtc.items():
                if v and not unique_dtcs[key].get(k):
                    unique_dtcs[key][k] = v
    
    # Convert back to lists
    final_pids = list(unique_pids.values())
    final_dtcs = list(unique_dtcs.values())
    
    # Save results
    print(f"\nSaving {len(final_pids)} unique PIDs to {PID_OUTPUT}...")
    with open(PID_OUTPUT, 'w') as f:
        json.dump(final_pids, f, indent=2)
    
    print(f"Saving {len(final_dtcs)} unique DTCs to {DTC_OUTPUT}...")
    with open(DTC_OUTPUT, 'w') as f:
        json.dump(final_dtcs, f, indent=2)
    
    print(f"Saving {len(all_actuators)} actuator commands to {ACTUATOR_OUTPUT}...")
    with open(ACTUATOR_OUTPUT, 'w') as f:
        json.dump(all_actuators, f, indent=2)
    
    print(f"Saving {len(all_protocols)} protocols to {PROTOCOL_OUTPUT}...")
    with open(PROTOCOL_OUTPUT, 'w') as f:
        json.dump(all_protocols, f, indent=2)
    
    # Print summary
    print("\n=== EXTRACTION SUMMARY ===")
    print(f"PIDs extracted: {len(final_pids)}")
    print(f"DTCs extracted: {len(final_dtcs)}")
    print(f"Actuator commands extracted: {len(all_actuators)}")
    print(f"Protocols extracted: {len(all_protocols)}")
    print(f"Data saved to: {OUTPUT_DIR}")
    
    # Show sample of extracted data
    if final_pids:
        print("\nSample PIDs:")
        for i, pid in enumerate(final_pids[:5]):
            print(f"  {pid['id']}: {pid['name']} ({pid.get('unit', 'N/A')})")
    
    if final_dtcs:
        print("\nSample DTCs:")
        for i, dtc in enumerate(final_dtcs[:5]):
            print(f"  {dtc['code']}: {dtc['description']}")
    
    if all_actuators:
        print("\nSample Actuator Commands:")
        for i, actuator in enumerate(all_actuators[:5]):
            print(f"  {actuator['name']}: {actuator['command']}")

if __name__ == "__main__":
    main()