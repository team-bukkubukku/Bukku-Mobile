package com.bukkubukku.core.imageprocessing

import kotlinx.coroutines.flow.StateFlow

interface ImageProcessor {
    val modelState: StateFlow<CutoutModelState>

    suspend fun prepareModel()

    suspend fun processPortrait(sourceUri: String): PortraitCutout

    // 선택 좌표가 없으면 전체 전경 추출, 배경을 선택하면 CutoutException(Reason.NO_FOREGROUND) 발생
    suspend fun processClothing(sourceUri: String, selection: ClothingPoint? = null): ClothingCutout

    // 확정, 재선택 또는 편집 취소 시 호출자가 임시 결과 해제
    suspend fun discard(result: CutoutResult)
}

sealed interface CutoutResult {
    val previewUri: String
}

// 복원 브러시가 자동으로 지워진 영역까지 복구할 수 있도록 세 파일은 동일한 크기와 방향 유지
data class PortraitCutout(
    override val previewUri: String,
    val originalUri: String,
    val maskUri: String,
) : CutoutResult

// 회전 보정된 사진 영역 기준 좌상단 (0, 0), 우하단 (1, 1)
data class ClothingPoint(val x: Float, val y: Float) {
    init {
        require(x in 0f..1f && y in 0f..1f)
    }
}

data class ClothingCutout(override val previewUri: String) : CutoutResult
