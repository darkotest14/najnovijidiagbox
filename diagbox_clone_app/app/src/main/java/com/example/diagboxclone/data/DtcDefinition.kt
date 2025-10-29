package com.example.diagboxclone.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DtcDefinition(
    @SerialName("code") val code: String,
    @SerialName("description") val description: String,
    @SerialName("source") val source: String? = null,
    // Optional fields for better mapping and filtering
    @SerialName("system") val system: String? = null,
    @SerialName("severity") val severity: String? = null,
    @SerialName("vehicle") val vehicle: String? = null,
    @SerialName("engine") val engine: String? = null,
    @SerialName("year_from") val yearFrom: Int? = null,
    @SerialName("year_to") val yearTo: Int? = null
)
