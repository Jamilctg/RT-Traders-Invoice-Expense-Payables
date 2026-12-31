package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CourierRecord
import com.example.data.ExpenseRecord
import com.example.data.InvoiceRecord
import com.example.data.PayableRecord
import com.example.ui.AppScreen
import com.example.ui.components.RtCard
import com.example.ui.components.SectionLabel
import com.example.ui.theme.LocalRtColors
import com.example.util.Formatters

@Composable
fun DashboardScreen(
    invoices: List<InvoiceRecord>,
    expenses: List<ExpenseRecord>,
    payables: List<PayableRecord>,
    couriers: List<CourierRecord>,
    recentIsInvoice: Boolean,
    onSelectRecentTab: (Boolean) -> Unit,
    onQuickGo: (AppScreen, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    val today = Formatters.todayIso()
    val todayInv = invoices.filter { it.date == today }
    val todayExp = expenses.filter { it.date == today }
    val todayCp = couriers.filter { it.date == today }

    val courierTodayTotal = todayCp.sumOf { it.amount }
    val todaySales = todayInv.sumOf { it.subtotal } + courierTodayTotal
    val todaySpent = todayExp.sumOf { it.amount }
    val todayNet = todaySales - todaySpent
    val totalPayable = payables.sumOf { it.amount }

    val channelSource = todayInv.ifEmpty { invoices }
    val orderList = channelSource.filter { it.type != "Direct Shop Sale" }
    val shopList = channelSource.filter { it.type == "Direct Shop Sale" }
    val orderAmt = orderList.sumOf { it.subtotal }
    val shopAmt = shopList.sumOf { it.subtotal }
    val allChannel = orderAmt + shopAmt
    val orderPct = if (allChannel > 0) ((orderAmt / allChannel) * 100.0).toInt() else 0
    val shopPct = if (allChannel > 0) 100 - orderPct else 0

    Column(modifier = modifier.fillMaxWidth()) {
        // Greeting
        Text(
            text = "আসসালামু আলাইকুম",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "আজকের হিসাব ও কার্যক্রম · $today",
            style = MaterialTheme.typography.bodySmall,
            color = ext.muted,
            modifier = Modifier.padding(top = 2.dp),
        )

        SectionLabel("KPI SUMMARY CARDS")

        // 2x2 KPI Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard(
                label = "আজকের মোট বিক্রি",
                value = Formatters.money(todaySales),
                sub = "${todayInv.size}টি ইনভয়েস",
                accent = ext.blue,
                icon = Icons.Rounded.TrendingUp,
                modifier = Modifier.weight(1f),
            )
            KpiCard(
                label = "আজকের মোট খরচ",
                value = Formatters.money(todaySpent),
                sub = "${todayExp.size}টি রশিদ",
                accent = ext.red,
                icon = Icons.Rounded.ReceiptLong,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard(
                label = "আজকের নিট ব্যালেন্স",
                value = Formatters.money(todayNet),
                sub = "বিক্রি − খরচ",
                accent = ext.green,
                icon = Icons.Rounded.AccountBalanceWallet,
                modifier = Modifier.weight(1f),
            )
            KpiCard(
                label = "মোট পাওনাদার",
                value = Formatters.money(totalPayable),
                sub = "${payables.size} জন পাওনাদার",
                accent = ext.amber,
                icon = Icons.Rounded.Handshake,
                modifier = Modifier.weight(1f),
            )
        }

        // Channel Breakdown
        SectionLabel("CHANNEL SALES BREAKDOWN")
        RtCard(contentPadding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("কাস্টমার অর্ডার বিক্রি", style = MaterialTheme.typography.labelMedium, color = ext.muted)
                    Text(
                        Formatters.money(orderAmt),
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.blue,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                    Text("(${orderList.size}টি অর্ডার)", style = MaterialTheme.typography.labelSmall, color = ext.muted)
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("সরাসরি দোকান বিক্রি", style = MaterialTheme.typography.labelMedium, color = ext.muted)
                    Text(
                        Formatters.money(shopAmt),
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.cyan,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                    Text("(${shopList.size}টি বিক্রি)", style = MaterialTheme.typography.labelSmall, color = ext.muted)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(ext.soft),
            ) {
                if (orderPct > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(orderPct.toFloat())
                            .background(ext.blue),
                    )
                }
                if (shopPct > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(shopPct.toFloat())
                            .background(ext.cyan),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$orderPct%", style = MaterialTheme.typography.labelSmall, color = ext.muted)
                Text("$shopPct%", style = MaterialTheme.typography.labelSmall, color = ext.muted)
            }
        }

        // Courier Summary
        SectionLabel("COURIER")
        RtCard(contentPadding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("আজ কুরিয়ার থেকে পাওয়া", style = MaterialTheme.typography.labelMedium, color = ext.muted)
                    Text(
                        Formatters.money(courierTodayTotal),
                        style = MaterialTheme.typography.titleLarge,
                        color = ext.blue,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                    Text("${todayCp.size}টি পেমেন্ট", style = MaterialTheme.typography.labelSmall, color = ext.muted)
                }
                Surface(
                    onClick = { onQuickGo(AppScreen.COURIER, null) },
                    color = ext.amber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = ext.amber, modifier = Modifier.size(18.dp))
                        Text("এন্ট্রি", color = ext.amber, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Quick Action Buttons (includes Customer Order + all 4 from HTML)
        SectionLabel("QUICK ACTION BUTTONS")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickActionButton(
                title = "অর্ডার ইনভয়েস",
                subtitle = "Customer Order",
                icon = Icons.Rounded.ReceiptLong,
                colors = listOf(Color(0xFF1E3A8A), Color(0xFF2563EB)),
                onClick = { onQuickGo(AppScreen.INVOICE, "Customer Order") },
                modifier = Modifier.weight(1f).testTag("quick_order_invoice"),
            )
            QuickActionButton(
                title = "দোকান বিক্রি",
                subtitle = "Shop Sale",
                icon = Icons.Rounded.ShoppingCart,
                colors = listOf(Color(0xFF0284C7), Color(0xFF0EA5E9)),
                onClick = { onQuickGo(AppScreen.INVOICE, "Direct Shop Sale") },
                modifier = Modifier.weight(1f).testTag("quick_shop_sale"),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickActionButton(
                title = "খরচ যোগ করুন",
                subtitle = "Add Expense",
                icon = Icons.Rounded.Add,
                colors = listOf(Color(0xFF1E293B), Color(0xFF334155)),
                onClick = { onQuickGo(AppScreen.EXPENSE, null) },
                modifier = Modifier.weight(1f).testTag("quick_add_expense"),
            )
            QuickActionButton(
                title = "পাওনাদার এন্ট্রি",
                subtitle = "Payables",
                icon = Icons.Rounded.Handshake,
                colors = listOf(Color(0xFF0F766E), Color(0xFF14B8A6)),
                onClick = { onQuickGo(AppScreen.PAYABLE, null) },
                modifier = Modifier.weight(1f).testTag("quick_payable"),
            )
            QuickActionButton(
                title = "কুরিয়ার এন্ট্রি",
                subtitle = "Courier",
                icon = Icons.Rounded.LocalShipping,
                colors = listOf(Color(0xFFB45309), Color(0xFFD97706)),
                onClick = { onQuickGo(AppScreen.COURIER, null) },
                modifier = Modifier.weight(1f).testTag("quick_courier"),
            )
        }

        // Recent Transactions
        SectionLabel("RECENT TRANSACTIONS")
        Surface(
            color = ext.soft,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ext.line),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                RecentTabButton(
                    text = "সাম্প্রতিক ইনভয়েস",
                    selected = recentIsInvoice,
                    onClick = { onSelectRecentTab(true) },
                    modifier = Modifier.weight(1f).testTag("recent_tab_invoice"),
                )
                RecentTabButton(
                    text = "সাম্প্রতিক খরচ",
                    selected = !recentIsInvoice,
                    onClick = { onSelectRecentTab(false) },
                    modifier = Modifier.weight(1f).testTag("recent_tab_expense"),
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        if (recentIsInvoice) {
            val recent = invoices.take(5)
            if (recent.isEmpty()) {
                EmptyRecentCard("এখনো কোনো ইনভয়েস সংরক্ষণ করা হয়নি।")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recent.forEach { inv ->
                        val isShop = inv.type == "Direct Shop Sale"
                        RtCard(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "${inv.id} · ${if (isShop) "সরাসরি দোকান বিক্রি" else inv.name.ifBlank { "কাস্টমার অর্ডার" }}",
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val advPart = if (inv.advance > 0) " · অগ্রিম: ${Formatters.money(inv.advance)}" else ""
                                    Text(
                                        text = "${Formatters.money(inv.subtotal)} · তারিখ: ${inv.date}$advPart",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                StatusBadge(
                                    text = if (isShop) "Direct Shop" else "Order",
                                    bg = if (isShop) ext.shopBadgeBg else ext.orderBadgeBg,
                                    fg = if (isShop) ext.shopBadgeText else ext.orderBadgeText,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val recent = expenses.take(5)
            if (recent.isEmpty()) {
                EmptyRecentCard("এখনো কোনো খরচ সংরক্ষণ করা হয়নি।")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recent.forEach { exp ->
                        RtCard(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = exp.note,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${Formatters.money(exp.amount)} · ${exp.method} · ${exp.date}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.muted,
                                    )
                                }
                                StatusBadge(
                                    text = "Expense",
                                    bg = ext.dangerBg,
                                    fg = ext.dangerText,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    RtCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = ext.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    value,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                Text(sub, style = MaterialTheme.typography.labelSmall, color = ext.muted, maxLines = 1)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        shadowElevation = 2.dp,
        modifier = modifier.heightIn(min = 76.dp),
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(colors))
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Text(
                title,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Medium),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RecentTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalRtColors.current
    Surface(
        onClick = onClick,
        color = if (selected) ext.card else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier.heightIn(min = 44.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onSurface else ext.muted,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StatusBadge(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(99.dp)) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun EmptyRecentCard(message: String) {
    val ext = LocalRtColors.current
    RtCard(contentPadding = PaddingValues(14.dp)) {
        Text(message, style = MaterialTheme.typography.bodySmall, color = ext.muted)
    }
}
