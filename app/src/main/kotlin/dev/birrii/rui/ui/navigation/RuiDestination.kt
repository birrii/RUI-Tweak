package dev.birrii.rui.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Home
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.icon.extended.Settings
import top.yukonga.miuix.kmp.icon.extended.Tune

enum class RuiDestination(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", MiuixIcons.Home),
    TWEAKS("Tweaks", MiuixIcons.Tune),
    DIAGNOSTICS("Diagnostics", MiuixIcons.Info),
    SETTINGS("Settings", MiuixIcons.Settings),
}
