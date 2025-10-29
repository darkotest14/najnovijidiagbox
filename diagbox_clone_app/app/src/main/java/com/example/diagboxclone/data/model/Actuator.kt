package com.example.diagboxclone.data.model

data class Actuator(
    val id: String,
    val name: String,
    val command: String,
    val description: String? = null,
    val parameters: List<ActuatorParameter> = emptyList(),
    val safetyNotes: String? = null
)

data class ActuatorParameter(
    val name: String,
    val type: String,  // "boolean", "integer", "float", "enum"
    val minValue: Double? = null,
    val maxValue: Double? = null,
    val defaultValue: Any? = null,
    val enumValues: List<String> = emptyList()
)