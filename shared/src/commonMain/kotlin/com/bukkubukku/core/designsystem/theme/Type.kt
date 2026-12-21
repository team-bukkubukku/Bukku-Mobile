package com.bukkubukku.core.designsystem.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.galmuri11_bold
import com.bukkubukku.resources.galmuri11_regular
import com.bukkubukku.resources.pretendard_bold
import com.bukkubukku.resources.pretendard_medium
import com.bukkubukku.resources.pretendard_regular
import org.jetbrains.compose.resources.Font

@Immutable
data class BukkuTypography(
    val titleHero: TextStyle,
    val titlePage: TextStyle,
    val titleSection: TextStyle,
    val titleSmall: TextStyle,
    val titleWindow: TextStyle,
    val titleAction: TextStyle,
    val textBodyStrong: TextStyle,
    val textBody: TextStyle,
    val textLabelStrong: TextStyle,
    val textLabel: TextStyle,
    val textCaption: TextStyle,
    val textMicro: TextStyle,
    val textMicroLabel: TextStyle,
    val numberTag: TextStyle,
    val numberDisplay: TextStyle,
    val textEnSmall: TextStyle,
    val textHeading: TextStyle,
)

private const val GALMURI11_LINE_GAP_EM = 200f / 1200f

internal expect fun platformLineHeight(
    lineHeight: TextUnit,
    fontSize: TextUnit,
    fontLineGapEm: Float,
): TextUnit

internal expect val platformLineBreak: LineBreak

private fun bukkuTextStyle(
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit,
    fontLineGapEm: Float = 0f,
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = platformLineHeight(lineHeight, fontSize, fontLineGapEm),
    letterSpacing = letterSpacing,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
    lineBreak = platformLineBreak,
    localeList = LocaleList("ko-KR"),
)

@Composable
internal fun rememberBukkuTypography(): BukkuTypography {
    val galmuri11 = FontFamily(
        Font(Res.font.galmuri11_regular, FontWeight.Normal),
        Font(Res.font.galmuri11_bold, FontWeight.Bold),
    )
    val pretendard = FontFamily(
        Font(Res.font.pretendard_regular, FontWeight.Normal),
        Font(Res.font.pretendard_medium, FontWeight.Medium),
        Font(Res.font.pretendard_bold, FontWeight.Bold),
    )

    return remember(galmuri11, pretendard) {
        BukkuTypography(
            titleHero = bukkuTextStyle(
                fontFamily = galmuri11,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 46.sp,
                letterSpacing = 0.em,
                fontLineGapEm = GALMURI11_LINE_GAP_EM,
            ),
            titlePage = bukkuTextStyle(
                fontFamily = galmuri11,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 34.sp,
                letterSpacing = 0.em,
                fontLineGapEm = GALMURI11_LINE_GAP_EM,
            ),
            titleSection = bukkuTextStyle(
                fontFamily = galmuri11,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 1.4.em,
                letterSpacing = 0.em,
                fontLineGapEm = GALMURI11_LINE_GAP_EM,
            ),
            titleSmall = bukkuTextStyle(
                fontFamily = galmuri11,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 1.5.em,
                letterSpacing = 0.em,
                fontLineGapEm = GALMURI11_LINE_GAP_EM,
            ),
            titleWindow = bukkuTextStyle(
                fontFamily = galmuri11,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.em,
                fontLineGapEm = GALMURI11_LINE_GAP_EM,
            ),
            titleAction = bukkuTextStyle(
                fontFamily = galmuri11,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.em,
                fontLineGapEm = GALMURI11_LINE_GAP_EM,
            ),
            textBodyStrong = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 1.5.em,
                letterSpacing = (-0.03).em,
            ),
            textBody = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 1.5.em,
                letterSpacing = (-0.03).em,
            ),
            textLabelStrong = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.03).em,
            ),
            textLabel = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.03).em,
            ),
            textCaption = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.03).em,
            ),
            textMicro = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = (-0.03).em,
            ),
            textMicroLabel = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = (-0.03).em,
            ),
            numberTag = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.03).em,
            ),
            numberDisplay = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 1.5.em,
                letterSpacing = (-0.03).em,
            ),
            textEnSmall = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 1.5.em,
                letterSpacing = (-0.01).em,
            ),
            textHeading = bukkuTextStyle(
                fontFamily = pretendard,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 1.5.em,
                letterSpacing = (-0.03).em,
            ),
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BukkuTypographyPreview() {
    BukkuTheme {
        val typography = BukkuTheme.typography
        val samples = listOf(
            Triple("titleHero", typography.titleHero, "Bukku Bukku"),
            Triple("titlePage", typography.titlePage, "내 파티"),
            Triple("titleSection", typography.titleSection, "친구의 드레스룸"),
            Triple("titleSmall", typography.titleSmall, "받은 코디"),
            Triple("titleWindow", typography.titleWindow, "my_closet.exe"),
            Triple("titleAction", typography.titleAction, "파티 만들기"),
            Triple("textBodyStrong", typography.textBodyStrong, "카카오톡으로 초대하기"),
            Triple("textBody", typography.textBody, "친구가 골라준 오늘 코디~"),
            Triple(
                "textBody 줄바꿈",
                typography.textBody,
                "파티 친구는 서로의 캐릭터에 옷을 입혀줄 수 있어요. 남긴 코디와 방명록은 같은 파티 친구에게만 보여요.",
            ),
            Triple("textLabelStrong", typography.textLabelStrong, "진행 중 2"),
            Triple("textLabel", typography.textLabel, "(필수) 서비스 이용약관"),
            Triple("textCaption", typography.textCaption, "코디 도착 소식만 보내용"),
            Triple("textMicro", typography.textMicro, "2/10"),
            Triple("textMicroLabel", typography.textMicroLabel, "내 드레스룸"),
            Triple("numberTag", typography.numberTag, "No.04"),
            Triple("numberDisplay", typography.numberDisplay, "D-13"),
            Triple("textEnSmall", typography.textEnSmall, "bukku://dressroom"),
            Triple("textHeading", typography.textHeading, "+ ✕"),
        )
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            samples.forEach { (name, style, text) ->
                Column {
                    BukkuText(
                        text = name,
                        style = typography.textCaption,
                        color = BukkuTheme.colors.textSecondary,
                    )
                    BukkuText(
                        text = text,
                        style = style,
                        color = BukkuTheme.colors.textPrimary,
                    )
                }
            }
        }
    }
}
