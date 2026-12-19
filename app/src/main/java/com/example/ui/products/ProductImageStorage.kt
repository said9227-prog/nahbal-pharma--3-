package com.example.ui.products

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.entity.ProductEntity
import com.example.data.entity.PriceOfferEntity
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ProductImageStorage {
    private const val MAX_EDGE = 1200
    private const val JPEG_QUALITY = 78

    fun saveBitmap(context: Context, source: Bitmap): String {
        val scaled = scaleDown(source)
        val directory = File(context.filesDir, "product_images").apply { mkdirs() }
        val destination = File(directory, "${UUID.randomUUID()}.jpg")
        FileOutputStream(destination).use { output ->
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        }
        if (scaled !== source) scaled.recycle()
        return destination.absolutePath
    }

    fun saveUri(context: Context, uri: Uri): String? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > MAX_EDGE * 2 || bounds.outHeight / sample > MAX_EDGE * 2) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        return try { saveBitmap(context, bitmap) } finally { bitmap.recycle() }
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
