# Network API

| Item | Where |
| --- | --- |
| Swagger | Server URL + `swagger-ui/index.html`, JSON at `v3/api-docs` |
| Response wrapper | `core/network/BaseResponse.kt` (`status`, `code`, `message`, `data`) |
| Cursor list `data` | `data/dto/response/CursorResponseDto.kt` (`items`, `nextCursor`, `hasMore`) |
| HttpClient | `core/network/HttpClientFactory.kt`. JSON, timeout, logging are set here. Logs only in debug builds |
| Ktorfit | `di/NetworkProviders.kt` builds `Ktorfit` with `BuildKonfig.BASE_URL`. `di/ApiProviders.kt` creates each `XxxApi` |
| DI | Annotations on each class. Rules in [index](../index.md#di-metro) |

The repository is public. Never write the server URL in code or docs.

## New API

| Step | File | Add |
| --- | --- | --- |
| 1 | `data/dto/request/XxxRequestDto.kt` | Request body, if any |
| 2 | `data/dto/response/XxxResponseDto.kt` | The `data` field of the response + `toModel()` |
| 3 | `data/model/Xxx.kt` | Model the repository returns |
| 4 | `data/api/XxxApi.kt` | Ktorfit interface returning `BaseResponse<XxxResponseDto>` |
| 5 | `di/ApiProviders.kt` | `@Provides fun provideXxxApi(ktorfit: Ktorfit): XxxApi = ktorfit.createXxxApi()` |
| 6 | `data/repository/` | `XxxRepository` interface + `XxxRepositoryImpl` with `@Inject @ContributesBinding(AppScope::class) @SingleIn(AppScope::class)` |
| 7 | `presentation/<screen>/model/` | `XxxUiModel` + `Xxx.toUiModel()` |
| 8 | `XxxViewModel.kt` | Call the repository inside `suspendRunCatching` |

Ktorfit (KSP) generates `createXxxApi()` when you build. If the IDE marks it red, build once.
Before the server API is ready, `XxxRepositoryImpl` returns dummy data. Switch it to `XxxApi` when the API is ready, without changing the ViewModel.

## DTO

```kotlin
@Serializable
data class XxxResponseDto(
    @SerialName("id") // Swagger 키 그대로
    val id: Long,
    @SerialName("title")
    val title: String,
    @SerialName("imageUrl")
    val imageUrl: String?, // Swagger에서 null 가능하면 ?
)

fun XxxResponseDto.toModel() = Xxx(
    id = id,
    title = title,
    imageUrl = imageUrl,
)
```

## Model

```kotlin
// data/model/Xxx.kt
data class Xxx(
    val id: Long,
    val title: String,
    val imageUrl: String?,
)
```

The repository returns models, not DTOs. When a server field changes, only `data/` changes.

## Api

| Method | Function name |
| --- | --- |
| GET | `get<What>` |
| POST | `post<What>` |
| PUT | `put<What>` |
| PATCH | `patch<What>` |
| DELETE | `delete<What>` |

Paths start without `/`, because they are added to `BuildKonfig.BASE_URL`. Annotations are in `de.jensklingenberg.ktorfit.http`.

```kotlin
interface XxxApi {
    @GET("api/v1/xxx/{id}")
    suspend fun getXxx(
        @Path("id") id: Long,
    ): BaseResponse<XxxResponseDto>

    @GET("api/v1/xxx")
    suspend fun getXxxList(
        @Query("cursor") cursor: String?,
        @Query("limit") limit: Int,
    ): BaseResponse<CursorResponseDto<XxxResponseDto>>

    @POST("api/v1/xxx")
    suspend fun postXxx(
        @Body request: XxxRequestDto,
    ): BaseResponse<XxxResponseDto>

    @DELETE("api/v1/xxx/{id}")
    suspend fun deleteXxx(
        @Path("id") id: Long,
    ): BaseResponse<Unit> // data 없는 응답
}
```

## Repository

```kotlin
interface XxxRepository {
    suspend fun getXxx(id: Long): Xxx
}

@Inject
@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
class XxxRepositoryImpl(
    private val xxxApi: XxxApi,
) : XxxRepository {
    override suspend fun getXxx(id: Long): Xxx =
        requireNotNull(xxxApi.getXxx(id).data).toModel()
}
```

## UI Model

```kotlin
// presentation/<screen>/model/XxxUiModel.kt
data class XxxUiModel(
    val id: Long,
    val title: String,
    val imageUrl: String,
)

fun Xxx.toUiModel() = XxxUiModel(
    id = id,
    title = title,
    imageUrl = imageUrl.orEmpty(),
)
```

## ViewModel

```kotlin
fun getXxx(id: Long) {
    if (_uiState.value.isLoading) return // 연타 시 중복 요청 방지

    viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }

        suspendRunCatching { xxxRepository.getXxx(id) }
            .onSuccess { xxx ->
                _uiState.update { it.copy(isLoading = false, isLoadFailed = false, item = xxx.toUiModel()) }
            }
            .onFailure {
                _uiState.update { it.copy(isLoading = false, isLoadFailed = true) }
            }
    }
}
```

## Don't / Do

| Don't | Do |
| --- | --- |
| `runCatching { }` around a suspend call | `suspendRunCatching { }` (코루틴 취소는 그대로 전달) |
| `XxxApi` called from a ViewModel | Call `XxxRepository` |
| Server URL in code | `BuildKonfig.BASE_URL` (already set in `Ktorfit`) |
| `/` at the start of a Ktorfit path | `@GET("api/v1/xxx")` |
| Kotlin name different from the key without `@SerialName` | `@SerialName` with the Swagger key |
| DTO returned from a repository | `toModel()` in `data/` |
| DTO or model in UiState | `toUiModel()` |
| Calling the API in a Composable | Call in the ViewModel |
