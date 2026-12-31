package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.RtTradersViewModel
import com.example.ui.components.RtCard
import com.example.ui.components.RtDateField
import com.example.ui.components.RtGradientButton
import com.example.ui.components.RtLogoBadge
import com.example.ui.components.RtSoftButton
import com.example.ui.components.RtTextField
import com.example.ui.components.RtWhatsAppButton
import com.example.util.Formatters
import com.example.util.PrintHelper

@Composable
fun PayableScreen(
    viewModel: RtTradersViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var date by rememberSaveable { mutableStateOf(Formatters.todayIso()) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth()) {
        RtCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RtLogoBadge(height = 24.dp, horizontalPadding = 6.dp, verticalPadding = 3.dp)
                Text("পাওনাদার এন্ট্রি", style = MaterialTheme.typography.titleLarge)
            }
            Text(
                "থেকে কেউ টাকা পেলে নিচে সংরক্ষণ করুন",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RtDateField(
                    label = "তারিখ",
                    dateIso = date,
                    onDateSelected = { date = it },
                    modifier = Modifier.weight(1f),
                    testTag = "payable_date_field",
                )
                RtTextField(
                    label = "টাকার পরিমাণ (৳)",
                    value = amountText,
                    onValueChange = { amountText = it },
                    placeholder = "0",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                    testTag = "payable_amount_input",
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RtTextField(
                    label = "পাওনাদারের নাম",
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "নাম লিখুন",
                    modifier = Modifier.weight(1f),
                    testTag = "payable_name_input",
                )
                RtTextField(
                    label = "মোবাইল নম্বর",
                    value = phone,
                    onValueChange = { phone = it },
                    placeholder = "01XXXXXXXXX",
                    keyboardType = KeyboardType.Phone,
                    modifier = Modifier.weight(1f),
                    testTag = "payable_phone_input",
                )
            }

            Spacer(Modifier.height(10.dp))
            RtTextField(
                label = "ঠিকানা",
                value = address,
                onValueChange = { address = it },
                placeholder = "পাওনাদারের ঠিকানা",
                singleLine = false,
                minLines = 2,
                testTag = "payable_address_input",
            )

            Spacer(Modifier.height(10.dp))
            RtTextField(
                label = "বিবরণ (কী কাজে খরচ হয়েছে উল্লেখ করুন)",
                value = note,
                onValueChange = { note = it },
                placeholder = "কী কাজে খরচ হয়েছে তা স্পষ্ট করে লিখুন",
                singleLine = false,
                minLines = 2,
                testTag = "payable_note_input",
            )

            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RtGradientButton(
                    text = "পাওনাদার সংরক্ষণ",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        val rec = viewModel.buildPayableRecord(date, name, phone, address, note, amountText)
                        viewModel.savePayable(rec) {
                            name = ""
                            phone = ""
                            address = ""
                            note = ""
                            amountText = ""
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "save_payable_button",
                )
                RtSoftButton(
                    text = "প্রিন্ট / PDF",
                    icon = Icons.Rounded.Print,
                    onClick = {
                        val rec = viewModel.buildPayableRecord(date, name, phone, address, note, amountText)
                        if (rec.name.isBlank() || rec.amount <= 0.0) {
                            viewModel.showToast("নাম ও টাকার পরিমাণ লিখুন")
                        } else {
                            PrintHelper.printPayable(context, rec)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "preview_payable_button",
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RtWhatsAppButton(
                    text = "WhatsApp শেয়ার",
                    icon = Icons.Rounded.Share,
                    onClick = {
                        val rec = viewModel.buildPayableRecord(date, name, phone, address, note, amountText)
                        if (rec.name.isBlank() || rec.amount <= 0.0) {
                            viewModel.showToast("নাম ও টাকার পরিমাণ লিখুন")
                        } else {
                            Formatters.openWhatsApp(context, rec.phone, Formatters.payableWhatsAppText(rec))
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "wa_payable_button",
                )
                RtSoftButton(
                    text = "নতুন করে লিখুন",
                    icon = Icons.Rounded.Refresh,
                    onClick = {
                        name = ""
                        phone = ""
                        address = ""
                        note = ""
                        amountText = ""
                        viewModel.showToast("নতুন এন্ট্রির জন্য প্রস্তুত")
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "clear_payable_button",
                )
            }
        }
    }
}
