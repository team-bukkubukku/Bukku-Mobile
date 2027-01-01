# Photo picker

Call `rememberPhotoPicker` in the Route and pass the returned action to the screen.
Use one launcher per target. The ViewModel receives the result and owns a successful cutout.

```kotlin
val selectFace = rememberPhotoPicker(PhotoTarget.Portrait, imageProcessor, viewModel::onPhotoResult)
val selectClothing = rememberPhotoPicker(PhotoTarget.Clothing, imageProcessor, viewModel::onPhotoResult)
```

| PhotoPickResult | Handling |
| --- | --- |
| Success | Keep the new cutout. Call `ImageProcessor.discard(previous)` when replacing an old one. |
| Cancelled | Keep the current selection. |
| Unavailable | The system picker could not open. Offer a retry. |
| Failure | Handle the `CutoutException.Reason` from reading the image or running the model. |

- Keep the Route in composition while picking and processing. Repeated taps on the same launcher are ignored until it finishes.
- Android uses the temporary URI grant from `PickVisualMedia`. iOS copies the item provider's file before its callback returns and deletes the copy after processing. Neither path requests full photo library access.
- Clothing uses the entire foreground. Portrait editing uses the original and mask in `PortraitCutout`.
- Keep the resulting files through editing and upload. Discard them when finished or when abandoning the edit.
