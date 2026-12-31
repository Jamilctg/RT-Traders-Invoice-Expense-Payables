package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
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
import com.example.data.ExpenseRecord
import com.example.ui.DraftExpenseLine
import com.example.ui.RtTradersViewModel
import com.example.ui.components.RtCard
import com.example.ui.components.RtDateField
import com.example.ui.components.RtDropdownField
import com.example.ui.components.RtGradientButton
import com.example.ui.components.RtSoftButton
import com.example.ui.components.RtTextField
import com.example.ui.components.RtTotalBox
import com.example.ui.theme.LocalRtColors
import com.example.util.Formatters
import com.example.util.PrintHelper

private val expenseMethods = listOf("Cash", "Bank", "bKash", "Nagad", "Rocket", "অন্যান্য")

@Composable
fun ExpenseScreen(
    date: String,
    method: String,
    rows: List<DraftExpenseLine>,
    expenses: List<ExpenseRecord>,
    viewModel: RtTradersViewModel,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    val context = LocalContext.current
    val totalAmount = Formatters.round2(rows.sumOf { it.amountText.toDoubleOrNull() ?: 0.0 })

    Column(modifier = modifier.fillMaxWidth()) {
        RtCard {
            Text("নতুন খরচ সংরক্ষণ", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))

            RtDateField(
                label = "তারিখ",
                dateIso = date,
                onDateSelected = viewModel::setExpenseDate,
                testTag = "expense_date_field",
            )

            Spacer(Modifier.height(14.dp))
            Text("খরচের বিবরণ", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { row ->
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
                                label = "বিবরণ",
                                value = row.note,
                                onValueChange = { viewModel.updateExpenseRow(row.uid, note = it) },
                                placeholder = "যেমন: যাতায়াত",
                                modifier = Modifier.weight(1.5f),
                            )
                            RtTextField(
                                label = "টাকা (৳)",
                                value = row.amountText,
                                onValueChange = { viewModel.updateExpenseRow(row.uid, amountText = it) },
                                placeholder = "0",
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(0.9f),
                            )
                            Surface(
                                onClick = { viewModel.removeExpenseRow(row.uid) },
                                color = ext.dangerBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ext.dangerBorder),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "খরচ লাইন মুছুন",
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
                text = "যোগ করুন",
                icon = Icons.Rounded.Add,
                onClick = viewModel::addExpenseRow,
                modifier = Modifier.fillMaxWidth(),
                testTag = "expense_add_row",
            )

            Spacer(Modifier.height(12.dp))
            RtDropdownField(
                label = "পেমেন্টের মাধ্যম",
                selected = method,
                options = expenseMethods,
                onSelect = viewModel::setExpenseMethod,
                testTag = "expense_method_dropdown",
            )

            Spacer(Modifier.height(12.dp))
            RtTotalBox(
                grandLabel = "মোট খরচ",
                grandValue = Formatters.money(totalAmount),
            )

            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RtGradientButton(
                    text = "খরচ সংরক্ষণ",
                    icon = Icons.Rounded.Save,
                    onClick = viewModel::saveExpense,
                    modifier = Modifier.weight(1f),
                    testTag = "save_expense_button",
                )
                RtSoftButton(
                    text = "দৈনিক খরচের PDF",
                    icon = Icons.Rounded.Print,
                    onClick = {
                        val targetDate = date.ifBlank { Formatters.todayIso() }
                        val list = expenses.filter { it.date == targetDate }
                        if (list.isEmpty()) {
                            viewModel.showToast("এই তারিখে কোনো খরচ পাওয়া যায়নি")
                        } else {
                            PrintHelper.printExpenses(context, list, "দৈনিক খরচের হিসাব ($targetDate)")
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "print_expenses_button",
                )
            }
        }
    }
}
