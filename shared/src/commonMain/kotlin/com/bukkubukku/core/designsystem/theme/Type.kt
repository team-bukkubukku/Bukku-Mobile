package com.bukkubukku.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.galmuri11_bold
import com.bukkubukku.resources.galmuri11_regular
import com.bukkubukku.resources.galmurimono11_regular
import com.bukkubukku.resources.pretendard_bold
import com.bukkubukku.resources.pretendard_regular
import com.bukkubukku.resources.pretendard_semibold
import org.jetbrains.compose.resources.Font

@Immutable
data class BukkuTypography(
    val display: TextStyle,
    val headline: TextStyle,
    val screenTitle: TextStyle,
    val title: TextStyle,
    val subtitle: TextStyle,
    val itemName: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle,
    val caption: TextStyle,
    val buttonLarge: TextStyle,
    val button: TextStyle,
    val buttonSmall: TextStyle,
    val tab: TextStyle,
    val logo: TextStyle,
    val scoreLarge: TextStyle,
    val score: TextStyle,
    val counter: TextStyle,
    val decoLarge: TextStyle,
    val deco: TextStyle,
)

private fun bukkuTextStyle(
    fontFamily: FontFamily,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit,
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
)

private fun pretendardTextStyle(
    fontFamily: FontFamily,
    fontSize: TextUnit,
    lineHeight: TextUnit,
): TextStyle = bukkuTextStyle(
    fontFamily = fontFamily,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = (-0.02).em,
)

// 픽셀 폰트라 자간 0 고정
private fun galmuriTextStyle(
    fontFamily: FontFamily,
    fontSize: TextUnit,
    lineHeight: TextUnit,
): TextStyle = bukkuTextStyle(
    fontFamily = fontFamily,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = 0.em,
)

@Composable
internal fun rememberBukkuTypography(): BukkuTypography {
    val pretendardBold = FontFamily(Font(Res.font.pretendard_bold, FontWeight.Bold))
    val pretendardSemiBold = FontFamily(Font(Res.font.pretendard_semibold, FontWeight.SemiBold))
    val pretendardRegular = FontFamily(Font(Res.font.pretendard_regular, FontWeight.Normal))
    val galmuriBold = FontFamily(Font(Res.font.galmuri11_bold, FontWeight.Bold))
    val galmuriRegular = FontFamily(Font(Res.font.galmuri11_regular, FontWeight.Normal))
    val galmuriMonoRegular = FontFamily(Font(Res.font.galmurimono11_regular, FontWeight.Normal))

    return remember(
        pretendardBold,
        pretendardSemiBold,
        pretendardRegular,
        galmuriBold,
        galmuriRegular,
        galmuriMonoRegular,
    ) {
        BukkuTypography(
            display = pretendardTextStyle(pretendardBold, 28.sp, 36.sp),
            headline = pretendardTextStyle(pretendardBold, 24.sp, 32.sp),
            screenTitle = pretendardTextStyle(pretendardBold, 22.sp, 28.sp),
            title = pretendardTextStyle(pretendardSemiBold, 22.sp, 28.sp),
            subtitle = pretendardTextStyle(pretendardSemiBold, 16.sp, 24.sp),
            itemName = pretendardTextStyle(pretendardSemiBold, 16.sp, 24.sp),
            body = pretendardTextStyle(pretendardRegular, 16.sp, 24.sp),
            bodySmall = pretendardTextStyle(pretendardRegular, 14.sp, 20.sp),
            caption = pretendardTextStyle(pretendardRegular, 12.sp, 16.sp),
            buttonLarge = pretendardTextStyle(pretendardBold, 16.sp, 24.sp),
            button = pretendardTextStyle(pretendardSemiBold, 14.sp, 20.sp),
            buttonSmall = pretendardTextStyle(pretendardSemiBold, 12.sp, 16.sp),
            tab = pretendardTextStyle(pretendardSemiBold, 14.sp, 20.sp),
            logo = galmuriTextStyle(galmuriBold, 44.sp, 56.sp),
            scoreLarge = galmuriTextStyle(galmuriMonoRegular, 33.sp, 44.sp),
            score = galmuriTextStyle(galmuriMonoRegular, 22.sp, 30.sp),
            counter = galmuriTextStyle(galmuriRegular, 11.sp, 16.sp),
            decoLarge = galmuriTextStyle(galmuriRegular, 22.sp, 30.sp),
            deco = galmuriTextStyle(galmuriRegular, 11.sp, 16.sp),
        )
    }
}
