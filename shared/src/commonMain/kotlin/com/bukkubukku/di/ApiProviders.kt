package com.bukkubukku.di

import com.bukkubukku.data.api.PartyApi
import com.bukkubukku.data.api.createPartyApi
import de.jensklingenberg.ktorfit.Ktorfit
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object ApiProviders {
    // TODO: 예시 코드, PartyApi 삭제할 때 같이 삭제
    @Provides
    fun providePartyApi(ktorfit: Ktorfit): PartyApi = ktorfit.createPartyApi()
}
