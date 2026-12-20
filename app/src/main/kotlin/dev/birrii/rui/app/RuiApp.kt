package dev.birrii.rui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.birrii.rui.R
import dev.birrii.rui.feature.bootstrap.BootstrapUiState
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar

@Composable
fun RuiApp(state: BootstrapUiState) {
    val scrollBehavior = MiuixScrollBehavior()
    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(R.string.bootstrap_title),
                subtitle = stringResource(R.string.bootstrap_subtitle),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        BootstrapScreen(
            state = state,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        )
    }
}

@Composable
private fun BootstrapScreen(
    state: BootstrapUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SmallTitle(text = "Status")
        Card(
            insideMargin = PaddingValues(16.dp),
        ) {
            Text(text = stringResource(R.string.bootstrap_status))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = stringResource(R.string.bootstrap_body))
        }

        SmallTitle(text = "Build identity")
        Card(
            insideMargin = PaddingValues(16.dp),
        ) {
            Text(text = "App: ${state.appName}")
            Text(text = "Version: ${state.versionName}")
            Text(text = "Config loaded: ${state.configLoaded}")
            Text(text = "Schema: ${state.schemaVersion}")
            Text(text = "Profiles: ${state.profileCount}")
            Text(text = "Theme mode: ${state.themeMode}")
        }
    }
}
