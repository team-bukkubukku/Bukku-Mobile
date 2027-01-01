package com.bukkubukku.core.common.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIPasteboard

// TODO: 맥이 없어 iOS 기기에서 확인 못 함, iOS 담당 확인 필요
@Composable
actual fun rememberCopyText(): (String) -> Unit = remember {
    { text -> UIPasteboard.generalPasteboard.string = text }
}
