package com.bukkubukku.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_party_check_14
import org.jetbrains.compose.resources.painterResource

private val ToastAnchorSpacing = 16.dp
private val CheckToastShape = RoundedCornerShape(16.dp)
private val PlainToastShape = CircleShape

@Composable
fun BukkuToastHost(
    modifier: Modifier = Modifier,
) {
    val toastState = LocalBukkuToastState.current
    val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.ime)

    SnackbarHost(
        hostState = toastState.hostState,
        modifier = modifier.layout { measurable, constraints ->
            val anchorHeight = toastState.anchorHeights.values.maxOrNull() ?: 0
            val bottom = maxOf(anchorHeight, bottomInsets.getBottom(this)) + ToastAnchorSpacing.roundToPx()
            val placeable = measurable.measure(constraints.offset(vertical = -bottom))
            layout(placeable.width, placeable.height + bottom) {
                placeable.place(0, 0)
            }
        },
    ) { data ->
        val toast = data.visuals as BukkuToastVisuals
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            BukkuToast(
                message = toast.message,
                type = toast.type,
            )
        }
    }
}

@Composable
private fun BukkuToast(
    message: String,
    type: BukkuToastType,
    modifier: Modifier = Modifier,
) {
    when (type) {
        BukkuToastType.Check -> CheckToast(message = message, modifier = modifier)
        BukkuToastType.Plain -> PlainToast(message = message, modifier = modifier)
    }
}

@Composable
private fun CheckToast(
    message: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .dropShadow(CheckToastShape, BukkuTheme.shadows.shadowToast)
            .background(BukkuTheme.colors.bgToast, CheckToastShape)
            .padding(start = 12.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_party_check_14),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = BukkuTheme.colors.textInverse,
        )
        BukkuText(
            text = message,
            style = BukkuTheme.typography.textLabel,
            color = BukkuTheme.colors.textInverse,
        )
    }
}

@Composable
private fun PlainToast(
    message: String,
    modifier: Modifier = Modifier,
) {
    BukkuText(
        text = message,
        modifier = modifier
            .background(BukkuTheme.colors.textPrimary, PlainToastShape)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        style = BukkuTheme.typography.textLabelStrong,
        color = BukkuTheme.colors.textInverse,
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BukkuToastPreview() {
    BukkuTheme {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            BukkuToast(
                message = "코드를 복사했어요",
                type = BukkuToastType.Check,
            )
            BukkuToast(
                message = "코디를 바꿨어요",
                type = BukkuToastType.Plain,
            )
        }
    }
}
