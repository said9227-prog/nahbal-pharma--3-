package com.example.ui.products

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import com.example.data.entity.PriceOfferEntity
import com.example.data.entity.ProductEntity
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.DateFormat
import java.util.Date
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Lightweight offline exporters. XLSX is written as a standards-compliant OOXML package,
 * avoiding Apache POI and its large dependency/memory footprint on low-end Android devices.
 */
object ProductExportService {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 38f
    private const val NAVY = 0xFF17324D.toInt()
    private const val TEAL = 0xFF168C88.toInt()
    private const val LIGHT = 0xFFF0F4F7.toInt()

    fun buildText(product: ProductEntity, offers: List<PriceOfferEntity>, supplierNames: Map<Long, String> = emptyMap()): String = buildString {
        appendLine("════════════════════════════════")
        appendLine("نهبل فارما | بيانات الصنف الطبي")
        appendLine("رقم الصنف: ${product.id}")
        appendLine("آخر تحديث: ${date(product.updatedAt)}")
        appendLine("════════════════════════════════")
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
        appendLine("الحد الأدنى للصلاحية المطلوبة: ${product.minRequiredShelfLifeMonths} شهر")
        product.productionDate?.let { appendLine("تاريخ الإنتاج: ${date(it)}") }
        product.expiryDate?.let { appendLine("تاريخ الانتهاء: ${date(it)}") }
        appendLine()
        appendLine("عروض الأسعار والموردون")
        if (offers.isEmpty()) appendLine("لا توجد عروض أسعار مسجلة.")
        offers.forEachIndexed { index, offer ->
            appendLine("العرض ${index + 1}")
            appendLine("السعر: ${offer.price} ${offer.currency}")
            appendLine("الكمية المتاحة: ${offer.availableQty}")
            appendLine("مدة التوريد: ${offer.supplyDurationDays} يوم")
            appendLine("المورد: ${supplierNames[offer.supplierId] ?: "مورد رقم ${offer.supplierId}"}")
            appendLine("رقم المورد: ${offer.supplierId}")
            appendLine("تاريخ العرض: ${date(offer.offerDate)}")
            appendLine("صلاحية العرض: ${date(offer.expiryDate)}")
            appendLine("شروط الدفع: ${offer.paymentTerms}")
            appendLine("بلد المنشأ: ${offer.countryOfOrigin}")
            appendLine("المصنع: ${offer.manufacturer}")
            offer.shelfLifeExpiryDate?.let { appendLine("صلاحية المنتج: ${date(it)}") }
            appendLine("ملاحظات: ${offer.notes}")
            appendLine("--------------------------------")
        }
        appendLine("تاريخ التصدير: ${DateFormat.getDateTimeInstance().format(Date())}")
        appendLine("تم إنشاء التقرير بواسطة تطبيق نهبل فارما.")
    }

