package com.example.diagboxclone.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssetRepositoryFilterTest {
    @Test
    fun filtersByVehicleEngineAndYearRangesForPeugeot307Variants() {
        val pids = listOf(
            PidDefinition("010C", "Engine RPM", vehicle = "peugeot_307", engine = "EW10", yearFrom = 2001, yearTo = 2007),
            PidDefinition("010D", "Vehicle Speed", vehicle = "peugeot_307", engine = "TU5JP4", yearFrom = 2001, yearTo = 2007),
            PidDefinition("018F", "Fuel Rail Pressure", vehicle = "peugeot_307", engine = "DW10", yearFrom = 2001, yearTo = 2007),
            PidDefinition("012F", "Fuel Level", vehicle = null, engine = null, yearFrom = null, yearTo = null)
        )
        val dtcs = listOf(
            DtcDefinition("P0420", "Catalyst Efficiency", vehicle = "peugeot_307", engine = "EW10", yearFrom = 2001, yearTo = 2007),
            DtcDefinition("P0100", "MAF Circuit", vehicle = "peugeot_307", engine = "DW10", yearFrom = 2001, yearTo = 2007),
            DtcDefinition("P0300", "Random Misfire", vehicle = null, engine = null, yearFrom = null, yearTo = null)
        )

        // Filter for 2004 Peugeot 307 EW10 (2.0L petrol)
        val (pidsEw, dtcsEw) = AssetRepository.filterForVehicleStatic(pids, dtcs, vehicle = "peugeot_307", engine = "EW10", year = 2004)
        assertTrue(pidsEw.any { it.id == "010C" })
        assertTrue(pidsEw.any { it.id == "012F" }) // generic
        assertEquals(false, pidsEw.any { it.id == "018F" })
        assertTrue(dtcsEw.any { it.code == "P0420" })
        assertTrue(dtcsEw.any { it.code == "P0300" }) // generic
        assertEquals(false, dtcsEw.any { it.code == "P0100" })

        // Filter for 2006 Peugeot 307 DW10 (2.0 HDi diesel)
        val (pidsDw, dtcsDw) = AssetRepository.filterForVehicleStatic(pids, dtcs, vehicle = "peugeot_307", engine = "DW10", year = 2006)
        assertTrue(pidsDw.any { it.id == "018F" })
        assertTrue(pidsDw.any { it.id == "012F" })
        assertEquals(false, pidsDw.any { it.id == "010C" }) // EW10-only
        assertTrue(dtcsDw.any { it.code == "P0100" })
        assertTrue(dtcsDw.any { it.code == "P0300" })
        assertEquals(false, dtcsDw.any { it.code == "P0420" })

        // Year outside range should be excluded
        val (pidsOld, dtcsOld) = AssetRepository.filterForVehicleStatic(pids, dtcs, vehicle = "peugeot_307", engine = "EW10", year = 1999)
        assertEquals(false, pidsOld.any { it.id == "010C" })
        assertEquals(false, dtcsOld.any { it.code == "P0420" })
    }
}
