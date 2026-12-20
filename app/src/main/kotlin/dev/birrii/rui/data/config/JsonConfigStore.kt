package dev.birrii.rui.data.config

import dev.birrii.rui.domain.model.ConfigSchema
import dev.birrii.rui.domain.model.RuiConfig
import java.io.File
import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class JsonConfigStore(
    private val file: File,
    private val json: Json = defaultJson(),
) {
    fun load(): RuiConfigLoadResult {
        if (!file.exists()) {
            return RuiConfigLoadResult(config = RuiConfig(), recoveredFromError = false)
        }

        val text = try {
            file.readText()
        } catch (_: IOException) {
            return recover("unreadable-config")
        }

        return try {
            val decoded = json.decodeFromString(RuiConfig.serializer(), text)
            RuiConfigLoadResult(config = migrate(decoded), recoveredFromError = false)
        } catch (_: SerializationException) {
            recover("invalid-json")
        } catch (_: IllegalArgumentException) {
            recover("invalid-config")
        }
    }

    fun save(config: RuiConfig) {
        file.parentFile?.mkdirs()
        val normalized = config.copy(schemaVersion = ConfigSchema.CURRENT_VERSION)
        val payload = json.encodeToString(RuiConfig.serializer(), normalized)
        atomicWrite(file, payload)
    }

    fun loadOrCreate(): RuiConfig {
        val result = load()
        if (!file.exists() || result.recoveredFromError) {
            save(result.config)
        }
        return result.config
    }

    private fun recover(reason: String): RuiConfigLoadResult {
        val backup = File(file.parentFile, "${file.name}.$reason.bak")
        if (file.exists() && !backup.exists()) {
            runCatching { file.copyTo(backup, overwrite = false) }
        }
        return RuiConfigLoadResult(config = RuiConfig(), recoveredFromError = true)
    }

    private fun migrate(config: RuiConfig): RuiConfig {
        // Forward-compatible placeholder: unknown future fields are ignored by Json config;
        // older/newer schema versions are normalized to the current portable schema.
        return config.copy(schemaVersion = ConfigSchema.CURRENT_VERSION)
    }

    private fun atomicWrite(target: File, payload: String) {
        val parent = target.parentFile ?: error("Config file must have a parent directory")
        parent.mkdirs()
        val temp = File(parent, "${target.name}.tmp")
        temp.writeText(payload)
        if (!temp.renameTo(target)) {
            // Windows may fail atomic rename when target exists.
            if (target.exists() && !target.delete()) {
                temp.delete()
                throw IOException("Failed to replace config file")
            }
            if (!temp.renameTo(target)) {
                temp.delete()
                throw IOException("Failed to move config file into place")
            }
        }
    }

    companion object {
        fun defaultJson(): Json = Json {
            prettyPrint = true
            prettyPrintIndent = "  "
            encodeDefaults = true
            ignoreUnknownKeys = true
            isLenient = false
            explicitNulls = false
        }
    }
}

data class RuiConfigLoadResult(
    val config: RuiConfig,
    val recoveredFromError: Boolean,
)
