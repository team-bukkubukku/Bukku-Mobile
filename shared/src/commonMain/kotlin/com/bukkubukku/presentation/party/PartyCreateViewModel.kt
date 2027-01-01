package com.bukkubukku.presentation.party

import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class PartyCreateViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PartyCreateUiState())
    val uiState: StateFlow<PartyCreateUiState> = _uiState.asStateFlow()

    fun onPartyNameChange(name: String) {
        // 20자를 넘는 부분은 입력되지 않게 막음
        _uiState.update { it.copy(partyName = name.take(PartyCreateUiState.MAX_PARTY_NAME_LENGTH)) }
    }
}
