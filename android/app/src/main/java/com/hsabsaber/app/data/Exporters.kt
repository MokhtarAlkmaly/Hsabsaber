package com.hsabsaber.app.data

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.res.ResourcesCompat
import com.hsabsaber.app.R
import java.io.OutputStream
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * تصدير الجدول الكامل إلى PDF و Excel (xlsx) — بدون مكتبات خارجية.
 * PDF عبر PdfDocument، و XLSX عبر حزمة ZIP من XML مطابق لمواصفة OOXML.
 */

private fun f2(n: Double) = String.format(Locale.US, "%.2f", n)
private fun mTypeLabel(t: String) = if (t == "pct") "نسبة %" else "مبلغ"

val EXPORT_HEADERS = listOf(
    "#", "الصنف", "التاريخ", "الشراء", "الوحدات", "شراء الوحدة", "نوع الربح",
    "قيمة الربح", "بيع الوحدة", "ربح الوحدة", "المبيعات", "الربح", "الهامش %", "العائد %"
)

/** قيم الصف كنصوص (للهوامش في PDF) */
private fun rowStrings(idx: Int, it: ItemEntity): List<String> = listOf(
    idx.toString(), it.name, it.date, f2(it.buy), f2(it.units), f2(it.unit),
    mTypeLabel(it.mType), f2(it.mVal), f2(it.sell), f2(it.pUnit),
    f2(it.sales), f2(it.profit), f2(it.margin), f2(it.roi)
)

/** قيم الصف للأرقام الحقيقية في Excel */
private fun rowValues(idx: Int, it: ItemEntity): List<Any> = listOf(
    idx, it.name, it.date, it.buy, it.units, it.unit,
    mTypeLabel(it.mType), it.mVal, it.sell, it.pUnit,
    it.sales, it.profit, it.margin, it.roi
)

// ==================== PDF ====================

private val PDF_COL_W = floatArrayOf(
    26f, 100f, 58f, 58f, 46f, 60f, 48f, 52f, 60f, 56f, 60f, 60f, 50f, 50f
) // المجموع 784

private const val PDF_PAGE_W = 842f  // A4 أفقي (نقاط)
private const val PDF_PAGE_H = 595f
private const val PDF_ROW_H = 16f
private const val PDF_HEADER_H = 22f
private const val PDF_TITLE_H = 42f

