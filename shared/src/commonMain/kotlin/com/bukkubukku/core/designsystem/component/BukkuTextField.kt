package com.bukkubukku.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_profilecreate_error_24
import org.jetbrains.compose.resources.painterResource

private val FieldShape = RoundedCornerShape(4.dp)

// 피그마 화면 입력칸(Text field) 값, 토큰에 없는 색이라 파일 안에 둠
private val FieldBorderColor = Color(0xFFB8CCE3)

// TODO: 디자이너 답변 오면 오류 색 확정 (지금은 FL1-2 시안의 #B3261E)
private val FieldErrorColor = Color(0xFFB3261E)

/**
 * 피그마 Text field(Outlined) 입력칸
 *
 * 칸 위 라벨과 칸 아래 안내 글은 화면마다 모양이 달라서 각 화면에서 놓음
 *
 * @param trailingText 칸 안 오른쪽 글자 (J03 "8/20", J05 "8자리")
 * @param isError 오류 상태. 테두리 3px 빨강, 오른쪽에 오류 아이콘
 */
@Composable
fun BukkuTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val textColor = BukkuTheme.colors.textPrimary

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = BukkuTheme.typography.textBody.copy(color = textColor),
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        // TODO: 디자이너 답변 오면 입력 중(포커스) 모양 반영
        cursorBrush = SolidColor(if (isError) FieldErrorColor else textColor),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp) // 기본은 피그마 56, 글꼴을 크게 하면 늘어남
                    .border(
                        width = if (isError) 3.dp else 1.dp,
                        color = if (isError) FieldErrorColor else FieldBorderColor,
                        shape = FieldShape,
                    )
                    .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    innerTextField()
                }
                when {
                    isError -> {
                        // 아이콘 파일 색(#B3261E)이 피그마 값이라 tint 없이 그대로 사용
                        Image(
                            painter = painterResource(Res.drawable.ic_profilecreate_error_24),
                            contentDescription = null,
                            modifier = Modifier.padding(start = 16.dp, end = 12.dp),
                        )
                    }

                    trailingText != null -> {
                        BukkuText(
                            text = trailingText,
                            modifier = Modifier.padding(start = 8.dp, end = 20.dp),
                            style = BukkuTheme.typography.textMicro,
                            color = BukkuTheme.colors.textSecondary,
                        )
                    }

                    // 오른쪽에 아무것도 없을 때도 왼쪽처럼 16 띄워서 글자가 테두리에 붙지 않게 함
                    else -> Spacer(modifier = Modifier.width(16.dp))
                }
            }
        },
    )
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun BukkuTextFieldPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BukkuTextField(
                value = "부꾸부꾸 기획팟",
                onValueChange = {},
                trailingText = "8/20",
            )
            BukkuTextField(
                value = "48271935",
                onValueChange = {},
                trailingText = "8자리",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            BukkuTextField(
                value = "세림",
                onValueChange = {},
                isError = true,
            )
            BukkuTextField(
                value = "",
                onValueChange = {},
            )
        }
    }
}
