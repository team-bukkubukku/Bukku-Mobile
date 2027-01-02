# Photo picker

Call `rememberPhotoPicker` in the Route and pass the returned action to the screen.
The picker delivers one input as soon as it is readable. The screen ViewModel chooses
when to run the cutout and owns both the processing job and the current result.

```kotlin
val selectFace = rememberPhotoPicker(viewModel::onPhotoInput)
```

| PhotoInput | Handling |
| --- | --- |
| Selected | Start processing the URI. Release the input when processing ends, including failure or cancellation. |
| Cancelled | Keep the current selection. This includes dismissing the iOS sheet by swiping down. |
| Unavailable | The system picker could not open. Offer a retry. |
| Failure | Report the input error using `reason`. Keep the previous result. |

## ViewModel example

Use `processPortrait` for a face or `processClothing` for the entire foreground of a clothing photo.
Disable the pick button while processing. The launcher itself only blocks repeated taps until it delivers an input.

```kotlin
private var photoJob: Job? = null

fun onPhotoInput(input: PhotoInput) {
    when (input) {
        PhotoInput.Cancelled -> return
        PhotoInput.Unavailable -> showPickerUnavailable()
        is PhotoInput.Failure -> showPhotoError(input.reason)
        is PhotoInput.Selected -> processPhoto(input)
    }
}

private fun processPhoto(photo: PhotoInput.Selected) {
    if (photoJob?.isCompleted == false) {
        photo.release()
        return
    }
    photoJob = viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
        try {
            ensureActive()
            _uiState.update { it.copy(isProcessing = true) }
            val next = imageProcessor.processPortrait(photo.uri)
            val previous = _uiState.value.cutout
            _uiState.update { it.copy(cutout = next) }
            if (previous != null) {
                withContext(NonCancellable) { imageProcessor.discard(previous) }
            }
        } catch (error: CutoutException) {
            showPhotoError(error.reason)
        } finally {
            photo.release()
            _uiState.update { it.copy(isProcessing = false) }
        }
    }
}

fun onCancelClick() {
    photoJob?.cancel()
}
```

- Keep the Route in composition until the picker returns. Android uses a temporary URI grant. iOS copies the item provider's file before its callback returns. Neither platform requests full library access.
- Start the job undispatched so its cleanup runs even if the scope is already cancelled. Release a rejected input immediately. Do not retain the input URI after release.
- Keep the previous cutout if a new selection is cancelled or fails. Discard the previous result only after successfully replacing it.
- Keep the result files through editing and upload, including the original and mask in `PortraitCutout`. Call `ImageProcessor.discard` when finished or when abandoning the edit.