fun exportPdf(context: Context, uri: Uri, items: List<ItemEntity>): Boolean = try {
    val doc = PdfDocument()
    val bold = ResourcesCompat.getFont(context, R.font.tajawal_bold) ?: Typeface.DEFAULT_BOLD
    val regular = ResourcesCompat.getFont(context, R.font.tajawal_regular) ?: Typeface.DEFAULT

    val navy = 0xFF16324F.toInt()
    val navyLite = 0xFF1E4E79.toInt()
    val ink = 0xFF1A2230.toInt()
    val muted = 0xFF66707F.toInt()
    val rowAlt = 0xFFF3F6FB.toInt()
    val headBg = 0xFFEAF3FF.toInt()
    val green = 0xFF1A8F3C.toInt()
    val red = 0xFFC62828.toInt()
    val white = 0xFFFFFFFF.toInt()

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = white; textSize = 16f; typeface = Typeface.create(bold, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = white; textSize = 9f; typeface = regular; textAlign = Paint.Align.LEFT
    }
    val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = white; textSize = 8f; typeface = Typeface.create(bold, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    val tdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink; textSize = 7.5f; typeface = regular; textAlign = Paint.Align.RIGHT
    }
    val tdBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink; textSize = 7.5f; typeface = Typeface.create(bold, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    val bgPaint = Paint().apply { color = rowAlt }
    val headBand = Paint().apply { color = navy }
    val headBand2 = Paint().apply { color = navyLite }
    val totBand = Paint().apply { color = headBg }
    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = muted; textSize = 8f; typeface = regular; textAlign = Paint.Align.CENTER
    }

    val totalW = PDF_COL_W.sum()
    val right0 = (PDF_PAGE_W + totalW) / 2f   // الجدول من اليمين (RTL) ومحاذى للوسط

    fun colRight(i: Int): Float {
        var x = right0
        for (k in 0 until i) x -= PDF_COL_W[k]
        return x
    }

    var pageNo = 1
    var page = doc.startPage(PdfDocument.PageInfo.Builder(PDF_PAGE_W.toInt(), PDF_PAGE_H.toInt(), pageNo).create())
    var canvas = page.canvas
    var y = 0f

    fun drawChrome(isFirst: Boolean) {
        canvas.drawRect(0f, 0f, PDF_PAGE_W, PDF_TITLE_H, headBand)
        canvas.drawText("حاسب صابر — تقرير الأصناف", PDF_PAGE_W - 24f, 27f, titlePaint)
        val sub = "التاريخ: ${Repository.today()}  •  عدد الأصناف: ${items.size}"
        canvas.drawText(sub, 24f, 27f, subPaint)
        y = PDF_TITLE_H + 6f
        // رأس الجدول
        canvas.drawRect(24f, y, PDF_PAGE_W - 24f, y + PDF_HEADER_H, headBand2)
        EXPORT_HEADERS.forEachIndexed { i, h ->
            canvas.drawText(h, colRight(i) - 4f, y + 15f, thPaint)
        }
        y += PDF_HEADER_H
    }

    drawChrome(true)

    items.forEachIndexed { idx, it ->
        if (y + PDF_ROW_H > PDF_PAGE_H - 30f) {
            doc.finishPage(page)
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PDF_PAGE_W.toInt(), PDF_PAGE_H.toInt(), pageNo).create())
            canvas = page.canvas
            drawChrome(false)
        }
        if (idx % 2 == 1) canvas.drawRect(24f, y, PDF_PAGE_W - 24f, y + PDF_ROW_H, bgPaint)
        val vals = rowStrings(idx + 1, it)
        vals.forEachIndexed { i, v ->
            val p = when (i) {
                0 -> tdBold
                1 -> tdBold
                11 -> tdBold.apply { color = if (it.profit >= 0) green else red }
                else -> tdPaint
            }
            canvas.drawText(v, colRight(i) - 4f, y + 11.5f, p)
        }
        // إعادة اللون الأسود للأعمدة الأخرى بعد عمود الربح
        tdBold.color = ink
        y += PDF_ROW_H
    }

    // صف الإجماليات
    if (items.isNotEmpty()) {
        if (y + PDF_ROW_H > PDF_PAGE_H - 30f) {
            doc.finishPage(page)
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PDF_PAGE_W.toInt(), PDF_PAGE_H.toInt(), pageNo).create())
            canvas = page.canvas
            drawChrome(false)
        }
        canvas.drawRect(24f, y, PDF_PAGE_W - 24f, y + PDF_ROW_H, totBand)
        val totBuy = items.sumOf { i -> i.buy }
        val totSales = items.sumOf { i -> i.sales }
        val totProfit = items.sumOf { i -> i.profit }
        val tots = MutableList(EXPORT_HEADERS.size) { "" }
        tots[1] = "الإجمالي"
        tots[3] = f2(totBuy)
        tots[10] = f2(totSales)
        tots[11] = f2(totProfit)
        tots.forEachIndexed { i, v ->
            if (v.isEmpty()) return@forEachIndexed
            val p = if (i == 11) tdBold.apply { color = if (totProfit >= 0) green else red } else tdBold
            canvas.drawText(v, colRight(i) - 4f, y + 11.5f, p)
        }
        tdBold.color = ink
        y += PDF_ROW_H
    }

    canvas.drawText("صفحة $pageNo", PDF_PAGE_W / 2f, PDF_PAGE_H - 14f, footerPaint)
    doc.finishPage(page)

    val out: OutputStream? = context.contentResolver.openOutputStream(uri)
    if (out == null) {
        doc.close()
        false
    } else {
        out.use { doc.writeTo(it) }
        doc.close()
        true
    }
} catch (e: Exception) {
    false
}

// ==================== XLSX ====================

private fun esc(s: String): String = buildString(s.length) {
    for (c in s) when (c) {
        '&' -> append("&amp;")
        '<' -> append("&lt;")
        '>' -> append("&gt;")
        '"' -> append("&quot;")
        '\'' -> append("&apos;")
        else -> append(c)
    }
}

private fun colRef(i: Int): String {
    // 0 -> A ، 13 -> N
    return ('A' + i).toString()
}

private fun numXml(v: Double): String {
    val x = if (v.isFinite()) v else 0.0
    return if (x == x.toLong().toDouble()) x.toLong().toString() else x.toString()
}

