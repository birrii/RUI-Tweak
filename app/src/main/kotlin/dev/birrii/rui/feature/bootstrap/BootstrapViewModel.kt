package dev.birrii.rui.feature.bootstrap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import dev.birrii.rui.core.AppIdentity
import dev.birrii.rui.data.config.ConfigRepository
import dev.birrii.rui.domain.model.RuiConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BootstrapUiState(
    val appName: String = AppIdentity.APP_NAME,
    val versionName: String = AppIdentity.VERSION_NAME,
    val configLoaded: Boolean = false,
    val schemaVersion: Int = 0,
    val profileCount: Int = 0,
    val themeMode: String = "",
)

class BootstrapViewModel(
    private val configRepository: ConfigRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BootstrapUiState())
    val uiState: StateFlow<BootstrapUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val config: RuiConfig = configRepository.load()
        _uiState.value = BootstrapUiState(
            configLoaded = true,
            schemaVersion = config.schemaVersion,
            profileCount = config.profiles.size,
            themeMode = config.preferences.themeMode.name,
        )
    }

    class Factory(
        private val configRepository: ConfigRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BootstrapViewModel(configRepository) as T
        }
    }
}
