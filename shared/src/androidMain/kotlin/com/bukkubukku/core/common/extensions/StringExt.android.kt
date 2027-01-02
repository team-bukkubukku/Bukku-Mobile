package com.bukkubukku.core.common.extensions

import java.text.BreakIterator

actual fun CharSequence.graphemeLength(): Int {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(toString())
    var count = 0
    while (iterator.next() != BreakIterator.DONE) count++
    return count
}
