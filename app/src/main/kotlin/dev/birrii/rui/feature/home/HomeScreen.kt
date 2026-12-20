package dev.birrii.rui.feature.home

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.birrii.rui.core.AppIdentity
import dev.birrii.rui.domain.catalog.FeatureCatalog
import dev.birrii.rui.domain.catalog.FeatureCategory
import dev.birrii.rui.domain.model.RuiConfig
import dev.birrii.rui.ui.components.InfoCard
import dev.birrii.rui.ui.components.InfoRow
import dev.birrii.rui.ui.components.SectionLabel
import dev.birrii.rui.ui.components.StatusPill
import dev.birrii.rui.ui.navigation.RuiDestination
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun HomeScreen(
    config: RuiConfig,
    onOpenDestination: (RuiDestination) -> Unit,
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

        item { SectionLabel("Tweak categories") }

        item {
            CategoryCard(
                category = FeatureCategory.VISUAL,
                onClick = { onOpenDestination(RuiDestination.TWEAKS) },
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryCard(
                    category = FeatureCategory.DISPLAY,
                    onClick = { onOpenDestination(RuiDestination.TWEAKS) },
                    modifier = Modifier.weight(1f),
                    compact = true,
                )
                CategoryCard(
                    category = FeatureCategory.PERFORMANCE,
                    onClick = { onOpenDestination(RuiDestination.TWEAKS) },
                    modifier = Modifier.weight(1f),
                    compact = true,
                )
            }
        }
        item {
            CategoryCard(
                category = FeatureCategory.POWER,
                onClick = { onOpenDestination(RuiDestination.TWEAKS) },
            )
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

@Composable
private fun CategoryCard(
    category: FeatureCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val count = FeatureCatalog.count(category)
    Card(
        modifier = modifier.fillMaxWidth(),
        insideMargin = PaddingValues(16.dp),
        onClick = onClick,
    ) {
        Text(text = category.label, style = MiuixTheme.textStyles.headline2)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = category.description,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            maxLines = if (compact) 3 else Int.MAX_VALUE,
        )
        Spacer(modifier = Modifier.height(10.dp))
        StatusPill(
            text = "$count planned items",
            color = MiuixTheme.colorScheme.primary,
        )
    }
}
