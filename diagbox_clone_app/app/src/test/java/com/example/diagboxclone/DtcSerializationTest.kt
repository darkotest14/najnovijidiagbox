package com.example.diagboxclone

import com.example.diagboxclone.data.DtcDefinition
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DtcSerializationTest {
    @Test
    fun parsesSampleDtcs() {
        val path = File("src/test/resources/sample_dtcs.json").absolutePath
        val content = File(path).readText()
        val json = Json { ignoreUnknownKeys = true }
        val dtcs = json.decodeFromString(ListSerializer(DtcDefinition.serializer()), content)
        assertEquals(2, dtcs.size)
        assertTrue(dtcs.any { it.code == "P0420" })
    }
}
