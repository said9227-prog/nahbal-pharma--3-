package com.example.ui.products

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.example.data.entity.ProductEntity
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ProductImageStorage {
    private const val MAX_EDGE = 2048
    private const val JPEG_QUALITY = 90

    fun saveBitmap(context: Context, source: Bitmap): String {
        val oriented = scaleDown(source)
        val directory = File(context.filesDir, "product_images").apply { if (!exists() && !mkdirs()) error("تعذر إنشاء مجلد الصور") }
        val destination = File(directory, "${UUID.randomUUID()}.jpg")
        FileOutputStream(destination).use { output ->
            check(oriented.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)) { "تعذر ضغط الصورة" }
            output.flush()
        }
        if (oriented !== source) oriented.recycle()
        return destination.absolutePath
    }

    /**
     * Copies the selected document into app-private storage immediately. This avoids depending
     * on temporary gallery URI grants after the picker closes and works with document providers.
     */
    fun saveUri(context: Context, uri: Uri): String {
        val bitmap = if (Build.VERSION.SDK_INT >= 28) {
            val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.isMutableRequired = false
                decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                val edge = maxOf(info.size.width, info.size.height)
                if (edge > MAX_EDGE) {
                    val ratio = MAX_EDGE.toFloat() / edge
                    decoder.setTargetSize(
                        (info.size.width * ratio).toInt().coerceAtLeast(1),
                        (info.size.height * ratio).toInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            decodeLegacy(context, uri)
        }
        return try {
            saveBitmap(context, bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    @Suppress("DEPRECATION")
    private fun decodeLegacy(context: Context, uri: Uri): Bitmap {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: error("تعذر فتح الصورة المختارة")
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "صيغة الصورة غير مدعومة أو الملف تالف" }

        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_EDGE * 2) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: error("لم يتمكن النظام من فك ترميز الصورة")
        val orientation = try {
            resolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
            ) } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) { ExifInterface.ORIENTATION_NORMAL }

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.postScale(-1f, 1f); matrix.postRotate(90f) }
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.postScale(-1f, 1f); matrix.postRotate(270f) }
        }
        if (matrix.isIdentity) return decoded
        return try {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } catch (e: Exception) {
            decoded.recycle()
            throw e
        }
    }

    private fun scaleDown(source: Bitmap): Bitmap {
        val longest = maxOf(source.width, source.height)
        if (longest <= MAX_EDGE) return source
        val ratio = MAX_EDGE.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            source,
            (source.width * ratio).toInt().coerceAtLeast(1),
            (source.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    fun createCameraCaptureUri(context: Context): Uri {
        val directory = File(context.cacheDir, "camera_captures").apply { if (!exists() && !mkdirs()) error("تعذر إنشاء مجلد الكاميرا") }
        val capture = File(directory, "capture_${UUID.randomUUID()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", capture)
    }

    fun shareImage(context: Context, product: ProductEntity) {
        val source = product.imageUri?.let(::File)?.takeIf { it.isFile } ?: return
        val directory = File(context.cacheDir, "shared_products").apply { mkdirs() }
        val copy = File(directory, "product_${product.id}.jpg")
        source.copyTo(copy, overwrite = true)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", copy)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TITLE, product.tradeNameEn.ifBlank { product.tradeNameAr })
            clipData = ClipData.newUri(context.contentResolver, "صورة الصنف", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "مشاركة صورة الصنف"))
    }

    fun shareExportFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TITLE, file.name)
            clipData = ClipData.newUri(context.contentResolver, file.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, title))
    }
}
