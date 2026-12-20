package dev.birrii.rui.data.diagnostics

import dev.birrii.rui.domain.diagnostics.DeviceInfo
import dev.birrii.rui.domain.diagnostics.DiagnosticValue

class FakeDeviceInfoProvider(
    var result: Result<DeviceInfo> = Result.success(DeviceInfo()),
) : DeviceInfoProvider {
    var calls: Int = 0
        private set

    override suspend fun collect(): DeviceInfo {
        calls += 1
        return result.getOrThrow()
    }

    companion object {
        fun sampleDevice() = DeviceInfo(
            manufacturer = DiagnosticValue.Value("realme"),
            model = DiagnosticValue.Value("RMX0000"),
            deviceCodename = DiagnosticValue.Value("RE0000"),
            androidVersion = DiagnosticValue.Value("16"),
            apiLevel = DiagnosticValue.Value("36"),
            romFirmware = DiagnosticValue.Value("RMX0000_16.0.0.000(EX01)"),
            securityPatch = DiagnosticValue.Value("2026-11-01"),
            soc = DiagnosticValue.Value("Test SoC"),
            cpuArchitecture = DiagnosticValue.Value("arm64-v8a"),
            kernelVersion = DiagnosticValue.Value("6.1.0-test"),
            totalRam = DiagnosticValue.Value("8.00 GB"),
            availableRam = DiagnosticValue.Value("3.50 GB"),
            screenResolution = DiagnosticValue.Value("1080 x 2400"),
            screenDensity = DiagnosticValue.Value("480 dpi"),
            supportedRefreshRates = DiagnosticValue.Value("60 Hz, 120 Hz"),
            currentDisplayMode = DiagnosticValue.Value("1080x2400 @ 120 Hz"),
            selinuxStatus = DiagnosticValue.Value("Enforcing"),
        )
    }
}
