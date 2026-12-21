package com.bukkubukku.core.designsystem.preview

import androidx.compose.ui.tooling.preview.Preview

/**
 * 화면 Preview에 붙이는 어노테이션
 *
 * 피그마 프레임 크기(412x917)에 맞춤
 */
@Preview(name = "412", showBackground = true, widthDp = 412, heightDp = 917)
@Preview(name = "360", showBackground = true, widthDp = 360, heightDp = 800)
annotation class ScreenPreview
