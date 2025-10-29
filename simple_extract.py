"""
Simple script to extract PIDs, DTCs from DiagBox AWRoot directory
"""

import os
import json
import xml.etree.ElementTree as ET
import re

# === Configuration ===
ROOT_DIR = r"C:\AWRoot"
OUTPUT_DIR = "extracted_data"
PID_OUTPUT = os.path.join(OUTPUT_DIR, "pids.json")
DTC_OUTPUT = os.path.join(OUTPUT_DIR, "dtcs.json")

# Create output directory if it doesn't exist
os.makedirs(OUTPUT_DIR, exist_ok=True)

def find_xml_files(directory):
    """Find all XML files in directory"""
    files = []
    for root, dirs, filenames in os.walk(directory):
        for filename in filenames:
            if filename.lower().endswith('.xml'):
                files.append(os.path.join(root, filename))
    return files

def extract_from_database_xml():
    """Extract from the database XML files"""
    pids = []
    dtcs = []
    
    # Check the database xml directory
    db_xml_path = os.path.join(ROOT_DIR, "dtrd", "database", "xml")
    if os.path.exists(db_xml_path):
        print(f"Checking database XML files in {db_xml_path}")
        for filename in os.listdir(db_xml_path):
            if filename.lower().endswith('.xml'):
                file_path = os.path.join(db_xml_path, filename)
                print(f"Processing {file_path}")
                
                try:
                    tree = ET.parse(file_path)
                    root = tree.getroot()
                    
                    # Look for any elements that might contain PID or DTC info
                    for elem in root.iter():
                        # Check element tag and attributes for PID-like data
                        if elem.text:
                            # Look for hexadecimal patterns that might be PIDs
                            hex_matches = re.findall(r'[0-9A-F]{2,4}', elem.text)
                            for match in hex_matches:
                                if len(match) == 4 and match.startswith(('01', '02', '03', '04', '05', '06', '07', '08', '09')):
                                    pids.append({
                                        "id": match,
                                        "name": elem.tag,
                                        "source": f"{filename}:{elem.tag}"
                                    })
                        
                        # Look for DTC patterns in attributes
                        for attr_name, attr_value in elem.attrib.items():
                            if re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', attr_value.upper()):
                                dtcs.append({
                                    "code": attr_value.upper(),
                                    "description": elem.tag,
                                    "source": f"{filename}:{elem.tag}"
                                })
                            
                            # Look for PID-like patterns in attributes
                            if re.match(r'^[0-9A-F]{2,4}$', attr_value) and len(attr_value) == 4:
                                if attr_value.startswith(('01', '02', '03', '04', '05', '06', '07', '08', '09')):
                                    pids.append({
                                        "id": attr_value,
                                        "name": attr_name,
                                        "source": f"{filename}:{elem.tag}"
                                    })
                                
                except ET.ParseError as e:
                    print(f"Parse error in {file_path}: {e}")
                except Exception as e:
                    print(f"Error processing {file_path}: {e}")
    
    return pids, dtcs

def extract_from_dtc_directories():
    """Extract from DTC directories"""
    dtcs = []
    
    # Check DTC directories in tree
    tree_path = os.path.join(ROOT_DIR, "dtrd", "tree")
    if os.path.exists(tree_path):
        print(f"Checking DTC directories in {tree_path}")
        
        # Walk through vehicle directories
        for root, dirs, files in os.walk(tree_path):
            for dirname in dirs:
                if 'dtc' in dirname.lower():
                    dtc_dir = os.path.join(root, dirname)
                    print(f"Processing DTC directory: {dtc_dir}")
                    
                    # Look for .s files which might contain DTC info
                    for filename in os.listdir(dtc_dir):
                        if filename.lower().endswith('.s'):
                            file_path = os.path.join(dtc_dir, filename)
                            try:
                                with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
                                    content = f.read()
                                    
                                    # Look for DTC patterns in the content
                                    dtc_matches = re.findall(r'[A-Z]\d{4}|[A-Z]\d{3}', content)
                                    for match in dtc_matches:
                                        if re.match(r'^[A-Z]\d{4}$|^[A-Z]\d{3}$', match):
                                            dtcs.append({
                                                "code": match,
                                                "description": f"From {filename}",
                                                "source": file_path
                                            })
                                            
                            except Exception as e:
                                print(f"Error reading {file_path}: {e}")
    
    return dtcs

