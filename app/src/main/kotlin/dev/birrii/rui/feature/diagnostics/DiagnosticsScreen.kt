package dev.birrii.rui.feature.diagnostics

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.birrii.rui.ui.components.InfoCard
import dev.birrii.rui.ui.components.InfoRow
import dev.birrii.rui.ui.components.SectionLabel
import dev.birrii.rui.ui.components.StatusPill
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun DiagnosticsScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            InfoCard(
                title = "Diagnostics",
                subtitle = "Read-only foundation. Root-aware and deep checks arrive in Phase 2C.",
            ) {
                StatusPill(text = "Limited non-privileged snapshot", color = MiuixTheme.colorScheme.primary)
            }
        }

        item { SectionLabel("Device & firmware") }
        item {
            InfoCard(title = "Device") {
                InfoRow("Manufacturer", Build.MANUFACTURER.ifBlank { "Unavailable" })
                InfoRow("Brand", Build.BRAND.ifBlank { "Unavailable" })
                InfoRow("Model", Build.MODEL.ifBlank { "Unavailable" })
                InfoRow("Device", Build.DEVICE.ifBlank { "Unavailable" })
                InfoRow("Product", Build.PRODUCT.ifBlank { "Unavailable" })
            }
        }
        item {
            InfoCard(title = "Firmware") {
                InfoRow("Android release", Build.VERSION.RELEASE ?: "Unavailable")
                InfoRow("SDK / API", Build.VERSION.SDK_INT.toString())
                InfoRow("Security patch", Build.VERSION.SECURITY_PATCH ?: "Unavailable")
                InfoRow("Build display", Build.DISPLAY ?: "Unavailable")
                InfoRow("Fingerprint", Build.FINGERPRINT ?: "Unavailable")
            }
        }

        item { SectionLabel("Root environment") }
        item {
            InfoCard(title = "Root status") {
                InfoRow("KernelSU / su", "Not checked")
                InfoRow("Authorization", "Not requested")
                InfoRow("Shell capability", "Unavailable (Phase 2C)")
                Text(
                    text = "No root check is performed in Phase 2B.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        item { SectionLabel("Display capabilities") }
        item {
            InfoCard(title = "Display") {
                InfoRow("Supported modes", "Not checked")
                InfoRow("Current mode / refresh", "Not checked")
                InfoRow("HDR / density", "Not checked")
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Display capability inspection requires dedicated collectors and will be added later.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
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
            InfoCard(title = "Runtime") {
                InfoRow("Supported ABIs", Build.SUPPORTED_ABIS.joinToString().ifBlank { "Unavailable" })
                InfoRow("Hardware", Build.HARDWARE.ifBlank { "Unavailable" })
                InfoRow("Board", Build.BOARD.ifBlank { "Unavailable" })
            }
        }
    }
}

