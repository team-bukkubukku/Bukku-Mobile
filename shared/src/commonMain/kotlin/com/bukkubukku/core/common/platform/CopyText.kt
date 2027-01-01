package com.bukkubukku.core.common.platform

import androidx.compose.runtime.Composable

/**
 * 글자를 클립보드에 복사하는 함수를 돌려줌
 */
@Composable
expect fun rememberCopyText(): (String) -> Unit
