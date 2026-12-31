package com.bukkubukku.core.imageprocessing.internal

import com.bukkubukku.core.imageprocessing.ClothingPoint
import com.bukkubukku.core.imageprocessing.CutoutException
import kotlin.math.max
import kotlin.math.roundToInt

internal data class CutoutBounds(val left: Int, val top: Int, val width: Int, val height: Int)

private const val ALPHA_THRESHOLD = 16
private const val PADDING_RATIO = 0.02f

// 전체 이미지 크기의 픽셀 배열을 추가로 만들지 않고 한 줄씩 검사
internal inline fun clothingBounds(
    width: Int,
    height: Int,
    readRow: (Int, IntArray) -> Unit,
): CutoutBounds {
    val row = IntArray(width)
    var left = width
    var right = -1
    var top = height
    var bottom = -1
    for (y in 0 until height) {
        readRow(y, row)
        for (x in row.indices) {
            if (row[x] ushr 24 <= ALPHA_THRESHOLD) continue
            left = minOf(left, x)
            right = maxOf(right, x)
            top = minOf(top, y)
            bottom = y
        }
    }
    if (right < 0) throw CutoutException(CutoutException.Reason.NO_FOREGROUND)

    val padding = (max(right - left, bottom - top) * PADDING_RATIO).roundToInt()
    val x = (left - padding).coerceAtLeast(0)
    val y = (top - padding).coerceAtLeast(0)
    return CutoutBounds(
        left = x,
        top = y,
        width = (right + 1 + padding).coerceAtMost(width) - x,
        height = (bottom + 1 + padding).coerceAtMost(height) - y,
    )
}

// 겹치는 경계 상자 안에서는 선택 지점의 불투명도가 가장 높은 객체 우선
internal inline fun <T> selectSubject(
    subjects: List<T>,
    point: ClothingPoint,
    width: Int,
    height: Int,
    alphaAt: (T, Int, Int) -> Int,
): T? {
    val x = (point.x * width).toInt().coerceAtMost(width - 1)
    val y = (point.y * height).toInt().coerceAtMost(height - 1)
    var bestAlpha = ALPHA_THRESHOLD
    var selected: T? = null
    for (subject in subjects) {
        val alpha = alphaAt(subject, x, y)
        if (alpha > bestAlpha) {
            selected = subject
            bestAlpha = alpha
        }
    }
    return selected
}
