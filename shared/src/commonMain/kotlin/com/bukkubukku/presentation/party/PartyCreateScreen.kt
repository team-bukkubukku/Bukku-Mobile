package com.bukkubukku.presentation.party

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bukkubukku.core.designsystem.component.BukkuButton
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.component.BukkuTextField
import com.bukkubukku.core.designsystem.component.BukkuTopBar
import com.bukkubukku.core.designsystem.component.BukkuTopBarNavigation
import com.bukkubukku.core.designsystem.preview.ScreenPreview
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.party_create_heading
import com.bukkubukku.resources.party_create_name_count
import com.bukkubukku.resources.party_create_name_label
import com.bukkubukku.resources.party_create_submit
import com.bukkubukku.resources.party_create_title
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun PartyCreateRoute(
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PartyCreateViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PartyCreateScreen(
        uiState = uiState,
        onCloseClick = navigateUp,
        onPartyNameChange = viewModel::onPartyNameChange,
        // TODO: FL1-1 닉네임 입력(프로필 만들기) 화면이 생기면 파티 이름을 넘기며 연결
        onSubmitClick = {},
        modifier = modifier,
    )
}

@Composable
private fun PartyCreateScreen(
    uiState: PartyCreateUiState,
    onCloseClick: () -> Unit,
    onPartyNameChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 키보드가 올라오면 아래 버튼도 키보드 위로 올라감
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        BukkuTopBar(
            title = stringResource(Res.string.party_create_title),
            onNavigationClick = onCloseClick,
            modifier = Modifier.padding(top = 18.dp),
            navigation = BukkuTopBarNavigation.Close,
        )
        // 화면 높이가 모자라면(작은 기기, 키보드, 큰 글씨) 가운데 내용만 스크롤되고 상단 바와 버튼은 고정
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            BukkuText(
                text = stringResource(Res.string.party_create_heading),
                modifier = Modifier.padding(start = 20.dp, top = 24.dp, end = 20.dp),
                style = BukkuTheme.typography.titlePage,
                color = BukkuTheme.colors.textPrimary,
            )
            BukkuText(
                text = stringResource(Res.string.party_create_name_label),
                modifier = Modifier.padding(start = 26.dp, top = 24.dp),
                style = BukkuTheme.typography.textBody,
                color = BukkuTheme.colors.textSecondary,
            )
            // 피그마: 입력칸 폭 368이라 오른쪽 여백 24
            BukkuTextField(
                value = uiState.partyName,
                onValueChange = onPartyNameChange,
                modifier = Modifier.padding(start = 20.dp, top = 8.dp, end = 24.dp),
                trailingText = stringResource(
                    Res.string.party_create_name_count,
                    uiState.partyName.length,
                    PartyCreateUiState.MAX_PARTY_NAME_LENGTH,
                ),
            )
        }
        BukkuButton(
            text = stringResource(Res.string.party_create_submit),
            onClick = onSubmitClick,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            enabled = uiState.isSubmitEnabled,
        )
    }
}

@ScreenPreview
@Composable
private fun PartyCreateScreenPreview() {
    BukkuTheme {
        PartyCreateScreen(
            uiState = PartyCreateUiState.dummy,
            onCloseClick = {},
            onPartyNameChange = {},
            onSubmitClick = {},
            modifier = Modifier.background(BukkuTheme.colors.gradientScreen),
        )
    }
}

@ScreenPreview
@Composable
private fun PartyCreateScreenEmptyPreview() {
    BukkuTheme {
        PartyCreateScreen(
            uiState = PartyCreateUiState(),
            onCloseClick = {},
            onPartyNameChange = {},
            onSubmitClick = {},
            modifier = Modifier.background(BukkuTheme.colors.gradientScreen),
        )
    }
}
