package dev.birrii.rui.data.config

import dev.birrii.rui.domain.model.ConfigSchema
import dev.birrii.rui.domain.model.RuiConfig
import java.io.File
import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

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

        val unsupported = detectUnsupportedSchema(text)
        if (unsupported != null) {
            backup("unsupported-schema-v$unsupported")
            return RuiConfigLoadResult(
                config = RuiConfig(),
                recoveredFromError = true,
                unsupportedFutureSchema = true,
            )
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
        val normalized = normalize(config)
        val payload = json.encodeToString(RuiConfig.serializer(), normalized)
        atomicWrite(file, payload)
    }

    fun loadOrCreate(): RuiConfig {
        val result = load()
        if (!file.exists() || (result.recoveredFromError && !result.unsupportedFutureSchema)) {
            save(result.config)
        }
        return result.config
    }

    private fun detectUnsupportedSchema(text: String): Int? {
        val version = runCatching {
            json.parseToJsonElement(text).jsonObject["schemaVersion"]?.jsonPrimitive?.intOrNull
        }.getOrNull() ?: return null
        return version.takeIf { it > ConfigSchema.CURRENT_VERSION }
    }

    private fun recover(reason: String): RuiConfigLoadResult {
        backup(reason)
        return RuiConfigLoadResult(config = RuiConfig(), recoveredFromError = true)
    }

    private fun backup(reason: String) {
        val backup = File(file.parentFile, "${file.name}.$reason.bak")
        if (file.exists() && !backup.exists()) {
            runCatching { file.copyTo(backup, overwrite = false) }
        }
    }

    private fun migrate(config: RuiConfig): RuiConfig {
        val version = config.schemaVersion
        if (version <= 0) return normalize(config.copy(schemaVersion = ConfigSchema.CURRENT_VERSION))
        // v1 is current; future v1->v2 migrations go here. Unknown newer versions are blocked earlier.
        return normalize(config)
    }

    private fun normalize(config: RuiConfig): RuiConfig {
        val activeId = config.activeProfileId.ifBlank { "default" }
        val profiles = config.profiles.ifEmpty { listOf(dev.birrii.rui.domain.model.UserProfile()) }
        val ensuredActive = if (profiles.any { it.id == activeId }) activeId else profiles.first().id
        return config.copy(
            schemaVersion = ConfigSchema.CURRENT_VERSION,
            profiles = profiles,
            activeProfileId = ensuredActive,
        )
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
    val unsupportedFutureSchema: Boolean = false,
)
