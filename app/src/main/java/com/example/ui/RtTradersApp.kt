package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.RtConfirmDialog
import com.example.ui.components.RtLogoBadge
import com.example.ui.components.RtRestoreModeDialog
import com.example.ui.components.RtTopHeader
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.CourierScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpenseScreen
import com.example.ui.screens.InvoiceScreen
import com.example.ui.screens.PayableScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandNavyDeep
import com.example.ui.theme.LocalRtColors
import com.example.util.Formatters

private data class NavDestination(
    val screen: AppScreen,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val primaryDestinations = listOf(
    NavDestination(AppScreen.DASHBOARD, R.string.nav_dashboard, Icons.Rounded.Home, Icons.Outlined.Home, "nav_dashboard"),
    NavDestination(AppScreen.PRODUCTS, R.string.nav_products, Icons.Rounded.Inventory2, Icons.Outlined.Inventory2, "nav_products"),
    NavDestination(AppScreen.EXPENSE, R.string.nav_expense, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_expense"),
    NavDestination(AppScreen.PAYABLE, R.string.nav_payable, Icons.Rounded.Handshake, Icons.Outlined.Handshake, "nav_payable"),
    NavDestination(AppScreen.ARCHIVE, R.string.nav_archive, Icons.Rounded.FolderOpen, Icons.Outlined.FolderOpen, "nav_archive"),
)

@Composable
fun RtTradersApp(viewModel: RtTradersViewModel) {
    val ext = LocalRtColors.current

    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val recentTabIsInvoice by viewModel.recentTabIsInvoice.collectAsStateWithLifecycle()
    val invoices by viewModel.invoices.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val payables by viewModel.payables.collectAsStateWithLifecycle()
    val couriers by viewModel.couriers.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val invoiceDraft by viewModel.invoiceDraft.collectAsStateWithLifecycle()
    val expenseDate by viewModel.expenseDate.collectAsStateWithLifecycle()
    val expenseMethod by viewModel.expenseMethod.collectAsStateWithLifecycle()
    val expenseRows by viewModel.expenseRows.collectAsStateWithLifecycle()
    val confirmDialog by viewModel.confirmDialog.collectAsStateWithLifecycle()
    val pendingRestore by viewModel.pendingRestore.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    // SAF JSON Backup Exporter (zero broad storage permissions needed)
    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(uri)
        }
    }

    // SAF JSON Backup Importer
    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.loadBackupFromUri(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(currentScreen) {
        scrollState.scrollTo(0)
    }

    // Handle Android Back button for secondary screens
    BackHandler(enabled = currentScreen != AppScreen.DASHBOARD) {
        viewModel.navigateTo(AppScreen.DASHBOARD)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (useRail) 16.dp else 8.dp),
                ) { data ->
                    Snackbar(
                        containerColor = BrandNavyDeep,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier.padding(horizontal = 24.dp),
                    ) {
                        Text(data.visuals.message, style = MaterialTheme.typography.labelLarge)
                    }
                }
            },
            topBar = {
                RtTopHeader(
                    isDark = isDark,
                    onToggleTheme = viewModel::toggleTheme,
                    onLogoClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ext.card,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        primaryDestinations.forEach { dest ->
                            val selected = currentScreen == dest.screen
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest.screen) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ext.blue,
                                    selectedTextColor = ext.blue,
                                    unselectedIconColor = ext.muted,
                                    unselectedTextColor = ext.muted,
                                    indicatorColor = ext.blue.copy(alpha = 0.12f),
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AmbientDottedBackground(isDark = ext.isDark)

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = ext.card,
                            modifier = Modifier.fillMaxHeight().padding(top = 12.dp),
                        ) {
                            primaryDestinations.forEach { dest ->
                                val selected = currentScreen == dest.screen
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(dest.screen) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ext.blue,
                                        selectedTextColor = ext.blue,
                                        unselectedIconColor = ext.muted,
                                        unselectedTextColor = ext.muted,
                                        indicatorColor = ext.blue.copy(alpha = 0.14f),
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 780.dp)
                                .fillMaxWidth()
                                .verticalScroll(scrollState)
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                        ) {
                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "screen_transition",
                            ) { screen ->
                                when (screen) {
                                    AppScreen.DASHBOARD -> DashboardScreen(
                                        invoices = invoices,
                                        expenses = expenses,
                                        payables = payables,
                                        couriers = couriers,
                                        recentIsInvoice = recentTabIsInvoice,
                                        onSelectRecentTab = viewModel::setRecentTab,
                                        onQuickGo = viewModel::navigateTo,
                                    )
                                    AppScreen.INVOICE -> InvoiceScreen(
                                        draft = invoiceDraft,
                                        viewModel = viewModel,
                                        onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                                    )
                                    AppScreen.EXPENSE -> ExpenseScreen(
                                        date = expenseDate,
                                        method = expenseMethod,
                                        rows = expenseRows,
                                        expenses = expenses,
                                        viewModel = viewModel,
                                    )
                                    AppScreen.COURIER -> CourierScreen(
                                        viewModel = viewModel,
                                        onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                                    )
                                    AppScreen.PAYABLE -> PayableScreen(
                                        viewModel = viewModel,
                                    )
                                    AppScreen.PRODUCTS -> ProductsScreen(
                                        categories = categories,
                                        products = products,
                                        viewModel = viewModel,
                                    )
                                    AppScreen.ARCHIVE -> ArchiveScreen(
                                        invoices = invoices,
                                        expenses = expenses,
                                        payables = payables,
                                        couriers = couriers,
                                        viewModel = viewModel,
                                        onBackupClick = {
                                            backupLauncher.launch("RT-Traders-Backup-${Formatters.todayIso()}.json")
                                        },
                                        onRestoreClick = {
                                            restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                        },
                                    )
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RtLogoBadge(height = 18.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp)
                                Text(
                                    text = "  ·  ${stringResource(R.string.footer_text)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.muted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    confirmDialog?.let { state ->
        RtConfirmDialog(
            message = state.message,
            onDismiss = viewModel::dismissConfirm,
            onConfirm = {
                viewModel.dismissConfirm()
                state.onConfirm()
            },
        )
    }

    pendingRestore?.let { payload ->
        RtRestoreModeDialog(
            payload = payload,
            onDismiss = viewModel::cancelRestore,
            onMerge = { viewModel.confirmRestore(merge = true) },
            onReplace = { viewModel.confirmRestore(merge = false) },
        )
    }
}

@Composable
private fun AmbientDottedBackground(isDark: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val blueAlpha = if (isDark) 0.22f else 0.11f
        val cyanAlpha = if (isDark) 0.18f else 0.10f
        val dotColor = if (isDark) Color(0xFF94A3B8).copy(alpha = 0.13f) else Color(0xFF64748B).copy(alpha = 0.16f)

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(BrandBlue.copy(alpha = blueAlpha), Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.10f),
                radius = size.maxDimension * 0.45f,
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(AccentCyan.copy(alpha = cyanAlpha), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.18f),
                radius = size.maxDimension * 0.42f,
            )
        )

        val step = 22.dp.toPx()
        var y = step / 2f
        while (y < size.height) {
            var x = step / 2f
            while (x < size.width) {
                drawCircle(color = dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
                x += step
            }
            y += step
        }
    }
}
