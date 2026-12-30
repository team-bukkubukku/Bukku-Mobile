package com.bukkubukku.presentation.party

import com.bukkubukku.presentation.party.model.PartyUiModel

data class PartyListUiState(
    val parties: List<PartyUiModel> = emptyList(),
) {
    companion object {
        // Preview, 서버 연결 전에 쓰는 예시 데이터
        val dummy = PartyListUiState(
            parties = listOf(
                PartyUiModel(
                    partyId = 1L,
                    name = "부꾸부꾸 기획팟",
                    hasMyProfile = true,
                    myNickname = "세림",
                    myProfileImageUrl = null,
                    memberProfileImageUrls = listOf(null, null, null),
                ),
                PartyUiModel(
                    partyId = 2L,
                    name = "동기 아지트",
                    hasMyProfile = true,
                    myNickname = "림림",
                    myProfileImageUrl = null,
                    memberProfileImageUrls = listOf(null),
                ),
                PartyUiModel(
                    partyId = 3L,
                    name = "연말 홈파티",
                    hasMyProfile = false,
                    myNickname = "",
                    myProfileImageUrl = null,
                    memberProfileImageUrls = listOf(null),
                ),
            ),
        )
    }
}
