package com.bukkubukku.di

import com.bukkubukku.core.common.AppEnvironment
import com.bukkubukku.core.imageprocessing.ImageProcessor
import com.bukkubukku.core.imageprocessing.IosImageProcessor
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

@DependencyGraph(AppScope::class)
interface IosAppGraph : AppGraph {
    @Provides
    fun provideHttpClientEngine(): HttpClientEngine = Darwin.create()

    @Provides
    @SingleIn(AppScope::class)
    fun provideImageProcessor(): ImageProcessor = IosImageProcessor()

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides appEnvironment: AppEnvironment): IosAppGraph
    }
}
