package dev.birrii.rui.data.root

import dev.birrii.rui.domain.diagnostics.RootState
import dev.birrii.rui.domain.diagnostics.RootStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeRootManager(initial: RootState = RootState()) : RootManager {
    private val _state = MutableStateFlow(initial)
    override val state: StateFlow<RootState> = _state.asStateFlow()

    var requestCount: Int = 0
        private set

    var nextResult: RootState = RootState(status = RootStatus.ROOT_UNAVAILABLE)

    override fun requestAuthorization() {
        requestCount += 1
        _state.value = RootState(status = RootStatus.CHECKING)
        _state.value = nextResult
    }

    fun emit(state: RootState) {
        _state.value = state
    }
}
