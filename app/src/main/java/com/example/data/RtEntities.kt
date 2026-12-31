package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val id: String,
    val type: String,
    val date: String,
    val name: String,
    val phone: String,
    val address: String,
    val itemsJson: String,
    val subtotal: Double,
    val advance: Double,
    val advanceMethod: String,
    val due: Double,
    val createdAt: Long,
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val date: String,
    val itemsJson: String,
    val amount: Double,
    val note: String,
    val method: String,
    val createdAt: Long,
)

@Entity(tableName = "payables")
data class PayableEntity(
    @PrimaryKey val id: String,
    val date: String,
    val name: String,
    val phone: String,
    val address: String,
    val note: String,
    val amount: Double,
    val createdAt: Long,
)

@Entity(tableName = "couriers")
data class CourierEntity(
    @PrimaryKey val id: String,
    val date: String,
    val name: String,
    val invoice: String,
    val method: String,
    val amount: Double,
    val createdAt: Long,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val name: String,
    val sortOrder: Int,
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val unit: String,
    val createdAt: Long,
)

fun InvoiceEntity.toDomain() = InvoiceRecord(
    id = id,
    type = type,
    date = date,
    name = name,
    phone = phone,
    address = address,
    items = BackupJsonCodec.decodeInvoiceItems(itemsJson),
    subtotal = subtotal,
    advance = advance,
    advanceMethod = advanceMethod,
    due = due,
    createdAt = createdAt,
)

fun InvoiceRecord.toEntity() = InvoiceEntity(
    id = id,
    type = type,
    date = date,
    name = name,
    phone = phone,
    address = address,
    itemsJson = BackupJsonCodec.encodeInvoiceItems(items),
    subtotal = subtotal,
    advance = advance,
    advanceMethod = advanceMethod,
    due = due,
    createdAt = createdAt,
)

fun ExpenseEntity.toDomain() = ExpenseRecord(
    id = id,
    date = date,
    items = BackupJsonCodec.decodeExpenseItems(itemsJson).ifEmpty {
        listOf(ExpenseItem(note = note, amount = amount))
    },
    amount = amount,
    note = note,
    method = method,
    createdAt = createdAt,
)

fun ExpenseRecord.toEntity() = ExpenseEntity(
    id = id,
    date = date,
    itemsJson = BackupJsonCodec.encodeExpenseItems(items),
    amount = amount,
    note = note,
    method = method,
    createdAt = createdAt,
)

fun PayableEntity.toDomain() = PayableRecord(
    id = id,
    date = date,
    name = name,
    phone = phone,
    address = address,
    note = note,
    amount = amount,
    createdAt = createdAt,
)

fun PayableRecord.toEntity() = PayableEntity(
    id = id,
    date = date,
    name = name,
    phone = phone,
    address = address,
    note = note,
    amount = amount,
    createdAt = createdAt,
)

fun CourierEntity.toDomain() = CourierRecord(
    id = id,
    date = date,
    name = name,
    invoice = invoice,
    method = method,
    amount = amount,
    createdAt = createdAt,
)

fun CourierRecord.toEntity() = CourierEntity(
    id = id,
    date = date,
    name = name,
    invoice = invoice,
    method = method,
    amount = amount,
    createdAt = createdAt,
)

fun ProductEntity.toDomain() = ProductRecord(
    id = id,
    name = name,
    category = category,
    price = price,
    unit = unit,
    createdAt = createdAt,
)

fun ProductRecord.toEntity() = ProductEntity(
    id = id,
    name = name,
    category = category,
    price = price,
    unit = unit,
    createdAt = createdAt,
)
