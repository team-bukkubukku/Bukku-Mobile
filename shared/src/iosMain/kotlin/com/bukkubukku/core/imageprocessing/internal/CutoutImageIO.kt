@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bukkubukku.core.imageprocessing.internal

import com.bukkubukku.core.imageprocessing.CutoutException
import com.bukkubukku.core.imageprocessing.CutoutException.Reason
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.get
import kotlinx.cinterop.interpretCPointer
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.objcPtr
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionarySetValue
import platform.CoreFoundation.CFNumberCreate
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFNumberIntType
import platform.CoreGraphics.CGBitmapContextCreate
import platform.CoreGraphics.CGBitmapContextCreateImage
import platform.CoreGraphics.CGBitmapContextGetData
import platform.CoreGraphics.CGColorSpaceCreateDeviceRGB
import platform.CoreGraphics.CGColorSpaceRelease
import platform.CoreGraphics.CGContextAddLineToPoint
import platform.CoreGraphics.CGContextAddRect
import platform.CoreGraphics.CGContextBeginPath
import platform.CoreGraphics.CGContextClearRect
import platform.CoreGraphics.CGContextClosePath
import platform.CoreGraphics.CGContextDrawImage
import platform.CoreGraphics.CGContextEOClip
import platform.CoreGraphics.CGContextMoveToPoint
import platform.CoreGraphics.CGContextRelease
import platform.CoreGraphics.CGImageAlphaInfo
import platform.CoreGraphics.CGImageCreateWithImageInRect
import platform.CoreGraphics.CGImageGetHeight
import platform.CoreGraphics.CGImageGetWidth
import platform.CoreGraphics.CGImageRef
import platform.CoreGraphics.CGImageRefVar
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGRectMake
import platform.CoreVideo.CVPixelBufferRef
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.ImageIO.CGImageSourceCreateThumbnailAtIndex
import platform.ImageIO.CGImageSourceCreateWithURL
import platform.ImageIO.kCGImageSourceCreateThumbnailFromImageAlways
import platform.ImageIO.kCGImageSourceCreateThumbnailWithTransform
import platform.ImageIO.kCGImageSourceThumbnailMaxPixelSize
import platform.UIKit.UIImage
import platform.VideoToolbox.VTCreateCGImageFromCVPixelBuffer

private const val MAX_EDGE = 1600
private const val MAX_FILE_BYTES = 64L * 1024 * 1024

internal fun checkImageSize(path: String) {
    val attributes = NSFileManager.defaultManager.attributesOfItemAtPath(path, null)
    val bytes = (attributes?.get(NSFileSize) as? NSNumber)?.longLongValue
        ?: throw CutoutException(Reason.IMAGE_UNREADABLE)
    if (bytes > MAX_FILE_BYTES) throw CutoutException(Reason.IMAGE_TOO_LARGE)
}

internal fun decodeImage(uri: String): CGImageRef = memScoped {
    val url = if (uri.startsWith("/")) NSURL.fileURLWithPath(uri) else NSURL.URLWithString(uri)
    val path = url?.takeIf { it.isFileURL() }?.path ?: throw CutoutException(Reason.IMAGE_UNREADABLE)
    checkImageSize(path)
    val source = CGImageSourceCreateWithURL(interpretCPointer<cnames.structs.__CFURL>(url.objcPtr()), null)
        ?: throw CutoutException(Reason.IMAGE_UNREADABLE)
    val options = CFDictionaryCreateMutable(null, 3, null, null)
    val edge = alloc<IntVar>().apply { value = MAX_EDGE }
    val limit = CFNumberCreate(null, kCFNumberIntType, edge.ptr)
    try {
        CFDictionarySetValue(options, kCGImageSourceCreateThumbnailFromImageAlways, kCFBooleanTrue)
        CFDictionarySetValue(options, kCGImageSourceCreateThumbnailWithTransform, kCFBooleanTrue)
        CFDictionarySetValue(options, kCGImageSourceThumbnailMaxPixelSize, limit)
        CGImageSourceCreateThumbnailAtIndex(source, 0u, options)
            ?: throw CutoutException(Reason.IMAGE_UNREADABLE)
    } finally {
        CFRelease(limit)
        CFRelease(options)
        CFRelease(source)
    }
}

internal fun renderForeground(buffer: CVPixelBufferRef, outline: PortraitOutline?): UIImage {
    val raw = memScoped {
        val result = alloc<CGImageRefVar>()
        if (VTCreateCGImageFromCVPixelBuffer(buffer, null, result.ptr) != 0) {
            throw CutoutException(Reason.PROCESSING_FAILED)
        }
        result.value ?: throw CutoutException(Reason.PROCESSING_FAILED)
    }
    try {
        val width = CGImageGetWidth(raw)
        val height = CGImageGetHeight(raw)
        val space = CGColorSpaceCreateDeviceRGB()
        val context = try {
            val alpha = CGImageAlphaInfo.kCGImageAlphaPremultipliedLast.value
            CGBitmapContextCreate(null, width, height, 8u, width * 4u, space, alpha)
                ?: throw CutoutException(Reason.PROCESSING_FAILED)
        } finally {
            CGColorSpaceRelease(space)
        }
        try {
            val rect = CGRectMake(0.0, 0.0, width.toDouble(), height.toDouble())
            CGContextDrawImage(context, rect, raw)
            val pixels = CGBitmapContextGetData(context)?.reinterpret<UByteVar>()
                ?: throw CutoutException(Reason.PROCESSING_FAILED)
            if (outline != null) {
                val path = outline.points { x, y ->
                    x in 0 until width.toInt() && y in 0 until height.toInt() &&
                        pixels[(y * width.toInt() + x) * 4 + 3].toInt() > 100
                }
                // 전경 버퍼를 재사용해 머리 윤곽 바깥쪽만 제거
                CGContextBeginPath(context)
                CGContextAddRect(context, rect)
                path.forEachIndexed { index, point ->
                    val x = point.x.toDouble()
                    val y = height.toDouble() - point.y
                    if (index == 0) CGContextMoveToPoint(context, x, y) else CGContextAddLineToPoint(context, x, y)
                }
                CGContextClosePath(context)
                CGContextEOClip(context)
                CGContextClearRect(context, rect)
            }
            val bounds = clothingBounds(width.toInt(), height.toInt()) { y, row ->
                for (x in row.indices) row[x] = pixels[(y * row.size + x) * 4 + 3].toInt() shl 24
            }
            val preview = CGBitmapContextCreateImage(context) ?: throw CutoutException(Reason.PROCESSING_FAILED)
            try {
                if (outline != null) return UIImage.imageWithCGImage(preview)
                val cropRect = CGRectMake(
                    bounds.left.toDouble(),
                    bounds.top.toDouble(),
                    bounds.width.toDouble(),
                    bounds.height.toDouble(),
                )
                val cropped = CGImageCreateWithImageInRect(preview, cropRect) ?: throw CutoutException(Reason.NO_FOREGROUND)
                return try {
                    UIImage.imageWithCGImage(cropped)
                } finally {
                    CGImageRelease(cropped)
                }
            } finally {
                CGImageRelease(preview)
            }
        } finally {
            CGContextRelease(context)
        }
    } finally {
        CGImageRelease(raw)
    }
}
