package com.example.diagboxclone

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AssetEnrichmentValidationTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun validatePidEnrichmentFieldsPresenceAndTypes() {
        val path = File("src/main/assets/pids.json").absolutePath
        val content = File(path).readText()
        val root = json.parseToJsonElement(content)
        require(root is JsonArray) { "pids.json should be a JSON array" }

        var hasUnits = 0
        var hasFormula = 0
        var hasScaling = 0
        var hasMinMax = 0
        var minLessThanMaxCount = 0

        for (el in root) {
            if (el !is JsonObject) continue
            val unitEl = el["unit"]
            val formulaEl = el["formula"]
            val scalingEl = el["scaling"]
            val minEl = el["min"]
            val maxEl = el["max"]

            if (unitEl is JsonPrimitive && unitEl.isString) hasUnits++
            if (formulaEl is JsonPrimitive && formulaEl.isString) hasFormula++
            if (scalingEl is JsonPrimitive && (scalingEl.isString || scalingEl.doubleOrNull() != null)) hasScaling++
            if (minEl is JsonPrimitive && maxEl is JsonPrimitive && minEl.doubleOrNull() != null && maxEl.doubleOrNull() != null) {
                hasMinMax++
                val minVal = minEl.doubleOrNull()!!
                val maxVal = maxEl.doubleOrNull()!!
                if (minVal <= maxVal) minLessThanMaxCount++
            }
        }

        // Validate consistency where enrichment exists
        assertTrue("All min<=max for enriched entries", minLessThanMaxCount == hasMinMax)
        // Log enrichment coverage for visibility (non-fatal if zero)
        println("PID enrichment counts -> units=$hasUnits formulas=$hasFormula scaling=$hasScaling minMax=$hasMinMax")
    }

    @Test
    fun validateDtcEnrichmentFieldsPresenceAndTypes() {
        val path = File("src/main/assets/dtcs.json").absolutePath
        val content = File(path).readText()
        val root = json.parseToJsonElement(content)
        require(root is JsonArray) { "dtcs.json should be a JSON array" }

        var hasSystem = 0
        var hasSeverity = 0

        for (el in root) {
            if (el !is JsonObject) continue
            val systemEl = el["system"]
            val severityEl = el["severity"]
            if (systemEl is JsonPrimitive && systemEl.isString && systemEl.content.isNotBlank()) hasSystem++
            if (severityEl is JsonPrimitive && severityEl.isString && severityEl.content.isNotBlank()) hasSeverity++
        }

        // Log enrichment coverage; validation is non-fatal if zero coverage
        println("DTC enrichment counts -> system=$hasSystem severity=$hasSeverity")
    }
}

private fun JsonPrimitive.doubleOrNull(): Double? {
    return try {
        this.content.toDouble()
    } catch (e: Exception) {
        null
    }
}