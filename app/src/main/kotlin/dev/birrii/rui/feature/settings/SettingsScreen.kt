package dev.birrii.rui.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.birrii.rui.core.AppIdentity
import dev.birrii.rui.domain.model.RuiConfig
import dev.birrii.rui.domain.model.ThemeMode
import dev.birrii.rui.ui.components.InfoCard
import dev.birrii.rui.ui.components.InfoRow
import dev.birrii.rui.ui.components.SectionLabel
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SettingsScreen(
    config: RuiConfig,
    onThemeModeChange: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val profileName = config.profiles.firstOrNull { it.id == config.activeProfileId }?.name
        ?: config.profiles.firstOrNull()?.name ?: "Default"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionLabel("Appearance") }
        item {
            InfoCard(title = "Theme", subtitle = "Choose how RUI-Tweak looks.") {
                ThemeMode.entries.forEach { mode ->
                    val selected = config.preferences.themeMode == mode
                    Card(
                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        onClick = { onThemeModeChange(mode) },
                        colors = top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(
                            color = if (selected) MiuixTheme.colorScheme.primaryContainer else MiuixTheme.colorScheme.surfaceContainer,
                        ),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(text = mode.label(), style = MiuixTheme.textStyles.body1)
                                Text(
                                    text = mode.description(),
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                            Text(
                                text = if (selected) "Selected" else "",
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.primary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        item { SectionLabel("Configuration") }
        item {
            InfoCard(title = "Profile", subtitle = "Local JSON configuration. No privileged actions.") {
                InfoRow("Active profile", profileName)
                InfoRow("Profiles available", config.profiles.size.toString())
                InfoRow("Schema version", config.schemaVersion.toString())
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Import/export and advanced profile management are planned for Phase 2D.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        item { SectionLabel("About") }
        item {
            InfoCard(title = "Application") {
                InfoRow("Name", AppIdentity.APP_NAME)
                InfoRow("Package", "dev.birrii.rui")
                InfoRow("Version", AppIdentity.VERSION_NAME)
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/birrii/RUI-Tweak")))
                    },
                ) {
                    Text(text = "GitHub repository", style = MiuixTheme.textStyles.body1)
                    Text(
                        text = "github.com/birrii/RUI-Tweak",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }
    }
}

private fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> "System"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}

private fun ThemeMode.description(): String = when (this) {
    ThemeMode.SYSTEM -> "Follow device appearance"
    ThemeMode.LIGHT -> "Always use light theme"
    ThemeMode.DARK -> "Always use dark theme"
}








