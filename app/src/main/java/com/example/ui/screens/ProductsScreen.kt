package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ProductRecord
import com.example.ui.RtTradersViewModel
import com.example.ui.components.RtCard
import com.example.ui.components.RtDangerButton
import com.example.ui.components.RtDropdownField
import com.example.ui.components.RtGradientButton
import com.example.ui.components.RtLogoBadge
import com.example.ui.components.RtSoftButton
import com.example.ui.components.RtTextField
import com.example.ui.theme.LocalRtColors
import com.example.util.Formatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductsScreen(
    categories: List<String>,
    products: List<ProductRecord>,
    viewModel: RtTradersViewModel,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    var newCategory by rememberSaveable { mutableStateOf("") }
    var prodName by rememberSaveable { mutableStateOf("") }
    var prodCategory by rememberSaveable { mutableStateOf(categories.firstOrNull() ?: "সাধারণ") }
    var prodPrice by rememberSaveable { mutableStateOf("") }
    var prodUnit by rememberSaveable { mutableStateOf("") }
    var prodSearch by rememberSaveable { mutableStateOf("") }
    var filterCat by rememberSaveable { mutableStateOf("all") }

    LaunchedEffect(categories) {
        if (!categories.contains(prodCategory)) {
            prodCategory = categories.firstOrNull() ?: "সাধারণ"
        }
        if (filterCat != "all" && !categories.contains(filterCat)) {
            filterCat = "all"
        }
    }

    val filteredProducts = products.filter { p ->
        (filterCat == "all" || p.category == filterCat) &&
            listOf(p.name, p.category, p.unit).joinToString(" ").contains(prodSearch, ignoreCase = true)
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Categories Card
        RtCard {
            Text("প্রোডাক্ট ক্যাটাগরি", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RtTextField(
                    label = "নতুন ক্যাটাগরি",
                    value = newCategory,
                    onValueChange = { newCategory = it },
                    placeholder = "নতুন ক্যাটাগরির নাম লিখুন",
                    modifier = Modifier.weight(1f),
                    testTag = "category_input",
                )
                RtGradientButton(
                    text = "যোগ",
                    icon = Icons.Rounded.Add,
                    onClick = {
                        viewModel.addCategory(newCategory) { newCategory = "" }
                    },
                    modifier = Modifier.heightIn(min = 54.dp),
                    testTag = "add_category_button",
                )
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { cat ->
                    Surface(
                        color = ext.soft,
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, ext.line),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                start = 12.dp,
                                end = if (categories.size > 1) 4.dp else 12.dp,
                                top = 2.dp,
                                bottom = 2.dp,
                            ),
                        ) {
                            Text(cat, style = MaterialTheme.typography.labelLarge)
                            if (categories.size > 1) {
                                IconButton(
                                    onClick = { viewModel.deleteCategory(cat) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "$cat ক্যাটাগরি মুছুন",
                                        tint = ext.red,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Products Form + List Card
        RtCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RtLogoBadge(height = 24.dp, horizontalPadding = 6.dp, verticalPadding = 3.dp)
                Text("প্রোডাক্ট লিস্ট", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RtTextField(
                    label = "পণ্যের নাম",
                    value = prodName,
                    onValueChange = { prodName = it },
                    placeholder = "পণ্যের নাম লিখুন",
                    modifier = Modifier.weight(1f),
                    testTag = "product_name_input",
                )
                RtDropdownField(
                    label = "ক্যাটাগরি",
                    selected = prodCategory,
                    options = categories,
                    onSelect = { prodCategory = it },
                    modifier = Modifier.weight(1f),
                    testTag = "product_category_dropdown",
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RtTextField(
                    label = "বিক্রিত মূল্য (৳)",
                    value = prodPrice,
                    onValueChange = { prodPrice = it },
                    placeholder = "0",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                    testTag = "product_price_input",
                )
                RtTextField(
                    label = "একক / নোট (ঐচ্ছিক)",
                    value = prodUnit,
                    onValueChange = { prodUnit = it },
                    placeholder = "যেমন: পিস / কেজি / সেট",
                    modifier = Modifier.weight(1f),
                    testTag = "product_unit_input",
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RtGradientButton(
                    text = "প্রোডাক্ট সংরক্ষণ",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        viewModel.saveProduct(prodName, prodCategory, prodPrice, prodUnit) {
                            prodName = ""
                            prodPrice = ""
                            prodUnit = ""
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "save_product_button",
                )
                RtSoftButton(
                    text = "নতুন করে লিখুন",
                    icon = Icons.Rounded.Refresh,
                    onClick = {
                        prodName = ""
                        prodPrice = ""
                        prodUnit = ""
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "clear_product_button",
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("সংরক্ষিত প্রোডাক্ট", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RtTextField(
                    label = "খুঁজুন",
                    value = prodSearch,
                    onValueChange = { prodSearch = it },
                    placeholder = "প্রোডাক্ট খুঁজুন...",
                    modifier = Modifier.weight(1f),
                    testTag = "product_search_input",
                )
                RtDropdownField(
                    label = "ফিল্টার",
                    selected = filterCat,
                    options = listOf("all") + categories,
                    displayTransform = { if (it == "all") "সব ক্যাটাগরি" else it },
                    onSelect = { filterCat = it },
                    modifier = Modifier.weight(1f),
                    testTag = "product_filter_dropdown",
                )
            }

            Spacer(Modifier.height(12.dp))
            if (filteredProducts.isEmpty()) {
                Text(
                    "কোনো প্রোডাক্ট পাওয়া যায়নি।",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.muted,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredProducts.forEach { prod ->
                        RtCard(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall, color = ext.blue)
                                    val unitPart = if (prod.unit.isNotBlank()) " · ${prod.unit}" else ""
                                    Text(
                                        "ক্যাটাগরি: ${prod.category.ifBlank { "সাধারণ" }}$unitPart",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.muted,
                                    )
                                }
                                Text(
                                    Formatters.money(prod.price),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RtGradientButton(
                                    text = "ইনভয়েসে যোগ করুন",
                                    icon = Icons.Rounded.ReceiptLong,
                                    onClick = { viewModel.useProductInInvoice(prod) },
                                    modifier = Modifier.weight(1.3f),
                                )
                                RtDangerButton(
                                    text = "মুছুন",
                                    icon = Icons.Rounded.Delete,
                                    onClick = { viewModel.deleteProduct(prod.id) },
                                    modifier = Modifier.weight(0.7f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
