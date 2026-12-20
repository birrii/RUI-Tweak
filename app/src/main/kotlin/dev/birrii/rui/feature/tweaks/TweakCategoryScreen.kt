package dev.birrii.rui.feature.tweaks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.birrii.rui.domain.catalog.FeatureCatalog
import dev.birrii.rui.domain.catalog.FeatureCategory
import dev.birrii.rui.ui.components.InfoCard
import dev.birrii.rui.ui.components.StatusPill
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TweakCategoryScreen(
    category: FeatureCategory,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val sections = FeatureCatalog.sections(category)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        item {
            InfoCard(
                title = category.label,
                subtitle = category.description,
            ) {
                StatusPill(text = "Not active", color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Features are listed from the canonical approved scope. No apply action is available in Phase 2B.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        sections.forEach { section ->
            item(key = "header:$section") {
                SmallTitle(text = section)
            }
            item(key = "group:$section") {
                Card(modifier = Modifier.padding(bottom = 12.dp)) {
                    val items = FeatureCatalog.bySection(category, section)
                    items.forEachIndexed { index, feature ->
                        FeatureRow(featureName = feature.name, featureId = feature.id, status = feature.status)
                        if (index != items.lastIndex) {
                            top.yukonga.miuix.kmp.basic.HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(featureName: String, featureId: String, status: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(text = featureName, style = MiuixTheme.textStyles.headline2)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$featureId · $status",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Control unavailable in Phase 2B.",
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}


