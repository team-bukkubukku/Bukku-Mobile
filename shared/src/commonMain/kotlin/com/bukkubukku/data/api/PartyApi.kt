package com.bukkubukku.data.api

import com.bukkubukku.core.network.BaseResponse
import com.bukkubukku.data.dto.response.PartyResponseDto
import de.jensklingenberg.ktorfit.http.GET

// TODO: 예시 코드, 실제 API 연결할 때 삭제
interface PartyApi {
    @GET("api/v1/parties")
    suspend fun getParties(): BaseResponse<List<PartyResponseDto>>
}
