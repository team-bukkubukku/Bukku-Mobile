# Screen

## New Screen

| Step | File | Add |
| --- | --- | --- |
| 1 | `presentation/<screen>/` | `XxxContract.kt`, `XxxScreen.kt`, `XxxViewModel.kt` + `component/` (templates below) |
| 2 | `presentation/<screen>/navigation/XxxNavigation.kt` | `@Serializable data object Xxx : Route` (with args: `data class Xxx(val id: Long) : Route`), `NavController.navigateToXxx()`, `NavGraphBuilder.xxxNavGraph()` |
| 3 | `MainNavHost.kt` | One line: `xxxNavGraph(...)` ([navigation](navigation.md)) |
| 4 | Route of the screen that opens it | `navigateToXxx: () -> Unit` parameter, connected in `MainNavHost` |
| 5 | `XxxViewModel.kt` | `@Inject @ViewModelKey @ContributesIntoMap(AppScope::class)` on the class. When the route has args, `ViewModelScope::class` and `SavedStateHandle` ([navigation](navigation.md#route)) |

| File | Holds |
| --- | --- |
| `XxxContract.kt` | `XxxUiState` (+ `dummy`), `XxxUiEffect` |
| `XxxScreen.kt` | `XxxRoute` + `XxxScreen` + Preview |
| `XxxViewModel.kt` | State, effects, repository calls |
| `component/` | Composables used only in this screen |
| `model/` | UI models used only in this screen (`XxxUiModel`) |
| `navigation/` | `XxxNavigation.kt`: route, `navigateToXxx()`, `xxxNavGraph()` |

## Contract

```kotlin
data class XxxUiState(
    val items: List<XxxUiModel> = emptyList(),
    val isLoading: Boolean = false,
    val isDeleteDialogVisible: Boolean = false, // 다이얼로그 노출은 상태로
) {
    companion object {
        // Preview, 서버 연결 전에 쓰는 예시 데이터
        val dummy = XxxUiState(
            items = listOf(XxxUiModel(id = 1L, title = "예시")),
        )
    }
}

// 한 번만 일어나는 일 (화면 이동, 스낵바). 없는 화면은 만들지 않음
sealed interface XxxUiEffect {
    data class NavigateToDetail(val id: Long) : XxxUiEffect
}
```

## ViewModel

```kotlin
// 생성자 인자는 Metro가 빌드 때 채움
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class XxxViewModel(
    private val xxxRepository: XxxRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(XxxUiState())
    val uiState: StateFlow<XxxUiState> = _uiState.asStateFlow()

    // UiEffect가 있는 화면만 추가
    private val _uiEffect = Channel<XxxUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<XxxUiEffect> = _uiEffect.receiveAsFlow()

    fun onItemClick(id: Long) {
        viewModelScope.launch {
            _uiEffect.send(XxxUiEffect.NavigateToDetail(id))
        }
    }

    fun onDeleteClick() {
        _uiState.update { it.copy(isDeleteDialogVisible = true) }
    }
}
```

API calls: [network](../network/api.md)

## Route, Screen, Preview

```kotlin
@Composable
fun XxxRoute(
    navigateToDetail: (Long) -> Unit, // 화면 이동은 NavHost에서 받은 람다로
    modifier: Modifier = Modifier,
    viewModel: XxxViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is XxxUiEffect.NavigateToDetail -> navigateToDetail(effect.id)
            }
        }
    }

    XxxScreen(
        uiState = uiState,
        onItemClick = viewModel::onItemClick,
        onDeleteClick = viewModel::onDeleteClick,
        modifier = modifier,
    )
}

// ViewModel 없이 상태 + 람다만 받는 순수 UI
@Composable
private fun XxxScreen(
    uiState: XxxUiState,
    onItemClick: (Long) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // ...
}

@ScreenPreview
@Composable
private fun XxxScreenPreview() {
    BukkuTheme {
        XxxScreen(
            uiState = XxxUiState.dummy,
            onItemClick = {},
            onDeleteClick = {},
        )
    }
}
```

## Don't / Do

| Don't | Do |
| --- | --- |
| ViewModel inside `XxxScreen` | ViewModel only in `XxxRoute` (`metroViewModel()`) |
| `XxxViewModel()` called directly | Annotate it (step 5), get it with `metroViewModel()` |
| Snackbar or navigation flag in UiState | `XxxUiEffect` |
| `MutableSharedFlow` for effects | `Channel(Channel.BUFFERED).receiveAsFlow()` |
| Dialog visibility as an effect | `isXxxDialogVisible` in UiState |
| DTO in UiState | UI model in `model/` ([network](../network/api.md)) |
