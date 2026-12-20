package dev.birrii.rui.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.birrii.rui.domain.model.ThemeMode
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@Composable
fun RuiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val controller = remember(themeMode, isDark) {
        ThemeController(
            when (themeMode) {
                ThemeMode.SYSTEM -> if (isDark) ColorSchemeMode.Dark else ColorSchemeMode.Light
                ThemeMode.LIGHT -> ColorSchemeMode.Light
                ThemeMode.DARK -> ColorSchemeMode.Dark
            }
        )
    }
    MiuixTheme(
        controller = controller,
        content = content,
    )
}
