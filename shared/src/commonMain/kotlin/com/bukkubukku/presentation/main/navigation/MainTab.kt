package com.bukkubukku.presentation.main.navigation

import com.bukkubukku.presentation.dressroom.navigation.MyDressroom
import com.bukkubukku.presentation.home.navigation.Home
import com.bukkubukku.presentation.party.navigation.PartyList
import com.bukkubukku.resources.Res
import com.bukkubukku.resources.ic_xp_folder_36
import com.bukkubukku.resources.ic_xp_home_36
import com.bukkubukku.resources.ic_xp_minihome_36
import com.bukkubukku.resources.tab_home
import com.bukkubukku.resources.tab_my_dressroom
import com.bukkubukku.resources.tab_party_list
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import kotlin.reflect.KClass

enum class MainTab(
    val label: StringResource,
    val icon: DrawableResource,
    val routeClass: KClass<out Route>,
) {
    PARTY_LIST(Res.string.tab_party_list, Res.drawable.ic_xp_folder_36, PartyList::class),
    HOME(Res.string.tab_home, Res.drawable.ic_xp_home_36, Home::class),
    MY_DRESSROOM(Res.string.tab_my_dressroom, Res.drawable.ic_xp_minihome_36, MyDressroom::class),
}
