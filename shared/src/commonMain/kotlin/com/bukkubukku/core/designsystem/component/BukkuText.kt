package com.bukkubukku.core.designsystem.component

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

private const val WORD_JOINER = '⁠'
private val WordJoinerStyle = SpanStyle(letterSpacing = 0.sp)

@Composable
fun BukkuText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    val joinedText = remember(text) { text.joinKoreanWords() }
    Text(
        text = joinedText,
        modifier = modifier.semantics { this.text = AnnotatedString(text) },
        style = style,
        color = color,
        textAlign = textAlign,
        overflow = overflow,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
    )
}

private fun String.joinKoreanWords(): AnnotatedString = buildAnnotatedString {
    val source = this@joinKoreanWords
    source.forEachIndexed { index, char ->
        val previous = source.getOrNull(index - 1)
        if (previous != null && needsWordJoiner(previous, char)) {
            withStyle(WordJoinerStyle) { append(WORD_JOINER) }
        }
        append(char)
    }
}

private fun needsWordJoiner(previous: Char, current: Char): Boolean =
    !previous.isWhitespace() && !current.isWhitespace() && (previous.isHangul() || current.isHangul())

private fun Char.isHangul(): Boolean = this in '가'..'힣' || this in 'ㄱ'..'ㆎ'
