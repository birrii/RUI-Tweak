package dev.birrii.rui.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.birrii.rui.data.config.ConfigRepository
import dev.birrii.rui.feature.bootstrap.BootstrapViewModel
import dev.birrii.rui.ui.theme.RuiTheme

class MainActivity : ComponentActivity() {
    private val viewModel: BootstrapViewModel by viewModels {
        BootstrapViewModel.Factory(ConfigRepository(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            RuiTheme {
                RuiApp(state = state)
            }
        }
    }
}
