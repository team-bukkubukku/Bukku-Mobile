# Compose

## Naming

| Target | Rule | Example |
| --- | --- | --- |
| Function | lowerCamelCase | `fun getUser()` |
| Composable | UpperCamelCase | `fun PostCard()` |
| Variable | lowerCamelCase | `val postCount` |
| Class, interface | UpperCamelCase | `class FeedViewModel` |
| `const val` | SCREAMING_SNAKE_CASE | `const val MAX_COUNT` |
| Screen folder | lowercase | `feed`, `postdetail` |
| UI model | `XxxUiModel` | `PostUiModel` |
| Navigation | `navigateToXxx()` | `navigateToHome()` |
| Icon | `ic_<icon>_<dp>`. `ic_<page>_<icon>_<dp>` if only one page uses it | `ic_chevron_right_24`, `ic_party_copy_22` |
| Image | `img_<name>`. Name from Figma | `img_chibi_body_basic` |
| String resource | lower_snake_case | `tab_party_list` |

## Parameters

```kotlin
@Composable
fun PostCard(
    title: String,                 // 1. 필수 데이터
    onClick: () -> Unit,           // 2. 필수 콜백
    modifier: Modifier = Modifier, // 3. modifier (첫 번째 기본값 파라미터)
    isLiked: Boolean = false,      // 4. 선택 파라미터
)
```

- `modifier` goes to the root layout only. Children get a new `Modifier`.

## Component Location

| Used by | Location |
| --- | --- |
| 1 screen | `presentation/<screen>/component/` |
| 2+ screens | `core/designsystem/component/` |

## Design Tokens

| Value | Use |
| --- | --- |
| Color, gradient | `BukkuTheme.colors.xxx` |
| Shadow | `BukkuTheme.shadows.xxx` |
| Text style | `BukkuTheme.typography.xxx` |
| Figma decimal size | Round to the nearest multiple of 4 (`13.5dp` → `12.dp`) |

- `BukkuTheme` lives in `core/designsystem/theme/`. Token names are the Figma names in lowerCamelCase (`bg_desktop` → `bgDesktop`).
- No `Color(0xFF...)` or raw `TextStyle(...)` in screens. Add it to the theme first.
- Screen background: `gradientScreen` is behind every screen. Dress-up screens use `gradientScreenDressUp`.
- Fonts: titles Galmuri11, body Pretendard.
- Text: `BukkuText`, not `Text`. It keeps Korean words together on iOS and Android 12 and lower too.
- No `\n` inside a sentence. Keep it only between sentences that Figma puts on separate lines, and check the text in the 360 preview.
- Letter spacing `-3%` is `(-0.03).em`. Line height `150%` is `1.5.em`, `20px` is `20.sp`.
- Galmuri11 styles pass `fontLineGapEm` so the iOS line height matches.
- Shadow order: `dropShadow`, then `background`, then `innerShadow`.
- Shadow by place: `shadowCard` (card, sheet, quote), `shadowPanel` (app bar, setting row, panel), `shadowMenu` (popup menu), `shadowSmall` (checkbox, small button), `shadowDressUp` (dress-up screens). `BukkuButton`, `BukkuIconButton`, `BukkuToast` already have theirs. Figma shows only values for most of them, so check them in `Shadow.kt`.

## Common

