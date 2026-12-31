package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.RtTradersViewModel
import com.example.ui.components.RtCard
import com.example.ui.components.RtDateField
import com.example.ui.components.RtDropdownField
import com.example.ui.components.RtGradientButton
import com.example.ui.components.RtTextField
import com.example.ui.theme.LocalRtColors
import com.example.util.Formatters

private val courierMethods = listOf("Bank", "bKash", "Nagad", "Rocket", "Cash", "অন্যান্য")

@Composable
fun CourierScreen(
    viewModel: RtTradersViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    var date by rememberSaveable { mutableStateOf(Formatters.todayIso()) }
    var name by rememberSaveable { mutableStateOf("") }
    var invoiceNo by rememberSaveable { mutableStateOf("") }
    var method by rememberSaveable { mutableStateOf("Bank") }
    var amountText by rememberSaveable { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth()) {
        RtCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("courier_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পিছনে যান")
                }
                Icon(
                    Icons.Rounded.LocalShipping,
                    contentDescription = null,
                    tint = ext.amber,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text("কুরিয়ার থেকে পাওয়া টাকা", style = MaterialTheme.typography.titleLarge)
            }

            RtDateField(
                label = "তারিখ",
                dateIso = date,
                onDateSelected = { date = it },
                testTag = "courier_date_field",
            )
            Spacer(Modifier.height(10.dp))
            RtTextField(
                label = "কুরিয়ার নাম",
                value = name,
                onValueChange = { name = it },
                placeholder = "যেমন: কুরিয়ারের নাম",
                testTag = "courier_name_input",
            )
            Spacer(Modifier.height(10.dp))
            RtTextField(
                label = "কুরিয়ার ইনভয়েস",
                value = invoiceNo,
                onValueChange = { invoiceNo = it },
                placeholder = "ইনভয়েস নম্বর",
                testTag = "courier_invoice_input",
            )
            Spacer(Modifier.height(10.dp))
            RtDropdownField(
                label = "পেমেন্টের মাধ্যম",
                selected = method,
                options = courierMethods,
                onSelect = { method = it },
                testTag = "courier_method_dropdown",
            )
            Spacer(Modifier.height(10.dp))
            RtTextField(
                label = "টাকার পরিমাণ (৳)",
                value = amountText,
                onValueChange = { amountText = it },
                placeholder = "0",
                keyboardType = KeyboardType.Decimal,
                testTag = "courier_amount_input",
            )
            Spacer(Modifier.height(14.dp))
            RtGradientButton(
                text = "সংরক্ষণ",
                icon = Icons.Rounded.Save,
                onClick = {
                    viewModel.saveCourier(date, name, invoiceNo, method, amountText) {
                        invoiceNo = ""
                        amountText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_courier_button",
            )
        }
    }
}
