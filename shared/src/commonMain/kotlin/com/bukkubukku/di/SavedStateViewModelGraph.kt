package com.bukkubukku.di

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphExtension
import dev.zacsweers.metro.Multibinds
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlin.reflect.KClass

/**
 * SavedStateHandle을 받는 ViewModel을 만드는 그래프
 *
 * partyId처럼 Route로 넘긴 값이 필요한 ViewModel을 ViewModelScope에 등록할 때 사용
 */
@GraphExtension(ViewModelScope::class)
interface SavedStateViewModelGraph {
    @Multibinds(allowEmpty = true)
    val viewModelProviders: Map<KClass<out ViewModel>, () -> ViewModel>

    @ContributesTo(AppScope::class)
    @GraphExtension.Factory
    fun interface Factory {
        fun createSavedStateViewModelGraph(@Provides savedStateHandle: SavedStateHandle): SavedStateViewModelGraph
    }
}
