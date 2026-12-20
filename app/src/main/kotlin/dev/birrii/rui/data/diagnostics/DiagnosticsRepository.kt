package dev.birrii.rui.data.diagnostics

import dev.birrii.rui.data.root.RootManager
import dev.birrii.rui.domain.diagnostics.DeviceInfo
import dev.birrii.rui.domain.diagnostics.DiagnosticsSnapshot
import dev.birrii.rui.domain.diagnostics.RootState
import dev.birrii.rui.domain.diagnostics.RootStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DiagnosticsRepository(
    private val deviceInfoProvider: DeviceInfoProvider,
    private val rootManager: RootManager,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val now: () -> Long = { System.currentTimeMillis() },
) {
    private val _snapshot = MutableStateFlow(DiagnosticsSnapshot())
    val snapshot: StateFlow<DiagnosticsSnapshot> = _snapshot.asStateFlow()

    private val refreshMutex = Mutex()

    init {
        scope.launch {
            rootManager.state.collectLatest { root ->
                _snapshot.value = _snapshot.value.copy(rootState = root)
            }
        }
        refreshDeviceInfo()
    }

    fun refreshDeviceInfo() {
        scope.launch {
            refreshMutex.withLock {
                _snapshot.value = _snapshot.value.copy(isRefreshing = true, lastError = null)
                val device = runCatching { deviceInfoProvider.collect() }
                _snapshot.value = device.fold(
                    onSuccess = { info ->
                        _snapshot.value.copy(
                            deviceInfo = info,
                            isRefreshing = false,
                            lastRefreshMillis = now(),
                            lastError = null,
                        )
                    },
                    onFailure = { err ->
                        _snapshot.value.copy(
                            isRefreshing = false,
                            lastRefreshMillis = now(),
                            lastError = err.message?.take(160) ?: "Diagnostics refresh failed.",
                        )
                    },
                )
            }
        }
    }

    fun requestRootAuthorization() {
        rootManager.requestAuthorization()
    }

    fun currentRootState(): RootState = _snapshot.value.rootState

    companion object {
        fun empty() = DiagnosticsSnapshot(
            deviceInfo = DeviceInfo(),
            rootState = RootState(status = RootStatus.NOT_CHECKED),
        )
    }
}
