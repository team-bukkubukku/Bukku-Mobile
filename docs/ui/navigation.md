# Navigation

## Route

Each screen owns its route in `navigation/XxxNavigation.kt` (see `party/navigation/PartyListNavigation.kt`). `MainNavHost` only calls `xxxNavGraph()` and connects the lambdas.

```kotlin
// presentation/xxx/navigation/XxxNavigation.kt
@Serializable
data object Xxx : Route

fun NavController.navigateToXxx(builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(Xxx, builder)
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

// 인자 있는 화면: Route가 id를 받고, ViewModel에서 꺼냄
@Serializable
data class Detail(val id: Long) : Route

fun NavController.navigateToDetail(id: Long, builder: NavOptionsBuilder.() -> Unit = {}) {
    navigateSingleTop(Detail(id), builder)
}

fun NavGraphBuilder.detailNavGraph(
    paddingValues: PaddingValues,
    navigateUp: () -> Unit,
) {
    composable<Detail> {
        DetailRoute(
            navigateUp = navigateUp,
            modifier = Modifier.padding(paddingValues),
        )
    }
}

// DetailViewModel
@Inject
@ViewModelKey
@ContributesIntoMap(ViewModelScope::class)
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val detailRepository: DetailRepository,
) : ViewModel() {
    private val id = savedStateHandle.toRoute<Detail>().id

    fun getDetail() { /* id로 불러옴 */ }
}

// DetailRoute 안
LaunchedEffect(Unit) { viewModel.getDetail() }
```

A ViewModel that takes `SavedStateHandle` uses `ViewModelScope` instead of `AppScope`. With `AppScope` the build fails (`No binding found for SavedStateHandle`). The screen still gets it with `metroViewModel()`.

```kotlin
// MainNavHost
xxxNavGraph(
    paddingValues = paddingValues,
    navigateToDetail = { id -> navigator.navController.navigateToDetail(id) },
)
detailNavGraph(
    paddingValues = paddingValues,
    navigateUp = { navigator.navigateUp<Detail>() },
)
```

## Bottom Bar

Screens with the bottom bar (party home, my dressing room, friend dressing room) wrap their route in `BottomBarScaffold` inside their own `xxxNavGraph`, and get `navigateToTab` from `MainNavHost`. A screen that is not a tab, like friend dressing room (`FriendDressroomNavigation.kt`), does the same and needs nothing in `MainTab`. Use the padding `BottomBarScaffold` gives instead of `paddingValues`. A new bottom tab also needs an entry in `MainTab`, a branch in `MainNavigator.navigateToTabScreen`, and its own item in `MainBottomBar`. Without the branch the build fails. Without the item the tab does not show up in the bar.

Between two screens that both have the bar, the bar stays in place and only the content moves. When the other screen has no bar, the bar slides and swipes back with its screen.

```kotlin
// 하단 바가 있는 화면
@Serializable
data class Xxx(override val partyId: Long) : PartyRoute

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

## Party ID

Every screen inside a party gets `partyId` through its route. Don't keep the current party in a shared object. The ViewModel reads it from `SavedStateHandle` and uses it for API calls and for opening the next screen (`XxxUiEffect.NavigateToDetail(partyId)`). A screen with the bottom bar uses `PartyRoute` (`data class Home(override val partyId: Long) : PartyRoute`), and `navigateToTab` passes its `partyId` on to the next tab.

## Moving Between Screens

Transitions are set once in `MainNavHost` (`ScreenTransition.kt`). Don't pass `enterTransition` or `exitTransition` to `composable`.

| Move | Call | Transition |
| --- | --- | --- |
| Next screen | `navController.navigateToXxx()`, built on `navigateSingleTop` so a double tap does not open it twice | Push left, 280ms |
| Back, close | `navigator.navigateUp<Xxx>()` with the route of the screen that closes, system back | Push right, 280ms |
| Enter a party | `navigator.navigateToParty(partyId)`, clears the tab states of the previous party | Push left, 280ms |
| Bottom tab | `navigator.navigateToTab(tab)` | Dissolve, 150ms. Only the screen on top fades |
| After intro, login, signup, logout, account deletion | `navigator.navigateAndClearStack(Xxx)`, removes every screen from the back stack | Dissolve, 300ms |

With `navigateSingleTop`, opening a screen from itself with another id (one detail to another) keeps showing the old one. Pass `{ launchSingleTop = false }` for that move. No screen does this yet. With two of the same screen stacked, a double tap on `navigateUp<Xxx>()` closes both, so close that screen by its back stack entry instead.

## Don't / Do

| Don't | Do |
| --- | --- |
| `navController` inside a Screen | `navigateToXxx` lambdas on the Route |
| Route argument passed through `XxxRoute` to the ViewModel | `savedStateHandle.toRoute<Xxx>()` in the ViewModel |
| `navigate(Xxx)` in `navigateToXxx` (a double tap opens two screens) | `navigateSingleTop(Xxx)` |
| `navController.navigateUp()` (a double tap closes two screens or restarts the Android app) | `navigator.navigateUp<Xxx>()` |
| `composable<Xxx> { }` written in `MainNavHost` | `xxxNavGraph()` in the screen's `navigation/` |
