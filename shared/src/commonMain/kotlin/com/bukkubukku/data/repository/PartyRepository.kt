package com.bukkubukku.data.repository

import com.bukkubukku.data.model.Party

// TODO: 예시 코드, 실제 API 연결할 때 삭제
interface PartyRepository {
    suspend fun getParties(): List<Party>
}