| Need | Use |
| --- | --- |
| Click without ripple | `Modifier.noRippleClickable { }` |
| Image from URL | Coil `AsyncImage(model = url, contentDescription = null)` |
| Status / navigation bar padding | Already applied: `MainNavHost` passes Scaffold `paddingValues`, and `BottomBarScaffold` adds the bottom bar height ([navigation](navigation.md#bottom-bar)). Don't add `statusBarsPadding()`, `navigationBarsPadding()`, `systemBarsPadding()` in screens or in `ModalBottomSheet` content (the sheet pads its content) |
| System bar icon color | Android: set once in `MainActivity` `enableEdgeToEdge()` (dark icons, transparent bars). Don't change it in screens |
| Screen background other than `gradientScreen` | In `xxxNavGraph()`, `Modifier.background(color).padding(paddingValues)` so the color fills behind the system bars |
| Toast | `MainScreen` draws it. In `XxxRoute`, get `LocalBukkuToastState.current` and, for a `ShowXxxToast` effect, call `show(message, type)`. It stays for 2 seconds, also when you navigate right after. A new toast replaces the one on screen. Showing the same toast again keeps it and restarts the 2 seconds |
| Toast position | Put `Modifier.bukkuToastAnchor()` on the bottom button or sheet, before its `padding`. The toast shows 16dp above it. With several anchors it uses the highest one, with none the bottom of the screen. Don't use it in `ModalBottomSheet` or a dialog, the toast is drawn behind them |
| Toast type | `BukkuToastType.Check` for Figma `toast_message` (check icon), `BukkuToastType.Plain` for Figma `toast` (text only). Use the one on the Figma screen |
| Dialog | Popup in Figma. In `XxxScreen`, `if (uiState.isXxxDialogVisible) BukkuDialog(icon, title, primaryText, onPrimaryClick, onDismissRequest)`. Leave out `body` when Figma has only a title, and `secondaryText` when there is one button |
| Closing a dialog | Tapping outside and the Android back button call `onDismissRequest`, so it only closes the dialog. The left button does the same by default. When it does something else (`나가기` on FL3-1), pass `onSecondaryClick`. The iOS edge swipe does not close it |
| Dialog icon | `Error` (red X), `Warning` (yellow !), `Check` (blue check), `Info` (blue i), `InfoRed` (red i, J05-1). Figma screens mix glossy and flat icons, so match the shape and color to one of these |
| Dialog button | The right button is `BukkuButtonType.Primary`. `Danger` for delete, leave a party, and withdraw |

### Not ported yet

From the Sopkathon Android app. Port the function first, then move the row up.

| Need | Use |
| --- | --- |
| Text input screen | `imePadding()` + `verticalScroll(rememberScrollState())`, `clearFocusOnTap()` on the root |
| Text field in a scroll area | `Modifier.bringIntoViewOnFocus()` on the field's outer layout. Keeps the whole field and helper text above the keyboard, not only the cursor line |
| Input at the bottom of the scroll area | Add `scrollToEndOnFocus(scrollState)` before `verticalScroll(scrollState)`. Not when inputs are in the middle |
| Character count, max length | `text.graphemeLength()`, not `length` (이모지를 1자로 셈) |
| Crop an image | `ImageCropper(imageUri, aspectRatio, state = cropperState)` with `rememberImageCropperState()`. On the confirm button (enabled when `cropperState.isLoaded`), call `cropperState.crop()`. It gives a PNG `Uri` in the cache, so a cutout keeps its transparent background. Delete it after upload |
| Move and resize stickers | `StickerCanvas(rememberStickerCanvasState(), Modifier.size(<character size>)) { Sticker(key, size, initialPosition) { } }`. The canvas is the capture area, so size it to the character and put the background outside it. The sticker content uses `fillMaxSize()`. The first call is drawn at the bottom |
| Sticker selection | `onDeleteClick = { key -> }` adds the delete button on the selected sticker, `selectionAction = { key -> }` puts content under it (above it when there is no room in the canvas). Both are drawn outside the canvas and not captured, so don't clip the parent (`clipToBounds`, `verticalScroll`). Wrap stickers from a list in `key(item.key) { Sticker(...) }` |
| Image in a sticker | `AsyncImage(model = ImageRequest.Builder(context).data(uri).size(Size.ORIGINAL).build(), ...)`. Coil loads only at the first size, so an enlarged sticker gets blurry without it |
| Save the sticker canvas as an image | `stickerState.capture()` from `rememberCoroutineScope()`. It gives a transparent PNG `Uri` in the cache. Upload it with `PresignedUrlUploader.uploadPng`, then delete it |

## Resources

Files go in `shared/src/commonMain/composeResources/`. Access them through `Res` (`com.bukkubukku.resources.Res`), not `R`.

| Kind | Folder | Use |
| --- | --- | --- |
| String | `values/strings.xml` | `stringResource(Res.string.xxx)` |
| Icon | `drawable/*.xml` | Vector XML. `painterResource(Res.drawable.xxx)`. `vectorResource()` only where an `ImageVector` is required. One file per shape: other sizes use the same file. Check the icon color in Figma and set it with `Icon(painter, contentDescription, tint = ...)`. Multi-color icons (`ic_login_google_18`, `ic_dressup_plus_40`, `ic_profilecreate_step_done_20`, `ic_setting_warning_40`, `ic_dialog_*_40`) use `Image`, not `tint` |
| Bitmap icon | `drawable-xhdpi/`, `drawable-xxhdpi/`, `drawable-xxxhdpi/` | `*.webp` with the same name in each folder, exported from Figma at 2x, 3x and 4x. `painterResource(Res.drawable.xxx)` with `Modifier.size()`. The folder is picked by screen density, and on densities in between (2.625x) the file is drawn at its pixel size |
| Bitmap image | `drawable/*.webp` | `painterResource(Res.drawable.xxx)` with `Modifier.size()`. Without a size it is drawn at its pixel size (`img_withdraw_memo.webp` is 208 px for 52 dp) |
| Font | `font/` | `Font(Res.font.xxx)` (only inside a Composable, see `Type.kt`) |

## Preview

```kotlin
@ScreenPreview
@Composable
private fun XxxScreenPreview() {
    BukkuTheme {
        XxxScreen(uiState = XxxUiState.dummy, onItemClick = {})
    }
}
```

| Item | Rule |
| --- | --- |
| Annotation | Screen: `@ScreenPreview` (412x917 like Figma, and 360x800 for narrow phones). Component: `@Preview(showBackground = true)` |
| Function | `private`, `<Name>Preview` |
| Screen | Preview `XxxScreen`, not `XxxRoute` |
| Theme | Wrap in `BukkuTheme` |
| Data | `XxxUiState.dummy` |
