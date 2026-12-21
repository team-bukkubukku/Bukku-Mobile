package com.bukkubukku

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.di.AppGraph
import com.bukkubukku.presentation.main.MainScreen
import com.bukkubukku.presentation.main.navigation.rememberMainNavigator
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory

@Composable
fun App(appGraph: AppGraph) {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components { add(KtorNetworkFetcherFactory()) }
            .crossfade(true)
            .build()
    }

    CompositionLocalProvider(LocalMetroViewModelFactory provides appGraph.metroViewModelFactory) {
        BukkuTheme {
            MainScreen(
                navigator = rememberMainNavigator(),
                modifier = Modifier.background(BukkuTheme.colors.gradientScreen),
            )
        }
    }
}
