package com.bukkubukku.presentation.main.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import androidx.savedstate.read
import com.bukkubukku.presentation.dressroom.navigation.navigateToMyDressroom
import com.bukkubukku.presentation.home.navigation.navigateToHome
import com.bukkubukku.presentation.intro.navigation.Intro
import com.bukkubukku.presentation.party.navigation.PartyList
import com.bukkubukku.presentation.party.navigation.navigateToPartyList

class MainNavigator(
    val navController: NavHostController,
    val startDestination: Route,
) {
    var transition: ScreenTransition = ScreenTransition.SLIDE
        private set

    init {
        navController.addOnDestinationChangedListener { _, _, _ ->
            transition = ScreenTransition.SLIDE
        }
    }

    /**
     * 하단 탭 화면으로 이동하는 함수
     *
     * 다른 탭으로 갈 때 보던 화면과 상태 저장, 돌아오면 그대로 복원
     * 하단 바에서 탭을 눌렀을 때 사용
     *
     * @param tab 이동할 탭
     */
    fun navigateToTab(tab: MainTab) {
        if (navController.currentDestination?.hasRoute(tab.routeClass) == true) return
        val partyId = currentPartyId() ?: return
        navigateWith(ScreenTransition.TAB_FADE) {
            val returnedToTab = navController.popBackStack(tab.routeClass, inclusive = false)
            if (!returnedToTab) navigateToTabScreen(tab, partyId)
        }
    }

    /**
     * 파티 홈으로 들어가는 함수
     *
     * 이전 파티에서 보던 탭 상태는 초기화
     * 파티 목록에서 파티를 선택했을 때 사용
     *
     * @param partyId 들어갈 파티의 id
     */
    fun enterParty(partyId: Long) {
        clearTabStates()
        navController.navigateToHome(partyId, navOptions { popUpTo<PartyList>() })
    }

    /**
     * 현재 화면을 닫고 새 화면으로 바꾸는 함수
     *
     * 스플래시처럼 뒤로 가기로 돌아오지 않는 화면에서 사용
     *
     * @param route 새로 보여줄 화면
     */
    fun replaceCurrentScreen(route: Route) {
        val currentId = navController.currentDestination?.id ?: return
        navigateWith(ScreenTransition.AUTO_FADE) {
            navController.navigate(route) {
                popUpTo(currentId) { inclusive = true }
            }
        }
    }

    /**
     * 열려 있던 화면을 모두 닫고 새 화면으로 바꾸는 함수
     *
     * 로그인, 회원가입, 로그아웃, 계정 탈퇴를 마쳤을 때 사용
     *
     * @param route 새로 보여줄 화면
     */
    fun replaceAllScreens(route: Route) {
        navigateWith(ScreenTransition.AUTO_FADE) {
            clearTabStates()
            navController.navigate(route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    private fun navigateToTabScreen(tab: MainTab, partyId: Long) {
        val tabNavOptions = navOptions {
            popUpTo<PartyList> { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
        when (tab) {
            MainTab.PARTY_LIST -> navController.navigateToPartyList(tabNavOptions)
            MainTab.HOME -> navController.navigateToHome(partyId, tabNavOptions)
            MainTab.MY_DRESSROOM -> navController.navigateToMyDressroom(partyId, tabNavOptions)
        }
    }

    private fun currentPartyId(): Long? =
        navController.currentBackStackEntry?.arguments?.read { getLongOrNull(PartyRoute::partyId.name) }

    private fun clearTabStates() {
        val tabsInParty = MainTab.entries - MainTab.PARTY_LIST
        tabsInParty.forEach { tab -> navController.clearBackStack(tab.routeClass) }
    }

    private inline fun navigateWith(transition: ScreenTransition, navigate: () -> Unit) {
        val entryId = navController.currentBackStackEntry?.id
        navigate()
        if (navController.currentBackStackEntry?.id != entryId) this.transition = transition
    }
}

@Composable
fun rememberMainNavigator(
    navController: NavHostController = rememberNavController(),
): MainNavigator = remember(navController) {
    MainNavigator(navController, startDestination = Intro)
}
