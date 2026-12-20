package dev.birrii.rui.data.diagnostics

import dev.birrii.rui.domain.diagnostics.DeviceInfo

interface DeviceInfoProvider {
    suspend fun collect(): DeviceInfo
}
