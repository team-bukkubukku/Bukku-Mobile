package com.bukkubukku.presentation.party.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_party_users_36
import com.bukkubukku.resources.party_list_empty_caption
import com.bukkubukku.resources.party_list_empty_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun PartyListEmptyContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PartyIconOrb(icon = Res.drawable.ic_party_users_36)
        BukkuText(
            text = stringResource(Res.string.party_list_empty_title),
            modifier = Modifier.padding(top = 16.dp),
            style = BukkuTheme.typography.titlePage,
            color = BukkuTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        BukkuText(
            text = stringResource(Res.string.party_list_empty_caption),
            modifier = Modifier.padding(top = 14.dp),
            style = BukkuTheme.typography.textBody,
            color = BukkuTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PartyListEmptyContentPreview() {
    BukkuTheme {
        Box(
            modifier = Modifier
                .background(BukkuTheme.colors.gradientScreen)
                .padding(vertical = 40.dp, horizontal = 20.dp),
        ) {
            PartyListEmptyContent()
        }
    }
}
