package com.bukkubukku.di

import android.content.Context
import com.bukkubukku.core.common.AppEnvironment
import com.bukkubukku.core.imageprocessing.AndroidImageProcessor
import com.bukkubukku.core.imageprocessing.ImageProcessor
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

@DependencyGraph(AppScope::class)
interface AndroidAppGraph : AppGraph {
    @Provides
    fun provideHttpClientEngine(): HttpClientEngine = OkHttp.create()

    @Provides
    @SingleIn(AppScope::class)
    fun provideImageProcessor(context: Context): ImageProcessor = AndroidImageProcessor(context)

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(
            @Provides appEnvironment: AppEnvironment,
            @Provides context: Context,
        ): AndroidAppGraph
    }
}

fun createAndroidAppGraph(isDebug: Boolean, context: Context): AndroidAppGraph =
    createGraphFactory<AndroidAppGraph.Factory>().create(AppEnvironment(isDebug = isDebug), context.applicationContext)
