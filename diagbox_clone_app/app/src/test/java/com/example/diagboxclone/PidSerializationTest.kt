package com.example.diagboxclone

import com.example.diagboxclone.data.PidDefinition
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PidSerializationTest {
    @Test
    fun parsesSamplePids() {
        val path = File("src/test/resources/sample_pids.json").absolutePath
        val content = File(path).readText()
        val json = Json { ignoreUnknownKeys = true }
        val pids = json.decodeFromString(ListSerializer(PidDefinition.serializer()), content)
        assertEquals(2, pids.size)
        assertTrue(pids.any { it.id == "010C" && it.name.contains("RPM") })
    }
}
