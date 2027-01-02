package com.bukkubukku.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_dialog_check_40
import com.bukkubukku.resources.ic_dialog_error_40
import com.bukkubukku.resources.ic_dialog_info_40
import com.bukkubukku.resources.ic_dialog_info_red_40
import com.bukkubukku.resources.ic_setting_warning_40
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

enum class BukkuDialogIcon(
    internal val resource: DrawableResource,
) {
    Error(Res.drawable.ic_dialog_error_40),
    Warning(Res.drawable.ic_setting_warning_40),
    Check(Res.drawable.ic_dialog_check_40),
    Info(Res.drawable.ic_dialog_info_40),
    InfoRed(Res.drawable.ic_dialog_info_red_40),
}

private val DialogShape = RoundedCornerShape(14.dp)
private val DialogDimColor = Color(0x591F2A37)
private val DialogDividerColor = Color(0xFFDDE2E9)

internal expect fun platformDialogProperties(dimColor: Color): DialogProperties

/**
 * 화면 가운데에 뜨는 확인, 안내 다이얼로그
 *
 * 나가기, 지우기, 신고 확인과 완료, 오류 안내에 사용
 *
 * @param icon 제목 왼쪽 아이콘
 * @param title 제목
 * @param primaryText 오른쪽 주요 버튼 글자. 보조 버튼이 없으면 한 줄 전체 너비
 * @param onPrimaryClick 주요 버튼을 눌렀을 때 할 일
 * @param onDismissRequest 바깥을 누르거나 뒤로 갈 때 할 일
 * @param body 본문. 없으면 제목만 표시
 * @param primaryType 주요 버튼 종류. 지우기, 파티 나가기, 탈퇴는 Danger
 * @param secondaryText 왼쪽 보조 버튼 글자. 없으면 버튼 1개
 * @param onSecondaryClick 보조 버튼을 눌렀을 때 할 일. 기본값은 onDismissRequest
 */
@Composable
fun BukkuDialog(
    icon: BukkuDialogIcon,
    title: String,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    body: String? = null,
    primaryType: BukkuButtonType = BukkuButtonType.Primary,
    secondaryText: String? = null,
    onSecondaryClick: () -> Unit = onDismissRequest,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = platformDialogProperties(DialogDimColor),
    ) {
        DialogContent(
            icon = icon,
            title = title,
            primaryText = primaryText,
            onPrimaryClick = onPrimaryClick,
            body = body,
            primaryType = primaryType,
            secondaryText = secondaryText,
            onSecondaryClick = onSecondaryClick,
            modifier = modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun DialogContent(
    icon: BukkuDialogIcon,
    title: String,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    body: String?,
    primaryType: BukkuButtonType,
    secondaryText: String?,
    onSecondaryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(max = 344.dp)
            .background(BukkuTheme.colors.bgWindow, DialogShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 36.dp, end = 20.dp, bottom = 21.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DialogIcon(icon = icon)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BukkuText(
                    text = title,
                    style = BukkuTheme.typography.titleSection,
                    color = BukkuTheme.colors.textPrimary,
                )
                if (body != null) {
                    BukkuText(
                        text = body,
                        style = BukkuTheme.typography.textBody,
                        color = BukkuTheme.colors.textPrimary,
                    )
                }
            }
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = DialogDividerColor,
        )
        Row(
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (secondaryText != null) {
                BukkuButton(
                    text = secondaryText,
                    onClick = onSecondaryClick,
                    modifier = Modifier.weight(1f),
                    type = BukkuButtonType.Glass,
                )
            }
            BukkuButton(
                text = primaryText,
                onClick = onPrimaryClick,
                modifier = Modifier.weight(1f),
                type = primaryType,
            )
        }
    }
}

@Composable
private fun DialogIcon(
    icon: BukkuDialogIcon,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(icon.resource),
        contentDescription = null,
        modifier = modifier
            .size(40.dp)
            .then(
                if (icon == BukkuDialogIcon.Warning) {
                    Modifier
                } else {
                    Modifier.dropShadow(CircleShape, BukkuTheme.shadows.shadowSmall)
                },
            ),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFA5AAAF, widthDp = 412, heightDp = 1500)
@Composable
private fun BukkuDialogPreview() {
    BukkuTheme {
        DialogSamples()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFA5AAAF, widthDp = 360, heightDp = 1500)
@Composable
private fun BukkuDialogNarrowPreview() {
    BukkuTheme {
        DialogSamples()
    }
}

@Composable
private fun DialogSamples() {
    Column(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DialogContent(
            icon = BukkuDialogIcon.Error,
            title = "부꾸부꾸 기획팟에서\n나갈까요?",
            primaryText = "나가기",
            onPrimaryClick = {},
            body = "받은 코디와 방명록은 모두 사라져요.\n다시 초대받아 들어와도 복구되지 않아요.",
            primaryType = BukkuButtonType.Danger,
            secondaryText = "취소",
            onSecondaryClick = {},
        )
        DialogContent(
            icon = BukkuDialogIcon.Warning,
            title = "꾸미던 걸 두고 나갈까요?",
            primaryText = "계속 꾸미기",
            onPrimaryClick = {},
            body = "지금 나가면 입힌 옷이 저장되지 않아요.\n‘갈아입히기’를 누르면 상희에게 바로 보여요.",
            primaryType = BukkuButtonType.Primary,
            secondaryText = "나가기",
            onSecondaryClick = {},
        )
        DialogContent(
            icon = BukkuDialogIcon.Check,
            title = "이미지를 저장했어요",
            primaryText = "확인",
            onPrimaryClick = {},
            body = "갤러리에서 바로 볼 수 있어요",
            primaryType = BukkuButtonType.Primary,
            secondaryText = null,
            onSecondaryClick = {},
        )
        DialogContent(
            icon = BukkuDialogIcon.Info,
            title = "신고 접수 완료!",
            primaryText = "돌아가기",
            onPrimaryClick = {},
            body = null,
            primaryType = BukkuButtonType.Primary,
            secondaryText = null,
            onSecondaryClick = {},
        )
        DialogContent(
            icon = BukkuDialogIcon.InfoRed,
            title = "이미 참여 중인\n파티입니다.",
            primaryText = "파티로 가기",
            onPrimaryClick = {},
            body = "‘부꾸부꾸 기획팟’에 이미 들어가 있어요.\n파티 목록에서 바로 들어갈 수 있어요.",
            primaryType = BukkuButtonType.Primary,
            secondaryText = "닫기",
            onSecondaryClick = {},
        )
    }
}
