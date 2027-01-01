package com.bukkubukku.presentation.party

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bukkubukku.core.common.platform.rememberCopyText
import com.bukkubukku.core.designsystem.component.BukkuButton
import com.bukkubukku.core.designsystem.component.BukkuButtonType
import com.bukkubukku.core.designsystem.component.BukkuText
import com.bukkubukku.core.designsystem.component.BukkuToastType
import com.bukkubukku.core.designsystem.component.BukkuTopBar
import com.bukkubukku.core.designsystem.component.BukkuTopBarNavigation
import com.bukkubukku.core.designsystem.component.LocalBukkuToastState
import com.bukkubukku.core.designsystem.component.bukkuToastAnchor
import com.bukkubukku.core.designsystem.preview.ScreenPreview
import com.bukkubukku.core.designsystem.theme.BukkuTheme
import com.bukkubukku.presentation.party.component.InviteCodeCard
import com.bukkubukku.presentation.party.component.KakaoShareButton
import com.bukkubukku.presentation.party.component.PartyIconOrb
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_party_sparkle_36
import com.bukkubukku.resources.party_invite_caption
import com.bukkubukku.resources.party_invite_copied
import com.bukkubukku.resources.party_invite_copy
import com.bukkubukku.resources.party_invite_enter
import com.bukkubukku.resources.party_invite_heading
import com.bukkubukku.resources.party_invite_kakao_share
import com.bukkubukku.resources.party_invite_title
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun PartyInviteRoute(
    navigateToParty: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PartyInviteViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val toastState = LocalBukkuToastState.current
    val copiedMessage = stringResource(Res.string.party_invite_copied)
    val copyText = rememberCopyText()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is PartyInviteUiEffect.CopyInviteCode -> {
                    copyText(effect.inviteCode)
                    toastState.show(copiedMessage, BukkuToastType.Check)
                }

                is PartyInviteUiEffect.NavigateToPartyHome -> navigateToParty(effect.partyId)
            }
        }
    }

    PartyInviteScreen(
        uiState = uiState,
        // TODO: 닫기(X)를 눌렀을 때 갈 곳은 기획 확인 후 연결
        onCloseClick = {},
        onCopyClick = viewModel::onCopyClick,
        // TODO: 카카오톡 공유 방식(카카오 SDK, 폰 기본 공유창)이 정해지면 연결
        onShareClick = {},
        onEnterClick = viewModel::onEnterClick,
        modifier = modifier,
    )
}

@Composable
private fun PartyInviteScreen(
    uiState: PartyInviteUiState,
    onCloseClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onEnterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BukkuTopBar(
            title = stringResource(Res.string.party_invite_title),
            onNavigationClick = onCloseClick,
            modifier = Modifier.padding(top = 18.dp),
            navigation = BukkuTopBarNavigation.Close,
        )
        PartyIconOrb(
            icon = Res.drawable.ic_party_sparkle_36,
            modifier = Modifier.padding(top = 140.dp),
        )
        BukkuText(
            text = stringResource(Res.string.party_invite_heading),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 18.dp, end = 20.dp),
            style = BukkuTheme.typography.titlePage,
            color = BukkuTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        // 피그마: 제목 글자 칸이 44라 설명과 10 띄움
        BukkuText(
            text = stringResource(Res.string.party_invite_caption),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 10.dp, end = 20.dp),
            style = BukkuTheme.typography.textBody,
            color = BukkuTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        InviteCodeCard(
            inviteCode = uiState.inviteCode,
            onCopyClick = onCopyClick,
            modifier = Modifier.padding(start = 20.dp, top = 21.dp, end = 20.dp),
        )
        Spacer(modifier = Modifier.weight(1f))
        // 토스트는 이 버튼 16 위에 뜸 (피그마 Toast 위치)
        KakaoShareButton(
            text = stringResource(Res.string.party_invite_kakao_share),
            onClick = onShareClick,
            modifier = Modifier
                .bukkuToastAnchor()
                .padding(horizontal = 20.dp),
        )
        BukkuButton(
            text = stringResource(Res.string.party_invite_copy),
            onClick = onCopyClick,
            modifier = Modifier.padding(start = 20.dp, top = 12.dp, end = 20.dp),
            type = BukkuButtonType.Glass,
        )
        BukkuButton(
            text = stringResource(Res.string.party_invite_enter),
            onClick = onEnterClick,
            modifier = Modifier.padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 24.dp),
        )
    }
}

@ScreenPreview
@Composable
private fun PartyInviteScreenPreview() {
    BukkuTheme {
        PartyInviteScreen(
            uiState = PartyInviteUiState.dummy,
            onCloseClick = {},
            onCopyClick = {},
            onShareClick = {},
            onEnterClick = {},
            modifier = Modifier.background(BukkuTheme.colors.gradientScreen),
        )
    }
}
