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
import dev.birrii.rui.domain.diagnostics.DiagnosticsSnapshot
import dev.birrii.rui.domain.model.RuiConfig
import dev.birrii.rui.domain.model.ThemeMode
import dev.birrii.rui.feature.diagnostics.DiagnosticsScreen
import dev.birrii.rui.feature.home.HomeScreen
import dev.birrii.rui.feature.settings.SettingsScreen
import dev.birrii.rui.feature.tweaks.TweaksRouteScreen
import dev.birrii.rui.ui.navigation.RuiTab
import dev.birrii.rui.ui.navigation.TweaksRoute
import dev.birrii.rui.ui.navigation.rememberTweaksNavState
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back

@Composable
fun RuiApp(
    config: RuiConfig,
    diagnostics: DiagnosticsSnapshot,
    onThemeModeChange: (ThemeMode) -> Unit,
    onRefreshDiagnostics: () -> Unit,
    onRequestRootAuthorization: () -> Unit,
) {
    val tabs = RuiTab.entries
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val tweaksNavState = rememberTweaksNavState()
    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())

    val currentTab = tabs[pagerState.currentPage]
    val tweaksCategory = (tweaksNavState.current as? TweaksRoute.Category)?.category
    val inTweakCategory = currentTab == RuiTab.TWEAKS && tweaksCategory != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = if (inTweakCategory && tweaksCategory != null) tweaksCategory.label else "RUI-Tweak",
                largeTitle = if (inTweakCategory && tweaksCategory != null) tweaksCategory.label else "RUI-Tweak",
                subtitle = when {
                    inTweakCategory -> "Approved feature catalog"
                    else -> currentTab.subtitle()
                },
                navigationIcon = {
                    if (inTweakCategory) {
                        IconButton(onClick = { tweaksNavState.back() }) {
                            Icon(imageVector = MiuixIcons.Back, contentDescription = "Back")
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            if (!inTweakCategory) {
                NavigationBar {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = pagerState.currentPage == index,
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            icon = tab.icon,
                            label = tab.label,
                        )
                    }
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
            userScrollEnabled = !inTweakCategory,
        ) { page ->
            val pageModifier = Modifier.fillMaxSize()
            when (tabs[page]) {
                RuiTab.HOME -> HomeScreen(
                    config = config,
                    diagnostics = diagnostics,
                    onRequestRootAuthorization = onRequestRootAuthorization,
                    modifier = pageModifier,
                )

                RuiTab.TWEAKS -> TweaksRouteScreen(
                    navState = tweaksNavState,
                    modifier = pageModifier,
                )

                RuiTab.DIAGNOSTICS -> DiagnosticsScreen(
                    diagnostics = diagnostics,
                    onRefresh = onRefreshDiagnostics,
                    onRequestRootAuthorization = onRequestRootAuthorization,
                    modifier = pageModifier,
                )

                RuiTab.SETTINGS -> SettingsScreen(
                    config = config,
                    onThemeModeChange = onThemeModeChange,
                    modifier = pageModifier,
                )
            }
        }
    }
}

private fun RuiTab.subtitle(): String = when (this) {
    RuiTab.HOME -> "Overview"
    RuiTab.TWEAKS -> "Approved feature catalog"
    RuiTab.DIAGNOSTICS -> "Read-only device snapshot"
    RuiTab.SETTINGS -> "Preferences"
}


