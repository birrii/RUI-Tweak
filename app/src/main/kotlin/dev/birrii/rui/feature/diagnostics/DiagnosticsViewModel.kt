package dev.birrii.rui.feature.diagnostics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.birrii.rui.data.diagnostics.DiagnosticsRepository
import dev.birrii.rui.domain.diagnostics.DiagnosticsSnapshot
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DiagnosticsViewModel(
    private val repository: DiagnosticsRepository,
) : ViewModel() {

    val uiState: StateFlow<DiagnosticsSnapshot> = repository.snapshot
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.snapshot.value)

    fun refresh() {
        repository.refreshDeviceInfo()
    }

    fun requestRootAuthorization() {
        repository.requestRootAuthorization()
    }

    class Factory(private val repository: DiagnosticsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(DiagnosticsViewModel::class.java))
            return DiagnosticsViewModel(repository) as T
        }
    }
}
