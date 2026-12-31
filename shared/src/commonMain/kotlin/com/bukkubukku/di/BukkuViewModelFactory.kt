package com.bukkubukku.di

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import kotlin.reflect.KClass

@Inject
@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
class BukkuViewModelFactory(
    override val viewModelProviders: Map<KClass<out ViewModel>, () -> ViewModel>,
    assistedFactoryProviders: Map<KClass<out ViewModel>, () -> ViewModelAssistedFactory>,
    override val manualAssistedFactoryProviders:
        Map<KClass<out ManualViewModelAssistedFactory>, () -> ManualViewModelAssistedFactory>,
    private val savedStateViewModelGraphFactory: SavedStateViewModelGraph.Factory,
) : MetroViewModelFactory() {
    override val assistedFactoryProviders: Map<KClass<out ViewModel>, () -> ViewModelAssistedFactory> =
        assistedFactoryProviders + savedStateViewModelClasses().associateWith { viewModelClass ->
            { savedStateViewModelAssistedFactory(viewModelClass) }
        }

    private fun savedStateViewModelClasses(): Set<KClass<out ViewModel>> =
        savedStateViewModelProviders(SavedStateHandle()).keys - viewModelProviders.keys

    private fun savedStateViewModelAssistedFactory(viewModelClass: KClass<out ViewModel>): ViewModelAssistedFactory =
        object : ViewModelAssistedFactory {
            override fun create(extras: CreationExtras): ViewModel =
                savedStateViewModelProviders(extras.createSavedStateHandle()).getValue(viewModelClass)()
        }

    private fun savedStateViewModelProviders(
        savedStateHandle: SavedStateHandle,
    ): Map<KClass<out ViewModel>, () -> ViewModel> =
        savedStateViewModelGraphFactory.createSavedStateViewModelGraph(savedStateHandle).viewModelProviders
}
