package com.example.diagboxclone.data

import android.content.Context
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.BufferedReader

class AssetRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    fun loadPids(): List<PidDefinition> {
        val content = readAsset("pids.json")
        return json.decodeFromString(ListSerializer(PidDefinition.serializer()), content)
    }

    fun loadDtcs(): List<DtcDefinition> {
        val content = readAsset("dtcs.json")
        return json.decodeFromString(ListSerializer(DtcDefinition.serializer()), content)
    }

    fun filterForVehicle(
        pids: List<PidDefinition>,
        dtcs: List<DtcDefinition>,
        vehicle: String?,
        engine: String?,
        year: Int?
    ): Pair<List<PidDefinition>, List<DtcDefinition>> {
        return filterForVehicleStatic(pids, dtcs, vehicle, engine, year)
    }

    private fun readAsset(name: String): String {
        context.assets.open(name).use { input ->
            BufferedReader(input.reader()).use { reader ->
                return reader.readText()
            }
        }
    }

    companion object {
        fun filterForVehicleStatic(
            pids: List<PidDefinition>,
            dtcs: List<DtcDefinition>,
            vehicle: String?,
            engine: String?,
            year: Int?
        ): Pair<List<PidDefinition>, List<DtcDefinition>> {
            val pidFiltered = pids.filter { pid ->
                (vehicle == null || pid.vehicle == null || pid.vehicle == vehicle) &&
                (engine == null || pid.engine == null || pid.engine == engine) &&
                (year == null || ((pid.yearFrom == null || year >= pid.yearFrom) && (pid.yearTo == null || year <= pid.yearTo)))
            }
            val dtcFiltered = dtcs.filter { dtc ->
                (vehicle == null || dtc.vehicle == null || dtc.vehicle == vehicle) &&
                (engine == null || dtc.engine == null || dtc.engine == engine) &&
                (year == null || ((dtc.yearFrom == null || year >= dtc.yearFrom) && (dtc.yearTo == null || year <= dtc.yearTo)))
            }
            return pidFiltered to dtcFiltered
        }
    }
}