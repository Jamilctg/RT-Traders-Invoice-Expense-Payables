package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RtDao {
    // Invoices
    @Query("SELECT * FROM invoices ORDER BY date DESC, createdAt DESC")
    fun observeInvoices(): Flow<List<InvoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInvoice(entity: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInvoices(entities: List<InvoiceEntity>)

    @Query("SELECT EXISTS(SELECT 1 FROM invoices WHERE id = :id)")
    suspend fun invoiceExists(id: String): Boolean

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteInvoice(id: String)

    @Query("DELETE FROM invoices")
    suspend fun clearInvoices()

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(entity: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpenses(entities: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: String)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    // Payables
    @Query("SELECT * FROM payables ORDER BY date DESC, createdAt DESC")
    fun observePayables(): Flow<List<PayableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayable(entity: PayableEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayables(entities: List<PayableEntity>)

    @Query("DELETE FROM payables WHERE id = :id")
    suspend fun deletePayable(id: String)

    @Query("DELETE FROM payables")
    suspend fun clearPayables()

    // Couriers
    @Query("SELECT * FROM couriers ORDER BY date DESC, createdAt DESC")
    fun observeCouriers(): Flow<List<CourierEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourier(entity: CourierEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCouriers(entities: List<CourierEntity>)

    @Query("SELECT EXISTS(SELECT 1 FROM couriers WHERE name = :name AND invoice = :invoice AND invoice != '')")
    suspend fun courierInvoiceExists(name: String, invoice: String): Boolean

    @Query("DELETE FROM couriers WHERE id = :id")
    suspend fun deleteCourier(id: String)

    @Query("DELETE FROM couriers")
    suspend fun clearCouriers()

    // Categories
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM categories")
    suspend fun maxCategoryOrder(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(entity: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(entities: List<CategoryEntity>)

    @Query("DELETE FROM categories WHERE name = :name")
    suspend fun deleteCategory(name: String)

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    // Products
    @Query("SELECT * FROM products ORDER BY createdAt DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(entity: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(entities: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: String)

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Transaction
    suspend fun mergeBackup(payload: BackupPayload) {
        if (payload.hasInvoicesKey && payload.invoices.isNotEmpty()) {
            upsertInvoices(payload.invoices.map { it.toEntity() })
        }
        if (payload.hasExpensesKey && payload.expenses.isNotEmpty()) {
            upsertExpenses(payload.expenses.map { it.toEntity() })
        }
        if (payload.hasPayablesKey && payload.payables.isNotEmpty()) {
            upsertPayables(payload.payables.map { it.toEntity() })
        }
        if (payload.hasCategoriesKey && payload.categories.isNotEmpty()) {
            var order = maxCategoryOrder() + 1
            insertCategories(payload.categories.map { CategoryEntity(it, order++) })
        }
        if (payload.hasProductsKey && payload.products.isNotEmpty()) {
            upsertProducts(payload.products.map { it.toEntity() })
        }
        if (payload.hasCouriersKey && payload.courierPays.isNotEmpty()) {
            upsertCouriers(payload.courierPays.map { it.toEntity() })
        }
    }

    @Transaction
    suspend fun replaceBackup(payload: BackupPayload) {
        if (payload.hasInvoicesKey) {
            clearInvoices()
            upsertInvoices(payload.invoices.map { it.toEntity() })
        }
        if (payload.hasExpensesKey) {
            clearExpenses()
            upsertExpenses(payload.expenses.map { it.toEntity() })
        }
        if (payload.hasPayablesKey) {
            clearPayables()
            upsertPayables(payload.payables.map { it.toEntity() })
        }
        if (payload.hasCategoriesKey) {
            clearCategories()
            val cats = payload.categories.ifEmpty { listOf("সাধারণ") }
            insertCategories(cats.mapIndexed { idx, name -> CategoryEntity(name, idx) })
        }
        if (payload.hasProductsKey) {
            clearProducts()
            upsertProducts(payload.products.map { it.toEntity() })
        }
        if (payload.hasCouriersKey) {
            clearCouriers()
            upsertCouriers(payload.courierPays.map { it.toEntity() })
        }
    }
}