    fun createPdf(context: Context, product: ProductEntity, offers: List<PriceOfferEntity>, supplierNames: Map<Long, String> = emptyMap()): File {
        val outputDir = File(context.cacheDir, "product_exports").apply { mkdirs() }
        val safeName = safeFileName(product.tradeNameEn.ifBlank { product.tradeNameAr })
        val file = File(outputDir, "${safeName}_report.pdf")
        val document = PdfDocument()
        var pageNumber = 0
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, ++pageNumber).create())
        var canvas = page.canvas
        var y = MARGIN

        fun paint(color: Int, size: Float, bold: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        val body = paint(Color.rgb(40, 52, 64), 10.5f)
        val label = paint(NAVY, 10.5f, true)
        val section = paint(TEAL, 14f, true)
        val title = paint(Color.WHITE, 19f, true)
        val small = paint(Color.GRAY, 8f)
        val subtitle = paint(Color.WHITE, 10f)

        fun newPage() {
            document.finishPage(page)
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, ++pageNumber).create())
            canvas = page.canvas
            y = MARGIN
        }
        fun ensure(height: Float) {
            if (y + height > PAGE_H - 48f) newPage()
        }
        fun drawTextBlock(value: String, textPaint: TextPaint, indent: Float = 0f) {
            val width = (PAGE_W - MARGIN * 2 - indent).toInt().coerceAtLeast(80)
            val layout = StaticLayout.Builder.obtain(value.ifBlank { "—" }, 0, value.ifBlank { "—" }.length, textPaint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(false)
                .build()
            ensure(layout.height + 7f)
            canvas.save()
            canvas.translate(MARGIN + indent, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 7f
        }
        fun drawSection(name: String) {
            ensure(34f)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = LIGHT }
            canvas.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 27f), 6f, 6f, p)
            drawTextBlock(name, section, 8f)
            y += 1f
        }
        fun drawField(name: String, value: String) {
            if (value.isBlank()) return
            drawTextBlock("$name: $value", body)
        }

        // Branded report header.
        canvas.drawRect(0f, 0f, PAGE_W.toFloat(), 92f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY })
        val heading = "نهبل فارما"
        canvas.drawText(heading, PAGE_W - MARGIN - title.measureText(heading), 38f, title)
        val sub = "تقرير بيانات الصنف الطبي"
        canvas.drawText(sub, PAGE_W - MARGIN - subtitle.measureText(sub), 61f, subtitle)
        y = 112f

        product.imageUri?.let { path ->
            val imageFile = File(path)
            if (imageFile.isFile) {
                val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                val bitmap = BitmapFactory.decodeFile(path, options)
                if (bitmap != null) {
                    val maxW = 125f
                    val maxH = 125f
                    val ratio = minOf(maxW / bitmap.width, maxH / bitmap.height, 1f)
                    val w = bitmap.width * ratio
                    val h = bitmap.height * ratio
                    ensure(h + 14f)
                    canvas.drawBitmap(bitmap, null, RectF(PAGE_W - MARGIN - w, y, PAGE_W - MARGIN, y + h), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                    bitmap.recycle()
                    y += h + 12f
                }
            }
        }

        drawSection("المعلومات الأساسية")
        drawField("رقم الصنف", product.id.toString())
        drawField("آخر تحديث", date(product.updatedAt))
        drawField("الاسم التجاري بالعربية", product.tradeNameAr)
        drawField("Trade name", product.tradeNameEn)
        drawField("الاسم العلمي بالعربية", product.scientificNameAr)
        drawField("Scientific name", product.scientificNameEn)
        drawField("التركيز", product.strength)
        drawField("الشكل الصيدلاني", product.dosageForm)
        drawField("حجم العبوة", product.packSize)
        drawField("الوحدة", product.unit)
        drawField("التصنيف", product.category)
        drawField("الشركة المصنعة", product.manufacturer)
        drawField("بلد المنشأ", product.countryOfOrigin)
        drawField("العلامة التجارية", product.brandName)
        drawField("رقم التسجيل", product.registrationNo)
        drawField("شهادات الجودة", product.qualityCertificates)
        drawField("الوصف", product.description)
        drawField("الحد الأدنى للصلاحية المطلوبة", "${product.minRequiredShelfLifeMonths} شهر")
        product.productionDate?.let { drawField("تاريخ الإنتاج", date(it)) }
        product.expiryDate?.let { drawField("تاريخ الانتهاء", date(it)) }

        drawSection("عروض الأسعار والموردون")
        if (offers.isEmpty()) drawTextBlock("لا توجد عروض أسعار مسجلة لهذا الصنف.", body)
        offers.forEachIndexed { index, offer ->
            ensure(110f)
            drawTextBlock("العرض ${index + 1}", label)
            drawField("السعر", "${offer.price} ${offer.currency}")
            drawField("الكمية المتاحة", offer.availableQty.toString())
            drawField("مدة التوريد", "${offer.supplyDurationDays} يوم")
            drawField("المورد", supplierNames[offer.supplierId] ?: "مورد رقم ${offer.supplierId}")
            drawField("رقم المورد", offer.supplierId.toString())
            drawField("تاريخ العرض", date(offer.offerDate))
            drawField("صلاحية العرض", date(offer.expiryDate))
            drawField("شروط الدفع", offer.paymentTerms)
            drawField("بلد المنشأ", offer.countryOfOrigin)
            drawField("المصنع", offer.manufacturer)
            offer.shelfLifeExpiryDate?.let { drawField("تاريخ انتهاء صلاحية المنتج", date(it)) }
            drawField("ملاحظات", offer.notes)
        }

        val footer = "نهبل فارما  •  ${DateFormat.getDateInstance().format(Date())}"
        canvas.drawText(footer, MARGIN, PAGE_H - 20f, small)
        document.finishPage(page)
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    /**
     * Writes an Excel-compatible .xlsx workbook with RTL sheets, styled headers,
     * frozen headings, filters, sensible widths and landscape print setup.
     */
    fun createXlsx(context: Context, product: ProductEntity, offers: List<PriceOfferEntity>, supplierNames: Map<Long, String> = emptyMap()): File {
        val outputDir = File(context.cacheDir, "product_exports").apply { mkdirs() }
        val safeName = safeFileName(product.tradeNameEn.ifBlank { product.tradeNameAr })
        val file = File(outputDir, "${safeName}_report.xlsx")
        val imageFile = product.imageUri?.let(::File)?.takeIf { it.isFile }
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            fun entry(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            entry("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
${if (imageFile != null) """<Default Extension="jpg" ContentType="image/jpeg"/>""" else ""}
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
<Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
${if (imageFile != null) """<Override PartName="/xl/drawings/drawing1.xml" ContentType="application/vnd.openxmlformats-officedocument.drawing+xml"/>""" else ""}
</Types>""")
            entry("_rels/.rels", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>""")
            entry("xl/workbook.xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheets><sheet name="بيانات الصنف" sheetId="1" r:id="rId1"/><sheet name="عروض الأسعار" sheetId="2" r:id="rId2"/></sheets></workbook>""")
            entry("xl/_rels/workbook.xml.rels", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
<Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>""")
            entry("xl/styles.xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
<fonts count="3"><font><sz val="10"/><name val="Arial"/></font><font><b/><sz val="15"/><color rgb="FFFFFFFF"/><name val="Arial"/></font><font><b/><sz val="10"/><color rgb="FFFFFFFF"/><name val="Arial"/></font></fonts>
<fills count="3"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill><fill><patternFill patternType="solid"><fgColor rgb="FF17324D"/><bgColor indexed="64"/></patternFill></fill></fills>
<borders count="2"><border/><border><left style="thin"><color rgb="FFD9E2EA"/></left><right style="thin"><color rgb="FFD9E2EA"/></right><top style="thin"><color rgb="FFD9E2EA"/></top><bottom style="thin"><color rgb="FFD9E2EA"/></bottom></border></borders>
<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
<cellXfs count="4"><xf numFmtId="0" fontId="0" fillId="0" borderId="1" applyAlignment="1"><alignment vertical="center" wrapText="1"/></xf><xf numFmtId="0" fontId="2" fillId="2" borderId="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf><xf numFmtId="0" fontId="1" fillId="2" borderId="1" applyAlignment="1"><alignment horizontal="right" vertical="center"/></xf><xf numFmtId="0" fontId="0" fillId="0" borderId="1" applyAlignment="1"><alignment horizontal="right" vertical="center" wrapText="1"/></xf></cellXfs>
</styleSheet>""")

            val fields = listOf(
                "الاسم التجاري بالعربية" to product.tradeNameAr,
                "Trade name" to product.tradeNameEn,
                "الاسم العلمي بالعربية" to product.scientificNameAr,
                "Scientific name" to product.scientificNameEn,
                "التركيز" to product.strength,
                "الشكل الصيدلاني" to product.dosageForm,
                "حجم العبوة" to product.packSize,
                "الوحدة" to product.unit,
                "التصنيف" to product.category,
                "الشركة المصنعة" to product.manufacturer,
                "بلد المنشأ" to product.countryOfOrigin,
                "العلامة التجارية" to product.brandName,
                "رقم التسجيل" to product.registrationNo,
                "رقم الصنف" to product.id.toString(),
                "آخر تحديث" to date(product.updatedAt),
                "شهادات الجودة" to product.qualityCertificates,
                "الوصف" to product.description,
                "الحد الأدنى للصلاحية المطلوبة (شهر)" to product.minRequiredShelfLifeMonths.toString(),
                "تاريخ الإنتاج" to (product.productionDate?.let(::date) ?: ""),
                "تاريخ الانتهاء" to (product.expiryDate?.let(::date) ?: "")
            )
            fun cell(ref: String, value: String, style: Int = 0) =
                """<c r="$ref" s="$style" t="inlineStr"><is><t xml:space="preserve">${xml(value)}</t></is></c>"""
            fun colName(index: Int): String {
                var n = index
                var out = ""
                while (n > 0) { val rem = (n - 1) % 26; out = ('A'.code + rem).toChar() + out; n = (n - 1) / 26 }
                return out
            }
            val sheet1Rows = buildString {
                append("""<row r="1" ht="30" customHeight="1"><c r="A1" s="2" t="inlineStr"><is><t>نهبل فارما - تقرير الصنف</t></is></c></row>""")
                append("""<row r="2" ht="24" customHeight="1"><c r="A2" s="1" t="inlineStr"><is><t>البيان</t></is></c><c r="B2" s="1" t="inlineStr"><is><t>التفاصيل</t></is></c></row>""")
                fields.forEachIndexed { i, pair ->
                    val row = i + 3
                    append("""<row r="$row" ht="22" customHeight="1">${cell("A$row", pair.first, 3)}${cell("B$row", pair.second, 0)}</row>""")
                }
            }
            val drawingTag = if (imageFile != null) """<drawing r:id="rId1"/>""" else ""
            val sheet1Rels = if (imageFile != null) """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/drawing" Target="../drawings/drawing1.xml"/></Relationships>""" else null
            entry("xl/worksheets/sheet1.xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheetPr><pageSetUpPr fitToPage="1"/></sheetPr><sheetViews><sheetView rightToLeft="1" workbookViewId="0"><pane ySplit="2" topLeftCell="A3" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews>
<cols><col min="1" max="1" width="34" customWidth="1"/><col min="2" max="2" width="48" customWidth="1"/><col min="3" max="7" width="16" customWidth="1"/></cols>
<sheetFormatPr defaultRowHeight="20"/><sheetData>$sheet1Rows</sheetData>
<pageMargins left="0.25" right="0.25" top="0.5" bottom="0.5" header="0.2" footer="0.2"/><pageSetup orientation="landscape" paperSize="9" fitToWidth="1" fitToHeight="0"/><printOptions horizontalCentered="1"/>$drawingTag
</worksheet>""")
            sheet1Rels?.let { entry("xl/worksheets/_rels/sheet1.xml.rels", it) }

            val offerHeaders = listOf("السعر", "العملة", "الكمية المتاحة", "مدة التوريد (يوم)", "اسم المورد", "رقم المورد", "تاريخ العرض", "تاريخ انتهاء العرض", "شروط الدفع", "بلد المنشأ", "المصنع", "انتهاء صلاحية المنتج", "ملاحظات")
            val offerRows = buildString {
                append("<row r=\"1\" ht=\"28\" customHeight=\"1\">")
                offerHeaders.forEachIndexed { i, v -> append(cell("${colName(i + 1)}1", v, 1)) }
                append("</row>")
                offers.forEachIndexed { index, offer ->
                    val values = listOf(offer.price.toString(), offer.currency, offer.availableQty.toString(),
                        offer.supplyDurationDays.toString(), supplierNames[offer.supplierId] ?: "مورد رقم ${offer.supplierId}", offer.supplierId.toString(), date(offer.offerDate),
                        date(offer.expiryDate), offer.paymentTerms, offer.countryOfOrigin, offer.manufacturer,
                        offer.shelfLifeExpiryDate?.let(::date) ?: "", offer.notes)
                    val row = index + 2
                    append("<row r=\"$row\" ht=\"30\" customHeight=\"1\">")
                    values.forEachIndexed { i, v -> append(cell("${colName(i + 1)}$row", v)) }
                    append("</row>")
                }
            }
            val lastRow = maxOf(1, offers.size + 1)
            val lastCol = colName(offerHeaders.size)
            entry("xl/worksheets/sheet2.xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
<sheetPr><pageSetUpPr fitToPage="1"/></sheetPr><sheetViews><sheetView rightToLeft="1" workbookViewId="0"><pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews>
<cols>${offerHeaders.indices.joinToString("") { """<col min="${it + 1}" max="${it + 1}" width="${if (it == 7 || it == 11) 34 else 19}" customWidth="1"/>""" }}</cols>
<sheetFormatPr defaultRowHeight="22"/><sheetData>$offerRows</sheetData><autoFilter ref="A1:${lastCol}$lastRow"/>
<pageMargins left="0.25" right="0.25" top="0.5" bottom="0.5" header="0.2" footer="0.2"/><pageSetup orientation="landscape" paperSize="9" fitToWidth="1" fitToHeight="0"/>
</worksheet>""")

            if (imageFile != null) {
                val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
                if (bitmap != null) {
                    val bytes = ByteArrayOutputStream()
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 82, bytes)
                    bitmap.recycle()
                    zip.putNextEntry(ZipEntry("xl/media/image1.jpg")); zip.write(bytes.toByteArray()); zip.closeEntry()
                    entry("xl/drawings/drawing1.xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<xdr:wsDr xmlns:xdr="http://schemas.openxmlformats.org/drawingml/2006/spreadsheetDrawing" xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">
<xdr:twoCellAnchor editAs="oneCell"><xdr:from><xdr:col>3</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>1</xdr:row><xdr:rowOff>0</xdr:rowOff></xdr:from><xdr:to><xdr:col>7</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>14</xdr:row><xdr:rowOff>0</xdr:rowOff></xdr:to>
<xdr:pic><xdr:nvPicPr><xdr:cNvPr id="2" name="Product image"/><xdr:cNvPicPr><a:picLocks noChangeAspect="1"/></xdr:cNvPicPr></xdr:nvPicPr><xdr:blipFill><a:blip r:embed="rId1" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"/><a:stretch><a:fillRect/></a:stretch></xdr:blipFill><xdr:spPr><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></xdr:spPr></xdr:pic><xdr:clientData/></xdr:twoCellAnchor></xdr:wsDr>""")
                    entry("xl/drawings/_rels/drawing1.xml.rels", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="../media/image1.jpg"/></Relationships>""")
                }
            }
        }
        return file
    }


    /** One lightweight PDF containing a page for every selected product. */
    fun createMultiPdf(context: Context, products: List<ProductEntity>): File {
        val dir = File(context.cacheDir, "product_exports").apply { mkdirs() }
        val file = File(dir, "nahbal_products_${System.currentTimeMillis()}.pdf")
        val doc = PdfDocument()
        products.forEachIndexed { index, product ->
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, index + 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas
            val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY; textSize = 20f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
            val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY; textSize = 12f }
            canvas.drawText("NAHBAL PHARMA - PRODUCT REPORT", MARGIN, 48f, title)
            canvas.drawText("Product ${index + 1} / ${products.size}", MARGIN, 72f, body)
            val rows = listOf(
                "Arabic trade name" to product.tradeNameAr, "Trade name" to product.tradeNameEn,
                "Scientific name" to product.scientificNameEn, "Arabic scientific name" to product.scientificNameAr,
                "Strength" to product.strength, "Dosage form" to product.dosageForm,
                "Pack size" to product.packSize, "Unit" to product.unit, "Category" to product.category,
                "Manufacturer" to product.manufacturer, "Country of origin" to product.countryOfOrigin,
                "Brand" to product.brandName, "Registration no." to product.registrationNo,
                "Quality certificates" to product.qualityCertificates, "Description" to product.description
            )
            var y = 110f
            rows.forEach { (label, value) ->
                canvas.drawText(label, MARGIN, y, title.apply { textSize = 11f })
                canvas.drawText(value.take(75), 205f, y, body)
                y +=  thirty()
            }
            doc.finishPage(page)
        }
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    /** Single-sheet XLSX workbook with all selected products as rows. */
    fun createMultiXlsx(context: Context, products: List<ProductEntity>): File {
        val dir = File(context.cacheDir, "product_exports").apply { mkdirs() }
        val file = File(dir, "nahbal_products_${System.currentTimeMillis()}.xlsx")
        val headers = listOf("رقم الصنف", "الاسم بالعربية", "Trade name", "الاسم العلمي", "Scientific name", "التركيز", "الشكل", "العبوة", "الوحدة", "التصنيف", "الشركة المصنعة", "بلد المنشأ", "العلامة التجارية", "رقم التسجيل", "شهادات الجودة", "الوصف")
        fun col(n0: Int): String {
            var n = n0 + 1
            var s = ""
            while (n > 0) { val r = (n - 1) % 26; s = ('A'.code + r).toChar() + s; n = (n - 1) / 26 }
            return s
        }
        fun cell(ref: String, value: String, style: Int = 0) =
            """<c r="$ref" s="$style" t="inlineStr"><is><t xml:space="preserve">${xml(value)}</t></is></c>"""
        val sheet = buildString {
            append("""<row r="1" ht="32" customHeight="1">""")
            headers.forEachIndexed { i, h -> append(cell(col(i) + "1", h, 1)) }
            append("</row>")
            products.forEachIndexed { index, p ->
                val values = listOf(p.id.toString(), p.tradeNameAr, p.tradeNameEn, p.scientificNameAr, p.scientificNameEn,
                    p.strength, p.dosageForm, p.packSize, p.unit, p.category, p.manufacturer, p.countryOfOrigin,
                    p.brandName, p.registrationNo, p.qualityCertificates, p.description)
                val row = index + 2
                append("<row r=\"$row\" ht=\"28\" customHeight=\"1\">")
                values.forEachIndexed { i, v -> append(cell(col(i) + row, v)) }
                append("</row>")
            }
        }
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            fun entry(name: String, data: String) {
                zip.putNextEntry(ZipEntry(name)); zip.write(data.toByteArray(Charsets.UTF_8)); zip.closeEntry()
            }
            entry("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>""")
            entry("_rels/.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
            entry("xl/workbook.xml", """<?xml version="1.0" encoding="UTF-8"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="الأصناف المحددة" sheetId="1" r:id="rId1"/></sheets></workbook>""")
            entry("xl/_rels/workbook.xml.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/><Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/></Relationships>""")
            entry("xl/styles.xml", """<?xml version="1.0" encoding="UTF-8"?><styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><fonts count="2"><font><sz val="10"/><name val="Arial"/></font><font><b/><sz val="10"/><color rgb="FFFFFFFF"/><name val="Arial"/></font></fonts><fills count="3"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill><fill><patternFill patternType="solid"><fgColor rgb="FF17324D"/><bgColor indexed="64"/></patternFill></fill></fills><borders count="1"><border/></borders><cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs><cellXfs count="2"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/><xf numFmtId="0" fontId="1" fillId="2" borderId="0" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf></cellXfs></styleSheet>""")
            entry("xl/worksheets/sheet1.xml", """<?xml version="1.0" encoding="UTF-8"?><worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetViews><sheetView rightToLeft="1" workbookViewId="0"><pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews><sheetFormatPr defaultRowHeight="22"/><sheetData>$sheet</sheetData><autoFilter ref="A1:${col(headers.size - 1)}${products.size + 1}"/></worksheet>""")
        }
        return file
    }

    private fun thirty(): Float = 30f

    private fun date(value: Long): String = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(value))
    private fun safeFileName(value: String): String = value.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(40).ifBlank { "product" }
    private fun xml(value: String): String = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;")
}
