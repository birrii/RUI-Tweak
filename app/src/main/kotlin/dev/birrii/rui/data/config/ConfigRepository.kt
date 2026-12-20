package dev.birrii.rui.data.config

import android.content.Context
import dev.birrii.rui.domain.model.RuiConfig
import dev.birrii.rui.domain.model.ThemeMode
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConfigRepository(context: Context) {
    private val file = File(context.filesDir, "config/rui-config.json")
    private val store = JsonConfigStore(file)
    private val initialResult = store.load()
    private val canPersist: Boolean = !initialResult.unsupportedFutureSchema

    private val _state = MutableStateFlow(
        if (file.exists() || initialResult.recoveredFromError) {
            // load() already returned defaults on recover; only persist recovered old/invalid cases.
            if (initialResult.recoveredFromError && !initialResult.unsupportedFutureSchema) {
                store.save(initialResult.config)
            }
            initialResult.config
        } else {
            store.save(initialResult.config)
            initialResult.config
        }
    )
    val state: StateFlow<RuiConfig> = _state.asStateFlow()
    val isPersistAvailable: Boolean = canPersist

    fun load(): RuiConfig = _state.value

    fun save(config: RuiConfig) {
        _state.value = config
        if (canPersist) {
            store.save(config)
        }
    }

    fun updateTheme(mode: ThemeMode) {
        val current = _state.value
        save(current.copy(preferences = current.preferences.copy(themeMode = mode)))
    }

    fun configFile(): File = file
}
