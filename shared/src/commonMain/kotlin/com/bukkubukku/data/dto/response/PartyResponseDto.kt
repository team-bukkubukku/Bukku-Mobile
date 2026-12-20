package com.bukkubukku.data.dto.response

import com.bukkubukku.data.model.Party
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// TODO: 예시 코드, 실제 API 연결할 때 삭제
@Serializable
data class PartyResponseDto(
    @SerialName("partyId")
    val partyId: Long,
    @SerialName("name")
    val name: String,
    @SerialName("memberNames")
    val memberNames: List<String>,
)

fun PartyResponseDto.toModel() = Party(
    partyId = partyId,
    name = name,
    memberNames = memberNames,
)
