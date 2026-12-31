# Image Upload

Not ported yet. The rules below are from the Sopkathon Android app. Update this section when porting `PresignedUrlUploader`.

The server gives a presigned URL, and the app uploads the image to it directly.

| Step | Do |
| --- | --- |
| 1 | Get the presigned URL from the server. If it asks for a Content-Type, send `PresignedUrlUploader.CONTENT_TYPE` (`PNG_CONTENT_TYPE` for a transparent image) |
| 2 | `PresignedUrlUploader.upload(context, presignedUrl, uri)`. A transparent PNG (capture, cutout): `uploadPng(context, presignedUrl, uri)` |
| 3 | Send the image key (or URL) to the server |

`upload` resizes the image and saves it as JPEG before uploading. `uploadPng` uploads the file as it is, so the transparent background stays.

`ImageCropperState.crop()` and `StickerCanvasState.capture()` save a new file in the cache each time. Delete it after the upload succeeds: `uri.toFile().delete()`.

```kotlin
// XxxRoute
val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) viewModel.uploadImage(uri)
}

// 사진 선택 버튼 onClick
photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
```

```kotlin
// Context가 필요해서 AndroidViewModel
class XxxViewModel(application: Application) : AndroidViewModel(application) {
    fun uploadImage(uri: Uri) {
        viewModelScope.launch {
            suspendRunCatching {
                val url = requireNotNull(ServiceModule.apiService.postPresignedUrl(...).data)
                PresignedUrlUploader.upload(getApplication(), url.presignedUrl, uri)
                ServiceModule.apiService.postXxx(XxxRequestDto(imageKey = url.key))
            }.onFailure { throwable ->
                Log.e("XxxViewModel", "이미지 업로드 실패", throwable)
            }
        }
    }
}
```
