package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.InvoiceRecord
import com.example.data.PayableRecord
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong
import kotlin.random.Random

object Formatters {
    private val indianFormat: NumberFormat by lazy {
        NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
    }

    fun money(amount: Double): String {
        val safe = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
        return "৳ " + indianFormat.format(safe)
    }

    fun todayIso(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun currentMonthIso(): String {
        return todayIso().take(7)
    }

    fun makeId(prefix: String, dateStr: String): String {
        val cleanDate = dateStr.ifBlank { todayIso() }.replace("-", "")
        val rand = Random.nextInt(1000, 10000)
        return "$prefix-$cleanDate-$rand"
    }

    fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0

    fun formatMonthLabel(monthIso: String): String {
        if (monthIso.isBlank()) return "সব মাস"
        val parts = monthIso.split("-")
        if (parts.size != 2) return monthIso
        val year = parts[0]
        val monthIdx = parts[1].toIntOrNull()?.minus(1) ?: return monthIso
        val names = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        return if (monthIdx in names.indices) "${names[monthIdx]} $year" else monthIso
    }

    fun invoiceWhatsAppText(x: InvoiceRecord): String {
        val lines = x.items.joinToString("\n") { "• ${it.name}: ${money(it.price)}" }
        val advMethod = if (x.advanceMethod.isNotBlank()) " (${x.advanceMethod})" else ""
        val buyer = x.name.ifBlank { "Direct Shop" }
        return "*RT TRADERS — ইনভয়েস*\nআইডি: ${x.id}\nতারিখ: ${x.date}\nক্রেতা: $buyer\n\n*পণ্য:*\n$lines\n\nমোট মূল্য: ${money(x.subtotal)}\nঅগ্রিম: ${money(x.advance)}$advMethod\nটোটাল: ${money(x.due)}\n\nধন্যবাদ!"
    }

    fun payableWhatsAppText(x: PayableRecord): String {
        return "*RT TRADERS — পাওনাদার হিসাব*\nআইডি: ${x.id}\nতারিখ: ${x.date}\nনাম: ${x.name}\nমোবাইল: ${x.phone.ifBlank { "—" }}\nঠিকানা: ${x.address.ifBlank { "—" }}\nবিবরণ (কী কাজে খরচ): ${x.note}\nমোট পাওনা: ${money(x.amount)}\n\nধন্যবাদ — RT Traders"
    }

    fun openWhatsApp(context: Context, phone: String, text: String) {
        var clean = phone.filter { it.isDigit() }
        if (clean.length == 11 && clean.startsWith("0")) {
            clean = "88$clean"
        }
        val encoded = URLEncoder.encode(text, "UTF-8")
        val url = "https://wa.me/$clean?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            try {
                context.startActivity(Intent.createChooser(fallback, "শেয়ার করুন"))
            } catch (_: Exception) {
                Toast.makeText(context, "WhatsApp বা শেয়ার অ্যাপ পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun escapeHtml(input: String?): String {
        if (input == null) return ""
        return buildString(input.length) {
            for (ch in input) {
                when (ch) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&#39;")
                    else -> append(ch)
                }
            }
        }
    }
}
