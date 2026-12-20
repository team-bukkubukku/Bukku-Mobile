package com.bukkubukku.presentation.main.navigation

import com.bukkubukku.presentation.home.navigation.Home
import com.bukkubukku.presentation.minihome.navigation.MyMiniHome
import com.bukkubukku.presentation.party.navigation.PartyList
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.tab_home
import com.bukkubukku.resources.tab_my_minihome
import com.bukkubukku.resources.tab_party_list
import org.jetbrains.compose.resources.StringResource

enum class MainTab(
    val label: StringResource,
    val route: Route,
) {
    PARTY_LIST(Res.string.tab_party_list, PartyList),
    HOME(Res.string.tab_home, Home),
    MY_MINIHOME(Res.string.tab_my_minihome, MyMiniHome),
}
