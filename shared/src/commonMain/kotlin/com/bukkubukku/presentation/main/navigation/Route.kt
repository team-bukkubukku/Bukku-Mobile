package com.bukkubukku.presentation.main.navigation

interface Route

/**
 * 파티 안에서 보는 화면의 Route
 *
 * 하단 바가 있는 화면에서 사용
 */
interface PartyRoute : Route {
    val partyId: Long
}
