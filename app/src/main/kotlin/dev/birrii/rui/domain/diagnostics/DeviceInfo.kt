package dev.birrii.rui.domain.diagnostics

data class DeviceInfo(
    val manufacturer: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val model: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val deviceCodename: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val androidVersion: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val apiLevel: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val romFirmware: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val securityPatch: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val soc: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val cpuArchitecture: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val kernelVersion: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val totalRam: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val availableRam: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val screenResolution: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val screenDensity: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val supportedRefreshRates: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val currentDisplayMode: DiagnosticValue<String> = DiagnosticValue.Unavailable,
    val selinuxStatus: DiagnosticValue<String> = DiagnosticValue.Unavailable,
)

data class DiagnosticsSnapshot(
    val deviceInfo: DeviceInfo = DeviceInfo(),
    val rootState: RootState = RootState(),
    val isRefreshing: Boolean = false,
    val lastRefreshMillis: Long? = null,
    val lastError: String? = null,
)