def extract_from_cfg_directory():
    """Extract from CFG directory"""
    pids = []
    protocols = []
    
    cfg_path = os.path.join(ROOT_DIR, "dtwr", "cfg")
    if os.path.exists(cfg_path):
        print(f"Checking CFG directory: {cfg_path}")
        
        for filename in os.listdir(cfg_path):
            file_path = os.path.join(cfg_path, filename)
            
            if filename.lower().endswith('.ini'):
                try:
                    with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
                        content = f.read()
                        
                        # Look for protocol information
                        if 'protocol' in content.lower():
                            protocols.append({
                                "file": filename,
                                "content_snippet": content[:200]
                            })
                            
                except Exception as e:
                    print(f"Error reading {file_path}: {e}")
            
            elif filename.lower().endswith('.xml'):
                try:
                    tree = ET.parse(file_path)
                    root = tree.getroot()
                    
                    # Look for any PID-like information
                    for elem in root.iter():
                        # Check for common automotive protocol identifiers
                        if 'protocol' in elem.tag.lower():
                            protocols.append({
                                "name": elem.tag,
                                "attributes": elem.attrib,
                                "file": filename
                            })
                            
                except ET.ParseError as e:
                    print(f"Parse error in {file_path}: {e}")
                except Exception as e:
                    print(f"Error processing {file_path}: {e}")
    
    return pids, protocols

def main():
    print("Starting simplified DiagBox data extraction...")
    
    all_pids = []
    all_dtcs = []
    all_protocols = []
    
    # Extract from database XML files
    pids, dtcs = extract_from_database_xml()
    all_pids.extend(pids)
    all_dtcs.extend(dtcs)
    
    # Extract from DTC directories
    dtcs = extract_from_dtc_directories()
    all_dtcs.extend(dtcs)
    
    # Extract from CFG directory
    pids, protocols = extract_from_cfg_directory()
    all_pids.extend(pids)
    all_protocols.extend(protocols)
    
    # Remove duplicates
    print("Removing duplicates...")
    unique_pids = {}
    for pid in all_pids:
        key = pid.get("id", "")
        if key and key not in unique_pids:
            unique_pids[key] = pid
    
    unique_dtcs = {}
    for dtc in all_dtcs:
        key = dtc.get("code", "")
        if key and key not in unique_dtcs:
            unique_dtcs[key] = dtc
    
    # Convert back to lists
    final_pids = list(unique_pids.values())
    final_dtcs = list(unique_dtcs.values())
    
    # Save results
    print(f"Saving {len(final_pids)} PIDs to {PID_OUTPUT}...")
    with open(PID_OUTPUT, 'w') as f:
        json.dump(final_pids, f, indent=2)
    
    print(f"Saving {len(final_dtcs)} DTCs to {DTC_OUTPUT}...")
    with open(DTC_OUTPUT, 'w') as f:
        json.dump(final_dtcs, f, indent=2)
    
    # Save protocols if any
    if all_protocols:
        protocol_output = os.path.join(OUTPUT_DIR, "protocols.json")
        print(f"Saving {len(all_protocols)} protocols to {protocol_output}...")
        with open(protocol_output, 'w') as f:
            json.dump(all_protocols, f, indent=2)
    
    # Print summary
    print("\n=== EXTRACTION SUMMARY ===")
    print(f"PIDs extracted: {len(final_pids)}")
    print(f"DTCs extracted: {len(final_dtcs)}")
    print(f"Protocols extracted: {len(all_protocols)}")
    print(f"Data saved to: {OUTPUT_DIR}")
    
    # Show sample of extracted data
    if final_pids:
        print("\nSample PIDs:")
        for i, pid in enumerate(final_pids[:10]):
            print(f"  {pid.get('id', 'N/A')}: {pid.get('name', 'N/A')} (Source: {pid.get('source', 'N/A')})")
    
    if final_dtcs:
        print("\nSample DTCs:")
        for i, dtc in enumerate(final_dtcs[:10]):
            print(f"  {dtc.get('code', 'N/A')}: {dtc.get('description', 'N/A')}")

if __name__ == "__main__":
    main()