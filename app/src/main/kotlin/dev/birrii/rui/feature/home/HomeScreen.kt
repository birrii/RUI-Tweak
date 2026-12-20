package dev.birrii.rui.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.birrii.rui.core.AppIdentity
import dev.birrii.rui.domain.diagnostics.DiagnosticsSnapshot
import dev.birrii.rui.domain.diagnostics.RootStatus
import dev.birrii.rui.domain.diagnostics.orUnavailable
import dev.birrii.rui.domain.model.RuiConfig
import dev.birrii.rui.ui.components.InfoCard
import dev.birrii.rui.ui.components.InfoRow
import dev.birrii.rui.ui.components.SectionLabel
import dev.birrii.rui.ui.components.StatusPill
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun HomeScreen(
    config: RuiConfig,
    diagnostics: DiagnosticsSnapshot,
    onRequestRootAuthorization: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profileName = config.profiles.firstOrNull { it.id == config.activeProfileId }?.name
        ?: config.profiles.firstOrNull()?.name ?: "Default"
    val root = diagnostics.rootState
    val device = diagnostics.deviceInfo

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            InfoCard(
                title = "Root access",
                subtitle = "KernelSU authorization is explicit and read-only in Phase 2C.",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(text = root.label(), color = root.status.color())
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = root.detail ?: root.status.description(),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRequestRootAuthorization,
                    enabled = !root.isChecking,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(text = if (root.status == RootStatus.NOT_CHECKED) "Check root access" else "Recheck root access")
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Read-only check. No automatic retry on denial.",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        item {
            InfoCard(title = "Device snapshot", subtitle = "Non-privileged diagnostics. No system changes.") {
                InfoRow("Manufacturer", device.manufacturer.orUnavailable())
                InfoRow("Model", device.model.orUnavailable())
                InfoRow("Codename", device.deviceCodename.orUnavailable())
                InfoRow("Android", "${device.androidVersion.orUnavailable()} (API ${device.apiLevel.orUnavailable()})")
                InfoRow("Firmware", device.romFirmware.orUnavailable())
                if (diagnostics.isRefreshing) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Refreshing diagnostics...",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }

        item { SectionLabel("Configuration") }
        item {
            InfoCard(title = "Profile & app", subtitle = "Local config only. No privileged actions.") {
                InfoRow("Active profile", profileName)
                InfoRow("Profiles", config.profiles.size.toString())
                InfoRow("Schema version", config.schemaVersion.toString())
                InfoRow("App version", AppIdentity.VERSION_NAME)
            }
        }
    }
}

private fun RootStatus.description(): String = when (this) {
    RootStatus.NOT_CHECKED -> "No root check has been performed."
    RootStatus.CHECKING -> "Checking root authorization."
    RootStatus.ROOT_UNAVAILABLE -> "No root shell was detected."
    RootStatus.PERMISSION_DENIED -> "Root request was denied or not granted."
    RootStatus.ROOT_GRANTED -> "Root shell is authorized."
    RootStatus.TIMEOUT -> "Root check did not complete in time."
    RootStatus.ERROR -> "Root check failed."
}

@Composable
private fun RootStatus.color() = when (this) {
    RootStatus.ROOT_GRANTED -> MiuixTheme.colorScheme.primary
    RootStatus.CHECKING -> MiuixTheme.colorScheme.primary
    RootStatus.PERMISSION_DENIED, RootStatus.TIMEOUT, RootStatus.ERROR -> MiuixTheme.colorScheme.onSurfaceVariantSummary
    RootStatus.ROOT_UNAVAILABLE, RootStatus.NOT_CHECKED -> MiuixTheme.colorScheme.onSurfaceVariantSummary
}


