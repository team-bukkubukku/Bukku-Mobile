package com.bukkubukku.di

import com.bukkubukku.core.common.AppEnvironment
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

@DependencyGraph(AppScope::class)
interface AndroidAppGraph : AppGraph {
    @Provides
    fun provideHttpClientEngine(): HttpClientEngine = OkHttp.create()

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides appEnvironment: AppEnvironment): AndroidAppGraph
    }
}

fun createAndroidAppGraph(isDebug: Boolean): AndroidAppGraph =
    createGraphFactory<AndroidAppGraph.Factory>().create(AppEnvironment(isDebug = isDebug))
