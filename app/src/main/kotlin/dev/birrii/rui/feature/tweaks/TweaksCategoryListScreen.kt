package dev.birrii.rui.feature.tweaks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
fun TweaksCategoryListScreen(
    onCategoryClick: (FeatureCategory) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            InfoCard(
                title = "Approved scope",
                subtitle = "Approved feature catalog. Controls are not active in Phase 2B.",
            ) {
                StatusPill(text = "Implementation inactive", color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Choose a category to review planned features. No system changes are performed.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        item { SectionLabel("Categories") }

        items(FeatureCategory.entries, key = { it.name }) { category ->
            val count = FeatureCatalog.count(category)
            Card(
                insideMargin = PaddingValues(16.dp),
                onClick = { onCategoryClick(category) },
            ) {
                Text(text = category.label, style = MiuixTheme.textStyles.headline2)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = category.description,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                InfoRow(label = "Planned items", value = count.toString())
            }
        }
    }
}

