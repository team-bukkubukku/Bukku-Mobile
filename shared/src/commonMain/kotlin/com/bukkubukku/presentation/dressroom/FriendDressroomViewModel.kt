package com.bukkubukku.presentation.dressroom

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.bukkubukku.presentation.dressroom.navigation.FriendDressroom
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope

@Inject
@ViewModelKey
@ContributesIntoMap(ViewModelScope::class)
class FriendDressroomViewModel(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val partyId = savedStateHandle.toRoute<FriendDressroom>().partyId
}
