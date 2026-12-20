package dev.birrii.rui.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.vector.ImageVector
import dev.birrii.rui.domain.catalog.FeatureCategory
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Home
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.icon.extended.Settings
import top.yukonga.miuix.kmp.icon.extended.Tune

enum class RuiTab(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", MiuixIcons.Home),
    TWEAKS("Tweaks", MiuixIcons.Tune),
    DIAGNOSTICS("Diagnostics", MiuixIcons.Info),
    SETTINGS("Settings", MiuixIcons.Settings),
}

sealed interface TweaksRoute {
    data object Categories : TweaksRoute
    data class Category(val category: FeatureCategory) : TweaksRoute
}

private const val ROUTE_CATEGORIES = "categories"
private fun TweaksRoute.encode(): String = when (this) {
    TweaksRoute.Categories -> ROUTE_CATEGORIES
    is TweaksRoute.Category -> "category:${category.name}"
}

private fun decodeTweaksRoute(value: String): TweaksRoute {
    if (value == ROUTE_CATEGORIES) return TweaksRoute.Categories
    val prefix = "category:"
    if (value.startsWith(prefix)) {
        val name = value.removePrefix(prefix)
        val category = runCatching { FeatureCategory.valueOf(name) }.getOrNull()
        if (category != null) return TweaksRoute.Category(category)
    }
    return TweaksRoute.Categories
}

class TweaksNavState internal constructor(
    val backStack: SnapshotStateList<TweaksRoute>,
) {
    val current: TweaksRoute get() = backStack.lastOrNull() ?: TweaksRoute.Categories
    val canGoBack: Boolean get() = backStack.size > 1

    fun navigateTo(route: TweaksRoute) {
        if (current == route) return
        backStack.add(route)
    }

    fun back(): Boolean {
        if (!canGoBack) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    companion object {
        val Saver: Saver<TweaksNavState, *> = listSaver(
            save = { state -> state.backStack.map { it.encode() } },
            restore = { saved ->
                val list = mutableStateListOf<TweaksRoute>()
                saved.mapTo(list, ::decodeTweaksRoute)
                if (list.isEmpty()) list.add(TweaksRoute.Categories)
                TweaksNavState(list)
            },
        )
    }
}

@Composable
fun rememberTweaksNavState(): TweaksNavState {
    return rememberSaveable(saver = TweaksNavState.Saver) {
        TweaksNavState(mutableStateListOf(TweaksRoute.Categories))
    }
}
