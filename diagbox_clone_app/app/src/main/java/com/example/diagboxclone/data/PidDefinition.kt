package com.example.diagboxclone.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PidDefinition(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("source") val source: String? = null,
    // Optional fields to support filtering by vehicle/engine/model year in future
    @SerialName("vehicle") val vehicle: String? = null,
    @SerialName("engine") val engine: String? = null,
    @SerialName("year_from") val yearFrom: Int? = null,
    @SerialName("year_to") val yearTo: Int? = null
)
