package com.bukkubukku.presentation.party.model

data class PartyUiModel(
    val partyId: Long,
    val name: String,
    val hasMyProfile: Boolean,
    val myNickname: String,
    val myProfileImageUrl: String?,
    val memberProfileImageUrls: List<String?>,
)
