package com.bukkubukku.presentation.party

data class PartyCreateUiState(
    val partyName: String = "",
) {
    // 띄어쓰기만 있으면 빈 이름으로 봄
    val isSubmitEnabled: Boolean
        get() = partyName.isNotBlank()

    companion object {
        // 기능명세서 ver0.6: 파티 이름은 1~20자
        const val MAX_PARTY_NAME_LENGTH = 20

        val dummy = PartyCreateUiState(partyName = "부꾸부꾸 기획팟")
    }
}
