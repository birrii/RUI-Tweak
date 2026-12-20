package dev.birrii.rui.feature.tweaks

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.birrii.rui.ui.navigation.TweaksNavState
import dev.birrii.rui.ui.navigation.TweaksRoute

@Composable
fun TweaksRouteScreen(
    navState: TweaksNavState,
    modifier: Modifier = Modifier,
) {
    val route = navState.current
    BackHandler(enabled = navState.canGoBack) {
        navState.back()
    }

    val categoriesListState = rememberLazyListState()

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            val forward = targetState is TweaksRoute.Category
            if (forward) {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 } + fadeOut()) using SizeTransform(clip = false)
            } else {
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it } + fadeOut()) using SizeTransform(clip = false)
            }
        },
        label = "tweaks-nav",
        modifier = modifier,
    ) { target ->
        when (target) {
            TweaksRoute.Categories -> TweaksCategoryListScreen(
                onCategoryClick = { navState.navigateTo(TweaksRoute.Category(it)) },
                listState = categoriesListState,
            )

            is TweaksRoute.Category -> {
                val detailState = rememberLazyListState()
                TweakCategoryScreen(
                    category = target.category,
                    listState = detailState,
                )
            }
        }
    }
}
