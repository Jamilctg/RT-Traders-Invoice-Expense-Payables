package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class InvoiceItem(
    val name: String,
    val price: Double,
)

data class InvoiceRecord(
    val id: String,
    val type: String, // "Customer Order" or "Direct Shop Sale"
    val date: String, // YYYY-MM-DD
    val name: String,
    val phone: String,
    val address: String,
    val items: List<InvoiceItem>,
    val subtotal: Double,
    val advance: Double,
    val advanceMethod: String,
    val due: Double,
    val createdAt: Long = System.currentTimeMillis(),
)

data class ExpenseItem(
    val note: String,
    val amount: Double,
)

data class ExpenseRecord(
    val id: String,
    val date: String,
    val items: List<ExpenseItem>,
    val amount: Double,
    val note: String,
    val method: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class PayableRecord(
    val id: String,
    val date: String,
    val name: String,
    val phone: String,
    val address: String,
    val note: String,
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis(),
)

data class CourierRecord(
    val id: String,
    val date: String,
    val name: String,
    val invoice: String,
    val method: String,
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis(),
)

data class ProductRecord(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val unit: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class BackupPayload(
    val invoices: List<InvoiceRecord>,
    val expenses: List<ExpenseRecord>,
    val payables: List<PayableRecord>,
    val categories: List<String>,
    val products: List<ProductRecord>,
    val courierPays: List<CourierRecord>,
    val hasInvoicesKey: Boolean = true,
    val hasExpensesKey: Boolean = true,
    val hasPayablesKey: Boolean = true,
    val hasCategoriesKey: Boolean = true,
    val hasProductsKey: Boolean = true,
    val hasCouriersKey: Boolean = true,
) {
    val totalRecords: Int
        get() = invoices.size + expenses.size + payables.size + products.size + courierPays.size
}

/**
 * 100% compatible JSON codec matching the exact backup format exported by
 * RT-Traders HTML app: { invoices, expenses, payables, categories, products, courierPays }.
 */
object BackupJsonCodec {
    fun encodeInvoiceItems(items: List<InvoiceItem>): String {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject()
                    .put("name", it.name)
                    .put("price", it.price)
            )
        }
        return arr.toString()
    }

    fun decodeInvoiceItems(json: String?): List<InvoiceItem> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val obj = arr.optJSONObject(idx) ?: JSONObject()
                InvoiceItem(
                    name = obj.optString("name", ""),
                    price = optDoubleLenient(obj, "price"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeExpenseItems(items: List<ExpenseItem>): String {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject()
                    .put("note", it.note)
                    .put("amount", it.amount)
            )
        }
        return arr.toString()
    }

    fun decodeExpenseItems(json: String?): List<ExpenseItem> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val obj = arr.optJSONObject(idx) ?: JSONObject()
                ExpenseItem(
                    note = obj.optString("note", ""),
                    amount = optDoubleLenient(obj, "amount"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun toBackupJson(payload: BackupPayload): String {
        val root = JSONObject()

        val invArr = JSONArray()
        payload.invoices.forEach { inv ->
            val itemsArr = JSONArray()
            inv.items.forEach { item ->
                itemsArr.put(JSONObject().put("name", item.name).put("price", item.price))
            }
            invArr.put(
                JSONObject()
                    .put("id", inv.id)
                    .put("type", inv.type)
                    .put("date", inv.date)
                    .put("name", inv.name)
                    .put("phone", inv.phone)
                    .put("address", inv.address)
                    .put("items", itemsArr)
                    .put("subtotal", inv.subtotal)
                    .put("advance", inv.advance)
                    .put("advanceMethod", inv.advanceMethod)
                    .put("due", inv.due)
            )
        }
        root.put("invoices", invArr)

        val expArr = JSONArray()
        payload.expenses.forEach { exp ->
            val itemsArr = JSONArray()
            exp.items.forEach { item ->
                itemsArr.put(JSONObject().put("note", item.note).put("amount", item.amount))
            }
            expArr.put(
                JSONObject()
                    .put("id", exp.id)
                    .put("date", exp.date)
                    .put("items", itemsArr)
                    .put("amount", exp.amount)
                    .put("note", exp.note)
                    .put("method", exp.method)
            )
        }
        root.put("expenses", expArr)

        val payArr = JSONArray()
        payload.payables.forEach { p ->
            payArr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("date", p.date)
                    .put("name", p.name)
                    .put("phone", p.phone)
                    .put("address", p.address)
                    .put("note", p.note)
                    .put("amount", p.amount)
            )
        }
        root.put("payables", payArr)

        val catArr = JSONArray()
        payload.categories.forEach { catArr.put(it) }
        root.put("categories", catArr)

        val prodArr = JSONArray()
        payload.products.forEach { prod ->
            prodArr.put(
                JSONObject()
                    .put("id", prod.id)
                    .put("name", prod.name)
                    .put("category", prod.category)
                    .put("price", prod.price)
                    .put("unit", prod.unit)
            )
        }
        root.put("products", prodArr)

        val cpArr = JSONArray()
        payload.courierPays.forEach { cp ->
            cpArr.put(
                JSONObject()
                    .put("id", cp.id)
                    .put("date", cp.date)
                    .put("name", cp.name)
                    .put("invoice", cp.invoice)
                    .put("method", cp.method)
                    .put("amount", cp.amount)
            )
        }
        root.put("courierPays", cpArr)

        return root.toString(2)
    }

    fun parseBackupJson(raw: String, fallbackDate: String): BackupPayload {
        val root = JSONObject(raw)
        val baseTime = System.currentTimeMillis()

        val hasInvoices = root.has("invoices") && root.optJSONArray("invoices") != null
        val invoicesArr = root.optJSONArray("invoices") ?: JSONArray()
        val invoices = (0 until invoicesArr.length()).mapNotNull { idx ->
            val obj = invoicesArr.optJSONObject(idx) ?: return@mapNotNull null
            val itemsArr = obj.optJSONArray("items") ?: JSONArray()
            val items = (0 until itemsArr.length()).mapNotNull { j ->
                val itemObj = itemsArr.optJSONObject(j) ?: return@mapNotNull null
                InvoiceItem(
                    name = itemObj.optString("name", ""),
                    price = optDoubleLenient(itemObj, "price"),
                )
            }
            val subtotal = if (obj.has("subtotal")) optDoubleLenient(obj, "subtotal") else items.sumOf { it.price }
            val advance = optDoubleLenient(obj, "advance")
            val due = if (obj.has("due")) optDoubleLenient(obj, "due") else subtotal - advance
            InvoiceRecord(
                id = obj.optString("id").ifBlank { "RT-${fallbackDate.replace("-", "")}-${1000 + idx}" },
                type = obj.optString("type", "Customer Order").ifBlank { "Customer Order" },
                date = obj.optString("date", fallbackDate).ifBlank { fallbackDate },
                name = obj.optString("name", ""),
                phone = obj.optString("phone", ""),
                address = obj.optString("address", ""),
                items = items,
                subtotal = subtotal,
                advance = advance,
                advanceMethod = obj.optString("advanceMethod", ""),
                due = due,
                createdAt = baseTime - idx,
            )
        }

        val hasExpenses = root.has("expenses") && root.optJSONArray("expenses") != null
        val expensesArr = root.optJSONArray("expenses") ?: JSONArray()
        val expenses = (0 until expensesArr.length()).mapNotNull { idx ->
            val obj = expensesArr.optJSONObject(idx) ?: return@mapNotNull null
            val itemsArr = obj.optJSONArray("items")
            val items = if (itemsArr != null) {
                (0 until itemsArr.length()).mapNotNull { j ->
                    val itemObj = itemsArr.optJSONObject(j) ?: return@mapNotNull null
                    ExpenseItem(
                        note = itemObj.optString("note", ""),
                        amount = optDoubleLenient(itemObj, "amount"),
                    )
                }
            } else {
                listOf(
                    ExpenseItem(
                        note = obj.optString("note", ""),
                        amount = optDoubleLenient(obj, "amount"),
                    )
                )
            }
            val amount = if (obj.has("amount")) optDoubleLenient(obj, "amount") else items.sumOf { it.amount }
            ExpenseRecord(
                id = obj.optString("id").ifBlank { "EXP-${fallbackDate.replace("-", "")}-${1000 + idx}" },
                date = obj.optString("date", fallbackDate).ifBlank { fallbackDate },
                items = items,
                amount = amount,
                note = obj.optString("note", items.joinToString(", ") { it.note }),
                method = obj.optString("method", "Cash").ifBlank { "Cash" },
                createdAt = baseTime - idx,
            )
        }

        val hasPayables = root.has("payables") && root.optJSONArray("payables") != null
        val payablesArr = root.optJSONArray("payables") ?: JSONArray()
        val payables = (0 until payablesArr.length()).mapNotNull { idx ->
            val obj = payablesArr.optJSONObject(idx) ?: return@mapNotNull null
            PayableRecord(
                id = obj.optString("id").ifBlank { "PAY-${fallbackDate.replace("-", "")}-${1000 + idx}" },
                date = obj.optString("date", fallbackDate).ifBlank { fallbackDate },
                name = obj.optString("name", ""),
                phone = obj.optString("phone", ""),
                address = obj.optString("address", ""),
                note = obj.optString("note", ""),
                amount = optDoubleLenient(obj, "amount"),
                createdAt = baseTime - idx,
            )
        }

        val hasCategories = root.has("categories") && root.optJSONArray("categories") != null
        val catArr = root.optJSONArray("categories") ?: JSONArray()
        val categories = (0 until catArr.length())
            .mapNotNull { idx -> catArr.optString(idx, "").trim().takeIf { it.isNotEmpty() } }
            .distinct()

        val hasProducts = root.has("products") && root.optJSONArray("products") != null
        val prodArr = root.optJSONArray("products") ?: JSONArray()
        val products = (0 until prodArr.length()).mapNotNull { idx ->
            val obj = prodArr.optJSONObject(idx) ?: return@mapNotNull null
            val name = obj.optString("name", "").trim()
            if (name.isEmpty()) return@mapNotNull null
            ProductRecord(
                id = obj.optString("id").ifBlank { "PRD-${fallbackDate.replace("-", "")}-${1000 + idx}" },
                name = name,
                category = obj.optString("category", "সাধারণ").ifBlank { "সাধারণ" },
                price = optDoubleLenient(obj, "price"),
                unit = obj.optString("unit", ""),
                createdAt = baseTime - idx,
            )
        }

        val hasCouriers = root.has("courierPays") && root.optJSONArray("courierPays") != null
        val cpArr = root.optJSONArray("courierPays") ?: JSONArray()
        val couriers = (0 until cpArr.length()).mapNotNull { idx ->
            val obj = cpArr.optJSONObject(idx) ?: return@mapNotNull null
            CourierRecord(
                id = obj.optString("id").ifBlank { "CR-${fallbackDate.replace("-", "")}-${1000 + idx}" },
                date = obj.optString("date", fallbackDate).ifBlank { fallbackDate },
                name = obj.optString("name", ""),
                invoice = obj.optString("invoice", ""),
                method = obj.optString("method", "Bank").ifBlank { "Bank" },
                amount = optDoubleLenient(obj, "amount"),
                createdAt = baseTime - idx,
            )
        }

        return BackupPayload(
            invoices = invoices,
            expenses = expenses,
            payables = payables,
            categories = categories,
            products = products,
            courierPays = couriers,
            hasInvoicesKey = hasInvoices,
            hasExpensesKey = hasExpenses,
            hasPayablesKey = hasPayables,
            hasCategoriesKey = hasCategories && categories.isNotEmpty(),
            hasProductsKey = hasProducts,
            hasCouriersKey = hasCouriers,
        )
    }

    private fun optDoubleLenient(obj: JSONObject, key: String): Double {
        if (!obj.has(key) || obj.isNull(key)) return 0.0
        val raw = obj.opt(key)
        return when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.trim().toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
    }
}
