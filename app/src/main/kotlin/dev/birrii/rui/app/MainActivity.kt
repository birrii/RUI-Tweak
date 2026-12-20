package dev.birrii.rui.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.birrii.rui.domain.model.ThemeMode
import dev.birrii.rui.ui.theme.RuiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as RuiTweakApplication).configRepository
        setContent {
            val config by repository.state.collectAsStateWithLifecycle()
            RuiTheme(themeMode = config.preferences.themeMode) {
                RuiApp(
                    config = config,
                    onThemeModeChange = { mode: ThemeMode -> repository.updateTheme(mode) },
                )
            }
        }
    }
}
