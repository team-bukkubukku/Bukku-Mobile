package com.bukkubukku.data.repository

import com.bukkubukku.data.api.PartyApi
import com.bukkubukku.data.dto.response.PartyResponseDto
import com.bukkubukku.data.dto.response.toModel
import com.bukkubukku.data.model.Party
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

// TODO: 예시 코드, 실제 API 연결할 때 삭제
@Inject
@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
class PartyRepositoryImpl(
    private val partyApi: PartyApi,
) : PartyRepository {
    override suspend fun getParties(): List<Party> = listOf(
        PartyResponseDto(
            partyId = 1L,
            name = "크리스마스 걸스나잇",
            memberNames = listOf("세림", "상희", "한결"),
        ),
    ).map { it.toModel() }
}
