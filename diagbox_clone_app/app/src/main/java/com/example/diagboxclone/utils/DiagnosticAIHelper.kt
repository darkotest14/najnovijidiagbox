package com.example.diagboxclone.utils

import com.example.diagboxclone.data.model.Dtc
import com.example.diagboxclone.data.model.Pid

class DiagnosticAIHelper {
    
    fun analyzeDtc(dtcs: List<Dtc>): List<DiagnosticSuggestion> {
        val suggestions = mutableListOf<DiagnosticSuggestion>()
        
        for (dtc in dtcs) {
            val suggestion = when {
                dtc.code.startsWith("P01") -> DiagnosticSuggestion(
                    dtc.code,
                    "Fuel and Air Metering System Issue",
                    "Check Mass Air Flow sensor, throttle body, and intake manifold for blockages",
                    severity = "Medium"
                )
                dtc.code.startsWith("P03") -> DiagnosticSuggestion(
                    dtc.code,
                    "Ignition System Issue",
                    "Check spark plugs, ignition coils, and ignition timing",
                    severity = "High"
                )
                dtc.code.startsWith("P04") -> DiagnosticSuggestion(
                    dtc.code,
                    "Emission Control System Issue",
                    "Check catalytic converter, oxygen sensors, and EVAP system",
                    severity = "Medium"
                )
                dtc.code.startsWith("P05") -> DiagnosticSuggestion(
                    dtc.code,
                    "Vehicle Speed, Idle Control, and Auxiliary Emission Controls Issue",
                    "Check thermostat, cooling system, and idle air control valve",
                    severity = "Low"
                )
                dtc.code.startsWith("P06") -> DiagnosticSuggestion(
                    dtc.code,
                    "Computer and Auxiliary Outputs Issue",
                    "Check ECU, wiring harnesses, and sensor connections",
                    severity = "High"
                )
                dtc.code.startsWith("P07") -> DiagnosticSuggestion(
                    dtc.code,
                    "Transmission System Issue",
                    "Check transmission fluid level and condition, solenoids, and clutch packs",
                    severity = "High"
                )
                else -> DiagnosticSuggestion(
                    dtc.code,
                    "General System Issue",
                    "Refer to service manual for specific diagnostic procedures",
                    severity = "Low"
                )
            }
            suggestions.add(suggestion)
        }
        
        return suggestions
    }
    
    fun analyzeLiveData(pidValues: Map<String, Any>): List<DiagnosticSuggestion> {
        val suggestions = mutableListOf<DiagnosticSuggestion>()
        
        // Example analysis - in a real implementation, this would be much more sophisticated
        pidValues.forEach { (pidId, value) ->
            when (pidId) {
                "010C" -> { // Engine RPM
                    val rpm = value.toString().toIntOrNull() ?: 0
                    if (rpm > 3000) {
                        suggestions.add(DiagnosticSuggestion(
                            pidId,
                            "High Engine RPM",
                            "Engine running at high RPM. Check for binding throttle or vacuum leaks",
                            severity = "Low"
                        ))
                    }
                }
                "010D" -> { // Vehicle Speed
                    val speed = value.toString().toIntOrNull() ?: 0
                    if (speed > 120) {
                        suggestions.add(DiagnosticSuggestion(
                            pidId,
                            "High Vehicle Speed",
                            "Vehicle traveling at high speed. Ensure safe driving conditions",
                            severity = "Info"
                        ))
                    }
                }
                "0105" -> { // Coolant Temperature
                    val temp = value.toString().toIntOrNull() ?: 0
                    if (temp > 105) {
                        suggestions.add(DiagnosticSuggestion(
                            pidId,
                            "High Coolant Temperature",
                            "Engine overheating. Check coolant level, radiator, and thermostat",
                            severity = "Critical"
                        ))
                    } else if (temp < 60) {
                        suggestions.add(DiagnosticSuggestion(
                            pidId,
                            "Low Coolant Temperature",
                            "Engine not reaching operating temperature. Check thermostat operation",
                            severity = "Low"
                        ))
                    }
                }
            }
        }
        
        return suggestions
    }
    
    fun getDpfRegenerationAdvice(): List<DiagnosticSuggestion> {
        return listOf(
            DiagnosticSuggestion(
                "DPF_REGEN",
                "DPF Regeneration in Progress",
                "Do not turn off the engine during regeneration. Keep vehicle in motion if possible.",
                severity = "Info"
            ),
            DiagnosticSuggestion(
                "DPF_REGEN",
                "DPF Regeneration Safety",
                "Ensure vehicle is in a well-ventilated area. Regeneration produces high temperatures.",
                severity = "Warning"
            )
        )
    }
    
    fun getEgrLearningAdvice(): List<DiagnosticSuggestion> {
        return listOf(
            DiagnosticSuggestion(
                "EGR_LEARN",
                "EGR Learning Process",
                "Keep engine at idle during learning process. Do not touch accelerator pedal.",
                severity = "Info"
            ),
            DiagnosticSuggestion(
                "EGR_LEARN",
                "EGR Learning Requirements",
                "Ensure engine is at normal operating temperature. Battery voltage should be stable.",
                severity = "Info"
            )
        )
    }
}

data class DiagnosticSuggestion(
    val code: String,
    val title: String,
    val advice: String,
    val severity: String // "Info", "Low", "Medium", "High", "Critical", "Warning"
)