package dev.birrii.rui.data.config

import dev.birrii.rui.domain.model.AppPreferences
import dev.birrii.rui.domain.model.ConfigSchema
import dev.birrii.rui.domain.model.RuiConfig
import dev.birrii.rui.domain.model.ThemeMode
import java.io.File
import kotlin.io.path.createTempDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonConfigStoreTest {
    @Test
    fun saveAndLoad_roundTripsPortableConfig() {
        val dir = createTempDirectory(prefix = "rui-config").toFile()
        val file = File(dir, "config/rui-config.json")
        val store = JsonConfigStore(file)
        val config = RuiConfig(
            preferences = AppPreferences(
                themeMode = ThemeMode.DARK,
                diagnosticsConsent = true,
                lastSeenBuildFingerprint = "RMX3943EX_11.A.00",
            ),
        )

        store.save(config)
        val loaded = store.load()

        assertFalse(loaded.recoveredFromError)
        assertEquals(ConfigSchema.CURRENT_VERSION, loaded.config.schemaVersion)
        assertEquals(config.preferences, loaded.config.preferences)
        assertEquals(config.profiles, loaded.config.profiles)
    }

    @Test
    fun load_invalidJsonFallsBackAndBacksUpFile() {
        val dir = createTempDirectory(prefix = "rui-config").toFile()
        val file = File(dir, "config/rui-config.json")
        val parent = checkNotNull(file.parentFile)
        parent.mkdirs()
        file.writeText("{not valid json")

        val loaded = JsonConfigStore(file).load()

        assertTrue(loaded.recoveredFromError)
        assertEquals(RuiConfig(), loaded.config)
        assertTrue(File(parent, "rui-config.json.invalid-json.bak").exists())
    }

    @Test
    fun load_unknownFieldsAreIgnored() {
        val dir = createTempDirectory(prefix = "rui-config").toFile()
        val file = File(dir, "config/rui-config.json")
        val parent = checkNotNull(file.parentFile)
        parent.mkdirs()
        file.writeText(
            """
            {
              "schemaVersion": 1,
              "preferences": {
                "themeMode": "LIGHT",
                "diagnosticsConsent": false,
                "lastSeenBuildFingerprint": null,
                "futureFlag": true
              },
              "profiles": [
                { "id": "default", "name": "Default", "extra": "x" }
              ],
              "deviceState": {
                "baselines": { "k": "v" },
                "applied": {},
                "journal": ["boot"]
              },
              "futureTopLevel": { "x": 1 }
            }
            """.trimIndent(),
        )

        val loaded = JsonConfigStore(file).load()

        assertFalse(loaded.recoveredFromError)
        assertEquals(ConfigSchema.CURRENT_VERSION, loaded.config.schemaVersion)
        assertEquals(ThemeMode.LIGHT, loaded.config.preferences.themeMode)
        assertEquals("v", loaded.config.deviceState.baselines["k"])
    }

    @Test
    fun load_unsupportedFutureSchemaDoesNotDowngradeOriginalFile() {
        val dir = createTempDirectory(prefix = "rui-config").toFile()
        val file = File(dir, "config/rui-config.json")
        val parent = checkNotNull(file.parentFile)
        parent.mkdirs()
        val future = """
            {
              "schemaVersion": 999,
              "preferences": { "themeMode": "DARK" }
            }
        """.trimIndent()
        file.writeText(future)

        val store = JsonConfigStore(file)
        val loaded = store.load()

        assertTrue(loaded.recoveredFromError)
        assertTrue(loaded.unsupportedFutureSchema)
        assertEquals(RuiConfig(), loaded.config)
        // Original file must remain untouched (no silent downgrade).
        assertEquals(future, file.readText())
        assertTrue(File(parent, "rui-config.json.unsupported-schema-v999.bak").exists())
    }

    @Test
    fun loadOrCreate_doesNotOverwriteUnsupportedFutureSchema() {
        val dir = createTempDirectory(prefix = "rui-config").toFile()
        val file = File(dir, "config/rui-config.json")
        val parent = checkNotNull(file.parentFile)
        parent.mkdirs()
        val future = "{\n  \"schemaVersion\": 999,\n  \"preferences\": { \"themeMode\": \"DARK\" }\n}"
        file.writeText(future)

        val store = JsonConfigStore(file)
        val loaded = store.loadOrCreate()

        assertEquals(RuiConfig(), loaded)
        assertEquals(future, file.readText())
    }
}
