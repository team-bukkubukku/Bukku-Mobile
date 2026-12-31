package com.bukkubukku.presentation.party

import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class PartyListViewModel : ViewModel() {
    // TODO: 파티 목록 API 연결 전까지 예시 데이터
    private val _uiState = MutableStateFlow(PartyListUiState.dummy)
    val uiState: StateFlow<PartyListUiState> = _uiState.asStateFlow()
}
