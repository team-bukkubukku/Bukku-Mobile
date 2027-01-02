package com.bukkubukku.presentation.party

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bukkubukku.presentation.party.navigation.PartyInvite
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@Inject
@ViewModelKey
@ContributesIntoMap(ViewModelScope::class)
class PartyInviteViewModel(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val partyId = savedStateHandle.toRoute<PartyInvite>().partyId

    // TODO: 초대 코드 조회 API 연결 전까지 예시 코드
    private val _uiState = MutableStateFlow(PartyInviteUiState.dummy)
    val uiState: StateFlow<PartyInviteUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<PartyInviteUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<PartyInviteUiEffect> = _uiEffect.receiveAsFlow()

    fun onCopyClick() {
        sendEffect(PartyInviteUiEffect.CopyInviteCode(uiState.value.inviteCode))
    }

    fun onEnterClick() {
        sendEffect(PartyInviteUiEffect.NavigateToPartyHome(partyId))
    }

    private fun sendEffect(effect: PartyInviteUiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }
}
