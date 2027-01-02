package com.bukkubukku.core.common.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIPasteboard

@Composable
actual fun rememberCopyText(): (String) -> Unit = remember {
    { text -> UIPasteboard.generalPasteboard.string = text }
}
