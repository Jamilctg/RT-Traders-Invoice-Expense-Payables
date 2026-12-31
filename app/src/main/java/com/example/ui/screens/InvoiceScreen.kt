package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.InvoiceDraftState
import com.example.ui.RtTradersViewModel
import com.example.ui.components.RtCard
import com.example.ui.components.RtDateField
import com.example.ui.components.RtDropdownField
import com.example.ui.components.RtGradientButton
import com.example.ui.components.RtSoftButton
import com.example.ui.components.RtTextField
import com.example.ui.components.RtTotalBox
import com.example.ui.components.RtWhatsAppButton
import com.example.ui.theme.LocalRtColors
import com.example.util.Formatters
import com.example.util.PrintHelper

private val invoiceTypes = listOf("Customer Order", "Direct Shop Sale")
private val advanceMethods = listOf("", "Cash", "Nagad", "bKash", "Rocket", "Bank")

private fun advanceMethodLabel(raw: String): String = when (raw) {
    "" -> "নির্বাচন করুন"
    "Cash" -> "ক্যাশ (Cash)"
    "Nagad" -> "নগদ (Nagad)"
    "bKash" -> "বিকাশ (bKash)"
    "Rocket" -> "রকেট (Rocket)"
    "Bank" -> "ব্যাংক (Bank)"
    else -> raw
}

@Composable
fun InvoiceScreen(
    draft: InvoiceDraftState,
    viewModel: RtTradersViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    val context = LocalContext.current

    Column(modifier = modifier.fillMaxWidth()) {
        RtCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("invoice_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পিছনে যান")
                }
                Text("নতুন ইনভয়েস", style = MaterialTheme.typography.titleLarge)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RtDropdownField(
                    label = "ইনভয়েসের ধরন",
                    selected = draft.type,
                    options = invoiceTypes,
                    onSelect = { type -> viewModel.updateInvoiceDraft { it.copy(type = type) } },
                    modifier = Modifier.weight(1f),
                    testTag = "invoice_type_dropdown",
                )
                RtDateField(
                    label = "তারিখ",
                    dateIso = draft.date,
                    onDateSelected = { date -> viewModel.updateInvoiceDraft { it.copy(date = date) } },
                    modifier = Modifier.weight(1f),
                    testTag = "invoice_date_field",
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RtTextField(
                    label = "কাস্টমারের নাম",
                    value = draft.custName,
                    onValueChange = { v -> viewModel.updateInvoiceDraft { it.copy(custName = v) } },
                    placeholder = "নাম লিখুন",
                    modifier = Modifier.weight(1f),
                    testTag = "invoice_customer_name",
                )
                RtTextField(
                    label = "মোবাইল নম্বর",
                    value = draft.custPhone,
                    onValueChange = { v -> viewModel.updateInvoiceDraft { it.copy(custPhone = v) } },
                    placeholder = "01XXXXXXXXX",
                    keyboardType = KeyboardType.Phone,
                    modifier = Modifier.weight(1f),
                    testTag = "invoice_customer_phone",
                )
            }

            AnimatedVisibility(visible = draft.type != "Direct Shop Sale") {
                Column {
                    Spacer(Modifier.height(10.dp))
                    RtTextField(
                        label = "ঠিকানা",
                        value = draft.custAddress,
                        onValueChange = { v -> viewModel.updateInvoiceDraft { it.copy(custAddress = v) } },
                        placeholder = "কাস্টমারের ঠিকানা",
                        singleLine = false,
                        minLines = 2,
                        testTag = "invoice_customer_address",
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("পণ্যের বিবরণ", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                draft.items.forEach { item ->
                    Surface(
                        color = ext.soft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ext.line),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RtTextField(
                                label = "পণ্যের নাম",
                                value = item.name,
                                onValueChange = { viewModel.updateInvoiceItem(item.uid, name = it) },
                                placeholder = "পণ্যের নাম",
                                modifier = Modifier.weight(1.4f),
                            )
                            RtTextField(
                                label = "মূল্য (৳)",
                                value = item.priceText,
                                onValueChange = { viewModel.updateInvoiceItem(item.uid, priceText = it) },
                                placeholder = "0",
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(0.9f),
                            )
                            Surface(
                                onClick = { viewModel.removeInvoiceItem(item.uid) },
                                color = ext.dangerBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ext.dangerBorder),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "পণ্য মুছুন",
                                    tint = ext.dangerText,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            RtSoftButton(
                text = "পণ্য যোগ করুন",
                icon = Icons.Rounded.Add,
                onClick = { viewModel.addInvoiceItem() },
                modifier = Modifier.fillMaxWidth(),
                testTag = "invoice_add_item",
            )

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RtTextField(
                    label = "অগ্রিম পেমেন্ট (৳)",
                    value = draft.advanceText,
                    onValueChange = { v -> viewModel.updateInvoiceDraft { it.copy(advanceText = v) } },
                    placeholder = "0",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                    testTag = "invoice_advance",
                )
                RtDropdownField(
                    label = "অগ্রিম পেমেন্টের মাধ্যম",
                    selected = draft.advanceMethod,
                    options = advanceMethods,
                    displayTransform = ::advanceMethodLabel,
                    onSelect = { m -> viewModel.updateInvoiceDraft { it.copy(advanceMethod = m) } },
                    modifier = Modifier.weight(1f),
                    testTag = "invoice_advance_method",
                )
            }

            Spacer(Modifier.height(12.dp))
            RtTotalBox(
                rows = listOf(
                    "মোট বিক্রিত মূল্য" to Formatters.money(draft.subtotal),
                    "(-) অগ্রিম পেমেন্ট" to "− ${Formatters.money(draft.advance)}",
                ),
                grandLabel = "টোটাল",
                grandValue = Formatters.money(draft.due),
            )

            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RtGradientButton(
                    text = "ইনভয়েস সংরক্ষণ",
                    icon = Icons.Rounded.Save,
                    onClick = { viewModel.saveInvoice() },
                    modifier = Modifier.weight(1f),
                    testTag = "save_invoice_button",
                )
                RtSoftButton(
                    text = "প্রিন্ট / PDF",
                    icon = Icons.Rounded.Print,
                    onClick = {
                        val rec = viewModel.buildCurrentInvoiceRecord()
                        val err = viewModel.validateInvoice(rec, forSave = false)
                        if (err != null) viewModel.showToast(err)
                        else PrintHelper.printInvoice(context, rec)
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "preview_invoice_button",
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RtWhatsAppButton(
                    text = "WhatsApp শেয়ার",
                    icon = Icons.Rounded.Share,
                    onClick = {
                        val rec = viewModel.buildCurrentInvoiceRecord()
                        val err = viewModel.validateInvoice(rec, forSave = false)
                        if (err != null) viewModel.showToast(err)
                        else Formatters.openWhatsApp(context, rec.phone, Formatters.invoiceWhatsAppText(rec))
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "wa_invoice_button",
                )
                RtSoftButton(
                    text = "নতুন করে লিখুন",
                    icon = Icons.Rounded.Refresh,
                    onClick = { viewModel.clearInvoiceForm() },
                    modifier = Modifier.weight(1f),
                    testTag = "clear_invoice_button",
                )
            }
        }
    }
}
