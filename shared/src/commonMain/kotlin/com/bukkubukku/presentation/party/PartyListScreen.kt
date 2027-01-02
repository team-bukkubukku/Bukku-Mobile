package com.bukkubukku.presentation.party

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bukkubukku.core.designsystem.component.BukkuIconButton
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.preview.ScreenPreview
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.party.component.PartyActionCard
import com.bukkubukku.presentation.party.component.PartyCard
import com.bukkubukku.presentation.party.component.PartyListEmptyContent
import com.bukkubukku.presentation.party.component.PartySkeletonCard
import com.bukkubukku.presentation.party.component.PartySkeletonType
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_gear_22
import com.bukkubukku.resources.ic_party_enter_22
import com.bukkubukku.resources.ic_party_plus_22
import com.bukkubukku.resources.party_list_create_caption
import com.bukkubukku.resources.party_list_create_title
import com.bukkubukku.resources.party_list_join_caption
import com.bukkubukku.resources.party_list_join_title
import com.bukkubukku.resources.party_list_section_joined
import com.bukkubukku.resources.party_list_setting
import com.bukkubukku.resources.party_list_title
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun PartyListRoute(
    navigateToPartyCreate: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PartyListViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PartyListScreen(
        uiState = uiState,
        // TODO: D01-1 설정, J05 코드 입력, C01 파티 홈 화면이 생기면 연결
        onSettingClick = {},
        onCreateClick = navigateToPartyCreate,
        onJoinClick = {},
        onPartyClick = {},
        modifier = modifier,
    )
}

@Composable
private fun PartyListScreen(
    uiState: PartyListUiState,
    onSettingClick: () -> Unit,
    onCreateClick: () -> Unit,
    onJoinClick: () -> Unit,
    onPartyClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 30.dp, end = 20.dp, bottom = 20.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BukkuText(
                    text = stringResource(Res.string.party_list_title),
                    modifier = Modifier.weight(1f),
                    style = BukkuTheme.typography.titlePage,
                    color = BukkuTheme.colors.textPrimary,
                )
                BukkuIconButton(
                    icon = Res.drawable.ic_gear_22,
                    contentDescription = stringResource(Res.string.party_list_setting),
                    onClick = onSettingClick,
                )
            }
        }
        item {
            PartyActionCard(
                icon = Res.drawable.ic_party_plus_22,
                title = stringResource(Res.string.party_list_create_title),
                caption = stringResource(Res.string.party_list_create_caption),
                onClick = onCreateClick,
                modifier = Modifier.padding(top = 18.dp),
            )
        }
        item {
            PartyActionCard(
                icon = Res.drawable.ic_party_enter_22,
                title = stringResource(Res.string.party_list_join_title),
                caption = stringResource(Res.string.party_list_join_caption),
                onClick = onJoinClick,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        item {
            BukkuText(
                text = stringResource(Res.string.party_list_section_joined),
                modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 8.dp),
                style = BukkuTheme.typography.textLabel,
                color = BukkuTheme.colors.textSecondary,
            )
        }
        if (uiState.isLoading) {
            // 01-01-2(J07) 불러오는 중: 응답 전에는 빈 상태를 보여주지 않음
            item {
                PartySkeletonCard(
                    type = PartySkeletonType.Active,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
            item {
                PartySkeletonCard(
                    type = PartySkeletonType.Waiting,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
        } else if (uiState.parties.isEmpty()) {
            item {
                // 피그마: "참여 중인 파티" 아래 80 (라벨 아래 여백 8 + 72)
                PartyListEmptyContent(modifier = Modifier.padding(top = 72.dp))
            }
        } else {
            items(
                items = uiState.parties,
                key = { party -> party.partyId },
            ) { party ->
                PartyCard(
                    party = party,
                    onClick = { onPartyClick(party.partyId) },
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
        }
    }
}

@ScreenPreview
@Composable
private fun PartyListScreenPreview() {
    BukkuTheme {
        PartyListScreen(
            uiState = PartyListUiState.dummy,
            onSettingClick = {},
            onCreateClick = {},
            onJoinClick = {},
            onPartyClick = {},
            modifier = Modifier.background(BukkuTheme.colors.gradientScreen),
        )
    }
}

@ScreenPreview
@Composable
private fun PartyListScreenEmptyPreview() {
    BukkuTheme {
        PartyListScreen(
            uiState = PartyListUiState(),
            onSettingClick = {},
            onCreateClick = {},
            onJoinClick = {},
            onPartyClick = {},
            modifier = Modifier.background(BukkuTheme.colors.gradientScreen),
        )
    }
}

@ScreenPreview
@Composable
private fun PartyListScreenLoadingPreview() {
    BukkuTheme {
        PartyListScreen(
            uiState = PartyListUiState(isLoading = true),
            onSettingClick = {},
            onCreateClick = {},
            onJoinClick = {},
            onPartyClick = {},
            modifier = Modifier.background(BukkuTheme.colors.gradientScreen),
        )
    }
}

