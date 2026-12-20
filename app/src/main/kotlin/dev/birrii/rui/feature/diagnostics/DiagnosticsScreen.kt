package dev.birrii.rui.feature.diagnostics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.birrii.rui.domain.diagnostics.DiagnosticsSnapshot
import dev.birrii.rui.domain.diagnostics.RootStatus
import dev.birrii.rui.domain.diagnostics.orUnavailable
import dev.birrii.rui.ui.components.InfoCard
import dev.birrii.rui.ui.components.InfoRow
import dev.birrii.rui.ui.components.SectionLabel
import dev.birrii.rui.ui.components.StatusPill
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun DiagnosticsScreen(
    diagnostics: DiagnosticsSnapshot,
    onRefresh: () -> Unit,
    onRequestRootAuthorization: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val device = diagnostics.deviceInfo
    val root = diagnostics.rootState

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            InfoCard(
                title = "Diagnostics",
                subtitle = "Read-only snapshot. No system changes are performed.",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(
                        text = if (diagnostics.isRefreshing) "Refreshing" else "Ready",
                        color = if (diagnostics.isRefreshing) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                if (diagnostics.lastError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = diagnostics.lastError,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRefresh,
                    enabled = !diagnostics.isRefreshing,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = if (diagnostics.isRefreshing) "Refreshing..." else "Refresh diagnostics")
                }
            }
        }

        item { SectionLabel("Device & firmware") }
        item {
            InfoCard(title = "Device") {
                InfoRow("Manufacturer", device.manufacturer.orUnavailable())
                InfoRow("Model", device.model.orUnavailable())
                InfoRow("Codename", device.deviceCodename.orUnavailable())
                InfoRow("SoC", device.soc.orUnavailable())
                InfoRow("CPU / ABI", device.cpuArchitecture.orUnavailable())
            }
        }
        item {
            InfoCard(title = "Firmware") {
                InfoRow("Android", device.androidVersion.orUnavailable())
                InfoRow("API level", device.apiLevel.orUnavailable())
                InfoRow("ROM / firmware", device.romFirmware.orUnavailable())
                InfoRow("Security patch", device.securityPatch.orUnavailable())
                InfoRow("Kernel", device.kernelVersion.orUnavailable())
            }
        }

        item { SectionLabel("Root environment") }
        item {
            InfoCard(title = "Root status") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(text = root.label(), color = root.status.color())
                }
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow("Authorization", root.label())
                InfoRow("Detail", root.detail ?: root.status.defaultDetail())
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRequestRootAuthorization,
                    enabled = !root.isChecking,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = if (root.status == RootStatus.NOT_CHECKED) "Check root access" else "Recheck root access")
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Root checks are read-only and run only when requested.",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        item { SectionLabel("Display capabilities") }
        item {
            InfoCard(title = "Display") {
                InfoRow("Resolution", device.screenResolution.orUnavailable())
                InfoRow("Density", device.screenDensity.orUnavailable())
                InfoRow("Supported refresh rates", device.supportedRefreshRates.orUnavailable())
                InfoRow("Current mode", device.currentDisplayMode.orUnavailable())
            }
        }

        item { SectionLabel("Compatibility") }
        item {
            InfoCard(title = "Compatibility gate") {
                InfoRow("Device match", "Not evaluated")
                InfoRow("Feature eligibility", "Not evaluated")
                InfoRow("External conflicts", "Not evaluated")
                Text(
                    text = "Compatibility is evidence-gated. This screen does not claim support.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        item { SectionLabel("System information") }
        item {
            InfoCard(title = "Runtime & memory") {
                InfoRow("Total RAM", device.totalRam.orUnavailable())
                InfoRow("Available RAM", device.availableRam.orUnavailable())
                InfoRow("SELinux", device.selinuxStatus.orUnavailable())
            }
        }
    }
}

private fun RootStatus.defaultDetail(): String = when (this) {
    RootStatus.NOT_CHECKED -> "No root check has been performed."
    RootStatus.CHECKING -> "Waiting for root authorization result."
    RootStatus.ROOT_UNAVAILABLE -> "No root binary/shell was detected."
    RootStatus.PERMISSION_DENIED -> "Permission was denied by the user or manager."
    RootStatus.ROOT_GRANTED -> "Authorized root shell confirmed."
    RootStatus.TIMEOUT -> "The root check timed out."
    RootStatus.ERROR -> "The root check failed."
}

@Composable
private fun RootStatus.color() = when (this) {
    RootStatus.ROOT_GRANTED -> MiuixTheme.colorScheme.primary
    RootStatus.CHECKING -> MiuixTheme.colorScheme.primary
    RootStatus.PERMISSION_DENIED, RootStatus.TIMEOUT, RootStatus.ERROR -> MiuixTheme.colorScheme.onSurfaceVariantSummary
    RootStatus.ROOT_UNAVAILABLE, RootStatus.NOT_CHECKED -> MiuixTheme.colorScheme.onSurfaceVariantSummary
}
