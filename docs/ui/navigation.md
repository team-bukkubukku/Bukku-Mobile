# Navigation

## Route

Each screen owns its route in `navigation/XxxNavigation.kt` (see `party/navigation/PartyListNavigation.kt`). `MainNavHost` only calls `xxxNavGraph()` and connects the lambdas.

```kotlin
// presentation/xxx/navigation/XxxNavigation.kt
@Serializable
data object Xxx : Route

fun NavController.navigateToXxx(navOptions: NavOptions? = null) {
    navigate(Xxx, navOptions)
}

fun NavGraphBuilder.xxxNavGraph(
    paddingValues: PaddingValues,
    navigateToDetail: (Long) -> Unit,
) {
    composable<Xxx> {
        XxxRoute(
            navigateToDetail = navigateToDetail,
            modifier = Modifier.padding(paddingValues),
        )
    }
}

// 인자 있는 화면: Route가 id를 받고, 화면에서 불러옴
@Serializable
data class Detail(val id: Long) : Route

fun NavController.navigateToDetail(id: Long) {
    navigate(Detail(id))
}

fun NavGraphBuilder.detailNavGraph(
    paddingValues: PaddingValues,
    navigateUp: () -> Unit,
) {
    composable<Detail> { backStackEntry ->
        val detail = backStackEntry.toRoute<Detail>()
        DetailRoute(
            id = detail.id,
            navigateUp = navigateUp,
            modifier = Modifier.padding(paddingValues),
        )
    }
}

// DetailRoute 안
LaunchedEffect(id) { viewModel.getDetail(id) }
```

```kotlin
// MainNavHost
xxxNavGraph(
    paddingValues = paddingValues,
    navigateToDetail = { id -> navigator.navController.navigateToDetail(id) },
)
detailNavGraph(
    paddingValues = paddingValues,
    navigateUp = navigator.navController::navigateUp,
)
```

## Bottom Bar

Screens with the bottom bar (party home, my dressing room, friend dressing room) wrap their route in `BottomBarScaffold` inside their own `xxxNavGraph`, and get `navigateToTab` from `MainNavHost`. A screen that is not a tab, like friend dressing room (`FriendDressroomNavigation.kt`), does the same and needs nothing in `MainTab`. Use the padding `BottomBarScaffold` gives instead of `paddingValues`. A new bottom tab also needs an entry in `MainTab` and its own item in `MainBottomBar`. An entry in `MainTab` alone does not show up in the bar.

Between two screens that both have the bar, the bar stays in place and only the content moves. When the other screen has no bar, the bar slides and swipes back with its screen.

```kotlin
// 하단 바가 있는 화면
fun NavGraphBuilder.xxxNavGraph(
    paddingValues: PaddingValues,
    navigateToTab: (MainTab) -> Unit,
) {
    composable<Xxx> {
        BottomBarScaffold(
            paddingValues = paddingValues,
            onTabClick = navigateToTab,
        ) { contentPadding ->
            XxxRoute(
                modifier = Modifier.padding(contentPadding),
            )
        }
    }
}

// MainNavHost
xxxNavGraph(
    paddingValues = paddingValues,
    navigateToTab = navigator::navigateToTab,
)
```

## Moving Between Screens

Transitions are set once in `MainNavHost` (`ScreenTransition.kt`). Don't pass `enterTransition` or `exitTransition` to `composable`.

| Move | Call | Transition |
| --- | --- | --- |
| Next screen | `navController.navigateToXxx()` | Push left, 280ms |
| Back, close | `navController.navigateUp()`, system back | Push right, 280ms |
| Enter a party | `navigator.enterParty()`, clears the tab states of the previous party | Push left, 280ms |
| Bottom tab | `navigator.navigateToTab(tab)` | Dissolve, 150ms. Only the screen on top fades |
| Automatic move (splash to login) | `navigator.replaceCurrentScreen(Xxx)`, removes the current screen from the back stack | Dissolve, 300ms |
| Login, signup, logout, account deletion | `navigator.replaceAllScreens(Xxx)`, removes every screen from the back stack | Dissolve, 300ms |

## Don't / Do

| Don't | Do |
| --- | --- |
| `navController` inside a Screen | `navigateToXxx` lambdas on the Route |
| `composable<Xxx> { }` written in `MainNavHost` | `xxxNavGraph()` in the screen's `navigation/` |
