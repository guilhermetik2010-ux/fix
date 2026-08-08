package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AutomatedPromptDialog
import com.example.ui.components.PrintOsDialog
import com.example.ui.components.TopNavigationBar
import com.example.ui.screens.*
import com.example.ui.theme.FixTechTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()

            val activeEquipment by viewModel.activeEquipment.collectAsStateWithLifecycle()
            val allEquipment by viewModel.allEquipment.collectAsStateWithLifecycle()
            val totalCount by viewModel.totalEquipmentCount.collectAsStateWithLifecycle()
            val maintenanceCount by viewModel.maintenanceCount.collectAsStateWithLifecycle()
            val awaitingPickupCount by viewModel.awaitingPickupCount.collectAsStateWithLifecycle()
            val repairedCount by viewModel.repairedCount.collectAsStateWithLifecycle()
            val deliveredCount by viewModel.deliveredCount.collectAsStateWithLifecycle()
            val pendingBillingList by viewModel.pendingBillingItems.collectAsStateWithLifecycle()

            val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
            val availableProductsCount by viewModel.availableProductsCount.collectAsStateWithLifecycle()

            val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()
            val totalRevenue by viewModel.totalRevenue.collectAsStateWithLifecycle()

            val allSchedules by viewModel.allSchedules.collectAsStateWithLifecycle()
            val rawSettings by viewModel.settings.collectAsStateWithLifecycle()
            val settings = rawSettings ?: com.example.data.WorkshopSettingsEntity()

            val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
            val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
            val editingEquipment by viewModel.selectedEquipmentForEdit.collectAsStateWithLifecycle()
            val equipmentToPrint by viewModel.equipmentToPrint.collectAsStateWithLifecycle()
            val pendingRepairedEquipment by viewModel.pendingRepairedEquipment.collectAsStateWithLifecycle()
            val isWifiConnected by viewModel.isWifiConnected.collectAsStateWithLifecycle()

            val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
            val showAuthScreen by viewModel.showAuthScreen.collectAsStateWithLifecycle()

            // New ERP / POS State
            val openCashRegister by viewModel.openCashRegister.collectAsStateWithLifecycle()
            val allClients by viewModel.allClients.collectAsStateWithLifecycle()
            val lowStockProducts by viewModel.lowStockProducts.collectAsStateWithLifecycle()
            val allSales by viewModel.allSales.collectAsStateWithLifecycle()
            val allStockMovements by viewModel.allStockMovements.collectAsStateWithLifecycle()

            val posCartItems by viewModel.posCartItems.collectAsStateWithLifecycle()
            val posDiscountValue by viewModel.posDiscountValue.collectAsStateWithLifecycle()
            val posDiscountIsPercent by viewModel.posDiscountIsPercent.collectAsStateWithLifecycle()
            val posSelectedClient by viewModel.posSelectedClient.collectAsStateWithLifecycle()
            val posSearchQuery by viewModel.posSearchQuery.collectAsStateWithLifecycle()
            val posSelectedCategory by viewModel.posSelectedCategory.collectAsStateWithLifecycle()
            val lastSaleForReceipt by viewModel.lastSaleForReceipt.collectAsStateWithLifecycle()
            val showReceiptDialog by viewModel.showReceiptDialog.collectAsStateWithLifecycle()

            FixTechTheme(darkTheme = isDarkTheme) {
                if (showAuthScreen) {
                    AuthScreen(
                        viewModel = viewModel,
                        onLoginSuccess = { user ->
                            viewModel.loginUser(user)
                        }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            Column {
                                TopNavigationBar(
                                    currentTab = currentTab,
                                    onTabSelected = { tab -> viewModel.selectTab(tab) },
                                    isDarkTheme = isDarkTheme,
                                    onToggleDarkTheme = { viewModel.toggleDarkTheme() },
                                    shopName = settings.shopName,
                                    currentUser = currentUser,
                                    onOpenAuth = { viewModel.openAuthScreen() },
                                    onLogout = { viewModel.logoutUser() }
                                )
                                com.example.ui.components.WifiBanner(isWifiConnected = isWifiConnected)
                            }
                        }
                    ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(200),
                            label = "tabCrossfade"
                        ) { tab ->
                            when (tab) {
                                AppTab.DASHBOARD -> DashboardScreen(
                                    viewModel = viewModel,
                                    totalCount = totalCount,
                                    maintenanceCount = maintenanceCount,
                                    awaitingPickupCount = awaitingPickupCount,
                                    repairedCount = repairedCount,
                                    deliveredCount = deliveredCount,
                                    availableProductsCount = availableProductsCount,
                                    pendingBillingList = pendingBillingList,
                                    totalRevenue = totalRevenue,
                                    activeEquipment = activeEquipment,
                                    onNavigateTab = { t -> viewModel.selectTab(t) },
                                    onEditEquipment = { eq -> viewModel.editEquipment(eq) },
                                    onPrintOs = { eq -> viewModel.openPrintDialog(eq) }
                                )

                                AppTab.POS, AppTab.CAIXA -> PosScreen(
                                    viewModel = viewModel,
                                    productsList = allProducts,
                                    activeEquipment = activeEquipment,
                                    clientsList = allClients,
                                    openCashRegister = openCashRegister,
                                    cartItems = posCartItems,
                                    discountValue = posDiscountValue,
                                    discountIsPercent = posDiscountIsPercent,
                                    selectedClient = posSelectedClient,
                                    searchQuery = posSearchQuery,
                                    selectedCategory = posSelectedCategory,
                                    settings = settings,
                                    lastSaleForReceipt = lastSaleForReceipt,
                                    showReceiptDialog = showReceiptDialog
                                )

                                AppTab.SERVICE, AppTab.EQUIPMENT_LIST -> EquipmentListScreen(
                                    viewModel = viewModel,
                                    equipmentList = activeEquipment,
                                    statusFilter = statusFilter,
                                    onStatusFilterChange = { sf -> viewModel.setStatusFilter(sf) },
                                    onEditEquipment = { eq -> viewModel.editEquipment(eq) },
                                    onRequestStatusChange = { eq, newStatus ->
                                        viewModel.requestStatusChange(eq, newStatus)
                                    },
                                    onPrintOs = { eq -> viewModel.openPrintDialog(eq) }
                                )

                                AppTab.PRODUCTS -> ProductsScreen(
                                    viewModel = viewModel,
                                    productsList = allProducts,
                                    onSaveProduct = { p -> viewModel.saveProduct(p) },
                                    onSellProduct = { p -> viewModel.sellProduct(p) },
                                    onDeleteProduct = { id -> viewModel.deleteProduct(id) }
                                )

                                AppTab.STOCK -> StockScreen(
                                    viewModel = viewModel,
                                    productsList = allProducts,
                                    lowStockList = lowStockProducts,
                                    stockMovements = allStockMovements
                                )

                                AppTab.CLIENTS -> ClientsScreen(
                                    viewModel = viewModel,
                                    clientsList = allClients,
                                    allEquipment = allEquipment,
                                    allSales = allSales
                                )

                                AppTab.BILLING -> BillingScreen(
                                    viewModel = viewModel,
                                    pendingBillingList = pendingBillingList,
                                    settings = settings,
                                    onMarkAsPaidAndDelivered = { eq -> viewModel.markAsPaidAndDelivered(eq) }
                                )

                                AppTab.SCHEDULE -> ScheduleScreen(
                                    viewModel = viewModel,
                                    schedules = allSchedules,
                                    activeEquipment = activeEquipment,
                                    onSaveSchedule = { s -> viewModel.saveSchedule(s) },
                                    onDeleteSchedule = { id -> viewModel.deleteSchedule(id) }
                                )

                                AppTab.HISTORY -> HistoryScreen(
                                    viewModel = viewModel,
                                    historyList = allHistory
                                )

                                AppTab.REPORTS -> ReportsScreen(
                                    viewModel = viewModel,
                                    allHistory = allHistory,
                                    allEquipment = allEquipment,
                                    allProducts = allProducts,
                                    totalRevenue = totalRevenue
                                )

                                AppTab.SETTINGS -> SettingsScreen(
                                    viewModel = viewModel,
                                    settings = settings,
                                    onSaveSettings = { s -> viewModel.saveSettings(s) }
                                )

                                AppTab.NEW_EQUIPMENT -> EquipmentFormScreen(
                                    viewModel = viewModel,
                                    editingEquipment = editingEquipment,
                                    onSave = { eq -> viewModel.saveEquipment(eq) },
                                    onDelete = { id ->
                                        viewModel.deleteEquipment(id)
                                        viewModel.clearEquipmentEdit()
                                        viewModel.selectTab(AppTab.EQUIPMENT_LIST)
                                    },
                                    onDuplicate = { eq -> viewModel.duplicateEquipment(eq) },
                                    onPrint = { eq -> viewModel.openPrintDialog(eq) },
                                    onCancel = {
                                        viewModel.clearEquipmentEdit()
                                        viewModel.selectTab(AppTab.EQUIPMENT_LIST)
                                    }
                                )

                                AppTab.SEARCH -> SearchScreen(
                                    searchQuery = searchQuery,
                                    onSearchQueryChange = { q -> viewModel.setSearchQuery(q) },
                                    allEquipment = allEquipment,
                                    onEditEquipment = { eq -> viewModel.editEquipment(eq) },
                                    onPrintOs = { eq -> viewModel.openPrintDialog(eq) }
                                )
                            }
                        }
                    }

                    // Dialogs
                    if (pendingRepairedEquipment != null) {
                        AutomatedPromptDialog(
                            equipment = pendingRepairedEquipment!!,
                            onResponse = { alreadyPickedUp ->
                                viewModel.handleRepairedDialogResponse(alreadyPickedUp)
                            },
                            onDismiss = {
                                viewModel.handleRepairedDialogResponse(false)
                            }
                        )
                    }

                    if (equipmentToPrint != null) {
                        PrintOsDialog(
                            equipment = equipmentToPrint!!,
                            settings = settings,
                            onDismiss = { viewModel.closePrintDialog() }
                        )
                    }
                }
            }
        }
    }
}
}

