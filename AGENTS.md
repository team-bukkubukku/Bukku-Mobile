# Bukku

Bukku (부꾸부꾸) app for Android and iOS. Kotlin, Compose Multiplatform, type-safe Navigation Compose, Ktor + Ktorfit + kotlinx.serialization, Metro (DI), BuildKonfig, Coil 3, Compose Multiplatform resources (`Res`).
Modules: `shared` (shared UI, ViewModels, network), `androidApp` (`MainActivity`), `iosApp` (Xcode project). Package `com.bukkubukku`. Versions in `gradle/libs.versions.toml`.
Commands: Android build `./gradlew :androidApp:assembleDebug`, iOS compile `./gradlew :shared:compileKotlinIosSimulatorArm64`. Run iOS from `iosApp/iosApp.xcodeproj` in Xcode.

## Before editing

Find the task in [docs/index.md](docs/index.md) and read that page first. For a new screen, follow [docs/ui/screen.md](docs/ui/screen.md).

## Rules

- Don't add libraries or modules unless asked.
- Code goes in `commonMain`. `androidMain` and `iosMain` only for what has to differ by platform.
- Keep changes inside the task. Don't refactor, rename, or delete other code (including placeholder screens).
- Build with `./gradlew :androidApp:assembleDebug` before saying the work is done. If shared or iOS code changed, also run `./gradlew :shared:compileKotlinIosSimulatorArm64`.

## Comments

Korean, only where the reason is not obvious. No comments that repeat the code.
End with a short noun form, not `~다` (`// 피그마 프레임 크기에 맞춤`, `// 연타 시 중복 요청 방지`).

## Security (public repository)

Never commit `local.properties` or the server URL. Do not read or print `local.properties`.
`BuildKonfig` is generated into `shared/build/` from `local.properties`. Don't move it into source folders.
