package dev.birrii.rui.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.birrii.rui.domain.model.RuiConfig
import dev.birrii.rui.domain.model.ThemeMode
import dev.birrii.rui.feature.diagnostics.DiagnosticsScreen
import dev.birrii.rui.feature.home.HomeScreen
import dev.birrii.rui.feature.settings.SettingsScreen
import dev.birrii.rui.feature.tweaks.TweaksScreen
import dev.birrii.rui.ui.navigation.RuiDestination
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState

@Composable
fun RuiApp(
    config: RuiConfig,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    val destinations = RuiDestination.entries
    val pagerState = rememberPagerState(pageCount = { destinations.size })
    val scope = rememberCoroutineScope()
    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())

    val current = destinations[pagerState.currentPage]

    Scaffold(
        topBar = {
            TopAppBar(
                title = "RUI-Tweak",
                largeTitle = "RUI-Tweak",
                subtitle = current.subtitle(),
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            NavigationBar {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        icon = destination.icon,
                        label = destination.label,
                    )
                }
            }
        },
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding()),
            contentPadding = PaddingValues(bottom = padding.calculateBottomPadding()),
            beyondViewportPageCount = 1,
            userScrollEnabled = true,
        ) { page ->
            val pageModifier = Modifier.fillMaxSize()
            when (destinations[page]) {
                RuiDestination.HOME -> HomeScreen(
                    config = config,
                    onOpenDestination = { dest ->
                        val idx = destinations.indexOf(dest)
                        if (idx >= 0) scope.launch { pagerState.animateScrollToPage(idx) }
                    },
                    modifier = pageModifier,
                )

                RuiDestination.TWEAKS -> TweaksScreen(modifier = pageModifier)
                RuiDestination.DIAGNOSTICS -> DiagnosticsScreen(modifier = pageModifier)
                RuiDestination.SETTINGS -> SettingsScreen(
                    config = config,
                    onThemeModeChange = onThemeModeChange,
                    modifier = pageModifier,
                )
            }
        }
    }
}

private fun RuiDestination.subtitle(): String = when (this) {
    RuiDestination.HOME -> "Overview"
    RuiDestination.TWEAKS -> "Approved feature catalog"
    RuiDestination.DIAGNOSTICS -> "Read-only device snapshot"
    RuiDestination.SETTINGS -> "Preferences"
}
