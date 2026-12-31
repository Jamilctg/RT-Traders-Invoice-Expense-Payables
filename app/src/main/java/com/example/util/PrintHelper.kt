package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Base64
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.R
import com.example.data.CourierRecord
import com.example.data.ExpenseRecord
import com.example.data.InvoiceRecord
import com.example.data.PayableRecord
import com.example.util.Formatters.escapeHtml
import com.example.util.Formatters.money
import com.example.util.Formatters.todayIso
import java.io.ByteArrayOutputStream

/**
 * Generates crisp A4 PDF/Print memos and reports identical to the RT Traders HTML layout,
 * with the provided RT Traders logo image embedded everywhere the brand heading appears.
 */
object PrintHelper {
    @Volatile
    private var cachedLogoDataUri: String? = null

    private fun logoDataUri(context: Context): String {
        cachedLogoDataUri?.let { return it }
        val bytes = runCatching {
            val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.rt_traders_logo)
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
            stream.toByteArray()
        }.getOrDefault(ByteArray(0))
        val uri = if (bytes.isNotEmpty()) {
            "data:image/png;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
        } else {
            ""
        }
        cachedLogoDataUri = uri
        return uri
    }

    private fun printHtml(context: Context, jobName: String, bodyHtml: String) {
        val fullHtml = """
            <!doctype html>
            <html lang="bn">
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <style>
            @page{size:A4;margin:10mm}
            *{box-sizing:border-box;-webkit-print-color-adjust:exact!important;print-color-adjust:exact!important}
            body{margin:0;padding:0;background:#fff;color:#0f172a;font-family:"Noto Sans Bengali",system-ui,Arial,sans-serif}
            .print-sheet{color:#0f172a;background:#fff;border:1px solid #cbd5e1;border-radius:14px;overflow:hidden}
            .print-hero{background:linear-gradient(135deg,#0f172a,#101d36 55%,#1677df);color:#fff;padding:18px 22px;display:flex;justify-content:space-between;align-items:center;gap:16px}
            .logo-pill{background:#ffffff;border-radius:10px;padding:6px 12px;display:inline-flex;align-items:center;justify-content:center}
            .logo-hero-img{height:48px;width:auto;display:block;object-fit:contain}
            .logo-memo-img{height:64px;width:auto;display:block;margin:0 auto 4px;object-fit:contain}
            .logo-foot-img{height:16px;width:auto;vertical-align:middle;margin:0 4px}
            .print-brand p{margin:6px 0 0;font-size:12px;color:#e2e8f0;font-weight:600}
            .print-doc-meta{text-align:right}
            .print-badge{display:inline-block;background:rgba(255,255,255,.18);border:1px solid rgba(255,255,255,.32);padding:4px 12px;border-radius:99px;font-size:11px;font-weight:700;margin-bottom:6px}
            .print-doc-id{font-size:14px;font-weight:800}
            .print-doc-date{font-size:11px;color:#e2e8f0;margin-top:2px}
            .print-body{padding:18px 22px}
            .print-info-grid{display:table;width:100%;border-spacing:10px 0;margin:0 -10px 14px}
            .print-info-cell{display:table-cell;vertical-align:top;width:50%}
            .print-info-card{background:#f8fafc;border:1px solid #e2e8f0;border-left:4px solid #1677df;border-radius:10px;padding:10px 13px;font-size:12.5px;line-height:1.65}
            .print-info-card .ic-title{font-size:10px;font-weight:800;color:#64748b;margin-bottom:3px;text-transform:uppercase}
            .print-sheet table{width:100%;border-collapse:collapse;margin:12px 0 16px;border:1px solid #cbd5e1}
            .print-sheet th{background:#101d36;color:#fff;font-size:12px;padding:9px 11px;text-align:left}
            .print-sheet td{border-top:1px solid #e2e8f0;padding:9px 11px;font-size:12.5px;color:#1e293b}
            .print-sheet tbody tr:nth-child(even){background:#f8fafc}
            .ta-right{text-align:right;white-space:nowrap}
            .ta-center{text-align:center}
            .print-sum{width:290px;margin-left:auto;background:#f8fafc;border:1px solid #cbd5e1;border-radius:12px;padding:10px 14px}
            .print-sum div{display:flex;justify-content:space-between;padding:4px 0;font-size:13px;color:#334155}
            .print-sum .g{border-top:2px solid #101d36;margin-top:6px;padding-top:8px;font-size:15px;font-weight:800;color:#1677df}
            .print-status{display:inline-block;padding:2px 9px;border-radius:99px;font-size:11px;font-weight:700;background:#dcfce7;color:#166534}
            .print-foot{margin-top:16px;padding:10px 22px;background:#f1f5f9;border-top:1px solid #e2e8f0;display:flex;justify-content:space-between;align-items:center;font-size:11px;color:#64748b}
            .memo{color:#000;background:#fff;border:2px solid #101d36;border-radius:10px;padding:16px;font-size:12px}
            .memo .tag{display:table;margin:6px auto 12px;border:1px solid #101d36;border-radius:99px;padding:3px 18px;font-weight:700;font-size:12px}
            .memo table{width:100%;border-collapse:collapse;margin-top:8px}
            .memo th,.memo td{border:1px solid #101d36;padding:6px 8px;text-align:left;vertical-align:top}
            .memo .r{text-align:right;white-space:nowrap}
            .memo h3{margin:12px 0 4px;font-size:13px}
            .memo-foot{text-align:center;margin-top:12px;font-size:11px;color:#475569}
            </style>
            </head>
            <body>$bodyHtml</body>
            </html>
        """.trimIndent()

        try {
            val webView = WebView(context)
            webView.settings.javaScriptEnabled = false
            webView.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = true

                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                        ?: run {
                            Toast.makeText(context, "প্রিন্ট সার্ভিস পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
                            return
                        }
                    val adapter = webView.createPrintDocumentAdapter(jobName)
                    val attributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .build()
                    printManager.print(jobName, adapter, attributes)
                }
            }
            webView.loadDataWithBaseURL(null, fullHtml, "text/html", "UTF-8", null)
        } catch (e: Exception) {
            Toast.makeText(context, "প্রিন্ট তৈরি করা যায়নি: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun heroBrandHtml(logo: String, subtitle: String): String {
        val brandMark = if (logo.isNotEmpty()) {
            """<div class="logo-pill"><img class="logo-hero-img" src="$logo" alt="RT Traders" /></div>"""
        } else {
            """<h1 style="margin:0;color:#fff">RT TRADERS</h1>"""
        }
        return """<div class="print-brand">$brandMark<p>${escapeHtml(subtitle)}</p></div>"""
    }

    private fun memoLogoHtml(logo: String): String {
        return if (logo.isNotEmpty()) {
            """<img class="logo-memo-img" src="$logo" alt="RT Traders" />"""
        } else {
            """<h1 style="margin:0;text-align:center">RT TRADERS</h1>"""
        }
    }

    private fun footLogoHtml(logo: String): String {
        return if (logo.isNotEmpty()) {
            """<img class="logo-foot-img" src="$logo" alt="RT Traders" />"""
        } else {
            """<b>RT Traders</b>"""
        }
    }

    fun printInvoice(context: Context, x: InvoiceRecord) {
        val logo = logoDataUri(context)
        val isPaid = x.due <= 0.0
        val rows = x.items.mapIndexed { idx, item ->
            """<tr><td class="ta-center">${idx + 1}</td><td>${escapeHtml(item.name)}</td><td class="ta-right"><b>${money(item.price)}</b></td></tr>"""
        }.joinToString("")
        val today = todayIso()
        val body = """
            <div class="print-sheet">
              <div class="print-hero">
                ${heroBrandHtml(logo, "মেমো / Invoice")}
                <div class="print-doc-meta">
                  <div class="print-badge">${escapeHtml(x.type)}</div>
                  <div class="print-doc-id">মেমো নং: ${escapeHtml(x.id)}</div>
                  <div class="print-doc-date">তারিখ: ${escapeHtml(x.date)}</div>
                </div>
              </div>
              <div class="print-body">
                <div class="print-info-grid">
                  <div class="print-info-cell">
                    <div class="print-info-card">
                      <div class="ic-title">ক্রেতার তথ্য / Bill To</div>
                      <b>${escapeHtml(x.name.ifBlank { "Direct Shop Customer" })}</b><br>
                      ${if (x.phone.isNotBlank()) "মোবাইল: ${escapeHtml(x.phone)}<br>" else ""}
                      ${if (x.address.isNotBlank()) "ঠিকানা: ${escapeHtml(x.address)}" else ""}
                    </div>
                  </div>
                  <div class="print-info-cell">
                    <div class="print-info-card">
                      <div class="ic-title">মেমো সারাংশ</div>
                      ${if (isPaid) """অবস্থা: <span class="print-status">পরিশোধিত (Paid)</span><br>""" else ""}
                      মোট পণ্য: ${x.items.size}টি<br>
                      পেমেন্ট মাধ্যম: ${escapeHtml(x.advanceMethod.ifBlank { "—" })}
                    </div>
                  </div>
                </div>
                <table>
                  <thead><tr><th class="ta-center" style="width:46px">#</th><th>পণ্যের বিবরণ</th><th class="ta-right" style="width:160px">বিক্রিত মূল্য</th></tr></thead>
                  <tbody>$rows</tbody>
                </table>
                <div class="print-sum">
                  <div><span>মোট বিক্রিত মূল্য</span><b>${money(x.subtotal)}</b></div>
                  <div><span>(-) অগ্রিম পেমেন্ট</span><b>− ${money(x.advance)}</b></div>
                  <div class="g"><span>টোটাল</span><b>${money(x.due)}</b></div>
                </div>
              </div>
              <div class="print-foot">
                <span>ধন্যবাদ আমাদের সাথে থাকার জন্য — ${footLogoHtml(logo)}</span>
                <span>তৈরির তারিখ: $today</span>
              </div>
            </div>
        """.trimIndent()
        printHtml(context, "Invoice_${x.id}", body)
    }

    fun printExpenses(context: Context, list: List<ExpenseRecord>, title: String) {
        val logo = logoDataUri(context)
        data class FlatExpense(val date: String, val note: String, val method: String, val amount: Double)
        val lines = list.flatMap { exp ->
            if (exp.items.isNotEmpty()) {
                exp.items.map { FlatExpense(exp.date, it.note, exp.method, it.amount) }
            } else {
                listOf(FlatExpense(exp.date, exp.note, exp.method, exp.amount))
            }
        }
        val rows = lines.mapIndexed { idx, row ->
            """<tr><td class="ta-center">${idx + 1}</td><td>${escapeHtml(row.date)}</td><td>${escapeHtml(row.note)}</td><td>${escapeHtml(row.method)}</td><td class="ta-right"><b>${money(row.amount)}</b></td></tr>"""
        }.joinToString("")
        val totalAmount = lines.sumOf { it.amount }
        val body = """
            <div class="print-sheet">
              <div class="print-hero">
                ${heroBrandHtml(logo, title)}
                <div class="print-doc-meta">
                  <div class="print-badge">Expense Report</div>
                  <div class="print-doc-id">মোট রশিদ: ${list.size}টি</div>
                  <div class="print-doc-date">প্রস্তুতের তারিখ: ${todayIso()}</div>
                </div>
              </div>
              <div class="print-body">
                <table>
                  <thead><tr><th class="ta-center">#</th><th>তারিখ</th><th>বিবরণ</th><th>মাধ্যম</th><th class="ta-right">টাকা</th></tr></thead>
                  <tbody>$rows</tbody>
                </table>
                <div class="print-sum"><div class="g"><span>মোট খরচ</span><b>${money(totalAmount)}</b></div></div>
              </div>
              <div class="print-foot">
                <span>${footLogoHtml(logo)} · Expense Statement</span>
                <span>Offline Generated Report</span>
              </div>
            </div>
        """.trimIndent()
        printHtml(context, "Expense_Report_${todayIso()}", body)
    }

    fun printPayable(context: Context, x: PayableRecord) {
        val logo = logoDataUri(context)
        val body = """
            <div class="print-sheet">
              <div class="print-hero">
                ${heroBrandHtml(logo, "পাওনাদার রসিদ / PAYABLE SLIP")}
                <div class="print-doc-meta">
                  <div class="print-badge">Payable Record</div>
                  <div class="print-doc-id">${escapeHtml(x.id)}</div>
                  <div class="print-doc-date">তারিখ: ${escapeHtml(x.date)}</div>
                </div>
              </div>
              <div class="print-body">
                <div class="print-info-grid">
                  <div class="print-info-cell">
                    <div class="print-info-card">
                      <div class="ic-title">পাওনাদারের তথ্য</div>
                      <b>${escapeHtml(x.name.ifBlank { "—" })}</b><br>
                      মোবাইল: ${escapeHtml(x.phone.ifBlank { "—" })}<br>
                      ঠিকানা: ${escapeHtml(x.address.ifBlank { "—" })}
                    </div>
                  </div>
                  <div class="print-info-cell">
                    <div class="print-info-card">
                      <div class="ic-title">কী কাজে খরচ হয়েছে</div>
                      ${escapeHtml(x.note.ifBlank { "—" })}
                    </div>
                  </div>
                </div>
                <div class="print-sum">
                  <div><span>রেকর্ড আইডি</span><b>${escapeHtml(x.id)}</b></div>
                  <div class="g"><span>মোট পাওনা টাকা</span><b>${money(x.amount)}</b></div>
                </div>
              </div>
              <div class="print-foot">
                <span>${footLogoHtml(logo)} · Payable Statement</span>
                <span>তৈরির তারিখ: ${todayIso()}</span>
              </div>
            </div>
        """.trimIndent()
        printHtml(context, "Payable_${x.id}", body)
    }

    fun printPayableReport(context: Context, list: List<PayableRecord>, monthLabel: String) {
        val logo = logoDataUri(context)
        val rows = list.joinToString("") { x ->
            """<tr><td>${escapeHtml(x.date)}</td><td>${escapeHtml(x.name)}</td><td>${escapeHtml(x.phone.ifBlank { "—" })}</td><td>${escapeHtml(x.note)}</td><td class="ta-right"><b>${money(x.amount)}</b></td></tr>"""
        }
        val body = """
            <div class="print-sheet">
              <div class="print-hero">
                ${heroBrandHtml(logo, "পাওনাদার রিপোর্ট ($monthLabel)")}
                <div class="print-doc-meta">
                  <div class="print-badge">Payable Report</div>
                  <div class="print-doc-id">মোট: ${list.size} জন</div>
                  <div class="print-doc-date">তারিখ: ${todayIso()}</div>
                </div>
              </div>
              <div class="print-body">
                <table>
                  <thead><tr><th>তারিখ</th><th>নাম</th><th>মোবাইল</th><th>বিবরণ</th><th class="ta-right">টাকা</th></tr></thead>
                  <tbody>$rows</tbody>
                </table>
                <div class="print-sum"><div class="g"><span>মোট পাওনাদার</span><b>${money(list.sumOf { it.amount })}</b></div></div>
              </div>
              <div class="print-foot">
                <span>${footLogoHtml(logo)} · Payable Summary</span>
                <span>Offline Generated Report</span>
              </div>
            </div>
        """.trimIndent()
        printHtml(context, "Payable_Report_${todayIso()}", body)
    }

    private fun courierTableHtml(list: List<CourierRecord>): String {
        val rows = list.joinToString("") { x ->
            """<tr><td>${escapeHtml(x.date)}</td><td>${escapeHtml(x.name)}</td><td>${escapeHtml(x.invoice.ifBlank { "—" })}</td><td>${escapeHtml(x.method)}</td><td class="r">${money(x.amount)}</td></tr>"""
        }
        return """<table>
            <tr><th>তারিখ</th><th>কুরিয়ার</th><th>কুরিয়ার ইনভয়েস</th><th>মাধ্যম</th><th class="r">টাকা</th></tr>
            $rows
            <tr><th colspan="4" class="r">টোটাল</th><th class="r">${money(list.sumOf { it.amount })}</th></tr>
        </table>"""
    }

    fun printCourierMemo(context: Context, list: List<CourierRecord>, title: String) {
        val logo = logoDataUri(context)
        val body = """
            <div class="memo">
              ${memoLogoHtml(logo)}
              <div class="tag">${escapeHtml(title)}</div>
              ${courierTableHtml(list)}
              <div class="memo-foot">তৈরির তারিখ: ${todayIso()}</div>
            </div>
        """.trimIndent()
        printHtml(context, "Courier_Memo_${todayIso()}", body)
    }

    fun printSalesReport(context: Context, list: List<InvoiceRecord>, monthLabel: String, cp: List<CourierRecord>) {
        val logo = logoDataUri(context)
        val head = """<tr><th>মেমো / তারিখ</th><th>নাম</th><th>পণ্য</th><th class="r">মূল্য</th><th class="r">অগ্রিম</th><th class="r">টোটাল</th></tr>"""
        fun section(title: String, items: List<InvoiceRecord>): String {
            if (items.isEmpty()) return ""
            val rows = items.joinToString("") { x ->
                val prods = x.items.joinToString("<br>") { "${escapeHtml(it.name)} (${money(it.price)})" }
                """<tr><td>${escapeHtml(x.id)}<br>${escapeHtml(x.date)}</td><td>${escapeHtml(x.name.ifBlank { "—" })}</td><td>$prods</td><td class="r">${money(x.subtotal)}</td><td class="r">${money(x.advance)}</td><td class="r">${money(x.due)}</td></tr>"""
            }
            return """<h3>$title (${items.size}টি)</h3><table>$head$rows
                <tr><th colspan="3" class="r">উপ-মোট</th><th class="r">${money(items.sumOf { it.subtotal })}</th><th class="r">${money(items.sumOf { it.advance })}</th><th class="r">${money(items.sumOf { it.due })}</th></tr>
            </table>"""
        }
        val orderList = list.filter { it.type != "Direct Shop Sale" }
        val shopList = list.filter { it.type == "Direct Shop Sale" }
        val grandSales = list.sumOf { it.subtotal } + cp.sumOf { it.amount }
        val grandAdv = list.sumOf { it.advance }
        val grandDue = list.sumOf { it.due }
        val body = """
            <div class="memo" style="font-size:11px">
              ${memoLogoHtml(logo)}
              <div class="tag">বিক্রয় রিপোর্ট মেমো · ${escapeHtml(monthLabel)}</div>
              ${section("অর্ডার বিক্রি", orderList)}
              ${section("দোকান বিক্রি", shopList)}
              ${if (cp.isNotEmpty()) "<h3>কুরিয়ার থেকে পাওয়া</h3>" + courierTableHtml(cp) else ""}
              <table>
                <tr><th>সর্বমোট বিক্রি (কুরিয়ারসহ)</th><th class="r">${money(grandSales)}</th></tr>
                <tr><th>সর্বমোট অগ্রিম</th><th class="r">${money(grandAdv)}</th></tr>
                <tr><th>টোটাল</th><th class="r">${money(grandDue)}</th></tr>
              </table>
              <div class="memo-foot">তৈরির তারিখ: ${todayIso()}</div>
            </div>
        """.trimIndent()
        printHtml(context, "Sales_Report_${todayIso()}", body)
    }
}
