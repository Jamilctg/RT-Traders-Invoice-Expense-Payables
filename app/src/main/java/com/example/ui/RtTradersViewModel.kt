package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BackupJsonCodec
import com.example.data.BackupPayload
import com.example.data.CourierRecord
import com.example.data.ExpenseItem
import com.example.data.ExpenseRecord
import com.example.data.InvoiceItem
import com.example.data.InvoiceRecord
import com.example.data.PayableRecord
import com.example.data.ProductRecord
import com.example.data.RtRepository
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class AppScreen {
    DASHBOARD,
    PRODUCTS,
    INVOICE,
    EXPENSE,
    COURIER,
    PAYABLE,
    ARCHIVE,
}

enum class ArchiveMode {
    INVOICE,
    EXPENSE,
    PAYABLE,
    COURIER,
}

data class DraftLineItem(
    val uid: String = UUID.randomUUID().toString(),
    val name: String = "",
    val priceText: String = "",
)

data class DraftExpenseLine(
    val uid: String = UUID.randomUUID().toString(),
    val note: String = "",
    val amountText: String = "",
)

data class InvoiceDraftState(
    val type: String = "Customer Order",
    val date: String = Formatters.todayIso(),
    val custName: String = "",
    val custPhone: String = "",
    val custAddress: String = "",
    val items: List<DraftLineItem> = listOf(DraftLineItem()),
    val advanceText: String = "0",
    val advanceMethod: String = "",
) {
    val parsedItems: List<InvoiceItem>
        get() = items
            .map { InvoiceItem(it.name.trim(), it.priceText.toDoubleOrNull() ?: 0.0) }
            .filter { it.name.isNotEmpty() || it.price > 0.0 }

    val subtotal: Double
        get() = Formatters.round2(parsedItems.sumOf { it.price })

    val advance: Double
        get() = Formatters.round2(advanceText.toDoubleOrNull() ?: 0.0)

    val due: Double
        get() = Formatters.round2(subtotal - advance)

    fun fingerprint(): String {
        val itemsKey = items.joinToString("|") { "${it.name}:${it.priceText}" }
        return "$type#$date#$custName#$custPhone#$custAddress#$itemsKey#$advanceText#$advanceMethod"
    }
}

data class ConfirmDialogState(
    val message: String,
    val onConfirm: () -> Unit,
)

class RtTradersViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RtRepository(application)

    val invoices: StateFlow<List<InvoiceRecord>> = repository.invoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenses: StateFlow<List<ExpenseRecord>> = repository.expenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val payables: StateFlow<List<PayableRecord>> = repository.payables
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val couriers: StateFlow<List<CourierRecord>> = repository.couriers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val categories: StateFlow<List<String>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(RtRepository.DEFAULT_CATEGORY))
    val products: StateFlow<List<ProductRecord>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isDarkTheme = MutableStateFlow(repository.isDarkTheme())
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _recentTabIsInvoice = MutableStateFlow(true)
    val recentTabIsInvoice: StateFlow<Boolean> = _recentTabIsInvoice.asStateFlow()

    private val _invoiceDraft = MutableStateFlow(InvoiceDraftState())
    val invoiceDraft: StateFlow<InvoiceDraftState> = _invoiceDraft.asStateFlow()

    private val _expenseDate = MutableStateFlow(Formatters.todayIso())
    val expenseDate: StateFlow<String> = _expenseDate.asStateFlow()

    private val _expenseMethod = MutableStateFlow("Cash")
    val expenseMethod: StateFlow<String> = _expenseMethod.asStateFlow()

    private val _expenseRows = MutableStateFlow(listOf(DraftExpenseLine()))
    val expenseRows: StateFlow<List<DraftExpenseLine>> = _expenseRows.asStateFlow()

    private val _confirmDialog = MutableStateFlow<ConfirmDialogState?>(null)
    val confirmDialog: StateFlow<ConfirmDialogState?> = _confirmDialog.asStateFlow()

    private val _pendingRestore = MutableStateFlow<BackupPayload?>(null)
    val pendingRestore: StateFlow<BackupPayload?> = _pendingRestore.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private var lastInvoiceFingerprint = ""
    private var lastInvoiceId = ""

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategory()
        }
    }

    fun showToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun toggleTheme() {
        val next = !_isDarkTheme.value
        _isDarkTheme.value = next
        repository.setDarkTheme(next)
    }

    fun navigateTo(screen: AppScreen, invoiceType: String? = null) {
        if (screen == AppScreen.INVOICE && invoiceType != null) {
            _invoiceDraft.update { it.copy(type = invoiceType) }
        }
        _currentScreen.value = screen
    }

    fun setRecentTab(isInvoice: Boolean) {
        _recentTabIsInvoice.value = isInvoice
    }

    fun dismissConfirm() {
        _confirmDialog.value = null
    }

    fun requestConfirm(message: String, onConfirm: () -> Unit) {
        _confirmDialog.value = ConfirmDialogState(message = message, onConfirm = onConfirm)
    }

    // ============ INVOICE ============
    fun updateInvoiceDraft(transform: (InvoiceDraftState) -> InvoiceDraftState) {
        _invoiceDraft.update(transform)
    }

    fun addInvoiceItem(name: String = "", price: String = "") {
        _invoiceDraft.update { state ->
            state.copy(items = state.items + DraftLineItem(name = name, priceText = price))
        }
    }

    fun updateInvoiceItem(uid: String, name: String? = null, priceText: String? = null) {
        _invoiceDraft.update { state ->
            state.copy(
                items = state.items.map { item ->
                    if (item.uid == uid) {
                        item.copy(
                            name = name ?: item.name,
                            priceText = priceText ?: item.priceText,
                        )
                    } else item
                }
            )
        }
    }

    fun removeInvoiceItem(uid: String) {
        _invoiceDraft.update { state ->
            val remaining = state.items.filterNot { it.uid == uid }
            state.copy(items = remaining.ifEmpty { listOf(DraftLineItem()) })
        }
    }

    fun useProductInInvoice(product: ProductRecord) {
        val formattedPrice = if (product.price % 1.0 == 0.0) {
            product.price.toLong().toString()
        } else {
            product.price.toString()
        }
        _invoiceDraft.update { state ->
            val shouldReplaceSingleEmpty = state.items.size == 1 &&
                state.items.first().name.isBlank() &&
                state.items.first().priceText.isBlank()
            val newItems = if (shouldReplaceSingleEmpty) {
                listOf(DraftLineItem(name = product.name, priceText = formattedPrice))
            } else {
                state.items + DraftLineItem(name = product.name, priceText = formattedPrice)
            }
            state.copy(items = newItems)
        }
        _currentScreen.value = AppScreen.INVOICE
        showToast("\"${product.name}\" ইনভয়েসে যোগ হয়েছে")
    }

    fun buildCurrentInvoiceRecord(): InvoiceRecord {
        val d = _invoiceDraft.value
        val fp = d.fingerprint()
        if (fp != lastInvoiceFingerprint || lastInvoiceId.isBlank()) {
            lastInvoiceFingerprint = fp
            lastInvoiceId = Formatters.makeId("RT", d.date)
        }
        return InvoiceRecord(
            id = lastInvoiceId,
            type = d.type,
            date = d.date.ifBlank { Formatters.todayIso() },
            name = d.custName.trim(),
            phone = d.custPhone.trim(),
            address = if (d.type == "Direct Shop Sale") "" else d.custAddress.trim(),
            items = d.parsedItems,
            subtotal = d.subtotal,
            advance = d.advance,
            advanceMethod = d.advanceMethod,
            due = d.due,
        )
    }

    fun validateInvoice(record: InvoiceRecord, forSave: Boolean): String? {
        if (record.items.isEmpty()) return "কমপক্ষে একটি পণ্য যোগ করুন"
        if (record.advance > record.subtotal) return "অগ্রিম পেমেন্ট মোট মূল্যের বেশি হতে পারবে না"
        if (forSave && record.type == "Customer Order" && record.name.isBlank()) {
            return "কাস্টমারের নাম লিখুন"
        }
        if (forSave && record.advance > 0.0 && record.advanceMethod.isBlank()) {
            return "অগ্রিম পেমেন্টের মাধ্যম নির্বাচন করুন"
        }
        return null
    }

    fun saveInvoice() {
        val record = buildCurrentInvoiceRecord()
        val error = validateInvoice(record, forSave = true)
        if (error != null) {
            showToast(error)
            return
        }
        viewModelScope.launch {
            if (repository.invoiceExists(record.id)) {
                showToast("আগেই সংরক্ষিত। নতুন বিক্রি হলে \"নতুন করে লিখুন\" চাপুন")
                return@launch
            }
            repository.saveInvoice(record)
            showToast("ইনভয়েস সংরক্ষণ হয়েছে: ${record.id}")
        }
    }

    fun clearInvoiceForm() {
        lastInvoiceFingerprint = ""
        lastInvoiceId = ""
        _invoiceDraft.update {
            InvoiceDraftState(
                type = it.type,
                date = Formatters.todayIso(),
            )
        }
        showToast("নতুন ইনভয়েসের জন্য প্রস্তুত")
    }

    fun deleteInvoice(id: String) {
        requestConfirm("এই ইনভয়েসটি স্থায়ীভাবে মুছে ফেলতে চান?") {
            viewModelScope.launch {
                repository.deleteInvoice(id)
                showToast("রেকর্ড মুছে ফেলা হয়েছে")
            }
        }
    }

    // ============ EXPENSE ============
    fun setExpenseDate(date: String) {
        _expenseDate.value = date
    }

    fun setExpenseMethod(method: String) {
        _expenseMethod.value = method
    }

    fun addExpenseRow() {
        _expenseRows.update { it + DraftExpenseLine() }
    }

    fun updateExpenseRow(uid: String, note: String? = null, amountText: String? = null) {
        _expenseRows.update { rows ->
            rows.map { row ->
                if (row.uid == uid) {
                    row.copy(
                        note = note ?: row.note,
                        amountText = amountText ?: row.amountText,
                    )
                } else row
            }
        }
    }

    fun removeExpenseRow(uid: String) {
        _expenseRows.update { rows ->
            val left = rows.filterNot { it.uid == uid }
            left.ifEmpty { listOf(DraftExpenseLine()) }
        }
    }

    fun saveExpense() {
        val validRows = _expenseRows.value
            .map { ExpenseItem(it.note.trim(), it.amountText.toDoubleOrNull() ?: 0.0) }
            .filter { it.note.isNotEmpty() || it.amount > 0.0 }
        if (validRows.isEmpty() || validRows.any { it.note.isBlank() || it.amount <= 0.0 }) {
            showToast("প্রতিটি লাইনে বিবরণ ও টাকা লিখুন")
            return
        }
        val date = _expenseDate.value.ifBlank { Formatters.todayIso() }
        val totalAmount = Formatters.round2(validRows.sumOf { it.amount })
        val summaryNote = validRows.joinToString(", ") { "${it.note} (${Formatters.money(it.amount)})" }
        val record = ExpenseRecord(
            id = Formatters.makeId("EXP", date),
            date = date,
            items = validRows,
            amount = totalAmount,
            note = summaryNote,
            method = _expenseMethod.value,
        )
        viewModelScope.launch {
            repository.saveExpense(record)
            _expenseRows.value = listOf(DraftExpenseLine())
            showToast("খরচ সংরক্ষণ হয়েছে")
        }
    }

    fun deleteExpense(id: String) {
        requestConfirm("এই খরচের রেকর্ডটি স্থায়ীভাবে মুছে ফেলতে চান?") {
            viewModelScope.launch {
                repository.deleteExpense(id)
                showToast("রেকর্ড মুছে ফেলা হয়েছে")
            }
        }
    }

    // ============ COURIER ============
    fun saveCourier(
        date: String,
        name: String,
        invoiceNo: String,
        method: String,
        amountText: String,
        onSaved: () -> Unit,
    ) {
        val cleanName = name.trim()
        val cleanInv = invoiceNo.trim()
        val amount = Formatters.round2(amountText.toDoubleOrNull() ?: 0.0)
        if (cleanName.isBlank() || amount <= 0.0) {
            showToast("কুরিয়ার নাম ও টাকার পরিমাণ লিখুন")
            return
        }
        val cleanDate = date.ifBlank { Formatters.todayIso() }
        viewModelScope.launch {
            if (repository.courierInvoiceExists(cleanName, cleanInv)) {
                showToast("এই কুরিয়ার ইনভয়েস আগেই তোলা হয়েছে")
                return@launch
            }
            val record = CourierRecord(
                id = Formatters.makeId("CR", cleanDate),
                date = cleanDate,
                name = cleanName,
                invoice = cleanInv,
                method = method,
                amount = amount,
            )
            repository.saveCourier(record)
            onSaved()
            showToast("কুরিয়ার পেমেন্ট সংরক্ষণ হয়েছে")
        }
    }

    fun deleteCourier(id: String) {
        requestConfirm("এই কুরিয়ার রেকর্ডটি স্থায়ীভাবে মুছে ফেলতে চান?") {
            viewModelScope.launch {
                repository.deleteCourier(id)
                showToast("রেকর্ড মুছে ফেলা হয়েছে")
            }
        }
    }

    // ============ PAYABLE ============
    fun buildPayableRecord(
        date: String,
        name: String,
        phone: String,
        address: String,
        note: String,
        amountText: String,
    ): PayableRecord {
        val cleanDate = date.ifBlank { Formatters.todayIso() }
        return PayableRecord(
            id = Formatters.makeId("PAY", cleanDate),
            date = cleanDate,
            name = name.trim(),
            phone = phone.trim(),
            address = address.trim(),
            note = note.trim(),
            amount = Formatters.round2(amountText.toDoubleOrNull() ?: 0.0),
        )
    }

    fun savePayable(record: PayableRecord, onSaved: () -> Unit) {
        if (record.name.isBlank() || record.amount <= 0.0 || record.note.isBlank()) {
            showToast("নাম, বিবরণ ও সঠিক টাকার পরিমাণ লিখুন")
            return
        }
        viewModelScope.launch {
            repository.savePayable(record)
            onSaved()
            showToast("পাওনাদার সংরক্ষণ হয়েছে: ${record.id}")
        }
    }

    fun deletePayable(id: String) {
        requestConfirm("এই পাওনাদার রেকর্ডটি স্থায়ীভাবে মুছে ফেলতে চান?") {
            viewModelScope.launch {
                repository.deletePayable(id)
                showToast("রেকর্ড মুছে ফেলা হয়েছে")
            }
        }
    }

    // ============ PRODUCTS & CATEGORIES ============
    fun addCategory(rawName: String, onAdded: () -> Unit) {
        val name = rawName.trim()
        if (name.isBlank()) {
            showToast("ক্যাটাগরির নাম লিখুন")
            return
        }
        if (categories.value.contains(name)) {
            showToast("এই ক্যাটাগরি ইতিমধ্যেই আছে")
            return
        }
        viewModelScope.launch {
            repository.addCategory(name)
            onAdded()
            showToast("ক্যাটাগরি যোগ হয়েছে")
        }
    }

    fun deleteCategory(name: String) {
        if (categories.value.size <= 1) return
        requestConfirm("\"$name\" ক্যাটাগরিটি মুছে ফেলবেন?") {
            viewModelScope.launch {
                repository.deleteCategory(name)
                showToast("ক্যাটাগরি মুছে ফেলা হয়েছে")
            }
        }
    }

    fun saveProduct(name: String, category: String, priceText: String, unit: String, onSaved: () -> Unit) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            showToast("পণ্যের নাম লিখুন")
            return
        }
        val product = ProductRecord(
            id = Formatters.makeId("PRD", Formatters.todayIso()),
            name = cleanName,
            category = category.ifBlank { RtRepository.DEFAULT_CATEGORY },
            price = Formatters.round2(priceText.toDoubleOrNull() ?: 0.0),
            unit = unit.trim(),
        )
        viewModelScope.launch {
            repository.saveProduct(product)
            onSaved()
            showToast("প্রোডাক্ট সংরক্ষণ হয়েছে")
        }
    }

    fun deleteProduct(id: String) {
        requestConfirm("এই প্রোডাক্টটি মুছে ফেলতে চান?") {
            viewModelScope.launch {
                repository.deleteProduct(id)
                showToast("প্রোডাক্ট মুছে ফেলা হয়েছে")
            }
        }
    }

    // ============ BACKUP & RESTORE ============
    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val payload = BackupPayload(
                    invoices = invoices.value,
                    expenses = expenses.value,
                    payables = payables.value,
                    categories = categories.value,
                    products = products.value,
                    courierPays = couriers.value,
                )
                val json = withContext(Dispatchers.Default) { BackupJsonCodec.toBackupJson(payload) }
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("ফাইল লেখা যায়নি")
                }
                showToast("ব্যাকআপ সফলভাবে সংরক্ষিত হয়েছে")
            } catch (e: Exception) {
                showToast("ব্যাকআপ তৈরি করতে সমস্যা হয়েছে")
            }
        }
    }

    fun loadBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val raw = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("ফাইল পড়া যায়নি")
                }
                val payload = withContext(Dispatchers.Default) {
                    BackupJsonCodec.parseBackupJson(raw, Formatters.todayIso())
                }
                _pendingRestore.value = payload
            } catch (e: Exception) {
                showToast("ভুল ব্যাকআপ ফাইল")
            }
        }
    }

    fun cancelRestore() {
        _pendingRestore.value = null
    }

    fun confirmRestore(merge: Boolean) {
        val payload = _pendingRestore.value ?: return
        _pendingRestore.value = null
        viewModelScope.launch {
            try {
                repository.restoreBackup(payload, merge = merge)
                val msg = if (merge) {
                    "আগের ডাটা অক্ষুণ্ণ রেখে ব্যাকআপ যোগ হয়েছে"
                } else {
                    "ব্যাকআপ সফলভাবে রিস্টোর হয়েছে"
                }
                showToast(msg)
            } catch (e: Exception) {
                showToast("রিস্টোর করতে সমস্যা হয়েছে")
            }
        }
    }
}
