package com.bukkubukku.core.imageprocessing.internal

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PorterDuff
import android.net.Uri
import androidx.core.content.FileProvider
import com.bukkubukku.core.imageprocessing.ClothingCutout
import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutResult
import com.bukkubukku.core.imageprocessing.PortraitCutout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.util.UUID
import kotlin.time.Duration.Companion.hours

private val resultFolderName = Regex("[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}")

// 편집 중 앱 종료로 discard가 호출되지 않은 결과 정리
internal fun deleteExpiredCutouts(directory: File, now: Long = System.currentTimeMillis()) {
    val cutoff = now - 24.hours.inWholeMilliseconds
    directory.listFiles()?.forEach { folder ->
        if (folder.isDirectory && resultFolderName.matches(folder.name) && folder.lastModified() in 1L..cutoff) {
            folder.deleteRecursively()
        }
    }
}

internal class CutoutFiles(private val context: Context) {
    private val directory = File(context.cacheDir, "cutouts")
    private val authority = "${context.packageName}.cutout.files"

    suspend fun savePortrait(original: Bitmap, preview: Bitmap): PortraitCutout = save { folder ->
        val previewUri = write(folder, "preview.png", preview)
        val originalUri = write(folder, "original.png", original)
        // 저장한 미리보기 버퍼를 재사용해 알파를 유지한 흰색 마스크 생성
        Canvas(preview).drawColor(Color.WHITE, PorterDuff.Mode.SRC_IN)
        PortraitCutout(previewUri, originalUri, write(folder, "mask.png", preview))
    }

    suspend fun saveClothing(cropped: Bitmap): ClothingCutout = save { folder ->
        ClothingCutout(write(folder, "preview.png", cropped))
    }

    private suspend fun <T : CutoutResult> save(block: suspend (File) -> T): T {
        val folder = File(directory, UUID.randomUUID().toString())
        var completed = false
        try {
            deleteExpiredCutouts(directory)
            check(folder.mkdirs())
            val result = block(folder)
            currentCoroutineContext().ensureActive()
            completed = true
            return result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw CutoutException(CutoutException.Reason.SAVE_FAILED, e)
        } finally {
            if (!completed) folder.deleteRecursively()
        }
    }

    private suspend fun write(folder: File, name: String, bitmap: Bitmap): String {
        currentCoroutineContext().ensureActive()
        val file = File(folder, name)
        file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        return FileProvider.getUriForFile(context, authority, file).toString()
    }

    fun delete(result: CutoutResult) {
        val uri = Uri.parse(result.previewUri)
        require(uri.scheme == "content" && uri.authority == authority)
        val parts = uri.pathSegments
        require(parts.size == 3 && parts.first() == "cutouts" && parts.last() == "preview.png")
        val id = UUID.fromString(parts[1]).toString()
        require(id == parts[1])
        File(directory, id).deleteRecursively()
    }
}
