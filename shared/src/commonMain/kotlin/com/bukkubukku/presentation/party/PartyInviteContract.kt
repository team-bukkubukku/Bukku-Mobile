package com.bukkubukku.presentation.party

data class PartyInviteUiState(
    val inviteCode: String = "",
) {
    companion object {
        val dummy = PartyInviteUiState(inviteCode = "48271935")
    }
}

sealed interface PartyInviteUiEffect {
    data class CopyInviteCode(val inviteCode: String) : PartyInviteUiEffect

    data class NavigateToPartyHome(val partyId: Long) : PartyInviteUiEffect
}
