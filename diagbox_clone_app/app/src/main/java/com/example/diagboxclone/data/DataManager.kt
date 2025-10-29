package com.example.diagboxclone.data

import android.content.Context
import com.example.diagboxclone.data.model.Pid
import com.example.diagboxclone.data.model.Dtc
import com.example.diagboxclone.data.model.Vehicle
import com.example.diagboxclone.data.model.Actuator
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream

class DataManager(private val context: Context) {
    
    fun loadPids(): List<Pid> {
        return try {
            val inputStream: InputStream = context.assets.open("pids.json")
            val size: Int = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            val json = String(buffer, Charsets.UTF_8)
            parsePidsFromJson(json)
        } catch (ex: Exception) {
            ex.printStackTrace()
            emptyList()
        }
    }
    
    fun loadPidsForVehicle(vehicle: Vehicle): List<Pid> {
        // For now, return all PIDs, but this could be filtered by vehicle
        return loadPids()
    }
    
    fun loadDtcs(): List<Dtc> {
        return try {
            val inputStream: InputStream = context.assets.open("dtcs.json")
            val size: Int = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            val json = String(buffer, Charsets.UTF_8)
            parseDtcsFromJson(json)
        } catch (ex: Exception) {
            ex.printStackTrace()
            emptyList()
        }
    }
    
    fun loadDtcsForVehicle(vehicle: Vehicle): List<Dtc> {
        // For now, return all DTCs, but this could be filtered by vehicle
        return loadDtcs()
    }
    
    fun loadVehicles(): List<Vehicle> {
        // Return a predefined list of vehicles for demo purposes
        return listOf(
            Vehicle("peugeot_308_2015", "Peugeot", "308", 2015, "1.6L Turbo", "BOSCH EDC17"),
            Vehicle("peugeot_3008_2017", "Peugeot", "3008", 2017, "1.2L Turbo", "BOSCH EDC17"),
            Vehicle("citroen_c4_2016", "Citroen", "C4", 2016, "1.6L HDI", "DELPHI EDC16"),
            Vehicle("ds_7_2019", "DS", "7 Crossback", 2019, "2.0L Turbo", "BOSCH EDC17")
        )
    }
    
    fun loadActuators(): List<Actuator> {
        // Return a predefined list of actuators for demo purposes
        return listOf(
            Actuator(
                "fuel_pump", 
                "Fuel Pump Test", 
                "2F012301", 
                "Tests the fuel pump operation"
            ),
            Actuator(
                "injectors", 
                "Injector Test", 
                "2F012401", 
                "Tests fuel injector operation"
            ),
            Actuator(
                "egr_valve", 
                "EGR Valve Test", 
                "2F012501", 
                "Tests EGR valve operation"
            ),
            Actuator(
                "throttle_body", 
                "Throttle Body Test", 
                "2F012601", 
                "Tests throttle body operation"
            ),
            Actuator(
                "dpf_regeneration", 
                "DPF Regeneration", 
                "2F012701", 
                "Forces DPF regeneration process"
            ),
            Actuator(
                "egr_learning", 
                "EGR Valve Learning", 
                "2F012801", 
                "Initiates EGR valve learning process"
            )
        )
    }
    
    private fun parsePidsFromJson(jsonString: String): List<Pid> {
        val pids = mutableListOf<Pid>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val pid = Pid(
                    id = jsonObject.getString("id"),
                    name = jsonObject.getString("name"),
                    unit = jsonObject.optString("unit", null),
                    formula = jsonObject.optString("formula", null),
                    source = jsonObject.optString("source", null)
                )
                pids.add(pid)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return pids
    }
    
    private fun parseDtcsFromJson(jsonString: String): List<Dtc> {
        val dtcs = mutableListOf<Dtc>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val dtc = Dtc(
                    code = jsonObject.getString("code"),
                    description = jsonObject.getString("description"),
                    source = jsonObject.optString("source", null)
                )
                dtcs.add(dtc)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return dtcs
    }
}