private fun ZipOutputStream.put(name: String, xml: String) {
    putNextEntry(ZipEntry(name))
    write(xml.toByteArray(Charsets.UTF_8))
    closeEntry()
}

fun exportXlsx(context: Context, uri: Uri, items: List<ItemEntity>): Boolean = try {
    val out: OutputStream? = context.contentResolver.openOutputStream(uri)
    if (out == null) false
    else {
        out.use { stream ->
            ZipOutputStream(stream).use { zip ->
                zip.put(
                    "[Content_Types].xml",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""
                )
                zip.put(
                    "_rels/.rels",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
                )
                zip.put(
                    "xl/workbook.xml",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheets><sheet name="الأصناف" sheetId="1" r:id="rId1"/></sheets>
</workbook>"""
                )
                zip.put(
                    "xl/_rels/workbook.xml.rels",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""
                )
                zip.put(
                    "xl/styles.xml",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
<fonts count="2">
<font><sz val="11"/><name val="Calibri"/></font>
<font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
</fonts>
<fills count="3">
<fill><patternFill patternType="none"/></fill>
<fill><patternFill patternType="gray125"/></fill>
<fill><patternFill patternType="solid"><fgColor rgb="FF16324F"/><bgColor indexed="64"/></patternFill></fill>
</fills>
<borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
<cellXfs count="3">
<xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
<xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
<xf numFmtId="2" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
</cellXfs>
<cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles>
</styleSheet>"""
                )

                // بناء ورقة العمل
                val sb = StringBuilder()
                sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
                sb.append("""<sheetViews><sheetView rightToLeft="1" workbookViewId="0"/></sheetViews>""")
                sb.append("""<sheetFormatPr defaultRowHeight="15"/>""")
                val widths = intArrayOf(5, 20, 11, 11, 9, 12, 10, 11, 12, 11, 12, 12, 10, 10)
                sb.append("<cols>")
                widths.forEachIndexed { i, w ->
                    sb.append("""<col min="${i + 1}" max="${i + 1}" width="$w" customWidth="1"/>""")
                }
                sb.append("</cols><sheetData>")

                // صف الرأس
                sb.append("""<row r="1" ht="22" customHeight="1">""")
                EXPORT_HEADERS.forEachIndexed { i, h ->
                    sb.append("""<c r="${colRef(i)}1" s="1" t="inlineStr"><is><t>${esc(h)}</t></is></c>""")
                }
                sb.append("</row>")

                // صفوف البيانات
                items.forEachIndexed { idx, it ->
                    val r = idx + 2
                    sb.append("""<row r="$r">""")
                    rowValues(idx + 1, it).forEachIndexed { i, v ->
                        val ref = "${colRef(i)}$r"
                        when (v) {
                            is String -> sb.append("""<c r="$ref" t="inlineStr"><is><t>${esc(v)}</t></is></c>""")
                            is Int -> sb.append("""<c r="$ref"><v>$v</v></c>""")
                            is Double -> sb.append("""<c r="$ref" s="2"><v>${numXml(v)}</v></c>""")
                            else -> sb.append("""<c r="$ref" t="inlineStr"><is><t>${esc(v.toString())}</t></is></c>""")
                        }
                    }
                    sb.append("</row>")
                }

                // صف الإجماليات
                if (items.isNotEmpty()) {
                    val r = items.size + 2
                    sb.append("""<row r="$r">""")
                    val totBuy = items.sumOf { it.buy }
                    val totSales = items.sumOf { it.sales }
                    val totProfit = items.sumOf { it.profit }
                    val vals: List<Any> = listOf(
                        "", "الإجمالي", "", totBuy, "", "", "", "", "", "",
                        totSales, totProfit, "", ""
                    )
                    vals.forEachIndexed { i, v ->
                        val ref = "${colRef(i)}$r"
                        when (v) {
                            is String -> if (v.isNotEmpty())
                                sb.append("""<c r="$ref" s="1" t="inlineStr"><is><t>${esc(v)}</t></is></c>""")
                            is Double -> sb.append("""<c r="$ref" s="2"><v>${numXml(v)}</v></c>""")
                        }
                    }
                    sb.append("</row>")
                }

                sb.append("</sheetData></worksheet>")
                zip.put("xl/worksheets/sheet1.xml", sb.toString())
            }
        }
        true
    }
} catch (e: Exception) {
    false
}
