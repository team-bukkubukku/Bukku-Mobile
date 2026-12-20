package com.bukkubukku

import androidx.compose.ui.window.ComposeUIViewController
import com.bukkubukku.core.common.AppEnvironment
import com.bukkubukku.di.IosAppGraph
import dev.zacsweers.metro.createGraphFactory
import platform.UIKit.UIViewController

fun MainViewController(isDebug: Boolean): UIViewController {
    val appGraph = createGraphFactory<IosAppGraph.Factory>().create(AppEnvironment(isDebug = isDebug))
    return ComposeUIViewController { App(appGraph) }
}
