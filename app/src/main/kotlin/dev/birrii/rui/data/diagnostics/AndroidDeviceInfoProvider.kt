package dev.birrii.rui.data.diagnostics

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.SystemClock
import android.view.Display
import dev.birrii.rui.domain.diagnostics.DeviceInfo
import dev.birrii.rui.domain.diagnostics.DiagnosticValue
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidDeviceInfoProvider(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : DeviceInfoProvider {

    override suspend fun collect(): DeviceInfo = withContext(ioDispatcher) {
        val displayInfo = readDisplayInfo()
        DeviceInfo(
            manufacturer = valueOrUnavailable(Build.MANUFACTURER),
            model = valueOrUnavailable(Build.MODEL),
            deviceCodename = valueOrUnavailable(Build.DEVICE),
            androidVersion = valueOrUnavailable(Build.VERSION.RELEASE),
            apiLevel = DiagnosticValue.Value(Build.VERSION.SDK_INT.toString()),
            romFirmware = romFirmware(),
            securityPatch = valueOrUnavailable(Build.VERSION.SECURITY_PATCH),
            soc = soc(),
            cpuArchitecture = cpuArchitecture(),
            kernelVersion = kernelVersion(),
            totalRam = ram { it.totalMem },
            availableRam = ram { it.availMem },
            screenResolution = displayInfo.resolution,
            screenDensity = displayInfo.density,
            supportedRefreshRates = displayInfo.supportedRefreshRates,
            currentDisplayMode = displayInfo.currentMode,
            selinuxStatus = selinuxStatus(),
        )
    }

    private fun romFirmware(): DiagnosticValue<String> {
        val display = Build.DISPLAY?.trim().orEmpty()
        val incremental = Build.VERSION.INCREMENTAL?.trim().orEmpty()
        val value = when {
            display.isNotBlank() && incremental.isNotBlank() && display != incremental -> "$display ($incremental)"
            display.isNotBlank() -> display
            incremental.isNotBlank() -> incremental
            else -> ""
        }
        return valueOrUnavailable(value)
    }

    private fun soc(): DiagnosticValue<String> {
        val manufacturer = runCatching { Build.SOC_MANUFACTURER }.getOrNull()?.trim().orEmpty()
        val model = runCatching { Build.SOC_MODEL }.getOrNull()?.trim().orEmpty()
        val combined = listOf(manufacturer, model).filter { it.isNotBlank() && it.lowercase() != "unknown" }.joinToString(" ")
        if (combined.isNotBlank()) return DiagnosticValue.Value(combined)
        val hardware = Build.HARDWARE?.trim().orEmpty()
        return if (hardware.isNotBlank() && hardware.lowercase() != "unknown") {
            DiagnosticValue.Value(hardware)
        } else {
            DiagnosticValue.Unavailable
        }
    }

    private fun cpuArchitecture(): DiagnosticValue<String> {
        val abis = Build.SUPPORTED_ABIS?.filter { it.isNotBlank() }.orEmpty()
        return if (abis.isEmpty()) DiagnosticValue.Unavailable else DiagnosticValue.Value(abis.joinToString(", "))
    }

    private fun kernelVersion(): DiagnosticValue<String> {
        val osVersion = System.getProperty("os.version")?.trim().orEmpty()
        if (osVersion.isNotBlank()) return DiagnosticValue.Value(osVersion)
        return try {
            val proc = File("/proc/version").takeIf { it.canRead() }?.readText()?.trim().orEmpty()
            valueOrUnavailable(proc)
        } catch (_: Throwable) {
            DiagnosticValue.Unavailable
        }
    }

    private fun ram(selector: (ActivityManager.MemoryInfo) -> Long): DiagnosticValue<String> {
        return try {
            val am = context.getSystemService(ActivityManager::class.java) ?: return DiagnosticValue.Unavailable
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val bytes = selector(info)
            if (bytes <= 0L) DiagnosticValue.Unavailable else DiagnosticValue.Value(formatBytes(bytes))
        } catch (_: Throwable) {
            DiagnosticValue.Unavailable
        }
    }

    private fun selinuxStatus(): DiagnosticValue<String> {
        return try {
            val enforce = File("/sys/fs/selinux/enforce")
            if (!enforce.exists() || !enforce.canRead()) return DiagnosticValue.Unavailable
            when (enforce.readText().trim()) {
                "1" -> DiagnosticValue.Value("Enforcing")
                "0" -> DiagnosticValue.Value("Permissive")
                else -> DiagnosticValue.Unavailable
            }
        } catch (_: Throwable) {
            DiagnosticValue.Unavailable
        }
    }

    private fun readDisplayInfo(): DisplayInfo {
        return try {
            val dm = context.getSystemService(DisplayManager::class.java)
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            if (display == null) {
                val metrics = context.resources.displayMetrics
                return DisplayInfo(
                    resolution = DiagnosticValue.Value("${metrics.widthPixels} x ${metrics.heightPixels}"),
                    density = DiagnosticValue.Value("${metrics.densityDpi} dpi"),
                    supportedRefreshRates = DiagnosticValue.Unavailable,
                    currentMode = DiagnosticValue.Unavailable,
                )
            }

            val mode = display.mode
            val supported = display.supportedModes
                ?.map { it.refreshRate }
                ?.distinct()
                ?.sorted()
                ?.map { formatHz(it) }
                .orEmpty()

            val metrics = context.resources.displayMetrics
            val width = mode?.physicalWidth?.takeIf { it > 0 } ?: metrics.widthPixels
            val height = mode?.physicalHeight?.takeIf { it > 0 } ?: metrics.heightPixels

            DisplayInfo(
                resolution = DiagnosticValue.Value("$width x $height"),
                density = DiagnosticValue.Value("${metrics.densityDpi} dpi"),
                supportedRefreshRates = if (supported.isEmpty()) DiagnosticValue.Unavailable else DiagnosticValue.Value(supported.joinToString(", ")),
                currentMode = if (mode == null) DiagnosticValue.Unavailable else DiagnosticValue.Value("${width}x${height} @ ${formatHz(mode.refreshRate)}"),
            )
        } catch (_: Throwable) {
            DisplayInfo(
                resolution = DiagnosticValue.Unavailable,
                density = DiagnosticValue.Unavailable,
                supportedRefreshRates = DiagnosticValue.Unavailable,
                currentMode = DiagnosticValue.Unavailable,
            )
        }
    }

    private fun formatHz(rate: Float): String {
        val rounded = (rate * 100).roundToInt() / 100f
        return if (rounded % 1f == 0f) "${rounded.toInt()} Hz" else "$rounded Hz"
    }

    private fun formatBytes(bytes: Long): String {
        val gb = bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
        return String.format(java.util.Locale.US, "%.2f GB", gb)
    }

    private fun valueOrUnavailable(raw: String?): DiagnosticValue<String> {
        val value = raw?.trim().orEmpty()
        return if (value.isBlank() || value.equals("unknown", ignoreCase = true)) {
            DiagnosticValue.Unavailable
        } else {
            DiagnosticValue.Value(value)
        }
    }

    private data class DisplayInfo(
        val resolution: DiagnosticValue<String>,
        val density: DiagnosticValue<String>,
        val supportedRefreshRates: DiagnosticValue<String>,
        val currentMode: DiagnosticValue<String>,
    )
}
