package com.bukkubukku.di

import com.bukkubukku.BuildKonfig
import com.bukkubukku.core.common.AppEnvironment
import com.bukkubukku.core.network.createHttpClient
import de.jensklingenberg.ktorfit.Ktorfit
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine

@BindingContainer
@ContributesTo(AppScope::class)
object NetworkProviders {
    @Provides
    @SingleIn(AppScope::class)
    fun provideHttpClient(
        engine: HttpClientEngine,
        appEnvironment: AppEnvironment,
    ): HttpClient = createHttpClient(engine, isDebug = appEnvironment.isDebug)

    @Provides
    @SingleIn(AppScope::class)
    fun provideKtorfit(httpClient: HttpClient): Ktorfit = Ktorfit.Builder()
        .baseUrl(BuildKonfig.BASE_URL)
        .httpClient(httpClient)
        .build()
}
