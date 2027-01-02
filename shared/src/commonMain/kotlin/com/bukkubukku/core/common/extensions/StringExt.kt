package com.bukkubukku.core.common.extensions

/**
 * 화면에 보이는 글자 수를 세는 함수
 *
 * 여러 코드로 합쳐진 이모지도 1자로 계산
 * 글자 수를 표시하거나 입력 길이를 제한할 때 사용
 */
expect fun CharSequence.graphemeLength(): Int
