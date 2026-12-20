package dev.birrii.rui.data.root

import dev.birrii.rui.domain.diagnostics.RootState
import kotlinx.coroutines.flow.StateFlow

interface RootManager {
    val state: StateFlow<RootState>
    fun requestAuthorization()
}
