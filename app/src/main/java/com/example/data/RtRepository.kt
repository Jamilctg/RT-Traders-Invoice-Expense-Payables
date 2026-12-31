package com.example.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RtRepository(
    context: Context,
    private val dao: RtDao = RtDatabase.getInstance(context).rtDao(),
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val invoices: Flow<List<InvoiceRecord>> = dao.observeInvoices().map { list -> list.map { it.toDomain() } }
    val expenses: Flow<List<ExpenseRecord>> = dao.observeExpenses().map { list -> list.map { it.toDomain() } }
    val payables: Flow<List<PayableRecord>> = dao.observePayables().map { list -> list.map { it.toDomain() } }
    val couriers: Flow<List<CourierRecord>> = dao.observeCouriers().map { list -> list.map { it.toDomain() } }
    val categories: Flow<List<String>> = dao.observeCategories().map { list ->
        list.map { it.name }.ifEmpty { listOf(DEFAULT_CATEGORY) }
    }
    val products: Flow<List<ProductRecord>> = dao.observeProducts().map { list -> list.map { it.toDomain() } }

    fun isDarkTheme(): Boolean = prefs.getString(KEY_THEME, "light") == "dark"

    fun setDarkTheme(isDark: Boolean) {
        prefs.edit { putString(KEY_THEME, if (isDark) "dark" else "light") }
    }

    suspend fun ensureDefaultCategory() {
        if (dao.countCategories() == 0) {
            dao.insertCategory(CategoryEntity(DEFAULT_CATEGORY, 0))
        }
    }

    suspend fun invoiceExists(id: String): Boolean = dao.invoiceExists(id)

    suspend fun saveInvoice(record: InvoiceRecord) = dao.insertInvoice(record.toEntity())

    suspend fun deleteInvoice(id: String) = dao.deleteInvoice(id)

    suspend fun saveExpense(record: ExpenseRecord) = dao.upsertExpense(record.toEntity())

    suspend fun deleteExpense(id: String) = dao.deleteExpense(id)

    suspend fun savePayable(record: PayableRecord) = dao.upsertPayable(record.toEntity())

    suspend fun deletePayable(id: String) = dao.deletePayable(id)

    suspend fun courierInvoiceExists(name: String, invoice: String): Boolean =
        invoice.isNotBlank() && dao.courierInvoiceExists(name, invoice)

    suspend fun saveCourier(record: CourierRecord) = dao.upsertCourier(record.toEntity())

    suspend fun deleteCourier(id: String) = dao.deleteCourier(id)

    suspend fun addCategory(name: String) {
        val nextOrder = dao.maxCategoryOrder() + 1
        dao.insertCategory(CategoryEntity(name.trim(), nextOrder))
    }

    suspend fun deleteCategory(name: String) {
        dao.deleteCategory(name)
        ensureDefaultCategory()
    }

    suspend fun saveProduct(record: ProductRecord) = dao.upsertProduct(record.toEntity())

    suspend fun deleteProduct(id: String) = dao.deleteProduct(id)

    suspend fun restoreBackup(payload: BackupPayload, merge: Boolean) {
        if (merge) {
            dao.mergeBackup(payload)
        } else {
            dao.replaceBackup(payload)
        }
        ensureDefaultCategory()
    }

    companion object {
        const val DEFAULT_CATEGORY = "সাধারণ"
        private const val PREFS_NAME = "rt_traders_prefs"
        private const val KEY_THEME = "rt_theme"
    }
}
