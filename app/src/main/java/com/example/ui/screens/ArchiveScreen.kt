package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CourierRecord
import com.example.data.ExpenseRecord
import com.example.data.InvoiceRecord
import com.example.data.PayableRecord
import com.example.ui.ArchiveMode
import com.example.ui.RtTradersViewModel
import com.example.ui.components.RtCard
import com.example.ui.components.RtDangerButton
import com.example.ui.components.RtDropdownField
import com.example.ui.components.RtGradientButton
import com.example.ui.components.RtMonthField
import com.example.ui.components.RtSoftButton
import com.example.ui.components.RtTextField
import com.example.ui.components.RtWhatsAppButton
import com.example.ui.theme.LocalRtColors
import com.example.util.Formatters
import com.example.util.PrintHelper

private val reportTypes = listOf("all", "Customer Order", "Direct Shop Sale")

@Composable
fun ArchiveScreen(
    invoices: List<InvoiceRecord>,
    expenses: List<ExpenseRecord>,
    payables: List<PayableRecord>,
    couriers: List<CourierRecord>,
    viewModel: RtTradersViewModel,
    onBackupClick: () -> Unit,
    onRestoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    val context = LocalContext.current

    var mode by rememberSaveable { mutableStateOf(ArchiveMode.INVOICE) }
    var search by rememberSaveable { mutableStateOf("") }
    var month by rememberSaveable { mutableStateOf(Formatters.currentMonthIso()) }
    var reportType by rememberSaveable { mutableStateOf("all") }

    fun inMonth(date: String): Boolean = month.isBlank() || date.startsWith(month)

    val monthInvoices = invoices.filter { inMonth(it.date) }
    val monthExpenses = expenses.filter { inMonth(it.date) }
    val monthPayables = payables.filter { inMonth(it.date) }
    val monthCouriers = couriers.filter { inMonth(it.date) }

    val summarySales = monthInvoices.sumOf { it.subtotal } + monthCouriers.sumOf { it.amount }
    val summarySpent = monthExpenses.sumOf { it.amount }
    val summaryNet = summarySales - summarySpent
    val summaryOwed = monthPayables.sumOf { it.amount }

    val filteredInvoices = monthInvoices.filter { x ->
        (reportType == "all" || x.type == reportType) &&
            listOf(x.id, x.date, x.type, x.name, x.phone, x.address, x.items.joinToString { it.name })
                .joinToString(" ").contains(search, ignoreCase = true)
    }
    val filteredExpenses = monthExpenses.filter { x ->
        listOf(x.id, x.date, x.method, x.note).joinToString(" ").contains(search, ignoreCase = true)
    }
    val filteredPayables = monthPayables.filter { x ->
        listOf(x.id, x.date, x.name, x.phone, x.address, x.note)
            .joinToString(" ").contains(search, ignoreCase = true)
    }
    val filteredCouriers = monthCouriers.filter { x ->
        listOf(x.id, x.date, x.name, x.invoice, x.method)
            .joinToString(" ").contains(search, ignoreCase = true)
    }

    val periodLabel = if (month.isBlank()) "সব" else month

    Column(modifier = modifier.fillMaxWidth()) {
        RtCard {
            Text("সংরক্ষিত রেকর্ড ও রিপোর্ট", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))

            RtTextField(
                label = "অনুসন্ধান",
                value = search,
                onValueChange = { search = it },
                placeholder = "ইনভয়েস নম্বর / নাম / মোবাইল / বিবরণ খুঁজুন",
                testTag = "archive_search_input",
            )

            Spacer(Modifier.height(10.dp))
            // Segmented Tabs
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ArchiveTabChip("ইনভয়েস", mode == ArchiveMode.INVOICE, { mode = ArchiveMode.INVOICE }, Modifier.weight(1f).testTag("archive_tab_invoice"))
                ArchiveTabChip("খরচ", mode == ArchiveMode.EXPENSE, { mode = ArchiveMode.EXPENSE }, Modifier.weight(1f).testTag("archive_tab_expense"))
                ArchiveTabChip("পাওনাদার", mode == ArchiveMode.PAYABLE, { mode = ArchiveMode.PAYABLE }, Modifier.weight(1f).testTag("archive_tab_payable"))
                ArchiveTabChip("কুরিয়ার", mode == ArchiveMode.COURIER, { mode = ArchiveMode.COURIER }, Modifier.weight(1f).testTag("archive_tab_courier"))
            }

            Spacer(Modifier.height(10.dp))
            // Backup & Restore Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RtSoftButton(
                    text = "ব্যাকআপ JSON",
                    icon = Icons.Rounded.Download,
                    onClick = onBackupClick,
                    modifier = Modifier.weight(1f),
                    testTag = "backup_json_button",
                )
                RtSoftButton(
                    text = "রিস্টোর JSON",
                    icon = Icons.Rounded.Upload,
                    onClick = onRestoreClick,
                    modifier = Modifier.weight(1f),
                    testTag = "restore_json_button",
                )
            }

            Spacer(Modifier.height(12.dp))
            // Monthly Report Filter Box
            Surface(
                color = ext.soft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ext.line),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("মাসিক রিপোর্ট ফিল্টার", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RtMonthField(
                            label = "মাস নির্বাচন করুন",
                            monthIso = month,
                            onMonthSelected = { month = it },
                            modifier = Modifier.weight(1f),
                        )
                        if (mode == ArchiveMode.INVOICE) {
                            RtDropdownField(
                                label = "ইনভয়েসের ধরন",
                                selected = reportType,
                                options = reportTypes,
                                displayTransform = { if (it == "all") "সব ইনভয়েস" else it },
                                onSelect = { reportType = it },
                                modifier = Modifier.weight(1f),
                                testTag = "report_type_dropdown",
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RtGradientButton(
                            text = "রিপোর্ট PDF / প্রিন্ট",
                            icon = Icons.Rounded.Print,
                            onClick = {
                                val mLabel = month.ifBlank { "সব মাস" }
                                when (mode) {
                                    ArchiveMode.INVOICE -> {
                                        val cp = if (reportType == "all") monthCouriers else emptyList()
                                        if (filteredInvoices.isEmpty() && cp.isEmpty()) {
                                            viewModel.showToast("কোনো রেকর্ড পাওয়া যায়নি")
                                        } else {
                                            PrintHelper.printSalesReport(context, filteredInvoices, mLabel, cp)
                                        }
                                    }
                                    ArchiveMode.COURIER -> {
                                        if (filteredCouriers.isEmpty()) {
                                            viewModel.showToast("কোনো রেকর্ড পাওয়া যায়নি")
                                        } else {
                                            PrintHelper.printCourierMemo(context, filteredCouriers, "কুরিয়ার রিপোর্ট · $mLabel")
                                        }
                                    }
                                    ArchiveMode.EXPENSE -> {
                                        if (filteredExpenses.isEmpty()) {
                                            viewModel.showToast("কোনো রেকর্ড পাওয়া যায়নি")
                                        } else {
                                            PrintHelper.printExpenses(context, filteredExpenses, "মাসিক খরচের রিপোর্ট ($mLabel)")
                                        }
                                    }
                                    ArchiveMode.PAYABLE -> {
                                        if (filteredPayables.isEmpty()) {
                                            viewModel.showToast("কোনো রেকর্ড পাওয়া যায়নি")
                                        } else {
                                            PrintHelper.printPayableReport(context, filteredPayables, mLabel)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1.2f),
                            testTag = "print_report_button",
                        )
                        RtSoftButton(
                            text = "ফিল্টার মুছুন",
                            icon = Icons.Rounded.FilterAltOff,
                            onClick = {
                                month = Formatters.currentMonthIso()
                                reportType = "all"
                                search = ""
                            },
                            modifier = Modifier.weight(0.8f),
                            testTag = "clear_filter_button",
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            // 2x2 Monthly Summary Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryMiniCard("মোট বিক্রি ($periodLabel)", Formatters.money(summarySales), ext.blue, Modifier.weight(1f))
                SummaryMiniCard("মোট খরচ ($periodLabel)", Formatters.money(summarySpent), ext.red, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryMiniCard("নিট ব্যালেন্স (বিক্রি − খরচ)", Formatters.money(summaryNet), ext.green, Modifier.weight(1f))
                SummaryMiniCard("মোট পাওনাদার", Formatters.money(summaryOwed), ext.amber, Modifier.weight(1f))
            }

            Spacer(Modifier.height(14.dp))
            // Records List
            when (mode) {
                ArchiveMode.INVOICE -> {
                    if (filteredInvoices.isEmpty()) EmptyArchiveText()
                    else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredInvoices.forEach { x ->
                            ArchiveRecordCard(
                                id = x.id,
                                meta = "${x.date} · ${x.type}",
                                lines = listOfNotNull(
                                    "${x.name.ifBlank { "Direct Shop Sale" }}${if (x.phone.isNotBlank()) " · ${x.phone}" else ""}",
                                    "অগ্রিম: ${Formatters.money(x.advance)} · টোটাল: ${Formatters.money(x.due)}",
                                ),
                                amount = Formatters.money(x.subtotal),
                                onPrint = { PrintHelper.printInvoice(context, x) },
                                onWhatsApp = { Formatters.openWhatsApp(context, x.phone, Formatters.invoiceWhatsAppText(x)) },
                                onDelete = { viewModel.deleteInvoice(x.id) },
                            )
                        }
                    }
                }
                ArchiveMode.EXPENSE -> {
                    if (filteredExpenses.isEmpty()) EmptyArchiveText()
                    else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredExpenses.forEach { x ->
                            ArchiveRecordCard(
                                id = x.id,
                                meta = "${x.date} · ${x.method}",
                                lines = listOf(x.note),
                                amount = Formatters.money(x.amount),
                                onPrint = { PrintHelper.printExpenses(context, listOf(x), "খরচের রশিদ (${x.date})") },
                                onWhatsApp = null,
                                onDelete = { viewModel.deleteExpense(x.id) },
                            )
                        }
                    }
                }
                ArchiveMode.COURIER -> {
                    if (filteredCouriers.isEmpty()) EmptyArchiveText()
                    else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredCouriers.forEach { x ->
                            val invPart = if (x.invoice.isNotBlank()) " · ইনভয়েস: ${x.invoice}" else ""
                            ArchiveRecordCard(
                                id = x.id,
                                meta = "${x.date} · ${x.method}",
                                lines = listOf("${x.name}$invPart"),
                                amount = Formatters.money(x.amount),
                                onPrint = { PrintHelper.printCourierMemo(context, listOf(x), "কুরিয়ার পেমেন্ট মেমো") },
                                onWhatsApp = null,
                                onDelete = { viewModel.deleteCourier(x.id) },
                            )
                        }
                    }
                }
                ArchiveMode.PAYABLE -> {
                    if (filteredPayables.isEmpty()) EmptyArchiveText()
                    else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredPayables.forEach { x ->
                            ArchiveRecordCard(
                                id = x.id,
                                meta = "${x.date} · পাওনাদার",
                                lines = listOfNotNull(
                                    "${x.name}${if (x.phone.isNotBlank()) " · ${x.phone}" else ""}",
                                    x.address.takeIf { it.isNotBlank() },
                                    "বিবরণ: ${x.note}",
                                ),
                                amount = Formatters.money(x.amount),
                                onPrint = { PrintHelper.printPayable(context, x) },
                                onWhatsApp = { Formatters.openWhatsApp(context, x.phone, Formatters.payableWhatsAppText(x)) },
                                onDelete = { viewModel.deletePayable(x.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchiveTabChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    Surface(
        onClick = onClick,
        color = if (selected) ext.blue else ext.soft,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) Color.Transparent else ext.line),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)) {
            Text(
                text = text,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SummaryMiniCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    Surface(
        color = ext.soft,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ext.line),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = ext.muted, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ArchiveRecordCard(
    id: String,
    meta: String,
    lines: List<String>,
    amount: String,
    onPrint: () -> Unit,
    onWhatsApp: (() -> Unit)?,
    onDelete: () -> Unit,
) {
    val ext = LocalRtColors.current
    RtCard(contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(id, style = MaterialTheme.typography.titleSmall, color = ext.blue)
                Text(meta, style = MaterialTheme.typography.labelSmall, color = ext.muted)
            }
            Text(amount, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        lines.forEach { line ->
            Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RtSoftButton(
                text = "PDF / প্রিন্ট",
                icon = Icons.Rounded.Print,
                onClick = onPrint,
                modifier = Modifier.weight(1f),
            )
            if (onWhatsApp != null) {
                RtWhatsAppButton(
                    text = "WhatsApp",
                    icon = Icons.Rounded.Share,
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f),
                )
            }
            RtDangerButton(
                text = "মুছুন",
                icon = Icons.Rounded.Delete,
                onClick = onDelete,
                modifier = Modifier.weight(0.75f),
            )
        }
    }
}

@Composable
private fun EmptyArchiveText() {
    val ext = LocalRtColors.current
    Text("কোনো রেকর্ড পাওয়া যায়নি।", style = MaterialTheme.typography.bodySmall, color = ext.muted)
}
