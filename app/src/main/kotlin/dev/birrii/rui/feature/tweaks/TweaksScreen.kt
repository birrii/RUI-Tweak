package dev.birrii.rui.feature.tweaks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import dev.birrii.rui.domain.catalog.FeatureCatalog
import dev.birrii.rui.domain.catalog.FeatureCategory
import dev.birrii.rui.ui.components.InfoCard
import dev.birrii.rui.ui.components.InfoRow
import dev.birrii.rui.ui.components.SectionLabel
import dev.birrii.rui.ui.components.StatusPill
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TweaksScreen(modifier: Modifier = Modifier) {
    var selected: FeatureCategory? by rememberSaveable { mutableStateOf(null) }
    val categories = FeatureCategory.entries

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            InfoCard(
                title = "Tweaks",
                subtitle = "Approved feature catalog overview. No controls are active in Phase 2B.",
            ) {
                StatusPill(text = "Implementation inactive", color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Items are shown from the canonical approved scope. Applying, root execution, and system changes are not implemented yet.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        item { SectionLabel("Categories") }

        items(categories) { category ->
            val count = FeatureCatalog.count(category)
            Card(
                insideMargin = PaddingValues(16.dp),
                onClick = { selected = if (selected == category) null else category },
            ) {
                Text(text = category.label, style = MiuixTheme.textStyles.headline2)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = category.description,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                StatusPill(text = "$count approved/planned items", color = MiuixTheme.colorScheme.primary)
                if (selected == category) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Features (not active)",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FeatureCatalog.byCategory(category).forEach { item ->
                        Card(
                            insideMargin = PaddingValues(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Text(text = item.name, style = MiuixTheme.textStyles.body1)
                            Spacer(modifier = Modifier.height(2.dp))
                            InfoRow(label = item.id, value = item.status)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}
