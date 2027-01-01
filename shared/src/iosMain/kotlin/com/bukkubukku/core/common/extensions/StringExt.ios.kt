package com.bukkubukku.core.common.extensions

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSMakeRange
import platform.Foundation.NSString
import platform.Foundation.NSStringEnumerationByComposedCharacterSequences
import platform.Foundation.create
import platform.Foundation.enumerateSubstringsInRange

@OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
actual fun CharSequence.graphemeLength(): Int {
    val string = NSString.create(string = toString())
    var count = 0
    string.enumerateSubstringsInRange(
        range = NSMakeRange(0u, string.length),
        options = NSStringEnumerationByComposedCharacterSequences,
    ) { _, _, _, _ -> count++ }
    return count
}
