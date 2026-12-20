package dev.birrii.rui.feature.home

import android.os.Build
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
import dev.birrii.rui.domain.model.RuiConfig
import dev.birrii.rui.ui.components.InfoCard
import dev.birrii.rui.ui.components.InfoRow
import dev.birrii.rui.ui.components.SectionLabel
import dev.birrii.rui.ui.components.StatusPill
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun HomeScreen(
    config: RuiConfig,
    modifier: Modifier = Modifier,
) {
    val profileName = config.profiles.firstOrNull { it.id == config.activeProfileId }?.name
        ?: config.profiles.firstOrNull()?.name ?: "Default"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Control center for approved RUI-Tweak work",
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
        }

        item {
            InfoCard(
                title = "Root access",
                subtitle = "KernelSU authorization is not checked in this phase.",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(text = "Not checked", color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No root request is made automatically. Privileged diagnostics and tweaks are unavailable until a later approved phase.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        item {
            InfoCard(title = "Device snapshot", subtitle = "Non-privileged information only.") {
                InfoRow("Manufacturer", Build.MANUFACTURER.ifBlank { "Unavailable" })
                InfoRow("Model", Build.MODEL.ifBlank { "Unavailable" })
                InfoRow("Android", "Android ${Build.VERSION.RELEASE ?: "?"} (API ${Build.VERSION.SDK_INT})")
                InfoRow("Build", Build.DISPLAY ?: "Unavailable")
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
