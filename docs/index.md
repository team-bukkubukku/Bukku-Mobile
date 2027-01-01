# Bukku Docs

| Working on | Read |
| --- | --- |
| New screen, ViewModel, UiState, UiEffect | [screen](ui/screen.md) |
| Route, moving between screens, bottom bar, transitions | [navigation](ui/navigation.md) |
| API, DTO, error handling | [api](network/api.md) |
| List paging, infinite scroll, search | [paging](network/paging.md) |
| System photo picker, portrait and clothing cutouts | [photo-picker](ui/photo-picker.md) |
| Image upload | [image-upload](network/image-upload.md) |
| Composable, naming, design tokens, Figma values, Preview | [compose](ui/compose.md) |
| Strings, fonts, images (`Res`) | [compose](ui/compose.md#resources) |
| Injecting a class, ViewModel, platform object | [DI](#di-metro) |

## Modules

| Module | Holds |
| --- | --- |
| `shared` | Shared code for Android and iOS: screens, ViewModels, network, resources. iOS gets it as the `Shared` framework |
| `androidApp` | Android entry point: `MainActivity`, `BukkuApplication` (creates `AndroidAppGraph`), launcher icon |
| `iosApp` | iOS entry point: Xcode project, `iOSApp.swift`. `MainViewController` (`iosMain`) creates `IosAppGraph` |

## Package

```txt
shared/src
├── commonMain/
│   ├── composeResources/       # font, values/strings.xml (Res.font, Res.string)
│   └── kotlin/com/bukkubukku/
│       ├── App.kt              # 테마, Coil, MainScreen
│       ├── core/
│       │   ├── common/         # AppEnvironment (debug 여부)
│       │   │   ├── extensions/ # 확장 함수 (noRippleClickable 등)
│       │   │   └── util/       # 공통 유틸 (suspendRunCatching 등)
│       │   ├── designsystem/
│       │   │   ├── component/  # 2개 이상 화면에서 쓰는 컴포넌트
│       │   │   ├── preview/    # ScreenPreview
│       │   │   └── theme/      # Color, Typography, BukkuTheme
│       │   ├── imageprocessing/ # 누끼, 얼굴 인식 공통 인터페이스
│       │   └── network/        # HttpClient, BaseResponse
│       ├── data/
│       │   ├── api/            # Ktorfit 인터페이스 (XxxApi)
│       │   ├── dto/
│       │   │   ├── request/
│       │   │   └── response/
│       │   ├── local/          # 토큰 저장
│       │   ├── model/          # Repository가 돌려주는 모델 (Xxx)
│       │   └── repository/     # XxxRepository, XxxRepositoryImpl (서버 API 전에는 더미 데이터)
│       ├── di/                 # Metro AppGraph, ViewModel 팩토리, @Provides 모음 (NetworkProviders, ApiProviders)
│       └── presentation/
│           ├── main/           # MainScreen, MainBottomBar, BottomBarScaffold, navigation/
│           ├── intro/          # 00-01 앱 시작 (시작 화면)
│           ├── login/          # 00-02 소셜 로그인
│           ├── party/          # 01-01 파티 목록
│           ├── profile/        # 02-03 얼굴 사진 선택
│           ├── home/           # 03-01 파티 홈
│           ├── dressup/        # 04-01 친구 꾸미기
│           ├── dressroom/      # 05-01 친구 드레스룸, 05-02 내 드레스룸
│           ├── setting/        # 07-01 설정
│           └── <screen>/       # 패키지 안 구조
│               ├── component/  # 이 화면에서만 쓰는 컴포넌트
│               ├── model/      # 이 화면에서만 쓰는 UI 모델
│               ├── navigation/ # XxxNavigation.kt (Route, navigateToXxx, xxxNavGraph)
│               ├── XxxContract.kt
│               ├── XxxScreen.kt
│               └── XxxViewModel.kt
├── androidMain/                # ML Kit 누끼, 구글 로그인 같은 안드 구현
└── iosMain/                    # Vision 누끼 같은 iOS 구현, MainViewController
```

Empty packages above (`imageprocessing`, `local`, `request`) are created with the first file.

## DI (Metro)

Metro checks bindings at compile time, so a missing binding fails the build instead of crashing at runtime.

| Need | Write |
| --- | --- |
| Class the graph creates | `@Inject` on the class |
| One instance for the whole app | Add `@SingleIn(AppScope::class)` |
| Bind an implementation to its interface | `@ContributesBinding(AppScope::class)` on the implementation |
| ViewModel | `@Inject @ViewModelKey @ContributesIntoMap(AppScope::class)`, get it with `metroViewModel()` |
| ViewModel that reads route arguments (`partyId`) | Same, but `@ContributesIntoMap(ViewModelScope::class)` and `savedStateHandle: SavedStateHandle` in the constructor ([navigation](ui/navigation.md#route)) |
| Object you cannot annotate (library type) | `@Provides` function in a `@BindingContainer @ContributesTo(AppScope::class) object` in `di/` (see `NetworkProviders`) |
| Different per platform | `@Provides` in `AndroidAppGraph` (`androidMain`) and `IosAppGraph` (`iosMain`). For Android `Context`, add `@Provides context: Context` to `AndroidAppGraph.Factory.create` and pass `applicationContext`. Metro matches the exact type, so an `Application` parameter does not provide `Context` |
| Debug-only behavior | Inject `AppEnvironment` and check `isDebug` |

`AppGraph` in `commonMain` has no annotation. The `@DependencyGraph` is only in the platform graphs, because a graph in `commonMain` cannot see platform bindings.

## Base URL

`base.url` in `local.properties` becomes `BuildKonfig.BASE_URL` (`com.bukkubukku`) at build time. `Ktorfit` already uses it, so the value ends with `/` and API paths start without `/` (`@GET("api/v1/parties")`).
Without `base.url` the build fails. A new git worktree has no `local.properties`, so link it to the main checkout's file first.

## Debug or Release

`AppEnvironment.isDebug` comes from `BuildConfig.DEBUG` (`BukkuApplication`) on Android and `#if DEBUG` (`ContentView.swift`) on iOS. HTTP logs (`LogLevel.BODY`) are on only in debug builds.

## Writing docs

- Headings and tables in English. Korean only in code comments.
- One topic in one doc. Only rules the team agreed on.
- Put a new doc in its folder (`ui/` for screens, `network/` for the server) and add a row to the table at the top.
- Change a rule → update the doc in the same PR.
