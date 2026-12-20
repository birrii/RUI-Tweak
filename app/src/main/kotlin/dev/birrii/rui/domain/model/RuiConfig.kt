package dev.birrii.rui.domain.model

import kotlinx.serialization.Serializable

enum class ConfigSchema {
    ;

    companion object {
        const val CURRENT_VERSION = 1
    }
}

@Serializable
data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val diagnosticsConsent: Boolean = false,
    val lastSeenBuildFingerprint: String? = null,
)

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
data class UserProfile(
    val id: String = "default",
    val name: String = "Default",
)

@Serializable
data class RuiConfig(
    val schemaVersion: Int = ConfigSchema.CURRENT_VERSION,
    val preferences: AppPreferences = AppPreferences(),
    val profiles: List<UserProfile> = listOf(UserProfile()),
    val activeProfileId: String = "default",
    // Device-bound baselines/applied-state/transaction journals are intentionally separate
    // and must never be auto-imported or executed.
    val deviceState: DeviceState = DeviceState(),
)

@Serializable
data class DeviceState(
    val baselines: Map<String, String> = emptyMap(),
    val applied: Map<String, String> = emptyMap(),
    val journal: List<String> = emptyList(),
)
