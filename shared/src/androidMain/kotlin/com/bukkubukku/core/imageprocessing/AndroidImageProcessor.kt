package com.bukkubukku.core.imageprocessing

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.bukkubukku.core.imageprocessing.internal.CutoutEngine
import com.bukkubukku.core.imageprocessing.internal.CutoutFiles
import com.bukkubukku.core.imageprocessing.internal.PortraitMask
import com.bukkubukku.core.imageprocessing.internal.clothingBounds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal class AndroidImageProcessor(context: Context) : ImageProcessor {
    private val files = CutoutFiles(context)
    private val engine = CutoutEngine(context, files)

    override val modelState = engine.modelState

    override suspend fun prepareModel() = engine.prepareModel()

    override suspend fun processPortrait(sourceUri: String): PortraitCutout =
        engine.process(Uri.parse(sourceUri)) { input, foreground ->
            val preview = PortraitMask.apply(input, foreground)
            try {
                files.savePortrait(input, preview)
            } finally {
                preview.recycle()
            }
        }

    override suspend fun processClothing(sourceUri: String, selection: ClothingPoint?): ClothingCutout =
        engine.process(Uri.parse(sourceUri), selection) { _, foreground ->
            val bounds = clothingBounds(foreground.width, foreground.height) { y, row ->
                currentCoroutineContext().ensureActive()
                foreground.getPixels(row, 0, row.size, 0, y, row.size, 1)
            }
            val cropped = Bitmap.createBitmap(foreground, bounds.left, bounds.top, bounds.width, bounds.height)
            try {
                files.saveClothing(cropped)
            } finally {
                if (cropped !== foreground) cropped.recycle()
            }
        }

    override suspend fun discard(result: CutoutResult) = withContext(Dispatchers.IO) {
        files.delete(result)
    }
}
