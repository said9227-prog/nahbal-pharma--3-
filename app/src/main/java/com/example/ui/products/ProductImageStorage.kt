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

    fun share(context: Context, product: ProductEntity, offers: List<PriceOfferEntity> = emptyList()) {
        val details = buildString {
            appendLine("بيانات الصنف الطبي")
            appendLine("الاسم التجاري بالعربية: ${product.tradeNameAr}")
            appendLine("Trade name: ${product.tradeNameEn}")
            appendLine("الاسم العلمي بالعربية: ${product.scientificNameAr}")
            appendLine("Scientific name: ${product.scientificNameEn}")
            appendLine("التركيز: ${product.strength}")
            appendLine("الشكل الصيدلاني: ${product.dosageForm}")
            appendLine("حجم العبوة: ${product.packSize}")
            appendLine("الوحدة: ${product.unit}")
            appendLine("التصنيف: ${product.category}")
            appendLine("الشركة المصنعة: ${product.manufacturer}")
            appendLine("بلد المنشأ: ${product.countryOfOrigin}")
            appendLine("العلامة التجارية: ${product.brandName}")
            appendLine("رقم التسجيل: ${product.registrationNo}")
            appendLine("شهادات الجودة: ${product.qualityCertificates}")
            appendLine("الوصف: ${product.description}")
            appendLine("الحد الأدنى للصلاحية المطلوبة (شهر): ${product.minRequiredShelfLifeMonths}")
            product.productionDate?.let { appendLine("تاريخ الإنتاج: ${java.text.DateFormat.getDateInstance().format(java.util.Date(it))}") }
            product.expiryDate?.let { appendLine("تاريخ الانتهاء: ${java.text.DateFormat.getDateInstance().format(java.util.Date(it))}") }
            appendLine("عروض الأسعار:")
            if (offers.isEmpty()) appendLine("لا توجد عروض مسجلة")
            offers.forEachIndexed { index, offer ->
                appendLine("${index + 1}) السعر: ${offer.price} ${offer.currency} | الكمية: ${offer.availableQty} | مدة التوريد: ${offer.supplyDurationDays} يوم | المورد رقم: ${offer.supplierId}")
                appendLine("شروط الدفع: ${offer.paymentTerms} | المنشأ: ${offer.countryOfOrigin} | المصنع: ${offer.manufacturer} | ملاحظات: ${offer.notes}")
            }
            appendLine("تمت المشاركة من تطبيق نهبل فارما")
        }

        val image = product.imageUri?.let(::File)?.takeIf { it.isFile }
        val intent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, details)
            if (image != null) {
                val shareDirectory = File(context.cacheDir, "shared_products").apply { mkdirs() }
                val shareFile = File(shareDirectory, "product_${product.id}.jpg")
                image.copyTo(shareFile, overwrite = true)
                val contentUri = FileProvider.getUriForFile(
                    context, "${context.packageName}.fileprovider", shareFile
                )
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                clipData = ClipData.newUri(context.contentResolver, "صورة الصنف", contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة بيانات الصنف"))
    }
}
